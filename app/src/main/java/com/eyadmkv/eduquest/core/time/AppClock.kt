package com.eyadmkv.eduquest.core.time

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Time is injected rather than read from the platform so date-sensitive rules (streaks, day
 * grouping, the 30-day review window) can be tested around midnight and across timezone
 * changes without sleeping or faking the system clock.
 */
interface AppClock {
    fun nowMillis(): Long
    fun zone(): ZoneId
    fun today(): LocalDate = Instant.ofEpochMilli(nowMillis()).atZone(zone()).toLocalDate()
    fun localDateOf(epochMillis: Long): LocalDate = Instant.ofEpochMilli(epochMillis).atZone(zone()).toLocalDate()
}

class SystemAppClock(private val zoneId: ZoneId = ZoneId.systemDefault()) : AppClock {
    override fun nowMillis(): Long = System.currentTimeMillis()
    override fun zone(): ZoneId = zoneId
}

/** Test clock with a settable instant. */
class FixedAppClock(
    private var instantMillis: Long,
    private val zoneId: ZoneId = ZoneId.of("Africa/Cairo"),
) : AppClock {
    override fun nowMillis(): Long = instantMillis
    override fun zone(): ZoneId = zoneId
    fun advanceDays(days: Long) {
        instantMillis += days * 86_400_000L
    }
    fun set(epochMillis: Long) {
        instantMillis = epochMillis
    }
}
