package com.tetriax.custom;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface CustomerCustomAttributeRepository extends JpaRepository<CustomerCustomAttribute, UUID> {
    List<CustomerCustomAttribute> findByCustomerId(UUID customerId);
    List<CustomerCustomAttribute> findByCustomerIdIn(List<UUID> customerIds);

    @Query("SELECT DISTINCT a.attributeKey FROM CustomerCustomAttribute a WHERE a.tenantId = :tenantId ORDER BY a.attributeKey")
    List<String> findDistinctKeysByTenantId(@Param("tenantId") UUID tenantId);

    @Query("SELECT a.customerId FROM CustomerCustomAttribute a " +
           "WHERE a.tenantId = :tenantId AND a.attributeKey = :key " +
           "AND (:value IS NULL OR LOWER(a.attributeValue) LIKE :value)")
    List<UUID> findCustomerIdsByKeyAndValue(@Param("tenantId") UUID tenantId,
                                             @Param("key") String key,
                                             @Param("value") String value);
}
