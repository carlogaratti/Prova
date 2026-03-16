package com.tetriax.core.domain.item.dto;

import com.tetriax.core.domain.item.ItemStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
public class ItemResponse {
    private UUID id;
    private UUID tenantId;
    private String sku;
    private String name;
    private String description;
    private List<String> categories;
    private ItemStatus status;
    private Instant createdAt;
    private Instant updatedAt;
    private Map<String, String> customAttributes;
}
