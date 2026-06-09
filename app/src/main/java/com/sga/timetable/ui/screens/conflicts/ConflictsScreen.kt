package com.sga.timetable.ui.screens.conflicts

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sga.timetable.domain.model.ConflictType
import com.sga.timetable.ui.components.SGAScaffold
import com.sga.timetable.ui.viewmodel.ConflictsViewModel

@Composable
fun ConflictsScreen(
    onBack: () -> Unit,
    viewModel: ConflictsViewModel = hiltViewModel()
) {
    val conflicts by viewModel.conflicts.collectAsStateWithLifecycle()

    SGAScaffold(title = "Schedule Conflicts", onBack = onBack) { padding ->
        if (conflicts.isEmpty()) {
            Text(
                "No conflicts detected.",
                modifier = Modifier.padding(padding).padding(16.dp)
            )
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(conflicts) { conflict ->
                    ListItem(
                        headlineContent = {
                            Text(when (conflict.type) {
                                ConflictType.TEACHER -> "Teacher clash"
                                ConflictType.ROOM -> "Room clash"
                                ConflictType.SECTION -> "Section clash"
                            })
                        },
                        supportingContent = {
                            Text(conflict.message, color = MaterialTheme.colorScheme.error)
                        }
                    )
                }
            }
        }
    }
}
