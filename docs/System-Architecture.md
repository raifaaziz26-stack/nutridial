# System Architecture

## 1. Arsitektur yang Diusulkan
Gunakan pemisahan tiga lapisan berikut:

Presentation
↓
Domain
↓
Data

Jangan menambahkan arsitektur alternatif tanpa persetujuan pemilik proyek.

## 2. Presentation Layer
- Jetpack Compose: membangun UI.
- ViewModel: mengelola state layar dan menghubungkan UI dengan use case.
- UI State: merepresentasikan loading, success, empty, dan error.
- Composable tidak boleh memuat logika bisnis atau akses API langsung.

## 3. Domain Layer
- Model domain yang tidak bergantung pada API atau database.
- Use Case untuk tindakan bisnis, misalnya ScanProduct, AnalyzeNutrition, SaveScanHistory, dan RecordActivity.
- Repository interface sebagai kontrak akses data.
- Aturan SPK ditempatkan di domain agar dapat diuji terpisah.

## 4. Data Layer
- Repository implementation.
- Remote data source untuk Open Food Facts melalui Retrofit/OkHttp.
- DTO untuk respons API.
- Mapper untuk mengubah DTO menjadi domain model.
- Local data source untuk riwayat dan profil bila penyimpanan lokal dipilih.
- Room Entity, DAO, dan Room Database jika Room disetujui.

## 5. Alur Barcode
1. UI meminta izin kamera.
2. Scanner membaca barcode.
3. ViewModel memanggil use case pencarian produk.
4. Repository meminta data ke remote data source.
5. API response dipetakan dari DTO ke domain model.
6. Domain use case menjalankan analisis jika data dan unit memadai.
7. ViewModel memperbarui UI State.
8. UI menampilkan hasil atau status data tidak tersedia.

## 6. Aturan Dependensi
- Presentation bergantung pada Domain.
- Data mengimplementasikan kontrak Repository dari Domain.
- Domain tidak bergantung pada Android UI, Retrofit, atau Room.
- Jangan melakukan network call dari Composable.

## 7. Catatan
Pemilihan dependency injection (misalnya Hilt atau Koin), struktur package, dan strategi penyimpanan masih perlu dikonfirmasi.
