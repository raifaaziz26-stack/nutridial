# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

NutriDial is a native Android app (Kotlin, Jetpack Compose) that helps chronic kidney disease (CKD) patients look up packaged food by barcode, compare potassium/phosphorus/sodium against limits they enter themselves, and log physical activity. The UI language is Bahasa Indonesia.

**Current state:** Phases 1 to 5 are done: five tabs (Beranda, Pindai, Aktivitas, Riwayat, Profil), camera barcode scanning, a product screen that compares live Open Food Facts data with the limits in Profil and flags possible phosphate additives, and a Room database that keeps the profile, scans and activities. Phase 6 (hardening) is in progress; it also added local accounts (login, register, an optional data page for new accounts) and deleting scans and activities. Expert review is still to come. The specs in `docs/` (in Indonesian) are the source of truth; `docs/README.md` gives the reading order and `docs/Development-Roadmap.md` the phases.

## Commands

Run from the repository root (PowerShell; use `./gradlew` in Bash):

```powershell
.\gradlew.bat :app:assembleDebug            # build debug APK
.\gradlew.bat :app:installDebug             # install on a connected device/emulator
.\gradlew.bat :app:lintDebug                # Android lint
.\gradlew.bat :app:testDebugUnitTest        # JVM unit tests (app/src/test)
.\gradlew.bat :app:connectedDebugAndroidTest # instrumented/Compose UI tests (needs a device)

# Single unit test class (append .methodName for one method)
.\gradlew.bat :app:testDebugUnitTest --tests "com.example.nutridial.presentation.ViewModelTest"

# Single instrumented test class
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.example.nutridial.ExampleInstrumentedTest"
```

## Build setup

- Dependency versions live in `gradle/libs.versions.toml`. Repositories may only be declared in `settings.gradle.kts` (`FAIL_ON_PROJECT_REPOS`).
- There is no `kotlin-android` plugin: AGP 9 has built-in Kotlin support. Only the Compose compiler plugin is applied.
- The Gradle daemon uses a JDK 25 toolchain (`gradle/gradle-daemon-jvm.properties`), regardless of `JAVA_HOME`; app bytecode targets Java 11.
- R8 keep rules go in `app/src/main/keepRules/`, not `proguard-rules.pro`. Release optimization is currently disabled.
- The configuration cache is on.

## Intended architecture

Three layers, Presentation → Domain ← Data (`docs/System-Architecture.md`). Do not introduce a different architecture without the owner's approval.

- **Presentation:** Compose screens, ViewModels, and UI state covering loading/success/empty/error. Composables contain no business logic or network calls.
- **Domain:** models, use cases (e.g. ScanProduct, AnalyzeNutrition, SaveScanHistory, RecordActivity), repository interfaces, and the comparison rules. No dependency on Android UI, Retrofit, or Room, so the rules can be tested as plain JVM unit tests.
- **Data:** repository implementations, Open Food Facts remote source, DTOs and mappers to domain models, local storage.

How the code wires this up:

- `AppContainer` (in `NutriDialApplication.kt`) is the only place that chooses repository implementations. The mock repositories live in `app/src/test` and are for unit tests only.
- Each ViewModel has a companion `Factory` that reads from `appContainer`. Repository flows become `UiState` through `stateIn(viewModel)`, which also maps failures to `UiState.Error`; `StateContent` renders the states.
- `NutriDialRoot` shows the login/register page, the data page for new accounts, or `NutriDialApp`, depending on the signed-in account.
- Tabs are defined in `TopLevelDestination`; the bottom bar is hidden on any route not listed there.
- Limits are entered as whole milligrams only, because "1.500" is ambiguous in Indonesian.
- No Figma design exists. The owner chose the look (2027-01-02): bold teal-to-green headers, borderless rounded cards, Plus Jakarta Sans, Material 3 with fixed colors (no dynamic color). Red is only for exceeded limits and errors.
- Build screens from `ScrollingScreen(hero = { HeroHeader(...) })` and `AppCard`. `HeroHeader` text is white in both themes, so check contrast (at least 4.5:1) when changing `HeroColors`.
- Charts (`presentation/common/Charts.kt`) are drawn with Compose, without a library. `barLengths()` returns null unless a value was really compared, and days without a record are null, so missing data is never drawn as zero. Do not add target lines.

Open Food Facts specifics (`data/remote`):

- The API version is pinned to v3.6 because its `nutrition.input_sets` name the source of every value. Only `packaging` and `manufacturer` sets are used. `aggregated_set` mixes in `estimate` values (potassium and phosphorus are often only estimates), so do not read from it.
- The mapper converts to mg, prefers per-serving values, and returns a null amount for unknown units or bounds such as `<`.
- Requests must send an identifying User-Agent with a contact (currently the GitHub repo URL). Product reads are limited to 15 per minute per IP.
- kotlinx-serialization stays at 1.9.0 until Kotlin is upgraded; 1.10.0 and later need Kotlin 2.3. OkHttp stays on the 4.12 line that Retrofit 3.0.0 is built against.

