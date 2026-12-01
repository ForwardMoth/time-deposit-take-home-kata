package org.ikigaidigital.config;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApiRateLimitPropertiesTest {
    @Test
    void rejectsNonPositiveRequestLimit() {
        ApiRateLimitProperties properties = new ApiRateLimitProperties();
        properties.setRequestsPerWindow(0);

        assertThatThrownBy(properties::validate)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("requests-per-window must be positive");
    }

    @Test
    void rejectsNonPositiveWindow() {
        ApiRateLimitProperties properties = new ApiRateLimitProperties();
        properties.setWindow(Duration.ZERO);

        assertThatThrownBy(properties::validate)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("window must be a positive duration");
    }
}
