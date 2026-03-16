package com.tetriax.custom;

import com.tetriax.core.domain.item.dto.ItemResponse;
import com.tetriax.core.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemCustomAttributeService {

    private final ItemCustomAttributeRepository repository;

    /** Enrich a single ItemResponse with its custom attributes. */
    public ItemResponse enrich(ItemResponse response) {
        List<ItemCustomAttribute> attrs = repository.findByItemId(response.getId());
        if (!attrs.isEmpty()) {
            Map<String, String> map = new LinkedHashMap<>();
            attrs.forEach(a -> map.put(a.getAttributeKey(), a.getAttributeValue()));
            return response.toBuilder().customAttributes(map).build();
        }
        return response;
    }

    /** Enrich a page of ItemResponse with custom attributes (single batch query). */
    public Page<ItemResponse> enrich(Page<ItemResponse> page) {
        List<UUID> ids = page.getContent().stream().map(ItemResponse::getId).collect(Collectors.toList());
        if (ids.isEmpty()) return page;
        Map<UUID, Map<String, String>> byItem = new LinkedHashMap<>();
        repository.findByItemIdIn(ids).forEach(a ->
            byItem.computeIfAbsent(a.getItemId(), k -> new LinkedHashMap<>())
                  .put(a.getAttributeKey(), a.getAttributeValue()));
        return page.map(r -> {
            Map<String, String> attrs = byItem.get(r.getId());
            return (attrs != null && !attrs.isEmpty()) ? r.toBuilder().customAttributes(attrs).build() : r;
        });
    }

    /** Save or update a single custom attribute for an item. */
    @Transactional
    public void saveAttribute(UUID itemId, UUID tenantId, String key, String value) {
        repository.findByItemId(itemId).stream()
            .filter(a -> a.getAttributeKey().equals(key))
            .findFirst()
            .ifPresentOrElse(
                a -> { a.setAttributeValue(value); a.setUpdatedAt(Instant.now()); repository.save(a); },
                () -> repository.save(ItemCustomAttribute.builder()
                        .itemId(itemId).tenantId(tenantId)
                        .attributeKey(key).attributeValue(value).build())
            );
    }

    /** Replace all custom attributes for an item (used on update). */
    @Transactional
    public void replaceAttributes(UUID itemId, UUID tenantId, Map<String, String> attributes) {
        if (attributes == null || attributes.isEmpty()) return;
        List<ItemCustomAttribute> existing = repository.findByItemId(itemId);
        Map<String, ItemCustomAttribute> existingMap = existing.stream()
            .collect(Collectors.toMap(ItemCustomAttribute::getAttributeKey, a -> a));
        attributes.forEach((key, value) -> {
            if (existingMap.containsKey(key)) {
                ItemCustomAttribute a = existingMap.get(key);
                a.setAttributeValue(value);
                a.setUpdatedAt(Instant.now());
                repository.save(a);
            } else {
                repository.save(ItemCustomAttribute.builder()
                    .itemId(itemId).tenantId(tenantId)
                    .attributeKey(key).attributeValue(value).build());
            }
        });
    }
}
