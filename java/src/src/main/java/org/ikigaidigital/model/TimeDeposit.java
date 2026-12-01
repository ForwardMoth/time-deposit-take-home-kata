package org.ikigaidigital.model;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

/** A time deposit and the state required to calculate its interest. */
@Getter
public class TimeDeposit {
    private final int id;
    private final PlanType planType;
    @Setter
    private BigDecimal balance;
    private final int days;

    public TimeDeposit(int id, PlanType planType, BigDecimal balance, int days) {
        this.id = id;
        this.planType = planType;
        this.balance = balance;
        this.days = days;
    }

}
