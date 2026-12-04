package ca.unb.mobiledev.ecampus

data class Course(
    val name: String,
    val description: String,
    val id: Int,
    val color: Int
) {
    val events: MutableList<Event> = mutableListOf()
}
