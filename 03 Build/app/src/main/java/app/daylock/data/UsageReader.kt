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
        // An app can have several screens (activities) open in turn. The app only counts
        // as closed when none of its screens is resumed, so track them per screen.
        val openScreens = HashMap<String, MutableSet<String>>()

        val events = usm.queryEvents(start, end) ?: return emptyMap()
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue
            if (pkg !in packages) continue
            val screen = event.className ?: ""
            val screens = openScreens.getOrPut(pkg) { HashSet() }
            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    if (screens.isEmpty() && pkg !in openSince) openSince[pkg] = event.timeStamp
                    screens.add(screen)
                    seen.add(pkg)
                }
                UsageEvents.Event.ACTIVITY_PAUSED -> {
                    val wasOpen = screens.remove(screen)
                    if (wasOpen && screens.isEmpty()) {
                        val from = openSince.remove(pkg)
                        if (from != null) {
                            totals[pkg] = (totals[pkg] ?: 0L) + (event.timeStamp - from).coerceAtLeast(0L)
                        }
                    } else if (!wasOpen && pkg !in seen) {
                        // Already open at midnight: the first thing we see is a pause.
                        totals[pkg] = (totals[pkg] ?: 0L) + (event.timeStamp - start).coerceAtLeast(0L)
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
