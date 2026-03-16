package com.tetriax.core.domain.location;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LocationSideRepository extends JpaRepository<LocationSide, UUID> {
    List<LocationSide> findByTenantIdAndActiveTrue(UUID tenantId);
    Optional<LocationSide> findByTenantIdAndValue(UUID tenantId, String value);
}
