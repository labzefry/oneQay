## AUTH-02 | 21 Desember 2026 WIB | Open

Callback Google registrasi dan login kembali tanpa klaim. OAuth tetap Testing. Bukti dan langkah diagnosis di AUTH_02_GOOGLE_CALLBACK.md.

## AUTH-01 | 21 Desember 2026 WIB | Sebelum deploy

Review menemukan nama cookie relay Apple sama dengan nama penautan, berpotensi menimpa pasangan saat callback. Pisahkan cookie relay umur pendek dan cookie pasangan 30 hari. Uji callback nyata menunggu akun pengembang. Build memberi peringatan ukuran bundle dan impor QR statis serta dinamis. [Jurnal](AUTH_01_2026-12-21.md).

## PRINT-01.1 | PR #1001 | Unreleased

CI bb9a8e06 lulus empat arsip cPanel, gagal M7.4 dan M7.5 karena nama adaptor, serta Sprint202 karena jalur cetak ulang sistem hilang. Gunakan LaravelCashierPrintRoutes, normalkan separator direktori Windows di pemeriksaan arsitektur dan pulihkan cetak ulang struk sistem tanpa port kasir. M7.4, Sprint202 dan SQLite 454 lulus lokal. Lihat Actions untuk hasil head perbaikan. Belum deploy.

## PRINT-01 | 19 Desember 2026 WIB | Unreleased | #1001

Kontras tombol Hubungkan mengikuti warna bawaan browser pada 360 dan 1366 px. Tetapkan permukaan navy dan teks putih. Pisahkan kegagalan printer dari status pembayaran. [Jurnal](PRINT_2026-12-19.md).

## QA-03 | 19 Desember 2026 WIB | Unreleased | #1001

Tes manajer masih menghitung delapan modul dan kegagalan PHP berstatus 0. Kunci sembilan nama termasuk menu-book dan tangani pengecualian dengan exit 1. Perbaiki tab kedaluwarsa, pesan printer dan kegagalan EndPagePrinter. PowerShell Windows menolak skrip lokal sehingga uji memakai pwsh 7 tanpa mengubah kebijakan. Driver PDF memilih A4, ukuran struk diuji terpisah. [Jurnal](WINDOWS_QA_2026-12-19.md).

## 19 Desember 2026 WIB | UI-02 | Unreleased | #1001

Patch setelah 7fe318cc memperbaiki lebar fieldset unggah logo 426 px pada layar 360 px dan warna bawaan tombol konteks teknis. Tambahkan pemeriksaan halaman pada dua lebar, termasuk menu QR, perangkat, kontrol, laporan dan layanan. Uji ulang lulus. Fixture awal Inertia gagal membaca component dari data-page lama. Gunakan script JSON Inertia 3 di web-report.cjs. Logo menyempit dan kepala tabel terbelah pada 1366. Lebar logo dikunci dan tabel digulir di dalam panel. Uji ulang lulus pada 1366 dan 360. Peringatan ukuran bundel dan impor QR ganda masih ada.

## 2026-12-19 WIB | UI-01 / PHOTO-01 | Unreleased | #1001

CI f616fbe9 gagal 32 job. Audit Composer melaporkan 49 advisory, Vite juga terdampak. Pembaruan lockfile menghasilkan audit bersih lokal. Validasi cakupan historis dan empat arsip kedaluwarsa ditangani terpisah.

# Register masalah dan patch oneQay

## OQ-2026-12-18-01 · UI-01 · Validasi lokal

Pada baseline 708d6b21, opacity tombol bayar kosong menghasilkan 2,61:1 di web dan 2,00:1 di Windows pada latar putih. Layout desktop melampaui viewport 360 px hingga 594 px. Patch memakai permukaan opak, batas putus dan navigasi satu kolom. Hasil Chrome 16,29:1 dan lebar 360 px. Verifikasi WebView2 masih terbuka. [Bukti dan rollback](REGISTER_2026-12-18.md).

## OQ-2026-12-18-02 · Lingkungan tes Windows

