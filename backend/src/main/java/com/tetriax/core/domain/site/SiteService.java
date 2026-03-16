package com.tetriax.core.domain.site;

import com.tetriax.core.domain.site.dto.CreateSiteRequest;
import com.tetriax.core.domain.site.dto.SiteResponse;
import com.tetriax.core.domain.tenant.Tenant;
import com.tetriax.core.domain.tenant.TenantRepository;
import com.tetriax.core.exception.ConflictException;
import com.tetriax.core.exception.ResourceNotFoundException;
import com.tetriax.core.multitenancy.TenantContext;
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
public class SiteService {

    private final SiteRepository siteRepository;
    private final TenantRepository tenantRepository;

    private UUID currentTenantId() {
        UUID id = TenantContext.getTenantId();
        if (id == null) throw new IllegalStateException("No tenant in context");
        return id;
    }

    private Tenant currentTenant() {
        return tenantRepository.findById(currentTenantId())
                .orElseThrow(() -> new IllegalStateException("Tenant not found for id: " + currentTenantId()));
    }

    @Transactional
    public SiteResponse create(CreateSiteRequest req) {
        UUID tenantId = currentTenantId();
        if (siteRepository.existsByTenantIdAndCodeAndDeletedAtIsNull(tenantId, req.getCode())) {
            throw new ConflictException("Site code already exists in this tenant: " + req.getCode());
        }
        Site site = Site.builder()
                .tenantId(tenantId)
                .code(req.getCode())
                .name(req.getName())
                .addressLine1(req.getAddressLine1())
                .addressLine2(req.getAddressLine2())
                .city(req.getCity())
                .postalCode(req.getPostalCode())
                .countryCode(req.getCountryCode())
                .build();
        return toResponse(siteRepository.save(site), currentTenant());
    }

    @Transactional(readOnly = true)
    public Page<SiteResponse> list(Pageable pageable) {
        Tenant tenant = currentTenant();
        return siteRepository.findByTenantIdAndDeletedAtIsNull(tenant.getId(), pageable)
                .map(s -> toResponse(s, tenant));
    }

    @Transactional(readOnly = true)
    public SiteResponse getById(UUID id) {
        Tenant tenant = currentTenant();
        return siteRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, tenant.getId())
                .map(s -> toResponse(s, tenant))
                .orElseThrow(() -> new ResourceNotFoundException("Site not found: " + id));
    }

    @Transactional
    public SiteResponse update(UUID id, CreateSiteRequest req) {
        Site site = siteRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Site not found: " + id));
        site.setName(req.getName());
        site.setAddressLine1(req.getAddressLine1());
        site.setAddressLine2(req.getAddressLine2());
        site.setCity(req.getCity());
        site.setPostalCode(req.getPostalCode());
        site.setCountryCode(req.getCountryCode());
        return toResponse(siteRepository.save(site), currentTenant());
    }

    @Transactional
    public void softDelete(UUID id) {
        Site site = siteRepository.findByIdAndTenantIdAndDeletedAtIsNull(id, currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Site not found: " + id));
        site.setDeletedAt(Instant.now());
        siteRepository.save(site);
    }

    private SiteResponse toResponse(Site s, Tenant tenant) {
        return SiteResponse.builder()
                .id(s.getId())
                .tenantId(s.getTenantId())
                .tenantCode(tenant.getCode())
                .tenantName(tenant.getName())
                .code(s.getCode())
                .name(s.getName())
                .addressLine1(s.getAddressLine1())
                .addressLine2(s.getAddressLine2())
                .city(s.getCity())
                .postalCode(s.getPostalCode())
                .countryCode(s.getCountryCode())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
