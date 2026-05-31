# NBGPS — Google Sheets backend setup

This guide gets you from "empty Google account" to "the NBGPS app is reading
results from your Google Sheet" in about 10 minutes. **You will not need to
host or pay for any server** — Google runs the script for you for free.

---

## 1. Create the Google Sheet

1. Visit [sheets.new](https://sheets.new) (this creates a fresh blank Sheet).
2. Rename the file at the top-left, e.g. **NBGPS Database**.
3. Leave the default `Sheet1` tab where it is — the script will create the
   real tabs automatically in the next step.

## 2. Open Apps Script and paste the script

1. From the Sheet menu choose **Extensions → Apps Script**.
2. A new tab opens with an empty `Code.gs` file.
3. Open [`docs/apps_script.gs`](apps_script.gs) from this repository, copy
   the **entire** contents, and paste it over the placeholder code.
4. Click the floppy-disk **Save** icon (or `Ctrl+S` / `⌘+S`).
5. From the Apps Script toolbar's function dropdown, pick **`setUpSheets`**
   and click **Run**.
   * The first run prompts you to authorize the script. Click
     **Review permissions** → choose your Google account →
     **Advanced → Go to … (unsafe)** → **Allow**. (The "unsafe" warning is
     because Google has not verified _your personal_ project, not because
     the script is doing anything dangerous — it only touches your own
     Sheet.)
   * After authorization the script creates these tabs in the Sheet:
     `Config`, `Results`, `Notices`, `Routine`, `Syllabus`, `Teachers`,
     `Books`. Each tab gets its header row.

## 3. Set the Teacher PIN

1. Switch back to the Sheet tab in your browser.
2. Open the **Config** sheet — you'll find one row: `TEACHER_PIN | 1234`.
3. **Change `1234` to a private 4–8 digit PIN** that only authorised
   teachers will know. Do this **before** giving the APK to anyone.
4. The same PIN must also be set in `gradle.properties`:

   ```properties
   NBGPS_TEACHER_PIN=YOUR_NEW_PIN
   ```

   The Android app uses this value to gate the Teacher Login screen
   locally, and the script re-validates it on the server side too.

## 4. Deploy as a Web App

1. In Apps Script, click **Deploy → New deployment**.
2. Click the gear ⚙ icon → choose **Web app**.
3. Fill in the form:
   * **Description:** `NBGPS API`
   * **Execute as:** `Me`
   * **Who has access:** `Anyone` (recommended) *or* `Anyone with Google account`
4. Click **Deploy**. Authorize again if prompted.
5. Copy the **Web app URL** that appears. It looks like:

   ```
   https://script.google.com/macros/s/AKfycbXXXXXXXXXXXXXXXXXXXX/exec
   ```

> Re-deployments give you a **different** URL by default. If you change
> the script and want to keep the same URL, choose **Manage deployments
> → ✎ Edit → Version: New version → Deploy** instead.

## 5. Wire the URL into the Android app

Open the project's `gradle.properties` and paste your URL:

```properties
NBGPS_APPS_SCRIPT_URL=https://script.google.com/macros/s/AKfycbXXX.../exec
NBGPS_TEACHER_PIN=YOUR_NEW_PIN
```

Then rebuild from Android Studio (or via `./gradlew :app:assembleDebug`).
Reinstall the APK on the device.

That's it — the app will now talk to your Sheet through the deployed
script.

---

## Sheet schema reference

These are the headers `setUpSheets` writes into row 1 of each tab. **Don't
rename them** — the script reads them by name. You can freely add data
rows in any order.

### `Config`
| key | value |
|-----|-------|
| `TEACHER_PIN` | the PIN (string) |

### `Results`
| Column | Notes |
|---|---|
| `studentId`     | unique per student (e.g. `S-001`) |
| `studentName`   | display name |
| `className`     | one of `Class 1`, `Class 2`, … `Class 5` |
| `section`       | e.g. `A`, `B` |
| `roll`          | roll number |
| `examName`      | one of `1st Term`, `Half Yearly`, `Pre-Test`, `Annual` |
| `year`          | integer, e.g. `2025` |
| `totalObtained` | integer |
| `totalFull`     | integer |
| `gpa`           | decimal, 0.00–5.00 |
| `overallGrade`  | `A+`, `A`, `A-`, `B`, `C`, `D`, `F` |
| `position`      | optional integer |
| `marks`         | JSON array — written automatically by the Teacher Panel: |

```json
[{"subject":"Bangla","fullMarks":100,"obtained":85,"grade":"A"},
 {"subject":"English","fullMarks":100,"obtained":78,"grade":"A-"}]
```

The script upserts on `(studentId, examName, year)` — submitting again
for the same student/exam/year overwrites the existing row instead of
duplicating it.

### `Notices`
`id | title | body | publishedAt | imageUrl | attachmentUrl | pinned`

### `Routine`
`id | className | day | period | startTime | endTime | subject | teacher | room`

### `Syllabus`
`id | className | subject | chapter | topic | targetDate`

### `Teachers`
`id | name | designation | subject | phone | email | photoUrl`

### `Books`
`id | title | classLevel | subject | coverUrl | pdfUrl | sizeMb`

---

## Day-to-day operation

* **Teachers add results from inside the app** — open the app →
  Profile → "শিক্ষক প্যানেল" → enter PIN → fill in marks → Save.
  The row lands in the `Results` sheet immediately.
* **Notices, routine, syllabus, teacher directory, book list** — for the
  initial release, the simplest workflow is to edit the sheet directly.
  Every change is visible to the app on the next refresh; no rebuild
  needed.
* **Rotate the PIN** — change `Config!B2` and update
  `NBGPS_TEACHER_PIN` in `gradle.properties` before the next APK build.

## Troubleshooting

| Symptom | Likely cause |
|---|---|
| Snackbar says "Backend not configured" | `NBGPS_APPS_SCRIPT_URL` is empty in `gradle.properties`. |
| Snackbar says "Invalid PIN" after Save | PIN in app and PIN in `Config` sheet don't match. |
| 403/permission error in browser when visiting the URL | Re-deploy the script with **Who has access = Anyone**. |
| `?action=results` returns `ok:false` with HTML in `error` | The script crashed — open Apps Script → Executions to see the stack trace. |
