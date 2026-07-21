package com.shopsphere.common;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Lightweight liveness endpoints mirroring the original Node API
 * ({@code /health} and {@code /api/health}). Richer checks live under
 * {@code /actuator/health}.
 */
@RestController
public class HealthController {

    @GetMapping({"/health", "/api/health"})
    public Map<String, Object> health() {
        return Map.of(
                "status", "healthy",
                "timestamp", Instant.now().toString()
        );
    }
}
