package com.tetriax.core.security;

import com.tetriax.core.multitenancy.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TenantUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req,
                                    @NonNull HttpServletResponse res,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {

        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        String jwt = auth.substring(7);
        try {
            if (!jwtService.validateToken(jwt)) { chain.doFilter(req, res); return; }

            // Save what TenantContextFilter resolved from X-Tenant-Code header (may be null)
            UUID headerTenantId = TenantContext.getTenantId();

            UUID jwtTenantId = jwtService.extractTenantId(jwt);
            if (jwtTenantId != null) {
                // Tenant user: temporarily use JWT tenant so loadUserByUsername finds the right user
                TenantContext.setTenantId(jwtTenantId);
            } else {
                // Platform user: JWT has no tid — clear context so loadUserByUsername uses platform path
                TenantContext.setTenantId(null);
            }

            String email = jwtService.extractUsername(jwt);
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    var authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    // SUPER_ADMIN operates in the tenant specified by X-Tenant-Code header
                    // (headerTenantId is null when no header → platform-level operation)
                    boolean isSuperAdmin = userDetails.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
                    if (isSuperAdmin) {
                        TenantContext.setTenantId(headerTenantId);
                    }
                    // Regular users: JWT tid stays in context (already set above)
                }
            }
        } catch (Exception e) {
            log.debug("JWT auth failed: {}", e.getMessage());
        }

        chain.doFilter(req, res);
    }
}
