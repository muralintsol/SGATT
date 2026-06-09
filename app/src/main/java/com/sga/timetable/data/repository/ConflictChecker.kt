package com.sga.timetable.data.repository

import com.sga.timetable.domain.model.ConflictResult
import com.sga.timetable.domain.model.ConflictType
import com.sga.timetable.domain.model.TimetableEntry
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConflictChecker @Inject constructor() {

    fun findConflicts(entries: List<TimetableEntry>): List<ConflictResult> {
        val conflicts = mutableListOf<ConflictResult>()
        val filled = entries.filter { it.subjectId != null }

        filled.forEach { entry ->
            filled.forEach { other ->
                if (isSameEntry(entry, other)) return@forEach
                if (!sameSlot(entry, other)) return@forEach
                if (entry.sectionId > other.sectionId) return@forEach
                if (entry.sectionId == other.sectionId && entry.id >= other.id) return@forEach
                checkTeacher(entry, other, conflicts)
                checkRoom(entry, other, conflicts)
            }
        }
        return conflicts
    }

    fun conflictsForEntry(entry: TimetableEntry, allEntries: List<TimetableEntry>): List<ConflictResult> {
        return findConflicts(allEntries).filter {
            it.entryId == entry.id || it.conflictingEntryId == entry.id
        }
    }

    private fun sameSlot(a: TimetableEntry, b: TimetableEntry): Boolean =
        a.dayOfWeek == b.dayOfWeek && a.timeSlotId == b.timeSlotId

    private fun isSameEntry(a: TimetableEntry, b: TimetableEntry): Boolean {
        if (a.id != 0L && b.id != 0L) return a.id == b.id
        return a.sectionId == b.sectionId &&
            a.dayOfWeek == b.dayOfWeek &&
            a.timeSlotId == b.timeSlotId
    }

    private fun checkTeacher(
        entry: TimetableEntry,
        other: TimetableEntry,
        conflicts: MutableList<ConflictResult>
    ) {
        val teacherId = entry.teacherId ?: return
        val otherTeacherId = other.teacherId ?: return
        if (teacherId == otherTeacherId && entry.sectionId != other.sectionId) {
            conflicts += ConflictResult(
                type = ConflictType.TEACHER,
                entryId = entry.id,
                conflictingEntryId = other.id,
                message = "Teacher assigned to multiple sections at the same time"
            )
        }
    }

    private fun checkRoom(
        entry: TimetableEntry,
        other: TimetableEntry,
        conflicts: MutableList<ConflictResult>
    ) {
        val roomId = entry.roomId ?: return
        val otherRoomId = other.roomId ?: return
        if (roomId == otherRoomId && entry.sectionId != other.sectionId) {
            conflicts += ConflictResult(
                type = ConflictType.ROOM,
                entryId = entry.id,
                conflictingEntryId = other.id,
                message = "Room booked for multiple sections at the same time"
            )
        }
    }
}
