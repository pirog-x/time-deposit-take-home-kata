package org.ikigaidigital.domain.interest

import org.ikigaidigital.domain.model.PlanType

class StudentInterest : Interest {
    override val planType = PlanType.STUDENT

    override val annualRate = 0.03
    override val eligibleDays = 31L..365L
}
