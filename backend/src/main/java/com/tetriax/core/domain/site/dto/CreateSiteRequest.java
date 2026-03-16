package com.tetriax.core.domain.site.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateSiteRequest {

    @NotBlank
    @Size(min = 1, max = 63)
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Code must be alphanumeric (hyphens and underscores allowed)")
    private String code;

    @NotBlank
    @Size(min = 1, max = 255)
    private String name;

    @Size(max = 255)
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    @Size(max = 100)
    private String city;

    @Size(max = 20)
    private String postalCode;

    @Size(min = 2, max = 2)
    private String countryCode;
}
