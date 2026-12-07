package ca.unb.mobiledev.ecampus.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.models.Course
import ca.unb.mobiledev.ecampus.R

// loads coursess into course list recycler view
class CourseAdapter(
    val items: MutableList<Course>,
    private val onOpen: (Course) -> Unit,
    private val onDelete: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.courseName)
        val banner: Button = view.findViewById(R.id.courseBanner)
        val delete: Button = view.findViewById(R.id.courseDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.course_list_entry, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.name.text = items[position].name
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