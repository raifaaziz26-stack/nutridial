# Technical Stack

## 1. Platform
- Android native.
- Bahasa: Kotlin.
- IDE: Android Studio.

## 2. Teknologi yang Direncanakan
- UI: Jetpack Compose.
- State/UI logic: ViewModel dan Kotlin Coroutines/Flow.
- Barcode: ML Kit Barcode Scanning atau ZXing. Pilih satu setelah proof-of-concept dan verifikasi dokumentasi resmi.
- HTTP: Retrofit + OkHttp (usulan).
- JSON: Kotlin Serialization atau Moshi (pilih satu setelah verifikasi kompatibilitas).
- Local database: Room (usulan, belum final).
- Dependency Injection: TBD (Hilt/Koin atau pendekatan lain).

## 3. Prinsip Pemilihan
- Gunakan versi stabil yang kompatibel dengan Android Gradle Plugin, Kotlin, dan Compose BOM.
- Verifikasi versi dari dokumentasi resmi sebelum menambah dependency.
- Jangan menyalin versi dependency dari blog lama tanpa verifikasi.
- Hindari menambahkan library yang tidak dibutuhkan.

## 4. Konfigurasi yang Belum Diputuskan
- minSdk dan targetSdk.
- Versi Kotlin/AGP/Gradle.
- Pilihan final scanner.
- Pilihan serialization.
- Dependency injection.
- Local-only atau cloud-backed.
