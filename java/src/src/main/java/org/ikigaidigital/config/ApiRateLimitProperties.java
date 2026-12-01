package org.ikigaidigital.config;

import java.time.Duration;

import jakarta.annotation.PostConstruct;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

/** Externalized rate limit settings for incoming API requests. */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "api.rate-limit")
public class ApiRateLimitProperties {
    private boolean enabled = true;
    private int requestsPerWindow = 60;
    private Duration window = Duration.ofMinutes(1);

    @PostConstruct
    void validate() {
        if (requestsPerWindow < 1) {
            throw new IllegalStateException("api.rate-limit.requests-per-window must be positive");
        }
        if (window == null || window.isZero() || window.isNegative()) {
            throw new IllegalStateException("api.rate-limit.window must be a positive duration");
        }
    }
}
