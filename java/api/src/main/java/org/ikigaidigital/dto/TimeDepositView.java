package org.ikigaidigital.dto;

import java.math.BigDecimal;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/** API view for one deposit, including its withdrawal history. */
@Schema(description = "Time deposit and its withdrawal history")
public record TimeDepositView(
    @Schema(description = "Deposit identifier", example = "1001") int id,
    @Schema(description = "Interest plan", allowableValues = {"basic", "student", "premium"}) String planType,
    @Schema(description = "Current balance", example = "1250.00") BigDecimal balance,
    @Schema(description = "Deposit age in days", example = "90") int days,
    @Schema(description = "Withdrawal history") List<WithdrawalView> withdrawals
) {
}
