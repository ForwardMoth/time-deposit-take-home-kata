package org.ikigaidigital.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.ikigaidigital.model.PlanType;
import org.ikigaidigital.model.TimeDeposit;
import org.ikigaidigital.service.interest.InterestPolicy;
import org.springframework.stereotype.Service;

/** Applies each deposit plan's registered policy and rounds accrued interest to currency precision. */
@Service
public class TimeDepositCalculator {
    private static final int CURRENCY_SCALE = 2;

    private final Map<PlanType, InterestPolicy> interestPolicies;

    /** Builds a plan lookup once from the policy beans discovered by Spring. */
    public TimeDepositCalculator(List<InterestPolicy> interestPolicies) {
        this.interestPolicies = interestPolicies.stream()
            .collect(Collectors.toUnmodifiableMap(InterestPolicy::planType, Function.identity()));
    }

    public void updateBalance(List<TimeDeposit> deposits) {
        deposits.forEach(this::applyMonthlyInterest);
    }

    private void applyMonthlyInterest(TimeDeposit deposit) {
        // Round the accrual before adding it so the updated balance keeps the database's two-decimal precision.
        BigDecimal interest = interestPolicyFor(deposit.getPlanType()).calculateInterest(deposit)
            .setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
        deposit.setBalance(deposit.getBalance().add(interest));
    }

    private InterestPolicy interestPolicyFor(PlanType planType) {
        return Optional.ofNullable(interestPolicies.get(planType))
            .orElseThrow(() -> new IllegalStateException("No interest policy registered for " + planType));
    }
}
