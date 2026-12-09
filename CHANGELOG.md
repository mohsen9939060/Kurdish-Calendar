# Changelog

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
