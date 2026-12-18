# oneQay • Antarmuka enterprise dan foto produk

Brief 6 Desember 2026, menunggu implementasi. [Status](../operations/PROJECT_STATUS.md) · [Aturan UI](../../UI_GUIDELINE.md) · [Integrasi mobile](../operations/MOBILE.md). Prioritas Web dan Windows. Gunakan komponen serta identitas oneQay. Referensi POS hanya untuk membandingkan alur. Daftar 156 menu prototipe belum membuktikan dukungan produk.

## UI-01 • Keterbacaan dan navigasi

1. Inventarisasi rute, aksi, izin dan tema aktual. Mulai di kasir web dan Windows, lanjutkan menu pelanggan, pemilik, supervisor, petugas dan control plane. Petakan setiap fitur ke rute dan tes atau backlog. Jangan tampilkan kontrol palsu atau membuka izin baru.
2. Tetapkan pasangan token latar, teks, ikon, batas dan fokus untuk permukaan utama, sekunder, aksi utama, bahaya dan status. Satukan definisi atau uji kesetaraan di kedua build. Larang perubahan warna latar tanpa pasangan teks yang teruji. Pertahankan bahasa ID/EN, format mata uang, navigasi keyboard, fokus modal dan pengurangan gerakan.
3. Dashboard menyajikan konteks bisnis/outlet dan periode, ringkasan, anomali dan tindakan sesuai peran. Pisahkan kontrol platform dari data toko. Di kasir pertahankan pencarian/barcode, kategori, grid, keranjang, total dan bayar dalam jangkauan. Pada layar sempit buka keranjang tanpa kehilangan pilihan atau fokus pencarian.
4. Standar proyek mengikuti [WCAG 2.2](https://www.w3.org/TR/WCAG22/). Target minimum 4,5:1 untuk teks biasa, 3:1 untuk teks besar (24 px atau 18,67 px tebal), ikon fungsional, indikator fokus dan batas kontrol yang diperlukan. Terapkan juga target teks biasa pada placeholder dan tombol nonaktif sebagai standar internal. Gunakan label atau ikon selain warna. Tempatkan harga/nama pada panel solid terpisah dari foto.
5. Uji warna akhir setelah opacity, overlay, gradien dan pewarisan CSS. Ukur kondisi normal, hover, pressed, selected, focus-visible, disabled, loading, error, sukses, offline dan tema yang didukung. Cakup tautan, input/autofill, badge, toast, dialog, tabel, sidebar dan tombol bayar. Gagalkan tes regresi pada rasio kurang. Untuk gambar atau efek kompleks verifikasi manual titik terburuk.

Bukti per kasus mencakup build, layar, komponen, keadaan, warna efektif, rasio aktual/target, hasil dan tangkapan layar tersanitasi. Uji keyboard, zoom 200%, 360 px, 768 px, kasir 1366×768 dan Windows 125%/150%. Pastikan nominal dan aksi tetap terlihat, teks panjang tidak memotong harga, fokus tidak tertutup.

## PHOTO-01 • Satu foto produk untuk seluruh kanal

Pada baseline PR #999, [reader](../../apps/web/app/Infrastructure/Business/LaravelMenuBookReader.php) mengembalikan `cover_url` terpisah dari data item. [Media](../../apps/web/app/Infrastructure/Business/LaravelMenuBookMedia.php) dan [editor](../../apps/web/resources/js/pages/Business/MenuBook.vue) menjadi titik pemeriksaan. Jangan memakai sampul sebagai foto semua produk. Periksa dahulu penyimpanan foto katalog dan relasi produk yang tersedia.

| Tahap | Pekerjaan dan bukti penerimaan |
| --- | --- |
| Sumber | Pemilik berizin memilih, mengganti atau menghapus foto sekali pada produk. Pakai identitas produk stabil dalam lingkup tenant, organisasi dan outlet. Validasi konten, ukuran, dimensi, buang metadata, hasilkan thumbnail terbatasi dan tolak file tak valid. |
| Kontrak | Usulan field opsional nullable `photo` berisi identitas media, revisi, referensi thumbnail dan dimensi. Putuskan bentuk final di API_SPEC dan uji payload lama, kosong, baru. Jangan bocorkan path, token atau media privat. Pisahkan pratinjau dari publikasi dan verifikasi izin setiap pembacaan. |
| Menu | [Menu publik/QR](../../apps/web/resources/js/pages/Website/PublicMenuBook.vue) menampilkan foto otomatis untuk item terbit sesuai snapshot. Perubahan draft tidak terlihat publik. Verifikasi pencabutan akses termasuk URL lama. |
| POS | [Web](../../apps/web/resources/js/pages/Pos/Cashier.vue) dan [Windows](../../apps/pos-desktop/src/App.vue) memakai referensi yang sama di pilihan, hasil pencarian dan keranjang setelah sinkronisasi. Periksa [tipe](../../apps/pos-desktop/src/types.ts), DTO Rust, penyimpanan lokal dan aturan akses jaringan Tauri. |
| Performa | Reservasi rasio gambar, muat bertahap, batasi konkurensi dan cache. Gunakan alt kosong bila nama sudah bersebelahan. Tanpa foto, gagal, lambat, kedaluwarsa atau offline tanpa cache, tampilkan placeholder stabil dan nama, harga, stok serta aksi tetap tersedia sesuai izin. Jangan menunggu gambar saat scan atau bayar. |
| Offline | Kunci cache mencakup scope, produk dan revisi. Hanya tampilkan cache dalam sesi sah. Buang versi usang saat sinkron, tangani penghapusan, logout dan pergantian akun. Jangan simpan URL bertoken dalam log. |

Uji dua tenant dengan ID produk sama, dua outlet, draft/terbit, unggah → ganti → hapus, 403/404, koneksi putus lalu pulih dan klien Windows 0.2.8. Pastikan harga, stok, QR, member dan jumlah transaksi tidak berubah oleh kegagalan media. Rilis kontrak kompatibel dahulu, kemudian klien. Siapkan rollback tampilan ke kartu teks tanpa menghapus foto, transaksi atau antrean.
