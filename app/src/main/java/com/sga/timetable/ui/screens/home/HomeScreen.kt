package com.sga.timetable.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sga.timetable.ui.components.AcademyHeader
import com.sga.timetable.ui.components.RoleCard
import com.sga.timetable.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onAdmin: () -> Unit,
    onTeacherView: () -> Unit,
    onSectionView: () -> Unit,
    onConflicts: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val conflicts by viewModel.conflictCount.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        AcademyHeader()
        Spacer(Modifier.height(16.dp))
        Text("Select your role", style = MaterialTheme.typography.titleMedium)

        RoleCard(
            title = "Admin",
            subtitle = "Manage master data, edit timetables, resolve conflicts",
            onClick = onAdmin
        )
        RoleCard(
            title = "Teacher View",
            subtitle = "View your weekly schedule across all sections",
            onClick = onTeacherView
        )
        RoleCard(
            title = "Section View",
            subtitle = "PU1 G1/G2, PU2 G1/G2 — student timetable",
            onClick = onSectionView
        )

        if (conflicts.isNotEmpty()) {
            BadgedBox(badge = { Badge { Text("${conflicts.size}") } }) {
                RoleCard(
                    title = "Schedule Conflicts",
                    subtitle = "${conflicts.size} conflict(s) need attention",
                    onClick = onConflicts
                )
            }
        }
    }
}
