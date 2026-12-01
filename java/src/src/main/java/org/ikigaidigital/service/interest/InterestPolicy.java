package org.ikigaidigital.service.interest;

import java.math.BigDecimal;

import org.ikigaidigital.model.PlanType;
import org.ikigaidigital.model.TimeDeposit;

/** Calculates one month's interest and plan eligibility for a single deposit plan. */
public interface InterestPolicy {
    PlanType planType();

    /**
     * Calculates one monthly accrual for the supplied deposit.
     * The plan rates are interpreted as nominal annual rates and divided by twelve.
     */
    BigDecimal calculateInterest(TimeDeposit deposit);
}
