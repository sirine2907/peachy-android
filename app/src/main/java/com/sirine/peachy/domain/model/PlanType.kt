package com.sirine.peachy.domain.model

/** The two home workouts. Sessions alternate: A, B, A, B... */
enum class PlanType {
    A,
    B,
    ;

    fun other(): PlanType = if (this == A) B else A
}
