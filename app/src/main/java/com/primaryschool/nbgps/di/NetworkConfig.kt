package com.primaryschool.nbgps.di

import com.primaryschool.nbgps.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin wrapper around [BuildConfig] values so that repositories and
 * ViewModels can stay decoupled from the generated class (and so that
 * tests can swap an alternate implementation in).
 */
@Singleton
class NetworkConfig @Inject constructor() {

    /** Deployed Google Apps Script Web App URL (or empty if not configured). */
    val appsScriptUrl: String = BuildConfig.APPS_SCRIPT_URL.trim()

    /** PIN that unlocks the Teacher Panel. */
    val teacherPin: String = BuildConfig.TEACHER_PIN

    /** True when no backend URL is set — repositories will use bundled demo data. */
    val isOffline: Boolean get() = appsScriptUrl.isEmpty()
}
