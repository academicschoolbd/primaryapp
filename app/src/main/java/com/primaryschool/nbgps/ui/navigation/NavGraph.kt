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
import com.primaryschool.nbgps.ui.screens.teacher.TeacherLoginScreen
import com.primaryschool.nbgps.ui.screens.teacher.TeacherPanelScreen
import com.primaryschool.nbgps.ui.screens.teachers.TeachersScreen
import com.primaryschool.nbgps.ui.screens.textbooks.TextbooksScreen

/**
 * Central nav graph.
 *
 * Home is the dashboard hub: a gradient top bar + a sectioned bento
 * grid + a navigation drawer. There's no bottom navigation bar — every
 * destination is reachable from the home grid or the drawer, and every
 * non-home screen has a Back arrow that returns to home.
 */
@Composable
fun NBGPSNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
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
                    navController.navigate(Screen.TeacherPanel.route) {
                        popUpTo(Screen.TeacherLogin.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.TeacherPanel.route) {
            TeacherPanelScreen(onBack = { navController.popBackStack() })
        }
    }
}
