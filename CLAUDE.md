# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

NutriDial is a native Android app (Kotlin, Jetpack Compose) that helps chronic kidney disease (CKD) patients look up packaged food by barcode, compare potassium/phosphorus/sodium against limits they enter themselves, and log physical activity. The UI language is Bahasa Indonesia.

**Current state:** Phase 1 (foundation) is done: a single `:app` module with `presentation`, `domain`, and `data` packages and bottom navigation between four placeholder screens (Beranda, Pindai, Riwayat, Profil). `domain` and `data` are still empty, no features exist, and the theme is the template default. Tabs are defined in `presentation/navigation/TopLevelDestination.kt`. The specs in `docs/` (in Indonesian) are the source of truth; `docs/README.md` gives the reading order and `docs/Development-Roadmap.md` the phases.

## Commands

Run from the repository root (PowerShell; use `./gradlew` in Bash):

```powershell
.\gradlew.bat :app:assembleDebug            # build debug APK
.\gradlew.bat :app:installDebug             # install on a connected device/emulator
.\gradlew.bat :app:lintDebug                # Android lint
.\gradlew.bat :app:testDebugUnitTest        # JVM unit tests (app/src/test)
.\gradlew.bat :app:connectedDebugAndroidTest # instrumented/Compose UI tests (needs a device)

# Single unit test class (append .methodName for one method)
.\gradlew.bat :app:testDebugUnitTest --tests "com.example.nutridial.ExampleUnitTest"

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

Scan flow: camera permission → barcode → ViewModel → use case → repository → Open Food Facts → DTO mapped to domain → analysis, if data and units allow → UI state.

## Domain rules

These are product and safety requirements, not preferences:

- Missing nutrient data is `null`/"Data tidak tersedia", never 0. Do not invent values the API did not return.
- Every nutrient value carries a unit and a basis (per serving / per 100 g / unknown). Compare only when product and limit share both; convert per 100 g to per serving only with a valid serving size. Otherwise report it as not analyzable.
- The decision method ("SPK") is a rule-based comparison for each nutrient separately: `value > limit` → "Melebihi batas yang dimasukkan"; `value <= limit` → "Belum melebihi batas yang dimasukkan"; no limit → "Batas belum diatur". No SAW/weighted scoring, combined score, or food ranking.
- Limits and activity targets are individual and entered by the user from their clinician's guidance. Never hardcode or suggest clinical limits or universal activity targets.
- Never call food "aman" (safe) or "berbahaya" (dangerous), and never present output as diagnosis or medical advice. Results need a disclaimer.
- Phosphate-additive keyword matches in ingredients indicate possible presence only; never infer a phosphorus amount from them.
- Status must not be conveyed by color alone.

## Working agreement (from `docs/AI-Agent-Instructions.md`)

- Items marked **TBD** in the docs are the owner's decisions; ask rather than pick. Still open: barcode library (ML Kit or ZXing), JSON (Kotlin Serialization or Moshi; navigation uses string routes until this is decided), local database (Room is proposed, not final). Do not add Firebase, Supabase, or another backend without approval.
- Owner decisions from 2027-01-01, which override the TBDs in the docs: minSdk 26 and targetSdk 37; the first version supports per-serving limits only; data stays local with no login; manual constructor injection, no DI library.
- Before coding: state the roadmap phase, the files to be created or changed, and assumptions/unknowns. Wait for approval if an undecided architecture or product choice is involved.
- After coding: summarize the changes, and report the build/test commands actually run with their real results, plus tests not run.
- Label uncertain claims as CONFIRMED, INFERRED, UNKNOWN, or REQUIRES VERIFICATION. Check official documentation for dependency versions and the Open Food Facts API schema.
- Do not change the spec documents silently.
- Label mock data clearly as mock.
