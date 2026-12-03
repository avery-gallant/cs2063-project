package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import androidx.viewpager2.widget.ViewPager2
import java.time.YearMonth

import java.time.temporal.ChronoUnit
import kotlin.math.abs


class CalendarMonthlyActivity : AppCompatActivity(), CalendarAdapter.OnItemListener {
    private lateinit var monthYearText: TextView
    private lateinit var monthPager: ViewPager2
    private lateinit var pagerAdapter: MonthPagerAdapter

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
        monthPager = findViewById(R.id.monthPager)

        pagerAdapter = MonthPagerAdapter(CalendarUtils.selectedDate, this)
        monthPager.adapter = pagerAdapter
        monthPager.setCurrentItem(MonthPagerAdapter.centerPage, false)
        monthYearText.text = monthYearFromDate(CalendarUtils.selectedDate)

        monthPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val month = pagerAdapter.monthForPosition(position)
                monthYearText.text = monthYearFromDate(month)
                CalendarUtils.selectedDate = month.withDayOfMonth(CalendarUtils.selectedDate.dayOfMonth)

                monthPager.post { pagerAdapter.notifyItemChanged(position) }
            }
        })

        navBar.findViewById<Button>(R.id.calcNav).setOnClickListener { toCourse() }
        findViewById<ImageButton>(R.id.menuButton).setOnClickListener {
            CalendarViewMenu.show(this, it, CalendarViewMenu.MONTH)
        }
    }

    override fun onItemClick(position: Int, date: LocalDate?) {
        if (date == null) return
        CalendarUtils.selectedDate = date
        val target = pagerAdapter.positionForMonth(date)
        if (target != monthPager.currentItem) {
            monthPager.setCurrentItem(target, true)
        } else {
            pagerAdapter.notifyItemChanged(target)
        }
    }

    fun toCourse() {
        startActivity(Intent(this, CourseListActivity::class.java))
    }
}