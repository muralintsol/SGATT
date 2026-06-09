package com.sga.timetable.ui.screens.teacher

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sga.timetable.domain.model.WeekDays
import com.sga.timetable.ui.components.SGAScaffold
import com.sga.timetable.ui.viewmodel.TeacherViewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherViewScreen(
    onBack: () -> Unit,
    viewModel: TeacherViewViewModel = hiltViewModel()
) {
    val teachers by viewModel.teachers.collectAsStateWithLifecycle()
    val schedule by viewModel.schedule.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedTeacherId.collectAsStateWithLifecycle()

    var expanded by remember { mutableStateOf(false) }
    val selectedTeacher = teachers.find { it.id == selectedId }

    SGAScaffold(title = "Teacher Schedule", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = selectedTeacher?.let { "${it.name} (${it.code})" } ?: "Select teacher",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Teacher") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    teachers.forEach { teacher ->
                        DropdownMenuItem(
                            text = { Text("${teacher.name} (${teacher.code})") },
                            onClick = {
                                viewModel.selectTeacher(teacher.id)
                                expanded = false
                            }
                        )
                    }
                }
            }

            if (selectedTeacher != null) {
                LazyColumn(Modifier.padding(top = 12.dp)) {
                    items(schedule) { item ->
                        ListItem(
                            headlineContent = {
                                Text("${WeekDays.labels[item.dayOfWeek - 1]} — ${item.timeSlot.label}")
                            },
                            supportingContent = {
                                Text(
                                    "${item.section.code}: ${item.subject?.name ?: ""} @ ${item.classroom?.name ?: ""} [${item.blockType.label}]"
                                )
                            }
                        )
                    }
                    if (schedule.isEmpty()) {
                        item { Text("No classes scheduled for this teacher.") }
                    }
                }
            }
        }
    }
}
