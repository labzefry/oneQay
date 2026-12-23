## WIN-0210 | 23 Desember 2026 WIB | Kandidat Windows x64

Popup UX-01 dan pembaruan dari 0.2.9. Periksa [catatan rilis](WINDOWS_0210_2026-12-23.md) dan bukti publikasi pada PR sebelum distribusi.

## WIN-029 | 20 Desember 2026 WIB | Kandidat

Web production-test dan worker 3b97ca4e terverifikasi. PR #1001 sudah digabung. Windows x64 0.2.9 menyelaraskan versi npm, Tauri dan Cargo untuk perubahan PRINT-01.1. Periksa rilis dan latest.json sebelum distribusi. Pilot printer fisik masih terbuka.

## PRINT-01.1 | PR #1001 | Unreleased

CI bb9a8e06 lulus empat arsip cPanel, gagal M7.4 dan M7.5 karena nama adaptor, serta Sprint202 karena jalur cetak ulang sistem hilang. Gunakan LaravelCashierPrintRoutes, normalkan separator direktori Windows di pemeriksaan arsitektur dan pulihkan cetak ulang struk sistem tanpa port kasir. M7.4, Sprint202 dan SQLite 454 lulus lokal. Lihat Actions untuk hasil head perbaikan. Belum deploy.

## PRINT-01 | 19 Desember 2026 WIB | Unreleased | #1001

Mulai dari [jurnal cetak](PRINT_2026-12-19.md) dan status Actions PR #1001. Jangan bayar ulang jika cetak gagal.

## QA-03 | 19 Desember 2026 WIB | Unreleased | #1001

Periksa head PR #1001 dan [jurnal uji](WINDOWS_QA_2026-12-19.md) sebelum pilot. Bedakan WebView2 dengan IPC sintetis dari installer dan cetak fisik.

## 19 Desember 2026 WIB | UI-02 | Unreleased | #1001

Baca [jurnal UI-02](WORKSPACE_2026-12-19.md) dan hasil PR #1001 sebelum melanjutkan. Pertahankan pengujian keyboard dan warna, periksa SHA main dan perbarui snapshot CI hanya untuk perubahan yang ditinjau.

# Standar pengembangan dan handoff oneQay

Untuk UI, foto dan mobile gunakan [prompt khusus](CODEX_NEXT.md). Setiap perubahan mencantumkan dampak lintas klien di [matriks perangkat](DEVICE_MATRIX.md) dan PR terkait.

Gunakan untuk fitur, patch, hotfix, rilis, perubahan operasi, dan pekerjaan yang berpindah sesi atau akun ChatGPT. Simpan catatan yang bisa dibagikan di GitHub sesuai [AI Constitution](../../AI_CONSTITUTION.md) dan [panduan kontribusi](../../CONTRIBUTING.md).

## Mulai pekerjaan

