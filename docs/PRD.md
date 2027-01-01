# Product Requirements Document (PRD)
## NutriDial: Aplikasi Pendukung Pemantauan Nutrisi dan Aktivitas Fisik bagi Pasien CKD

## 1. Ringkasan Produk
NutriDial adalah aplikasi Android yang membantu pasien penyakit ginjal kronis (Chronic Kidney Disease/CKD) memahami kandungan nutrisi makanan kemasan, membandingkannya dengan batas nutrisi individual, serta mencatat aktivitas fisik harian.

## 2. Latar Belakang Masalah
Pasien CKD dapat memerlukan pemantauan asupan kalium, fosfor, dan natrium. Informasi pada label makanan tidak selalu lengkap, dan kebutuhan setiap pasien berbeda. Pasien juga perlu memantau aktivitas fisik sesuai kondisi dan arahan tenaga kesehatan.

## 3. Tujuan
- Memudahkan pencarian informasi produk makanan melalui pemindaian barcode.
- Menampilkan data kalium, fosfor, dan natrium apabila tersedia.
- Membandingkan data nutrisi dengan batas individual yang dimasukkan pengguna berdasarkan arahan tenaga kesehatan.
- Menandai bahan tambahan fosfat yang terdeteksi pada daftar komposisi.
- Mendukung pencatatan aktivitas fisik harian.

## 4. Pengguna dan Pemangku Kepentingan
- Pasien CKD: pengguna utama.
- Dokter spesialis ginjal dan ahli gizi: sumber arahan klinis dan validator konten/aturan.
- Admin: pengelolaan konten atau data aplikasi, jika fitur admin disetujui.
- Pengembang: membangun dan memelihara aplikasi.
- Open Food Facts: salah satu sumber data produk makanan.

## 5. Fitur Utama
### 5.1 Profil dan Batas Individual
Pengguna dapat mengisi profil dasar serta batas nutrisi yang diperoleh dari arahan tenaga kesehatan. Nilai batas harus memiliki satuan dan konteks yang jelas, misalnya per porsi atau per hari. Detail autentikasi dan pengelolaan profil masih TBD.

### 5.2 Pemindai Barcode
Aplikasi membaca barcode pada kemasan (misalnya EAN/UPC/GTIN) dan menggunakan kode tersebut untuk mencari produk pada sumber data.

### 5.3 Informasi dan Analisis Nutrisi
Menampilkan nama produk, ukuran porsi, serta kalium, fosfor, dan natrium jika tersedia. Sistem membandingkan nilai per porsi dengan batas yang sepadan. Jika data tidak tersedia, tampilkan “Data tidak tersedia”.

### 5.4 Penanda Bahan Tambahan Fosfat
Memeriksa teks komposisi untuk kata kunci bahan tambahan fosfat, misalnya disodium phosphate. Hasil harus disebut sebagai indikasi bahan tambahan yang terdeteksi, bukan jumlah fosfor aktual.

### 5.5 Riwayat Pemindaian
Menyimpan ringkasan pemindaian dan hasil analisis agar pengguna dapat melihat riwayat. Retensi, ekspor, dan sinkronisasi data masih TBD.

### 5.6 Aktivitas Fisik
Pengguna dapat mencatat jumlah langkah, jenis aktivitas, dan durasi. Target aktivitas harus dapat disesuaikan dan mengikuti arahan dokter. Aplikasi juga menampilkan saran umum dari pedoman resmi (KDIGO 2024, National Kidney Foundation, WHO 2020) yang disusun dari umur, status cuci darah, dan kebiasaan bergerak pengguna (keputusan pemilik, 2 Januari 2027). Aturan ini perlu ditinjau dokter sebelum dipakai pasien. Input manual menjadi baseline; integrasi sensor/perangkat wearable merupakan pengembangan lanjutan.

## 6. Batasan Produk
- NutriDial tidak mendiagnosis, meresepkan diet atau latihan, atau menentukan batas klinis secara otomatis. Rekomendasi aktivitas adalah saran umum, bukan resep.
- Hasil hanya sebaik kelengkapan dan ketepatan data produk serta batas yang dimasukkan.
- Tidak boleh menyatakan makanan “aman” secara absolut. Gunakan istilah seperti “belum melebihi batas yang dimasukkan” atau “melebihi batas yang dimasukkan”.
- Tidak boleh menyimpulkan jumlah fosfor dari keberadaan bahan tambahan pada daftar komposisi.

## 7. Kriteria Keberhasilan Awal
- Barcode dapat dibaca dan pencarian produk dilakukan.
- Data yang tersedia ditampilkan dengan satuan dan ukuran porsi.
- Data kosong ditampilkan secara eksplisit sebagai tidak tersedia.
- Perbandingan hanya dilakukan jika satuan dan basis porsi cocok.
- Pengguna dapat mencatat dan melihat aktivitas fisik.
- Semua hasil disertai penjelasan bahwa aplikasi bukan pengganti arahan klinis.

## 8. Hal yang Belum Diputuskan (TBD)
- Apakah aplikasi memerlukan login dan sinkronisasi cloud.
- Database lokal/cloud dan layanan backend final.
- Apakah pakar memiliki akun khusus di aplikasi atau hanya menjadi validator eksternal.
- Apakah admin dashboard termasuk ruang lingkup Android.
- Versi minimum Android dan target SDK.
- Sumber data tambahan untuk kalium/fosfor jika Open Food Facts tidak menyediakan nilainya.
