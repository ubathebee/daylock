package app.daylock.data

import android.content.Context

data class DayStatus(
    val dayKey: String,
    val now: Long,
    val nextMidnight: Long,
    val usedMs: Long,
    val budgetMinutes: Int,
    val bonusMinutes: Int,
    val watched: Set<String>,
    val perApp: Map<String, Long>,
    val unlockAvailable: Boolean,
) {
    val budgetMs: Long get() = budgetMinutes * 60_000L
    val leftMs: Long get() = (budgetMs - usedMs).coerceAtLeast(0L)
    val locked: Boolean get() = watched.isNotEmpty() && usedMs >= budgetMs
    val usedFraction: Float get() = if (budgetMs == 0L) 1f else (usedMs.toFloat() / budgetMs).coerceIn(0f, 1f)
}

/** One place that ties the rules, the clock and the usage log together. */
class Daylock private constructor(context: Context) {

    val rules = Rules(context)
    private val clock = DayClock(context)
    private val usage = UsageReader(context)

    /** Rolls the rules over to today if needed and returns today's key. */
    fun today(): String {
        val day = clock.dayKey(clock.trustedNow())
        rules.rollover(day)
        return day
    }

    fun status(): DayStatus {
        val now = clock.trustedNow()
        val day = clock.dayKey(now)
        rules.rollover(day)
        val watched = rules.watched()
        val perApp = usage.foregroundTime(watched, clock.startOfDay(now), System.currentTimeMillis())
        val used = rules.recordUsed(day, perApp.values.sum())
        return DayStatus(
            dayKey = day,
            now = now,
            nextMidnight = clock.nextMidnight(now),
            usedMs = used,
            budgetMinutes = rules.limit + rules.bonus,
            bonusMinutes = rules.bonus,
            watched = watched,
            perApp = perApp,
            unlockAvailable = rules.unlockAvailable(day),
        )
    }

    /**
     * Gives five minutes from now, not five on top of the limit. If more than the
     * budget is already used (the limit was lowered mid-day), the unlock still
     * buys five real minutes instead of being wasted.
     */
    fun useUnlock(): Boolean {
        val s = status()
        val overMs = (s.usedMs - s.budgetMs).coerceAtLeast(0L)
        val overMinutes = ((overMs + 59_999L) / 60_000L).toInt()
        return rules.useUnlock(s.dayKey, overMinutes + Rules.UNLOCK_BONUS_MINUTES)
    }

    companion object {
        @Volatile
        private var instance: Daylock? = null

        fun get(context: Context): Daylock =
            instance ?: synchronized(this) {
                instance ?: Daylock(context.applicationContext).also { instance = it }
            }
    }
}
