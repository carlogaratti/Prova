package com.tetriax.custom;

import com.tetriax.core.domain.customer.dto.CustomerResponse;
import com.tetriax.core.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerCustomAttributeService {

    private final CustomerCustomAttributeRepository repository;

    public CustomerResponse enrich(CustomerResponse response) {
        List<CustomerCustomAttribute> attrs = repository.findByCustomerId(response.getId());
        if (!attrs.isEmpty()) {
            Map<String, String> map = new LinkedHashMap<>();
            attrs.forEach(a -> map.put(a.getAttributeKey(), a.getAttributeValue()));
            return response.toBuilder().customAttributes(map).build();
        }
        return response;
    }

    public Page<CustomerResponse> enrich(Page<CustomerResponse> page) {
        List<UUID> ids = page.getContent().stream().map(CustomerResponse::getId).collect(Collectors.toList());
        if (ids.isEmpty()) return page;
        Map<UUID, Map<String, String>> byCustomer = new LinkedHashMap<>();
        repository.findByCustomerIdIn(ids).forEach(a ->
            byCustomer.computeIfAbsent(a.getCustomerId(), k -> new LinkedHashMap<>())
                      .put(a.getAttributeKey(), a.getAttributeValue()));
        return page.map(r -> {
            Map<String, String> attrs = byCustomer.get(r.getId());
            return (attrs != null && !attrs.isEmpty()) ? r.toBuilder().customAttributes(attrs).build() : r;
        });
    }

    public List<String> getAttributeKeysForCurrentTenant() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) return Collections.emptyList();
        return repository.findDistinctKeysByTenantId(tenantId);
    }

    public List<UUID> findCustomerIdsByAttribute(String attrKey, String attrValue) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) return Collections.emptyList();
        String valueParam = (attrValue == null || attrValue.isBlank()) ? null : "%" + attrValue.toLowerCase() + "%";
        return repository.findCustomerIdsByKeyAndValue(tenantId, attrKey, valueParam);
    }

    @Transactional
    public void replaceAttributes(UUID customerId, UUID tenantId, Map<String, String> attributes) {
        if (attributes == null || attributes.isEmpty()) return;
        List<CustomerCustomAttribute> existing = repository.findByCustomerId(customerId);
        Map<String, CustomerCustomAttribute> existingMap = existing.stream()
            .collect(Collectors.toMap(CustomerCustomAttribute::getAttributeKey, a -> a));
        attributes.forEach((key, value) -> {
            if (existingMap.containsKey(key)) {
                CustomerCustomAttribute a = existingMap.get(key);
                a.setAttributeValue(value);
                a.setUpdatedAt(Instant.now());
                repository.save(a);
            } else {
                repository.save(CustomerCustomAttribute.builder()
                    .customerId(customerId).tenantId(tenantId)
                    .attributeKey(key).attributeValue(value).build());
            }
        });
    }
}
