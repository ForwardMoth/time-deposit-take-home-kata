package org.ikigaidigital.controller.command;

import java.math.BigDecimal;

import org.ikigaidigital.controller.AbstractTimeDepositApiIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;

import com.fasterxml.jackson.databind.JsonNode;

import static org.assertj.core.api.Assertions.assertThat;

/** HTTP integration tests for the time deposit command controller. */
class TimeDepositCommandControllerIntegrationTest extends AbstractTimeDepositApiIntegrationTest {
    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/basic_deposit.sql"})
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void appliesInterestThroughTheApi() {
        var response = http.postForEntity("/api/time-deposits/update-balances", null, Void.class);
        var deposits = http.getForEntity("/api/time-deposits?page=0&size=20", JsonNode.class).getBody();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(deposits).isNotNull();
        assertThat(deposits.get("totalElements").asInt()).isEqualTo(1);
        assertThat(new BigDecimal(deposits.get("content").get(0).get("balance").asText()))
            .isEqualByComparingTo("1201.00");
    }

    @Test
    @Sql(scripts = {"/sql/cleanup.sql", "/sql/basic_deposit.sql"})
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void repeatedCommandDoesNotAccrueTwiceAndInvalidatesCachedPages() {
        var initial = http.getForEntity("/api/time-deposits?page=0&size=20", JsonNode.class).getBody();
        assertThat(initial).isNotNull();
        assertThat(new BigDecimal(initial.get("content").get(0).get("balance").asText()))
            .isEqualByComparingTo("1200.00");

        http.postForEntity("/api/time-deposits/update-balances", null, Void.class);
        http.postForEntity("/api/time-deposits/update-balances", null, Void.class);

        var afterUpdate = http.getForEntity("/api/time-deposits?page=0&size=20", JsonNode.class).getBody();
        assertThat(afterUpdate).isNotNull();
        assertThat(new BigDecimal(afterUpdate.get("content").get(0).get("balance").asText()))
            .isEqualByComparingTo("1201.00");
    }
}
