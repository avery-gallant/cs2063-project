package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class CourseDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val course = intent.getParcelableExtra<Course>("course")

        setContentView(R.layout.activity_course_detail)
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
        val mainText = findViewById<TextView>(R.id.mainText)
        mainText.text= course?.name
        findViewById<View>(R.id.nav).findViewById<Button>(R.id.homeNav)
            .setOnClickListener { toCalendar() }
        navBar.findViewById<Button>(R.id.calcNav).setOnClickListener {
            toCourse()
        }
    }
    fun toCourse() {
        val intent = Intent(this@CourseDetailActivity, CourseListActivity::class.java)
        startActivity(intent)
    }
    fun toCalendar() {
        startActivity(Intent(this, CalendarMonthlyActivity::class.java))
    }
}