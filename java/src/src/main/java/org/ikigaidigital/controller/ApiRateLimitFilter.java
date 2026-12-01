package org.ikigaidigital.controller;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.ikigaidigital.config.ApiRateLimitProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import lombok.RequiredArgsConstructor;

/** Limits API requests per client address using Resilience4j rate limiters. */
@Component
@RequiredArgsConstructor
public class ApiRateLimitFilter extends OncePerRequestFilter {
    private final ApiRateLimitProperties properties;
    private final ObjectMapper objectMapper;
    private final Cache<String, RateLimiter> clientLimiters = Caffeine.newBuilder()
        .maximumSize(10_000)
        .expireAfterAccess(Duration.ofHours(1))
        .build();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        if (!properties.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientAddress = request.getRemoteAddr();
        RateLimiter limiter = clientLimiters.get(clientAddress, this::createRateLimiter);
        if (limiter.acquirePermission()) {
            filterChain.doFilter(request, response);
            return;
        }

        writeRateLimitResponse(request, response);
    }

    private RateLimiter createRateLimiter(String clientAddress) {
        RateLimiterConfig config = RateLimiterConfig.custom()
            .limitForPeriod(properties.getRequestsPerWindow())
            .limitRefreshPeriod(properties.getWindow())
            .timeoutDuration(Duration.ZERO)
            .build();
        return RateLimiter.of(clientAddress, config);
    }

    private void writeRateLimitResponse(HttpServletRequest request, HttpServletResponse response) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.TOO_MANY_REQUESTS,
            "Request limit exceeded. Retry after the current rate limit window."
        );
        problem.setTitle("Too Many Requests");
        problem.setInstance(URI.create(request.getRequestURI()));

        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setHeader("Retry-After", String.valueOf(Math.max(1, properties.getWindow().toSeconds())));
        objectMapper.writeValue(response.getOutputStream(), problem);
    }
}
