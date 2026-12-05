package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding

class CalendarDailyActivity : AppCompatActivity() {
    private lateinit var dateText: TextView
    private lateinit var timeScroll: ScrollView
    private lateinit var timeGrid: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar_daily)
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
        dateText = findViewById(R.id.dateTV)
        timeScroll = findViewById(R.id.timeScroll)
        timeGrid = findViewById(R.id.timeGrid)

        findViewById<ImageButton>(R.id.menuButton).setOnClickListener {
            CalendarViewMenu.show(this, it, 2)
        }
        timeScroll.doOnLayout {
            timeScroll.scrollTo(0, TimeGrid.yForHour(this@CalendarDailyActivity, 7))
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val date = CalendarUtils.selectedDate
        dateText.text = CalendarUtils.formattedDate(date)
        TimeGrid.fillGrid(timeGrid, listOf(date), showTimes = true)
    }

    fun toCourse() {
        val intent = Intent(this@CalendarDailyActivity, CourseListActivity::class.java)
        startActivity(intent)
    }
}
