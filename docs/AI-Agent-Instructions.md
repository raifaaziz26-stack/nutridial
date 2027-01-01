# Instructions for OpenCode / AI Coding Agents

## 1. Aturan Utama
Baca seluruh dokumentasi proyek dan repository sebelum melakukan perubahan. Jangan mulai coding jika pengguna meminta verifikasi atau baseline terlebih dahulu.

## 2. Jangan Berhalusinasi
Klasifikasikan informasi sebagai:
- CONFIRMED: tertulis jelas di dokumen atau terbukti di repository.
- INFERRED: kesimpulan masuk akal tetapi belum disahkan.
- UNKNOWN: belum diketahui.
- REQUIRES VERIFICATION: harus diperiksa pada dokumentasi resmi atau repository.

Jangan mengubah UNKNOWN atau REQUIRES VERIFICATION menjadi fakta.

## 3. Arsitektur
Ikuti lapisan:
Presentation ↓ Domain ↓ Data

Jangan mengganti arsitektur atau menambahkan framework tanpa persetujuan.

## 4. Kesehatan dan Nutrisi
- Jangan menciptakan batas nutrisi klinis.
- Jangan menyebut output sebagai diagnosis atau rekomendasi medis.
- Jangan menyebut makanan “aman” secara absolut.
- Jangan mengubah data nutrisi yang hilang menjadi nol.
- Jangan menyimpulkan jumlah fosfor dari deteksi bahan tambahan fosfat.
- Semua target nutrisi dan aktivitas harus diperlakukan sebagai individual dan mengikuti arahan tenaga kesehatan.

## 5. Perubahan Kode
Sebelum coding:
1. Sebutkan phase yang sedang dikerjakan.
2. Daftarkan file yang akan dibuat/diubah.
3. Jelaskan asumsi dan hal yang belum diketahui.
4. Tunggu persetujuan jika ada keputusan arsitektur/produk yang belum ditetapkan.

Sesudah coding:
1. Ringkas perubahan.
2. Laporkan perintah build/test yang dijalankan dan hasil sebenarnya.
3. Sebutkan test yang belum dijalankan.
4. Jangan mengklaim build berhasil jika tidak menjalankannya.
5. Jangan mengubah dokumen spesifikasi secara diam-diam.

## 6. Dependency
Periksa dokumentasi resmi dan kompatibilitas versi sebelum menambah atau memperbarui dependency. Jangan mengarang versi.

## 7. Output Tiap Phase
- Tujuan phase.
- Implementasi.
- File yang berubah.
- Hasil build dan test.
- Known issues.
- Keputusan yang membutuhkan persetujuan pengguna.
