package app.daylock.data

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

/** Reads foreground time per app from Android's own usage log on the phone. */
class UsageReader(context: Context) {

    private val usm =
        context.applicationContext.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    fun foregroundTime(packages: Set<String>, start: Long, end: Long): Map<String, Long> {
        if (packages.isEmpty() || end <= start) return emptyMap()
        val totals = HashMap<String, Long>()
        val openSince = HashMap<String, Long>()
        val seen = HashSet<String>()

        val events = usm.queryEvents(start, end) ?: return emptyMap()
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue
            if (pkg !in packages) continue
            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    if (pkg !in openSince) openSince[pkg] = event.timeStamp
                    seen.add(pkg)
                }
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    // An app already open at midnight shows a pause first: count from midnight.
                    val from = openSince.remove(pkg) ?: if (pkg !in seen) start else null
                    if (from != null) {
                        totals[pkg] = (totals[pkg] ?: 0L) + (event.timeStamp - from).coerceAtLeast(0L)
                    }
                    seen.add(pkg)
                }
            }
        }
        for ((pkg, from) in openSince) {
            totals[pkg] = (totals[pkg] ?: 0L) + (end - from).coerceAtLeast(0L)
        }
        return totals
    }
}
