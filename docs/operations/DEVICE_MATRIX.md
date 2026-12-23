## WIN-0210 | 23 Desember 2026 WIB | Kandidat Windows x64

Popup UX-01 dan pembaruan dari 0.2.9. Periksa [catatan rilis](WINDOWS_0210_2026-12-23.md) dan bukti publikasi pada PR sebelum distribusi.

## WIN-029 | 20 Desember 2026 WIB | Kandidat

Web production-test dan worker 3b97ca4e terverifikasi. PR #1001 sudah digabung. Windows x64 0.2.9 menyelaraskan versi npm, Tauri dan Cargo untuk perubahan PRINT-01.1. Periksa rilis dan latest.json sebelum distribusi. Pilot printer fisik masih terbuka.

## PRINT-01 | 19 Desember 2026 WIB | Unreleased | #1001

Windows RAW ESC/POS USB/Bluetooth via driver atau LAN TCP. Web Serial atau dialog sistem. 58/80 mm. Mobile diuji sebagai layout 360 px, belum pada perangkat fisik. [Bukti](PRINT_2026-12-19.md).

## QA-03 | 19 Desember 2026 WIB | Unreleased | #1001

Windows WebView2 159.0.4402.55 dengan IPC sintetis, PDF 58/80 mm dan spooler PDF A4. Web SQLite 256 kombinasi. Belum ada perangkat termal. Android, Huawei, iPhone, iPad dan TV tidak diubah.

## 19 Desember 2026 WIB | UI-02 | Unreleased | #1001

Web Chrome 1366/360 pada 41 halaman (82 render, contoh sintetis) dan POS Chrome simulasi 1366/1024 lulus. Windows native, sentuh fisik dan cetak belum diuji manual. Tidak ada build Android, Huawei, iOS, iPadOS atau TV baru.

## 2026-12-19 WIB | UI-01 / PHOTO-01 | Unreleased | #1001

Windows, Chrome 1366 x 768 dan 1024 px, simulasi Tauri lulus alur bayar, QR, PIN dan ganti akun. Belum ada bukti baru WebView2 atau perangkat mobile.

# Matriks perubahan lintas perangkat

## MOB-ANDROID · 21 Desember 2026 · Tren Office v1

Run Android #30 pada e59d663d600a3461338e225fde6b46bb532909c3 lulus testDebugUnitTest, lintDebug, assembleDebug dan assembleDebugAndroidTest. API 30 ponsel 720×1440 2/2, tablet 1920×1200 2/2 dan font 1,3 di 900×1800 2/2. Pemeriksaan laporan sintetis meliputi lima identitas scope, periode, penolakan kasir, skala USD, nominal, tanggal ganda dan laporan kosong. Integrated Business Management #333 pada 2c5aafe441273e7aaab05fa5ef833e8bc7a25d95 lulus terpisah. Belum ada pengujian HTTP v1 dari perangkat, data akun asli, signing atau deployment.

