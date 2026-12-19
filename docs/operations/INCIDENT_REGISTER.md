# Register masalah dan patch oneQay

## MOB-ANDROID · 20 Desember 2026 · Unreleased

[PR backend #1003](https://github.com/labzefry/oneQay/pull/1003) · [Pilot Android #1002](https://github.com/labzefry/oneQay/pull/1002). [Audit awal](https://github.com/labzefry/oneQay/actions/runs/50515887254) menemukan 42 advisori pada 11 paket setelah perbaikan Guzzle. Composer memperbarui dependensi dan Carbon membutuhkan symfony/polyfill-time. [Run 8](https://github.com/labzefry/oneQay/actions/runs/50516367921) keluar nol meski pemeriksaan versi runtime menghentikan M7.1. Versi eksak dan tes penolakan versi lama diselaraskan, penanda selesai diwajibkan. Ketidaksesuaian fixture dan penghitung throttle yang sama menyebabkan gagal login serta [429 dini](https://github.com/labzefry/oneQay/actions/runs/50517351033). Pisahkan penghitung per jam, periksa batas ke-6 dan ke-21, gunakan skema sesuai skenario serta verifikasi penolakan lintas tenant. [CI backend](https://github.com/labzefry/oneQay/actions/runs/50517855416) pada 05d63cc1afff7dea01e2d42ce04e799cb7b0063b lulus. Rollback sebelum rilis dengan membatalkan perubahan draft. Jika kelak diaktifkan, hentikan rollout dan pulihkan paket tersertifikasi yang aman dengan operator, pantau 429 serta sesi dan jangan menurunkan versi ke paket rentan. Tidak ada perubahan database produksi.

Riwayat awal ini merangkum kasus yang memengaruhi kelanjutan proyek. Untuk rilis dan perubahan lain, gunakan [CHANGELOG](../../CHANGELOG.md), [riwayat commit](https://github.com/labzefry/oneQay/commits/main/), dan [GitHub Releases](https://github.com/labzefry/oneQay/releases). Perbarui status insiden setelah bukti baru tersedia.

## Kasus yang sudah tercatat

| ID | Gejala dan dampak | Penyebab dan tindakan yang tercatat | Bukti dan status |
| --- | --- | --- | --- |
| OQ-2026-12-04-01 | Pengajuan pending historis tanpa email awal. | Penyebab kasus awal belum dipastikan. [Pemeriksaan](ONEQAYDEV_ONBOARDING_MAIL_TOTP_2026-12-04.md) dan [PR #999](https://github.com/labzefry/oneQay/pull/999) memperjelas penolakan dan kirim ulang. | Satu inbox uji dikonfirmasi. Jika berulang, cocokkan waktu, referensi HTTP tersanitasi, outbox dan worker. Uji pengajuan baru dan kirim ulang terpisah. |
| OQ-2026-10-22-01 | Halaman web blank dan worker cPanel bermasalah setelah rilis UI. | Pulihkan akses/traversal direktori build publik dan alihkan keluaran worker ke eksekusi console in-process sesuai catatan insiden. | Pemulihan historis terdokumentasi dalam [laporan insiden](ONEQAYDEV_UI_RECOVERY_2026-10-22.md) dan [PR #980](https://github.com/labzefry/oneQay/pull/980). |
| OQ-2026-10-22-02 | Antrean POS tertolak dan butuh rekonsiliasi setelah reconnect. | Pemulihan antrean dibatasi pada penolakan yang memenuhi syarat, dengan operasi asli dipertahankan. Konflik otorisasi, stok atau kas perlu rekonsiliasi. | [Kontrak pemulihan](POS_SYNC_AND_BUSINESS_DATA_RESET_2026-10-22.md) dan [hasil deployment](ONEQAYDEV_POS_SYNC_LIVE_RESULT_2026-10-22.md). Simpan hasil acceptance perangkat terbaru pada issue/pilot. |
| OQ-2026-10-28-01 | Publikasi pembaruan Windows perlu memverifikasi nama dan URL aset sebenarnya. | Gunakan URL dari aset GitHub yang diterbitkan setelah normalisasi nama, lalu baca ulang byte dan tanda tangan sebelum manifest stabil diperbarui. | [PR #989](https://github.com/labzefry/oneQay/pull/989), [catatan patch](BUSINESS_DOMAIN_UPDATER_2026-10-28.md), dan [Windows 0.2.7](https://github.com/labzefry/oneQay/releases/tag/pos-windows-v0.2.7). |
| OQ-2026-10-29-01 | Host yang tidak dikenal pernah menghasilkan 500. Ada juga profil legacy aktif tanpa riwayat domain. | Perbaiki pemetaan HTTP untuk host tak dikenal. Tangani kasus legacy melalui perbaikan create-only dengan otorisasi dan bukti preimage. | [PR #990](https://github.com/labzefry/oneQay/pull/990) dan [hasil/kontrak legacy](LEGACY_DOMAIN_REPAIR_2026-10-29.md). Aktivasi per profil mengikuti receipt yang berlaku. |
| OQ-2026-11-06-01 | Regresi CI Sprint253 dan pemeriksaan historis menghambat penutupan pascamerge Windows. | Pemeriksaan sebelumnya mengasumsikan scope PR lama. Perbaikan memverifikasi sumber/merge tertentu dan mempertahankan regresi keamanan dan fungsional. | [PR #997](https://github.com/labzefry/oneQay/pull/997) menyatu. Sepuluh workflow `push` publik sukses di [`b4fa7975`](https://github.com/labzefry/oneQay/actions?query=event%3Apush+head-sha%3Ab4fa7975408d3dbc5bd72d9e934fbee839d8f0c9). |
| OQ-2026-11-06-02 | Publikasi 0.2.8 berhenti saat gate API menerima halaman challenge Cloudflare dan gagal membaca kapabilitas native. | Gate menghentikan publikasi sampai API kompatibel. Perubahan konfigurasi yang membuat challenge berhenti belum terdokumentasi dalam bukti audit. Jika terulang, periksa bukti request dan respons tersanitasi serta kebijakan edge bersama operator target. | [Percobaan kedua](https://github.com/labzefry/oneQay/actions/runs/42165181390/attempts/2) gagal pada gate. [Percobaan keempat](https://github.com/labzefry/oneQay/actions/runs/42165181390/attempts/4) lulus gate dan publikasi. [Rilis 0.2.8](https://github.com/labzefry/oneQay/releases/tag/pos-windows-v0.2.8) tersedia. |

## Format entri baru

```text
ID/judul, waktu pertama/terakhir teramati, severity, status, owner:
Versi/source SHA, lingkungan, komponen, dan pengaruh ke pengguna:
Gejala/kode error tersanitasi, ekspektasi, langkah reproduksi aman:
Bukti (run/attempt, log privat atau receipt, korelasi tersanitasi):
Hipotesis dan root cause terverifikasi, jika sudah ditemukan:
Mitigasi/workaround, batasnya, dan tindakan yang telah dicoba:
Perbaikan (issue, PR, SHA, versi/tag) dan pencegahan regresi:
Hasil verifikasi, rollback/forward recovery, dan tanggal penutupan:
Pekerjaan tersisa, owner dan kriteria penutupan:
```

Tautkan entri dari issue atau PR yang menangani masalah. Sebelum tutup, catat cara memeriksa perbaikan pada versi dan lingkungan yang terdampak. Pertahankan jejak perubahan status ketika masalah berulang. Gunakan [kanal penanganan keamanan](../../SECURITY.md) bila bukti memuat kerentanan atau data sensitif.
