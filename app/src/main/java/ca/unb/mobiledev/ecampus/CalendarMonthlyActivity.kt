package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import ca.unb.mobiledev.ecampus.CalendarUtils.formattedMonthYear
import java.time.LocalDate
// NOTE: this kotlin.jvm.java import is unnecessary.
import kotlin.jvm.java
import android.widget.ImageButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.viewpager2.widget.ViewPager2
import ca.unb.mobiledev.ecampus.adapters.CalendarAdapter
import ca.unb.mobiledev.ecampus.adapters.MonthPagerAdapter


class CalendarMonthlyActivity : AppCompatActivity(), CalendarAdapter.OnItemListener {
    private lateinit var monthYearText: TextView
    private lateinit var monthPager: ViewPager2
    private lateinit var pagerAdapter: MonthPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar_monthly)
        CourseRepository.loadIfNot(this)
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
        monthYearText.text = formattedMonthYear(CalendarUtils.selectedDate)

        // on page change make sure selected day is updated nicely
        monthPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val month = pagerAdapter.monthForPosition(position)
                monthYearText.text = formattedMonthYear(month)
                CalendarUtils.selectedDate = month.withDayOfMonth(
                    minOf(CalendarUtils.selectedDate.dayOfMonth, month.lengthOfMonth())
                )

                monthPager.post { pagerAdapter.notifyItemChanged(position) }
            }
        })

        navBar.findViewById<Button>(R.id.calcNav).setOnClickListener { toCourse() }
        findViewById<ImageButton>(R.id.menuButton).setOnClickListener {
            CalendarViewMenu.show(this, it, 0)
        }
    }

    // select tapped date
    override fun onItemClick(position: Int, date: LocalDate?) {
        if (date == null) return
        CalendarUtils.selectedDate = date
        pagerAdapter.notifyItemChanged(monthPager.currentItem)
    }

    // add new event page for long pressed day
    override fun onItemLongClick(position: Int, date: LocalDate?) {
        if (date == null) return
        CalendarUtils.selectedDate = date
        startActivity(Intent(this, AddEventActivity::class.java))
    }

    override fun onResume() {
        super.onResume()
        pagerAdapter.notifyDataSetChanged()
    }

    fun toCourse() {
        startActivity(Intent(this, CourseListActivity::class.java))
    }
}