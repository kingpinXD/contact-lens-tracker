package com.example.contactlenstracker.data

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

const val MAX_DAY = 30
const val NO_TAPS_GREY = 0xFF8E8E93

private val COLOUR_STOPS = listOf(
    0 to 0xFF2ECC40,
    10 to 0xFFA8D84E,
    15 to 0xFFFFD60A,
    20 to 0xFFFF9F0A,
    25 to 0xFFFF453A,
    MAX_DAY to 0xFF7A0010,
)

/** Calendar days from the local date of [changedAt] to the local date of [now]; never negative, no upper limit. */
fun dayNumber(changedAt: Long, now: Long, zone: ZoneId): Int {
    val changedOn = Instant.ofEpochMilli(changedAt).atZone(zone).toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    return ChronoUnit.DAYS.between(changedOn, today).toInt().coerceAtLeast(0)
}

/** Newest change of [eye] in [changes], which are ordered newest first. */
fun latestFor(changes: List<LensChange>, eye: Eye): LensChange? = changes.firstOrNull { it.eye == eye }

/** Day number of [newest] as of right now, or null when nothing is logged. */
fun currentDay(newest: LensChange?): Int? =
    newest?.let { dayNumber(it.changedAt, System.currentTimeMillis(), ZoneId.systemDefault()) }

/** ARGB colour for [day]; null means no taps yet. */
fun colourForDay(day: Int?): Long {
    if (day == null) return NO_TAPS_GREY
    val d = day.coerceIn(0, MAX_DAY)
    val (from, to) = COLOUR_STOPS.zipWithNext().first { (_, upper) -> d <= upper.first }
    val t = (d - from.first).toFloat() / (to.first - from.first)
    return blend(from.second, to.second, t)
}

private fun blend(from: Long, to: Long, t: Float): Long {
    fun channel(shift: Int): Long {
        val a = (from shr shift) and 0xFF
        val b = (to shr shift) and 0xFF
        return (a + (b - a) * t).roundToInt().toLong() shl shift
    }
    return 0xFF000000 or channel(16) or channel(8) or channel(0)
}

/** One day number for both eyes when both were last changed on the same day; null otherwise. */
fun sharedDay(left: Int?, right: Int?): Int? = if (left != null && left == right) left else null
