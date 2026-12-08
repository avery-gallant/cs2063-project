package ca.unb.mobiledev.ecampus

import android.content.Context
import ca.unb.mobiledev.ecampus.models.Course
import ca.unb.mobiledev.ecampus.models.Event
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId


// loads and saves json data
object CourseRepository {
    val courses: MutableList<Course> = mutableListOf()
    private var file: File? = null
    private var loaded = false
    private var appContext: Context? = null

    // used to ensure data is loaded. could use some error handling in case of malformed input file
    fun loadIfNot(context: Context) {
        appContext = context.applicationContext
        if (loaded) return
        val f = File(context.applicationContext.filesDir, "courses.json")
        file = f
        if (f.exists() && f.length() > 0) {
            val arr = JSONArray(f.readText())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.getInt("id")
                val course = Course(
                    o.getString("name"),
                    o.optString("description"),
                    id,
                    o.getInt("color")
                )
                val events = o.getJSONArray("events")
                for (j in 0 until events.length()) {
                    val e = events.getJSONObject(j)
                    course.events.add(
                        Event(
                            e.getString("name"),
                            LocalDate.parse(e.getString("date")),
                            LocalTime.parse(e.getString("time")),
                            id,
                            e.getInt("duration")
                        )
                    )
                }

                courses.add(course)
            }
        }
        loaded = true
    }

    fun save() {
        val arr = JSONArray()
        courses.forEach { c ->
            val events = JSONArray()
            c.events.forEach { e ->
                events.put(
                    JSONObject()
                        .put("name", e.name)
                        .put("date", e.date.toString())
                        .put("time", e.time.toString())
                        .put("duration", e.durationMinutes)
                )
            }
            arr.put(
                JSONObject()
                    .put("name", c.name)
                    .put("description", c.description)
                    .put("id", c.id)
                    .put("color", c.color)
                    .put("events", events)
            )
        }
        file?.writeText(arr.toString())

        // keep notification scheduling in sync
        appContext?.let { NotificationScheduleHelper.reschedule(it) }
    }
    // exports just essential data. figured it'd be best not to share course info and event names
    // with other ppl, kind of a privacy concern
    // would be nice to have an option for a full export for archive not sharing
    fun exportEvents(selected: List<Course>): String {
        val arr = JSONArray()
        selected.forEach {c ->
            val events = JSONArray()
            c.events.forEach { e ->
                events.put(
                    JSONObject()
                        .put("date", e.date.toString())
                        .put("time", e.time.toString())
                        .put("duration", e.durationMinutes)
                )
            }
            arr.put(JSONObject().put("color",c.color).put("events",events))
        }
        return JSONObject()
            .put("calendar", arr)
            .toString(2)
    }

    var importedCalendar: List<Event> = emptyList()
    //this one could really use validation since really any json file can be imported
    fun importCalendar(json: String) {
        val result = mutableListOf<Event>()
        val calendar = JSONObject(json).getJSONArray("calendar")
        for (i in 0 until calendar.length()) {
            val events = calendar.getJSONObject(i).getJSONArray("events")
            for (j in 0 until events.length()) {
                val e = events.getJSONObject(j)
                result.add(
                    Event(
                        "Busy",
                        LocalDate.parse(e.getString("date")),
                        LocalTime.parse(e.getString("time")),
                        -1,
                        e.getInt("duration")
                    )
                )
            }
        }
        importedCalendar = result
    }

    fun nextId(): Int{
        val maxId:Int? = courses.maxOfOrNull { it.id }
        if (maxId == null)
            return 0
        return maxId+1
    }

    fun getCourse(id: Int): Course?{
        return courses.firstOrNull { it.id == id }
    }

    fun add(course: Course) {
        courses.add(course)
        save()
    }

    fun remove(course: Course) {
        courses.remove(course)
        save()
    }

    fun addEvent(course: Course, event: Event) {
        course.events.add(event)

        save()
    }

    // maybe events should have ids so similar ones arent indistinguishable
    fun removeEvent(course: Course, event: Event) {
        course.events.remove(event)
        save()
    }

    fun eventsForDate(date: LocalDate?): List<Event> =
        courses.flatMap { it.events }.filter { it.date == date }.sortedBy { it.time }

    fun eventsByDate(): Map<LocalDate, List<Event>> =
        courses.flatMap { it.events }.sortedBy { it.time }.groupBy { it.date }


    fun toEpochMillis(date: LocalDate, time: LocalTime): Long {
        val dateTime = LocalDateTime.of(date, time)
        return dateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
}
