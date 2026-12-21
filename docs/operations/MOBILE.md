# oneQay mobile • Persiapan lintas akun dan perangkat

## MOB-01 · Pemetaan 18 Desember 2026 · kandidat

[Keputusan pilot](../adr/MOBILE_PILOT_2026-12-18.md) · [Rute desktop](../../apps/web/app/Providers/DesktopPosServiceProvider.php) · [Kontrol akses](../../apps/web/app/Delivery/Http/Pos/DesktopEnterpriseController.php).

| Kebutuhan | Referensi server yang ada | Keputusan untuk pilot |
| --- | --- | --- |
| Login, challenge dan logout | POST /api/pos/desktop/v3/login dan /logout pada prefix yang sama. Identitas kasir terkait perangkat dan scope. | Tetapkan registration, challenge TOTP, revoke dan expiry mobile tersendiri. Uji penolakan lintas outlet. |
| Katalog baca | GET /api/pos/desktop/v2/snapshot dengan bearer, kasir aktif dan izin sale completion. Scope server, harga integer, scale, stok dan foto opsional. Snapshot dapat menerbitkan lease. | Gunakan fixture baca lokal sampai tersedia endpoint read-only tanpa efek lease dan capability mobile. Jangan membuka sesi desktop dari mobile. |
| QR dan member | POST /api/pos/desktop/v3/menu-orders/{action} untuk lookup, quote, settle, cancel, member-lookup, member-register. | Online, konfirmasi eksplisit, cek izin dan feature flag. Uji timeout setelah commit dan retry dengan identitas operasi yang sama. |
| Shift, CASH, struk | POST /api/pos/desktop/v2/sync membawa operations dan bearer kasir. | Tunda write sampai kontrak device, idempotensi, lease, rekonsiliasi dan penyimpanan terenkripsi lolos pilot. |

Fixture sintetis untuk decoder katalog pada ponsel dan tablet

```json
{"id":"demo","name":"Kopi","currency":"IDR","scale":0,"price":15000,"stock":3,"tracks_stock":true,"category":"Minuman","barcode":"123"}
```

Ulangi dengan photo kosong, JPEG terbatas, data rusak dan tanpa jaringan. Pada 401 minta login ulang, 403 hentikan aksi, 422 perbaiki input, 429 tunggu dan tampilkan waktu coba ulang bila tersedia. Setelah timeout transaksi cek status server sebelum menerima pembayaran lagi. Status tersebut adalah skenario uji untuk desain mobile. Endpoint mobile belum tersedia.

## Satu aplikasi untuk seluruh peran

## MOB-ANDROID · 21 Desember 2026 · Tren Office v1

