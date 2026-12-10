package org.ikigaidigital.domain.interest

import org.ikigaidigital.domain.model.PlanType

class BasicInterest : Interest {
    override val planType = PlanType.BASIC

    override val annualRate = 0.01
}
