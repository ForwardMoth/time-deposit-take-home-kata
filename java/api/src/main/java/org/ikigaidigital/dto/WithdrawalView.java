package org.ikigaidigital.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;

/** API view for one withdrawal. */
@Schema(description = "Withdrawal transaction associated with a deposit")
public record WithdrawalView(
    @Schema(description = "Withdrawal identifier", example = "5001") int id,
    @Schema(description = "Withdrawal amount", example = "25.50") BigDecimal amount,
    @Schema(description = "Date the withdrawal was made", example = "2026-01-10") LocalDate date
) {
}
