package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.adapters.CalendarAdapter.OnItemListener
import ca.unb.mobiledev.ecampus.CalendarUtils.daysInWeekArray
import ca.unb.mobiledev.ecampus.CalendarUtils.monthYearFromDate
import ca.unb.mobiledev.ecampus.adapters.CalendarAdapter
import ca.unb.mobiledev.ecampus.adapters.EventAdapter
import java.time.LocalDate
import kotlin.jvm.java

class CalendarWeeklyActivity : AppCompatActivity(), OnItemListener {
    lateinit var monthYearText: TextView
    lateinit var calendarRecyclerView: RecyclerView
    lateinit var eventListView: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar_weekly)
        val tBar = findViewById<ConstraintLayout>(R.id.topBar)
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
        navBar.findViewById<Button>(R.id.calcNav).setOnClickListener {
            toCourse()
        }
        initWidgets()
        setWeekView()
        findViewById< ImageButton>(R.id.menuButton).setOnClickListener {
            CalendarViewMenu.show(this, it, 1)
        }
    }

    private fun initWidgets() {
        calendarRecyclerView = findViewById(R.id.calendarRecyclerView)
        monthYearText = findViewById(R.id.monthYearTV)
        eventListView = findViewById(R.id.eventListView)
    }

    private fun setWeekView() {
        monthYearText.text = monthYearFromDate(CalendarUtils.selectedDate)
        val days: ArrayList<LocalDate> = daysInWeekArray(CalendarUtils.selectedDate)

        val calendarAdapter = CalendarAdapter(days, this)
        val layoutManager: RecyclerView.LayoutManager =
            GridLayoutManager(applicationContext, 7)
        calendarRecyclerView.setLayoutManager(layoutManager)
        calendarRecyclerView.setAdapter(calendarAdapter)
        setEventAdapter()
    }


    fun previousWeekAction(view: View?) {
        CalendarUtils.selectedDate = CalendarUtils.selectedDate.minusWeeks(1)
        setWeekView()
    }

    fun nextWeekAction(view: View?) {
        CalendarUtils.selectedDate = CalendarUtils.selectedDate.plusWeeks(1)
        setWeekView()
    }

    override fun onItemClick(position: Int, date: LocalDate?) {
        if (date !=null) {
            CalendarUtils.selectedDate = date
            setWeekView()
        }
    }

    override fun onResume() {
        super.onResume()
        setEventAdapter()
    }

    private fun setEventAdapter() {
        val eventAdapter = EventAdapter(
            applicationContext,
            ArrayList(CourseRepository.eventsForDate(CalendarUtils.selectedDate))
        )
        eventListView.setAdapter(eventAdapter)
    }

    fun newEventAction(view: View?) {
        startActivity(Intent(this, EditEventActivity::class.java))
    }
    fun toCourse() {
        val intent = Intent(this@CalendarWeeklyActivity, CourseListActivity::class.java)
        startActivity(intent)
    }


}