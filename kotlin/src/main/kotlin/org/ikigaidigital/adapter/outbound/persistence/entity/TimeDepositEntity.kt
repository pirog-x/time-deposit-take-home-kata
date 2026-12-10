package org.ikigaidigital.adapter.outbound.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "time_deposits")
class TimeDepositEntity(
    @Id
    val id: Int,
    @Column(name = "plan_type", nullable = false)
    val planType: String,
    @Column(name = "opened_date", nullable = false)
    val openedDate: LocalDate,
    @Column(nullable = false, precision = 19, scale = 2)
    var balance: BigDecimal,
    @Column(name = "last_interest_applied_date")
    var lastInterestAppliedDate: LocalDate? = null,
)
