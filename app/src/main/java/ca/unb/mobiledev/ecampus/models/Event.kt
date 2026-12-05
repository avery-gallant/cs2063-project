package ca.unb.mobiledev.ecampus.models

import java.time.LocalDate
import java.time.LocalTime

data class Event(
    val name: String,
    val date: LocalDate,
    val time: LocalTime,
    val courseId: Int,
    val durationMinutes: Int = 60
)