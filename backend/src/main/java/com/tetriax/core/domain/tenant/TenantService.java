package com.tetriax.core.domain.tenant;

import com.tetriax.core.domain.tenant.dto.CreateTenantRequest;
import com.tetriax.core.domain.tenant.dto.TenantResponse;
import com.tetriax.core.exception.ConflictException;
import com.tetriax.core.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    @Transactional
    public TenantResponse create(CreateTenantRequest req) {
        if (tenantRepository.existsByCodeAndDeletedAtIsNull(req.getCode())) {
            throw new ConflictException("Tenant code already exists: " + req.getCode());
        }
        Tenant tenant = Tenant.builder()
                .code(req.getCode())
                .name(req.getName())
                .legalName(req.getLegalName())
                .countryCode(req.getCountryCode())
                .locale(req.getLocale() != null ? req.getLocale() : "en")
                .build();
        return toResponse(tenantRepository.save(tenant));
    }

    @Transactional(readOnly = true)
    public Page<TenantResponse> list(Pageable pageable) {
        return tenantRepository.findByDeletedAtIsNull(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public TenantResponse getById(UUID id) {
        return tenantRepository.findById(id)
                .filter(t -> t.getDeletedAt() == null)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + id));
    }

    @Transactional(readOnly = true)
    public TenantResponse getByCode(String code) {
        return tenantRepository.findByCodeAndDeletedAtIsNull(code)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + code));
    }

    @Transactional
    public void softDelete(UUID id) {
        Tenant t = tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + id));
        t.setDeletedAt(Instant.now());
        tenantRepository.save(t);
        log.info("Tenant soft-deleted: {}", t.getCode());
    }

    private TenantResponse toResponse(Tenant t) {
        return TenantResponse.builder()
                .id(t.getId())
                .code(t.getCode())
                .name(t.getName())
                .legalName(t.getLegalName())
                .countryCode(t.getCountryCode())
                .locale(t.getLocale())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}
