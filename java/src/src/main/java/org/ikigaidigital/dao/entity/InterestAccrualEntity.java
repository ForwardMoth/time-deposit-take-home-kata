package org.ikigaidigital.dao.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;

/** Persistence record that makes one deposit accrual unique per calendar month. */
@Entity
@Table(name = "interest_accruals", uniqueConstraints =
    @UniqueConstraint(name = "uk_interest_accrual_deposit_period", columnNames = {"deposit_id", "accrual_period"}))
@Getter
public class InterestAccrualEntity {
    /** Primary key of the accrual record. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Deposit that received the monthly accrual. */
    private Integer depositId;

    /** UTC calendar month in which the accrual was applied. */
    private String accrualPeriod;

    protected InterestAccrualEntity() { }

    public InterestAccrualEntity(Integer depositId, String accrualPeriod) {
        this.depositId = depositId;
        this.accrualPeriod = accrualPeriod;
    }
}
