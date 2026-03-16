package com.tetriax.custom;

import com.tetriax.core.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImportFormatService {

    private final ImportFormatRepository repository;

    public Optional<ImportFormat> findForCurrentTenant(String entityType) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) return Optional.empty();
        return repository.findByTenantIdAndEntityTypeAndActiveTrue(tenantId, entityType);
    }
}
