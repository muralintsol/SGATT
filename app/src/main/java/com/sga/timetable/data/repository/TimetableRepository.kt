package com.sga.timetable.data.repository

import com.sga.timetable.data.local.dao.ClassroomDao
import com.sga.timetable.data.local.dao.SectionDao
import com.sga.timetable.data.local.dao.SubjectDao
import com.sga.timetable.data.local.dao.TeacherDao
import com.sga.timetable.data.local.dao.TimeSlotDao
import com.sga.timetable.data.local.dao.TimetableEntryDao
import com.sga.timetable.data.local.toDomain
import com.sga.timetable.data.local.toEntity
import com.sga.timetable.domain.model.Classroom
import com.sga.timetable.domain.model.ConflictResult
import com.sga.timetable.domain.model.Section
import com.sga.timetable.domain.model.Subject
import com.sga.timetable.domain.model.Teacher
import com.sga.timetable.domain.model.TeacherScheduleItem
import com.sga.timetable.domain.model.TimeSlot
import com.sga.timetable.domain.model.TimetableCell
import com.sga.timetable.domain.model.TimetableEntry
import com.sga.timetable.domain.model.WeekDays
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

@Singleton
class TimetableRepository @Inject constructor(
    private val sectionDao: SectionDao,
    private val subjectDao: SubjectDao,
    private val teacherDao: TeacherDao,
    private val classroomDao: ClassroomDao,
    private val timeSlotDao: TimeSlotDao,
    private val timetableEntryDao: TimetableEntryDao,
    private val conflictChecker: ConflictChecker
) {
    fun observeSections(): Flow<List<Section>> =
        sectionDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeSubjects(): Flow<List<Subject>> =
        subjectDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeTeachers(): Flow<List<Teacher>> =
        combine(
            teacherDao.observeAll(),
            teacherDao.observeTeacherSubjects()
        ) { entities, crossRefs ->
            val subjectMap = crossRefs.groupBy({ it.teacherId }, { it.subjectId })
            entities.map { entity ->
                entity.toDomain(subjectMap[entity.id].orEmpty())
            }
        }

    fun observeClassrooms(): Flow<List<Classroom>> =
        classroomDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeTimeSlots(): Flow<List<TimeSlot>> =
        timeSlotDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeConflicts(): Flow<List<ConflictResult>> =
        timetableEntryDao.observeAll().map { entries ->
            conflictChecker.findConflicts(entries.map { it.toDomain() })
        }

    fun observeSectionTimetable(sectionId: Long, includeSaturday: Boolean = true): Flow<List<TimetableCell>> {
        val days = if (includeSaturday) WeekDays.allDays else WeekDays.workingDays
        return combine(
            combine(
                timetableEntryDao.observeBySection(sectionId),
                timeSlotDao.observeAll(),
                subjectDao.observeAll(),
                teacherDao.observeAll(),
                classroomDao.observeAll()
            ) { entries, slots, subjects, teachers, rooms ->
                Quintuple(entries, slots, subjects, teachers, rooms)
            },
            observeConflicts()
        ) { data, conflicts ->
            val (entries, slots, subjects, teachers, rooms) = data
            buildCells(
                sectionId = sectionId,
                days = days.toList(),
                entries = entries.map { it.toDomain() },
                slots = slots.map { it.toDomain() },
                subjects = subjects.map { it.toDomain() },
                teachers = teachers.map { it.toDomain() },
                rooms = rooms.map { it.toDomain() },
                conflicts = conflicts
            )
        }
    }

    fun observeTeacherSchedule(teacherId: Long): Flow<List<TeacherScheduleItem>> =
        combine(
            timetableEntryDao.observeByTeacher(teacherId),
            timeSlotDao.observeAll(),
            sectionDao.observeAll(),
            subjectDao.observeAll(),
            classroomDao.observeAll()
        ) { entries, slots, sections, subjects, rooms ->
            val slotMap = slots.associateBy { it.id }
            val sectionMap = sections.associateBy { it.id }
            val subjectMap = subjects.associateBy { it.id }
            val roomMap = rooms.associateBy { it.id }

            entries.mapNotNull { entity ->
                val slot = slotMap[entity.timeSlotId] ?: return@mapNotNull null
                val section = sectionMap[entity.sectionId] ?: return@mapNotNull null
                if (entity.subjectId == null) return@mapNotNull null
                TeacherScheduleItem(
                    dayOfWeek = entity.dayOfWeek,
                    timeSlot = slot.toDomain(),
                    section = section.toDomain(),
                    subject = entity.subjectId?.let { subjectMap[it]?.toDomain() },
                    classroom = entity.roomId?.let { roomMap[it]?.toDomain() },
                    blockType = com.sga.timetable.domain.model.BlockType.fromString(entity.blockType)
                )
            }.sortedWith(compareBy({ it.dayOfWeek }, { it.timeSlot.sortOrder }))
        }

    suspend fun getTeachersForSubject(subjectId: Long): List<Teacher> =
        teacherDao.getBySubject(subjectId).map {
            it.toDomain(teacherDao.getSubjectIds(it.id))
        }

    suspend fun saveSection(section: Section): Long {
        return if (section.id == 0L) {
            sectionDao.insert(section.toEntity())
        } else {
            sectionDao.update(section.toEntity())
            section.id
        }
    }

    suspend fun deleteSection(id: Long) = sectionDao.deleteById(id)

    suspend fun saveSubject(subject: Subject): Long {
        return if (subject.id == 0L) {
            subjectDao.insert(subject.toEntity())
        } else {
            subjectDao.update(subject.toEntity())
            subject.id
        }
    }

    suspend fun deleteSubject(id: Long) = subjectDao.deleteById(id)

    suspend fun saveTeacher(teacher: Teacher): Long {
        val id = if (teacher.id == 0L) {
            teacherDao.insert(teacher.toEntity())
        } else {
            teacherDao.update(teacher.toEntity())
            teacher.id
        }
        teacherDao.clearSubjects(id)
        teacher.subjectIds.forEach { subjectId ->
            teacherDao.insertSubjectCrossRef(
                com.sga.timetable.data.local.entity.TeacherSubjectCrossRef(id, subjectId)
            )
        }
        return id
    }

    suspend fun deleteTeacher(id: Long) = teacherDao.deleteById(id)

    suspend fun saveClassroom(classroom: Classroom): Long {
        return if (classroom.id == 0L) {
            classroomDao.insert(classroom.toEntity())
        } else {
            classroomDao.update(classroom.toEntity())
            classroom.id
        }
    }

    suspend fun deleteClassroom(id: Long) = classroomDao.deleteById(id)

    suspend fun saveTimeSlot(slot: TimeSlot): Long {
        return if (slot.id == 0L) {
            timeSlotDao.insert(slot.toEntity())
        } else {
            timeSlotDao.update(slot.toEntity())
            slot.id
        }
    }

    suspend fun deleteTimeSlot(id: Long) = timeSlotDao.deleteById(id)

    suspend fun saveTimetableEntry(entry: TimetableEntry): Long {
        val existing = timetableEntryDao.getBySection(entry.sectionId)
            .find { it.dayOfWeek == entry.dayOfWeek && it.timeSlotId == entry.timeSlotId }
        val entity = entry.copy(id = existing?.id ?: entry.id).toEntity()
        return if (entity.id == 0L) {
            timetableEntryDao.insert(entity)
        } else {
            timetableEntryDao.update(entity)
            entity.id
        }
    }

    suspend fun deleteTimetableEntry(id: Long) = timetableEntryDao.deleteById(id)

    suspend fun copyDay(
        sourceSectionId: Long,
        targetSectionId: Long,
        dayOfWeek: Int
    ) {
        val sourceEntries = timetableEntryDao.getBySection(sourceSectionId)
            .filter { it.dayOfWeek == dayOfWeek && it.subjectId != null }
            .map {
                it.copy(
                    id = 0,
                    sectionId = targetSectionId
                )
            }
        timetableEntryDao.replaceSectionDay(targetSectionId, dayOfWeek, sourceEntries)
    }

    suspend fun copyWeek(sourceSectionId: Long, targetSectionId: Long, includeSaturday: Boolean) {
        val days = if (includeSaturday) WeekDays.allDays else WeekDays.workingDays
        days.forEach { day -> copyDay(sourceSectionId, targetSectionId, day) }
    }

    suspend fun getAllConflicts(): List<ConflictResult> =
        conflictChecker.findConflicts(timetableEntryDao.getAll().map { it.toDomain() })

    private fun buildCells(
        sectionId: Long,
        days: List<Int>,
        entries: List<TimetableEntry>,
        slots: List<TimeSlot>,
        subjects: List<Subject>,
        teachers: List<Teacher>,
        rooms: List<Classroom>,
        conflicts: List<ConflictResult>
    ): List<TimetableCell> {
        val subjectMap = subjects.associateBy { it.id }
        val teacherMap = teachers.associateBy { it.id }
        val roomMap = rooms.associateBy { it.id }
        val entryMap = entries.associateBy { "${it.dayOfWeek}-${it.timeSlotId}" }

        return days.flatMap { day ->
            slots.filter { it.isTeaching }.map { slot ->
                val entry = entryMap["$day-${slot.id}"]
                val entryConflicts = entry?.let { e ->
                    conflicts.filter { it.entryId == e.id || it.conflictingEntryId == e.id }
                } ?: emptyList()
                TimetableCell(
                    dayOfWeek = day,
                    timeSlot = slot,
                    entry = entry,
                    subject = entry?.subjectId?.let { subjectMap[it] },
                    teacher = entry?.teacherId?.let { teacherMap[it] },
                    classroom = entry?.roomId?.let { roomMap[it] },
                    conflicts = entryConflicts
                )
            }
        }
    }
}
