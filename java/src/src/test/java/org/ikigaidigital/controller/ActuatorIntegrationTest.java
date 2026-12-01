package org.ikigaidigital.controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks the health and metrics endpoints used by deployment monitoring. */
class ActuatorIntegrationTest extends AbstractTimeDepositApiIntegrationTest {
    private final HttpClient managementClient = HttpClient.newHttpClient();

    @Test
    void exposesReadinessAndPrometheusMetrics() throws Exception {
        HttpResponse<String> readiness = get("/actuator/health/readiness");
        HttpResponse<String> metrics = get("/actuator/prometheus");

        assertThat(readiness.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(readiness.body()).contains("\"status\":\"UP\"");
        assertThat(metrics.statusCode()).as(metrics.body()).isEqualTo(HttpStatus.OK.value());
        assertThat(metrics.body()).contains("application=\"time-deposit-api\"");
        assertThat(metrics.body()).contains("jvm_memory_used_bytes");
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + managementPort + path))
            .GET()
            .build();
        return managementClient.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
