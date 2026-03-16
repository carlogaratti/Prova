package com.tetriax.core.security;

import com.tetriax.core.config.AppProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private static final String CLAIM_TENANT_ID = "tid";
    private static final String CLAIM_ROLES     = "roles";
    private static final String CLAIM_USER_ID   = "uid";

    private final AppProperties appProperties;

    public String generateAccessToken(TenantUserDetails userDetails) {
        return buildToken(userDetails, appProperties.getJwt().getAccessTokenExpiryMs());
    }

    public String generateRefreshToken(TenantUserDetails userDetails) {
        return buildToken(userDetails, appProperties.getJwt().getRefreshTokenExpiryMs());
    }

    private String buildToken(TenantUserDetails userDetails, long expiryMs) {
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        Map<String, Object> claims = new java.util.HashMap<>();
        claims.put(CLAIM_USER_ID, userDetails.getUserId().toString());
        claims.put(CLAIM_ROLES, roles);
        // Platform users have no tenant — omit tid claim
        if (userDetails.getTenantId() != null) {
            claims.put(CLAIM_TENANT_ID, userDetails.getTenantId().toString());
        }
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiryMs))
                .id(UUID.randomUUID().toString())
                .signWith(signingKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public UUID extractTenantId(String token) {
        String tid = extractClaim(token, c -> c.get(CLAIM_TENANT_ID, String.class));
        return tid != null ? UUID.fromString(tid) : null;
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        return extractClaim(token, c -> c.get(CLAIM_ROLES, List.class));
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            return extractUsername(token).equals(userDetails.getUsername()) && !isExpired(token);
        } catch (JwtException e) {
            return false;
        }
    }

    public boolean validateToken(String token) {
        try { parseClaims(token); return true; }
        catch (ExpiredJwtException e) { log.warn("JWT expired"); }
        catch (JwtException e)        { log.warn("JWT invalid: {}", e.getMessage()); }
        return false;
    }

    private boolean isExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> fn) {
        return fn.apply(parseClaims(token));
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(signingKey()).build()
                .parseSignedClaims(token).getPayload();
    }

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(appProperties.getJwt().getSecret()));
    }
}
