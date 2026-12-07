package ca.unb.mobiledev.ecampus.models

import java.time.LocalDateTime


// should make description actually display somewhere
data class Course(
    val name: String,
    val description: String,
    val id: Int,
    val color: Int
) {
    val events: MutableList<Event> = mutableListOf()

    // get earliest event that hasn't started yet, or null. events already in progress count as past
    fun getNextEvent(now: LocalDateTime = LocalDateTime.now()): Event? {
        return events.sortedWith(compareBy({ it.date }, { it.time }))
            .firstOrNull { !LocalDateTime.of(it.date, it.time).isBefore(now) }
    }
}