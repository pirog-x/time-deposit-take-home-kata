package org.ikigaidigital.application.service

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.TimeDepositCalculator
import org.ikigaidigital.application.port.inbound.UpdateAllBalancesUseCase
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.junit.jupiter.api.Test
import java.time.LocalDate

class UpdateAllBalancesServiceTest {
    @Test
    fun `saves calculated balances and interest dates for the requested date`() {
        // Arrange
        val asOfDate = LocalDate.of(2024, 2, 15)
        val previousInterestDate = LocalDate.of(2024, 1, 15)
        val deposits = listOf(
            TimeDeposit(1, "basic", 1000.00, asOfDate.minusDays(31)),
            TimeDeposit(2, "student", 1000.00, asOfDate.minusDays(31)),
            TimeDeposit(3, "premium", 1000.00, asOfDate.minusDays(45), previousInterestDate),
        )
        val repository = RecordingTimeDepositRepository(deposits)
        val useCase: UpdateAllBalancesUseCase = UpdateAllBalancesService(repository, TimeDepositCalculator())

        // Act
        useCase.updateAllBalances(asOfDate)

        // Assert
        assertThat(repository.savedDeposits).containsExactly(
            TimeDeposit(1, "basic", 1000.83, asOfDate.minusDays(31), asOfDate),
            TimeDeposit(2, "student", 1002.50, asOfDate.minusDays(31), asOfDate),
            TimeDeposit(3, "premium", 1000.00, asOfDate.minusDays(45), previousInterestDate),
        )
    }

    @Test
    fun `handles an empty repository`() {
        // Arrange
        val repository = RecordingTimeDepositRepository(emptyList())
        val useCase: UpdateAllBalancesUseCase = UpdateAllBalancesService(repository, TimeDepositCalculator())

        // Act
        useCase.updateAllBalances(LocalDate.of(2024, 2, 15))

        // Assert
        assertThat(repository.savedDeposits).isNotNull().isEmpty()
    }

    private class RecordingTimeDepositRepository(
        private val deposits: List<TimeDeposit>,
    ) : TimeDepositRepository {
        var savedDeposits: List<TimeDeposit>? = null

        override fun findAll(): List<TimeDeposit> = deposits

        override fun saveBalances(deposits: List<TimeDeposit>) {
            savedDeposits = deposits.map { it.copy() }
        }
    }
}