1. Buka [status proyek](PROJECT_STATUS.md). Cocokkan baseline dengan `origin/main`, status working tree, dan PR atau issue dalam lingkup pekerjaan. Jika ada perubahan sejak checkpoint, baca hanya diff dan bukti yang memengaruhi tugas. Pertahankan perubahan pengguna yang belum selesai.
2. Ikuti preflight repo di [AI Constitution](../../AI_CONSTITUTION.md#mandatory-preflight). Tetapkan satu issue atau entri [TASKS](../../TASKS.md), owner, scope, acceptance criteria, risiko, lingkungan, dan versi target. Tautkan ADR/runbook yang berlaku.
3. Kerjakan dari branch sesuai [panduan kontribusi](../../CONTRIBUTING.md#branch-strategy). Catat SHA dasar. Gunakan draft PR untuk review. Authority untuk merge, release, deployment, dan perubahan status mengikuti gate repo masing-masing.

## Catat setiap perubahan

| Tempat | Isi dan waktu pembaruan |
| --- | --- |
| Issue/task dan PR | Sebelum review, isi masalah, scope, acceptance criteria, dampak, bukti verifikasi, commit yang diuji, dan pekerjaan tersisa. Tulis alasan serta tindak lanjut untuk tes yang gagal, dilewati, atau tertunda. |
| [CHANGELOG](../../CHANGELOG.md) | Dalam perubahan yang sama, catat tanggal, komponen, jenis perubahan, versi atau `Unreleased`, tautan PR/issue, dan dampak yang dirasakan pengguna. Saat terbit, tautkan versi dan release serta catat tanggal terbit. |
| [TASKS](../../TASKS.md) dan [status proyek](PROJECT_STATUS.md) | Perbarui blocker, milestone, baseline, dan langkah berikutnya saat scope atau keadaan berubah. Isi status aktual per tahap, dengan bukti dan waktu. Cek [PROJECT_MANIFEST](../../PROJECT_MANIFEST.md) dan [ROADMAP](../../ROADMAP.md) bila milestone, cakupan, atau urutan berubah. |
| [Register masalah](INCIDENT_REGISTER.md) | Catat error berdampak atau berulang, kegagalan CI/rollout yang memblokir, gejala, root cause yang terverifikasi, perbaikan, dan metode pencegahan. Tautkan issue atau log yang sudah disanitasi. |
| Dokumen domain dan [release](../../RELEASE.md) | Catat perubahan kontrak API/schema, feature flag, kompatibilitas, migrasi, backup/rollback, pengujian, dan bukti rilis/hosting yang relevan. Simpan receipt sensitif secara privat dan tautkan referensi yang boleh dibagikan. |

Untuk patch versi, gunakan kebijakan [versioning](../../RELEASE.md#versioning) dan workflow rilis yang sesuai komponen. Catat versi sebelumnya dan baru, tag, full source SHA, workflow run dan attempt, artefak/checksum, gate kompatibilitas dan migrasi, hasil pembacaan ulang manifest, serta hasil pilot. Untuk Windows, ikuti [UPDATER](../../UPDATER.md) dan jaga kompatibilitas upgrade, installer dan data lokal.

Gunakan label bukti sesuai tahap: direncanakan, dalam pengerjaan, lulus CI pada SHA tertentu, menyatu di `main`, artefak terbit, deploy/aktivasi terverifikasi, dan acceptance di perangkat/lingkungan nyata. CI harus menunjuk workflow/run dan head yang diuji. Deploy menunjuk target, source, waktu, dan receipt. Acceptance menunjuk skenario, lingkungan dan hasil. Tulis `belum diverifikasi` saat bukti tahap itu belum tersedia.

## Tutup sesi dengan checkpoint

Sebelum sesi berhenti atau berpindah akun, simpan ringkasan berikut di issue/PR terkait atau dokumen operasi bertanggal. Tautkan dari [status proyek](PROJECT_STATUS.md) atau [TASKS](../../TASKS.md), pilih yang sesuai dengan cakupan perubahan. Simpan branch remote atau draft PR melalui workflow repo agar akun lain dapat melihat checkpoint. Jika masih lokal, serahkan patch beserta base SHA dan sebutkan bahwa branch belum terbit.

```text
Tanggal/jam (dengan zona waktu), owner, issue/PR:
Repo, branch, full base SHA, full head SHA atau lokasi patch lokal:
Tujuan dan kriteria selesai:
Yang selesai dan keputusan penting (tautan bukti):
Verifikasi lulus/gagal/belum dijalankan (perintah, run, attempt):
Versi/tag, environment, deploy/migrasi, acceptance (jika relevan):
Masalah terbuka, workaround, dan dependency/akses:
Satu tindakan berikutnya, kriteria selesai, dan otorisasi yang diperlukan:
```

Simpan log asli melalui kanal privat yang berwenang. Di repo publik, gunakan pesan error yang sudah disanitasi dan hapus token, kredensial, data pelanggan/tenant, detail pembayaran dan dump. Laporan kerentanan mengikuti [SECURITY](../../SECURITY.md).

## Prompt untuk ChatGPT di akun lain

```text
Lanjutkan oneQay di https://github.com/labzefry/oneQay.
Gunakan branch base terkini atau branch/PR handoff berikut jika diberikan: <branch/PR>.
Baca README.md, docs/operations/PROJECT_STATUS.md, dokumentasi handoff terkait,
dan preflight AI_CONSTITUTION.md. Cocokkan SHA dan status GitHub terbaru.
Gunakan bukti serta keputusan yang sudah tercatat. Baca perubahan setelah
checkpoint yang relevan dengan tugas dan kerjakan langkah berikutnya:
<issue/task atau langkah dari checkpoint>.
Laporkan verifikasi yang dilakukan dan perbarui TASKS, CHANGELOG, status,
serta register masalah sesuai dampak. Ikuti gate otorisasi repository.
```
