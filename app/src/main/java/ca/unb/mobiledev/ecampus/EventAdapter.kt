package ca.unb.mobiledev.ecampus

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import kotlin.plus

class EventAdapter(context: Context, events: MutableList<Event?>) :
    ArrayAdapter<Event?>(context, 0, events) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        var convertView = convertView
        val event = getItem(position)

        if (convertView == null) convertView =
            LayoutInflater.from(getContext()).inflate(R.layout.event_cell, parent, false)

        val eventCellTV = convertView!!.findViewById<TextView>(R.id.eventCellTV)

        val eventTitle = event!!.name + " " + CalendarUtils.formattedTime(event.time!!)
        eventCellTV.setText(eventTitle)
        return convertView
    }
}