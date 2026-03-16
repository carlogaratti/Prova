package com.tetriax.core.domain.tenant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateTenantRequest {

    @NotBlank
    @Size(min = 2, max = 63)
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Code must be alphanumeric (hyphens and underscores allowed)")
    private String code;

    @NotBlank
    @Size(min = 2, max = 255)
    private String name;

    @Size(max = 255)
    private String legalName;

    @Size(min = 2, max = 2)
    private String countryCode;

    @Size(max = 10)
    private String locale = "en";
}
