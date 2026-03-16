package com.tetriax.core.domain.location.dto;

import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Data @Builder
public class LocationResponse {
    private UUID   id;
    private UUID   siteId;
    private String side;
    private int    lane;
    private int    col;
    private String checkDigit;
    private Instant createdAt;
    private Instant updatedAt;
}
