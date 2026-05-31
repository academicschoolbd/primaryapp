package com.primaryschool.nbgps.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.primaryschool.nbgps.R
import com.primaryschool.nbgps.ui.components.BentoCard
import com.primaryschool.nbgps.ui.components.NoticeSlider
import com.primaryschool.nbgps.ui.navigation.Screen

private data class HomeShortcut(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val color: Color
)

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val shortcuts = listOf(
        HomeShortcut(stringResource(R.string.title_results), Icons.AutoMirrored.Outlined.Assignment,
            Screen.Results.route, Color(0xFF1976D2)),
        HomeShortcut(stringResource(R.string.title_admit_card), Icons.Outlined.Badge,
            Screen.AdmitCard.route, Color(0xFFEF6C00)),
        HomeShortcut(stringResource(R.string.title_routine), Icons.Outlined.CalendarMonth,
            Screen.Routine.route, Color(0xFF2E7D32)),
        HomeShortcut(stringResource(R.string.title_textbooks), Icons.AutoMirrored.Outlined.MenuBook,
            Screen.Textbooks.route, Color(0xFF6A1B9A)),
        HomeShortcut(stringResource(R.string.title_quiz), Icons.Outlined.Quiz,
            Screen.Quiz.route, Color(0xFFFFB300)),
        HomeShortcut(stringResource(R.string.title_teachers), Icons.Outlined.Groups,
            Screen.Teachers.route, Color(0xFF00838F))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.latest_notices),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        NoticeSlider(notices = state.notices)

        Spacer(Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.quick_access),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            // Disable internal scrolling so the parent Column scrolls.
            userScrollEnabled = false,
            modifier = Modifier.height(((shortcuts.size + 1) / 2 * 180).dp)
        ) {
            items(shortcuts) { shortcut ->
                BentoCard(
                    title = shortcut.title,
                    icon = shortcut.icon,
                    background = shortcut.color,
                    onClick = { onNavigate(shortcut.route) }
                )
            }
        }
    }
}
