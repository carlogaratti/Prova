package com.tetriax.core.domain.site;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SiteRepository extends JpaRepository<Site, UUID> {

    Page<Site> findByTenantIdAndDeletedAtIsNull(UUID tenantId, Pageable pageable);

    Optional<Site> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    Optional<Site> findByTenantIdAndCodeAndDeletedAtIsNull(UUID tenantId, String code);

    boolean existsByTenantIdAndCodeAndDeletedAtIsNull(UUID tenantId, String code);
}
