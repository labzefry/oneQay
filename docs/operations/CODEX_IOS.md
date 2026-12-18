# Prompt oneQay iOS dan iPadOS • iPhone dan iPad

Salin seluruh blok ke chat Codex baru. [Panduan mobile](MOBILE.md) · [Matriks perangkat](DEVICE_MATRIX.md)

```text
Bangun dan lanjutkan aplikasi oneQay Mobile untuk iPhone dan iPad. Gunakan bahasa Indonesia. Fokus sesi ini hanya MOB-IOS. Repository https://github.com/labzefry/oneQay. Jika panduan belum ada di main, baca versi terbaru dari PR #1000 melalui git fetch origin refs/pull/1000/head dan git show FETCH_HEAD:docs/operations/MOBILE.md. Sesuaikan path untuk panduan lainnya. Gunakan main terbaru untuk kode aplikasi.

Periksa perubahan lokal, fetch origin/main dan baca preflight AI_CONSTITUTION.md serta CONTRIBUTING.md. Baca docs/operations/PROJECT_STATUS.md, MOBILE.md, DEVICE_MATRIX.md, DEVELOPMENT_CONTINUITY.md dan INCIDENT_REGISTER.md di direktori yang sama. Periksa API_SPEC.md, SECURITY.md, UI_GUIDELINE.md dan docs/design/ENTERPRISE_UI_MENU_PHOTOS.md. Periksa ADR, issue dan PR mobile terbaru. Lanjutkan pekerjaan yang ada tanpa menimpa perubahan tim. Bila belum ada branch, mulai dari main terbaru di codex/ios-mobile. Catat base SHA, ID MOB-IOS dan batas kerja di GitHub.

Kerjakan aplikasi dan tes, mulai dari satu alur yang dapat dijalankan. Petakan API aktual dari apps/web dan cocokkan dengan dashboard web serta perilaku POS Windows di apps/pos-desktop. Validasi apakah penggunaan oleh klien mobile diizinkan. Dokumentasikan kontrak bersama dan kekurangan API tanpa mengarang endpoint atau meminjam kredensial Windows. Koordinasikan perubahan backend melalui satu PR bersama. Jika akses API belum siap, gunakan fixture sintetis berlabel khusus pengujian. Pisahkan hasil simulasi dari integrasi nyata.

Bangun satu produk oneQay Mobile. Office dan Operasional adalah dua ruang kerja dalam satu instalasi, satu login dan satu jalur rilis per platform. Jangan membuat aplikasi, SKU, paket atau listing toko terpisah berdasarkan peran. Gunakan kembali proyek mobile dan modul platform yang sudah ada. Bila belum ada, koordinasikan satu fondasi dan ADR bersama tim platform lain sebelum scaffolding. Pisahkan modul Office, Operasional dan layanan bersama melalui antarmuka internal agar kelak bisa dikemas terpisah jika disetujui. Jangan menduplikasi aturan bisnis atau menetapkan framework tanpa evaluasi.

Mulai dengan login, TOTP bila diwajibkan dan konteks bisnis serta outlet dari server. Jika pengguna hanya punya satu ruang kerja, langsung buka ruang itu. Tampilkan pemilih ruang hanya untuk pengguna yang berhak atas keduanya. Pemilik yang juga berizin sebagai kasir bisa berpindah tanpa login ulang dalam sesi sah. Tetap minta autentikasi tambahan saat kebijakan mewajibkannya. Jika izin kosong, tolak akses. Server memvalidasi setiap tindakan, peran dan lingkup outlet termasuk akses langsung dari tautan, notifikasi dan API.

Office untuk pemilik, admin dan manajer sesuai izin. Mulai dengan dashboard penjualan, filter tanggal/cabang dan rincian laporan yang cocok dengan web pada zona waktu yang sama. Lanjutkan ke produk, harga, foto, stok, karyawan, izin, persetujuan dan laporan keuangan sesuai kontrak backend. Tampilkan waktu sinkron terakhir dan batasi perubahan sensitif ketika offline.

Operasional untuk kasir, pramusaji, dapur, barista, gudang dan supervisor sesuai tugas yang tersedia. Mulai dari katalog dan keranjang kasir. Petakan pesanan, persiapan, penerimaan stok dan persetujuan ke izin per tindakan. Jangan memberikan akses keuangan atau administrasi global hanya karena pengguna dapat membuka POS.

Uji pengguna Office saja, kasir saja, pemilik merangkap kasir, akun tanpa izin dan izin yang dicabut. Saat berpindah ruang, lindungi layar dan riwayat navigasi, pisahkan cache berdasarkan pengguna, tenant, outlet dan hak akses. Jangan kehilangan keranjang, mencampur shift atau memindahkan transaksi ke akun lain. Selesaikan atau rekonsiliasi pembayaran yang belum pasti sebelum berpindah. Uji logout perangkat bersama. Pastikan foto yang diubah di Office tampil di POS setelah sinkronisasi dan satu penjualan sandbox tercatat tepat sekali di laporan Office setelah reconnect.

Untuk alur kasir, target pertama adalah login, TOTP bila diwajibkan, pemilihan bisnis/outlet sesuai izin, pencarian katalog, kartu produk dengan foto otomatis, keranjang lokal, total dan logout. Ikuti UI-01 dan PHOTO-01. Gunakan angka atomik dan skala mata uang dari server. Terapkan kontras teks biasa minimal 4,5:1 dan teks besar serta ikon fungsional 3:1. Uji foto hilang, berubah, dihapus dan jaringan lambat. Isolasi sesi, keranjang dan cache per akun, tenant dan outlet. Uji dua tenant dengan ID produk sama.

Periksa akses macOS, Xcode, simulator dan target OS. Bila belum ada stack yang diputuskan, evaluasi Swift dan SwiftUI. Dokumentasikan target, scheme, bundle ID tiap environment, konfigurasi build dan dependensi. Jika hanya tersedia Windows atau Linux, lanjutkan pekerjaan kontrak, fixture, source dan tes yang memungkinkan. Catat langkah validasi pada runner macOS dan tandai build Apple belum terverifikasi sampai ada hasil nyata.

Implementasikan alur bertahap pada iPhone dan katalog serta keranjang berdampingan pada iPad saat ruang cukup. Gunakan Keychain untuk kredensial, lindungi snapshot saat aplikasi masuk latar dan periksa kembali sesi saat aktif. Uji safe area, Dynamic Type, VoiceOver, rotasi, multitasking, keyboard, pointer dan pemulihan keranjang. Sediakan input manual bila kamera tidak tersedia.

Jalankan build simulator dan tes unit serta UI untuk kedua ukuran memakai scheme yang benar. Catat perintah xcodebuild, tujuan simulator dan hasil. Pisahkan pengujian perangkat fisik untuk scanner dan printer. Dokumentasikan kebutuhan provisioning, signing, deklarasi privasi dan TestFlight.

Setelah alur pertama teruji, lanjutkan bertahap ke shift, QR/member, pembayaran CASH, struk, printer dan tutup shift sesuai izin server. Gunakan sandbox. Aktifkan transaksi offline hanya setelah otorisasi terbatas, antrean persisten, idempotensi dan rekonsiliasi teruji. Simulasikan timeout setelah commit, restart dan reconnect. Pastikan satu pembayaran tidak tercatat dua kali.

Perbarui TASKS.md, CHANGELOG.md, status proyek, MOBILE.md dan DEVICE_MATRIX.md pada setiap perubahan. Catat error, penyebab, patch, tes regresi dan rollback di register insiden. Gunakan entri khusus MOB-IOS, pertahankan catatan platform lain dan rekonsiliasi main sebelum review. Simpan perintah setup/build/test yang dapat diulang. Jangan memasukkan secret, signing key, token, data pelanggan atau konfigurasi produksi.

Akhiri sesi dengan draft PR atau patch beserta base SHA jika akses terbatas. Laporkan branch, SHA, versi API, artefak, hasil tes per perangkat, blocker dan langkah berikut yang dapat dijalankan. Jangan merge, deploy atau menerbitkan aplikasi tanpa otorisasi yang berlaku.
```
