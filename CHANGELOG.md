# Changelog

## 1.0.0 - First stable release (step 11)
- Everything from 0.2.0 to 0.11.0 is now considered stable: Kurdish, Gregorian and Hijri dates with moon phase, month grid, 49 events (29 source-checked), search, filters, favorites, five themes, Sorani and Kurmanji, backup and restore, error report and signed releases.
- Contrast: the dark gray theme's error color is lighter so error messages pass WCAG AA on every surface; tests now cover error and secondary text on all surfaces.
- New tests keep both languages complete (same strings, same arrays, same placeholders): 87 pure tests in total.
- Manual rewritten for 1.0.0: overview, privacy, accessibility notes, known limits and FAQ.

## 0.11.0 - Release pipeline (step 10)
- New workflow `release.yml`: pushing a tag like `v0.11.0` builds signed APKs (one per ABI plus universal), verifies their signatures, writes SHA256SUMS and creates a GitHub Release with the changelog section as notes.
- Signing uses only GitHub Secrets (keystore as base64); normal builds need no secret and stay unsigned/debug.
- Settings: app version and a manual "check for updates" button (one request to api.github.com, only when tapped; opens the release page, never installs by itself). Adds the INTERNET permission for this single purpose.
- SemVer comparison and release-answer validation (links must stay on this repository) with 9 new tests (83 pure tests total).
- `build.yml` passes the repository name so Actions builds know where to look for updates.

## 0.10.0 - Error report (step 9)
- Settings > Error report: a plain-text report (app version, device, settings summary, events status, last crash, recent log) with a one-tap copy button, refresh and clear.
- In-memory log of the last 200 technical lines (events loading, skipped data entries, failed saves, backup problems); mirrored to Logcat.
- Uncaught crashes are saved on the device and shown in the next report.
- The report contains no personal data (favorites are counted, never listed) and nothing is sent anywhere.
- 7 new unit tests (74 pure tests total).

## 0.9.0 - Backup and restore (step 8)
- Settings: "save data to file" and "restore data from file" (language, theme, week start, Hijri adjustment, favorites) as one JSON file, through the system file picker (no storage permission).
- Restore is all-or-nothing: the whole file is validated first; a confirmation asks before replacing current data; clear messages for wrong, damaged, too large or newer files.
- JSON writer added to the small pure-Kotlin JSON helper; backup codec with 11 tests (67 pure tests total).

## 0.8.0 - Search, filters, favorites (step 7)
- Search screen (magnifier on the home screen): text search over titles, descriptions and years; tolerant of keyboard variants (e/ê, ه/ە, ی/ێ, Arabic-Indic digits).
- Filters by type (occasion, event, birth, death) and by favorites; result count; "show on calendar" jumps to the next occurrence.
- Favorites (heart on every entry), stored on the device.
- The selected day and shown month now live in the app root so search can move the calendar.
- 11 new unit tests (search, next occurrence, favorites); 56 pure tests total.

## 0.7.0 - Data expansion (step 6b)
- 4 entries added and checked against Wikipedia "History of the Kurds" (Kurdistan Eyalet 1847, Siabandov 1941, Qamishli 2004, referendum 2017).
- 8 entries added as medium confidence (Talabani, Ahmet Kaya, Sherko Bekas, Mehmed Uzun, Idris Barzani), shown in the app as not yet re-verified.
- Total 49 entries: 29 high, 20 medium.

## 0.6.0 - Data verification (step 6a)
- 9 entries upgraded from medium to high after checking dates against sources (Sevres, Lausanne, Hattin, Jerusalem 1187, Saladin, Ghassemlou and Sharafkandi assassinations, KDP, PUK).
- 3 verified entries added (Ghassemlou birth, PDKI founding 1945, Republic of Ararat 1927). Total 37 entries: 25 high, 12 medium.
- KDP and PUK descriptions reworded to match what the sources say.

## 0.5.0 - Events data layer, week start, swipe
- Events: JSON data file (34 entries: occasions, events, births, deaths) with source and confidence per entry; strict parser and validator that skips bad entries; offline loading with loading/error/empty states and retry.
- Newroz stored as a fixed Gregorian occasion on 21 March.
- Month grid shows a dot on days with entries; the selected day lists them under the day card.
- New setting: first day of the week (Saturday, Sunday or Monday).
- Swipe sideways on the month grid to change month (mirrored in right-to-left).
- Tests validate the real data file (every CI run), the JSON parser, parser rules and date lookup.

## 0.4.0 - Month view
- Home screen shows a Kurdish month grid (Saturday-first, Friday highlighted) with Kurdish and Gregorian day numbers.
- Previous/next month, "today" button, today (filled) and selected day (outlined) markers.
- Tapping a day shows its details card; selection and shown month survive rotation.
- Accessibility: 52dp cells, full spoken description per day, selected state, live region for month title.
- Tested month layout logic (contiguity and length of every month 1900-2100).

## 0.3.1 - Hijri adjustment
- Settings: shift the computed Hijri date by -2..+2 days (default 0), stored on the device.
- Decision recorded: the calendar keeps Jalali rules (year may start 20 March in 2024/2028); Newroz on 21 March will be stored as a fixed historical occasion in the event data (step 5).

## 0.3.0 - Date engine
- Kurdish solar calendar (Jalali rules, year = Gregorian + 700), tabular Hijri date and mean moon phase.
- "Today" card on the home screen (weekday, Kurdish, Gregorian, Hijri, moon phase with drawing).
- Month, weekday and moon names for Sorani and Kurmanji; Arabic-Indic digits for Sorani.
- Auto refresh at midnight and when the app returns to the foreground.
- Unit tests for conversions, 200-year round trip and continuity, moon phases, digits.

## 0.2.0 - Themes, language, settings
- Five themes (3 light, 2 dark) from central HSL tokens, WCAG contrast verified by unit tests.
- In-app language switch (Sorani RTL / Kurmanji LTR), independent of system language.
- Vazirmatn font (SIL OFL) bundled.
- Settings screen; choices stored on device with DataStore; loading and save-error states.

## 0.1.1 - CI fix
- Removed android-actions/setup-android (fails: package 'tools' not found); use the runner's preinstalled SDK.

## 0.1.0 - Foundation
- Gradle + Jetpack Compose project, minSdk 26.
- GitHub Actions workflow: unit tests and debug APKs per ABI + universal.
- Central HSL color tokens, tested HSL converter.
- i18n resources for Sorani (default) and Kurmanji.
- Project memory file and Persian manual.
