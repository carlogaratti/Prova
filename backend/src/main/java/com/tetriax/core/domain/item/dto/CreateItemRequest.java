package com.tetriax.core.domain.item.dto;

import com.tetriax.core.domain.item.ItemStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class CreateItemRequest {

    @NotBlank
    @Size(min = 1, max = 100)
    @Pattern(regexp = "^[a-zA-Z0-9_\\-\\.]+$", message = "SKU must be alphanumeric (hyphens, underscores, dots allowed)")
    private String sku;

    @NotBlank
    @Size(min = 1, max = 255)
    private String name;

    private String description;

    private List<@Size(max = 100) String> categories;

    private ItemStatus status;

    private Map<String, String> customAttributes;
}
