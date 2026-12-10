package org.ikigaidigital.application.service

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.ikigaidigital.application.port.outbound.WithdrawalRepository
import org.ikigaidigital.domain.model.Withdrawal
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class GetAllTimeDepositsServiceTest {
    @Test
    fun `groups withdrawals by deposit and leaves deposits without withdrawals empty`() {
        // Arrange
        val openedDate = LocalDate.of(2025, 1, 1)
        val basicDeposit = TimeDeposit(1, "basic", 10000.00, openedDate)
        val studentDeposit = TimeDeposit(2, "student", 5000.00, openedDate)
        val premiumDeposit = TimeDeposit(3, "premium", 2000.00, openedDate)
        val firstBasicWithdrawal = Withdrawal(1, 1, BigDecimal("100.00"), LocalDate.of(2026, 1, 15))
        val premiumWithdrawal = Withdrawal(2, 3, BigDecimal("50.00"), LocalDate.of(2026, 2, 1))
        val secondBasicWithdrawal = Withdrawal(3, 1, BigDecimal("25.00"), LocalDate.of(2026, 3, 1))
        val depositRepository = StubTimeDepositRepository(listOf(basicDeposit, studentDeposit, premiumDeposit))
        val useCase = GetAllTimeDepositsService(
            depositRepository,
            StubWithdrawalRepository(listOf(firstBasicWithdrawal, premiumWithdrawal, secondBasicWithdrawal)),
        )

        // Act
        val result = useCase.getAllTimeDeposits()

        // Assert
        assertThat(result.map { it.deposit }).containsExactly(basicDeposit, studentDeposit, premiumDeposit)
        assertThat(result[0].withdrawals).containsExactly(firstBasicWithdrawal, secondBasicWithdrawal)
        assertThat(result[1].withdrawals).isEmpty()
        assertThat(result[2].withdrawals).containsExactly(premiumWithdrawal)
        assertThat(depositRepository.savedDeposits).isNull()
    }

    @Test
    fun `returns an empty list when there are no deposits`() {
        // Arrange
        val useCase = GetAllTimeDepositsService(
            StubTimeDepositRepository(emptyList()),
            StubWithdrawalRepository(emptyList()),
        )

        // Act
        val result = useCase.getAllTimeDeposits()

        // Assert
        assertThat(result).isEmpty()
    }

    private class StubTimeDepositRepository(
        private val storedDeposits: List<TimeDeposit>,
    ) : TimeDepositRepository {
        var savedDeposits: List<TimeDeposit>? = null

        override fun findAll(): List<TimeDeposit> = storedDeposits

        override fun saveBalances(deposits: List<TimeDeposit>) {
            savedDeposits = deposits.map { it.copy() }
        }
    }

    private class StubWithdrawalRepository(
        private val storedWithdrawals: List<Withdrawal>,
    ) : WithdrawalRepository {
        override fun findAll(): List<Withdrawal> = storedWithdrawals
    }
}
