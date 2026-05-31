package com.primaryschool.nbgps.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Sealed routing table. Top-level destinations (the ones that appear in
 * the bottom nav) implement [BottomNavDestination].
 */
sealed class Screen(val route: String) {
    data object Home : Screen("home"), BottomNavDestination {
        override val labelResName = "nav_home"
        override val icon: ImageVector = Icons.Outlined.Home
    }

    data object Results : Screen("results"), BottomNavDestination {
        override val labelResName = "nav_results"
        override val icon: ImageVector = Icons.AutoMirrored.Outlined.Assignment
    }

    data object Textbooks : Screen("textbooks"), BottomNavDestination {
        override val labelResName = "nav_books"
        override val icon: ImageVector = Icons.AutoMirrored.Outlined.MenuBook
    }

    data object Quiz : Screen("quiz"), BottomNavDestination {
        override val labelResName = "nav_quiz"
        override val icon: ImageVector = Icons.Outlined.Quiz
    }

    data object Profile : Screen("profile"), BottomNavDestination {
        override val labelResName = "nav_profile"
        override val icon: ImageVector = Icons.Outlined.AccountCircle
    }

    // Secondary destinations (not part of bottom nav, accessed from Home).
    data object AdmitCard : Screen("admit_card")
    data object Routine : Screen("routine")
    data object Teachers : Screen("teachers")
    data object Notices : Screen("notices")

    // Boot flow.
    data object Splash : Screen("splash")

    // Teacher-only flow.
    data object TeacherLogin : Screen("teacher_login")
    data object TeacherHub : Screen("teacher_hub")
    data object TeacherPanel : Screen("teacher_panel")
    data object SubjectEntry : Screen("subject_entry")
}

interface BottomNavDestination {
    val route: String
    /** String resource name to look up at runtime via context.resources. */
    val labelResName: String
    val icon: ImageVector
}

val BOTTOM_NAV_ITEMS: List<BottomNavDestination> = listOf(
    Screen.Home,
    Screen.Results,
    Screen.Textbooks,
    Screen.Quiz,
    Screen.Profile
)
