package com.sga.timetable.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sga.timetable.data.local.dao.ClassroomDao
import com.sga.timetable.data.local.dao.SectionDao
import com.sga.timetable.data.local.dao.SubjectDao
import com.sga.timetable.data.local.dao.TeacherDao
import com.sga.timetable.data.local.dao.TimeSlotDao
import com.sga.timetable.data.local.dao.TimetableEntryDao
import com.sga.timetable.data.local.entity.ClassroomEntity
import com.sga.timetable.data.local.entity.SectionEntity
import com.sga.timetable.data.local.entity.SubjectEntity
import com.sga.timetable.data.local.entity.TeacherEntity
import com.sga.timetable.data.local.entity.TeacherSubjectCrossRef
import com.sga.timetable.data.local.entity.TimeSlotEntity
import com.sga.timetable.data.local.entity.TimetableEntryEntity
import kotlinx.coroutines.runBlocking

@Database(
    entities = [
        SectionEntity::class,
        SubjectEntity::class,
        TeacherEntity::class,
        TeacherSubjectCrossRef::class,
        ClassroomEntity::class,
        TimeSlotEntity::class,
        TimetableEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sectionDao(): SectionDao
    abstract fun subjectDao(): SubjectDao
    abstract fun teacherDao(): TeacherDao
    abstract fun classroomDao(): ClassroomDao
    abstract fun timeSlotDao(): TimeSlotDao
    abstract fun timetableEntryDao(): TimetableEntryDao

    companion object {
        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "sga_timetable.db"
            )
                .addCallback(PreseedCallback())
                .build()
        }
    }

    private class PreseedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Seeding is done via DAO in DI module for type safety
        }
    }
}

fun seedDatabaseSync(database: AppDatabase) = runBlocking {
    val sectionDao = database.sectionDao()
    if (sectionDao.getAll().isNotEmpty()) return@runBlocking

    val teacherDao = database.teacherDao()
    val subjectDao = database.subjectDao()

    PreseedData.sections.forEach { sectionDao.insert(it) }
    PreseedData.subjects.forEach { subjectDao.insert(it) }
    PreseedData.classrooms.forEach { database.classroomDao().insert(it) }
    PreseedData.timeSlots.forEach { database.timeSlotDao().insert(it) }

    val teacherIds = PreseedData.teachers.map { teacherDao.insert(it) }
    val subjectIds = subjectDao.getAll().map { it.id }
    PreseedData.teacherSubjectLinks(teacherIds, subjectIds).forEach {
        teacherDao.insertSubjectCrossRef(it)
    }
}
