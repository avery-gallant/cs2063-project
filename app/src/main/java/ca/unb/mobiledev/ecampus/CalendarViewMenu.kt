package ca.unb.mobiledev.ecampus

import android.app.Activity
import android.content.Intent
import android.view.View
import android.widget.PopupMenu

object CalendarViewMenu {
    const val MONTH = 0
    const val WEEK = 1
    const val DAY = 2

    fun show(activity: Activity, anchor: View, current: Int) {
        val popup = PopupMenu(activity, anchor)
        popup.menu.add(0, MONTH, 0, "Monthly")
        popup.menu.add(0, WEEK, 1, "Weekly")
        popup.menu.add(0, DAY, 2, "Daily")
        popup.menu.add(0, 3, 3, "Export")
        popup.menu.add(0, 4, 4, "Compare/Import")
        popup.menu.setGroupCheckable(0, true, true)
        popup.menu.findItem(current).isChecked = true

        popup.setOnMenuItemClickListener { item ->
            if (item.itemId != current) {
                val target = when (item.itemId) {
                    MONTH -> CalendarMonthlyActivity::class.java
                    WEEK -> CalendarWeeklyActivity::class.java
                    DAY -> CalendarDailyActivity::class.java
                    3 -> CalendarDailyActivity::class.java
                    else -> CalendarDailyActivity::class.java
                }
                activity.startActivity(Intent(activity, target))
                activity.finish()
            }
            true
        }
        popup.show()
    }
}