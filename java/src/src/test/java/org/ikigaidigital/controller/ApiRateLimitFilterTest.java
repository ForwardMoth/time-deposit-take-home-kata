package org.ikigaidigital.controller;

import java.time.Duration;

import org.ikigaidigital.config.ApiRateLimitProperties;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

class ApiRateLimitFilterTest {
    @Test
    void rejectsRequestsOverTheConfiguredClientLimit() throws Exception {
        ApiRateLimitProperties properties = new ApiRateLimitProperties();
        properties.setRequestsPerWindow(1);
        properties.setWindow(Duration.ofMinutes(1));
        ApiRateLimitFilter filter = new ApiRateLimitFilter(properties, new ObjectMapper());

        filter.doFilter(request(), new MockHttpServletResponse(), new MockFilterChain());

        MockHttpServletResponse limitedResponse = new MockHttpServletResponse();
        filter.doFilter(request(), limitedResponse, new MockFilterChain());

        assertThat(limitedResponse.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
        assertThat(limitedResponse.getHeader("Retry-After")).isEqualTo("60");
        assertThat(limitedResponse.getContentType()).startsWith(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
    }

    @Test
    void allowsRequestsWhenDisabled() throws Exception {
        ApiRateLimitProperties properties = new ApiRateLimitProperties();
        properties.setEnabled(false);
        ApiRateLimitFilter filter = new ApiRateLimitFilter(properties, new ObjectMapper());
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request(), response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    void doesNotLimitNonApiPaths() throws Exception {
        ApiRateLimitProperties properties = new ApiRateLimitProperties();
        properties.setRequestsPerWindow(1);
        ApiRateLimitFilter filter = new ApiRateLimitFilter(properties, new ObjectMapper());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/swagger-ui/index.html");

        MockHttpServletResponse firstResponse = new MockHttpServletResponse();
        MockHttpServletResponse secondResponse = new MockHttpServletResponse();
        filter.doFilter(request, firstResponse, new MockFilterChain());
        filter.doFilter(request, secondResponse, new MockFilterChain());

        assertThat(firstResponse.getStatus()).isEqualTo(HttpStatus.OK.value());
        assertThat(secondResponse.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    private MockHttpServletRequest request() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/time-deposits");
        request.setRemoteAddr("192.0.2.10");
        return request;
    }
}
