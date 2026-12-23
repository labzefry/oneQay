# MOB-ANDROID · Pilot mandiri untuk pengujian

Base a822b5db61bcd3e0805797940c6ba4770d13bf69 dari main (#1000), branch codex/android-mobile. Android saja, satu produk, dua ruang sesuai izin. ADR-008 memilih Kotlin dan Jetpack Compose. Usulan koordinasi dengan tim Huawei dan iOS sebelum membuat host, modul atau jalur distribusi. PR #1001 masih terpisah. Tidak mengubah web, Windows, backend, skema atau produksi.

## MOB-ANDROID · 21 Desember 2026 · Tren Office v1

MobileSession.salesTrend memeriksa ulang GET /pos dan memerlukan ruang Office. Laporan dengan scope berbeda atau jumlah tidak konsisten menutup sesi lokal. Grup kosong yang valid dibedakan dari penolakan akses. Perhitungan tanggal mengikuti Asia/Jakarta. UI pilot masih sintetis. Klien tidak boleh digunakan untuk mengakses data produksi melalui APK debug.

[Android #30](https://github.com/labzefry/oneQay/actions/runs/50718203543) · [Backend #333](https://github.com/labzefry/oneQay/actions/runs/50718467285).

## MOB-ANDROID · 21 Desember 2026 · Negosiasi sesi v1

Pilih **Cek koneksi** untuk memeriksa health dan kesiapan sesi ritel v1. Permintaan kesiapan bersifat anonim, tidak menyimpan cookie setelah pemeriksaan, tidak memulai sesi akun, dan tidak mengubah data bisnis. MobileSession menyediakan metode untuk masuk, challenge, refresh dan logout. Belum dipanggil dengan akun dari UI hingga kontrak server teruji. Tidak ada kredensial, signing, atau akses data nyata melalui profil simulasi. Lihat [kontrak](https://github.com/labzefry/oneQay/blob/a16f1468e718c1d0066bef172999b620859a1a58/docs/operations/MOBILE_BACKEND_CONTRACT.md).

[Run Android #28](https://github.com/labzefry/oneQay/actions/runs/50656574198) · [Backend #1003](https://github.com/labzefry/oneQay/pull/1003). Hasil Android tidak membuktikan integrasi server.

## MOB-ANDROID · Office native · Kandidat pengujian

Profil lokal saja. Pilih **Buka simulasi → Pemilik → Aruna · Menteng → Office**. Untuk mencoba dua mata uang gunakan Kemang. Manajer hanya melihat laporan, kasir tidak memperoleh Office. Cek koneksi hanya menguji kesehatan layanan web. Tidak ada login bisnis nyata, pengalihan browser, WebView atau pendaftaran. Build 21 tidak lagi menjadi acuan instalasi.

### Perbandingan dengan menu web yang diamati

| Area | Cakupan Android | Yang masih perlu diuji atau dibuat |
| --- | --- | --- |
| Pusat Kendali Bisnis | Tren penjualan Compose, metrik per mata uang, rincian harian | Aktivitas terbaru, perhatian operasional, indikator pembatalan, sinkronisasi server |
| Katalog dan stok awal, Produk, Menu book | Daftar lokal, pencarian barcode/nama, visual, stok dan harga | Penyuntingan, foto tersinkron, stok awal, publikasi menu |
| Mulai sif, Close Shift, Kasir | Operasional memiliki katalog dan keranjang uji | Sif, pembayaran, struk dan tutup sif |
| Ringkasan penjualan, Riwayat penjualan, Laporan | Agregat harian, tren dan analisis produk | Riwayat transaksi, rincian berdasarkan transaksi, PDF dan Excel |
| Rekonsiliasi Selisih Kas, Pengaturan bisnis, Akses bisnis | Verifikasi faktor kedua sintetis pada profil | Rekonsiliasi, pengaturan dan izin bisnis dari server |
| Kendali platform | Di luar hak otomatis pemilik bisnis | Otorisasi platform tersendiri |
| POS Windows, Pemasok, Pembelian, Pelanggan, Keuangan, Pegawai, Riwayat aktivitas | Belum tersedia | Layar dan kontrak per tindakan |

### Acuan grafik

Bandingkan dengan apps/web/resources/js/components/SalesTrend.vue. Gunakan tanggal akhir fixture 18 Desember 2026 WIB. Pada Menteng periode 7 hari, ekspektasi bruto IDR 1.119.000, aktif IDR 1.095.000, kas dikembalikan IDR 24.000, 25 transaksi. Pada 30 hari tanggal mulai 19 November, hari yang tidak ada di seri diisi nol. Kemang USD 13,50 tidak dijumlahkan dengan IDR. Angka hanya untuk tes. Area menggunakan segmen lurus dan lima garis bantu, sumbu nilai dimulai dari nol. Label tanggal dipersingkat untuk layar kecil. Analisis produk tetap khusus tujuh hari IDR. Pembuktian visual identik dan perbandingan akun nyata masih diperlukan.

[Build dan bukti pengujian](https://github.com/labzefry/oneQay/actions/runs/50654356289).

## Riwayat · 2026-12-20 · MOB-ANDROID · Akses via browser sudah dihapus

Pilih **Masuk ke bisnis** untuk menggunakan situs oneQayDev di tab browser Android. **Daftar bisnis** membuka halaman pendaftaran. Gunakan hanya akun dan data sandbox. Periksa domain oneqaydev.n07.my.id sebelum memasukkan kredensial. Hak akses dan verifikasi tambahan diputuskan oleh situs. Sesi browser dapat tetap aktif setelah menutup tab. Keluar dari akun di situs sebelum menyerahkan perangkat.

**Cek koneksi** menjalankan diagnostik opsional. **Buka simulasi** menampilkan profil lokal. Profil simulasi tidak terhubung ke sesi situs dan tidak mencatat pembayaran nyata. AndroidX Browser 1.8.0 menyediakan Custom Tabs dan menggunakan browser eksternal jika tab khusus tidak tersedia.

[Run Android 20](https://github.com/labzefry/oneQay/actions/runs/50631436914) · [de011d5](https://github.com/labzefry/oneQay/commit/de011d5942fdb90dbe54a980a0cae2f9a6a07ed2)

## 2026-12-20 · MOB-ANDROID · Koneksi publik oneQayDev · Riwayat run 18

Pilih Akses web oneQayDev di bawah profil uji. Tombol meminta pemeriksaan live dan ready tanpa data akun. Jika keduanya sesuai, Masuk di browser membuka halaman bisnis eksternal. Browser memiliki sesi sendiri. Pada perangkat bersama keluar dari situs di browser sebelum menyerahkan perangkat. Menutup simulasi tidak mengakhiri sesi browser.

Tanpa jaringan gunakan Tutup lalu lanjutkan simulasi. Uji lagi dengan Coba lagi setelah koneksi pulih. Pemeriksaan di emulator memakai contoh JSON sintetis. Verifikasi akses HTTPS perangkat secara terpisah. Tidak ada sinkronisasi data toko atau kredensial dari browser.

[Run Android 18](https://github.com/labzefry/oneQay/actions/runs/50614222043) · [2044194](https://github.com/labzefry/oneQay/commit/20441941a36e078e164adf81506c893d5be7f851)

## Build debug terisolasi · MOB-ANDROID

Jalankan dari root dengan Bash di Linux, JDK 17, Android SDK 35 dan build-tools 35.0.0. Set ANDROID_HOME dan JAVA_HOME. Siapkan curl, unzip, sha256sum dan akses repositori Google, Maven Central serta Gradle. Host sementara terbentuk di direktori yang dicetak skrip. Tidak perlu menyalin kode ke modul tim lain.

    bash docs/operations/mob-android/build-pilot.sh
    bash docs/operations/mob-android/build-pilot.sh --connected

Perintah kedua memerlukan perangkat uji terhubung dengan adb. Skrip memverifikasi SHA-256 distribusi Gradle 8.11.1, membuat Wrapper dalam direktori sementara, lalu menjalankan testDebugUnitTest, assembleDebug, assembleDebugAndroidTest dan lintDebug. Opsi --connected menambahkan connectedDebugAndroidTest. Paket debug berada di build/outputs/apk/debug/ dan APK instrumentasi di build/outputs/apk/androidTest/debug/. Jangan instal di perangkat produksi.

Host uji memakai id.oneqay.mobile.dev, minSdk 26, targetSdk 35, AGP 8.9.2, Kotlin dan plugin Compose 2.1.20, Compose BOM 2025.04.01, Activity Compose 1.10.1, JUnit 4.13.2 dan AndroidX Test Runner 1.6.2. Dependensi AndroidX, Kotlin dan Gradle untuk build serta antarmuka uji, JUnit untuk regresi. Tinjau ulang lisensi, kerentanan dan versi sebelum adopsi di host bersama. Varian release dimatikan, tanpa layanan GMS, dengan izin INTERNET hanya untuk diagnostik publik dan tanpa izin kamera. Jangan gunakan kunci debug sementara untuk rilis. Kunci debug berbeda antar-run, sehingga uji peningkatan versi memerlukan penandatanganan sandbox yang stabil. Artefak uji GitHub Actions tersedia selama tujuh hari.

[Run #7](https://github.com/labzefry/oneQay/actions/runs/50357749068) pada bf7dbeea3b599479cb8818cfa67f306838e307ef lulus testDebugUnitTest (36 check), assembleDebug, assembleDebugAndroidTest dan lintDebug. [APK debug dan laporan](https://github.com/labzefry/oneQay/actions/runs/50357749068/artifacts/17253348273), SHA-256 oneqay-pilot-debug.apk 4c7c529a762e5682387ee6bf82b69d784392aea8086b06c13dbd9dd812c653d8.

Emulator Android 11 API 30 x86_64, 320 dpi. Ponsel 720×1440 2/2 lulus, tablet 1920×1200 2/2 lulus dengan keranjang dua panel, ponsel 900×1800 font 130% 2/2 lulus. Masing-masing menguji login tanpa OTP, keranjang, perpindahan Office, pemulihan setelah Activity dibuat ulang dan login ulang, logout, penolakan akses dan aktivasi 2FA simulasi. Belum membuktikan proses mati, rotasi fisik, TalkBack, split-screen atau perangkat nyata.

Ekstrak ZIP dan gunakan outputs/apk/debug/oneqay-pilot-debug.apk. Jangan gunakan APK androidTest sebagai aplikasi. Gunakan profil simulasi saja. Workflow memasang kedua APK melalui adb dan menjalankan am instrument -w dengan argumen layout phone, tablet dan large. Opsi lokal --connected menjalankan tes fungsional pada ukuran perangkat aktif tanpa memaksa profil CI.

## Menjalankan logika dari checkout bersih

Dengan Kotlin/JVM 2.3.20 dan JDK kompatibel di PowerShell, dari root jalankan langkah berikut.

    cd docs/operations/mob-android
    kotlinc Pilot.kt PilotTest.kt -include-runtime -d "$env:TEMP/oneqay-pilot.jar"
    java -jar "$env:TEMP/oneqay-pilot.jar"

Perintah JAR merupakan resep untuk checkout yang dapat ditulis. Sesi ini menjalankan 36 check dalam memori dengan JBR 25.0.3 bawaan Android Studio di Windows. Untuk mengulang dari direktori yang sama, arahkan STUDIO_HOME ke instalasi Android Studio yang berisi plugin Kotlin 2.3.20.

    $k = Join-Path $env:STUDIO_HOME 'plugins/Kotlin/kotlinc'
    $src = (Get-Content Pilot.kt -Raw) + "`n" + (Get-Content PilotTest.kt -Raw) + "`nmain()"
    $src = $src -replace '(?m)^package .*$', '' -replace 'internal ', ''
    & "$env:STUDIO_HOME/jbr/bin/java.exe" "-Dkotlin.home=$k" -cp "$k/lib/kotlin-compiler.jar" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -expression $src

Hasil MOB-ANDROID OK pada 19 Desember 2026. Varian script melepas package dan internal. Peringatan Unsafe berasal dari compiler. Tes ini tidak mengompilasi Compose.

## Layar uji

Host sementara memanggil AndroidPilot() dari PilotActivity. Integrasi ke proyek bersama menunggu keputusan tim platform. Jangan sertakan fixture atau kode tantangan statis dalam rilis. Simulasi tidak mengakses jaringan. Host tidak menerima tautan masuk.

1. Tekan Buka simulasi dan pilih Pemilik. Semua profil berizin langsung masuk tanpa OTP secara bawaan. Pilih Aruna Menteng dan Operasional. Ketik 101 lalu Enter. Total IDR 18.500. Ponsel menampilkan tombol total, tablet mulai 840 dp menampilkan dua panel jika skala font maksimal 1,3.
2. Beralih ke Office, ubah periode, kembali ke Operasional. Pastikan keranjang tetap ada. Pindah ke Sora Senayan, gunakan ID produk 1 yang sama dan periksa IDR 12.000. Keluar lalu uji kasir, manajer dan profil tanpa izin.
3. Setelah rekreasi, masuk ulang dengan profil sama. Saved state hanya berisi nama profil dengan 2FA simulasi, hitungan dan ordinal sintetis dengan urutan katalog tetap. Jangan pakai format ini pada data nyata. Perlu Keystore, penyimpanan terenkripsi, lock saat background dan invalidasi saat revoke. Pending hanya guard simulasi.
4. Callback foto menerima scope dan item. Gunakan bitmap dari cache terisolasi dengan kunci akun, tenant, outlet, hak, produk dan revisi. Uji fallback inisial, foto berubah/dihapus, jaringan lambat dan sinkron Office ke POS. Kamera belum terhubung. Minta izin saat scan saja. Pertahankan input manual dan uji HID.

## Keamanan akun · 2FA opsional

Pada pemilih bisnis dan outlet, buka Keamanan akun. Dari ruang aktif, sentuh nama outlet untuk kembali ke pemilih. Aktifkan 2FA, uji kode salah lalu konfirmasi dengan 123456. Masuk ulang dengan profil sama dan pastikan tantangan muncul sebelum daftar outlet. Profil lain tidak ikut berubah. Nonaktifkan dari menu yang sama dengan konfirmasi lalu periksa login tanpa OTP. Keranjang berisi atau pembayaran belum pasti menghalangi perubahan. Pengaturan sintetis bertahan saat logout dan selama pemulihan saved state, bukan penyimpanan akun permanen.

Kode tetap hanya simulasi, tanpa QR, secret, password asli atau verifikasi TOTP nyata. Jangan daftarkan akun nyata. Untuk produksi, usulkan default nonaktif bagi akun baru yang memenuhi kebijakan. Pertahankan faktor akun lama dan tantangan wajib dari server. Status tidak diketahui harus memblokir sesi sampai server menjawab. Jangan menonaktifkan faktor otomatis setelah instal ulang, ganti perangkat atau logout.

Di main, GET dan POST /pos/business/security adalah alur web khusus pemilik dengan authorization.policy.manage. LaravelBusinessOwnerSecurity memakai fallback owner_totp_required=true. Tidak ada izin menggunakan sesi tersebut dari mobile. Tim backend perlu menyepakati kebijakan per identitas lintas ruang, autentikasi ulang, pendaftaran aman melalui QR untuk Google Authenticator atau aplikasi TOTP kompatibel, konfirmasi sebelum aktif, pembatasan percobaan, pemulihan, audit, notifikasi dan pencabutan sesi saat perubahan. Jangan menyimpan secret atau kode di log maupun saved state.

## Kontrak untuk satu PR backend bersama

- DesktopPosServiceProvider dan auth.rs memakai POST /api/pos/desktop/v3/login, GET /api/pos/desktop/v2/snapshot dan POST /api/pos/desktop/v2/sync. Snapshot terkait lease serta identitas kasir/perangkat Windows. Tidak ada izin mobile yang terverifikasi. Jangan gunakan bearer atau sesi Windows.
- LaravelDesktopPosService mengirim id, name, price atomik, currency, scale, stock, tracks_stock opsional, category dan barcode. Fixture hanya stok terlacak. Foto belum ada di mapper main yang diperiksa. Selaraskan dengan #1001.
- SalesTrend.vue memakai GET /pos/business/reports/sales-trend dengan from/to, Asia/Jakarta dan sesi same-origin. currencies memuat currency, scale, gross_atomic, active_atomic, refunded_atomic, transactions dan days. Office menampilkan data sintetis. Uji kesetaraan outlet, batas hari, mata uang dan refund di sandbox.
- Sepakati registrasi perangkat, challenge TOTP, logout, revoke, izin aksi dan outlet untuk semua jalur termasuk tautan/notifikasi, katalog baca tanpa lease, laporan dan galat bersama. Server memvalidasi ulang setiap tindakan. Jangan buka shift, QR/member, CASH, printer, struk, tutup shift atau offline sebelum otorisasi terbatas, antrean persisten, idempotensi dan rekonsiliasi lulus. Uji timeout sesudah commit, restart dan reconnect hingga satu penjualan masuk laporan tepat sekali.

## Keputusan dan bukti yang masih diperlukan

Usulan minSdk 26 untuk membatasi matriks pengujian awal, tunggu inventaris OS dan uji pembanding PWA untuk kamera, printer, HID dan pemulihan. Kandidat ID id.oneqay.mobile.dev, id.oneqay.mobile.sandbox dan id.oneqay.mobile perlu validasi kepemilikan. Pisahkan GMS di adapter kamera, notifikasi dan printer. Satu jalur rilis per platform.

Lokal Windows hanya terdeteksi JDK PATH 26.0.1 dan Android Studio tanpa SDK pengguna. CI memakai SDK dan JDK sendiri. Uji TalkBack, font besar, split-screen, rotasi, kembali, proses mati, logout bersama dan jaringan putus. Warna tinta dan hijau terhadap putih dan latar pucat dihitung 6,54–14,78 banding 1. Periksa fokus, ikon, placeholder dan tema aktual. Untuk AAB gunakan pemegang kunci organisasi, Play App Signing dan jalur internal setelah otorisasi. Rollback dengan menutup draft atau revert perubahan pilot.
