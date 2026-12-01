package org.ikigaidigital.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/** API response with page content and navigation metadata. */
@Schema(description = "A page of results with pagination metadata")
public record PageResponse<T>(
    @Schema(description = "Results on this page") List<T> content,
    @Schema(description = "Zero-based page index", example = "0") int page,
    @Schema(description = "Requested page size", example = "20") int size,
    @Schema(description = "Number of matching results across all pages", example = "42") long totalElements,
    @Schema(description = "Number of available pages", example = "3") int totalPages
) {
}
