package com.tetriax.core.domain.customer.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

@Data
public class CreateCustomerRequest {

    @NotBlank
    @Size(min = 1, max = 100)
    @Pattern(regexp = "^[a-zA-Z0-9_\\-\\.]+$", message = "Code must be alphanumeric (hyphens, underscores, dots allowed)")
    private String code;

    @NotBlank
    @Size(min = 1, max = 255)
    private String name;

    private String address;

    private JsonNode contacts;

    private String customerType;

    private Map<String, String> customAttributes;
}
