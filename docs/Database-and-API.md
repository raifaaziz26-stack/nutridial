# Database and API Specification

## 1. Sumber Data Produk
Sumber awal yang direncanakan: Open Food Facts API.
Barcode kemasan digunakan sebagai identifier pencarian produk. Endpoint dan skema respons harus diverifikasi terhadap dokumentasi resmi saat implementasi.

## 2. Data Produk Minimum
- Barcode/GTIN.
- Nama produk.
- Merek (jika tersedia).
- Ukuran porsi dan unit.
- Natrium.
- Kalium (jika tersedia).
- Fosfor (jika tersedia).
- Daftar komposisi/ingredients (jika tersedia).
- URL/sumber data.
- Tanggal atau metadata pembaruan (jika tersedia).

Jangan mengarang nilai nutrisi yang tidak dikembalikan API.

## 3. Model Domain Konseptual
Product:
- barcode: String
- name: String?
- brand: String?
- servingQuantity: Number?
- servingUnit: String?
- nutrients: kumpulan nilai nutrisi nullable dengan unit
- ingredientsText: String?
- source: String
- dataCompleteness: status

NutrientValue:
- nutrientType: potassium/phosphorus/sodium
- amount: Number?
- unit: String?
- basis: per serving/per 100g/unknown

UserNutritionLimit:
- nutrientType
- amount
- unit
- basis
- effectiveDate
- sourceNote (misalnya arahan tenaga kesehatan)

ScanHistory:
- product barcode/name snapshot
- timestamp
- nutrient data snapshot
- analysis result snapshot

ActivityRecord:
- date
- activityType
- duration
- steps (optional)
- notes (optional)

## 4. Penyimpanan
Room dapat digunakan untuk penyimpanan lokal, tetapi keputusan final belum ditetapkan. Jangan menambahkan Firebase/Supabase atau backend lain tanpa persetujuan.

## 5. Penanganan Data
- Missing/null = tidak tersedia, bukan 0.
- Normalisasi unit harus eksplisit dan diuji.
- Jangan membandingkan per 100 g dengan batas per porsi tanpa konversi berbasis ukuran porsi yang valid.
- Tampilkan sumber data dan keterbatasan data.

## 6. TBD
Skema Room final, strategi backup, login, cloud sync, dan sumber data alternatif untuk fosfor/kalium.
