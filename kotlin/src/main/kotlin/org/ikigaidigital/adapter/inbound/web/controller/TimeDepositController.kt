package org.ikigaidigital.adapter.inbound.web.controller

import org.ikigaidigital.adapter.inbound.web.api.TimeDepositsApi
import org.ikigaidigital.adapter.inbound.web.api.model.TimeDepositDto
import org.ikigaidigital.adapter.inbound.web.mapper.toDto
import org.ikigaidigital.application.port.inbound.GetAllTimeDepositsUseCase
import org.ikigaidigital.application.port.inbound.UpdateAllBalancesUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
class TimeDepositController(
    private val updateAllBalancesUseCase: UpdateAllBalancesUseCase,
    private val getAllTimeDepositsUseCase: GetAllTimeDepositsUseCase,
) : TimeDepositsApi {
    override fun updateAllBalances(asOfDate: LocalDate?): ResponseEntity<Unit> {
        updateAllBalancesUseCase.updateAllBalances(asOfDate ?: LocalDate.now())
        return ResponseEntity.noContent().build()
    }

    override fun getAllTimeDeposits(): ResponseEntity<List<TimeDepositDto>> = ResponseEntity
        .ok(getAllTimeDepositsUseCase.getAllTimeDeposits().map { overview -> overview.toDto() })
}
