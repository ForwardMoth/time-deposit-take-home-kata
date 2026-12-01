package org.ikigaidigital.dao.adapter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.ikigaidigital.dao.entity.DepositEntity;
import org.ikigaidigital.dao.entity.WithdrawalEntity;
import org.ikigaidigital.dao.repository.SpringDataDepositRepository;
import org.ikigaidigital.dao.repository.SpringDataWithdrawalRepository;
import org.ikigaidigital.dto.TimeDepositView;
import org.ikigaidigital.port.TimeDepositQueryPort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

/** PostgreSQL read adapter for paged time deposit queries. */
@Repository
@RequiredArgsConstructor
public class DepositQueryAdapter implements TimeDepositQueryPort {
    private final SpringDataDepositRepository deposits;
    private final SpringDataWithdrawalRepository withdrawals;
    private final DepositMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Page<TimeDepositView> findPage(Pageable pageable) {
        Page<DepositEntity> page = deposits.findAll(pageable);
        List<Integer> ids = page.getContent().stream().map(DepositEntity::getId).toList();
        // Fetch withdrawals for this page in one query instead of triggering one lazy query per deposit.
        Map<Integer, List<WithdrawalEntity>> withdrawalsByDeposit = withdrawals
            .findByTimeDeposit_IdIn(ids).stream()
            .collect(Collectors.groupingBy(withdrawal -> withdrawal.getTimeDeposit().getId()));
        return page.map(deposit -> mapper.toView(deposit,
            withdrawalsByDeposit.getOrDefault(deposit.getId(), List.of())));
    }
}
