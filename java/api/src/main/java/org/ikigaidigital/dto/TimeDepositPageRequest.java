package org.ikigaidigital.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Shared query contract for requesting a page of time deposits. */
@Schema(description = "Pagination parameters for the time deposit query")
public class TimeDepositPageRequest {
    @Schema(description = "Zero-based page index", example = "0", minimum = "0")
    private int page;

    @Schema(description = "Page size, from 1 to 100", example = "20", defaultValue = "20",
        minimum = "1", maximum = "100")
    private int size = 20;

    public TimeDepositPageRequest() { }

    public TimeDepositPageRequest(int page, int size) {
        this.page = page;
        this.size = size;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}
