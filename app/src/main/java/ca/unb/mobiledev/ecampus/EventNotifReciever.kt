package ca.unb.mobiledev.ecampus

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

// fires an hour before an event. also runs after boot, since alarms don't survive a reboot
class EventNotifReciever : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        CourseRepository.loadIfNot(context)

        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            val names = intent.getStringExtra(NotificationScheduleHelper.EXTRA_MESSAGE)
            val start = intent.getLongExtra(NotificationScheduleHelper.EXTRA_START_MILLIS, 0L)
            if (names != null) showNotification(context, names, start)
        }

        // set up the alarm for the next event
        NotificationScheduleHelper.reschedule(context)
    }

    private fun showNotification(context: Context, names: String, startMillis: Long) {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return

        // tapping the notification opens the app
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, CalendarMonthlyActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, eCampus.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Event starting soon")
            .setContentText("$names starts in an hour")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$names starts in an hour"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()

        // unique id per start time so different events don't overwrite each other
        NotificationManagerCompat.from(context).notify((startMillis / 60_000).toInt(), notification)
    }
}
