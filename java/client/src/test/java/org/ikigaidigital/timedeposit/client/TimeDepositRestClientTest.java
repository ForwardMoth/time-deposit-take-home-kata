package org.ikigaidigital.timedeposit.client;

import java.math.BigDecimal;

import org.ikigaidigital.dto.TimeDepositPageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TimeDepositRestClientTest {
    private static final String BASE_URL = "http://time-deposit.test";

    @Test
    void getsPagedDepositsUsingTheSharedResponseContract() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        TimeDepositRestClient client = new TimeDepositRestClient(builder.build());
        server.expect(requestTo(BASE_URL + "/api/time-deposits?page=1&size=2"))
            .andExpect(method(HttpMethod.GET))
            .andRespond(withSuccess("""
                {
                  "content": [{"id": 7, "planType": "basic", "balance": 1201.00, "days": 31, "withdrawals": []}],
                  "page": 1,
                  "size": 2,
                  "totalElements": 3,
                  "totalPages": 2
                }
                """, MediaType.APPLICATION_JSON));

        var page = client.getTimeDeposits(new TimeDepositPageRequest(1, 2));

        assertThat(page.page()).isEqualTo(1);
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.totalElements()).isEqualTo(3);
        assertThat(page.content()).singleElement().satisfies(deposit -> {
            assertThat(deposit.id()).isEqualTo(7);
            assertThat(deposit.balance()).isEqualByComparingTo(new BigDecimal("1201.00"));
        });
        server.verify();
    }

    @Test
    void postsBalanceUpdateWithoutARequestBody() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        TimeDepositRestClient client = new TimeDepositRestClient(builder.build());
        server.expect(requestTo(BASE_URL + "/api/time-deposits/update-balances"))
            .andExpect(method(HttpMethod.POST))
            .andRespond(withSuccess());

        client.updateBalances();

        server.verify();
    }
}
