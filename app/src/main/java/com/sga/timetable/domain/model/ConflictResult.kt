package com.sga.timetable.domain.model

enum class ConflictType {
    TEACHER,
    ROOM,
    SECTION
}

data class ConflictResult(
    val type: ConflictType,
    val entryId: Long,
    val conflictingEntryId: Long,
    val message: String
)
