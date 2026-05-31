package com.primaryschool.nbgps

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.primaryschool.nbgps.ui.navigation.NBGPSNavGraph
import com.primaryschool.nbgps.ui.theme.LocalThemeState
import com.primaryschool.nbgps.ui.theme.NBGPSTheme
import com.primaryschool.nbgps.ui.theme.ThemeState
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry point for NBGPS.
 *
 * Hoists the dark mode override (read from / written to SharedPreferences)
 * and provides it to the whole UI tree via [LocalThemeState] so the
 * drawer toggle on the home screen flips the entire theme.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NBGPSApp()
        }
    }
}

@Composable
private fun NBGPSApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("nbgps_prefs", Context.MODE_PRIVATE)
    }
    val systemDark = isSystemInDarkTheme()
    var darkMode by remember {
        mutableStateOf(prefs.getBoolean("dark_mode", systemDark))
    }

    val themeState = ThemeState(
        isDarkMode = darkMode,
        onToggleDarkMode = { value ->
            darkMode = value
            prefs.edit().putBoolean("dark_mode", value).apply()
        }
    )

    CompositionLocalProvider(LocalThemeState provides themeState) {
        // Use brand colors (no Material You dynamic) so the bento-style
        // gradients on the home grid look identical on every device.
        NBGPSTheme(darkTheme = darkMode, dynamicColor = false) {
            Surface(modifier = Modifier.fillMaxSize()) {
                val navController = rememberNavController()
                NBGPSNavGraph(navController = navController)
            }
        }
    }
}
