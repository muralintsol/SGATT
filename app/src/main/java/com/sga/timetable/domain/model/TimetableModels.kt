package com.sga.timetable.domain.model

data class Section(
    val id: Long = 0,
    val code: String,
    val name: String,
    val streamFocus: String
)

data class Subject(
    val id: Long = 0,
    val name: String,
    val code: String,
    val colorArgb: Long
)

data class Teacher(
    val id: Long = 0,
    val name: String,
    val code: String,
    val subjectIds: List<Long> = emptyList()
)

data class Classroom(
    val id: Long = 0,
    val name: String,
    val type: String
)

data class TimeSlot(
    val id: Long = 0,
    val label: String,
    val startTime: String,
    val endTime: String,
    val sortOrder: Int,
    val isBreak: Boolean = false,
    val isTeaching: Boolean = true
)

data class TimetableEntry(
    val id: Long = 0,
    val sectionId: Long,
    val dayOfWeek: Int,
    val timeSlotId: Long,
    val subjectId: Long? = null,
    val teacherId: Long? = null,
    val roomId: Long? = null,
    val blockType: BlockType = BlockType.REGULAR
)

data class TimetableCell(
    val dayOfWeek: Int,
    val timeSlot: TimeSlot,
    val entry: TimetableEntry?,
    val subject: Subject?,
    val teacher: Teacher?,
    val classroom: Classroom?,
    val conflicts: List<ConflictResult> = emptyList()
)

data class TeacherScheduleItem(
    val dayOfWeek: Int,
    val timeSlot: TimeSlot,
    val section: Section,
    val subject: Subject?,
    val classroom: Classroom?,
    val blockType: BlockType
)

object WeekDays {
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    const val MONDAY = 1
    const val SATURDAY = 6
    val workingDays = 1..5
    val allDays = 1..6
}
