package app.daylock.data

import android.content.Context
import android.os.SystemClock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

/**
 * Daylock has no internet, so it cannot ask a server for the real time.
 * Moving the phone's clock forward past midnight would fake a reset.
 *
 * This class keeps its own idea of "now" by pairing the wall clock with the
 * phone's uptime clock (elapsedRealtime), which the user cannot change.
 * Small differences (normal network time corrections) are accepted.
 * A jump bigger than the tolerance is ignored, so the day does not end early.
 *
 * Known limit: if the phone restarts, the uptime clock starts again from zero.
 * After a restart Daylock trusts the wall clock, but never earlier than the
 * last time it saw.
 */
class DayClock(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences("daylock_clock", Context.MODE_PRIVATE)

    private val toleranceMs = 2 * 60 * 1000L

    @Synchronized
    fun trustedNow(): Long {
        val wall = System.currentTimeMillis()
        val elapsed = SystemClock.elapsedRealtime()
        val anchorWall = prefs.getLong("anchorWall", -1L)
        val anchorElapsed = prefs.getLong("anchorElapsed", -1L)
        val lastTrusted = prefs.getLong("lastTrusted", -1L)

        val trusted: Long
        if (anchorWall < 0 || anchorElapsed < 0 || elapsed < anchorElapsed) {
            // First run, or the phone restarted.
            trusted = maxOf(wall, lastTrusted)
            prefs.edit().putLong("anchorWall", trusted).putLong("anchorElapsed", elapsed).apply()
        } else {
            val expected = anchorWall + (elapsed - anchorElapsed)
            if (abs(wall - expected) <= toleranceMs) {
                trusted = wall
                prefs.edit().putLong("anchorWall", wall).putLong("anchorElapsed", elapsed).apply()
            } else {
                trusted = expected
            }
        }
        prefs.edit().putLong("lastTrusted", trusted).apply()
        return trusted
    }

    private fun date(now: Long): LocalDate =
        Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()

    fun dayKey(now: Long): String = date(now).toString()

    fun startOfDay(now: Long): Long =
        date(now).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun nextMidnight(now: Long): Long =
        date(now).plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
