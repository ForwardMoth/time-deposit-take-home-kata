package org.ikigaidigital.dao.adapter;

import java.util.List;

import org.ikigaidigital.dao.entity.DepositEntity;
import org.ikigaidigital.dao.entity.WithdrawalEntity;
import org.ikigaidigital.dto.TimeDepositView;
import org.ikigaidigital.dto.WithdrawalView;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Maps persistence entities to the shared API response models. */
@Mapper(componentModel = "spring")
public interface DepositMapper {
    /** Maps a deposit and its separately loaded withdrawals to an API view. */
    @Mapping(target = "id", source = "deposit.id")
    @Mapping(target = "planType", source = "deposit.planType")
    @Mapping(target = "balance", source = "deposit.balance")
    @Mapping(target = "days", source = "deposit.days")
    @Mapping(target = "withdrawals", source = "withdrawals")
    TimeDepositView toView(DepositEntity deposit, List<WithdrawalEntity> withdrawals);

    /** Maps a withdrawal entity to its shared API view. */
    WithdrawalView toView(WithdrawalEntity withdrawal);
}
