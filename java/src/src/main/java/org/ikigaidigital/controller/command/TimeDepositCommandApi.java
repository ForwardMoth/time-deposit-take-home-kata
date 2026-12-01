package org.ikigaidigital.controller.command;

import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PostMapping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/** OpenAPI contract for time deposit command endpoints. */
@Tag(name = "Time deposits: commands", description = "Balance update operations for time deposits")
public interface TimeDepositCommandApi {
    /** Applies the monthly interest accrual to deposits. */
    @PostMapping("/update-balances")
    @Operation(operationId = "updateTimeDepositBalances", summary = "Apply monthly interest",
        description = "Accrues interest once per deposit per UTC calendar month. Repeating the request "
            + "during the same month is safe. The request has no body.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Monthly update completed; response has no body"),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    void updateBalances();
}
