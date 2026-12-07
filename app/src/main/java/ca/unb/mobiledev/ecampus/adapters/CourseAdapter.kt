
package ca.unb.mobiledev.ecampus.adapters

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.R
import ca.unb.mobiledev.ecampus.models.Course

class CourseAdapter(
    val items: MutableList<Course>,
    private val onOpen: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.courseName)
        val subtitle: TextView = view.findViewById(R.id.courseSubtitle)
        val colorDot: View = view.findViewById(R.id.courseColorDot)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.course_list_entry, parent, false)

        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val course = items[position]

        holder.name.text = course.name

        val eventCount = course.events.size

        holder.subtitle.text = when (eventCount) {
            0 -> "No events yet"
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
