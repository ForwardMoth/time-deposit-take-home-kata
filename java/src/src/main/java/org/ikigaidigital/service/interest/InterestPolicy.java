package org.ikigaidigital.service.interest;

import java.math.BigDecimal;

import org.ikigaidigital.model.PlanType;
import org.ikigaidigital.model.TimeDeposit;

/** Owns the interest calculation for one deposit plan. */
public interface InterestPolicy {
    PlanType planType();

    BigDecimal calculateInterest(TimeDeposit deposit);
}
