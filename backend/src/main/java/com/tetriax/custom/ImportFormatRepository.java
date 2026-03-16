package com.tetriax.custom;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ImportFormatRepository extends JpaRepository<ImportFormat, UUID> {
    Optional<ImportFormat> findByTenantIdAndEntityTypeAndActiveTrue(UUID tenantId, String entityType);
}
