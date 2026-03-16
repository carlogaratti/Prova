package com.tetriax.core.domain.location;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {
    Page<Location> findBySiteIdAndTenantIdAndDeletedAtIsNull(UUID siteId, UUID tenantId, Pageable pageable);
    Optional<Location> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);
    boolean existsBySiteIdAndTenantIdAndSideAndLaneAndColAndDeletedAtIsNull(UUID siteId, UUID tenantId, String side, int lane, int col);
}
