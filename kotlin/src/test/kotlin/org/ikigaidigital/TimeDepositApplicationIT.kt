package org.ikigaidigital

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.application.port.inbound.UpdateAllBalancesUseCase
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Import

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PostgresTestConfiguration::class)
class TimeDepositApplicationIT {
    @Autowired
    private lateinit var context: ApplicationContext

    @Test
    fun `starts the application and wires the use case`() {
        // Arrange
        val expectedApplicationName = "time-deposit"

        // Act
        val calculator = context.getBean(TimeDepositCalculator::class.java)
        val useCase = context.getBean(UpdateAllBalancesUseCase::class.java)
        val applicationName = context.environment.getProperty("spring.application.name")

        // Assert
        assertThat(calculator).isNotNull()
        assertThat(useCase).isNotNull()
        assertThat(applicationName).isEqualTo(expectedApplicationName)
    }
}
