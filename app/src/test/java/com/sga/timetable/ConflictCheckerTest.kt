package com.sga.timetable

import com.sga.timetable.data.repository.ConflictChecker
import com.sga.timetable.domain.model.BlockType
import com.sga.timetable.domain.model.ConflictType
import com.sga.timetable.domain.model.TimetableEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ConflictCheckerTest {

    private lateinit var checker: ConflictChecker

    @Before
    fun setup() {
        checker = ConflictChecker()
    }

    @Test
    fun detectsTeacherConflictAcrossSections() {
        val entries = listOf(
            entry(id = 1, sectionId = 1, day = 1, slot = 1, teacherId = 10, roomId = 1),
            entry(id = 2, sectionId = 2, day = 1, slot = 1, teacherId = 10, roomId = 2)
        )
        val conflicts = checker.findConflicts(entries)
        assertEquals(1, conflicts.size)
        assertEquals(ConflictType.TEACHER, conflicts.first().type)
    }

    @Test
    fun detectsRoomConflictAcrossSections() {
        val entries = listOf(
            entry(id = 1, sectionId = 1, day = 2, slot = 3, teacherId = 10, roomId = 5),
            entry(id = 2, sectionId = 3, day = 2, slot = 3, teacherId = 11, roomId = 5)
        )
        val conflicts = checker.findConflicts(entries)
        assertEquals(1, conflicts.size)
        assertEquals(ConflictType.ROOM, conflicts.first().type)
    }

    @Test
    fun noConflictForSameTeacherDifferentSlots() {
        val entries = listOf(
            entry(id = 1, sectionId = 1, day = 1, slot = 1, teacherId = 10),
            entry(id = 2, sectionId = 2, day = 1, slot = 2, teacherId = 10)
        )
        assertTrue(checker.findConflicts(entries).isEmpty())
    }

    @Test
    fun noConflictForEmptySlots() {
        val entries = listOf(
            entry(id = 1, sectionId = 1, day = 1, slot = 1, subjectId = null)
        )
        assertTrue(checker.findConflicts(entries).isEmpty())
    }

    private fun entry(
        id: Long,
        sectionId: Long,
        day: Int,
        slot: Long,
        subjectId: Long? = 1,
        teacherId: Long? = 2,
        roomId: Long? = 3
    ) = TimetableEntry(
        id = id,
        sectionId = sectionId,
        dayOfWeek = day,
        timeSlotId = slot,
        subjectId = subjectId,
        teacherId = teacherId,
        roomId = roomId,
        blockType = BlockType.REGULAR
    )
}
