package ca.unb.mobiledev.ecampus.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.models.Course
import ca.unb.mobiledev.ecampus.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// loads coursess into course list recycler view
class CourseAdapter(
    val items: MutableList<Course>,
    private val onOpen: (Course) -> Unit,
    private val onDelete: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.VH>() {

    private val dateFormat = DateTimeFormatter.ofPattern("EEE, MMM d")
    private val dateFormatWithYear = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
    private val timeFormat = DateTimeFormatter.ofPattern("h:mm a")

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.courseName)
        val banner: Button = view.findViewById(R.id.courseBanner)
        val delete: Button = view.findViewById(R.id.courseDelete)
        val nextName: TextView = view.findViewById(R.id.nextEventName)
        val nextDate: TextView = view.findViewById(R.id.nextEventDate)
        val nextTime: TextView = view.findViewById(R.id.nextEventTime)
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
            holder.nextName.text = "No upcoming events"
            holder.nextDate.visibility = View.GONE
            holder.nextTime.visibility = View.GONE
        } else {
            holder.nextName.text = next.name

            // figured it should only show the year when the event isn't in the current year
            holder.nextDate.text = next.date.format(
                if (next.date.year == LocalDate.now().year) dateFormat else dateFormatWithYear
            )
            holder.nextTime.text = next.time.format(timeFormat)
            holder.nextDate.visibility = View.VISIBLE
            holder.nextTime.visibility = View.VISIBLE
        }
        holder.banner.setOnClickListener {
            onOpen(items[holder.bindingAdapterPosition])
        }
        // delete button should be replaced with a dropdown menu
        holder.delete.setOnClickListener {
            onDelete(items[holder.bindingAdapterPosition])
        }
    }

    override fun getItemCount() = items.size

    fun add(course: Course) {
        items.add(0, course)
        notifyItemInserted(0)
    }

    fun remove(course: Course) {
        val pos = items.indexOf(course)
        items.removeAt(pos)
        notifyItemRemoved(pos)
    }
}