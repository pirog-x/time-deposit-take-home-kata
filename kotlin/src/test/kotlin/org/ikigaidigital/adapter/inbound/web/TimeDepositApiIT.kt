package org.ikigaidigital.adapter.inbound.web

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.PostgresTestConfiguration
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.application.port.outbound.TimeDepositRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.core.env.Environment
import org.springframework.jdbc.core.JdbcTemplate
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

    private fun get(path: String): HttpResponse<String> {
        val port = environment.getRequiredProperty("local.server.port", Int::class.java)
        val request = HttpRequest.newBuilder()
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
        val request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:$port/time-deposits/balances$query"))
            .timeout(Duration.ofSeconds(10))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build()
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString())
    }
}
