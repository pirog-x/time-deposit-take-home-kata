package org.ikigaidigital.application.port.inbound

interface GetAllTimeDepositsUseCase {
    fun getAllTimeDeposits(): List<TimeDepositOverview>
}
