# oneQay mobile • Persiapan lintas akun dan perangkat

## Dua aplikasi per platform

Pilih satu prompt per chat. Enam prompt berikut menggantikan tiga prompt lama.

| Platform | Pemilik dan tim kantor | Petugas outlet |
| --- | --- | --- |
| Android | [Office](CODEX_ANDROID_OFFICE.md) | [Operasional](CODEX_ANDROID_OPS.md) |
| iOS dan iPadOS | [Office](CODEX_IOS_OFFICE.md) | [Operasional](CODEX_IOS_OPS.md) |
| Huawei | [Office](CODEX_HUAWEI_OFFICE.md) | [Operasional](CODEX_HUAWEI_OPS.md) |

**oneQay Office** berfokus pada pengelolaan bisnis, laporan, cabang, katalog, foto, harga, tim dan persetujuan sesuai izin. **oneQay Operasional** berfokus pada pekerjaan per outlet. Kasir, pramusaji, dapur, gudang dan supervisor hanya mendapat tugas yang diizinkan. Pemetaan peran ini usulan awal untuk dicocokkan dengan kebijakan server. Super admin platform di luar kedua aplikasi.

Keduanya harus bisa dipasang bersamaan dan diperbarui terpisah. Tetapkan identitas paket, navigasi, ikon, audience token, sesi, penyimpanan, izin perangkat, deep link, notifikasi dan kanal rilis sendiri. Orang yang merangkap dua peran masuk ke masing-masing aplikasi sesuai izin. Jangan menukar sesi atau mengandalkan nama paket sebagai otorisasi. Gunakan satu sumber data bisnis dan kontrak API berversi. Komponen UI, model dan adapter yang aman boleh dipakai bersama.

### Uji integrasi wajib

- Office mengganti foto dan harga produk uji. Pastikan kasir memperoleh revisi benar setelah sinkronisasi, menu publik mengikuti aturan publikasi dan transaksi lampau tetap utuh.
- Operasional menyelesaikan satu transaksi sandbox. Setelah reconnect, pastikan transaksi dihitung satu kali pada laporan Office dengan periode dan outlet yang sama.
- Uji penolakan token silang, deep link salah, outlet di luar izin, pencabutan akses dan cache setelah logout. Uji upgrade satu aplikasi tanpa mengubah sesi atau antrean aplikasi lain. Ikuti kebijakan pencabutan global jika berlaku.
- Catat pasangan versi Office, Operasional dan backend di [matriks perangkat](DEVICE_MATRIX.md). Pisahkan bukti di ponsel dan tablet serta setiap jalur Huawei.

## Baseline

