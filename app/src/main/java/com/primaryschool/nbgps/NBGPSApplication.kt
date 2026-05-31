package com.primaryschool.nbgps

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Global application class for NBGPS.
 *
 * Marked with [HiltAndroidApp] to bootstrap the Hilt dependency graph.
 * No ads SDK is initialized here — the app does not use any ad networks.
 */
@HiltAndroidApp
class NBGPSApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Future global initialization (logging, crash reporting, etc.) goes here.
    }
}
