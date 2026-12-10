package org.ikigaidigital.adapter.outbound.persistence

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.PostgresTestConfiguration
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.application.port.inbound.UpdateAllBalancesUseCase
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import java.math.BigDecimal
import java.time.LocalDate

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfiguration::class)
class TimeDepositPersistenceIT {
    @Autowired
    private lateinit var repository: TimeDepositRepository

    @Autowired
    private lateinit var updateAllBalances: UpdateAllBalancesUseCase

    @Autowired
    private lateinit var jdbc: JdbcTemplate

    @BeforeEach
    fun clearDeposits() {
        jdbc.update("delete from withdrawals")
        jdbc.update("delete from time_deposits")
    }

    @Test
    fun `reads balances and nullable interest dates ordered by id`() {
        // Arrange
        val first = TimeDeposit(1, "basic", 1000.50, LocalDate.of(2024, 1, 15))
        val second = TimeDeposit(2, "premium", 25000.25, LocalDate.of(2023, 12, 31), LocalDate.of(2024, 1, 31))
        insertDeposit(second)
        insertDeposit(first)

        // Act
        val deposits = repository.findAll()

        // Assert
        assertThat(deposits).containsExactly(first, second)
    }

    @Test
    fun `commits calculated balances and interest dates through the use case`() {
        // Arrange
        val asOfDate = LocalDate.of(2024, 2, 15)
        val previousInterestDate = LocalDate.of(2024, 1, 15)
        val deposits = listOf(
            TimeDeposit(1, "basic", 1000.00, LocalDate.of(2024, 1, 15)),
            TimeDeposit(2, "student", 1000.00, LocalDate.of(2023, 2, 14), previousInterestDate),
            TimeDeposit(3, "premium", 1000.00, LocalDate.of(2024, 1, 1), previousInterestDate),
            TimeDeposit(4, "premium", 1000.00, LocalDate.of(2023, 12, 31)),
            TimeDeposit(5, "student", 1000.00, LocalDate.of(2024, 1, 15)),
            TimeDeposit(6, "unknown", 1000.00, LocalDate.of(2024, 1, 1)),
        )
        deposits.forEach(::insertDeposit)

        // Act
        updateAllBalances.updateAllBalances(asOfDate)

        // Assert
        assertThat(repository.findAll()).containsExactly(
            TimeDeposit(1, "basic", 1000.83, LocalDate.of(2024, 1, 15), asOfDate),
            TimeDeposit(2, "student", 1000.00, LocalDate.of(2023, 2, 14), previousInterestDate),
            TimeDeposit(3, "premium", 1000.00, LocalDate.of(2024, 1, 1), previousInterestDate),
            TimeDeposit(4, "premium", 1004.17, LocalDate.of(2023, 12, 31), asOfDate),
            TimeDeposit(5, "student", 1002.50, LocalDate.of(2024, 1, 15), asOfDate),
            TimeDeposit(6, "unknown", 1000.00, LocalDate.of(2024, 1, 1)),
        )
        assertThat(jdbc.queryForObject("select balance from time_deposits where id = 1", BigDecimal::class.java))
            .isEqualTo(BigDecimal("1000.83"))
    }

    @Test
    fun `saves rounded balances and interest dates without changing deposit metadata`() {
        // Arrange
        val openedDate = LocalDate.of(2024, 1, 1)
        val interestDate = LocalDate.of(2024, 2, 15)
        insertDeposit(TimeDeposit(42, "basic", 1000.00, openedDate))
        val updated = TimeDeposit(42, "premium", 1234.565, LocalDate.of(2020, 1, 1), interestDate)

        // Act
        repository.saveBalances(listOf(updated))

        // Assert
        assertThat(repository.findAll()).containsExactly(
            TimeDeposit(42, "basic", 1234.57, openedDate, interestDate),
        )
    }

    private fun insertDeposit(deposit: TimeDeposit) {
        jdbc.update(
            """
            insert into time_deposits (id, plan_type, opened_date, balance, last_interest_applied_date)
            values (?, ?, ?, ?, ?)
            """.trimIndent(),
            deposit.id,
            deposit.planType,
            deposit.openedDate,
            BigDecimal.valueOf(deposit.balance),
            deposit.lastInterestAppliedDate,
        )
    }
}
