package org.ikigaidigital

import org.ikigaidigital.domain.interest.BasicInterest
import org.ikigaidigital.domain.interest.Interest
import org.ikigaidigital.domain.interest.PremiumInterest
import org.ikigaidigital.domain.interest.StudentInterest
import org.ikigaidigital.domain.model.PlanType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

// Keep this class in its original package because external consumers may depend on its fully qualified name.
class TimeDepositCalculator(
    interestStrategies: List<Interest> = listOf(BasicInterest(), StudentInterest(), PremiumInterest()),
) {
    private val interestByPlan = interestStrategies.associateBy { it.planType }

    fun updateBalance(xs: List<TimeDeposit>, asOfDate: LocalDate) {
        for (deposit in xs) {
            val strategy = interestByPlan[PlanType.fromValue(deposit.planType)]
            val interest = strategy?.monthlyInterest(deposit, asOfDate) ?: 0.0

            val roundedInterest = BigDecimal(interest).setScale(2, RoundingMode.HALF_UP)
            deposit.balance += roundedInterest.toDouble()

            if (interest > 0) deposit.lastInterestAppliedDate = asOfDate
        }
    }
}
