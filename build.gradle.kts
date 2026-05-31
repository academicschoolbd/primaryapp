// Top-level build file where you can add configuration options common to all sub-projects/modules.
//
// Toolchain summary (kept here so upgrades stay coordinated):
//
//   AGP                  8.5.2   – understands SDK XML up to v5 (matches
//                                  cmdline-tools shipped with Android Studio
//                                  Koala / Ladybug / Meerkat).
//   Kotlin               1.9.24
//   KSP                  1.9.24-1.0.20
//   Compose Compiler ext 1.5.14
//   Hilt                 2.50
//   Gradle               8.7      – see gradle/wrapper/gradle-wrapper.properties
//
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("com.android.library") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    id("com.google.devtools.ksp") version "1.9.24-1.0.20" apply false
    id("com.google.dagger.hilt.android") version "2.50" apply false
}
