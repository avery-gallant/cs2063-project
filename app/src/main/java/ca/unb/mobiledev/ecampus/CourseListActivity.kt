package ca.unb.mobiledev.ecampus

import kotlinx.parcelize.Parcelize
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.PopupWindow
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

var maxId:Int = 0

@Parcelize
data class Course(
    val name: String,
    val description: String,
    val id: Int
) : Parcelable
public class CourseListActivity : AppCompatActivity()
{
    private lateinit var courseAdapter: CourseAdapter
    private lateinit var courseRecycler: RecyclerView
    private val coursesFile get() = File(filesDir, "courses.json")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_course_list)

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

        val saved = readCourses()
        maxId = saved.maxOfOrNull { it.id } ?: 0
        courseAdapter = CourseAdapter(saved.reversed().toMutableList(), ::openCourse, ::deleteCourse)

        courseRecycler = findViewById(R.id.courseRecyclerView)
        courseRecycler.layoutManager = LinearLayoutManager(this)
        courseRecycler.adapter = courseAdapter

        findViewById<View>(R.id.nav).findViewById<Button>(R.id.homeNav)
            .setOnClickListener { toCalendar() }
    }

    fun toCalendar() {
        startActivity(Intent(this, CalendarMonthlyActivity::class.java))
    }

    fun newCourse(view: View) {
        val popupView = layoutInflater.inflate(R.layout.new_course_popup, null)
        val popup = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        popup.isOutsideTouchable = false
        popup.elevation = 8f

        popupView.findViewById<Button>(R.id.buttonCancel).setOnClickListener { popup.dismiss() }
        popupView.findViewById<Button>(R.id.buttonAccept).setOnClickListener {
            val name = popupView.findViewById<TextInputEditText>(R.id.popupCourseName)
                .text.toString().trim()
            if (name.isNotEmpty()) {
                popup.dismiss()
                courseAdapter.addFirst(Course(name, "", ++maxId))
                courseRecycler.scrollToPosition(0)
                saveCourses()
            }
        }
        popup.showAtLocation(findViewById(R.id.mainview), Gravity.CENTER, 0, 0)
    }

    private fun openCourse(course: Course) {
        startActivity(Intent(this, CourseDetailActivity::class.java).putExtra("course", course))
    }

    private fun deleteCourse(course: Course) {
        courseAdapter.remove(course)
        saveCourses()
    }

    private fun readCourses(): List<Course> {
        if (!coursesFile.exists()) return emptyList()
        val arr = JSONArray(coursesFile.readText())
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Course(o.getString("name"), o.optString("description"), o.getInt("id"))
        }
    }

    private fun saveCourses() {
        val arr = JSONArray()
        courseAdapter.items.asReversed().forEach {
            arr.put(JSONObject()
                .put("name", it.name)
                .put("description", it.description)
                .put("id", it.id))
        }
        coursesFile.writeText(arr.toString())
    }
}