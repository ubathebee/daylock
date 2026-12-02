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
        // Time of the last event of any kind, used when the phone died without logging a shutdown.
        var lastEventAt = start
        var restarted = false

        fun add(pkg: String, ms: Long) {
            totals[pkg] = (totals[pkg] ?: 0L) + ms.coerceAtLeast(0L)
        }

        /** The phone went off: whatever was open stopped at [at]. */
        fun closeAll(at: Long) {
            for ((pkg, from) in openSince) add(pkg, at - from)
            openSince.clear()
            openScreens.clear()
        }

        val events = usm.queryEvents(start, end) ?: return emptyMap()
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                // Apps get no pause event when the phone shuts down, restarts or runs flat.
                // Without this, an app left open would count all the time the phone was off.
                UsageEvents.Event.DEVICE_SHUTDOWN -> {
                    closeAll(event.timeStamp)
                    restarted = true
                    lastEventAt = event.timeStamp
                    continue
                }
                UsageEvents.Event.DEVICE_STARTUP -> {
                    closeAll(lastEventAt)
                    restarted = true
                    lastEventAt = event.timeStamp
                    continue
                }
            }
            lastEventAt = maxOf(lastEventAt, event.timeStamp)
            val pkg = event.packageName ?: continue
            // Only one app is in front at a time. If another app comes to the front, a watched
            // app that never logged a pause (it crashed or was killed) has stopped too.
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                val open = openSince.entries.iterator()
                while (open.hasNext()) {
                    val (other, from) = open.next()
                    if (other == pkg) continue
                    add(other, event.timeStamp - from)
                    open.remove()
                    openScreens[other]?.clear()
                }
            }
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
                        openSince.remove(pkg)?.let { add(pkg, event.timeStamp - it) }
                    } else if (!wasOpen && pkg !in seen && !restarted) {
                        // Already open at midnight: the first thing we see is a pause.
                        add(pkg, event.timeStamp - start)
                    }
                    seen.add(pkg)
                }
            }
        }
        for ((pkg, from) in openSince) add(pkg, end - from)
        return totals
    }
}
