package ca.unb.mobiledev.ecampus.adapters

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.models.Course
import ca.unb.mobiledev.ecampus.R

// for calendar export page
class ExportCalendarAdapter(
    private val courses: List<Course>,
    private val selectedIds: MutableSet<Int>
) : RecyclerView.Adapter<ExportCalendarAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val dot: View = view.findViewById(R.id.exportColorDot)
        val name: TextView = view.findViewById(R.id.exportCourseName)
        val count: TextView = view.findViewById(R.id.exportCourseCount)
        val toggle: SwitchCompat = view.findViewById(R.id.exportToggle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.calendar_export_row, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val course = courses[position]
        holder.name.text = course.name
        val n = course.events.size
        holder.count.text = "$n event(s)"
        holder.dot.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(course.color)
        }

        // listener is cleared before restoring state so recycled rows don't mess with the selection set
        holder.toggle.setOnCheckedChangeListener(null)
        holder.toggle.isChecked = course.id in selectedIds
        holder.toggle.setOnCheckedChangeListener { _, checked ->
            if (checked) selectedIds.add(course.id) else selectedIds.remove(course.id)
        }
        holder.itemView.setOnClickListener { holder.toggle.toggle() }
    }

    override fun getItemCount() = courses.size
}