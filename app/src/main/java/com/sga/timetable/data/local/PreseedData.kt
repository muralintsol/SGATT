package com.sga.timetable.data.local

import com.sga.timetable.data.local.entity.ClassroomEntity
import com.sga.timetable.data.local.entity.SectionEntity
import com.sga.timetable.data.local.entity.SubjectEntity
import com.sga.timetable.data.local.entity.TeacherEntity
import com.sga.timetable.data.local.entity.TeacherSubjectCrossRef
import com.sga.timetable.data.local.entity.TimeSlotEntity

object PreseedData {

    val sections = listOf(
        SectionEntity(code = "PU1G1", name = "PU 1 G1", streamFocus = "PU Year 1"),
        SectionEntity(code = "PU1G2", name = "PU 1 G2", streamFocus = "PU Year 1"),
        SectionEntity(code = "PU2G1", name = "PU 2 G1", streamFocus = "PU Year 2"),
        SectionEntity(code = "PU2G2", name = "PU 2 G2", streamFocus = "PU Year 2")
    )

    val subjects = listOf(
        SubjectEntity(name = "Physics", code = "PHY", colorArgb = 0xFF1565C0L),
        SubjectEntity(name = "Chemistry", code = "CHE", colorArgb = 0xFF6A1B9AL),
        SubjectEntity(name = "Biology", code = "BIO", colorArgb = 0xFF2E7D32L),
        SubjectEntity(name = "Maths", code = "MAT", colorArgb = 0xFFE65100L),
        SubjectEntity(name = "English", code = "ENG", colorArgb = 0xFF455A64L),
        SubjectEntity(name = "Kannada", code = "KAN", colorArgb = 0xFFC62828L),
        SubjectEntity(name = "Hindi", code = "HIN", colorArgb = 0xFFAD1457L),
        SubjectEntity(name = "Computer Science", code = "CS", colorArgb = 0xFF4527A0L)
    )

    val teachers = listOf(
        TeacherEntity(name = "Samba Shiva Rao", code = "SSR"),
        TeacherEntity(name = "Varun", code = "VR"),
        TeacherEntity(name = "Veerabhadriah", code = "VB"),
        TeacherEntity(name = "Tippeswamy", code = "TIP"),
        TeacherEntity(name = "Ravi", code = "Ravi"),
        TeacherEntity(name = "Devendrappa", code = "DEV"),
        TeacherEntity(name = "Soubhagya Lakshmi", code = "SL"),
        TeacherEntity(name = "Chandra Shekar", code = "CS")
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
            TeacherSubjectCrossRef(teacherIds[0], subjectIds[0]), // Physics — Samba Shiva Rao
            TeacherSubjectCrossRef(teacherIds[1], subjectIds[1]), // Chemistry — Varun
            TeacherSubjectCrossRef(teacherIds[2], subjectIds[2]), // Biology — Veerabhadriah
            TeacherSubjectCrossRef(teacherIds[3], subjectIds[3]), // Maths — Tippeswamy
            TeacherSubjectCrossRef(teacherIds[4], subjectIds[4]), // English — Ravi
            TeacherSubjectCrossRef(teacherIds[5], subjectIds[5]), // Kannada — Devendrappa
            TeacherSubjectCrossRef(teacherIds[6], subjectIds[6]), // Hindi — Soubhagya Lakshmi
            TeacherSubjectCrossRef(teacherIds[7], subjectIds[7])  // Computer Science — Chandra Shekar
        )
    }
}
