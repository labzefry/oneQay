## WIN-0210 | 23 Desember 2026 WIB | Kandidat Windows x64

Popup UX-01 dan pembaruan dari 0.2.9. Periksa [catatan rilis](WINDOWS_0210_2026-12-23.md) dan bukti publikasi pada PR sebelum distribusi.

## WIN-029 | 20 Desember 2026 WIB | Kandidat

Web production-test dan worker 3b97ca4e terverifikasi. PR #1001 sudah digabung. Windows x64 0.2.9 menyelaraskan versi npm, Tauri dan Cargo untuk perubahan PRINT-01.1. Periksa rilis dan latest.json sebelum distribusi. Pilot printer fisik masih terbuka.

## PRINT-01.1 | PR #1001 | Unreleased

CI bb9a8e06 lulus empat arsip cPanel, gagal M7.4 dan M7.5 karena nama adaptor, serta Sprint202 karena jalur cetak ulang sistem hilang. Gunakan LaravelCashierPrintRoutes, normalkan separator direktori Windows di pemeriksaan arsitektur dan pulihkan cetak ulang struk sistem tanpa port kasir. M7.4, Sprint202 dan SQLite 454 lulus lokal. Lihat Actions untuk hasil head perbaikan. Belum deploy.

## PRINT-01 | 19 Desember 2026 WIB | Unreleased | #1001

Kandidat untuk oneqaydev.n07.my.id. Verifikasi head dan hasil Actions #1001 sebelum deploy. [Jurnal](PRINT_2026-12-19.md).

## QA-03 | 19 Desember 2026 WIB | Unreleased | #1001

PR #1001 setelah 2c02609d. Uji WebView2, spooler virtual dan matriks peran selesai lokal. [Bukti](WINDOWS_QA_2026-12-19.md).

## 19 Desember 2026 WIB | UI-02 | Unreleased | #1001

PR #1001, UI-02 sesudah 238ca6bc. Pengujian lokal lulus. Status GitHub Checks mengikuti head PR. [Catatan](WORKSPACE_2026-12-19.md).

## 2026-12-19 WIB | UI-01 / PHOTO-01 | Unreleased | #1001

Draft #1001 di atas #1000. Uji lokal lulus, CI dalam perbaikan. Lihat REGISTER_2026-12-18.md.

# Status dan progres oneQay

## 18 Desember 2026 WIB · Unreleased

[UI-01, PHOTO-01 dan MOB-01](REGISTER_2026-12-18.md) dalam pengembangan dari #998. Build antarmuka web dan Windows serta simulasi Chrome lulus. Validasi native Windows, MySQL dan pilot tersisa. Bukti hosting terakhir mengacu pada serah terima 5 Desember di bawah.

Gunakan [prompt oneQay Mobile](MOBILE.md) sesuai platform. Office dan Operasional berada dalam satu aplikasi dengan akses sesuai izin.

## Checkpoint 6 Desember 2026 WIB

