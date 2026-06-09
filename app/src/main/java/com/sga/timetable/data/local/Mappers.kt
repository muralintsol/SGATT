package com.sga.timetable.data.local

import com.sga.timetable.data.local.entity.ClassroomEntity
import com.sga.timetable.data.local.entity.SectionEntity
import com.sga.timetable.data.local.entity.SubjectEntity
import com.sga.timetable.data.local.entity.TeacherEntity
import com.sga.timetable.data.local.entity.TimeSlotEntity
import com.sga.timetable.data.local.entity.TimetableEntryEntity
import com.sga.timetable.domain.model.BlockType
import com.sga.timetable.domain.model.Classroom
import com.sga.timetable.domain.model.Section
import com.sga.timetable.domain.model.Subject
import com.sga.timetable.domain.model.Teacher
import com.sga.timetable.domain.model.TimeSlot
import com.sga.timetable.domain.model.TimetableEntry

fun SectionEntity.toDomain() = Section(id, code, name, streamFocus)
fun Section.toEntity() = SectionEntity(id, code, name, streamFocus)

fun SubjectEntity.toDomain() = Subject(id, name, code, colorArgb)
fun Subject.toEntity() = SubjectEntity(id, name, code, colorArgb)

fun TeacherEntity.toDomain(subjectIds: List<Long> = emptyList()) =
    Teacher(id, name, code, subjectIds)

fun Teacher.toEntity() = TeacherEntity(id, name, code)

fun ClassroomEntity.toDomain() = Classroom(id, name, type)
fun Classroom.toEntity() = ClassroomEntity(id, name, type)

fun TimeSlotEntity.toDomain() = TimeSlot(id, label, startTime, endTime, sortOrder, isBreak, isTeaching)
fun TimeSlot.toEntity() = TimeSlotEntity(id, label, startTime, endTime, sortOrder, isBreak, isTeaching)

fun TimetableEntryEntity.toDomain() = TimetableEntry(
    id = id,
    sectionId = sectionId,
    dayOfWeek = dayOfWeek,
    timeSlotId = timeSlotId,
    subjectId = subjectId,
    teacherId = teacherId,
    roomId = roomId,
    blockType = BlockType.fromString(blockType)
)

fun TimetableEntry.toEntity() = TimetableEntryEntity(
    id = id,
    sectionId = sectionId,
    dayOfWeek = dayOfWeek,
    timeSlotId = timeSlotId,
    subjectId = subjectId,
    teacherId = teacherId,
    roomId = roomId,
    blockType = blockType.name
)
