package com.tetriax.core.domain.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByTenantIdAndEmailIgnoreCaseAndDeletedAtIsNull(UUID tenantId, String email);

    boolean existsByTenantIdAndEmailIgnoreCaseAndDeletedAtIsNull(UUID tenantId, String email);

    Page<User> findByTenantIdAndActiveIsTrueAndDeletedAtIsNull(UUID tenantId, Pageable pageable);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.siteRoles " +
           "WHERE u.tenantId = :tenantId AND LOWER(u.email) = LOWER(:email) AND u.deletedAt IS NULL AND u.active = true")
    Optional<User> findByTenantIdAndEmailWithRoles(UUID tenantId, String email);

    Page<User> findByTenantIdIsNullAndDeletedAtIsNull(Pageable pageable);

    // Platform users (tenant_id IS NULL)
    @Query("SELECT u FROM User u " +
           "WHERE u.tenantId IS NULL AND LOWER(u.email) = LOWER(:email) AND u.deletedAt IS NULL AND u.active = true")
    Optional<User> findPlatformUserByEmail(String email);

    Optional<User> findByEmailIgnoreCaseAndTenantIdIsNullAndDeletedAtIsNull(String email);

    Page<User> findByTenantRoleAndDeletedAtIsNull(TenantRole tenantRole, Pageable pageable);
}
