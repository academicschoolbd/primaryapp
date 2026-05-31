# NBGPS

**North Bengal Government Primary School** — a modern Android app for primary
school students, parents, and teachers.

- App name: **NBGPS**
- Application ID: `com.primaryschool.nbgps`
- Min SDK: **24** • Target / Compile SDK: **34**
- Stack: **Kotlin + Jetpack Compose + MVVM Clean Architecture + Hilt**
- Font: **Tiro Bangla** (SIL Open Font License) — bundled
- Backend: **Google Sheets via Apps Script Web App** — no hosting required
- No ads. No tracking SDKs.

## Modules included

| Module | Description |
|---|---|
| Home | Welcome banner, latest notices slider, bento-style quick access grid |
| Results | Marksheet & GPA view, filtered by class / section / year |
| Admit Card | Auto-generated exam admit card |
| Routine | Class routine + syllabus diary |
| Textbooks | NCTB / guide book list with download placeholder |
| Quiz | Bilingual MCQ playground with offline question pack |
| Teachers | Teacher directory with one-tap dialer |
| Profile | Digital student ID card |
| **Teacher Panel** | PIN-gated screen for entering results that POST straight into the Google Sheet |

> Attendance and fees modules are intentionally **not** included, as requested.

## Backend = Google Sheet (no server, no hosting)

Instead of running a backend, NBGPS reads from and writes to a Google
Sheet through a free Google Apps Script Web App. The end-to-end shape:

```
 Android app ──HTTPS──▶ script.google.com/.../exec ──▶ Google Sheet (your data)
```

The full setup is documented in **[`docs/google_sheet_setup.md`](docs/google_sheet_setup.md)**;
the script you paste into Apps Script lives in
**[`docs/apps_script.gs`](docs/apps_script.gs)**. The 30-second summary:

1. Create a Google Sheet, paste `docs/apps_script.gs` into Apps Script,
   run `setUpSheets`.
2. Change the default `TEACHER_PIN` row in the `Config` tab to a private value.
3. Deploy the script as a Web App (`Anyone` access).
4. Paste the `/exec` URL into `gradle.properties`:

   ```properties
   NBGPS_APPS_SCRIPT_URL=https://script.google.com/macros/s/AKfycb.../exec
   NBGPS_TEACHER_PIN=YOUR_PIN
   ```

5. Rebuild the APK and install.

If `NBGPS_APPS_SCRIPT_URL` is left empty, every screen falls back to
bundled demo data — handy while you're still wiring things up.

## Teacher Panel

* Open the app → **Profile** tab → **শিক্ষক প্যানেল** button → enter PIN.
* The PIN is matched against `NBGPS_TEACHER_PIN` (compile-time) and the
  same PIN must be set in the `Config` tab of the Sheet for server-side
  validation.
* The form lets a teacher pick **class (1–5)**, **section (A/B by default)**,
  **exam term**, and **year**, then enter per-subject `fullMarks` /
  `obtained` / optional `Grade`. Total, GPA, and overall grade are
  computed automatically using the standard Bangladesh primary 5-grade
  scale.
* Submitting POSTs the row to the Apps Script, which upserts on
  `(studentId, examName, year)` so re-submitting the same exam updates
  rather than duplicates.

## Project structure

```
NBGPS/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties              # NBGPS_APPS_SCRIPT_URL + NBGPS_TEACHER_PIN live here
├── local.properties.example
├── docs/
│   ├── apps_script.gs             # Paste-into-Apps-Script backend
│   └── google_sheet_setup.md      # Step-by-step setup guide
├── scripts/gen_icons.py           # Helper to regenerate launcher PNGs
└── app/
    ├── build.gradle.kts           # Reads NBGPS_* into BuildConfig
    └── src/main/
        ├── AndroidManifest.xml
        ├── assets/quiz_sample.json
        ├── res/
        │   ├── font/              # Tiro Bangla TTF + OFL license
        │   ├── values/            # strings, colors, themes
        │   └── ...
        └── java/com/primaryschool/nbgps/
            ├── MainActivity.kt
            ├── NBGPSApplication.kt
            ├── di/
            │   ├── AppModule.kt
            │   └── NetworkConfig.kt          # reads BuildConfig
            ├── data/
            │   ├── model/                    # Student, Notice, ExamResult, Book, ClassSection ...
            │   ├── remote/
            │   │   ├── ApiService.kt         # uses @Url so any /exec works
            │   │   ├── SheetResponse.kt      # { ok, data?, error? } envelope
            │   │   ├── NetworkResponse.kt
            │   │   └── dto/Requests.kt       # SubmitResultRequest / SubmitNoticeRequest
            │   ├── local/                    # Room database + DAOs + entities
            │   └── repository/               # AcademicRepository, ContentRepository
            ├── ui/
            │   ├── theme/                    # Tiro Bangla typography + Material 3
            │   ├── navigation/
            │   ├── components/               # BentoCard, NoticeSlider, LabeledDropdown, ...
            │   └── screens/
            │       ├── home/
            │       ├── results/
            │       ├── admitcard/
            │       ├── routine/
            │       ├── textbooks/
            │       ├── quiz/
            │       ├── teachers/
            │       ├── profile/
            │       └── teacher/              # Teacher Login + Teacher Panel
            └── utils/                        # FileDownloader, Extensions
```

## How to run in Android Studio

1. **Download** the repository as a ZIP and extract it, or `git clone` it.
2. **Set the backend URL** (optional but recommended) in
   [`gradle.properties`](gradle.properties):

   ```properties
   NBGPS_APPS_SCRIPT_URL=https://script.google.com/macros/s/AKfycb.../exec
   NBGPS_TEACHER_PIN=YOUR_PIN
   ```

   Skip this for a first run — the app uses curated demo data when the
   URL is blank.
3. **Copy** `local.properties.example` → `local.properties` (Android
   Studio normally manages this for you on first sync).
4. **Open** the project root folder in Android Studio Hedgehog (2023.1.1)
   or newer. Studio will sync Gradle automatically.
5. **Run** the `app` configuration on an emulator (API 24+) or a device.

## Build from the command line

```bash
./gradlew :app:assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk (~17 MB)
```

## Bundled font

[Tiro Bangla](https://fonts.google.com/specimen/Tiro+Bangla) ships in
`app/src/main/res/font/` (Regular + Italic). It's licensed under the
[SIL Open Font License v1.1](app/src/main/assets/OFL_TiroBangla.txt) and applies
to every `MaterialTheme.typography.*` style automatically.

## License

Copyright © North Bengal Government Primary School. All rights reserved.
The bundled Tiro Bangla font is © 2020 The Indigo Project Authors and
distributed under the SIL Open Font License v1.1.
