package ca.unb.mobiledev.ecampus

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding
import ca.unb.mobiledev.ecampus.CalendarUtils.daysInWeekArray
import ca.unb.mobiledev.ecampus.CalendarUtils.monthYearFromDate
import android.annotation.SuppressLint
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ViewConfiguration
import kotlin.math.abs

class CalendarWeeklyActivity : AppCompatActivity() {
    private lateinit var monthYearText: TextView
    private lateinit var dayHeader: LinearLayout
    private lateinit var timeScroll: ScrollView
    private lateinit var timeGrid: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar_weekly)
        CourseRepository.loadIfNot(this)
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

        monthYearText = findViewById(R.id.monthYearTV)
        dayHeader = findViewById(R.id.dayHeader)
        timeScroll = findViewById(R.id.timeScroll)
        timeGrid = findViewById(R.id.timeGrid)

        findViewById<ImageButton>(R.id.menuButton).setOnClickListener {
            CalendarViewMenu.show(this, it, 1)
        }

        timeScroll.doOnLayout {
            timeScroll.scrollTo(0, TimeGrid.yForHour(this@CalendarWeeklyActivity, 7))
        }

        val detector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true

            override fun onFling(
                e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float
            ): Boolean {
                if (e1 == null) return false
                val dx = e2.x - e1.x
                val dy = e2.y - e1.y
                if (abs(dx) > abs(dy) && abs(dx) > 100 && abs(velocityX) > 100) {
                    if (dx < 0) nextWeekAction() else previousWeekAction()
                    return true
                }
                return false
            }
        })

        timeScroll.setOnTouchListener { _, event -> detector.onTouchEvent(event); false }
        dayHeader.setOnTouchListener { _, event -> detector.onTouchEvent(event); true }

    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        monthYearText.text = monthYearFromDate(CalendarUtils.selectedDate)
        val days = daysInWeekArray(CalendarUtils.selectedDate)
        TimeGrid.fillHeader(dayHeader, days)
        TimeGrid.fillGrid(timeGrid, days, showTimes = false)
    }

    fun previousWeekAction() {
        CalendarUtils.selectedDate = CalendarUtils.selectedDate.minusWeeks(1)
        refresh()
    }

    fun nextWeekAction() {
        CalendarUtils.selectedDate = CalendarUtils.selectedDate.plusWeeks(1)
        refresh()
    }

    fun toCourse() {
        val intent = Intent(this@CalendarWeeklyActivity, CourseListActivity::class.java)
        startActivity(intent)
    }
}
