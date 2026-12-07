package ca.unb.mobiledev.ecampus

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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

class AddEventActivity : AppCompatActivity() {

    private lateinit var eventNameET: EditText
    private lateinit var eventDateTV: TextView
    private lateinit var eventTimeTV: TextView
    private lateinit var courseSpinner: Spinner
    private lateinit var durationSpinner: Spinner

    private var courseIds: List<Int> = emptyList()

    private val durationOptions = listOf(
        30, 60, 90, 120, 150, 180, 240
    )

    private var date: LocalDate = CalendarUtils.selectedDate

    private var time: LocalTime =
        LocalTime.now().withSecond(0).withNano(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        CourseRepository.loadIfNot(this)
        setContentView(R.layout.activity_edit_event)

        val courses = CourseRepository.courses.toList()

        if (courses.isEmpty()) {
            Toast.makeText(
                this,
                "Add a course first",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        courseIds = courses.map { it.id }

        eventNameET = findViewById(R.id.eventNameET)
        eventDateTV = findViewById(R.id.eventDateTV)
        eventTimeTV = findViewById(R.id.eventTimeTV)
        courseSpinner = findViewById(R.id.courseSpinner)
        durationSpinner = findViewById(R.id.durationSpinner)

        val courseAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            courses.map { it.name }
        )

        courseAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        courseSpinner.adapter = courseAdapter

        val preselectedCourseId = intent.getIntExtra("courseId", -1)

        val preselectedPosition = courseIds.indexOf(preselectedCourseId)

        courseSpinner.setSelection(
            preselectedPosition.coerceAtLeast(0)
        )

        val durationAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            durationOptions.map { minutes ->
                when {
                    minutes < 60 -> "$minutes minutes"
                    minutes == 60 -> "1 hour"
                    minutes % 60 == 0 -> "${minutes / 60} hours"
                    else -> "${minutes / 60} hr ${minutes % 60} min"
                }
            }
        )

        durationAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        durationSpinner.adapter = durationAdapter
        durationSpinner.setSelection(durationOptions.indexOf(60))

        eventDateTV.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    date = LocalDate.of(year, month + 1, day)
                    updateLabels()
                },
                date.year,
                date.monthValue - 1,
                date.dayOfMonth
            ).show()
        }

        eventTimeTV.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    time = LocalTime.of(hour, minute)
                    updateLabels()
                },
                time.hour,
                time.minute,
                false
            ).show()
        }

        findViewById<View>(R.id.cancelEventButton).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.saveEventButton).setOnClickListener {
            saveEventAction()
        }

        updateLabels()
    }

    private fun updateLabels() {
        eventDateTV.text = CalendarUtils.formattedDate(date)
        eventTimeTV.text = CalendarUtils.formattedTime(time)
    }

    private fun saveEventAction() {
        val name = eventNameET.text.toString().trim()

        if (name.isEmpty()) {
            eventNameET.error = "Enter an event name"
            eventNameET.requestFocus()
            return
        }

        val coursePosition = courseSpinner.selectedItemPosition
        val selectedCourseId = courseIds.getOrNull(coursePosition)

        if (selectedCourseId == null) {
            Toast.makeText(
                this,
                "Select a course",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val selectedCourse = CourseRepository.getCourse(selectedCourseId)

        if (selectedCourse == null) {
            Toast.makeText(
                this,
                "The selected course is no longer available",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        val duration = durationOptions.getOrNull(
            durationSpinner.selectedItemPosition
        ) ?: 60

        val event = Event(
            name,
            date,
            time,
            selectedCourse.id,
            duration
        )

        CourseRepository.addEvent(selectedCourse, event)

        setResult(RESULT_OK)
        finish()
    }
}