Fixture heredoc CRLF di apps/web/tests/run.php memicu GENERATED_ARTIFACT_INVALID baris 276 meskipun proses keluar 0. Mengambil file migrasi saja dalam LF belum cukup. Pengulangan dengan runner dan migrasi LF menghasilkan penanda M7.1 application regression passed. Periksa penanda akhir pada checkout LF sebelum review. Berkas fixture lokal dikembalikan setelah tes.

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

## MOB-ANDROID · 21 Desember 2026 · Tren Office v1

Insiden distribusi pada head sebelumnya 5e9a9ac. [Pekerjaan cPanel Enterprise](https://github.com/labzefry/oneQay/actions/runs/50657325357/job/156312068582) berhenti karena tidak menemukan artefak valid untuk diunduh. Pulihkan sumber tersertifikasi melalui pengelola rilis dan validasi hash sebelum menjalankan ulang. Belum ada patch distribusi atau deploy sehingga tidak ada rollback produksi. Pemeriksaan M7.2 pada a16f146 berhenti sebelum uji tenant karena pembatasan path Sprint 28. Jangan melonggarkan pemeriksaan untuk meluluskan PR.

[Android #30](https://github.com/labzefry/oneQay/actions/runs/50718203543) · [Backend #333](https://github.com/labzefry/oneQay/actions/runs/50718467285).

## MOB-ANDROID · 21 Desember 2026 · Negosiasi sesi v1

Gejala sebelumnya adalah diagnostik kesehatan web yang tidak membedakan dukungan klien native. Penyebabnya pemeriksaan hanya dua URL health. Patch menambah negosiasi sesi tersendiri dan menolak HTML, redirect, cookie tidak aman, versi, status MFA, scope atau tugas yang tidak sesuai. Regresi untuk status MFA, scope, hak dan tahap login dimasukkan ke FlowTest. Rollback dengan menonaktifkan flag server dan menarik build terkait. Hindari mengaktifkan ulang pengalihan Chrome.

[Run Android #28](https://github.com/labzefry/oneQay/actions/runs/50656574198) · [Backend #1003](https://github.com/labzefry/oneQay/pull/1003). Hasil Android tidak membuktikan integrasi server.

## MOB-ANDROID · Office native · Kandidat pengujian

Gejala pada build 21: masuk akun mengalihkan pengguna ke browser. Penyebabnya pemanggilan CustomTabsIntent karena API sesi mobile belum tersedia. Patch menghapus pengalihan dan dependensi. Regresi memeriksa sumber AndroidPilot.kt dan perjalanan profil lokal, tren, produk, rincian, POS, keluar serta 2FA. Rollback dengan menarik APK uji bermasalah, jangan mengaktifkan ulang pengalihan atau memindahkan cookie.

[Build dan bukti pengujian](https://github.com/labzefry/oneQay/actions/runs/50654356289).

## Riwayat · 2026-12-20 · MOB-ANDROID · Akses via browser sudah dihapus

[Run 20](https://github.com/labzefry/oneQay/actions/runs/50631436914) gagal pada FlowTest.kt baris 61 di ponsel dan tablet. Intent dari AndroidX Browser menyertakan EXTRA_HEADERS. Tidak ada bukti pengiriman kredensial. [Patch aa1df97](https://github.com/labzefry/oneQay/commit/aa1df974a78b9eb04aa5e68999ce8850c9551348) membuang seluruh extra tersebut sebelum navigasi dan mempertahankan assertion ketiadaan header untuk kedua tujuan. [Tes ulang 21](https://github.com/labzefry/oneQay/actions/runs/50632140654). Run 20 dibatalkan saat pengujian ulang dimulai. Jika regresi berulang, pulihkan versi fea1e1b dan jangan terbitkan APK bermasalah.

Versi sebelumnya mengharuskan status live dan ready berhasil sebelum pengguna dapat membuka halaman masuk. Gangguan diagnostik dapat menutup akses meski situs tersedia. Pisahkan Cek koneksi dari navigasi dan uji dua alamat tetap serta pemisahan profil. Rollback bersama perubahan AndroidPilot.kt dan build-pilot.sh ke fea1e1b. Tidak ada migrasi.

[Run Android 20](https://github.com/labzefry/oneQay/actions/runs/50631436914) · [de011d5](https://github.com/labzefry/oneQay/commit/de011d5942fdb90dbe54a980a0cae2f9a6a07ed2)

## 2026-12-20 · MOB-ANDROID · Koneksi publik oneQayDev · Riwayat run 18

Batas integrasi. Layanan login dan snapshot yang teridentifikasi untuk POS desktop memerlukan konteks perangkat Windows. Menggunakannya dari Android dapat mencampur sesi dan lease. Pisahkan diagnostik publik dan login browser, uji penolakan respons yang salah, pertahankan fixture offline. Jika terjadi regresi, batalkan bersama perubahan AndroidPilot.kt dan build-pilot.sh pada e65dc61 dan 2044194. Tidak ada migrasi.

[Run Android 18](https://github.com/labzefry/oneQay/actions/runs/50614222043) · [2044194](https://github.com/labzefry/oneQay/commit/20441941a36e078e164adf81506c893d5be7f851)

## 2026-12-19 · MOB-ANDROID · Pilot

MOB-ANDROID · Ringkasan run #11 melampaui batas 1024 KiB. Pratinjau diperkecil 50% dengan PNG asli tetap dalam artefak. [Run #12](https://github.com/labzefry/oneQay/actions/runs/50370217715) menemukan tiga nilai Rp214.000 sehingga tes kini memilih nilai dinamis di grafik. [Run #13](https://github.com/labzefry/oneQay/actions/runs/50371564963) tidak kembali ke profil setelah konfirmasi, [#14](https://github.com/labzefry/oneQay/actions/runs/50372905331) membuktikan tombol tidak terlihat pada font 130%. Ringkas formulir dan lepaskan fokus lewat Selesai. [Run #16](https://github.com/labzefry/oneQay/actions/runs/50374148313) memeriksa visibilitas, ketukan dan perpindahan layar. Semua 6 tes UI lulus. Rollback dengan revert perubahan pilot beserta tes terkait pada branch draft. Tanpa dampak produksi.

MOB-ANDROID · Fetch lokal gagal melalui proxy. Branch diverifikasi lewat GitHub. [Run #2](https://github.com/labzefry/oneQay/actions/runs/50353991953) gagal menemukan AVD. Tetapkan direktori AVD eksplisit. [Run #3](https://github.com/labzefry/oneQay/actions/runs/50354644998) gagal saat meminta grup KVM. Gunakan runuser khusus proses emulator pada runner sementara. [Run #4](https://github.com/labzefry/oneQay/actions/runs/50355990586) lulus tetapi ukuran aktual dibatasi 640 px. Naikkan resolusi dasar, validasi ukuran efektif dan periksa panel keranjang. [Run #7](https://github.com/labzefry/oneQay/actions/runs/50357749068) lulus 36 check dan 6 skenario UI. Pemeriksaan repo lain pada bf7dbeea3b599479cb8818cfa67f306838e307ef masih gagal, termasuk [audit Composer M7.1](https://github.com/labzefry/oneQay/actions/runs/50357758838/job/155351507794?pr=1002) untuk guzzlehttp/guzzle. Tindak lanjut tim backend terpisah. Tidak ada pengecualian audit. Rollback dengan menutup draft atau revert perubahan pilot. [Catatan dan tes](mob-android/README.md)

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

### 19 Desember 2026 WIB | #1001 | CI 0623a72a

Sprint30 membandingkan OTPHP 11.5.2 dengan referensi lama. Pin diperbarui ke 4305d0c7 sesuai composer.lock. Sprint39 memeriksa paket web Vite yang telah dibekukan pada 5c284484. Sprint253 membandingkan blok historis dengan main dan memverifikasi hash kebijakan. GitHub menolak akses arsip sebelum runner mulai karena aturan environment khusus #999. Tidak ada perubahan kunci.
