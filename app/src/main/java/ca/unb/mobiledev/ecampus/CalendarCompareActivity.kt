package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding
import ca.unb.mobiledev.ecampus.CalendarUtils.daysInWeekArray
import ca.unb.mobiledev.ecampus.CalendarUtils.formattedMonthYear
import kotlin.math.abs


// cross reference calendar with an imported one. missing ability to exclude own courses from compare. also popup returns on rotate (due to activity relauch?)
class CalendarCompareActivity : AppCompatActivity() {
    private lateinit var monthYearText: TextView
    private lateinit var dayHeader: LinearLayout
    private lateinit var timeScroll: ScrollView
    private lateinit var timeGrid: LinearLayout


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar_compare)
        CourseRepository.loadIfNot(this)

        val tBar = findViewById<View>(R.id.topBar)
        ViewCompat.setOnApplyWindowInsetsListener(tBar) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(top = bars.top)
            insets
        }
        val navBar = findViewById<View>(R.id.nav)
        ViewCompat.setOnApplyWindowInsetsListener(navBar) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(bottom = bars.bottom)
            insets
        }
        navBar.findViewById<Button>(R.id.calcNav).setOnClickListener {
            startActivity(Intent(this, CourseListActivity::class.java))
        }
        navBar.findViewById<Button>(R.id.homeNav).setOnClickListener {
            startActivity(Intent(this, CalendarMonthlyActivity::class.java))
        }

        monthYearText = findViewById(R.id.monthYearTV)
        dayHeader = findViewById(R.id.dayHeader)
        timeScroll = findViewById(R.id.timeScroll)
        timeGrid = findViewById(R.id.timeGrid)

        findViewById<ImageButton>(R.id.menuButton).setOnClickListener {
            CalendarViewMenu.show(this, it, 4)
        }

        timeScroll.doOnLayout {
            timeScroll.scrollTo(0, TimeGrid.yForHour(this@CalendarCompareActivity, 7))
        }

        // this could probably be moved to a helper since its reused elsewhere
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

        pickFile()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun pickFile() {
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult

            val text = contentResolver.openInputStream(uri)
                ?.bufferedReader()?.use { it.readText() } ?: ""
            CourseRepository.importCalendar(text)
            Toast.makeText(this, "Imported ${CourseRepository.importedCalendar.size} event(s)", Toast.LENGTH_LONG).show()
            refresh()
        }.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
    }

    // passing importedEvents switches timegrid into compare mode
    private fun refresh() {
        monthYearText.text = formattedMonthYear(CalendarUtils.selectedDate)
        val days = daysInWeekArray(CalendarUtils.selectedDate)
        val importedCalendar = CourseRepository.importedCalendar
        TimeGrid.fillHeader(dayHeader, days)
        TimeGrid.fillGrid(
            timeGrid, days, showTimes = false,
            importedEvents = if (importedCalendar.isEmpty()) null else importedCalendar
        )
    }

    private fun previousWeekAction() {
        CalendarUtils.selectedDate = CalendarUtils.selectedDate.minusWeeks(1)
        refresh()
    }

    private fun nextWeekAction() {
        CalendarUtils.selectedDate = CalendarUtils.selectedDate.plusWeeks(1)
        refresh()
    }

}
