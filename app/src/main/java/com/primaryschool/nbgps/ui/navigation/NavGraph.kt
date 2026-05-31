package com.primaryschool.nbgps.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.primaryschool.nbgps.ui.screens.admitcard.AdmitCardScreen
import com.primaryschool.nbgps.ui.screens.home.HomeScreen
import com.primaryschool.nbgps.ui.screens.notices.NoticeListScreen
import com.primaryschool.nbgps.ui.screens.profile.ProfileScreen
import com.primaryschool.nbgps.ui.screens.quiz.QuizScreen
import com.primaryschool.nbgps.ui.screens.results.ResultsScreen
import com.primaryschool.nbgps.ui.screens.routine.RoutineScreen
import com.primaryschool.nbgps.ui.screens.splash.SplashScreen
import com.primaryschool.nbgps.ui.screens.teacher.SubjectEntryScreen
import com.primaryschool.nbgps.ui.screens.teacher.TeacherHubScreen
import com.primaryschool.nbgps.ui.screens.teacher.TeacherLoginScreen
import com.primaryschool.nbgps.ui.screens.teacher.TeacherPanelScreen
import com.primaryschool.nbgps.ui.screens.teachers.TeachersScreen
import com.primaryschool.nbgps.ui.screens.textbooks.TextbooksScreen

/**
 * Central nav graph.
 *
 * Splash → Home → modules. After teacher login the flow becomes
 * TeacherHub → either TeacherPanel (per-student) or SubjectEntry
 * (per-subject batch). There's no bottom nav — the home grid + drawer
 * is the only navigation surface.
 */
@Composable
fun NBGPSNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Results.route) {
            ResultsScreen()
        }
        composable(Screen.Textbooks.route) {
            TextbooksScreen()
        }
        composable(Screen.Quiz.route) {
            QuizScreen()
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onTeacherLogin = { navController.navigate(Screen.TeacherLogin.route) }
            )
        }
        composable(Screen.AdmitCard.route) {
            AdmitCardScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Routine.route) {
            RoutineScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Teachers.route) {
            TeachersScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Notices.route) {
            NoticeListScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.TeacherLogin.route) {
            TeacherLoginScreen(
                onBack = { navController.popBackStack() },
                onAuthenticated = {
                    navController.navigate(Screen.TeacherHub.route) {
                        popUpTo(Screen.TeacherLogin.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.TeacherHub.route) {
            TeacherHubScreen(
                onBack = { navController.popBackStack() },
                onPerStudent = { navController.navigate(Screen.TeacherPanel.route) },
                onPerSubject = { navController.navigate(Screen.SubjectEntry.route) }
            )
        }
        composable(Screen.TeacherPanel.route) {
            TeacherPanelScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.SubjectEntry.route) {
            SubjectEntryScreen(onBack = { navController.popBackStack() })
        }
    }
}
