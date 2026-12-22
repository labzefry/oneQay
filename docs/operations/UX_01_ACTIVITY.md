# UX-01 | Umpan balik proses | 22 Desember 2026 WIB

Baseline main 495eb78cce7e5bdb4feae3f4990bde4a70e8a508. Branch fix/web-activity-feedback. Belum dirilis.

## Keluhan registrasi manual

Sesudah klik Daftar gratis pengguna tidak mendapat pemberitahuan yang mudah terlihat. Sebelumnya status hanya terlihat pada tombol dan hasil di dalam kartu, termasuk pesan gagal di atas formulir. Pembersihan status sibuk berjalan sesudah reset widget sehingga pengecualian widget berpotensi menahan tombol. Penyebab pasti keluhan di server belum direproduksi.

Registrasi dan kirim ulang sekarang langsung memberi pesan, mencegah klik ganda, menunggu isi respons dan hanya mengonfirmasi sukses untuk status received. Pada 25 detik permintaan dibatalkan di browser, masukan dipertahankan dan pengguna diarahkan memeriksa email. Server mungkin sudah menerima permintaan. Tidak ada percobaan tulis otomatis. Status sibuk dilepas sebelum reset widget. Fokus pindah ke petunjuk verifikasi saat berhasil. Referensi galat tetap pada formulir.

## Cakupan

Komponen packages/ui-theme/ActivityToast.vue dan activity.ts menampilkan satu kartu dengan animasi, pesan ID/EN, tombol tutup tanpa membatalkan operasi, dukungan pengurangan gerak dan pengecualian cetak. Tanpa persentase buatan. Operasi biasa mendapat jeda 280 ms dan pengingat setelah 6,5 detik.

Web dan POS web memantau fetch satu origin sampai respons tersedia, Axios standar dan navigasi Inertia utama. Hasil akhir di luar registrasi mengikuti modul masing-masing. Pencarian opsi, pemeriksaan subdomain dan polling laporan email mempertahankan indikator lokal. POS desktop menggunakan pembungkus invoke untuk perintah pengguna termasuk pembayaran, sif dan printer. Pemeriksaan latar rutin tidak memunculkan popup. Operasi lokal tanpa jalur ini perlu integrasi tersendiri.

## Validasi

- apps/web menjalankan npm run type-check, npm run build, npm run check:ui-palette dan npm run test:ui-feedback. Lulus dengan 7 tes lama dan 32 stylesheet. Peringatan Vite untuk impor QR ganda dan ukuran bundel masih ada.
- node --test scripts/activity.test.mjs lulus 2 tes tambahan untuk operasi paralel, penundaan, penutupan, timeout, klik ganda, email duplikat, pengiriman ulang dan sukses.
- Browser lokal dengan build Web, data sintetis dan respons simulasi 8,5 detik diuji dua kali. Tombol Mengirim dinonaktifkan, animasi dan pengingat terlihat lalu muncul konfirmasi dan panel Periksa email Anda. Tidak ada pengiriman email nyata.
- apps/pos-desktop npm run build lulus. Belum menguji WebView2, perangkat cetak fisik atau installer. Tidak mengubah versi distribusi 0.2.9.
- Berikutnya uji oneqaydev dengan Turnstile, email baru, respons gagal dan perangkat sentuh setelah izin rilis. Belum ada perubahan database, OAuth, worker atau server. Pantau CI pada PR.

Lab | zefry

## UX-01.1 | Tindak lanjut CI #1010

Revisi awal mencatat 28 pemeriksaan gagal. Audit Composer melaporkan GHSA-3jp3-hwvj-8g9p. Pembaruan dibatasi pada league/commonmark 2.10.15 ke 2.11.1. Setelah koneksi Composer gagal dan cache lama tidak memuat versi itu, metadata Packagist disinkronkan ke cache sementara. Audit daring composer audit --locked --abandoned=report --format=plain lulus. Empat paket cPanel memerlukan arsip privat tersendiri.

Tambahkan indikator untuk navigasi dokumen pada browser dengan Navigation API, hentikan pada pembatalan, pagehide atau pageshow, dan cakup kunjungan Inertia asinkron selain prefetch. Tambah pesan untuk stok, pengaturan, email dan MFA. Tes activity.test.mjs sekarang 3/3, termasuk adaptor fetch, Axios, navigasi, dan perintah POS dengan respons simulasi. CI integrated-business-management menjalankan tes tambahan. Cakupan simulasi tidak membuktikan setiap kombinasi hak akses atau perangkat fisik.

PR #1010 pada c4a6a56d menemui batas jalur regresi historis. Perbarui pemilih PR #1009 yang sudah digabung menjadi #1010, bandingkan langkah lengkap dengan main dan kunci perubahan, pohon aplikasi, dependensi dan migrasi. Izin arsip #1009 tidak digunakan kembali. Catat hasil akhir pada PR.
