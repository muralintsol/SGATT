package com.sga.timetable.ui.screens.section

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.sga.timetable.domain.model.WeekDays
import com.sga.timetable.ui.components.SGAScaffold
import com.sga.timetable.ui.components.TimetableGrid
import com.sga.timetable.ui.util.TimetableExporter
import com.sga.timetable.ui.viewmodel.SectionViewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionViewScreen(
    onBack: () -> Unit,
    viewModel: SectionViewViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val sections by viewModel.sections.collectAsStateWithLifecycle()
    val cells by viewModel.cells.collectAsStateWithLifecycle()
    val timeSlots by viewModel.timeSlots.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedSectionId.collectAsStateWithLifecycle()
    val includeSaturday by viewModel.includeSaturday.collectAsStateWithLifecycle()

    var expanded by remember { mutableStateOf(false) }
    val selectedSection = sections.find { it.id == selectedId }
    val days = viewModel.days()

    SGAScaffold(
        title = "Section Timetable",
        onBack = onBack,
        actions = {
            if (selectedSection != null) {
                IconButton(onClick = {
                    TimetableExporter.shareTimetable(
                        context = context,
                        section = selectedSection,
                        cells = cells,
                        timeSlots = timeSlots,
                        days = days
                    )
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = selectedSection?.let { "${it.code} — ${it.streamFocus}" } ?: "Select section",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Section") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    sections.forEach { section ->
                        DropdownMenuItem(
                            text = { Text("${section.code} — ${section.streamFocus}") },
                            onClick = {
                                viewModel.selectSection(section.id)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Include Saturday")
                Switch(
                    checked = includeSaturday,
                    onCheckedChange = viewModel::setIncludeSaturday,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            if (selectedSection != null) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TimetableGrid(
                        cells = cells,
                        timeSlots = timeSlots,
                        days = days,
                        readOnly = true
                    )
                }
            }
        }
    }
}
