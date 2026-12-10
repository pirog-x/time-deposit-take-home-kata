package org.ikigaidigital.application.service

import org.ikigaidigital.TimeDepositCalculator
import org.ikigaidigital.application.port.inbound.UpdateAllBalancesUseCase
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class UpdateAllBalancesService(
    private val timeDepositRepository: TimeDepositRepository,
    private val calculator: TimeDepositCalculator,
) : UpdateAllBalancesUseCase {
    @Transactional
    override fun updateAllBalances(asOfDate: LocalDate) {
        val deposits = timeDepositRepository.findAll()
        calculator.updateBalance(deposits, asOfDate)
        timeDepositRepository.saveBalances(deposits)
    }
}
