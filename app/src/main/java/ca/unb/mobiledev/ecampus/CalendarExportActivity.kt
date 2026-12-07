package ca.unb.mobiledev.ecampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.adapters.ExportCalendarAdapter
import java.io.File
// NOTE: IOException is imported but never used.
import java.time.LocalDate


class CalendarExportActivity : AppCompatActivity() {

    // selection is lost on rotation
    private val selectedIds = mutableSetOf<Int>()

    private val fileName get() = "ecampus_calendar_${LocalDate.now()}.json"

    // 'Calendar saved' always shows even if it errors. could use error handling
    private val saveLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri == null) return@registerForActivityResult
            contentResolver.openOutputStream(uri)?.use { it.write(buildJson().toByteArray()) }
            Toast.makeText(this, "Calendar saved", Toast.LENGTH_SHORT).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CourseRepository.loadIfNot(this)
        setContentView(R.layout.activity_export_calendar)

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
        navBar.findViewById<Button>(R.id.homeNav).setOnClickListener {
            startActivity(Intent(this, CalendarMonthlyActivity::class.java))
        }
        navBar.findViewById<Button>(R.id.calcNav).setOnClickListener {
            startActivity(Intent(this, CourseListActivity::class.java))
        }

        findViewById<RecyclerView>(R.id.exportList).apply {
            layoutManager = LinearLayoutManager(this@CalendarExportActivity)
            adapter = ExportCalendarAdapter(CourseRepository.courses.toList(), selectedIds)
        }

        findViewById<Button>(R.id.exportButton).setOnClickListener { onExportPressed() }
    }

    private fun buildJson(): String =
        CourseRepository.exportEvents(CourseRepository.courses.filter { it.id in selectedIds })

    // checks the selection, then offers save vs share
    private fun onExportPressed() {

        if (selectedIds.isEmpty()) {
            Toast.makeText(this, "No course selected", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Export calendar")
            .setItems(arrayOf("Save to device", "Send in email")) { _, pressed ->
                if (pressed == 0) saveLauncher.launch(fileName) else sendByEmail()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // could use error handling
    private fun sendByEmail() {

            val dir = File(cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, fileName).apply { writeText(buildJson()) }
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)

            val send = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "eCampus calendar export")
                putExtra(Intent.EXTRA_TEXT, "My eCampus calendar is attached.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(send, "Send calendar"))

    }
}
