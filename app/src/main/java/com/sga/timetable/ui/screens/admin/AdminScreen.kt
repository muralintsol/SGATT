package com.sga.timetable.ui.screens.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sga.timetable.ui.components.SGAScaffold
import com.sga.timetable.ui.viewmodel.AdminViewModel

@Composable
fun AdminScreen(
    onBack: () -> Unit,
    onSections: () -> Unit,
    onSubjects: () -> Unit,
    onTeachers: () -> Unit,
    onClassrooms: () -> Unit,
    onTimeSlots: () -> Unit,
    onEditor: (Long) -> Unit,
    onConflicts: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val sections by viewModel.sections.collectAsStateWithLifecycle()
    val conflicts by viewModel.conflicts.collectAsStateWithLifecycle()

    SGAScaffold(title = "Admin Panel", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text("Master Data", style = MaterialTheme.typography.titleMedium)
                AdminMenuItem("Sections", "PU1 G1/G2, PU2 G1/G2", onSections)
                AdminMenuItem("Subjects", "Physics, Chemistry, Biology...", onSubjects)
                AdminMenuItem("Teachers", "SSR, TIP, VR, Ravi, DEV...", onTeachers)
                AdminMenuItem("Rooms & Labs", "Classrooms and labs", onClassrooms)
                AdminMenuItem("Time Slots", "8:30 AM – 5:30 PM schedule", onTimeSlots)
            }
            item {
                Text("Timetable Editor", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
            }
            items(sections) { section ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditor(section.id) }
                ) {
                    ListItem(
                        headlineContent = { Text("${section.code} — ${section.streamFocus}") },
                        supportingContent = { Text(section.name) }
                    )
                }
            }
            if (conflicts.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onConflicts)
                    ) {
                        ListItem(
                            headlineContent = { Text("${conflicts.size} Conflicts") },
                            supportingContent = { Text("Tap to review scheduling conflicts") },
                            leadingContent = {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMenuItem(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        ListItem(
            headlineContent = { Text(title) },
            supportingContent = { Text(subtitle) }
        )
    }
}
