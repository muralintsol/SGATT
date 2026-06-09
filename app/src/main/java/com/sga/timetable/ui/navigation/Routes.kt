package com.sga.timetable.ui.navigation

object Routes {
    const val HOME = "home"
    const val ADMIN = "admin"
    const val SECTIONS = "admin/sections"
    const val SUBJECTS = "admin/subjects"
    const val TEACHERS = "admin/teachers"
    const val CLASSROOMS = "admin/classrooms"
    const val TIME_SLOTS = "admin/time_slots"
    const val CONFLICTS = "conflicts"
    const val EDITOR = "editor/{sectionId}"
    const val TEACHER_VIEW = "teacher_view"
    const val SECTION_VIEW = "section_view"

    fun editor(sectionId: Long) = "editor/$sectionId"
}
