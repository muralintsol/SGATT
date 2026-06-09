package com.sga.timetable.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sga.timetable.ui.screens.admin.AdminScreen
import com.sga.timetable.ui.screens.admin.ClassroomsScreen
import com.sga.timetable.ui.screens.admin.SectionsScreen
import com.sga.timetable.ui.screens.admin.SubjectsScreen
import com.sga.timetable.ui.screens.admin.TeachersScreen
import com.sga.timetable.ui.screens.admin.TimeSlotsScreen
import com.sga.timetable.ui.screens.conflicts.ConflictsScreen
import com.sga.timetable.ui.screens.editor.TimetableEditorScreen
import com.sga.timetable.ui.screens.home.HomeScreen
import com.sga.timetable.ui.screens.section.SectionViewScreen
import com.sga.timetable.ui.screens.teacher.TeacherViewScreen

@Composable
fun SGANavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onAdmin = { navController.navigate(Routes.ADMIN) },
                onTeacherView = { navController.navigate(Routes.TEACHER_VIEW) },
                onSectionView = { navController.navigate(Routes.SECTION_VIEW) },
                onConflicts = { navController.navigate(Routes.CONFLICTS) }
            )
        }
        composable(Routes.ADMIN) {
            AdminScreen(
                onBack = { navController.popBackStack() },
                onSections = { navController.navigate(Routes.SECTIONS) },
                onSubjects = { navController.navigate(Routes.SUBJECTS) },
                onTeachers = { navController.navigate(Routes.TEACHERS) },
                onClassrooms = { navController.navigate(Routes.CLASSROOMS) },
                onTimeSlots = { navController.navigate(Routes.TIME_SLOTS) },
                onEditor = { sectionId -> navController.navigate(Routes.editor(sectionId)) },
                onConflicts = { navController.navigate(Routes.CONFLICTS) }
            )
        }
        composable(Routes.SECTIONS) {
            SectionsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SUBJECTS) {
            SubjectsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.TEACHERS) {
            TeachersScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CLASSROOMS) {
            ClassroomsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.TIME_SLOTS) {
            TimeSlotsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CONFLICTS) {
            ConflictsScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.EDITOR,
            arguments = listOf(navArgument("sectionId") { type = NavType.LongType })
        ) { backStackEntry ->
            val sectionId = backStackEntry.arguments?.getLong("sectionId") ?: 0L
            TimetableEditorScreen(
                sectionId = sectionId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.TEACHER_VIEW) {
            TeacherViewScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SECTION_VIEW) {
            SectionViewScreen(onBack = { navController.popBackStack() })
        }
    }
}
