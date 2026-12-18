# Matriks perubahan lintas perangkat

## 2026-12-19 · MOB-ANDROID · Pilot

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
| UI-01 | Tidak ada perubahan kontrak yang direncanakan | Rencana | Rencana | Rencana | Rencana | Rencana | Rencana | Audit jarak baca nanti |
| PHOTO-01 | Audit relasi dan versi media | Rencana menu/QR dan kasir | Rencana cache | Rencana | Rencana | Rencana | Rencana | Evaluasi menu publik |
| MOB-01 | Audit kemampuan API | Acuan | Acuan offline | Rencana | Rencana per OS | Rencana | Rencana | Di luar pilot mobile |

## Jurnal

- 2026-12-06 WIB · [PR #998](https://github.com/labzefry/oneQay/pull/998) · baseline `cd9946e657e5619b10aa5c620019d12216ba6e6c` · dokumentasi saja. [UI-01 dan PHOTO-01](../design/ENTERPRISE_UI_MENU_PHOTOS.md) menunggu implementasi web/Windows. [MOB-01](MOBILE.md) menunggu pemetaan kemampuan dan perangkat pilot. Penanggung jawab implementasi belum ditetapkan.

## Format entri berikutnya

- Tanggal WIB, ID, owner, issue/PR, branch remote, SHA yang diuji, versi lama → baru atau Unreleased.
- Perubahan terlihat, kontrak dan migrasi, urutan rollout, versi minimum, klien lama, alasan tiap platform yang tidak terdampak.
- Per perangkat dan ukuran layar catat OS, build, skenario, hasil aktual, tes tertunda, bukti tersanitasi dan tautan CI. Catat rilis, deploy dan pilot secara terpisah.
- Untuk error tautkan [register](INCIDENT_REGISTER.md), reproduksi, dampak, sebab terverifikasi atau belum diketahui, patch, tes regresi dan rollback.
- Tuliskan langkah berikut yang bisa dijalankan, pemilik dan blocker. Sinkronkan [status](PROJECT_STATUS.md), [task](../../TASKS.md), [changelog](../../CHANGELOG.md) dan dokumen domain. Jangan simpan rahasia, data pelanggan atau tautan aktivasi.
