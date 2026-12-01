package org.ikigaidigital.controller.query;

import java.math.BigDecimal;

import org.ikigaidigital.controller.AbstractTimeDepositApiIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;

import com.fasterxml.jackson.databind.JsonNode;

import static org.assertj.core.api.Assertions.assertThat;

/** HTTP integration tests for the time deposit query controller. */
class TimeDepositQueryControllerIntegrationTest extends AbstractTimeDepositApiIntegrationTest {
    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/deposit_with_withdrawal.sql"})
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void returnsDepositsWithWithdrawalHistory() {
        var response = http.getForEntity("/api/time-deposits?page=0&size=20", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode page = response.getBody();
        assertThat(page).isNotNull();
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
    @Sql(scripts = "/sql/cleanup.sql")
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void returnsAnEmptyPageAndUsesDefaultPagination() {
        var response = http.getForEntity("/api/time-deposits", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("page").asInt()).isZero();
        assertThat(response.getBody().get("size").asInt()).isEqualTo(20);
        assertThat(response.getBody().get("content")).isEmpty();
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/paginated_deposits.sql"})
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void returnsOrderedPagesWithAccurateMetadata() {
        var firstPage = http.getForEntity("/api/time-deposits?page=0&size=2", JsonNode.class);
        var secondPage = http.getForEntity("/api/time-deposits?page=1&size=2", JsonNode.class);

        assertThat(firstPage.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(secondPage.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(firstPage.getBody()).isNotNull();
        assertThat(firstPage.getBody().get("content").size()).isEqualTo(2);
        assertThat(firstPage.getBody().get("content").get(0).get("id").asInt()).isEqualTo(1);
        assertThat(firstPage.getBody().get("content").get(1).get("id").asInt()).isEqualTo(2);
        assertThat(firstPage.getBody().get("totalElements").asInt()).isEqualTo(3);
        assertThat(firstPage.getBody().get("totalPages").asInt()).isEqualTo(2);
        assertThat(secondPage.getBody()).isNotNull();
        assertThat(secondPage.getBody().get("page").asInt()).isEqualTo(1);
        assertThat(secondPage.getBody().get("content").get(0).get("id").asInt()).isEqualTo(3);
    }

    @Test
    @Sql(scripts = "/sql/cleanup.sql")
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void rejectsInvalidPaginationParametersAsProblemDetails() {
        var negativePage = http.getForEntity("/api/time-deposits?page=-1&size=20", JsonNode.class);
        var tooSmallPageSize = http.getForEntity("/api/time-deposits?page=0&size=0", JsonNode.class);
        var tooLargePageSize = http.getForEntity("/api/time-deposits?page=0&size=101", JsonNode.class);
        var nonNumericPage = http.getForEntity("/api/time-deposits?page=first&size=20", JsonNode.class);

        assertThat(negativePage.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(tooSmallPageSize.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(tooLargePageSize.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(nonNumericPage.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(nonNumericPage.getBody()).isNotNull();
        assertThat(nonNumericPage.getBody().get("status").asInt()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }
}
