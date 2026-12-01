package org.ikigaidigital.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.ikigaidigital.model.PlanType;
import org.ikigaidigital.model.TimeDeposit;
import org.ikigaidigital.service.interest.InterestPolicy;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/** Applies the calculation supplied by the policy registered for each deposit plan. */
@Service
@RequiredArgsConstructor
public class TimeDepositCalculator {
    private static final int CURRENCY_SCALE = 2;

    private final List<InterestPolicy> interestPolicies;

    public void updateBalance(List<TimeDeposit> deposits) {
        deposits.forEach(this::applyMonthlyInterest);
    }

    private void applyMonthlyInterest(TimeDeposit deposit) {
        BigDecimal interest = interestPolicyFor(deposit.getPlanType()).calculateInterest(deposit)
            .setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
        deposit.setBalance(deposit.getBalance().add(interest));
    }

    private InterestPolicy interestPolicyFor(PlanType planType) {
        return interestPolicies.stream()
            .filter(policy -> policy.planType() == planType)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No interest policy registered for " + planType));
    }
}
