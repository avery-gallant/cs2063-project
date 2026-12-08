package ca.unb.mobiledev.ecampus

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

class eCampus : Application() {

    companion object {
        const val CHANNEL_ID = "default_channel_id"
    }

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel(this)
        CourseRepository.loadIfNot(this)
        // safe when there are no upcoming events, it just cancels any leftover alarm
        NotificationScheduleHelper.reschedule(this)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "General Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General alerts and updates"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
