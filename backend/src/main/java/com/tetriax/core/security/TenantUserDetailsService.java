package com.tetriax.core.security;

import com.tetriax.core.domain.user.User;
import com.tetriax.core.domain.user.UserRepository;
import com.tetriax.core.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            // No tenant context → try platform user
            User user = userRepository.findPlatformUserByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "Platform user not found: " + email));
            return new TenantUserDetails(user);
        }
        User user = userRepository.findByTenantIdAndEmailWithRoles(tenantId, email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + email + " in tenant: " + tenantId));
        return new TenantUserDetails(user);
    }
}
