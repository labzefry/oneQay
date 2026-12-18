# Prompt untuk akun Codex berikutnya

Untuk sesi khusus mobile, pilih salah satu prompt berikut — [Android](CODEX_ANDROID.md) · [iOS dan iPadOS](CODEX_IOS.md) · [Huawei](CODEX_HUAWEI.md). Prompt umum di bawah memprioritaskan Web dan Windows.

Salin isi blok berikut ke sesi baru. Jika dokumen belum ada di main, baca dari [PR #998](https://github.com/labzefry/oneQay/pull/998/files). Jangan memakai cabang dokumentasi sebagai basis kode aplikasi.

```text
Lanjutkan pengembangan oneQay di https://github.com/labzefry/oneQay dalam bahasa Indonesia. Gunakan GitHub sebagai sumber kebenaran. Jangan bergantung pada histori chat, prototipe lokal atau kredensial akun lama.

Cek status dan diff lokal, fetch origin/main, catat SHA serta periksa PR/issue yang relevan. Pertahankan perubahan pengguna. Ikuti preflight AI_CONSTITUTION.md serta CONTRIBUTING.md. Baca docs/operations/PROJECT_STATUS.md, DEVELOPMENT_CONTINUITY.md, DEVICE_MATRIX.md dan MOBILE.md di direktori yang sama, lalu docs/design/ENTERPRISE_UI_MENU_PHOTOS.md. Bila belum tersedia, fetch refs/pull/998/head dan baca file dengan git show FETCH_HEAD:<path>. Cocokkan perubahan sejak checkpoint. Gunakan bukti terbaru dan lanjutkan pekerjaan pertama yang belum selesai. Jangan mengulang audit historis, deployment atau migrasi lama.

Buat branch implementasi dari main terbaru. Prioritaskan Web Apps dan POS Windows. Kerjakan kode, tes dan dokumentasi dalam PR kecil yang dapat ditinjau. Mulai dengan UI-01, satu alur nyata dari pencarian produk sampai tombol bayar di kedua kasir. Ukur kontras sebelum dan sesudah. Terapkan token berpasangan, hierarki enterprise, navigasi keyboard dan tampilan responsif sesuai brief. Periksa seluruh keadaan tombol, latar, teks, ikon, input, tabel dan dialog. Lanjut ke menu pelanggan, dashboard pemilik, petugas, supervisor dan super admin sesuai izin. Pertahankan semua fungsi yang ada. Gunakan identitas oneQay dan aset berizin.

PHOTO-01. Telusuri sumber foto per produk. Jika tersedia, tampilkan otomatis tanpa unggah ulang di pilihan menu, menu publik/QR sesuai publikasi, pencarian, kartu dan keranjang POS web dan Windows. Jika belum tersedia, implementasikan pengelolaan foto berizin dan kontrak kompatibel secara bertahap. Pisahkan cover dari foto produk. Uji penggantian, penghapusan, cache offline, koneksi lambat, gambar gagal, isolasi tenant dan klien lama. Kegagalan gambar tidak boleh memblokir transaksi.

MOB-01. Perbarui pemetaan API, kebutuhan perangkat dan keputusan teknis untuk Android, Huawei dengan/tanpa GMS dan evaluasi HarmonyOS NEXT, iPhone dan iPad termasuk tablet. Ikuti MOBILE.md. Pertahankan prioritas implementasi web dan Windows. Catat dampak TV. Jangan mengasumsikan build atau pilot berhasil.

Setiap perubahan harus punya ID pekerjaan, changelog, status tugas, dampak per perangkat, kompatibilitas, bukti tes, risiko dan rollback. Catat error dan patch di register insiden. Jika #998 masih draft, gunakan jurnal bertanggal di docs/operations dan tautkan di TASKS serta PR agar bisa direkonsiliasi tanpa menimpa draft. Jangan memasukkan rahasia, data pelanggan atau tautan aktivasi.

Jalankan tes yang relevan dan cek tampilan nyata. Bedakan simulasi, CI, merge, rilis, deploy dan hasil perangkat fisik. Patuhi gate repo. Jangan memakai otorisasi PR lama untuk merge atau deploy baru. Akhiri dengan branch remote, draft PR, SHA, perubahan, tes lulus/gagal/belum dijalankan, blocker dan langkah berikut yang spesifik. Jika akses terbatas, simpan patch dan base SHA serta jelaskan batasnya.
```
