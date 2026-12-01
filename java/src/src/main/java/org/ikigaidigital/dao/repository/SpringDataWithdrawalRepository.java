package org.ikigaidigital.dao.repository;

import java.util.List;

import org.ikigaidigital.dao.entity.WithdrawalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for withdrawal history associated with a deposit page. */
public interface SpringDataWithdrawalRepository extends JpaRepository<WithdrawalEntity, Integer> {
    List<WithdrawalEntity> findByTimeDeposit_IdIn(List<Integer> depositIds);
}
