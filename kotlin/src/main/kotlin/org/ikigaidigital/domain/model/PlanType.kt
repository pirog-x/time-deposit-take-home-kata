package org.ikigaidigital.domain.model

enum class PlanType(
    val value: String,
) {
    STUDENT("student"),
    PREMIUM("premium"),
    BASIC("basic"),
    ;

    companion object {
        fun fromValue(value: String): PlanType? = values().firstOrNull { it.value == value }
    }
}
