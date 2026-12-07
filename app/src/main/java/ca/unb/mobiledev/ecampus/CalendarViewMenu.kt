package ca.unb.mobiledev.ecampus

import android.app.Activity
import android.content.Intent
import android.view.View
import android.widget.PopupMenu

// view switcher menu. shared by calendar and export/import so logic moved to its own file
object CalendarViewMenu {


    fun show(activity: Activity, anchor: View, current: Int) {
        val popup = PopupMenu(activity, anchor)
        popup.menu.add(0, 0, 0, "Monthly")
        popup.menu.add(0, 1, 1, "Weekly")
        popup.menu.add(0, 2, 2, "Daily")
        popup.menu.add(1, 3, 3, "Export")
        popup.menu.add(1, 4, 4, "Compare/Import")
        popup.menu.setGroupCheckable(0, true, true)
        popup.menu.findItem(current).isChecked = true

        popup.setOnMenuItemClickListener { item ->
            if (item.itemId == 3) {
                activity.startActivity(Intent(activity, CalendarExportActivity::class.java))
            }
            else if (item.itemId != current) {
                when (item.itemId) {
                    0 -> activity.startActivity(Intent(activity, CalendarMonthlyActivity::class.java))
                    1 -> activity.startActivity(Intent(activity, CalendarWeeklyActivity::class.java))
                    2 -> activity.startActivity(Intent(activity, CalendarDailyActivity::class.java))
                    4 -> activity.startActivity(Intent(activity, CalendarCompareActivity::class.java))
                }
                activity.finish()
            }
            true
        }
        popup.show()
    }
}