Status 6 Desember 2026 • Perencanaan MOB-01. Pada baseline [PR #999](https://github.com/labzefry/oneQay/pull/999) folder apps berisi web dan pos-desktop. Belum ada build mobile native yang dinyatakan siap. [Status proyek](PROJECT_STATUS.md) · [Brief UI dan foto](../design/ENTERPRISE_UI_MENU_PHOTOS.md) · [Standar perubahan](DEVELOPMENT_CONTINUITY.md).

## Sebelum memilih framework

- Catat dalam ADR perangkat pilot, OS minimum, kebutuhan offline, periferal, biaya pemeliharaan, aksesibilitas, lisensi dependensi dan kemampuan tim. Bandingkan pendekatan native dan lintas platform melalui percobaan filter laporan di Office serta alur Operasional dari scan → katalog bergambar → keranjang → pulihkan setelah aplikasi dihentikan. Jangan memutuskan stack dari kemiripan tampilan.
- Siapkan identitas aplikasi per environment, akun organisasi, runner, perangkat nyata, sandbox API, tenant uji sintetis, pemegang kunci, rotasi dan pemulihan. Di Git simpan nama referensi secret dan tanggung jawab saja.
- Konfirmasi persyaratan distribusi terbaru sebelum rilis. Catat versi toolchain, lockfile, perintah build/test bersih dan jalur artefak untuk setiap target.

| Target | Persiapan khusus | Bukti pilot |
| --- | --- | --- |
| Android ponsel dan tablet | Android SDK, JDK/Gradle yang kompatibel jika memakai build Android, ID paket, signing, jalur uji internal Play. Pisahkan layanan yang bergantung GMS. | Uji kamera, izin ditolak, rotasi, split-screen, pemulihan proses, printer dan upgrade data lokal. |
| Huawei ponsel dan tablet | Inventaris model/OS. Bedakan perangkat yang dapat menjalankan APK tanpa GMS dari HarmonyOS NEXT. Validasi kebutuhan klien terpisah, toolchain, AppGallery Connect, signing dan adapter HMS. Jangan asumsikan APK kompatibel dengan semua model. | Uji perangkat tanpa Google, fallback scan/notifikasi, instalasi dan sinkronisasi. Catat model yang belum didukung secara eksplisit. |
| iPhone | Siapkan macOS, Xcode, Apple Developer, bundle ID, provisioning, signing, TestFlight dan deklarasi privasi. | Uji safe area, Dynamic Type, VoiceOver, kamera, background/resume dan upgrade. |
| iPad | Rencanakan dukungan iPadOS, orientasi, ukuran jendela dan akses keyboard/pointer. | Uji dua panel, multitasking, fokus, kasir dengan scanner serta printer sasaran. |

## Kontrak bersama

1. Petakan [API](../../API_SPEC.md), [keamanan](../../SECURITY.md) dan [arsitektur](../../ARCHITECTURE.md) ke operasi aktual. Catat rute, metode, versi, izin, capability, payload sintetis, kode error, kompatibilitas dan kontrak yang belum tersedia. Gunakan API backend, tanpa akses DB langsung. Jangan menyalin aturan bisnis dari UI.
2. Verifikasi login, challenge TOTP saat aktif, pemilihan tenant/outlet, role, registrasi perangkat, kedaluwarsa, lock, pencabutan dan logout. Simpan kredensial dengan fasilitas aman OS. Isolasi database lokal dan cache foto. Jangan memakai sesi Windows sebagai izin mobile.
3. Untuk Office mulai dari dashboard dan laporan per outlet sesuai izin. Untuk Operasional mulai read-only dengan katalog, kategori, harga atomik, skala mata uang, stok dan PHOTO-01. Ponsel memakai alur bertahap dengan total tetap terlihat. Tablet menampilkan produk dan keranjang berdampingan jika cukup ruang. Jaga isi saat rotasi. Terapkan UI-01, pembaca layar dan ukuran teks sistem.
4. Khusus Operasional, tambah shift, QR/member, CASH, struk dan penutupan sesuai izin. Server memvalidasi ulang harga, stok dan hak akses. Uji duplikasi, konflik, timeout setelah commit dan rekonsiliasi. Jangan mengulang pembayaran otomatis saat hasil belum diketahui.
5. Khusus Operasional, aktifkan transaksi offline hanya setelah kontrak otorisasi terbatas dan sinkronisasi diuji. Simpan ID operasi stabil, antrean persisten terisolasi, status pending/ditolak/selesai dan rekonsiliasi setelah reconnect. Uji restart, lease habis, pencabutan akses dan satu transaksi tetap satu struk.
6. Pisahkan kamera, barcode, printer, notifikasi dan deep link per kemampuan perangkat. Tetap sediakan input manual dan refresh saat layanan opsional gagal. Jangan sertakan data sensitif di notifikasi. TV memakai proyeksi antrean yang diizinkan tanpa detail pelanggan.

## Serah terima tiap versi

Gunakan [matriks perangkat](DEVICE_MATRIX.md). Rekam owner, PR, SHA backend dan klien, versi minimum API, model/OS, kanal, build, hasil tes dan blocker. Uji instalasi baru, upgrade dengan antrean tersisa, migrasi lokal, kompatibilitas server lama/baru dan pemulihan. Susun rollout terbatas, kriteria penghentian, cara menonaktifkan fitur dan versi pemulihan yang tetap membaca data lokal. Bedakan emulator, perangkat fisik, paket bertanda tangan, distribusi dan penerimaan bisnis. Publikasi memerlukan gate rilis tersendiri.
