package ca.unb.mobiledev.ecampus.adapters

import android.graphics.Color
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.CalendarUtils
import ca.unb.mobiledev.ecampus.CalendarViewHolder
import ca.unb.mobiledev.ecampus.CourseRepository
import ca.unb.mobiledev.ecampus.models.Event
import ca.unb.mobiledev.ecampus.R
import java.time.LocalDate

class CalendarAdapter(
    private val days: ArrayList<LocalDate>,
    private val onItemListener: OnItemListener
) : RecyclerView.Adapter<CalendarViewHolder?>() {
    private val eventsByDate: Map<LocalDate, List<Event>> =
        if (days.size > 15) CourseRepository.eventsByDate() else emptyMap()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view: View = inflater.inflate(R.layout.calendar_cell, parent, false)
        val layoutParams = view.layoutParams
        if (days.size > 35)  //month view
            layoutParams.height = (parent.height * 0.166666666).toInt()
        else if (days.size > 15)  //month view
            layoutParams.height = (parent.height * 0.2).toInt()
        else  // week view
            layoutParams.height = parent.height

        return CalendarViewHolder(view, onItemListener, days)
    }

    override fun onBindViewHolder(holder: CalendarViewHolder, position: Int) {
        val date = days[position]
        holder.dayOfMonth!!.text = date.dayOfMonth.toString()
        holder.parentView!!.setBackgroundColor(
            if (date == CalendarUtils.selectedDate) Color.LTGRAY else Color.TRANSPARENT
        )
        holder.dayOfMonth.setTextColor(
            if (date.month != days[6].month) Color.LTGRAY else Color.BLACK
        )
        holder.eventContainer?.let { bindEvents(it, if (days.size > 15) eventsByDate[date].orEmpty() else emptyList()) }
    }

    private fun bindEvents(container: LinearLayout, events: List<Event>) {
        container.removeAllViews()
        val ctx = container.context
        val d = ctx.resources.displayMetrics.density
        val maxChips = 3

        events.take(maxChips).forEach { event ->
            container.addView(TextView(ctx).apply {
                text = event.name
                textSize = 10f
                setTextColor(Color.WHITE)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setBackgroundColor(CourseRepository.getCourse(event.courseId)!!.color)
                setPadding((3 * d).toInt(), 0, (3 * d).toInt(), 0)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = (2 * d).toInt() }
            })
        }
        if (events.size > maxChips) {
            container.addView(TextView(ctx).apply {
                text = "+${events.size - maxChips} more"
                textSize = 10f
                setTextColor(Color.DKGRAY)
                maxLines = 1
                setPadding((3 * d).toInt(), 0, 0, 0)
            })
        }
    }

    override fun getItemCount(): Int {
        return days.size
    }

    interface OnItemListener {
        fun onItemClick(position: Int, date: LocalDate?)
    }
}