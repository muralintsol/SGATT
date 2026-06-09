package com.sga.timetable.domain.model

enum class BlockType(val label: String) {
    REGULAR("Regular"),
    LAB("Lab"),
    KCET("KCET"),
    NEET("NEET");

    companion object {
        fun fromString(value: String): BlockType =
            entries.find { it.name == value } ?: REGULAR
    }
}
