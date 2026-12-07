package ca.unb.mobiledev.ecampus.adapters

import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.CalendarUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit
// supports smooth swiping between calendar pages. not implemented for days and weeks for lack of time
//currently only supports +/- 5 years. also a "return to present" would be nice
class MonthPagerAdapter(
    private val centerMonth: LocalDate,
    private val listener: CalendarAdapter.OnItemListener
) : RecyclerView.Adapter<MonthPagerAdapter.PageViewHolder>() {

    companion object {
        val centerPage = 60
        val pageCount:Int = centerPage * 2 + 1
    }

    class PageViewHolder(val grid: RecyclerView) : RecyclerView.ViewHolder(grid)

    fun monthForPosition(position: Int): LocalDate {
        return centerMonth.plusMonths((position - centerPage).toLong())
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val grid = RecyclerView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            layoutManager = object : GridLayoutManager(parent.context, 7) {
                override fun canScrollVertically() = false
            }
        }
        return PageViewHolder(grid)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        val days = CalendarUtils.daysInMonthArray(monthForPosition(position))
        holder.grid.adapter = CalendarAdapter(days, listener)
    }

    override fun getItemCount():Int{
        return pageCount
    }
}