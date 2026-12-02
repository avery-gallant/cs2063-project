package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.CalendarUtils.daysInMonthArray
import ca.unb.mobiledev.ecampus.CalendarUtils.monthYearFromDate
import java.time.LocalDate
import kotlin.jvm.java
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.ImageButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import kotlin.math.abs


class CalendarMonthlyActivity : AppCompatActivity(), CalendarAdapter.OnItemListener
{
    private lateinit var monthYearText : TextView
    private lateinit var calendarRecyclerView : RecyclerView
    private lateinit var gestureDetector: GestureDetector

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_calendar_monthly)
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
        monthYearText = findViewById(R.id.monthYearTV)
        calendarRecyclerView= findViewById(R.id.caledarRecyclerView)
        setMonthView()


        navBar.findViewById<Button>(R.id.calcNav).setOnClickListener {
            toCourse()
        }
        findViewById<ImageButton>(R.id.menuButton).setOnClickListener {
            CalendarViewMenu.show(this, it, CalendarViewMenu.MONTH)
        }
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true

            override fun onFling(
                e1: MotionEvent?, e2: MotionEvent,
                velocityX: Float, velocityY: Float
            ): Boolean {
                if (e1 == null) return false
                val dx = e2.x - e1.x
                val dy = e2.y - e1.y
                if (abs(dx) > abs(dy) && abs(dx) > 100 && abs(velocityX) > 100) {
                    if (dx < 0) nextMonthAction() else previousMonthAction()
                    return true
                }
                return false
            }
        })
    }
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(ev)
        return super.dispatchTouchEvent(ev)
    }
    private fun setMonthView() {
        monthYearText.text = monthYearFromDate(CalendarUtils.selectedDate)
        val daysInMonth: ArrayList<LocalDate> = daysInMonthArray(CalendarUtils.selectedDate)
        val calendarAdapter = CalendarAdapter(daysInMonth, this)
        val layoutManager: RecyclerView.LayoutManager = object : GridLayoutManager(applicationContext, 7){
            override fun canScrollVertically(): Boolean {
                return false
            }
        }
        calendarRecyclerView.setLayoutManager(layoutManager)
        calendarRecyclerView.setAdapter(calendarAdapter)
    }

    fun previousMonthAction() {
        CalendarUtils.selectedDate = CalendarUtils.selectedDate.minusMonths(1)
        setMonthView()
    }

    fun nextMonthAction() {
        CalendarUtils.selectedDate = CalendarUtils.selectedDate.plusMonths(1)
        setMonthView()
    }

    override fun onItemClick(position: Int, date: LocalDate?) {
        if (date !=null){
            CalendarUtils.selectedDate = date
            setMonthView()
        }
    }
    fun toCourse() {
        val intent = Intent(this@CalendarMonthlyActivity, CourseListActivity::class.java)
        startActivity(intent)
    }
}
