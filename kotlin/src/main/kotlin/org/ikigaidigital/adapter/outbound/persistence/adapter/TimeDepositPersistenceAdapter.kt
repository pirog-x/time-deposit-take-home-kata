package org.ikigaidigital.adapter.outbound.persistence.adapter

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.adapter.outbound.persistence.mapper.toBalanceColumn
import org.ikigaidigital.adapter.outbound.persistence.mapper.toDomain
import org.ikigaidigital.adapter.outbound.persistence.repository.TimeDepositJpaRepository
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Component

@Component
class TimeDepositPersistenceAdapter(
    private val jpaRepository: TimeDepositJpaRepository,
) : TimeDepositRepository {
    override fun findAll(): List<TimeDeposit> = jpaRepository.findAll(Sort.by("id")).map { it.toDomain() }

    override fun saveBalances(deposits: List<TimeDeposit>) {
        val depositsById = deposits.associateBy { it.id }
        val entities = jpaRepository.findAllById(depositsById.keys)
        entities.forEach { entity ->
            val deposit = depositsById.getValue(entity.id)
            entity.balance = deposit.balance.toBalanceColumn()
            entity.lastInterestAppliedDate = deposit.lastInterestAppliedDate
        }
        jpaRepository.saveAll(entities)
    }
}
