package com.tetriax.core.multitenancy;

import com.tetriax.core.domain.tenant.TenantRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Resolves the tenant from X-Tenant-Code header → looks up tenants.id → sets TenantContext.
 * The JWT filter later can override with the tenant ID embedded in the token.
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class TenantContextFilter extends OncePerRequestFilter {

    @Value("${app.tenant.header:X-Tenant-Code}")
    private String tenantHeader;

    private final TenantRepository tenantRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String code = request.getHeader(tenantHeader);
            if (code != null && !code.isBlank()) {
                tenantRepository.findByCodeAndDeletedAtIsNull(code.trim()).ifPresentOrElse(
                    t -> {
                        TenantContext.setTenantId(t.getId());
                        log.debug("Tenant context: code={} id={}", t.getCode(), t.getId());
                    },
                    () -> log.debug("Unknown tenant code: {}", code)
                );
            }
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
