package org.ikigaidigital.service.interest;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.ikigaidigital.model.PlanType;
import org.ikigaidigital.model.TimeDeposit;
import org.springframework.stereotype.Component;

/** Calculates monthly interest for eligible basic deposits. */
@Component
public class BasicInterestPolicy implements InterestPolicy {
    private static final BigDecimal ANNUAL_RATE = new BigDecimal("0.01");
    private static final BigDecimal MONTHS_PER_YEAR = BigDecimal.valueOf(12);

    @Override
    public PlanType planType() {
        return PlanType.BASIC;
    }

    @Override
    public BigDecimal calculateInterest(TimeDeposit deposit) {
        if (deposit.getDays() <= 30) {
            return BigDecimal.ZERO;
        }
        return deposit.getBalance().multiply(ANNUAL_RATE).divide(MONTHS_PER_YEAR, 2, RoundingMode.HALF_UP);
    }
}
