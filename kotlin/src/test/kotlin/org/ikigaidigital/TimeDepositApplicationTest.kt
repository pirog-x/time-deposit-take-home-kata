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
class TimeDepositApplicationTest {
    @Autowired
    private lateinit var context: ApplicationContext

    @Test
    fun `starts the application and wires the use case`() {
        assertThat(context.getBean(TimeDepositCalculator::class.java)).isNotNull()
        assertThat(context.getBean(UpdateAllBalancesUseCase::class.java)).isNotNull()
        assertThat(context.environment.getProperty("spring.application.name")).isEqualTo("time-deposit")
    }
}
