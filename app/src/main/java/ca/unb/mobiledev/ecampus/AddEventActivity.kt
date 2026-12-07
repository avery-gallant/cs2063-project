package ca.unb.mobiledev.ecampus

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ca.unb.mobiledev.ecampus.models.Event
import java.time.LocalDate
import java.time.LocalTime

// form for creating an event
// theres no way to edit an existing event
class AddEventActivity : AppCompatActivity() {
    private lateinit var eventNameET: EditText
    private lateinit var eventDateTV: TextView
    private lateinit var eventTimeTV: TextView
    private lateinit var courseSpinner: Spinner
    private lateinit var durationSpinner: Spinner
    // durations are just fixed for now
    private val durationOptions = listOf(30, 60, 90, 120, 150, 180, 240)

    private var date: LocalDate = CalendarUtils.selectedDate
    private var time: LocalTime = LocalTime.now().withSecond(0).withNano(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CourseRepository.loadIfNot(this)
        setContentView(R.layout.activity_edit_event)

        val courses = CourseRepository.courses
        if (courses.isEmpty()) {
            Toast.makeText(this, "Add a course first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        eventNameET = findViewById(R.id.eventNameET)
        eventDateTV = findViewById(R.id.eventDateTV)
        eventTimeTV = findViewById(R.id.eventTimeTV)
        courseSpinner = findViewById(R.id.courseSpinner)
        durationSpinner = findViewById(R.id.durationSpinner)

        courseSpinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, courses.map { it.name }
        )
        val preselected = courses.indexOfFirst { it.id == intent.getIntExtra("courseId", -1) }
        courseSpinner.setSelection(preselected.coerceAtLeast(0))

        durationSpinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, durationOptions.map {
                val h = it / 60
                val m = it % 60
                // produces labels like '0 hr 30 min'. could be formatted more naturally
                "$h hr $m min"
            }
        )
        durationSpinner.setSelection(durationOptions.indexOf(60))

        eventDateTV.paintFlags = eventDateTV.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        eventTimeTV.paintFlags = eventTimeTV.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        eventDateTV.setOnClickListener {
            DatePickerDialog(
                this,
                { _, y, m, d -> date = LocalDate.of(y, m + 1, d); updateLabels() },
                date.year, date.monthValue - 1, date.dayOfMonth
            ).show()
        }
        eventTimeTV.setOnClickListener {
            TimePickerDialog(
                this,
                { _, h, min -> time = LocalTime.of(h, min); updateLabels() },
                time.hour, time.minute, false
            ).show()
        }
        updateLabels()
    }

    private fun updateLabels() {
        eventDateTV.text = "Date: " + CalendarUtils.formattedDate(date)
        eventTimeTV.text = "Time: " + CalendarUtils.formattedTime(time)
    }

    // theres no check for events running past midnight
    // and no overlap/conflict warning
    // should have recurrence option
    fun saveEventAction(view: View?) {
        val name = eventNameET.text.toString().trim()
        if (name.isEmpty()) {
            eventNameET.error = "Enter a name"
            return
        }
        val course = CourseRepository.courses[courseSpinner.selectedItemPosition]
        val duration = durationOptions[durationSpinner.selectedItemPosition]
        CourseRepository.addEvent(course, Event(name, date, time, course.id, duration))
        finish()
    }
}
