package org.ikigaidigital.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import org.ikigaidigital.model.PlanType;
import org.ikigaidigital.model.TimeDeposit;
import org.ikigaidigital.service.interest.InterestPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringJUnitConfig(TimeDepositCalculatorTest.InterestPoliciesTestConfiguration.class)
class TimeDepositCalculatorTest {
    @Autowired
    private TimeDepositCalculator calculator;

    @Configuration(proxyBeanMethods = false)
    @ComponentScan(basePackageClasses = InterestPolicy.class)
    @Import(TimeDepositCalculator.class)
    static class InterestPoliciesTestConfiguration { }

    static Stream<Arguments> ineligiblePlanBoundaries() {
        return Stream.of(
            Arguments.of(PlanType.BASIC, 29),
            Arguments.of(PlanType.BASIC, 30),
            Arguments.of(PlanType.STUDENT, 29),
            Arguments.of(PlanType.STUDENT, 30),
            Arguments.of(PlanType.STUDENT, 366),
            Arguments.of(PlanType.PREMIUM, 44),
            Arguments.of(PlanType.PREMIUM, 45)
        );
    }

    static Stream<Arguments> eligiblePlans() {
        return Stream.of(
            Arguments.of(PlanType.BASIC, 31, "1201.00"),
            Arguments.of(PlanType.STUDENT, 31, "1203.00"),
            Arguments.of(PlanType.STUDENT, 364, "1203.00"),
            Arguments.of(PlanType.STUDENT, 365, "1203.00"),
            Arguments.of(PlanType.PREMIUM, 46, "1205.00")
        );
    }

    @ParameterizedTest
    @MethodSource("ineligiblePlanBoundaries")
    void doesNotAccrueInterestOutsidePlanEligibility(PlanType planType, int days) {
        TimeDeposit deposit = deposit(planType, "1200.00", days);

        calculator.updateBalance(List.of(deposit));

        assertThat(deposit.getBalance()).isEqualByComparingTo("1200.00");
    }

    @ParameterizedTest
    @MethodSource("eligiblePlans")
    void appliesConfiguredAnnualRateForEligiblePlan(PlanType planType, int days, String expectedBalance) {
        TimeDeposit deposit = deposit(planType, "1200.00", days);

        calculator.updateBalance(List.of(deposit));

        assertThat(deposit.getBalance()).isEqualByComparingTo(expectedBalance);
    }

    @Test
    void roundsMonthlyInterestToTwoDecimalPlacesHalfUp() {
        TimeDeposit deposit = deposit(PlanType.BASIC, "1000.00", 31);

        calculator.updateBalance(List.of(deposit));

        assertThat(deposit.getBalance()).isEqualByComparingTo("1000.83");
    }

    @Test
    void parsesPlanValueWithoutCaseSensitivity() {
        assertThat(PlanType.fromValue("basic")).isEqualTo(PlanType.BASIC);
        assertThat(PlanType.fromValue("PREMIUM")).isEqualTo(PlanType.PREMIUM);
    }

    @Test
    void rejectsUnknownPlanValue() {
        assertThatThrownBy(() -> PlanType.fromValue("unknown"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    private TimeDeposit deposit(PlanType type, String balance, int days) {
        return new TimeDeposit(1, type, new BigDecimal(balance), days);
    }
}
