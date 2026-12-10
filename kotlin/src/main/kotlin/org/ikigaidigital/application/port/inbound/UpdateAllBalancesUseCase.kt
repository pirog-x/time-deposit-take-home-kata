package org.ikigaidigital.application.port.inbound

import java.time.LocalDate

interface UpdateAllBalancesUseCase {
    fun updateAllBalances(asOfDate: LocalDate = LocalDate.now())
}
