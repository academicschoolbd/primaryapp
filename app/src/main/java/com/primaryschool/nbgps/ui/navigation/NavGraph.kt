package com.primaryschool.nbgps.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.primaryschool.nbgps.ui.components.BottomNavigationBar
import com.primaryschool.nbgps.ui.screens.admitcard.AdmitCardScreen
import com.primaryschool.nbgps.ui.screens.home.HomeScreen
import com.primaryschool.nbgps.ui.screens.profile.ProfileScreen
import com.primaryschool.nbgps.ui.screens.quiz.QuizScreen
import com.primaryschool.nbgps.ui.screens.results.ResultsScreen
import com.primaryschool.nbgps.ui.screens.routine.RoutineScreen
import com.primaryschool.nbgps.ui.screens.teacher.TeacherLoginScreen
import com.primaryschool.nbgps.ui.screens.teacher.TeacherPanelScreen
import com.primaryschool.nbgps.ui.screens.teachers.TeachersScreen
import com.primaryschool.nbgps.ui.screens.textbooks.TextbooksScreen

/**
 * Central nav graph. The bottom nav is shown only on top-level destinations.
 */
@Composable
fun NBGPSNavGraph(navController: NavHostController) {
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route
    val showBottomBar = BOTTOM_NAV_ITEMS.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onItemSelected = { dest ->
                        if (dest.route != currentRoute) {
                            navController.navigate(dest.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(onNavigate = { route -> navController.navigate(route) })
            }
            composable(Screen.Results.route) { ResultsScreen() }
            composable(Screen.Textbooks.route) { TextbooksScreen() }
            composable(Screen.Quiz.route) { QuizScreen() }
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

            composable(Screen.TeacherLogin.route) {
                TeacherLoginScreen(
                    onBack = { navController.popBackStack() },
                    onAuthenticated = {
                        navController.navigate(Screen.TeacherPanel.route) {
                            // Remove the login screen from the back stack so
                            // pressing Back returns to Profile, not to login.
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
}
