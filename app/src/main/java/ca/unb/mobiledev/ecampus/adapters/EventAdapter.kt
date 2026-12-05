package ca.unb.mobiledev.ecampus.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import ca.unb.mobiledev.ecampus.CalendarUtils
import ca.unb.mobiledev.ecampus.CourseRepository
import ca.unb.mobiledev.ecampus.models.Event
import ca.unb.mobiledev.ecampus.R

class EventAdapter(context: Context, events: MutableList<Event?>) :
    ArrayAdapter<Event?>(context, 0, events) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        var convertView = convertView
        val event = getItem(position)!!

        if (convertView == null) convertView =
            LayoutInflater.from(getContext()).inflate(R.layout.event_cell, parent, false)

        val eventCellTV = convertView!!.findViewById<TextView>(R.id.eventCellTV)
        eventCellTV.text = event.name + " " + CalendarUtils.formattedTime(event.time)

        convertView.setBackgroundColor(
            ColorUtils.setAlphaComponent(CourseRepository.getCourse(event.courseId)!!.color, 70)
        )
        return convertView
    }
}