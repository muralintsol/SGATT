package com.sga.timetable.ui.screens.editor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sga.timetable.domain.model.Section
import com.sga.timetable.domain.model.WeekDays
import com.sga.timetable.ui.components.SGAScaffold
import com.sga.timetable.ui.components.SlotPickerSheet
import com.sga.timetable.ui.components.TimetableGrid
import com.sga.timetable.ui.util.TimetableExporter
import com.sga.timetable.ui.viewmodel.TimetableEditorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableEditorScreen(
    sectionId: Long,
    onBack: () -> Unit,
    viewModel: TimetableEditorViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val sections by viewModel.sections.collectAsStateWithLifecycle()
    val cells by viewModel.cells.collectAsStateWithLifecycle()
    val timeSlots by viewModel.timeSlots.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val teachers by viewModel.teachers.collectAsStateWithLifecycle()
    val classrooms by viewModel.classrooms.collectAsStateWithLifecycle()
    val selectedCell by viewModel.selectedCell.collectAsStateWithLifecycle()
    val includeSaturday by viewModel.includeSaturday.collectAsStateWithLifecycle()

    var showCopyDialog by remember { mutableStateOf(false) }
    var copyMode by remember { mutableStateOf(CopyMode.WEEK) }

    LaunchedEffect(sectionId) { viewModel.init(sectionId) }

    val section = sections.find { it.id == sectionId }
    val days = if (includeSaturday) WeekDays.allDays.toList() else WeekDays.workingDays.toList()

    SGAScaffold(
        title = "Editor — ${section?.code ?: ""}",
        onBack = onBack,
        actions = {
            IconButton(onClick = { showCopyDialog = true; copyMode = CopyMode.WEEK }) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
            }
            IconButton(onClick = {
                section?.let {
                    TimetableExporter.shareTimetable(
                        context = context,
                        section = it,
                        cells = cells,
                        timeSlots = timeSlots,
                        days = days
                    )
                }
            }) {
                Icon(Icons.Default.Share, contentDescription = "Share")
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(8.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Include Saturday")
                Switch(
                    checked = includeSaturday,
                    onCheckedChange = viewModel::setIncludeSaturday,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            TimetableGrid(
                cells = cells,
                timeSlots = timeSlots,
                days = days,
                readOnly = false,
                onCellClick = viewModel::selectCell
            )
        }
    }

    selectedCell?.let { cell ->
        SlotPickerSheet(
            cell = cell,
            subjects = subjects,
            teachers = teachers,
            classrooms = classrooms,
            onDismiss = viewModel::dismissPicker,
            onSave = viewModel::saveCell,
            onClear = viewModel::clearCell
        )
    }

    if (showCopyDialog) {
        CopyDialog(
            sections = sections.filter { it.id != sectionId },
            copyMode = copyMode,
            onModeChange = { copyMode = it },
            onDismiss = { showCopyDialog = false },
            onConfirm = { targetId, day ->
                if (copyMode == CopyMode.WEEK) viewModel.copyWeek(targetId)
                else if (day != null) viewModel.copyDay(targetId, day)
                showCopyDialog = false
            }
        )
    }
}

private enum class CopyMode { WEEK, DAY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CopyDialog(
    sections: List<Section>,
    copyMode: CopyMode,
    onModeChange: (CopyMode) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (Long, Int?) -> Unit
) {
    var targetSection by remember { mutableStateOf(sections.firstOrNull()) }
    var selectedDay by remember { mutableStateOf(WeekDays.MONDAY) }
    var sectionExpanded by remember { mutableStateOf(false) }
    var dayExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Copy Timetable") },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Copy full week")
                    Switch(
                        checked = copyMode == CopyMode.WEEK,
                        onCheckedChange = { onModeChange(if (it) CopyMode.WEEK else CopyMode.DAY) }
                    )
                }
                ExposedDropdownMenuBox(
                    expanded = sectionExpanded,
                    onExpandedChange = { sectionExpanded = it }
                ) {
                    OutlinedTextField(
                        value = targetSection?.code ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Target section") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(sectionExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = sectionExpanded, onDismissRequest = { sectionExpanded = false }) {
                        sections.forEach { section ->
                            DropdownMenuItem(
                                text = { Text(section.code) },
                                onClick = { targetSection = section; sectionExpanded = false }
                            )
                        }
                    }
                }
                if (copyMode == CopyMode.DAY) {
                    ExposedDropdownMenuBox(
                        expanded = dayExpanded,
                        onExpandedChange = { dayExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = WeekDays.labels[selectedDay - 1],
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Day to copy") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(dayExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = dayExpanded, onDismissRequest = { dayExpanded = false }) {
                            WeekDays.allDays.forEach { day ->
                                DropdownMenuItem(
                                    text = { Text(WeekDays.labels[day - 1]) },
                                    onClick = { selectedDay = day; dayExpanded = false }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    targetSection?.let {
                        onConfirm(it.id, if (copyMode == CopyMode.DAY) selectedDay else null)
                    }
                },
                enabled = targetSection != null
            ) { Text("Copy") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
