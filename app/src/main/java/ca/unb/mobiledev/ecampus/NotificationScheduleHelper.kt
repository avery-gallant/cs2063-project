package ca.unb.mobiledev.ecampus

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.concurrent.TimeUnit

// keeps exactly one alarm scheduled: the next event that is still more than an hour away.
// call reschedule() any time events change, the app starts, an alarm fires, or the device reboots.
object NotificationScheduleHelper {
    const val EXTRA_MESSAGE = "EXTRA_MESSAGE"
    const val EXTRA_START_MILLIS = "EXTRA_START_MILLIS"

    private const val REQUEST_CODE = 0
    private val LEAD_TIME_MS = TimeUnit.HOURS.toMillis(1)

    fun reschedule(context: Context) {
        val ctx = context.applicationContext
        val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val now = System.currentTimeMillis()
        val upcoming = CourseRepository.courses
            .flatMap { it.events }
            .map { CourseRepository.toEpochMillis(it.date, it.time) to it }
            .filter { it.first - LEAD_TIME_MS > now }

        val next = upcoming.minOfOrNull { it.first }
        if (next == null) {
            // deleted event before notification
            alarmManager.cancel(buildPendingIntent(ctx, null, 0L))
            return
        }

        // if multiple events at same time
        val names = upcoming.filter { it.first == next }.joinToString(", ") { it.second.name }
        val pending = buildPendingIntent(ctx, names, next)
        val triggerAt = next - LEAD_TIME_MS

        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    private fun buildPendingIntent(context: Context, message: String?, startMillis: Long): PendingIntent {
        val intent = Intent(context, EventNotifReciever::class.java).apply {
            if (message != null) {
                putExtra(EXTRA_MESSAGE, message)
                putExtra(EXTRA_START_MILLIS, startMillis)
            }
        }
        return PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
