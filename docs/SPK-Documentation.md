# SPK Documentation

## 1. Metode
Baseline metode adalah Rule-Based Decision Support (SPK berbasis aturan/perbandingan), bukan SAW atau metode pembobotan multi-kriteria.

## 2. Input
- Nilai kalium, fosfor, dan natrium dari data produk.
- Ukuran porsi dan satuan.
- Batas nutrisi individual pengguna yang dimasukkan berdasarkan arahan tenaga kesehatan.

## 3. Proses
Untuk setiap nutrisi secara terpisah:
1. Pastikan nilai produk tersedia.
2. Pastikan unit dan basis porsi cocok.
3. Bandingkan nilai produk dengan batas pengguna.
4. Tentukan status.

## 4. Aturan
- Jika nilai produk > batas: “Melebihi batas yang dimasukkan”.
- Jika nilai produk <= batas: “Belum melebihi batas yang dimasukkan”.
- Jika data produk atau batas tidak tersedia: “Data tidak tersedia” atau “Batas belum diatur”.
- Jika unit/basis tidak cocok: jangan bandingkan; minta data yang sesuai atau tampilkan status tidak dapat dianalisis.

## 5. Contoh Simulasi
Natrium produk: 700 mg per porsi.
Batas pengguna: 500 mg per porsi.
Hasil: melebihi batas yang dimasukkan sebesar 200 mg.

Angka ini hanya simulasi, bukan rekomendasi batas klinis.

## 6. Peran Pakar
Dokter spesialis ginjal dan ahli gizi dapat menjadi sumber pengetahuan serta validator konten/aturan. Belum diputuskan apakah pakar akan memiliki akun khusus dalam aplikasi. Batas individual pasien harus mengikuti arahan tenaga kesehatan yang menangani pasien tersebut.

## 7. Batasan
- Jangan menyebut hasil sebagai diagnosis.
- Jangan menyatakan makanan aman secara absolut.
- Deteksi kata kunci fosfat hanya indikasi bahan tambahan, bukan pengukuran jumlah fosfor.
- Jangan menghasilkan skor gabungan atau peringkat makanan sebelum ada persetujuan metode dan validasi.
