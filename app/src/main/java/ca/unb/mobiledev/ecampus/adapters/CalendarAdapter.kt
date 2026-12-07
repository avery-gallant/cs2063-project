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
// adapter for calendar grid cells, for month and week layouts
class CalendarAdapter(
    private val days: ArrayList<LocalDate>,
    private val onItemListener: OnItemListener
) : RecyclerView.Adapter<CalendarViewHolder?>() {

    // get all events if month. week handled elsewhere
    private val eventsByDate: Map<LocalDate, List<Event>> =
        if (days.size > 15) CourseRepository.eventsByDate() else emptyMap()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view: View = inflater.inflate(R.layout.calendar_cell, parent, false)
        val layoutParams = view.layoutParams
        // row height depending on number of rows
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
            // first rows saturday is always in target month
            if (date.month != days[6].month) Color.LTGRAY else Color.BLACK
        )
        holder.eventContainer?.let { bindEvents(it, if (days.size > 15) eventsByDate[date].orEmpty() else emptyList()) }
    }

    // events aren't interactable. also just don't display if more than max. future considerations
    private fun bindEvents(container: LinearLayout, events: List<Event>) {
        container.removeAllViews()
        val d = container.context.resources.displayMetrics.density
        val maxShown = 3

        events.take(maxShown).forEach { event ->
            container.addView(TextView(container.context).apply {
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
    }

    override fun getItemCount(): Int {
        return days.size
    }

    interface OnItemListener {
        // tap: select the day
        fun onItemClick(position: Int, date: LocalDate?)
        // long press: add an event on that day
        fun onItemLongClick(position: Int, date: LocalDate?)
    }
}