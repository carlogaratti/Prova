package com.tetriax.core.domain.item;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItemRepository extends JpaRepository<Item, UUID> {

    Page<Item> findByTenantIdAndDeletedAtIsNull(UUID tenantId, Pageable pageable);

    Optional<Item> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    Optional<Item> findByTenantIdAndSkuAndDeletedAtIsNull(UUID tenantId, String sku);

    boolean existsByTenantIdAndSkuAndDeletedAtIsNull(UUID tenantId, String sku);
}
