package com.sga.timetable.data.local

import com.sga.timetable.data.local.entity.ClassroomEntity
import com.sga.timetable.data.local.entity.SectionEntity
import com.sga.timetable.data.local.entity.SubjectEntity
import com.sga.timetable.data.local.entity.TeacherEntity
import com.sga.timetable.data.local.entity.TeacherSubjectCrossRef
import com.sga.timetable.data.local.entity.TimeSlotEntity

object PreseedData {

    val sections = listOf(
        SectionEntity(code = "SSR", name = "SSR Section", streamFocus = "Physics"),
        SectionEntity(code = "BTS", name = "BTS Section", streamFocus = "Maths"),
        SectionEntity(code = "VR", name = "VR Section", streamFocus = "Chemistry"),
        SectionEntity(code = "VB", name = "VB Section", streamFocus = "Biology")
    )

    val subjects = listOf(
        SubjectEntity(name = "Physics", code = "PHY", colorArgb = 0xFF1565C0L),
        SubjectEntity(name = "Chemistry", code = "CHE", colorArgb = 0xFF6A1B9AL),
        SubjectEntity(name = "Biology", code = "BIO", colorArgb = 0xFF2E7D32L),
        SubjectEntity(name = "Maths", code = "MAT", colorArgb = 0xFFE65100L),
        SubjectEntity(name = "English", code = "ENG", colorArgb = 0xFF455A64L),
        SubjectEntity(name = "Kannada", code = "KAN", colorArgb = 0xFFC62828L)
    )

    val teachers = listOf(
        TeacherEntity(name = "Physics Faculty", code = "PHY-T"),
        TeacherEntity(name = "Chemistry Faculty", code = "CHE-T"),
        TeacherEntity(name = "Biology Faculty", code = "BIO-T"),
        TeacherEntity(name = "Maths Faculty", code = "MAT-T"),
        TeacherEntity(name = "English Faculty", code = "DB"),
        TeacherEntity(name = "Kannada Faculty", code = "RAvi")
    )

    val classrooms = listOf(
        ClassroomEntity(name = "Room 1", type = "Classroom"),
        ClassroomEntity(name = "Room 2", type = "Classroom"),
        ClassroomEntity(name = "Room 3", type = "Classroom"),
        ClassroomEntity(name = "Room 4", type = "Classroom"),
        ClassroomEntity(name = "Physics Lab", type = "Lab"),
        ClassroomEntity(name = "Chemistry Lab", type = "Lab"),
        ClassroomEntity(name = "Biology Lab", type = "Lab"),
        ClassroomEntity(name = "Computer Lab", type = "Lab")
    )

    val timeSlots = listOf(
        TimeSlotEntity(label = "Period 1", startTime = "08:30", endTime = "09:15", sortOrder = 1),
        TimeSlotEntity(label = "Period 2", startTime = "09:15", endTime = "10:00", sortOrder = 2),
        TimeSlotEntity(label = "Period 3", startTime = "10:00", endTime = "10:45", sortOrder = 3),
        TimeSlotEntity(label = "Break", startTime = "10:45", endTime = "11:00", sortOrder = 4, isBreak = true, isTeaching = false),
        TimeSlotEntity(label = "Period 4", startTime = "11:00", endTime = "11:45", sortOrder = 5),
        TimeSlotEntity(label = "Period 5", startTime = "11:45", endTime = "12:30", sortOrder = 6),
        TimeSlotEntity(label = "Lunch", startTime = "12:30", endTime = "13:15", sortOrder = 7, isBreak = true, isTeaching = false),
        TimeSlotEntity(label = "Period 6", startTime = "13:15", endTime = "14:00", sortOrder = 8),
        TimeSlotEntity(label = "Period 7", startTime = "14:00", endTime = "14:45", sortOrder = 9),
        TimeSlotEntity(label = "Period 8", startTime = "14:45", endTime = "15:30", sortOrder = 10),
        TimeSlotEntity(label = "KCET Coaching", startTime = "15:30", endTime = "16:30", sortOrder = 11),
        TimeSlotEntity(label = "NEET Coaching", startTime = "16:30", endTime = "17:30", sortOrder = 12)
    )

    fun teacherSubjectLinks(teacherIds: List<Long>, subjectIds: List<Long>): List<TeacherSubjectCrossRef> {
        return listOf(
            TeacherSubjectCrossRef(teacherIds[0], subjectIds[0]),
            TeacherSubjectCrossRef(teacherIds[1], subjectIds[1]),
            TeacherSubjectCrossRef(teacherIds[2], subjectIds[2]),
            TeacherSubjectCrossRef(teacherIds[3], subjectIds[3]),
            TeacherSubjectCrossRef(teacherIds[4], subjectIds[4]),
            TeacherSubjectCrossRef(teacherIds[5], subjectIds[5])
        )
    }
}
