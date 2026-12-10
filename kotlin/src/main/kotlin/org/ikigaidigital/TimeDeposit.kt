package org.ikigaidigital

import java.time.LocalDate

// Keep this class in its original package because external consumers may depend on its fully qualified name.
data class TimeDeposit(
    val id: Int,
    val planType: String,
    var balance: Double,
    val openedDate: LocalDate,
    var lastInterestAppliedDate: LocalDate? = null,
)
