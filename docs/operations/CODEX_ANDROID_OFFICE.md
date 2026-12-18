# Prompt oneQay Office • Android • ponsel dan tablet

Salin seluruh blok ke chat Codex baru. [Panduan mobile](MOBILE.md) · [Matriks perangkat](DEVICE_MATRIX.md)

```text
Bangun dan lanjutkan aplikasi oneQay Office untuk ponsel dan tablet Android. Gunakan bahasa Indonesia. Fokus sesi ini hanya MOB-ANDROID-OFFICE. Repository https://github.com/labzefry/oneQay. Jangan bergantung pada chat lama.

Periksa perubahan lokal, fetch origin/main dan baca preflight AI_CONSTITUTION.md serta CONTRIBUTING.md. Baca docs/operations/PROJECT_STATUS.md, MOBILE.md, DEVICE_MATRIX.md, DEVELOPMENT_CONTINUITY.md dan INCIDENT_REGISTER.md di direktori yang sama. Periksa API_SPEC.md, SECURITY.md, UI_GUIDELINE.md dan docs/design/ENTERPRISE_UI_MENU_PHOTOS.md. Periksa ADR, issue dan PR mobile terbaru. Lanjutkan pekerjaan yang ada tanpa menimpa perubahan tim. Bila belum ada branch, mulai dari main terbaru di codex/android-office. Catat base SHA, ID MOB-ANDROID-OFFICE dan batas kerja di GitHub. Jika panduan belum ada di main, baca file dokumentasi dari PR #1000 melalui git fetch origin refs/pull/1000/head dan git show FETCH_HEAD:docs/operations/MOBILE.md, lalu sesuaikan path untuk dokumen lain. Gunakan main sebagai basis implementasi.

Kerjakan aplikasi dan tes, mulai dari satu alur yang dapat dijalankan. Petakan API aktual dari apps/web dan cocokkan dengan dashboard pemilik dan kebijakan otorisasi bisnis. Validasi apakah penggunaan oleh klien mobile diizinkan. Dokumentasikan kontrak bersama dan kekurangan API tanpa mengarang endpoint atau meminjam kredensial Windows. Koordinasikan perubahan backend melalui satu PR bersama. Jika akses API belum siap, gunakan fixture sintetis berlabel khusus pengujian. Pisahkan hasil simulasi dari integrasi nyata.

Bangun oneQay Office sebagai aplikasi tersendiri yang dapat dipasang bersamaan dengan oneQay Operasional. Pisahkan identitas paket, ikon, navigasi, tautan aplikasi, audience token, penyimpanan, notifikasi, versi, build dan distribusi. Bagikan kontrak API dan komponen umum tanpa berbagi sesi. Backend harus memeriksa audience, izin per tindakan dan lingkup tenant, organisasi serta outlet. Uji penolakan token aplikasi lain, akses langsung via API/deep link, pergantian akun dan pencabutan peran. Jika server belum mendukung pemisahan ini, catat blocker integrasi dan jangan membuka akses dengan filter UI saja.

Sasaran pengguna adalah pemilik bisnis, admin kantor dan manajer sesuai izin. Mulai dari login dengan TOTP sesuai kebijakan, pemilihan bisnis dan outlet, dashboard penjualan per periode, rincian laporan dan logout. Tampilkan waktu sinkron terakhir, kondisi data kosong, gagal dan kedaluwarsa. Bandingkan angka dengan laporan web pada outlet, zona waktu, mata uang dan periode yang sama. Gunakan nilai atomik dan skala server. Uji dua tenant serta manajer yang hanya boleh melihat satu cabang. Ikuti UI-01 dan PHOTO-01 untuk kontras, fokus, skala teks dan foto produk.

Periksa Android SDK, JDK, Gradle Wrapper dan emulator. Bila belum ada stack yang diputuskan, evaluasi Kotlin dan Jetpack Compose sebagai kandidat. Dokumentasikan versi minimum, alasan, identitas aplikasi per environment dan perintah build dari checkout bersih. Pisahkan layanan Google di balik adapter agar tim Huawei dapat menggunakan kembali alur inti tanpa GMS. Koordinasikan perubahan modul bersama sebelum membuat struktur baru.

Implementasikan navigasi adaptif untuk ponsel dan tablet, filter laporan, perbandingan outlet dan pemulihan periode setelah rotasi atau proses dihentikan. Gunakan penyimpanan kunci yang didukung Android Keystore. Jangan minta izin kamera saat membuka dashboard. Uji TalkBack, ukuran font besar, split-screen, tombol kembali, jaringan terputus dan pergantian outlet.

Jalankan unit test, lint, build debug serta tes UI pada emulator dan perangkat yang tersedia. Catat task Gradle sebenarnya, lokasi APK debug dan hasil per perangkat. Siapkan catatan AAB, penandatanganan dan jalur uji internal Google Play untuk tahap distribusi.

Lanjutkan ke pengelolaan katalog, harga dan foto produk, persediaan, cabang, tim, hak akses, laporan keuangan serta persetujuan sesuai kapabilitas backend. Catat jejak audit perubahan dan konflik versi. Uji perubahan foto di Office sampai muncul pada menu terbit dan POS sesudah sinkronisasi. Saat offline, beri label data tersimpan dan batasi perubahan sensitif sampai server dapat memvalidasi ulang. Jangan sertakan kasir, buka/tutup shift, pemrosesan pembayaran atau administrasi super admin platform.

Perbarui TASKS.md, CHANGELOG.md, status proyek, MOBILE.md dan DEVICE_MATRIX.md pada setiap perubahan. Catat error, penyebab, patch, tes regresi dan rollback di register insiden. Gunakan entri khusus MOB-ANDROID-OFFICE, pertahankan catatan platform lain dan rekonsiliasi main sebelum review. Simpan perintah setup/build/test yang dapat diulang. Jangan memasukkan secret, signing key, token, data pelanggan atau konfigurasi produksi.

Akhiri sesi dengan draft PR atau patch beserta base SHA jika akses terbatas. Laporkan branch, SHA, versi API, artefak, hasil tes per perangkat, blocker dan langkah berikut yang dapat dijalankan. Jangan merge, deploy atau menerbitkan aplikasi tanpa otorisasi yang berlaku.
```
