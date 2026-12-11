package org.ikigaidigital.adapter.inbound.web

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.PostgresTestConfiguration
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.adapter.inbound.web.api.model.TimeDepositDto
import org.ikigaidigital.adapter.inbound.web.api.model.WithdrawalDto
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.core.env.Environment
import org.springframework.jdbc.core.JdbcTemplate
import tools.jackson.databind.json.JsonMapper
import java.math.BigDecimal
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.time.LocalDate

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfiguration::class)
class TimeDepositApiIT {
    @Autowired
    private lateinit var environment: Environment

    @Autowired
    private lateinit var repository: TimeDepositRepository

    @Autowired
    private lateinit var jdbc: JdbcTemplate

    @Autowired
    private lateinit var jsonMapper: JsonMapper

    private val httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()

    @BeforeEach
    fun clearDeposits() {
        jdbc.update("delete from withdrawals")
        jdbc.update("delete from time_deposits")
    }

    @Test
    fun `POST applies interest for the requested date and returns no content`() {
        // Arrange
        jdbc.update(
            """
            insert into time_deposits (id, plan_type, opened_date, balance, last_interest_applied_date)
            values
                (1, 'basic', '2024-01-15', 1000.00, null),
                (2, 'premium', '2024-01-01', 1000.00, '2024-01-15'),
                (3, 'student', '2024-01-15', 1000.00, null)
            """.trimIndent(),
        )

        // Act
        val response = postBalances("?asOfDate=2024-02-15")

        // Assert
        assertThat(response.statusCode()).isEqualTo(204)
        assertThat(response.body()).isEmpty()
        assertThat(repository.findAll()).containsExactly(
            TimeDeposit(1, "basic", 1000.83, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 2, 15)),
            TimeDeposit(2, "premium", 1000.00, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 15)),
            TimeDeposit(3, "student", 1002.50, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 2, 15)),
        )
    }

    @Test
    fun `POST defaults the date to today when the query parameter is omitted`() {
        // Arrange
        insertBasicDeposit()
        val beforeRequest = LocalDate.now()

        // Act
        val response = postBalances()

        val afterRequest = LocalDate.now()
        val deposit = repository.findAll().single()

        // Assert
        assertThat(response.statusCode()).isEqualTo(204)
        assertThat(response.body()).isEmpty()
        assertThat(deposit.balance).isEqualTo(1000.83)
        assertThat(deposit.lastInterestAppliedDate).isIn(beforeRequest, afterRequest)
    }

    @Test
    fun `repeated POST requests for the same date apply interest again`() {
        // Arrange
        insertBasicDeposit()

        // Act
        val firstResponse = postBalances("?asOfDate=2024-02-15")
        val secondResponse = postBalances("?asOfDate=2024-02-15")

        // Assert
        assertThat(firstResponse.statusCode()).isEqualTo(204)
        assertThat(secondResponse.statusCode()).isEqualTo(204)
        assertThat(repository.findAll()).containsExactly(
            TimeDeposit(1, "basic", 1001.66, LocalDate.of(2020, 1, 1), LocalDate.of(2024, 2, 15)),
        )
    }

    @Test
    fun `Swagger UI loads the published OpenAPI contract`() {
        // Arrange
        val contractPath = "/openapi.yaml"

        // Act
        val ui = get("/swagger-ui/index.html")
        val config = get("/v3/api-docs/swagger-config")
        val contract = get(contractPath)

        // Assert
        assertThat(ui.statusCode()).isEqualTo(200)
        assertThat(ui.body()).contains("Swagger UI")
        assertThat(config.statusCode()).isEqualTo(200)
        assertThat(config.body()).contains(contractPath)
        assertThat(contract.statusCode()).isEqualTo(200)
        assertThat(contract.body()).contains("openapi:", "/time-deposits/balances:")
    }

    @Test
    fun `GET reports application health through Actuator`() {
        // Arrange
        val healthPath = "/actuator/health"

        // Act
        val response = get(healthPath)

        // Assert
        assertThat(response.statusCode()).isEqualTo(200)
        assertThat(jsonMapper.readTree(response.body()).path("status").asString()).isEqualTo("UP")
    }

    @Test
    fun `GET returns deposits and their withdrawals in a consistent order`() {
        // Arrange
        jdbc.update(
            """
            insert into time_deposits (id, plan_type, opened_date, balance, last_interest_applied_date)
            values
                (3, 'premium', '2025-01-01', 2000.00, null),
                (1, 'basic', '2025-01-01', 15000.00, null),
                (2, 'student', '2025-02-01', 5000.25, '2026-01-31')
            """.trimIndent(),
        )
        jdbc.update(
            """
            insert into withdrawals (id, time_deposit_id, amount, date)
            values
                (8, 1, 50.25, '2026-03-01'),
                (7, 3, 10.00, '2026-02-01'),
                (6, 1, 100.00, '2026-01-15'),
                (5, 1, 25.00, '2026-03-01')
            """.trimIndent(),
        )

        // Act
        val response = get("/time-deposits")

        // Assert
        assertThat(response.statusCode()).isEqualTo(200)
        assertThat(readDeposits(response)).containsExactly(
            TimeDepositDto(
                id = 1,
                planType = "basic",
                balance = 15000.00,
                openedDate = LocalDate.of(2025, 1, 1),
                lastInterestAppliedDate = null,
                withdrawals = listOf(
                    WithdrawalDto(6, BigDecimal("100.00"), LocalDate.of(2026, 1, 15)),
                    WithdrawalDto(5, BigDecimal("25.00"), LocalDate.of(2026, 3, 1)),
                    WithdrawalDto(8, BigDecimal("50.25"), LocalDate.of(2026, 3, 1)),
                ),
            ),
            TimeDepositDto(
                id = 2,
                planType = "student",
                balance = 5000.25,
                openedDate = LocalDate.of(2025, 2, 1),
                lastInterestAppliedDate = LocalDate.of(2026, 1, 31),
                withdrawals = emptyList(),
            ),
            TimeDepositDto(
                id = 3,
                planType = "premium",
                balance = 2000.00,
                openedDate = LocalDate.of(2025, 1, 1),
                lastInterestAppliedDate = null,
                withdrawals = listOf(WithdrawalDto(7, BigDecimal("10.00"), LocalDate.of(2026, 2, 1))),
            ),
        )
        assertThat(
            jsonMapper
                .readTree(response.body())
                .path(0)
                .path("lastInterestAppliedDate")
                .isNull,
        ).isTrue()
    }

    @Test
    fun `GET returns an empty array when no deposits exist`() {
        // Arrange
        val path = "/time-deposits"

        // Act
        val response = get(path)

        // Assert
        assertThat(response.statusCode()).isEqualTo(200)
        assertThat(readDeposits(response)).isEmpty()
    }

    @Test
    fun `GET shows newly accrued interest and keeps withdrawal history`() {
        // Arrange
        insertBasicDeposit()
        jdbc.update(
            """
            insert into withdrawals (id, time_deposit_id, amount, date)
            values (1, 1, 75.50, '2024-01-10')
            """.trimIndent(),
        )

        // Act
        val updateResponse = postBalances("?asOfDate=2024-02-15")
        val retrievalResponse = get("/time-deposits")

        // Assert
        assertThat(updateResponse.statusCode()).isEqualTo(204)
        assertThat(retrievalResponse.statusCode()).isEqualTo(200)
        assertThat(readDeposits(retrievalResponse)).containsExactly(
            TimeDepositDto(
                id = 1,
                planType = "basic",
                balance = 1000.83,
                openedDate = LocalDate.of(2020, 1, 1),
                lastInterestAppliedDate = LocalDate.of(2024, 2, 15),
                withdrawals = listOf(WithdrawalDto(1, BigDecimal("75.50"), LocalDate.of(2024, 1, 10))),
            ),
        )
    }

    private fun readDeposits(response: HttpResponse<String>): List<TimeDepositDto> = jsonMapper
        .readValue(response.body(), Array<TimeDepositDto>::class.java)
        .toList()

    private fun get(path: String): HttpResponse<String> {
        val port = environment.getRequiredProperty("local.server.port", Int::class.java)
        val request = HttpRequest
            .newBuilder()
            .uri(URI.create("http://localhost:$port$path"))
            .timeout(Duration.ofSeconds(10))
            .GET()
            .build()
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString())
    }

    private fun insertBasicDeposit() {
        jdbc.update(
            """
            insert into time_deposits (id, plan_type, opened_date, balance)
            values (1, 'basic', '2020-01-01', 1000.00)
            """.trimIndent(),
        )
    }

    private fun postBalances(query: String = ""): HttpResponse<String> {
        val port = environment.getRequiredProperty("local.server.port", Int::class.java)
        val request = HttpRequest
            .newBuilder()
            .uri(URI.create("http://localhost:$port/time-deposits/balances$query"))
            .timeout(Duration.ofSeconds(10))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build()
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString())
    }
}
