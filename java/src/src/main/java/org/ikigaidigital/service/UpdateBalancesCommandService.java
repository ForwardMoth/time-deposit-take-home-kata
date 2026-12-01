package org.ikigaidigital.service;

import java.time.ZoneOffset;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;

import org.ikigaidigital.model.TimeDeposit;
import org.ikigaidigital.port.TimeDepositCommandPort;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

/** Handles the write side of the time deposit API. */
@Service
@RequiredArgsConstructor
public class UpdateBalancesCommandService {
    private final TimeDepositCommandPort commandPort;
    private final TimeDepositCalculator calculator;

    /**
     * Applies interest to each deposit at most once in the current UTC calendar month.
     *
     * <p>Deposit rows are locked before checking the accrual ledger. This makes concurrent
     * requests serialize, while the transaction keeps balance updates and ledger records
     * atomic: either both are committed or neither is.</p>
     */
    @Transactional
    @CacheEvict(cacheNames = "timeDepositPages", allEntries = true)
    public void updateBalances() {
        // Use the UTC month as the idempotency key for this monthly accrual run.
        String period = YearMonth.now(ZoneOffset.UTC).toString();

        // Lock deposits before reading the ledger so another request cannot accrue them concurrently.
        List<TimeDeposit> deposits = commandPort.findAllForUpdate();
        Set<Integer> accruedIds = commandPort.findAccruedDepositIds(period);

        // Exclude deposits that already have a ledger record for this month.
        List<TimeDeposit> pending = deposits.stream().filter(deposit -> !accruedIds.contains(deposit.getId())).toList();

        // Calculate only pending balances, then persist both results in the surrounding transaction.
        calculator.updateBalance(pending);
        commandPort.saveBalances(pending);
        commandPort.recordAccruals(period, pending);
    }
}
