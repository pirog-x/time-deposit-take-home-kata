package org.ikigaidigital

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.LocalDate

class TimeDepositCalculatorTest {
    private val calculator = TimeDepositCalculator()
    private val asOfDate = LocalDate.of(2024, 2, 15)

    @ParameterizedTest
    @CsvSource(
        "basic, -1, 1000.00, false",
        "basic, 0, 1000.00, false",
        "basic, 30, 1000.00, false",
        "basic, 31, 1000.83, true",
        "basic, 366, 1000.83, true",
        "student, 30, 1000.00, false",
        "student, 31, 1002.50, true",
        "student, 365, 1002.50, true",
        "student, 366, 1000.00, false",
        "premium, 30, 1000.00, false",
        "premium, 31, 1000.00, false",
        "premium, 45, 1000.00, false",
        "premium, 46, 1004.17, true",
        "unknown, 100, 1000.00, false",
    )
    fun `preserves balances and interest dates at plan boundaries`(
        planType: String,
        age: Long,
        expectedBalance: Double,
        earnsInterest: Boolean,
    ) {
        // Arrange
        val deposit = TimeDeposit(1, planType, 1000.00, asOfDate.minusDays(age))

        // Act
        calculator.updateBalance(listOf(deposit), asOfDate)

        // Assert
        assertThat(deposit.balance).isEqualTo(expectedBalance)
        assertThat(deposit.lastInterestAppliedDate).isEqualTo(if (earnsInterest) asOfDate else null)
    }

    @Test
    fun `preserves the original sample balance`() {
        // Arrange
        val deposit = TimeDeposit(1, "basic", 1234567.00, LocalDate.of(2024, 1, 1))

        // Act
        calculator.updateBalance(listOf(deposit), asOfDate)

        // Assert
        assertThat(deposit.balance).isEqualTo(1235595.81)
        assertThat(deposit.lastInterestAppliedDate).isEqualTo(asOfDate)
    }

    @Test
    fun `records positive interest even when it rounds to zero`() {
        // Arrange
        val deposit = TimeDeposit(1, "basic", 0.01, asOfDate.minusDays(31))

        // Act
        calculator.updateBalance(listOf(deposit), asOfDate)

        // Assert
        assertThat(deposit.balance).isEqualTo(0.01)
        assertThat(deposit.lastInterestAppliedDate).isEqualTo(asOfDate)
    }

    @Test
    fun `keeps previous interest date when no interest is earned`() {
        // Arrange
        val previousDate = asOfDate.minusDays(1)
        val deposit = TimeDeposit(1, "student", 1000.00, asOfDate.minusDays(366), previousDate)

        // Act
        calculator.updateBalance(listOf(deposit), asOfDate)

        // Assert
        assertThat(deposit.balance).isEqualTo(1000.00)
        assertThat(deposit.lastInterestAppliedDate).isEqualTo(previousDate)
    }

    @Test
    fun `updates all deposits using their own plan`() {
        // Arrange
        val deposits = listOf(
            TimeDeposit(1, "basic", 1000.00, asOfDate.minusDays(60)),
            TimeDeposit(2, "student", 1000.00, asOfDate.minusDays(60)),
            TimeDeposit(3, "premium", 1000.00, asOfDate.minusDays(60)),
        )

        // Act
        calculator.updateBalance(deposits, asOfDate)

        // Assert
        assertThat(deposits.map { it.balance }).containsExactly(1000.83, 1002.50, 1004.17)
        assertThat(deposits.map { it.lastInterestAppliedDate }).containsOnly(asOfDate)
    }
}
