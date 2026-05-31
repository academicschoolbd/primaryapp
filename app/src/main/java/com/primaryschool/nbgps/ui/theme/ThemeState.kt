package com.primaryschool.nbgps.ui.theme

import androidx.compose.runtime.compositionLocalOf

/**
 * App-level theme state hoisted at the activity. The drawer's dark mode
 * toggle reads / writes through this so the whole UI tree recomposes
 * with the new color scheme.
 */
data class ThemeState(
    val isDarkMode: Boolean,
    val onToggleDarkMode: (Boolean) -> Unit
)

val LocalThemeState = compositionLocalOf<ThemeState> {
    error("ThemeState not provided. Wrap content in CompositionLocalProvider at MainActivity.")
}
