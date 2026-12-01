package org.ikigaidigital.timedeposit.client;

import java.util.Objects;

import org.ikigaidigital.dto.PageResponse;
import org.ikigaidigital.dto.TimeDepositPageRequest;
import org.ikigaidigital.dto.TimeDepositView;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

/** Java client for reading time deposits and requesting a monthly balance update. */
public final class TimeDepositRestClient {
    private static final String DEPOSITS_PATH = "/api/time-deposits";
    private static final String UPDATE_BALANCES_PATH = "/api/time-deposits/update-balances";

    private final RestClient restClient;

    /** Creates a client for an application base URL such as {@code https://deposits.example.com}. */
    public TimeDepositRestClient(String baseUrl) {
        this(RestClient.builder().baseUrl(Objects.requireNonNull(baseUrl, "baseUrl must not be null")).build());
    }

    /** Creates a client using a caller-configured Spring {@link RestClient}. */
    public TimeDepositRestClient(RestClient restClient) {
        this.restClient = Objects.requireNonNull(restClient, "restClient must not be null");
    }

    /** Gets a page of deposits and their withdrawals. */
    public PageResponse<TimeDepositView> getTimeDeposits(int page, int size) {
        return getTimeDeposits(new TimeDepositPageRequest(page, size));
    }

    /** Gets a page of deposits using the shared API request contract. */
    public PageResponse<TimeDepositView> getTimeDeposits(TimeDepositPageRequest pageRequest) {
        return restClient.get()
            .uri(uriBuilder -> uriBuilder.path(DEPOSITS_PATH)
                .queryParam("page", pageRequest.getPage())
                .queryParam("size", pageRequest.getSize())
                .build())
            .retrieve()
            .body(new ParameterizedTypeReference<>() { });
    }

    /** Requests the monthly balance update. The API operation has no request body. */
    public void updateBalances() {
        restClient.post().uri(UPDATE_BALANCES_PATH).retrieve().toBodilessEntity();
    }
}
