package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.PopupWindow
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.adapters.CourseAdapter
import ca.unb.mobiledev.ecampus.models.Course
import ca.unb.mobiledev.ecampus.models.Event
import com.google.android.material.textfield.TextInputEditText

// courses in list should really show color somewhere
class CourseListActivity : AppCompatActivity()
{
    private lateinit var courseAdapter: CourseAdapter
    private lateinit var courseRecycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CourseRepository.loadIfNot(this)

        setContentView(R.layout.activity_course_list)

        val tBar = findViewById<View>(R.id.topBar)
        ViewCompat.setOnApplyWindowInsetsListener(tBar as View) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(top = bars.top)
            insets
        }
        val navBar = findViewById<View>(R.id.nav)
        ViewCompat.setOnApplyWindowInsetsListener(navBar as View) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(bottom=bars.bottom)
            insets
        }

        courseAdapter = CourseAdapter(
            CourseRepository.courses.asReversed().toMutableList(), ::openCourse, ::deleteCourse
        )

        courseRecycler = findViewById(R.id.courseRecyclerView)
        courseRecycler.layoutManager = LinearLayoutManager(this)
        courseRecycler.adapter = courseAdapter

        findViewById<View>(R.id.nav).findViewById<Button>(R.id.homeNav)
            .setOnClickListener { toCalendar() }
    }

    fun toCalendar() {
        startActivity(Intent(this, CalendarMonthlyActivity::class.java))
    }

    fun newCourse(view: View) {
        val popupView = layoutInflater.inflate(R.layout.new_course_popup, null)
        val popup = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        popup.isOutsideTouchable = false
        popup.elevation = 8f

        var chosenColor = CoursePalette.colors[0]
        CoursePalette.populate(popupView.findViewById(R.id.colorRow), chosenColor) {
            chosenColor = it
        }

        popupView.findViewById<Button>(R.id.buttonCancel).setOnClickListener { popup.dismiss() }
        popupView.findViewById<Button>(R.id.buttonAccept).setOnClickListener {
            val name = popupView.findViewById<TextInputEditText>(R.id.popupCourseName)
                .text.toString().trim()
            if (name.isNotEmpty()) {
                popup.dismiss()
                val course = Course(name, "", CourseRepository.nextId(), chosenColor)
                CourseRepository.add(course)
                courseAdapter.add(course)
                courseRecycler.scrollToPosition(0)
            }
        }
        popup.showAtLocation(findViewById(R.id.mainview), Gravity.CENTER, 0, 0)
    }

    //reflect changes made on details screen
    override fun onResume() {
        super.onResume()
        courseAdapter.notifyDataSetChanged()
    }

    private fun openCourse(course: Course) {
        startActivity(Intent(this, CourseDetailActivity::class.java).putExtra("courseId", course.id))
    }

    private fun deleteCourse(course: Course) {
        AlertDialog.Builder(this)
            .setMessage("Delete \"${course.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                courseAdapter.remove(course)
                CourseRepository.remove(course)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

}
