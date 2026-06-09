package com.sga.timetable.ui.screens.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sga.timetable.domain.model.Classroom
import com.sga.timetable.domain.model.Section
import com.sga.timetable.domain.model.Subject
import com.sga.timetable.domain.model.Teacher
import com.sga.timetable.domain.model.TimeSlot
import com.sga.timetable.ui.components.SGAScaffold
import com.sga.timetable.ui.viewmodel.ClassroomsViewModel
import com.sga.timetable.ui.viewmodel.SectionsViewModel
import com.sga.timetable.ui.viewmodel.SubjectsViewModel
import com.sga.timetable.ui.viewmodel.TeachersViewModel
import com.sga.timetable.ui.viewmodel.TimeSlotsViewModel

@Composable
fun SectionsScreen(onBack: () -> Unit, viewModel: SectionsViewModel = hiltViewModel()) {
    val items by viewModel.sections.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Section?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    MasterDataScaffold(
        title = "Sections",
        onBack = onBack,
        onAdd = { editing = Section(code = "", name = "", streamFocus = ""); showDialog = true }
    ) {
        LazyColumn(Modifier.fillMaxSize()) {
            items(items) { item ->
                ListItem(
                    headlineContent = { Text("${item.code} — ${item.streamFocus}") },
                    supportingContent = { Text(item.name) },
                    modifier = Modifier.clickable { editing = item; showDialog = true },
                    trailingContent = {
                        IconButton(onClick = { viewModel.delete(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }
        }
    }

    if (showDialog && editing != null) {
        var code by remember(editing) { mutableStateOf(editing!!.code) }
        var name by remember(editing) { mutableStateOf(editing!!.name) }
        var focus by remember(editing) { mutableStateOf(editing!!.streamFocus) }
        EditDialog(
            title = "Section",
            onDismiss = { showDialog = false },
            onSave = {
                viewModel.save(editing!!.copy(code = code, name = name, streamFocus = focus))
                showDialog = false
            }
        ) {
            OutlinedTextField(code, { code = it }, label = { Text("Code (PU1G1)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(focus, { focus = it }, label = { Text("Stream focus") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun SubjectsScreen(onBack: () -> Unit, viewModel: SubjectsViewModel = hiltViewModel()) {
    val items by viewModel.subjects.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Subject?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    MasterDataScaffold(title = "Subjects", onBack = onBack, onAdd = {
        editing = Subject(name = "", code = "", colorArgb = 0xFF1565C0); showDialog = true
    }) {
        LazyColumn(Modifier.fillMaxSize()) {
            items(items) { item ->
                ListItem(
                    headlineContent = { Text(item.name) },
                    supportingContent = { Text(item.code) },
                    modifier = Modifier.clickable { editing = item; showDialog = true },
                    trailingContent = {
                        IconButton(onClick = { viewModel.delete(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }
        }
    }

    if (showDialog && editing != null) {
        var name by remember(editing) { mutableStateOf(editing!!.name) }
        var code by remember(editing) { mutableStateOf(editing!!.code) }
        EditDialog(title = "Subject", onDismiss = { showDialog = false }, onSave = {
            viewModel.save(editing!!.copy(name = name, code = code))
            showDialog = false
        }) {
            OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(code, { code = it }, label = { Text("Code") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun TeachersScreen(onBack: () -> Unit, viewModel: TeachersViewModel = hiltViewModel()) {
    val items by viewModel.teachers.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Teacher?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    MasterDataScaffold(title = "Teachers", onBack = onBack, onAdd = {
        editing = Teacher(name = "", code = ""); showDialog = true
    }) {
        LazyColumn(Modifier.fillMaxSize()) {
            items(items) { item ->
                ListItem(
                    headlineContent = { Text("${item.name} (${item.code})") },
                    supportingContent = {
                        Text(subjects.filter { item.subjectIds.contains(it.id) }.joinToString { it.name })
                    },
                    modifier = Modifier.clickable { editing = item; showDialog = true },
                    trailingContent = {
                        IconButton(onClick = { viewModel.delete(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }
        }
    }

    if (showDialog && editing != null) {
        var name by remember(editing) { mutableStateOf(editing!!.name) }
        var code by remember(editing) { mutableStateOf(editing!!.code) }
        var selectedIds by remember(editing) { mutableStateOf(editing!!.subjectIds.toSet()) }
        EditDialog(title = "Teacher", onDismiss = { showDialog = false }, onSave = {
            viewModel.save(editing!!.copy(name = name, code = code, subjectIds = selectedIds.toList()))
            showDialog = false
        }) {
            OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(code, { code = it }, label = { Text("Code") }, modifier = Modifier.fillMaxWidth())
            Text("Subjects taught:")
            subjects.forEach { subject ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = selectedIds.contains(subject.id),
                        onCheckedChange = { checked ->
                            selectedIds = if (checked) selectedIds + subject.id else selectedIds - subject.id
                        }
                    )
                    Text(subject.name)
                }
            }
        }
    }
}

@Composable
fun ClassroomsScreen(onBack: () -> Unit, viewModel: ClassroomsViewModel = hiltViewModel()) {
    val items by viewModel.classrooms.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Classroom?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    MasterDataScaffold(title = "Rooms & Labs", onBack = onBack, onAdd = {
        editing = Classroom(name = "", type = "Classroom"); showDialog = true
    }) {
        LazyColumn(Modifier.fillMaxSize()) {
            items(items) { item ->
                ListItem(
                    headlineContent = { Text(item.name) },
                    supportingContent = { Text(item.type) },
                    modifier = Modifier.clickable { editing = item; showDialog = true },
                    trailingContent = {
                        IconButton(onClick = { viewModel.delete(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }
        }
    }

    if (showDialog && editing != null) {
        var name by remember(editing) { mutableStateOf(editing!!.name) }
        var type by remember(editing) { mutableStateOf(editing!!.type) }
        EditDialog(title = "Room", onDismiss = { showDialog = false }, onSave = {
            viewModel.save(editing!!.copy(name = name, type = type))
            showDialog = false
        }) {
            OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(type, { type = it }, label = { Text("Type") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun TimeSlotsScreen(onBack: () -> Unit, viewModel: TimeSlotsViewModel = hiltViewModel()) {
    val items by viewModel.timeSlots.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<TimeSlot?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    MasterDataScaffold(title = "Time Slots", onBack = onBack, onAdd = {
        editing = TimeSlot(label = "", startTime = "08:30", endTime = "09:15", sortOrder = items.size + 1)
        showDialog = true
    }) {
        LazyColumn(Modifier.fillMaxSize()) {
            items(items) { item ->
                ListItem(
                    headlineContent = { Text(item.label) },
                    supportingContent = { Text("${item.startTime} – ${item.endTime}") },
                    modifier = Modifier.clickable { editing = item; showDialog = true },
                    trailingContent = {
                        IconButton(onClick = { viewModel.delete(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }
        }
    }

    if (showDialog && editing != null) {
        var label by remember(editing) { mutableStateOf(editing!!.label) }
        var start by remember(editing) { mutableStateOf(editing!!.startTime) }
        var end by remember(editing) { mutableStateOf(editing!!.endTime) }
        EditDialog(title = "Time Slot", onDismiss = { showDialog = false }, onSave = {
            viewModel.save(editing!!.copy(label = label, startTime = start, endTime = end))
            showDialog = false
        }) {
            OutlinedTextField(label, { label = it }, label = { Text("Label") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(start, { start = it }, label = { Text("Start (HH:mm)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(end, { end = it }, label = { Text("End (HH:mm)") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun MasterDataScaffold(
    title: String,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    content: @Composable () -> Unit
) {
    SGAScaffold(title = title, onBack = onBack) { innerPadding ->
        Box(Modifier.padding(innerPadding).fillMaxSize()) {
            content()
            FloatingActionButton(
                onClick = onAdd,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    }
}

@Composable
private fun EditDialog(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