GET /pos/business/reports/sales-trend pada kontrak calon v1 menggunakan parameter from dan to inklusif, 7/30 hari WIB. Respons berisi version, scope dan report. Izin pos.reporting.sales-summary.view tetap diperiksa di server. [Kontrak](https://github.com/labzefry/oneQay/blob/2c5aafe441273e7aaab05fa5ef833e8bc7a25d95/docs/operations/MOBILE_BACKEND_CONTRACT.md).

[Android #30](https://github.com/labzefry/oneQay/actions/runs/50718203543) · [Backend #333](https://github.com/labzefry/oneQay/actions/runs/50718467285).

## MOB-ANDROID · 21 Desember 2026 · Negosiasi sesi v1

Kontrak calon v1 di [PR #1003](https://github.com/labzefry/oneQay/blob/a16f1468e718c1d0066bef172999b620859a1a58/docs/operations/MOBILE_BACKEND_CONTRACT.md). GET /business-login dengan Accept application/vnd.oneqay.mobile.v1+json dan HTTPS memeriksa kesiapan. POST tetap melalui otoritas sesi bisnis. GET /pos membatasi ruang pada menu yang tersedia dan izin aktif. Jangan memakai cookie browser. Respons ready tidak berarti pengguna masuk. Enrollment dan pengambilan laporan asli belum terhubung ke UI.

[Run Android #28](https://github.com/labzefry/oneQay/actions/runs/50656574198) · [Backend #1003](https://github.com/labzefry/oneQay/pull/1003). Hasil Android tidak membuktikan integrasi server.

## MOB-ANDROID · Office native · Kandidat pengujian

Acuan OperationsHub.vue dan SalesTrend.vue di apps/web/resources/js. Android menampilkan nominal aktif per hari dalam rentang inklusif WIB, metrik bruto, aktif, pengembalian dan jumlah transaksi. Periode dan mata uang terpisah. Gunakan profil Pemilik, Aruna · Kemang untuk IDR/USD. Sesi web, ekspor dan akses desktop tidak diberikan ke aplikasi. Lihat kontrak #1003 dan matriks di mob-android/README.md.

[Build dan bukti pengujian](https://github.com/labzefry/oneQay/actions/runs/50654356289).

## Riwayat · 2026-12-20 · MOB-ANDROID · Akses via browser sudah dihapus

Buka Masuk ke bisnis untuk /business-login atau Daftar bisnis untuk /register di https://oneqaydev.n07.my.id. Android memakai Custom Tabs atau browser yang tersedia. Tidak ada WebView, header autentikasi, callback atau pengalihan menuju simulasi. Cek koneksi hanya memeriksa kesehatan layanan dan tidak menentukan izin. Saat tanpa sesi, /pos/cashier, /pos/business/products dan /pos/business/reports mengarah ke login pada verifikasi dari browser. Pengujian tersebut tidak membuktikan akses setelah login.

[Run Android 20](https://github.com/labzefry/oneQay/actions/runs/50631436914) · [de011d5](https://github.com/labzefry/oneQay/commit/de011d5942fdb90dbe54a980a0cae2f9a6a07ed2)

## 2026-12-20 · MOB-ANDROID · Koneksi publik oneQayDev · Riwayat run 18

Klien Android memanggil GET /health/live lalu GET /health/ready pada https://oneqaydev.n07.my.id setelah pengguna memilih Akses web oneQayDev. Terima HTTP 200 JSON maksimal 8192 byte dengan service oneqay-web serta status ok lalu ready. Tolak pengalihan, respons rusak dan kunci duplikat. Browser eksternal menangani /business-login. Profil simulasi tetap terpisah dan tidak menggunakan sesi Windows. Tidak ada transaksi atau token native.

[Run Android 18](https://github.com/labzefry/oneQay/actions/runs/50614222043) · [2044194](https://github.com/labzefry/oneQay/commit/20441941a36e078e164adf81506c893d5be7f851)

## 2026-12-19 · MOB-ANDROID · Pilot

MOB-ANDROID · UI-01 · Ganti grafik melalui ikon garis atau batang. Pilih tanggal untuk memperbarui penjualan, perubahan harian dan jumlah produk. Periode 12–18 Desember 2026 dan angka produk adalah fixture. Gunakan filter Semua, Minuman dan Roti di kasir. Bitmap produk per scope diutamakan, ilustrasi hanya untuk katalog uji. Jangan simpulkan ketersediaan API atau dukungan PHOTO-01 dari ilustrasi ini.

Host Android sementara memakai id.oneqay.mobile.dev dan SDK minimum 26 untuk uji. [Build debug](https://github.com/labzefry/oneQay/actions/runs/50353317156) mencakup dua tes instrumentasi. ADR-008 dan koordinasi fondasi lintas platform tetap berlaku. Gunakan data sintetis sampai kontrak mobile disepakati. OTP opt-in untuk profil uji, tantangan server tetap wajib jika diminta. Foto terkait #1001. [Catatan dan tes](mob-android/README.md)

Keputusan pemilik pada 6 Desember 2026 menggantikan rancangan dua aplikasi. Tujuannya menyederhanakan pengembangan, pengujian dan distribusi awal. Satu instalasi dan satu identitas produk per platform mencakup Office dan Operasional. Pilih prompt sesuai perangkat.

| Target | Prompt | Bukti khusus |
| --- | --- | --- |
| Android | [MOB-ANDROID](CODEX_ANDROID.md) | Ponsel dan tablet |
| iOS dan iPadOS | [MOB-IOS](CODEX_IOS.md) | iPhone dan iPad |
| Huawei | [MOB-HUAWEI](CODEX_HUAWEI.md) | Bedakan APK tanpa GMS dan HarmonyOS NEXT |

Office mencakup dashboard, laporan, pengelolaan cabang, tim, katalog dan persetujuan. Operasional mencakup penjualan, layanan, dapur dan gudang. Petakan tugas ke izin server. Super admin platform di luar lingkup ini. Kelola modul secara mandiri dengan kontrak bersama untuk identitas, katalog, sinkronisasi dan desain. Evaluasi pemisahan produk kelak melalui ADR yang membahas kebutuhan pengguna, biaya, migrasi data lokal dan kompatibilitas. Saat ini tidak ada distribusi terpisah per ruang kerja.

### Uji integrasi wajib

- Buka langsung satu ruang jika hanya satu yang diizinkan. Pengguna dengan dua izin dapat beralih dalam satu sesi. Tolak akses tanpa izin termasuk melalui tombol kembali, tautan, notifikasi, API atau sesi yang dicabut.
- Ubah foto dan harga di Office. Pastikan POS menerima revisi setelah sinkronisasi, menu publik mengikuti publikasi dan transaksi lampau tetap utuh.
- Uji perpindahan ruang di tengah keranjang, shift aktif, pembayaran belum pasti dan reconnect. Pastikan transaksi tetap terikat pengguna dan outlet asal, tidak terjadi penagihan ganda dan satu transaksi tercatat satu kali di laporan.
- Uji logout pada perangkat bersama, isolasi cache dan upgrade dengan antrean tertunda. Catat satu versi aplikasi, versi API dan hasil per peran di [matriks perangkat](DEVICE_MATRIX.md).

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
