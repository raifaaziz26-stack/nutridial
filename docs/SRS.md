# Software Requirements Specification (SRS)

## 1. Ruang Lingkup
Spesifikasi kebutuhan perangkat lunak NutriDial untuk Android. Persyaratan berikut adalah baseline awal dan perlu dikonfirmasi sebelum implementasi.

## 2. Kebutuhan Fungsional
- FR-01: Sistem menyediakan halaman beranda dan navigasi utama.
- FR-02: Sistem menyediakan profil pengguna.
- FR-03: Pengguna dapat memasukkan/mengubah batas nutrisi berdasarkan arahan tenaga kesehatan.
- FR-04: Sistem dapat membaca barcode produk makanan.
- FR-05: Sistem dapat mencari produk berdasarkan barcode ke Open Food Facts.
- FR-06: Sistem menampilkan data produk dan nutrisi yang tersedia beserta satuan dan ukuran porsi.
- FR-07: Sistem membandingkan nilai nutrisi dengan batas pengguna hanya jika basis perbandingannya sesuai.
- FR-08: Sistem menampilkan status “Melebihi batas”, “Belum melebihi batas”, atau “Data tidak tersedia”.
- FR-09: Sistem dapat menandai kata kunci bahan tambahan fosfat pada komposisi.
- FR-10: Sistem menyimpan riwayat pemindaian.
- FR-11: Pengguna dapat mencatat jenis dan durasi aktivitas fisik serta jumlah langkah.
- FR-12: Sistem menampilkan riwayat aktivitas.
- FR-13: Sistem menampilkan disclaimer bahwa hasil bukan diagnosis atau pengganti tenaga kesehatan.
- FR-14: Pengguna dapat mencatat arahan aktivitas dari dokternya, dan arahan itu tampil sebelum rekomendasi aplikasi.
- FR-15: Sistem menampilkan rekomendasi aktivitas umum dari pedoman resmi setelah data profil yang diperlukan lengkap.
- FR-16: Pengguna dapat menyalakan pengingat aktivitas harian.

## 3. Kebutuhan Nonfungsional
- NFR-01: Antarmuka mudah dipahami dan menggunakan Bahasa Indonesia.
- NFR-02: Aplikasi menangani koneksi internet gagal dan data produk tidak ditemukan.
- NFR-03: Aplikasi tidak menampilkan data nutrisi yang tidak diketahui sebagai nol.
- NFR-04: Data pribadi dan catatan pengguna harus dilindungi.
- NFR-05: Validasi input wajib dilakukan untuk angka, satuan, dan tanggal.
- NFR-06: Status hasil analisis harus memiliki penjelasan yang mudah dimengerti.
- NFR-07: Aplikasi harus dapat digunakan pada perangkat Android yang memenuhi versi minimum yang kelak ditentukan.

## 4. Validasi dan Aturan
- Nilai nutrisi harus memiliki unit.
- Batas dan nilai produk harus menggunakan basis yang sama (misalnya keduanya per porsi).
- Jangan membandingkan angka jika unit atau basis porsinya tidak cocok.
- Nilai null/tidak tersedia tidak boleh diperlakukan sebagai 0.
- Simpan tanggal pembaruan data produk jika tersedia.
- Aktivitas fisik tidak menghasilkan penilaian medis, skor, atau resep latihan.
- Rekomendasi aktivitas (keputusan pemilik, 2 Januari 2027) hanya berisi saran umum dari pedoman resmi yang sumbernya ditampilkan, disertai pesan bahwa aturannya belum ditinjau dokter. Jika dokter melarang atau membatasi aktivitas, atau pengguna berusia di bawah 18 tahun, rekomendasi tidak ditampilkan.
- Stadium ginjal dan batas nutrisi wajib diisi sebelum rekomendasi tampil, tetapi tidak mengubah isinya karena pedoman yang dipakai tidak mengaitkannya dengan aktivitas.

## 5. Kriteria Penerimaan Contoh
Given nilai natrium produk 700 mg per porsi dan batas pengguna 500 mg per porsi, when analisis dijalankan, then aplikasi menampilkan “Melebihi batas yang dimasukkan” dan selisih 200 mg.
