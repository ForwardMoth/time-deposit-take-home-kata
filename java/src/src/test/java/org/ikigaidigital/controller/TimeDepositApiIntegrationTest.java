package org.ikigaidigital.controller;

import java.math.BigDecimal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.ikigaidigital.TimeDepositApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fasterxml.jackson.databind.JsonNode;

import static org.assertj.core.api.Assertions.assertThat;

/** End-to-end tests for the HTTP adapters and PostgreSQL persistence. */
@Testcontainers
@SpringBootTest(classes = TimeDepositApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TimeDepositApiIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TestRestTemplate http;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/deposit_with_withdrawal.sql"})
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getsDepositsAndTheirWithdrawals() {
        var response = http.getForEntity("/api/time-deposits?page=0&size=20", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode page = response.getBody();
        Assertions.assertNotNull(page);
        assertThat(page.get("page").asInt()).isZero();
        assertThat(page.get("size").asInt()).isEqualTo(20);
        assertThat(page.get("totalElements").asInt()).isEqualTo(1);
        JsonNode deposit = page.get("content").get(0);
        assertThat(deposit.get("id").asInt()).isEqualTo(1);
        assertThat(deposit.get("planType").asText()).isEqualTo("basic");
        assertThat(new BigDecimal(deposit.get("balance").asText())).isEqualByComparingTo("1200.00");
        assertThat(deposit.get("days").asInt()).isEqualTo(31);
        assertThat(deposit.get("withdrawals").get(0).get("id").asInt()).isEqualTo(10);
        assertThat(new BigDecimal(deposit.get("withdrawals").get(0).get("amount").asText()))
            .isEqualByComparingTo("25.50");
        assertThat(deposit.get("withdrawals").get(0).get("date").asText()).isEqualTo("2026-01-10");
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/basic_deposit.sql"})
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void updatesBalancesThroughTheApi() {
        // The update endpoint has no request body; it applies the command to all stored deposits.
        var response = http.postForEntity("/api/time-deposits/update-balances", null, Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        var afterUpdate = http.getForEntity("/api/time-deposits?page=0&size=20", JsonNode.class);
        Assertions.assertNotNull(afterUpdate.getBody());
        assertThat(new BigDecimal(afterUpdate.getBody().get("content").get(0).get("balance").asText()))
            .isEqualByComparingTo("1201.00");
        assertThat(afterUpdate.getBody().get("totalElements").asInt()).isEqualTo(1);
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/basic_deposit.sql"})
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void repeatedMonthlyUpdateDoesNotApplyInterestTwiceAndEvictsQueryCache() {
        var initial = http.getForEntity("/api/time-deposits?page=0&size=20", JsonNode.class);
        Assertions.assertNotNull(initial.getBody());
        assertThat(new BigDecimal(initial.getBody().get("content").get(0).get("balance").asText()))
            .isEqualByComparingTo("1200.00");

        http.postForEntity("/api/time-deposits/update-balances", null, Void.class);
        http.postForEntity("/api/time-deposits/update-balances", null, Void.class);

        var afterUpdate = http.getForEntity("/api/time-deposits?page=0&size=20", JsonNode.class);
        Assertions.assertNotNull(afterUpdate.getBody());
        assertThat(new BigDecimal(afterUpdate.getBody().get("content").get(0).get("balance").asText()))
            .isEqualByComparingTo("1201.00");
    }

    @Test
    @Sql(scripts = "/sql/cleanup.sql")
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void getSupportsEmptyPagesAndRejectsInvalidPageSizes() {
        var emptyPage = http.getForEntity("/api/time-deposits?page=2&size=1", JsonNode.class);
        assertThat(emptyPage.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertNotNull(emptyPage.getBody());
        assertThat(emptyPage.getBody().get("content")).isEmpty();

        var invalidPage = http.getForEntity("/api/time-deposits?page=-1&size=20", JsonNode.class);
        assertThat(invalidPage.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
