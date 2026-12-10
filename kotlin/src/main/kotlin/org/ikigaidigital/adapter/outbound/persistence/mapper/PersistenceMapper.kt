package org.ikigaidigital.adapter.outbound.persistence.mapper

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.adapter.outbound.persistence.entity.TimeDepositEntity
import java.math.BigDecimal
import java.math.RoundingMode

internal fun TimeDepositEntity.toDomain() = TimeDeposit(
    id = id,
    planType = planType,
    balance = balance.toDouble(),
    openedDate = openedDate,
    lastInterestAppliedDate = lastInterestAppliedDate,
)

internal fun Double.toBalanceColumn(): BigDecimal = BigDecimal.valueOf(this).setScale(2, RoundingMode.HALF_UP)
