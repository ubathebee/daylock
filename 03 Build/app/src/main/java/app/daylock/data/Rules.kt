package app.daylock.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Everything the user has chosen, stored on the phone only.
 *
 * Strictness rules live here:
 * - lowering the limit applies now, raising it waits until tomorrow
 * - adding a watched app applies now, removing one waits until tomorrow
 * - one emergency unlock per day
 */
class Rules(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("daylock_rules", Context.MODE_PRIVATE)

    companion object {
        const val DEFAULT_LIMIT = 60
        const val MIN_LIMIT = 15
        const val MAX_LIMIT = 240
        const val STEP = 15
        const val UNLOCK_BONUS_MINUTES = 5
        const val UNLOCK_WAIT_SECONDS = 600
        const val UNLOCK_SENTENCE =
            "I am choosing five more minutes of scrolling over the work I said mattered today."
    }

    /** Applies anything that was waiting for a new day. Safe to call often. */
    @Synchronized
    fun rollover(dayKey: String) {
        val stateDay = prefs.getString("stateDay", null)
        if (stateDay == dayKey) return
        val edit = prefs.edit()
        if (stateDay != null) {
            val pending = prefs.getInt("pendingLimit", -1)
            if (pending > 0) edit.putInt("limit", pending)
            edit.putStringSet("watched", HashSet(watched() - pendingRemoval()))
        }
        edit.putInt("pendingLimit", -1)
        edit.putStringSet("pendingRemove", emptySet())
        edit.putInt("bonus", 0)
        edit.putBoolean("warned10", false)
        edit.putBoolean("warned2", false)
        edit.putString("stateDay", dayKey)
        edit.commit()
    }

    fun watched(): Set<String> = HashSet(prefs.getStringSet("watched", emptySet()) ?: emptySet())

    /** Apps the user unticked today. They stay watched until midnight. */
    fun pendingRemoval(): Set<String> =
        HashSet(prefs.getStringSet("pendingRemove", emptySet()) ?: emptySet())

    @Synchronized
    fun watch(pkg: String) {
        prefs.edit()
            .putStringSet("watched", HashSet(watched() + pkg))
            .putStringSet("pendingRemove", HashSet(pendingRemoval() - pkg))
            .commit()
    }

    @Synchronized
    fun unwatch(pkg: String) {
        if (pkg !in watched()) return
        prefs.edit().putStringSet("pendingRemove", HashSet(pendingRemoval() + pkg)).commit()
    }

    val limit: Int get() = prefs.getInt("limit", DEFAULT_LIMIT)

    /** Tomorrow's limit if the user raised it today, else -1. */
    val pendingLimit: Int get() = prefs.getInt("pendingLimit", -1)

    val bonus: Int get() = prefs.getInt("bonus", 0)

    /** Returns true if the new limit applies now, false if it waits until tomorrow. */
    @Synchronized
    fun setLimit(minutes: Int): Boolean {
        val value = minutes.coerceIn(MIN_LIMIT, MAX_LIMIT)
        return if (value <= limit) {
            prefs.edit().putInt("limit", value).putInt("pendingLimit", -1).commit()
            true
        } else {
            prefs.edit().putInt("pendingLimit", value).commit()
            false
        }
    }

    fun unlockAvailable(dayKey: String): Boolean = prefs.getString("unlockDay", null) != dayKey

    @Synchronized
    fun useUnlock(dayKey: String, addMinutes: Int): Boolean {
        if (!unlockAvailable(dayKey)) return false
        prefs.edit()
            .putString("unlockDay", dayKey)
            .putInt("bonus", bonus + addMinutes)
            .commit()
        return true
    }

    /**
     * Keeps the highest usage seen today, so winding the clock back
     * cannot wipe minutes that were already counted.
     */
    @Synchronized
    fun recordUsed(dayKey: String, usedMs: Long): Long {
        val stored = if (prefs.getString("usedDay", null) == dayKey) prefs.getLong("usedMs", 0L) else 0L
        val best = maxOf(stored, usedMs)
        prefs.edit().putString("usedDay", dayKey).putLong("usedMs", best).apply()
        return best
    }

    fun warned(minutes: Int): Boolean = prefs.getBoolean("warned$minutes", false)

    fun setWarned(minutes: Int) {
        prefs.edit().putBoolean("warned$minutes", true).apply()
    }

    var batteryStepDone: Boolean
        get() = prefs.getBoolean("batteryDone", false)
        set(value) {
            prefs.edit().putBoolean("batteryDone", value).apply()
        }
}
