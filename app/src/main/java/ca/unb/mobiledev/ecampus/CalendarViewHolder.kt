package ca.unb.mobiledev.ecampus

import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ca.unb.mobiledev.ecampus.adapters.CalendarAdapter.OnItemListener
import java.time.LocalDate


// holds the views for one month-grid cell and forwards clicks to the listener
class CalendarViewHolder(
    itemView: View,
    private val onItemListener: OnItemListener,
    days: ArrayList<LocalDate>
) : RecyclerView.ViewHolder(itemView), View.OnClickListener {
    private val days: ArrayList<LocalDate>
    val parentView: View?
    val dayOfMonth: TextView?
    val eventContainer: LinearLayout?

    init {
        parentView = itemView.findViewById(R.id.parentView)
        dayOfMonth = itemView.findViewById(R.id.cellDayText)
        eventContainer = itemView.findViewById(R.id.eventContainer)
        itemView.setOnClickListener(this)
        itemView.setOnLongClickListener {
            val pos = bindingAdapterPosition
            onItemListener.onItemLongClick(pos, days[pos])
            true // consume so the long press doesnt also fire a click
        }
        this.days = days
    }

    override fun onClick(view: View?) {
        onItemListener.onItemClick(bindingAdapterPosition, days[bindingAdapterPosition])
    }
}
