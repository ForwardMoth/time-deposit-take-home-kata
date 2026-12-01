package org.ikigaidigital.dao.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** JPA entity for a withdrawal linked to a time deposit. */
@Entity
@Table(name = "withdrawals")
public class WithdrawalEntity {
    /** Primary key of the withdrawal. */
    @Id
    private Integer id;

    /** Amount removed from the deposit. */
    private BigDecimal amount;

    /** Calendar date when the withdrawal was made. */
    private LocalDate date;

    /** Deposit from which this amount was withdrawn. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "time_deposit_id", nullable = false)
    private DepositEntity timeDeposit;

    protected WithdrawalEntity() { }

    public Integer getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public DepositEntity getTimeDeposit() {
        return timeDeposit;
    }

}
