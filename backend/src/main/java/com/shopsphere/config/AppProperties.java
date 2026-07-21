package com.shopsphere.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Strongly-typed application configuration bound from the {@code app.*} tree in
 * application.yml (which in turn reads environment variables).
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cors cors, Storage storage, Seed seed) {

    public record Jwt(String secret, long expirationMs) {
    }

    public record Cors(String allowedOrigins) {
    }

    public record Storage(String provider, S3 s3, String placeholderUrl) {
        public record S3(String bucket, String region, String keyPrefix, String publicBaseUrl) {
        }
    }

    public record Seed(boolean enabled, String adminName, String adminEmail, String adminPassword) {
    }
}
