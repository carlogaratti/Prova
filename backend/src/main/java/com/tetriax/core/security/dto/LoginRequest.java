package com.tetriax.core.security.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank
    private String email; // username or email; platform users may use a plain username

    @NotBlank
    private String password;
}
