@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.sga.timetable.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sga.timetable.data.repository.TimetableRepository
import com.sga.timetable.domain.model.BlockType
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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: TimetableRepository
) : ViewModel() {
    val conflictCount = repository.observeConflicts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {
    val sections = repository.observeSections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val conflicts = repository.observeConflicts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@HiltViewModel
class SectionsViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {
    val sections = repository.observeSections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(section: Section) = viewModelScope.launch { repository.saveSection(section) }
    fun delete(id: Long) = viewModelScope.launch { repository.deleteSection(id) }
}

@HiltViewModel
class SubjectsViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {
    val subjects = repository.observeSubjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(subject: Subject) = viewModelScope.launch { repository.saveSubject(subject) }
    fun delete(id: Long) = viewModelScope.launch { repository.deleteSubject(id) }
}

@HiltViewModel
class TeachersViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {
    val teachers = repository.observeTeachers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val subjects = repository.observeSubjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(teacher: Teacher) = viewModelScope.launch { repository.saveTeacher(teacher) }
    fun delete(id: Long) = viewModelScope.launch { repository.deleteTeacher(id) }
}

@HiltViewModel
class ClassroomsViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {
    val classrooms = repository.observeClassrooms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(classroom: Classroom) = viewModelScope.launch { repository.saveClassroom(classroom) }
    fun delete(id: Long) = viewModelScope.launch { repository.deleteClassroom(id) }
}

@HiltViewModel
class TimeSlotsViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {
    val timeSlots = repository.observeTimeSlots()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(slot: TimeSlot) = viewModelScope.launch { repository.saveTimeSlot(slot) }
    fun delete(id: Long) = viewModelScope.launch { repository.deleteTimeSlot(id) }
}

@HiltViewModel
class ConflictsViewModel @Inject constructor(
    repository: TimetableRepository
) : ViewModel() {
    val conflicts: StateFlow<List<ConflictResult>> = repository.observeConflicts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@HiltViewModel
class TimetableEditorViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {
    private val _sectionId = MutableStateFlow(0L)
    private val _includeSaturday = MutableStateFlow(true)
    val includeSaturday = _includeSaturday.asStateFlow()

    private val _selectedCell = MutableStateFlow<TimetableCell?>(null)
    val selectedCell = _selectedCell.asStateFlow()

    val sections = repository.observeSections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val subjects = repository.observeSubjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val teachers = repository.observeTeachers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val classrooms = repository.observeClassrooms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val timeSlots = repository.observeTimeSlots()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _cells = MutableStateFlow<List<TimetableCell>>(emptyList())
    val cells = _cells.asStateFlow()

    init {
        viewModelScope.launch {
            combine(_sectionId, _includeSaturday) { id, includeSat -> id to includeSat }
                .flatMapLatest { (id, includeSat) ->
                    if (id == 0L) flowOf(emptyList())
                    else repository.observeSectionTimetable(id, includeSat)
                }
                .collect { _cells.value = it }
        }
    }

    fun init(sectionId: Long) {
        _sectionId.value = sectionId
    }

    fun setIncludeSaturday(include: Boolean) {
        _includeSaturday.value = include
    }

    fun selectCell(cell: TimetableCell) {
        _selectedCell.value = cell
    }

    fun dismissPicker() {
        _selectedCell.value = null
    }

    fun saveCell(subjectId: Long, teacherId: Long, roomId: Long, blockType: BlockType) {
        val cell = _selectedCell.value ?: return
        viewModelScope.launch {
            val existing = cell.entry
            val entry = TimetableEntry(
                id = existing?.id ?: 0L,
                sectionId = _sectionId.value,
                dayOfWeek = cell.dayOfWeek,
                timeSlotId = cell.timeSlot.id,
                subjectId = subjectId,
                teacherId = teacherId,
                roomId = roomId,
                blockType = blockType
            )
            repository.saveTimetableEntry(entry)
            _selectedCell.value = null
        }
    }

    fun clearCell() {
        val cell = _selectedCell.value ?: return
        viewModelScope.launch {
            cell.entry?.id?.let { repository.deleteTimetableEntry(it) }
            _selectedCell.value = null
        }
    }

    fun copyDay(targetSectionId: Long, dayOfWeek: Int) {
        viewModelScope.launch {
            repository.copyDay(_sectionId.value, targetSectionId, dayOfWeek)
        }
    }

    fun copyWeek(targetSectionId: Long) {
        viewModelScope.launch {
            repository.copyWeek(_sectionId.value, targetSectionId, _includeSaturday.value)
        }
    }
}

@HiltViewModel
class TeacherViewViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {
    val teachers = repository.observeTeachers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val timeSlots = repository.observeTimeSlots()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTeacherId = MutableStateFlow<Long?>(null)
    val selectedTeacherId = _selectedTeacherId.asStateFlow()

    private val _schedule = MutableStateFlow<List<TeacherScheduleItem>>(emptyList())
    val schedule = _schedule.asStateFlow()

    init {
        viewModelScope.launch {
            _selectedTeacherId.flatMapLatest { id ->
                if (id == null) flowOf(emptyList())
                else repository.observeTeacherSchedule(id)
            }.collect { _schedule.value = it }
        }
    }

    fun selectTeacher(id: Long) {
        _selectedTeacherId.value = id
    }
}

@HiltViewModel
class SectionViewViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {
    val sections = repository.observeSections()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val timeSlots = repository.observeTimeSlots()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSectionId = MutableStateFlow<Long?>(null)
    val selectedSectionId = _selectedSectionId.asStateFlow()

    private val _cells = MutableStateFlow<List<TimetableCell>>(emptyList())
    val cells = _cells.asStateFlow()

    private val _includeSaturday = MutableStateFlow(true)
    val includeSaturday = _includeSaturday.asStateFlow()

    init {
        viewModelScope.launch {
            combine(_selectedSectionId, _includeSaturday) { id, includeSat -> id to includeSat }
                .flatMapLatest { (id, includeSat) ->
                    if (id == null) flowOf(emptyList())
                    else repository.observeSectionTimetable(id, includeSat)
                }
                .collect { _cells.value = it }
        }
    }

    fun selectSection(id: Long) {
        _selectedSectionId.value = id
    }

    fun setIncludeSaturday(include: Boolean) {
        _includeSaturday.value = include
    }

    fun days(): List<Int> =
        if (_includeSaturday.value) WeekDays.allDays.toList() else WeekDays.workingDays.toList()
}
