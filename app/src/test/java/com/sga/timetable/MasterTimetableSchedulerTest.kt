package com.sga.timetable

import com.sga.timetable.data.local.MasterTimetableScheduler
import com.sga.timetable.data.local.entity.TimetableEntryEntity
import com.sga.timetable.data.local.toDomain
import com.sga.timetable.data.repository.ConflictChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MasterTimetableSchedulerTest {

    private val checker = ConflictChecker()

    @Test
    fun generatesConflictFreeMasterTimetable() {
        val sections = mapOf("PU1G1" to 1L, "PU1G2" to 2L, "PU2G1" to 3L, "PU2G2" to 4L)
        val subjects = mapOf(
            "PHY" to 1L, "CHE" to 2L, "BIO" to 3L, "MAT" to 4L,
            "ENG" to 5L, "KAN" to 6L, "HIN" to 7L, "CS" to 8L
        )
        val teachers = mapOf(
            "SSR" to 1L, "VR" to 2L, "VB" to 3L, "TIP" to 4L,
            "Ravi" to 5L, "DEV" to 6L, "SL" to 7L, "CS" to 8L
        )
        val rooms = mapOf(
            "Room 1" to 1L, "Room 2" to 2L, "Room 3" to 3L, "Room 4" to 4L,
            "Physics Lab" to 5L, "Chemistry Lab" to 6L, "Biology Lab" to 7L, "Computer Lab" to 8L
        )
        val regularSlotIds = (1L..8L).toList()
        val context = MasterTimetableScheduler.Context(
            sectionsByCode = sections,
            subjectsByCode = subjects,
            teachersByCode = teachers,
            roomsByName = rooms,
            regularSlotIds = regularSlotIds,
            kcetSlotId = 9L,
            neetSlotId = 10L
        )

        val entries = MasterTimetableScheduler.build(context)
        assertTrue(entries.isNotEmpty())

        val domainEntries = entries.withIds().map { it.toDomain() }
        assertTrue(checker.findConflicts(domainEntries).isEmpty())

        val engId = subjects.getValue("ENG")
        val kanId = subjects.getValue("KAN")
        val regularSlots = regularSlotIds.toSet()

        sections.forEach { (code, sectionId) ->
            val regular = entries.filter {
                it.sectionId == sectionId &&
                    it.timeSlotId in regularSlots &&
                    it.blockType == "REGULAR"
            }
            val engCount = regular.count { it.subjectId == engId }
            val kanCount = regular.count { it.subjectId == kanId }
            assertEquals("$code English periods per week", 3, engCount)
            assertEquals("$code Kannada periods per week", 3, kanCount)
        }

        sections.keys.forEach { code ->
            val sectionId = sections.getValue(code)
            val sectionEntries = entries.filter { it.sectionId == sectionId }
            assertTrue("$code should have a full weekly schedule", sectionEntries.size >= 30)
        }
    }

    private fun List<TimetableEntryEntity>.withIds(): List<TimetableEntryEntity> =
        mapIndexed { index, entry -> entry.copy(id = index + 1L) }
}
