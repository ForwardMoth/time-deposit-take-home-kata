package org.ikigaidigital.dao.adapter;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.ikigaidigital.dao.entity.DepositEntity;
import org.ikigaidigital.dao.entity.InterestAccrualEntity;
import org.ikigaidigital.dao.repository.SpringDataDepositRepository;
import org.ikigaidigital.dao.repository.SpringDataInterestAccrualRepository;
import org.ikigaidigital.model.PlanType;
import org.ikigaidigital.model.TimeDeposit;
import org.ikigaidigital.port.TimeDepositCommandPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

/** PostgreSQL write adapter for balance updates and monthly accrual records. */
@Repository
@RequiredArgsConstructor
public class DepositCommandAdapter implements TimeDepositCommandPort {
    private final SpringDataDepositRepository deposits;
    private final SpringDataInterestAccrualRepository accruals;

    @Override
    @Transactional
    public List<TimeDeposit> findAllForUpdate() {
        return deposits.findAllForUpdate().stream()
            .map(d -> new TimeDeposit(d.getId(), PlanType.fromValue(d.getPlanType()), d.getBalance(), d.getDays()))
            .toList();
    }

    @Override
    @Transactional
    public void saveBalances(List<TimeDeposit> updated) {
        List<Integer> ids = updated.stream().map(TimeDeposit::getId).toList();
        var entitiesById = deposits.findAllById(ids).stream()
            .collect(Collectors.toMap(DepositEntity::getId, entity -> entity));
        updated.forEach(deposit -> entitiesById.get(deposit.getId()).setBalance(deposit.getBalance()));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Integer> findAccruedDepositIds(String period) {
        return accruals.findByAccrualPeriod(period).stream()
            .map(InterestAccrualEntity::getDepositId).collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public void recordAccruals(String period, List<TimeDeposit> updated) {
        accruals.saveAll(updated.stream().map(deposit -> new InterestAccrualEntity(deposit.getId(), period)).toList());
    }
}
