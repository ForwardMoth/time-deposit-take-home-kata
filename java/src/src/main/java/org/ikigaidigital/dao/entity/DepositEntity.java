package org.ikigaidigital.dao.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.Setter;

/** JPA entity for a row in the time_deposits table. */
@Entity
@Table(name = "time_deposits")
public class DepositEntity {
    /** Primary key of the deposit. */
    @Id
    private Integer id;

    /** External identifier of the selected interest plan. */
    private String planType;

    /** Deposit term in calendar days. */
    private Integer days;

    /** Current deposit balance. */
    @Setter
    private BigDecimal balance;

    /** Withdrawals associated with this deposit. */
    @OneToMany(mappedBy = "timeDeposit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<WithdrawalEntity> withdrawals = new ArrayList<>();

    protected DepositEntity() { }

    public Integer getId() {
        return id;
    }

    public String getPlanType() {
        return planType;
    }

    public Integer getDays() {
        return days;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public List<WithdrawalEntity> getWithdrawals() {
        return withdrawals;
    }

}
