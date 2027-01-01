# Testing Plan

## 1. Unit Tests
- Perbandingan nilai nutrisi dengan batas.
- Perbedaan unit dan basis porsi.
- Penanganan nilai null.
- Deteksi kata kunci bahan tambahan fosfat.
- Mapper DTO ke domain.
- Validasi input batas nutrisi dan aktivitas.

## 2. Integration Tests
- Repository dengan respons API sukses.
- Produk tidak ditemukan.
- Koneksi gagal/timeout.
- Respons API tanpa data kalium/fosfor/natrium.
- Penyimpanan dan pembacaan riwayat lokal jika Room dipakai.

## 3. UI Tests
- Izin kamera diterima/ditolak.
- Pemindaian barcode berhasil/gagal.
- Tampilan loading, error, empty, dan hasil.
- Input batas nutrisi.
- Pencatatan aktivitas.
- Navigasi antarhalaman.

## 4. Kasus Uji SPK
- Nilai di atas batas.
- Nilai sama dengan batas.
- Nilai di bawah batas.
- Data nutrisi tidak tersedia.
- Batas pengguna belum diatur.
- Unit atau basis porsi tidak cocok.

## 5. Acceptance
Setiap fitur harus memenuhi kriteria pada SRS dan tidak menampilkan data yang tidak tersedia sebagai nol.
