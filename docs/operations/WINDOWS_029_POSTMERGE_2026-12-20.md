# POS Windows 0.2.9 setelah merge | 20 Desember 2026 WIB

Lab | zefry. Lanjutan [catatan kandidat](WINDOWS_029_2026-12-20.md). [PR #1004](https://github.com/labzefry/oneQay/pull/1004) pada 0f6f0512 lulus 113 pemeriksaan termasuk empat replay cPanel. Satu publikasi khusus main dilewati di PR. Izin arsip khusus PR telah dicabut. Squash fc6b9199687ba77d0acc5e542601e9f47cfe78c6 memiliki tree yang sama dengan head PR.

## Server dan aplikasi

[Sertifikasi](https://github.com/labzefry/oneQay/actions/runs/50601559051) lulus. Setelah backup, oneQayDev aktif pukul 15.45 dan worker tunggal terverifikasi pukul 15.48. Tidak ada migrasi, perubahan kredensial atau pergantian staging. Aset publik cocok dan GET /api/pos/desktop/v3/capabilities mengembalikan source fc6b9199 serta persistent_native_session=true dari mesin operator.

## Pemeriksaan setelah merge

[Regresi Sprint253](https://github.com/labzefry/oneQay/actions/runs/50601551685) gagal pada push. Validasi khusus PR memerlukan payload pull_request yang tidak tersedia setelah squash. Pemindai menganggap 12 langkah lama Sprint35–39 sebagai penguncian baru. Riwayat run tersebut tetap gagal karena memakai skrip lama.

Skrip memeriksa parent dan tree squash, lalu membandingkan langkah lengkap dengan isi Git sebelum merge. Hanya langkah identik dalam lima workflow historis yang dikenali. Pemindaian status operasional tetap berlaku. Penerus langsung memutar ulang objek Git rilis terpisah dari perubahan baru. Uji lokal blok Python mereproduksi 12 temuan tanpa pembandingan, meluluskan lima workflow dengan pembandingan dan menolak mutasi pada perintah git diff. Periksa log Sprint253 penerus untuk SPRINT253_WINDOWS_029_REPLAY workflows=5 dan hasil akhir SUCCESSOR_COMPATIBILITY_OK.

## Distribusi Windows

Percobaan keempat pukul 16.52 kembali menerima halaman challenge saat memeriksa API. Build dan tes Rust selesai sebelumnya. Kanal stabil masih 0.2.8 saat kegagalan.

## Tindak lanjut [PR #1005](https://github.com/labzefry/oneQay/pull/1005)

Pada 4f376601, Sprint253 lulus. Dari 102 pemeriksaan, 91 lulus, empat dilewati dan tujuh gagal. Sprint35–37 menolak jalur CI dan catatan baru. Empat tes cPanel tidak menemukan artefak lama. Validasi penerus mengunci base, head PR, branch, daftar file dan hash sepuluh file CI. Sprint35–39 memakai validasi tersebut untuk memisahkan perubahan CI dari uji aplikasi. Paket cPanel harus diuji ulang dengan byte arsip terkunci setelah validasi dan izin sementara. Jangan simpan kunci di repo atau log. Perbaikan Sprint253 membandingkan perubahan penerus dengan langkah lengkap dari fc6b9199, terpisah dari replay squash.

## Panduan pembaruan

[GitHub Actions](https://github.com/labzefry/oneQay/actions/runs/50601551886) menerima Managed Challenge pada 15.31, 15.55 dan 16.03. Ketiga Ray ID cocok dengan Bot Fight Mode di Cloudflare Security Events saat runner meminta kapabilitas API. [Bot Fight Mode](https://developers.cloudflare.com/bots/get-started/bot-fight-mode/) tidak mendukung pengecualian WAF per jalur. Pemeriksaan SHA server, sesi persisten, tanda tangan updater dan hash tetap wajib.

Untuk kasir 0.2.8, selesaikan transaksi dan sinkronkan dahulu. Setelah kanal stabil menunjukkan 0.2.9, buka **Pembaruan → Periksa pembaruan → Pasang versi 0.2.9**. Buka kembali aplikasi dan periksa versi, sesi dan antrean. Jika verifikasi gagal, pertahankan versi terpasang dan laporkan tahap kegagalan. Jangan hapus data lokal. Uji instalasi di kasir dan cetak termal USB, LAN dan Bluetooth fisik masih terbuka. Pilot mobile offline terpisah di 7a92daed.
