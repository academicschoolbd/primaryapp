# NBGPS

**North Bengal Government Primary School** — a modern Android app for primary
school students, parents, and teachers.

- App name: **NBGPS**
- Application ID: `com.primaryschool.nbgps`
- Min SDK: **24** • Target / Compile SDK: **34**
- Stack: **Kotlin + Jetpack Compose + MVVM Clean Architecture + Hilt**
- No ads. No tracking SDKs.

## Modules included

| Module | Description |
|---|---|
| Home | Welcome banner, latest notices slider, bento-style quick access grid |
| Results | Marksheet & GPA view with offline demo data |
| Admit Card | Auto-generated exam admit card |
| Routine | Class routine + syllabus diary |
| Textbooks | NCTB / guide book list with download placeholder |
| Quiz | Bilingual MCQ playground with offline question pack |
| Teachers | Teacher directory with one-tap dialer |
| Profile | Digital student ID card |

> Attendance and fees modules are intentionally **not** included, as requested.

## Project structure

```
NBGPS/
├── build.gradle.kts                  # Root Gradle config (plugins)
├── settings.gradle.kts               # Module list
├── gradle.properties                 # JVM args, AndroidX, KSP options
├── local.properties.example          # Copy to local.properties before opening in AS
├── gradle/wrapper/                   # Gradle 8.5 wrapper
├── gradlew / gradlew.bat
├── scripts/gen_icons.py              # Helper to regenerate launcher PNGs
└── app/
    ├── build.gradle.kts              # App-level dependencies (Compose BOM, Hilt, Room, Retrofit)
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── assets/                   # Bundled offline quiz pack
        ├── res/                      # Strings, colors, themes, mipmaps
        └── java/com/primaryschool/nbgps/
            ├── MainActivity.kt
            ├── NBGPSApplication.kt
            ├── di/AppModule.kt
            ├── data/
            │   ├── model/            # Student, Notice, ExamResult, Book, QuizQuestion, ...
            │   ├── remote/           # ApiService (Retrofit) + NetworkResponse wrapper
            │   ├── local/            # Room database + DAOs + entities
            │   └── repository/       # AcademicRepository, ContentRepository
            ├── ui/
            │   ├── theme/            # Color, Type, Theme (Material 3, dynamic color)
            │   ├── navigation/       # Screen sealed class + NavGraph
            │   ├── components/       # BentoCard, NoticeSlider, BottomNavigationBar, LoadingShimmer
            │   └── screens/          # home, results, admitcard, routine, textbooks, quiz, teachers, profile
            └── utils/                # FileDownloader, Extensions
```

## How to run in Android Studio

1. **Download** the repository as a ZIP and extract it, or `git clone` it.
2. **Copy** `local.properties.example` to `local.properties` and update
   `sdk.dir` to your Android SDK path (Android Studio normally manages this
   for you on first sync).
3. **Open** the project root folder in Android Studio Hedgehog (2023.1.1) or
   newer. Studio will sync Gradle automatically.
4. **Run** the `app` configuration on an emulator (API 24+) or a physical device.

> First build will download Gradle 8.5, AGP 8.2.2, Kotlin 1.9.22 and the
> Compose BOM 2024.02.00. Subsequent builds are fast thanks to the build cache.

## Build from the command line

```bash
# Debug APK
./gradlew :app:assembleDebug

# The APK lands in:
# app/build/outputs/apk/debug/app-debug.apk
```

A debug APK was built and verified during development (~17 MB).

## Backend

The Retrofit `ApiService` points to a placeholder base URL
(`https://api.example.com/nbgps/`) defined in
[`AppModule.kt`](app/src/main/java/com/primaryschool/nbgps/di/AppModule.kt).
Until a real backend is available, every repository method falls back to a
small, hand-curated stub list so the UI stays fully usable for demos and
QA. Replace the URL and remove the fallbacks when you wire it to your API.

## Bilingual content

Strings are written in Bangla (with English co-labels where useful) inside
[`strings.xml`](app/src/main/res/values/strings.xml). The font fallback
chain on Android renders Bangla automatically; to bundle Inter / Hind
Siliguri, drop the TTFs into `app/src/main/res/font/` and update
`Type.kt`.

## License

Copyright © North Bengal Government Primary School. All rights reserved.
