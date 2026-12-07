package ca.unb.mobiledev.ecampus

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.LinearLayout

// fixed set of selectable course colors plus a helper that draws the swatch picker
object CoursePalette {
    val colors: List<Int> = listOf(
        0xFFE53935.toInt(), // red
        0xFFFB8C00.toInt(), // orange
        0xFF43A047.toInt(), // green
        0xFF1E88E5.toInt(), // blue
        0xFF8E24AA.toInt(), // purple
        0xFF00897B.toInt()  // teal
    )

    // built in code cause I couldnt think of a good way to do it in xml
    fun populate(row: LinearLayout, selected: Int, onPick: (Int) -> Unit) {
        row.removeAllViews()
        val d = row.resources.displayMetrics.density
        val size = (28 * d).toInt()
        val margin = (4 * d).toInt()
        colors.forEach { color ->
            val swatch = View(row.context)
            swatch.layoutParams = LinearLayout.LayoutParams(size, size).apply {
                setMargins(margin, margin, margin, margin)
            }
            swatch.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(color)
                if (color == selected) setStroke((3 * d).toInt(), Color.BLACK)
            }
            swatch.setOnClickListener {
                onPick(color)
                populate(row, color, onPick)
            }
            row.addView(swatch)
        }
    }
}
