
package ca.unb.mobiledev.ecampus.adapters

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import ca.unb.mobiledev.ecampus.models.Course

class CourseAdapter(
    val items: MutableList<Course>,
    private val onOpen: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.VH>() {

    private val dateFormat = DateTimeFormatter.ofPattern("EEE, MMM d")
    private val dateFormatWithYear = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
    private val timeFormat = DateTimeFormatter.ofPattern("h:mm a")

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.courseName)
        val nextTitle: TextView = view.findViewById(R.id.nextEventTitle)
        val nextName: TextView = view.findViewById(R.id.nextEventName)
        val nextDate: TextView = view.findViewById(R.id.nextEventDate)
        val nextTime: TextView = view.findViewById(R.id.nextEventTime)
        val subtitle: TextView = view.findViewById(R.id.courseSubtitle)
        val colorDot: View = view.findViewById(R.id.courseColorDot)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.course_list_entry, parent, false)

        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {

        holder.name.text = items[position].name

        // format next upcoming event for this course
        val next = items[position].getNextEvent()
        if (next == null) {
            holder.nextTitle.visibility = View.GONE
            holder.nextName.visibility = View.GONE
            holder.nextDate.visibility = View.GONE
            holder.nextTime.visibility = View.GONE
        } else {
            holder.nextTitle.text = "Next Up:"
            holder.nextName.text = next.name

            // figured it should only show the year when the event isn't in the current year
            holder.nextDate.text = next.date.format(
                if (next.date.year == LocalDate.now().year) dateFormat else dateFormatWithYear
            )
            holder.nextTime.text = next.time.format(timeFormat)
            holder.nextTitle.visibility = View.VISIBLE
            holder.nextDate.visibility = View.VISIBLE
            holder.nextTime.visibility = View.VISIBLE
            holder.nextName.visibility = View.VISIBLE
        }

        val course = items[position]

        holder.name.text = course.name

        val eventCount = course.events.size

        holder.subtitle.text = when (eventCount) {
            0 -> "No events"
            1 -> "1 event"
            else -> "$eventCount events"
        }

        holder.colorDot.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(course.color)
        }

        holder.itemView.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (
                currentPosition != RecyclerView.NO_POSITION &&
                currentPosition in items.indices
            ) {
                onOpen(items[currentPosition])
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun add(course: Course) {
        items.add(0, course)
        notifyItemInserted(0)
    }

    fun remove(course: Course) {
        val position = items.indexOf(course)

        if (position >= 0) {
            items.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}
