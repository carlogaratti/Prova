package com.tetriax.core.domain.location.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateLocationRequest {
    @NotBlank
    private String side;

    @Min(1)
    private int lane;

    @Min(1)
    private int col;

    private String checkDigit;
}
