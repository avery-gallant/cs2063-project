package ca.unb.mobiledev.ecampus

import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.doOnLayout
import ca.unb.mobiledev.ecampus.models.Event
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object TimeGrid {
    private val timeFormat = DateTimeFormatter.ofPattern("h:mm a")

    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    fun yForHour(context: Context, hour: Int): Int = dp(context, 80 * hour)

    fun fillHeader(header: LinearLayout, days: List<LocalDate>) {
        header.removeAllViews()
        val ctx = header.context
        header.addView(View(ctx), LinearLayout.LayoutParams(dp(ctx, 48), 1))
        for (day in days) {
            val name = day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase()
            val tv = TextView(ctx)
            tv.text = name + "\n" + day.dayOfMonth
            tv.textSize = 14f
            tv.gravity = Gravity.CENTER
            tv.setTextColor(Color.GRAY)

            header.addView(tv, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
    }

    fun fillGrid(grid: LinearLayout, days: List<LocalDate>, showTimes: Boolean) {
        grid.removeAllViews()
        val ctx = grid.context
        val totalHeight = dp(ctx, 80 * 24)

        for (day in days) {
            val column = buildDayColumn(ctx, day, showTimes)
            grid.addView(column, LinearLayout.LayoutParams(0, totalHeight, 1f))
        }
    }

    private fun buildDayColumn(ctx: Context, day: LocalDate, showTimes: Boolean): FrameLayout {
        val column = FrameLayout(ctx)

        val lineThickness = maxOf(1, dp(ctx, 1))
        for (i in 0 until 48) {
            val line = View(ctx)
            line.setBackgroundColor(if (i % 2 == 0) Color.LTGRAY else Color.rgb(235, 235, 235))
            val params = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, lineThickness)
            params.topMargin = dp(ctx, (80 / 2) * i)
            column.addView(line, params)
        }

        val divider = View(ctx)
        divider.setBackgroundColor(Color.LTGRAY)
        column.addView(divider, FrameLayout.LayoutParams(lineThickness, ViewGroup.LayoutParams.MATCH_PARENT))

        val placed = placeEvents(CourseRepository.eventsForDate(day))
        column.doOnLayout {
            column.post { addEventBoxes(column, placed, showTimes) }
        }
        return column
    }

    private class Placed(val event: Event, val start: Int, val end: Int) {
        var lane = 0
        var laneCount = 1
    }

    private fun placeEvents(events: List<Event>): List<Placed> {
        val sorted = events.map {
            val start = it.time.hour * 60 + it.time.minute
            Placed(it, start, minOf(start + it.durationMinutes, 24 * 60))
        }.sortedBy { it.start }

        var group = mutableListOf<Placed>()
        var groupEnd = 0

        fun finishGroup() {
            val lanes = (group.maxOfOrNull { it.lane } ?: -1) + 1
            group.forEach { it.laneCount = lanes }
            group = mutableListOf()
        }

        for (p in sorted) {

            if (group.isNotEmpty() && p.start >= groupEnd) {
                finishGroup()
                groupEnd = 0
            }

            var lane = 0
            while (group.any { it.lane == lane && it.end > p.start }) lane++
            p.lane = lane
            group.add(p)
            groupEnd = maxOf(groupEnd, p.end)
        }
        finishGroup()
        return sorted
    }

    private fun addEventBoxes(column: FrameLayout, placed: List<Placed>, showTimes: Boolean) {
        val ctx = column.context
        val pxPerMinute = dp(ctx, 80) / 60f
        val gap = dp(ctx, 1)

        for (p in placed) {
            val event = p.event
            val laneWidth = column.width / p.laneCount
            val top = (p.start * pxPerMinute).toInt()
            val height = maxOf(dp(ctx, 16), ((p.end - p.start) * pxPerMinute).toInt() - gap)

            val box = TextView(ctx)
            var text = event.name
            if (showTimes) {
                val endTime = event.time.plusMinutes(event.durationMinutes.toLong())
                text += "\n" + event.time.format(timeFormat) + " - " + endTime.format(timeFormat)
            }
            box.text = text
            box.textSize = 11f
            box.setTextColor(Color.WHITE)
            box.setPadding(dp(ctx, 3), dp(ctx, 1), dp(ctx, 3), 0)
            box.ellipsize = TextUtils.TruncateAt.END
            box.maxLines = maxOf(1, height / dp(ctx, 16))
            box.setBackgroundColor(CourseRepository.getCourse(event.courseId)?.color ?: Color.GRAY)

            val params = FrameLayout.LayoutParams(laneWidth - gap * 2, height)
            params.leftMargin = p.lane * laneWidth + gap
            params.topMargin = top
            column.addView(box, params)
        }
    }
}
