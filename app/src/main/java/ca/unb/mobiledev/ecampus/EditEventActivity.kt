package ca.unb.mobiledev.ecampus
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalTime

class EditEventActivity : AppCompatActivity() {
    private var eventNameET: EditText? = null
    private var eventDateTV: TextView? = null
    private var eventTimeTV: TextView? = null

    private var time: LocalTime? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_event)
        initWidgets()
        time = LocalTime.now()
        eventDateTV!!.setText("Date: " + CalendarUtils.formattedDate(CalendarUtils.selectedDate!!))
        eventTimeTV!!.setText("Time: " + CalendarUtils.formattedTime(time!!))
    }

    private fun initWidgets() {
        eventNameET = findViewById<EditText?>(R.id.eventNameET)
        eventDateTV = findViewById<TextView?>(R.id.eventDateTV)
        eventTimeTV = findViewById<TextView?>(R.id.eventTimeTV)
    }

    fun saveEventAction(view: View?) {
        val eventName = eventNameET!!.getText().toString()
        val newEvent = Event(eventName, CalendarUtils.selectedDate, time)
        Event.eventsList.add(newEvent)
        finish()
    }
}