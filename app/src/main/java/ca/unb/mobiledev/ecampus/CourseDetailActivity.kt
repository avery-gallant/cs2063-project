
package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import ca.unb.mobiledev.ecampus.models.Course
import ca.unb.mobiledev.ecampus.models.Event

class CourseDetailActivity : AppCompatActivity() {

    private var course: Course? = null
    private lateinit var eventList: ListView
    private var shownEvents: List<Event> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        CourseRepository.loadIfNot(this)

        course = CourseRepository.getCourse(
            intent.getIntExtra("courseId", -1)
        )

        if (course == null) {
            finish()
            return
        }

        setContentView(R.layout.activity_course_detail)

        val topBar = findViewById<View>(R.id.topBar)

        ViewCompat.setOnApplyWindowInsetsListener(topBar) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.updatePadding(top = bars.top)
            insets
        }

        val navBar = findViewById<View>(R.id.nav)

        ViewCompat.setOnApplyWindowInsetsListener(navBar) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.updatePadding(bottom = bars.bottom)
            insets
        }

        findViewById<TextView>(R.id.mainText).text = course?.name

        findViewById<ImageButton>(R.id.courseOptions)
            .setOnClickListener {
                showCourseOptions(it)
            }

        eventList = findViewById(R.id.eventList)

        eventList.setOnItemLongClickListener { _, _, position, _ ->
            if (position in shownEvents.indices) {
                confirmDeleteEvent(shownEvents[position])
            }
            true
        }

        navBar.findViewById<Button>(R.id.homeNav)
            .setOnClickListener {
                toCalendar()
            }

        navBar.findViewById<Button>(R.id.calcNav)
            .setOnClickListener {
                toCourse()
            }
    }

    override fun onResume() {
        super.onResume()

        if (course != null && CourseRepository.getCourse(course!!.id) == null) {
            finish()
            return
        }

        refresh()
    }

    private fun refresh() {
        val currentCourse = course ?: return

        shownEvents = currentCourse.events.sortedWith(
            compareBy<Event> { it.date }.thenBy { it.time }
        )

        val rows = shownEvents.map { event ->
            event.name +
                    "\n${CalendarUtils.formattedDate(event.date)}  " +
                    "${CalendarUtils.formattedTime(event.time)}\n" +
                    "Duration: ${CalendarUtils.formattedDuration(event.durationMinutes)}"
        }

        eventList.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            rows
        )
    }

    private fun showCourseOptions(anchor: View) {
        val popup = PopupMenu(this, anchor)

        popup.menu.add("Delete course")

        popup.setOnMenuItemClickListener { item ->
            if (item.title == "Delete course") {
                confirmDeleteCourse()
                true
            } else {
                false
            }
        }

        popup.show()
    }

    private fun confirmDeleteCourse() {
        val currentCourse = course ?: return

        AlertDialog.Builder(this)
            .setTitle("Delete course?")
            .setMessage(
                "Delete \"${currentCourse.name}\"? " +
                        "All events belonging to this course will also be deleted."
            )
            .setPositiveButton("Delete") { _, _ ->
                CourseRepository.remove(currentCourse)
                setResult(RESULT_OK)
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmDeleteEvent(event: Event) {
        AlertDialog.Builder(this)
            .setTitle("Delete event?")
            .setMessage("Delete \"${event.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                course?.let {
                    CourseRepository.removeEvent(it, event)
                }
                refresh()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    fun newEventAction(view: View?) {
        val currentCourse = course ?: return

        startActivity(
            Intent(this, AddEventActivity::class.java)
                .putExtra("courseId", currentCourse.id)
        )
    }

    fun toCourse() {
        startActivity(
            Intent(this, CourseListActivity::class.java)
        )
    }

    fun toCalendar() {
        startActivity(
            Intent(this, CalendarMonthlyActivity::class.java)
        )
    }
}
