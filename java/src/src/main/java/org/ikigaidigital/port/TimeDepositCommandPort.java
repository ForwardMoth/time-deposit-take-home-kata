package org.ikigaidigital.port;

import java.util.List;
import java.util.Set;

import org.ikigaidigital.model.TimeDeposit;

/** Write-side port for loading deposits to update and persisting their balances. */
public interface TimeDepositCommandPort {
    List<TimeDeposit> findAllForUpdate();

    void saveBalances(List<TimeDeposit> deposits);

    Set<Integer> findAccruedDepositIds(String period);

    void recordAccruals(String period, List<TimeDeposit> deposits);
}
