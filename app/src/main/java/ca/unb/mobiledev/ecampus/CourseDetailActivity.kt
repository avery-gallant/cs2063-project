package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import ca.unb.mobiledev.ecampus.models.Course
import ca.unb.mobiledev.ecampus.models.Event

// just lists events currently. should eventually have other info
// tapping an event should edit
class CourseDetailActivity : AppCompatActivity() {
    private var course: Course? = null
    private lateinit var eventList: ListView
    private var shownEvents: List<Event> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CourseRepository.loadIfNot(this)
        course = CourseRepository.getCourse(intent.getIntExtra("courseId", -1))

        setContentView(R.layout.activity_course_detail)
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
        findViewById<TextView>(R.id.mainText).text = course?.name

        eventList = findViewById(R.id.eventList)
        eventList.setOnItemLongClickListener { _, _, position, _ ->
            confirmDelete(shownEvents[position])
            true
        }

        findViewById<View>(R.id.nav).findViewById<Button>(R.id.homeNav)
            .setOnClickListener { toCalendar() }
        navBar.findViewById<Button>(R.id.calcNav).setOnClickListener {
            toCourse()
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val c = course ?: return
        shownEvents = c.events.sortedWith(compareBy({ it.date }, { it.time }))
        val rows = shownEvents.map {
            "${CalendarUtils.formattedDate(it.date)} ${CalendarUtils.formattedTime(it.time)}\n${it.name}\nDuration: ${CalendarUtils.formattedDuration(it.durationMinutes)}"
        }
        eventList.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, rows)
    }

    // confirm deletion
    private fun confirmDelete(event: Event) {
        AlertDialog.Builder(this)
            .setMessage("Delete \"${event.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                course?.let { CourseRepository.removeEvent(it, event) }
                refresh()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // onclick handler wired from xml
    fun newEventAction(view: View?) {
        startActivity(
            Intent(this, AddEventActivity::class.java).putExtra("courseId", course?.id ?: -1)
        )
    }

    fun toCourse() {
        val intent = Intent(this@CourseDetailActivity, CourseListActivity::class.java)
        startActivity(intent)
    }
    fun toCalendar() {
        startActivity(Intent(this, CalendarMonthlyActivity::class.java))
    }
}