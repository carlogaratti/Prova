package com.tetriax.core.domain.item;

import com.tetriax.core.domain.item.dto.CreateItemRequest;
import com.tetriax.core.domain.item.dto.ItemResponse;
import com.tetriax.core.exception.ConflictException;
import com.tetriax.core.exception.ResourceNotFoundException;
import com.tetriax.core.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    private UUID currentTenantId() {
        UUID id = TenantContext.getTenantId();
        if (id == null) throw new IllegalStateException("No tenant in context");
        return id;
    }

    @Transactional
    public ItemResponse create(CreateItemRequest req) {
        UUID tenantId = currentTenantId();
        if (itemRepository.existsByTenantIdAndSkuAndDeletedAtIsNull(tenantId, req.getSku())) {
            throw new ConflictException("SKU already exists in this tenant: " + req.getSku());
        }
        Item item = Item.builder()
                .tenantId(tenantId)
                .sku(req.getSku())
                .name(req.getName())
                .description(req.getDescription())
                .categories(req.getCategories())
                .status(req.getStatus() != null ? req.getStatus() : ItemStatus.active)
                .build();
        return toResponse(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public Page<ItemResponse> list(Pageable pageable) {
        return itemRepository.findByTenantIdAndDeletedAtIsNull(currentTenantId(), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ItemResponse getById(UUID id) {
        return itemRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, currentTenantId())
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found: " + id));
    }

    @Transactional
    public ItemResponse update(UUID id, CreateItemRequest req) {
        Item item = itemRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Item not found: " + id));
        item.setName(req.getName());
        item.setDescription(req.getDescription());
        item.setCategories(req.getCategories());
        if (req.getStatus() != null) item.setStatus(req.getStatus());
        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public void softDelete(UUID id) {
        Item item = itemRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Item not found: " + id));
        item.setDeletedAt(Instant.now());
        itemRepository.save(item);
    }

    private ItemResponse toResponse(Item i) {
        return ItemResponse.builder()
                .id(i.getId())
                .tenantId(i.getTenantId())
                .sku(i.getSku())
                .name(i.getName())
                .description(i.getDescription())
                .categories(i.getCategories())
                .status(i.getStatus())
                .createdAt(i.getCreatedAt())
                .updatedAt(i.getUpdatedAt())
                .build();
    }
}
