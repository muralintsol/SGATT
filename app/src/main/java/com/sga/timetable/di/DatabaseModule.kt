package com.sga.timetable.di

import android.content.Context
import com.sga.timetable.data.local.AppDatabase
import com.sga.timetable.data.local.dao.ClassroomDao
import com.sga.timetable.data.local.dao.SectionDao
import com.sga.timetable.data.local.dao.SubjectDao
import com.sga.timetable.data.local.dao.TeacherDao
import com.sga.timetable.data.local.dao.TimeSlotDao
import com.sga.timetable.data.local.dao.TimetableEntryDao
import com.sga.timetable.data.local.seedDatabaseSync
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        val db = AppDatabase.create(context)
        seedDatabaseSync(db)
        return db
    }

    @Provides fun provideSectionDao(db: AppDatabase): SectionDao = db.sectionDao()
    @Provides fun provideSubjectDao(db: AppDatabase): SubjectDao = db.subjectDao()
    @Provides fun provideTeacherDao(db: AppDatabase): TeacherDao = db.teacherDao()
    @Provides fun provideClassroomDao(db: AppDatabase): ClassroomDao = db.classroomDao()
    @Provides fun provideTimeSlotDao(db: AppDatabase): TimeSlotDao = db.timeSlotDao()
    @Provides fun provideTimetableEntryDao(db: AppDatabase): TimetableEntryDao = db.timetableEntryDao()
}
