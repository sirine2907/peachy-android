package com.sirine.peachy.core.util

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/** Emits the current time now and then at the start of every minute. */
interface MinuteTicker {
    fun ticks(): Flow<LocalDateTime>
}

class ClockMinuteTicker @Inject constructor(
    private val clock: Clock,
) : MinuteTicker {

    // The loop stops by itself when nobody collects any more (the coroutine is cancelled at delay()).
    override fun ticks(): Flow<LocalDateTime> = flow {
        while (true) {
            val now = LocalDateTime.now(clock)
            emit(now)
            val nextMinute = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)
            delay(Duration.between(now, nextMinute).toMillis().coerceAtLeast(1))
        }
    }
}