Local storage (`data/local`):

- This is the user's only copy: `allowBackup` is off and the backup rules exclude everything, by owner decision. When an entity changes, raise the database version and add a migration; never use a destructive one. Schemas are exported to `app/schemas` and committed.
- A scan is stored as a snapshot with the limits that applied then, so changing the limits later does not change history. `ProductViewModel` saves it once per successful lookup.
- KSP must be 2.3 or later: 2.2.10-2.0.2 fails with AGP's built-in Kotlin. Room stays on 2.8 while Room 3 is not stable.
- Accounts exist on the device only (owner decision, no backend). Passwords are stored as salted PBKDF2 and cannot be recovered. The login separates users inside the app; the database file itself is not encrypted by the app.
- Every record has an `accountId`, and the repositories only touch the signed-in account's. Records from before accounts existed have id 1, so the first registered account takes them over.
- The daily reminder time is part of the profile; `ReminderScheduler` follows it, so signing out cancels the reminder. Its text must stay free of health information.
- UI tests must use an in-memory or separately named database, not the app's own.

Analysis (`domain/usecase`):

- `AnalyzeNutrition` holds all comparison rules. A per-100 g value is converted only when the serving size is known in grams; millilitre servings are reported as not comparable (owner decision).
- `DetectPhosphateAdditives` checks every language version of the ingredients, because they can differ. Its keyword list has not been reviewed by an expert; keep the on-screen notice until it has.

Scan flow: camera permission → barcode → ViewModel → use case → repository → Open Food Facts → DTO mapped to domain → analysis, if data and units allow → UI state.

## Domain rules

These are product and safety requirements, not preferences:

- Missing nutrient data is `null`/"Data tidak tersedia", never 0. Do not invent values the API did not return.
- Every nutrient value carries a unit and a basis (per serving / per 100 g / unknown). Compare only when product and limit share both; convert per 100 g to per serving only with a valid serving size. Otherwise report it as not analyzable.
- The decision method ("SPK") is a rule-based comparison for each nutrient separately: `value > limit` → "Melebihi batas yang dimasukkan"; `value <= limit` → "Belum melebihi batas yang dimasukkan"; no limit → "Batas belum diatur". No SAW/weighted scoring, combined score, or food ranking.
- All profile data is optional. Never derive nutrition limits or scores from it; only `RecommendActivities` uses it for advice. Weight and height are recorded only.
- Limits and activity targets are individual and entered by the user from their clinician's guidance. Never hardcode or suggest clinical limits or personal activity targets.
- Activity recommendations (owner decision, 2027-01-02, replacing the earlier ban): `RecommendActivities` holds all rules and lists their sources. Do not add a rule without a published source. A doctor's restriction or an age under 18 hides the recommendation, and the user's own plans from their doctor come first. Kidney stage and nutrition limits are required but do not change the result, and the screen says so. The rules have not been reviewed by a doctor; keep the notice until they have. Never score or rate records against the 150-minute reference.
- Never call food "aman" (safe) or "berbahaya" (dangerous), and never present output as diagnosis or medical advice. Results need a disclaimer.
- Phosphate-additive keyword matches in ingredients indicate possible presence only; never infer a phosphorus amount from them.
- Status must not be conveyed by color alone.

## Working agreement (from `docs/AI-Agent-Instructions.md`)

- Items marked **TBD** in the docs are the owner's decisions; ask rather than pick. Still open: the phosphate keyword list and the activity recommendation rules, which need expert review. Do not add Firebase, Supabase, or another backend without approval.
- Owner decisions from 2027-01-01, which override the TBDs in the docs: minSdk 26 and targetSdk 37; the first version supports per-serving limits only; data stays local, in Room, with backup off; login uses local accounts (2027-01-02, replacing the earlier "no login"); manual constructor injection, no DI library; bundled ML Kit for scanning; Kotlin Serialization for JSON.
- Before coding: state the roadmap phase, the files to be created or changed, and assumptions/unknowns. Wait for approval if an undecided architecture or product choice is involved.
- After coding: summarize the changes, and report the build/test commands actually run with their real results, plus tests not run.
- Label uncertain claims as CONFIRMED, INFERRED, UNKNOWN, or REQUIRES VERIFICATION. Check official documentation for dependency versions and the Open Food Facts API schema.
- Do not change the spec documents silently.
- Label mock data clearly as mock.
