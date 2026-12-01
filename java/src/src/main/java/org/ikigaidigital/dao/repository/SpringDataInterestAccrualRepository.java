package org.ikigaidigital.dao.repository;

import java.util.List;

import org.ikigaidigital.dao.entity.InterestAccrualEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for monthly idempotency records. */
public interface SpringDataInterestAccrualRepository extends JpaRepository<InterestAccrualEntity, Long> {
    List<InterestAccrualEntity> findByAccrualPeriod(String accrualPeriod);
}
