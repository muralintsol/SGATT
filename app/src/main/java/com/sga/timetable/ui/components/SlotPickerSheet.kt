package com.sga.timetable.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sga.timetable.domain.model.BlockType
import com.sga.timetable.domain.model.Classroom
import com.sga.timetable.domain.model.Subject
import com.sga.timetable.domain.model.Teacher
import com.sga.timetable.domain.model.TimetableCell
import com.sga.timetable.domain.model.WeekDays

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotPickerSheet(
    cell: TimetableCell,
    subjects: List<Subject>,
    teachers: List<Teacher>,
    classrooms: List<Classroom>,
    onDismiss: () -> Unit,
    onSave: (subjectId: Long, teacherId: Long, roomId: Long, blockType: BlockType) -> Unit,
    onClear: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedSubject by remember(cell) { mutableStateOf(cell.subject) }
    var selectedTeacher by remember(cell) { mutableStateOf(cell.teacher) }
    var selectedRoom by remember(cell) { mutableStateOf(cell.classroom) }
    var selectedBlock by remember(cell) { mutableStateOf(cell.entry?.blockType ?: BlockType.REGULAR) }

    val filteredTeachers = teachers.filter { teacher ->
        selectedSubject == null || teacher.subjectIds.contains(selectedSubject!!.id)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Edit Slot — ${WeekDays.labels[cell.dayOfWeek - 1]} ${cell.timeSlot.label}")
            Spacer(Modifier.height(12.dp))

            DropdownField(
                label = "Subject",
                value = selectedSubject?.name ?: "Select subject",
                options = subjects.map { it.name },
                onSelect = { name ->
                    selectedSubject = subjects.find { it.name == name }
                    selectedTeacher = null
                }
            )
            DropdownField(
                label = "Teacher",
                value = selectedTeacher?.name ?: "Select teacher",
                options = filteredTeachers.map { "${it.name} (${it.code})" },
                onSelect = { label ->
                    selectedTeacher = filteredTeachers.find { "${it.name} (${it.code})" == label }
                }
            )
            DropdownField(
                label = "Room",
                value = selectedRoom?.name ?: "Select room",
                options = classrooms.map { it.name },
                onSelect = { name -> selectedRoom = classrooms.find { it.name == name } }
            )
            DropdownField(
                label = "Block type",
                value = selectedBlock.label,
                options = BlockType.entries.map { it.label },
                onSelect = { label -> selectedBlock = BlockType.entries.first { it.label == label } }
            )

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val subject = selectedSubject ?: return@Button
                    val teacher = selectedTeacher ?: return@Button
                    val room = selectedRoom ?: return@Button
                    onSave(subject.id, teacher.id, room.id, selectedBlock)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedSubject != null && selectedTeacher != null && selectedRoom != null
            ) {
                Text("Save")
            }
            OutlinedButton(
                onClick = onClear,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear slot")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
