package com.tetriax.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private final Tenant tenant = new Tenant();

    @Data
    public static class Jwt {
        private String secret;
        private long accessTokenExpiryMs  = 3_600_000L;
        private long refreshTokenExpiryMs = 604_800_000L;
    }

    @Data
    public static class Cors {
        private String allowedOrigins = "http://localhost:4200";
    }

    @Data
    public static class Tenant {
        private String header = "X-Tenant-Code";
    }
}