[Android #30](https://github.com/labzefry/oneQay/actions/runs/50718203543) · [Backend #333](https://github.com/labzefry/oneQay/actions/runs/50718467285).

## MOB-ANDROID · 21 Desember 2026 · Negosiasi sesi v1

Run #28 di fffd7fbe72345547685e63033c2fe269404e262b lulus testDebugUnitTest, lintDebug, assembleDebug dan assembleDebugAndroidTest. Emulator API 30, 320 dpi. Ponsel 720×1440 2/2, tablet 1920×1200 2/2 dan ponsel 900×1800 font 1,3 2/2. Termasuk pemeriksaan respons sintetis v1, izin tunggal/ganda, scope tidak lengkap, MFA, tahap login salah dan penghapusan input. Login HTTP end-to-end, enrollment, pencabutan oleh server dan perangkat fisik belum teruji. Jangan gunakan artefak debug sebagai rilis.

[Run Android #28](https://github.com/labzefry/oneQay/actions/runs/50656574198) · [Backend #1003](https://github.com/labzefry/oneQay/pull/1003). Hasil Android tidak membuktikan integrasi server.

## MOB-ANDROID · Office native · Kandidat pengujian

Run #26, kode ea6ae9562520fc614f7d2a9905b78df05093c924. testDebugUnitTest, assembleDebug, assembleDebugAndroidTest dan lintDebug lulus. Emulator API 30 kepadatan 320 dpi. Ponsel 720×1440 font 1,0 lulus 2/2, tablet 1920×1200 font 1,0 lulus 2/2, ponsel 900×1800 font 1,3 lulus 2/2. Profil lokal, ganti periode 7/30, produk, rincian harian, keranjang, tolak akses dan 2FA simulasi. Belum diuji di perangkat fisik, TalkBack, split-screen atau sesi bisnis nyata.

[Build dan bukti pengujian](https://github.com/labzefry/oneQay/actions/runs/50654356289).

## Riwayat · 2026-12-20 · MOB-ANDROID · Akses via browser sudah dihapus

Uji instrumentasi memeriksa layar awal, pemisahan simulasi, origin HTTPS, jalur masuk dan daftar serta ketiadaan header tambahan. Uji akun sandbox, pemulihan sesi pada perangkat fisik, browser alternatif dan transaksi belum diverifikasi. [Run 20](https://github.com/labzefry/oneQay/actions/runs/50631436914) menemukan EXTRA_HEADERS sebelum pengujian ulang. Run 21 lulus testDebugUnitTest, assembleDebug, assembleDebugAndroidTest, lintDebug dan 6/6 tes instrumentasi Android 11 API 30 pada 320 dpi. Ponsel 720×1440, tablet 1920×1200 serta ponsel 900×1800 font 130% masing-masing 2/2. [APK debug dan bukti](https://github.com/labzefry/oneQay/actions/runs/50632140654/artifacts/17368681501) disimpan tujuh hari. Pemeriksaan intent tidak melakukan login pengguna.

[Run Android 20](https://github.com/labzefry/oneQay/actions/runs/50631436914) · [de011d5](https://github.com/labzefry/oneQay/commit/de011d5942fdb90dbe54a980a0cae2f9a6a07ed2)

## 2026-12-20 · MOB-ANDROID · Koneksi publik oneQayDev · Riwayat run 18

Cakupan instrumentasi Android mencakup pasangan status layanan, HTTP 302 dan 429, jenis konten, identitas layanan, JSON rusak, duplikasi, panjang dan URI login. Respons instrumentasi sintetis. Verifikasi browser terpisah menghasilkan ok dan ready. Tes langsung dari perangkat fisik, gangguan koneksi dan sesi browser bersama masih terbuka. Run 18 lulus pada emulator Android 11 API 30 x86_64, 320 dpi. Ponsel 720×1440, tablet 1920×1200 dan ponsel 900×1800 font 130% masing-masing 2/2. [APK debug, laporan dan tangkapan layar](https://github.com/labzefry/oneQay/actions/runs/50614222043/artifacts/17362000041) disimpan tujuh hari. Belum ada uji login akun nyata atau jaringan dari emulator.

[Run Android 18](https://github.com/labzefry/oneQay/actions/runs/50614222043) · [2044194](https://github.com/labzefry/oneQay/commit/20441941a36e078e164adf81506c893d5be7f851)

## 2026-12-19 · MOB-ANDROID · Pilot

MOB-ANDROID · UI-01 · [Draft #1002](https://github.com/labzefry/oneQay/pull/1002) · [Run #16](https://github.com/labzefry/oneQay/actions/runs/50374148313) · b2759117de1419244d52d0c1a965577d336e37d9. Android 11 API 30 x86_64 320 dpi. Ponsel 720×1440 lulus 2/2 termasuk grafik garis dan batang, 24 kopi susu selama tujuh hari dan 9 item senilai Rp214.000 pada 15 Desember. Tablet 1920×1200 lulus 2/2 dengan keranjang berdampingan. Ponsel 900×1800 font 130% lulus 2/2 termasuk tombol Selesai dan konfirmasi 2FA. Kontras sampel teks sekunder 5,95:1, putih pada biru 7,35:1 dan segmen jingga pada putih 4,48:1. TalkBack, split-screen dan perangkat fisik belum diuji. [Bukti](https://github.com/labzefry/oneQay/actions/runs/50374148313/artifacts/17261777225).

MOB-ANDROID · Android · Unreleased · [PR #1002](https://github.com/labzefry/oneQay/pull/1002) · [Run #7](https://github.com/labzefry/oneQay/actions/runs/50357749068) · bf7dbeea3b599479cb8818cfa67f306838e307ef. Emulator Android 11 API 30 x86_64, 320 dpi. Ponsel 720×1440 2/2 lulus, tablet 1920×1200 2/2 lulus dengan keranjang dua panel, ponsel 900×1800 font 130% 2/2 lulus. Masing-masing menguji login tanpa OTP, keranjang, perpindahan Office, pemulihan setelah Activity dibuat ulang dan login ulang, logout, penolakan akses dan aktivasi 2FA simulasi. Belum membuktikan proses mati, rotasi fisik, TalkBack, split-screen atau perangkat nyata. Tanpa dampak runtime pada web, Windows, Huawei, iOS, iPadOS dan TV. [Catatan dan tes](mob-android/README.md)

## Pembagian MOB-01 per tim

| ID | Prompt | Status dan target awal |
| --- | --- | --- |
| MOB-ANDROID | [Android](CODEX_ANDROID.md) | Rencana. Uji kedua ruang pada ponsel dan tablet. |
| MOB-IOS | [iOS dan iPadOS](CODEX_IOS.md) | Rencana. Uji kedua ruang pada iPhone dan iPad. |
| MOB-HUAWEI | [Huawei](CODEX_HUAWEI.md) | Rencana. Uji kedua ruang per jalur OS yang didukung. |

Gabungkan progres ID lama berakhiran OFFICE dan OPS ke ID platform masing-masing. Catat modul, peran, skenario perpindahan ruang, versi aplikasi dan API dalam setiap hasil uji.

6 Desember 2026 • Dokumentasi saja. Belum ada perubahan API, build atau distribusi. Tautkan PR masing-masing tim dan versi kontrak yang sama saat pekerjaan dimulai.

Perbarui dalam PR yang sama untuk fitur, patch, perubahan kontrak, konfigurasi dan perbaikan insiden. Satu ID mengikuti perubahan dari backend sampai pilot. Gunakan status rencana, dikerjakan, diuji, dirilis, diterima, terblokir atau tidak terdampak dengan alasan. Tautkan bukti setiap kenaikan status. Pisahkan ponsel/tablet dalam hasil uji meski memakai build sama.

| ID | API/data | Web | Windows | Android | Huawei | iPhone | iPad | TV |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| UI-01 | Alur transaksi dipertahankan | Chrome sintetis lulus | Chrome sintetis lulus, WebView2 tertunda | Rencana | Rencana | Rencana | Rencana | Audit jarak baca tertunda |
| PHOTO-01 | SQLite lulus, MySQL tertunda | Editor, menu, katalog dan keranjang dibuat | DTO, cache dan UI dibuat, Rust tertunda | Kontrak awal | Kontrak awal | Kontrak awal | Kontrak awal | Proyeksi antrean di luar scope |
| MOB-01 | [Peta API](MOBILE.md) | Acuan | Acuan desktop | Pilot ponsel/tablet tertunda | GMS, non-GMS dan NEXT dipisah | Pilot tertunda | Pilot tertunda | Di luar pilot |

## Jurnal

- 2026-12-18 WIB · Codex · [UI-01 / PHOTO-01 / MOB-01](REGISTER_2026-12-18.md) · Unreleased. Versi publik Windows 0.2.8. Seluruh build mobile dan perubahan TV belum dimulai.
- 2026-12-06 WIB · [PR #998](https://github.com/labzefry/oneQay/pull/998) · baseline `cd9946e657e5619b10aa5c620019d12216ba6e6c` · dokumentasi saja. [UI-01 dan PHOTO-01](../design/ENTERPRISE_UI_MENU_PHOTOS.md) menunggu implementasi web/Windows. [MOB-01](MOBILE.md) menunggu pemetaan kemampuan dan perangkat pilot. Penanggung jawab implementasi belum ditetapkan.

## Format entri berikutnya

- Tanggal WIB, ID, owner, issue/PR, branch remote, SHA yang diuji, versi lama → baru atau Unreleased.
- Perubahan terlihat, kontrak dan migrasi, urutan rollout, versi minimum, klien lama, alasan tiap platform yang tidak terdampak.
- Per perangkat dan ukuran layar catat OS, build, skenario, hasil aktual, tes tertunda, bukti tersanitasi dan tautan CI. Catat rilis, deploy dan pilot secara terpisah.
- Untuk error tautkan [register](INCIDENT_REGISTER.md), reproduksi, dampak, sebab terverifikasi atau belum diketahui, patch, tes regresi dan rollback.
- Tuliskan langkah berikut yang bisa dijalankan, pemilik dan blocker. Sinkronkan [status](PROJECT_STATUS.md), [task](../../TASKS.md), [changelog](../../CHANGELOG.md) dan dokumen domain. Jangan simpan rahasia, data pelanggan atau tautan aktivasi.