[PR #999](https://github.com/labzefry/oneQay/pull/999) menyatu ke main di `cd9946e657e5619b10aa5c620019d12216ba6e6c`. Serah terima operator mencatat deploy oneQayDev 5 Desember 15.34 WIB, API dan worker aktif, tanpa DDL tambahan. Pemilik mengonfirmasi satu email uji masuk inbox. Ini bukti bertanggal, tanpa pemeriksaan host ulang pada 6 Desember. Penerimaan seluruh alur pendaftaran dan TOTP tetap perlu diuji terpisah. Windows 0.2.8 terbit, pilot kasir fisik belum terkonfirmasi.

## MOB-ANDROID · 21 Desember 2026 · Tren Office v1

Perubahan tren pada #1003 menggunakan BusinessReports::trend yang sama dengan web. #1002 belum menampilkan laporan akun dari klien tersebut. oneqaydev.n07.my.id tercatat sebagai production-test. Tidak ada aktivasi atau migrasi data produksi.

[Android #30](https://github.com/labzefry/oneQay/actions/runs/50718203543) · [Backend #333](https://github.com/labzefry/oneQay/actions/runs/50718467285).

## MOB-ANDROID · 21 Desember 2026 · Negosiasi sesi v1

Sinkron dengan main 0e8620a4984dd6e241791b9609595c52eb91bf03 pada awal revisi. PR #1003 memuat konfigurasi mobile nonaktif secara bawaan dan respons JSON untuk sesi ritel. #1002 memuat klien serta pengecekan anonim. Belum ada bukti autentikasi end-to-end, APK release, AAB atau deployment.

[Run Android #28](https://github.com/labzefry/oneQay/actions/runs/50656574198) · [Backend #1003](https://github.com/labzefry/oneQay/pull/1003). Hasil Android tidak membuktikan integrasi server.

## MOB-ANDROID · Office native · Kandidat pengujian

Branch codex/android-mobile disinkronkan dari main 0e8620a4984dd6e241791b9609595c52eb91bf03 lewat ee64f29. Android belum menerima kredensial bisnis. Diagnostik publik oneQayDev tidak mengautentikasi. Belum ada rilis produksi.

[Build dan bukti pengujian](https://github.com/labzefry/oneQay/actions/runs/50654356289).

## Riwayat · 2026-12-20 · MOB-ANDROID · Akses via browser sudah dihapus

Android · Akses bisnis berbasis web di oneQayDev menggunakan AndroidX Browser 1.8.0. Aplikasi tidak menerima kredensial, cookie, atau data bisnis dari browser. Scope akun, kebijakan OTP dan izin ditentukan server. Tidak ada pengaktifan API desktop. Run 20 lulus testDebugUnitTest, assembleDebug, assembleDebugAndroidTest dan lintDebug. Hasil perangkat dicatat di DEVICE_MATRIX.md. Kode pilot tidak mengubah layanan web, menerbitkan AAB, atau mengaktifkan transaksi offline.

[Run Android 20](https://github.com/labzefry/oneQay/actions/runs/50631436914) · [de011d5](https://github.com/labzefry/oneQay/commit/de011d5942fdb90dbe54a980a0cae2f9a6a07ed2)

## 2026-12-20 · MOB-ANDROID · Koneksi publik oneQayDev · Riwayat run 18

Pilot menambahkan pemeriksaan layanan publik dan membuka login di browser eksternal. Tidak membaca sesi browser. Status server tidak memberikan akses data. API perangkat dan uji penjualan sandbox masih terbuka. Run 18 lulus testDebugUnitTest, assembleDebug, assembleDebugAndroidTest dan lintDebug. Lihat DEVICE_MATRIX.md untuk hasil instrumentasi. Tidak ada AAB atau instalasi server.

[Run Android 18](https://github.com/labzefry/oneQay/actions/runs/50614222043) · [2044194](https://github.com/labzefry/oneQay/commit/20441941a36e078e164adf81506c893d5be7f851)

## 2026-12-19 · MOB-ANDROID · Pilot

MOB-ANDROID · UI-01 · [Draft #1002](https://github.com/labzefry/oneQay/pull/1002) · [Run #16](https://github.com/labzefry/oneQay/actions/runs/50374148313) · b2759117de1419244d52d0c1a965577d336e37d9. Office menampilkan tren garis atau batang, rincian per hari dan diagram donat jumlah produk terjual. Katalog adaptif memakai ilustrasi lokal saat foto tidak tersedia. Konfirmasi 2FA diringkas untuk font besar. Lulus testDebugUnitTest (36 pemeriksaan), assembleDebug, assembleDebugAndroidTest, lintDebug dan enam tes UI. [APK debug, laporan dan PNG asli](https://github.com/labzefry/oneQay/actions/runs/50374148313/artifacts/17261777225). Data sintetis. Belum terhubung API atau pembayaran. Menunggu koordinasi ADR-008 dan uji perangkat fisik.

MOB-ANDROID · [PR #1002](https://github.com/labzefry/oneQay/pull/1002) masih draft. [Run #7](https://github.com/labzefry/oneQay/actions/runs/50357749068) pada bf7dbeea3b599479cb8818cfa67f306838e307ef lulus testDebugUnitTest (36 check), assembleDebug, assembleDebugAndroidTest dan lintDebug. [APK debug dan laporan](https://github.com/labzefry/oneQay/actions/runs/50357749068/artifacts/17253348273), SHA-256 oneqay-pilot-debug.apk 4c7c529a762e5682387ee6bf82b69d784392aea8086b06c13dbd9dd812c653d8. Enam uji UI emulator lulus. Tersisa host bersama, API nyata dan perangkat fisik. Belum ada otorisasi distribusi. [Catatan dan tes](mob-android/README.md)

Mulai [UI-01 dan PHOTO-01](../design/ENTERPRISE_UI_MENU_PHOTOS.md), lalu [MOB-01](MOBILE.md). Lacak [perangkat dan versi](DEVICE_MATRIX.md). Catatan audit dan prioritas 4 Desember di bawah adalah riwayat. Gunakan hasil terbaru jika tersedia.

## Audit historis 4 Desember 2026

Audit 4 Desember 2026 (WIB). Baseline `origin/main` [`b4fa7975408d3dbc5bd72d9e934fbee839d8f0c9`](https://github.com/labzefry/oneQay/commit/b4fa7975408d3dbc5bd72d9e934fbee839d8f0c9). Gunakan [standar pemeliharaan dan prompt handoff](DEVELOPMENT_CONTINUITY.md) untuk melanjutkan pekerjaan.

## Ringkasan pekerjaan

| Area | Status berbasis bukti | Bukti atau pekerjaan tersisa |
| --- | --- | --- |
| Menu F&B, QR order dan penyelesaian POS | Source menyatu ke `main` di `430cbbb4` | [PR #992](https://github.com/labzefry/oneQay/pull/992). [Catatan membership](CASHIER_QR_MEMBERSHIP_2026-11-04.md) mencatat sumber ini sebagai predecessor oneQayDev. Versi host saat audit masih perlu dikonfirmasi. |
| QR dan pendaftaran member di kasir web/Windows | Source menyatu ke `main` di `5ab9b673` | [PR #995](https://github.com/labzefry/oneQay/pull/995). Tes perangkat nyata, pemindaian dan verifikasi flag/migrasi host perlu bukti tersendiri. Login member, poin, dan atribusi member pada penjualan non-QR masih di luar perubahan itu. |
| Windows POS 0.2.8 | Source `f628b946` menyatu. Installer bertanda tangan dan manifest stable 0.2.8 terbit pada 8 November 2026 | [PR #996](https://github.com/labzefry/oneQay/pull/996), [tag dan aset](https://github.com/labzefry/oneQay/releases/tag/pos-windows-v0.2.8), [kanal stable](https://github.com/labzefry/oneQay/releases/tag/pos-windows-stable-v2), dan [workflow percobaan keempat](https://github.com/labzefry/oneQay/actions/runs/42165181390/attempts/4). Cakupan meliputi remembered sign-in dan penguncian lokal kasir. |
| Patch CI pascamerge | PR #997 menyatu di `b4fa7975`. Sepuluh workflow publik dengan event `push` pada SHA tersebut sukses | [PR #997](https://github.com/labzefry/oneQay/pull/997) dan [hasil push exact SHA](https://github.com/labzefry/oneQay/actions?query=event%3Apush+head-sha%3Ab4fa7975408d3dbc5bd72d9e934fbee839d8f0c9). Perubahan mencakup CI dan dokumen. Sertifikasi web untuk source aplikasi `f628b946` tercatat pada [Actions](https://github.com/labzefry/oneQay/actions/runs/42165181468). |
| Hosting dan database | Gate API native pada penerbitan Windows sukses untuk `f628b946`, sebagaimana ditentukan [workflow](../../.github/workflows/windows-pos-release.yml) | Bukti ini bertanggal 8 November dan terbatas pada kapabilitas API yang diuji. SHA aktif saat ini, target, migration receipts, worker, flag, backup, dan SMTP inbox masih perlu bukti operasional tersendiri. |
| Durable staging dan Production | [Riwayat staging di README](../../README.md#historical-durable-staging-reconciliation-pr-922) mencatat Final Shift Close aktif dan migration #27 telah dijalankan pada generasi yang didokumentasikan. Issue operasional [#856](https://github.com/labzefry/oneQay/issues/856) masih terbuka | Status runtime dan otorisasi melekat pada target dan waktu bukti. Kesiapan penjualan CASH nyata, offline/reconnect, peripheral, dan traffic Production memerlukan hasil verifikasi masing-masing. |

## Riwayat rilis Windows

Versi berikut tercatat di [GitHub Releases](https://github.com/labzefry/oneQay/releases). Tanggal menunjukkan publikasi artefak (WIB). Rincian perubahan source dan patch web/CI tersedia di [changelog](../../CHANGELOG.md).

| Versi | Tanggal | Source |
| --- | --- | --- |
| [0.2.8](https://github.com/labzefry/oneQay/releases/tag/pos-windows-v0.2.8) | 8 November 2026 | `f628b946` |
| [0.2.7](https://github.com/labzefry/oneQay/releases/tag/pos-windows-v0.2.7) | 28 Oktober 2026 | `befa48f7` |
| [0.2.6](https://github.com/labzefry/oneQay/releases/tag/pos-windows-v0.2.6) | 28 Oktober 2026 | `d32e5a85` |
| [0.2.5](https://github.com/labzefry/oneQay/releases/tag/pos-windows-v0.2.5) | 27 Oktober 2026 | `275e1b29` |
| [0.2.4](https://github.com/labzefry/oneQay/releases/tag/pos-windows-v0.2.4) | 23 Oktober 2026 | `90a9b298` |

## Urutan tindak lanjut

| Prioritas | Pekerjaan | Kriteria selesai |
| --- | --- | --- |
| 1 | Rekonsiliasi oneQayDev dari bukti operator secara read-only sesuai akses yang diberikan | Catat waktu, target, SHA aktif, receipt, flag yang relevan, hasil probe aman, status worker, serta tautan bukti. Cocokkan dengan source aplikasi `f628b946` dan pisahkan generasi staging/Production. |
| 2 | Selesaikan pilot Windows 0.2.8 dan acceptance bisnis pada target yang disetujui | Verifikasi upgrade di tempat, data kasir tetap ada, login ulang, PIN/autolock, pergantian akun, penjualan CASH, offline/reconnect tanpa transaksi ganda, QR/member dan peripheral yang digunakan. Catat hasil per perangkat. Verifikasi SMTP inbox dengan akun uji yang disetujui. |
| 3 | Pilih satu pekerjaan fitur atau patch berdasarkan hasil pilot | Tentukan issue atau task, acceptance criteria, owner, versi target, dan dampak. Pertahankan issue #856 terbuka sampai gate penutupnya terpenuhi. |

Dilarang menjalankan ulang migration #27 atau melakukan deploy, aktivasi traffic, perubahan DNS, reset data, dan publikasi ulang tag dari checkpoint ini. Ikuti otorisasi dan runbook yang berlaku untuk target masing-masing.

## Cakupan dan batas audit

Audit mencakup struktur seluruh tree baseline (2.208 file terlacak, 934 commit dalam riwayat `main`), manifest paket, dokumen proyek dan operasi, serta commit, PR, release, dan Actions terbaru yang relevan. Ini adalah audit status progres. Tidak ada pengujian ulang per file, aplikasi lokal, keaslian installer pada perangkat, atau akses ke cPanel dan database saat audit.

| Area repo | Isi dan titik masuk |
| --- | --- |
| `apps/web` | Laravel 12.69.0 / PHP 8.2+, Vue 3, Inertia, Vite. Runtime web, POS browser, API native, dan migrasi aplikasi. Mulai dari [arsitektur](../../ARCHITECTURE.md), [API](../../API_SPEC.md), [database](../../DATABASE.md), dan [testing](../../TESTING.md). |
| `apps/pos-desktop` | POS Windows berbasis Tauri 2, Rust, Vue dan SQLite lokal. Build, tes core, instalasi, dan rilis bertanda tangan. Lihat [installer](../../INSTALLER.md) dan [updater](../../UPDATER.md). |
| `packages`, `src`, `tests` | UI bersama untuk QR kasir, service POS dan tema UI, fondasi PHP serta suite fondasi. |
| `ops`, `release`, `tools`, `.github` | Kontrak operasional, bukti dan kemasan rilis, operator cPanel, validasi dan workflow CI. Lihat [deployment](../../DEPLOYMENT.md) dan [release](../../RELEASE.md). |
| `docs`, root Markdown | Dokumen domain, keputusan, operasi bertanggal, [roadmap](../../ROADMAP.md), [task](../../TASKS.md), dan [changelog](../../CHANGELOG.md). Entri lama yang menyebut 0.2.8 belum terbit atau PR #997 masih menunggu adalah jejak waktu. |

Sumber runtime, GitHub, dan acceptance perangkat harus dicatat dengan timestamp masing-masing. Lihat [register masalah](INCIDENT_REGISTER.md) untuk gejala, tindakan, dan bukti historis. Audit ini juga menemukan bahwa tiga checkpoint lama di `docs/ai` masih membuka dengan konteks Sprint48. Gunakan dokumen ini untuk orientasi ringkas dan terapkan precedence [AI Constitution](../../AI_CONSTITUTION.md#canonical-state-precedence) saat merekonsiliasi bukti.
