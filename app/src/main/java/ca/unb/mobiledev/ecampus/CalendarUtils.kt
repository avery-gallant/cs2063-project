package ca.unb.mobiledev.ecampus
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

object CalendarUtils {
    // current date shared by every calendar screen
    var selectedDate: LocalDate = LocalDate.now()

    fun formattedDate(date: LocalDate): String? {
        val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy")
        return date.format(formatter)
    }


    fun formattedTime(time: LocalTime): String? {
        val formatter = DateTimeFormatter.ofPattern("hh:mm a")
        return time.format(formatter)
    }

    fun formattedMonthYear(date: LocalDate): String? {
        val formatter = DateTimeFormatter.ofPattern("MMMM yyyy")
        return date.format(formatter)
    }
    fun formattedDuration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h == 0 -> "$m min"
            m == 0 -> "$h hr"
            else -> "$h hr $m min"
        }
    }

    // builds array for month grid including leading/trailing days from adjacent months
    fun daysInMonthArray(date: LocalDate): ArrayList<LocalDate> {
        val daysInMonthArray = ArrayList<LocalDate>()
        val yearMonth = YearMonth.from(date)

        val daysInMonth = yearMonth.lengthOfMonth()

        val firstOfMonth = date.withDayOfMonth(1)
        val dayOfWeek = firstOfMonth.getDayOfWeek().value % 7

        for (i in 1..if (daysInMonth+dayOfWeek>35) 42 else 35) {
            if (i <= dayOfWeek){
                var prevMonth = date.minusMonths(1)
                val daysInPrevMonth = prevMonth.lengthOfMonth()
                prevMonth = prevMonth.withDayOfMonth(daysInPrevMonth-dayOfWeek+i)
                daysInMonthArray.add(prevMonth)
            }
            else if (i > daysInMonth + dayOfWeek) {
                var nextMonth = date.plusMonths(1)
                nextMonth = nextMonth.withDayOfMonth(i-daysInMonth-dayOfWeek)
                daysInMonthArray.add(nextMonth)
            }
            else
                daysInMonthArray.add(
                LocalDate.of(
                    date.year,
                    date.month,
                    i - dayOfWeek
                )
            )
        }
        return daysInMonthArray
    }

    // returns the week (sunday to saturday) containing the given date
    fun daysInWeekArray(selectedDate: LocalDate): ArrayList<LocalDate> {
        val days = ArrayList<LocalDate>()
        var current = sundayForDate(selectedDate)
        val endDate = current.plusWeeks(1)

        while (current.isBefore(endDate)) {
            days.add(current)
            current = current.plusDays(1)
        }
        return days
    }

    private fun sundayForDate(current: LocalDate): LocalDate {
        return current.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    }
}