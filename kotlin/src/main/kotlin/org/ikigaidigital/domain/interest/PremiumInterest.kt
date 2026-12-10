package org.ikigaidigital.domain.interest

import org.ikigaidigital.domain.model.PlanType

class PremiumInterest : Interest {
    override val planType = PlanType.PREMIUM

    override val annualRate = 0.05

    override val eligibleDays = 46L..Long.MAX_VALUE
}
