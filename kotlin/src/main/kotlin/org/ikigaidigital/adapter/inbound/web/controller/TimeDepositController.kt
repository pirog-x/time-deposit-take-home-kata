package org.ikigaidigital.adapter.inbound.web.controller

import org.ikigaidigital.adapter.inbound.web.api.TimeDepositsApi
import org.ikigaidigital.application.port.inbound.UpdateAllBalancesUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
class TimeDepositController(
    private val updateAllBalancesUseCase: UpdateAllBalancesUseCase,
) : TimeDepositsApi {
    override fun updateAllBalances(asOfDate: LocalDate?): ResponseEntity<Unit> {
        updateAllBalancesUseCase.updateAllBalances(asOfDate ?: LocalDate.now())
        return ResponseEntity.noContent().build()
    }
}
