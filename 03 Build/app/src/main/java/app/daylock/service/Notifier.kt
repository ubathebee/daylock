package app.daylock.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import app.daylock.R
import app.daylock.ui.Perms

object Notifier {

    private const val CHANNEL = "warnings"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Time warnings", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    fun warn(context: Context, minutesLeft: Int) {
        if (!Perms.notifications(context)) return
        val notification = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_lock)
            .setContentTitle("$minutesLeft minutes left today")
            .setContentText("Your watched apps lock when the time runs out.")
            .setAutoCancel(true)
            .build()
        context.getSystemService(NotificationManager::class.java).notify(1000 + minutesLeft, notification)
    }
}
