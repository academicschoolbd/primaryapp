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

    /**
     * Per-class WhatsApp group invite URLs. Keys match `SchoolCatalog.classes`'s
     * `name` field (`Class 1`..`Class 5`). Values are the configured invite URLs
     * or empty strings if a class doesn't have one yet.
     */
    val classWhatsAppUrls: Map<String, String> = mapOf(
        "Class 1" to BuildConfig.WA_CLASS1.trim(),
        "Class 2" to BuildConfig.WA_CLASS2.trim(),
        "Class 3" to BuildConfig.WA_CLASS3.trim(),
        "Class 4" to BuildConfig.WA_CLASS4.trim(),
        "Class 5" to BuildConfig.WA_CLASS5.trim()
    )
}
