package org.ikigaidigital.dao.repository;

import java.util.List;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.ikigaidigital.dao.entity.DepositEntity;
import org.springframework.data.jpa.repository.Query;

/** Spring Data access used by the PostgreSQL persistence adapter. */
public interface SpringDataDepositRepository extends JpaRepository<DepositEntity, Integer> {
    Page<DepositEntity> findAll(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DepositEntity d")
    List<DepositEntity> findAllForUpdate();
}
