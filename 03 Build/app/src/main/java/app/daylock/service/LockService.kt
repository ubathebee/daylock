package app.daylock.service

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import app.daylock.data.Daylock
import app.daylock.ui.LockActivity
import kotlin.concurrent.thread

/**
 * Watches which app is on screen. When a watched app comes to the front and
 * today's time is used up, it shows the lock screen. While a watched app stays
 * open it checks again regularly, so the lock lands mid-session too.
 */
class LockService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var currentPkg: String? = null
    private lateinit var daylock: Daylock

    private val tick = object : Runnable {
        override fun run() {
            checkNow()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        daylock = Daylock.get(this)
        Notifier.ensureChannel(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (isPassingWindow(pkg)) return
        Log.d(TAG, "front app: $pkg")
        currentPkg = pkg
        checkNow()
    }

    /** Keyboards and the status bar open windows on top without changing the app in front. */
    private fun isPassingWindow(pkg: String): Boolean =
        pkg == "com.android.systemui" ||
            pkg.contains("inputmethod", ignoreCase = true) ||
            pkg.contains("keyboard", ignoreCase = true)

    private fun checkNow() {
        handler.removeCallbacks(tick)
        val pkg = currentPkg ?: return
        if (pkg == packageName || !::daylock.isInitialized) return
        if (pkg !in daylock.rules.watched()) return

        thread(name = "daylock-check") {
            val status = daylock.status()
            Log.d(TAG, "check $pkg used=${status.usedMs / 1000}s budget=${status.budgetMinutes}min locked=${status.locked}")
            handler.post {
                if (currentPkg != pkg) return@post
                if (status.locked) {
                    LockActivity.show(this, pkg)
                } else {
                    warnIfNeeded(status.leftMs)
                    // Check again in 15 seconds, or right when time runs out if sooner.
                    val delay = minOf(15_000L, status.leftMs + 500L)
                    handler.postDelayed(tick, delay)
                }
            }
        }
    }

    private fun warnIfNeeded(leftMs: Long) {
        val rules = daylock.rules
        for (minutes in listOf(10, 2)) {
            if (leftMs <= minutes * 60_000L && !rules.warned(minutes)) {
                rules.setWarned(minutes)
                Notifier.warn(this, minutes)
            }
        }
    }

    override fun onInterrupt() {}

    private companion object {
        const val TAG = "Daylock"
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        super.onDestroy()
    }
}
