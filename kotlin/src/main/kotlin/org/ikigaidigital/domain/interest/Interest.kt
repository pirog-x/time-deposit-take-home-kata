package org.ikigaidigital.domain.interest

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.domain.model.PlanType
import java.time.LocalDate
import java.time.temporal.ChronoUnit

interface Interest {
    val planType: PlanType
    val annualRate: Double
    val eligibleDays: LongRange
        get() = 31L..Long.MAX_VALUE

    fun monthlyInterest(deposit: TimeDeposit, asOfDate: LocalDate): Double {
        val age = ChronoUnit.DAYS.between(deposit.openedDate, asOfDate)
        return if (age in eligibleDays) deposit.balance * annualRate / 12 else 0.0
    }
}
