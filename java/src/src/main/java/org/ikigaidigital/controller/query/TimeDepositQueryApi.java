package org.ikigaidigital.controller.query;

import org.ikigaidigital.dto.PageResponse;
import org.ikigaidigital.dto.TimeDepositPageRequest;
import org.ikigaidigital.dto.TimeDepositView;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springdoc.core.annotations.ParameterObject;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/** OpenAPI contract for time deposit query endpoints. */
@Tag(name = "Time deposits: queries", description = "Read-only operations for time deposits")
public interface TimeDepositQueryApi {
    /** Returns one page of deposits with their withdrawal history. */
    @GetMapping
    @Operation(operationId = "getTimeDeposits", summary = "Get a page of time deposits",
        description = "Returns deposits ordered by ID, including their withdrawal history. "
            + "Page numbering starts at zero; page size must be from 1 to 100.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Page retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Page or size is invalid",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "429", description = "Rate limit exceeded",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
        @ApiResponse(responseCode = "500", description = "Unexpected server error",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    PageResponse<TimeDepositView> getPage(@ParameterObject @ModelAttribute TimeDepositPageRequest request);
}
