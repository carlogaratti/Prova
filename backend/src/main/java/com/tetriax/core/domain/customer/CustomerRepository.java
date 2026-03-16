package com.tetriax.core.domain.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    Page<Customer> findByTenantIdAndDeletedAtIsNull(UUID tenantId, Pageable pageable);

    Optional<Customer> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    Optional<Customer> findByTenantIdAndCodeAndDeletedAtIsNull(UUID tenantId, String code);

    boolean existsByTenantIdAndCodeAndDeletedAtIsNull(UUID tenantId, String code);

    @Query("SELECT c FROM Customer c WHERE c.tenantId = :tenantId AND c.deletedAt IS NULL " +
           "AND (:code IS NULL OR LOWER(c.code) LIKE :code) " +
           "AND (:customerType IS NULL OR c.customerType = :customerType) " +
           "AND (:address IS NULL OR LOWER(c.address) LIKE :address)")
    Page<Customer> search(@Param("tenantId") UUID tenantId,
                          @Param("code") String code,
                          @Param("customerType") String customerType,
                          @Param("address") String address,
                          Pageable pageable);

    @Query("SELECT c FROM Customer c WHERE c.tenantId = :tenantId AND c.deletedAt IS NULL " +
           "AND (:code IS NULL OR LOWER(c.code) LIKE :code) " +
           "AND (:customerType IS NULL OR c.customerType = :customerType) " +
           "AND (:address IS NULL OR LOWER(c.address) LIKE :address) " +
           "AND c.id IN :ids")
    Page<Customer> searchWithIds(@Param("tenantId") UUID tenantId,
                                  @Param("code") String code,
                                  @Param("customerType") String customerType,
                                  @Param("address") String address,
                                  @Param("ids") List<UUID> ids,
                                  Pageable pageable);

    @Query("SELECT DISTINCT c.customerType FROM Customer c WHERE c.tenantId = :tenantId AND c.deletedAt IS NULL ORDER BY c.customerType")
    List<String> findDistinctTypesByTenantId(@Param("tenantId") UUID tenantId);
}
