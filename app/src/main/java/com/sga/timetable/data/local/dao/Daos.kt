package com.sga.timetable.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.sga.timetable.data.local.entity.ClassroomEntity
import com.sga.timetable.data.local.entity.SectionEntity
import com.sga.timetable.data.local.entity.SubjectEntity
import com.sga.timetable.data.local.entity.TeacherEntity
import com.sga.timetable.data.local.entity.TeacherSubjectCrossRef
import com.sga.timetable.data.local.entity.TimeSlotEntity
import com.sga.timetable.data.local.entity.TimetableEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SectionDao {
    @Query("SELECT * FROM sections ORDER BY code")
    fun observeAll(): Flow<List<SectionEntity>>

    @Query("SELECT * FROM sections ORDER BY code")
    suspend fun getAll(): List<SectionEntity>

    @Query("SELECT * FROM sections WHERE id = :id")
    suspend fun getById(id: Long): SectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SectionEntity): Long

    @Update
    suspend fun update(entity: SectionEntity)

    @Query("DELETE FROM sections WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name")
    fun observeAll(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY name")
    suspend fun getAll(): List<SubjectEntity>

    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun getById(id: Long): SubjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SubjectEntity): Long

    @Update
    suspend fun update(entity: SubjectEntity)

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface TeacherDao {
    @Query("SELECT * FROM teachers ORDER BY name")
    fun observeAll(): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers ORDER BY name")
    suspend fun getAll(): List<TeacherEntity>

    @Query("SELECT * FROM teachers WHERE id = :id")
    suspend fun getById(id: Long): TeacherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TeacherEntity): Long

    @Update
    suspend fun update(entity: TeacherEntity)

    @Query("DELETE FROM teachers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT subjectId FROM teacher_subjects WHERE teacherId = :teacherId")
    suspend fun getSubjectIds(teacherId: Long): List<Long>

    @Query("SELECT * FROM teacher_subjects")
    fun observeTeacherSubjects(): Flow<List<TeacherSubjectCrossRef>>

    @Query("SELECT t.* FROM teachers t INNER JOIN teacher_subjects ts ON t.id = ts.teacherId WHERE ts.subjectId = :subjectId ORDER BY t.name")
    suspend fun getBySubject(subjectId: Long): List<TeacherEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjectCrossRef(ref: TeacherSubjectCrossRef)

    @Query("DELETE FROM teacher_subjects WHERE teacherId = :teacherId")
    suspend fun clearSubjects(teacherId: Long)
}

@Dao
interface ClassroomDao {
    @Query("SELECT * FROM classrooms ORDER BY name")
    fun observeAll(): Flow<List<ClassroomEntity>>

    @Query("SELECT * FROM classrooms ORDER BY name")
    suspend fun getAll(): List<ClassroomEntity>

    @Query("SELECT * FROM classrooms WHERE id = :id")
    suspend fun getById(id: Long): ClassroomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ClassroomEntity): Long

    @Update
    suspend fun update(entity: ClassroomEntity)

    @Query("DELETE FROM classrooms WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface TimeSlotDao {
    @Query("SELECT * FROM time_slots ORDER BY sortOrder")
    fun observeAll(): Flow<List<TimeSlotEntity>>

    @Query("SELECT * FROM time_slots ORDER BY sortOrder")
    suspend fun getAll(): List<TimeSlotEntity>

    @Query("SELECT * FROM time_slots WHERE id = :id")
    suspend fun getById(id: Long): TimeSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TimeSlotEntity): Long

    @Update
    suspend fun update(entity: TimeSlotEntity)

    @Query("DELETE FROM time_slots WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface TimetableEntryDao {
    @Query("SELECT * FROM timetable_entries")
    fun observeAll(): Flow<List<TimetableEntryEntity>>

    @Query("SELECT * FROM timetable_entries")
    suspend fun getAll(): List<TimetableEntryEntity>

    @Query("SELECT * FROM timetable_entries WHERE sectionId = :sectionId")
    fun observeBySection(sectionId: Long): Flow<List<TimetableEntryEntity>>

    @Query("SELECT * FROM timetable_entries WHERE sectionId = :sectionId")
    suspend fun getBySection(sectionId: Long): List<TimetableEntryEntity>

    @Query("SELECT * FROM timetable_entries WHERE teacherId = :teacherId")
    fun observeByTeacher(teacherId: Long): Flow<List<TimetableEntryEntity>>

    @Query("SELECT * FROM timetable_entries WHERE id = :id")
    suspend fun getById(id: Long): TimetableEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TimetableEntryEntity): Long

    @Update
    suspend fun update(entity: TimetableEntryEntity)

    @Query("DELETE FROM timetable_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM timetable_entries WHERE sectionId = :sectionId AND dayOfWeek = :dayOfWeek")
    suspend fun deleteSectionDay(sectionId: Long, dayOfWeek: Int)

    @Query("DELETE FROM timetable_entries WHERE sectionId = :sectionId")
    suspend fun deleteBySection(sectionId: Long)

    @Transaction
    suspend fun replaceSectionDay(sectionId: Long, dayOfWeek: Int, entries: List<TimetableEntryEntity>) {
        deleteSectionDay(sectionId, dayOfWeek)
        entries.forEach { insert(it) }
    }
}
