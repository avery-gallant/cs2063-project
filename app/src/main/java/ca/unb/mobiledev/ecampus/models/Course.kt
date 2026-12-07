package ca.unb.mobiledev.ecampus.models
// description is stored but never shown or editable
data class Course(
    val name: String,
    val description: String,
    val id: Int,
    val color: Int
) {
    val events: MutableList<Event> = mutableListOf()
}