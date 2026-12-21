# Kontrak backend oneQay Mobile untuk ditinjau

MOB-ANDROID · Usulan lintas platform dari [pilot #1002](https://github.com/labzefry/oneQay/pull/1002) · 19 Desember 2026 WIB. Dasar a822b5db61bcd3e0805797940c6ba4770d13bf69. Ikuti [MOBILE.md](MOBILE.md) untuk satu aplikasi dan dua ruang kerja. Dokumen ini tidak mengaktifkan rute, klien, izin atau transaksi. Nama field di bawah merupakan kebutuhan informasi, belum menjadi format jaringan.

## MOB-ANDROID · 21 Desember 2026 · Pembacaan tren Office

Perubahan 00b128867f2c7462da38da47fd597040e445d342 pada PR #1003 dan klien e59d663d600a3461338e225fde6b46bb532909c3 pada #1002. Kontrak calon, nonaktif secara bawaan. GET /pos/business/reports/sales-trend dengan Accept application/vnd.oneqay.mobile.v1+json mengharuskan HTTPS, sesi berizin, ONEQAY_MOBILE_CONTEXT_V1 aktif dan hanya parameter from dan to untuk 7 atau 30 hari inklusif. Rute web tanpa header tersebut mempertahankan format sebelumnya. BusinessReports::trend tetap memeriksa pos.reporting.sales-summary.view dan menggunakan sumber penjualan yang sama dengan web. Respons mobile berisi version 1, scope yang sama dengan GET /pos dan report berisi struktur web asli. Tidak ada penyalinan transaksi atau perubahan skema.

Klien memeriksa ulang hak Office sebelum meminta laporan. Respons salah lingkup, tidak konsisten atau kedaluwarsa harus ditolak. UI pilot belum terhubung ke akun. Sebelum aktivasi uji kecocokan angka per skala mata uang, WIB, penolakan kasir, akun dicabut dan isolasi tenant melalui HTTP di sandbox. Jika hasil berbeda, nonaktifkan flag. Hasil sebelumnya untuk sesi tidak mencakup revisi tren ini.

## MOB-ANDROID · Revisi 21 Desember 2026 · Kontrak v1 implementasi calon

PR #1003 menambah negosiasi representasi pada rute yang sudah ada. Konfigurasi ONEQAY_MOBILE_CONTEXT_V1 default false. Pertahankan nonaktif sampai review dan verifikasi server. Tidak ada URL baru. Header Accept: application/vnd.oneqay.mobile.v1+json memilih respons, bukan bukti identitas. Gunakan HTTPS, satu cookie jar baru dalam memori per sesi, tanpa cookie Chrome atau kredensial desktop. Jangan simpan badan permintaan, token atau data pengguna dalam log.

1. GET /business-login harus menghasilkan JSON version 1, status ready. Middleware web tetap bertanggung jawab atas sesi dan cookie XSRF-TOKEN. Wajib cookie Secure dan cookie sesi HttpOnly. Hentikan saat HTML, redirect, status tak terduga atau konfigurasi tidak sesuai.
2. POST /business-login dengan JSON email, password dan business_id opsional serta X-XSRF-TOKEN dari cookie sesi yang sama. Pertahankan pembatasan laju, pemetaan domain bisnis dan validasi server. Perbarui cookie setelah rotasi. Status ok 200 memungkinkan permintaan konteks. Status mfa_required 202 belum memberi akses. MFA_CHALLENGE_REQUIRED dilanjutkan lewat POST /auth/mfa/totp/challenge dengan code. Pada MFA_ENROLLMENT_REQUIRED jangan buka data bisnis. Pendaftaran faktor native belum diimplementasikan.
3. GET /pos dalam sesi aktif memeriksa kembali konteks terverifikasi dan izin. Baca version 1, scope berisi identity_id, tenant_id, organization_id, outlet_id dan device_id. workspaces hanya memuat office dengan sales_summary dan/atau operasional dengan cashier bila aksi dan rute tersedia. Kontrak awal untuk ritel. Bisnis layanan dan tanpa ruang ditolak. Tidak menyertakan URL platform, nominal atau lease. Navigasi tidak memberi otoritas tindakan. Server tetap memeriksa izin di setiap aksi.
4. POST /auth/logout dengan JSON kosong dan CSRF mengharapkan 204. Hapus memori lokal juga saat gagal. Jika koneksi gagal jangan klaim pencabutan berhasil. Jangan ulangi POST otomatis.

Regresi utama lewat php apps/web/tests/pos-operations-hub.php setelah composer install di apps/web. Uji HTTP sandbox yang masih diperlukan meliputi middleware cookie dan CSRF, 401/403/419/429, login tanpa MFA, tantangan dan registrasi, pergantian outlet, pencabutan, masa berlaku, logout serta regresi Inertia tanpa header. Versi ini belum memberikan katalog, transaksi atau lisensi distribusi. Rollback dengan menonaktifkan flag dan memulihkan konfigurasi terverifikasi. Catatan setelah bagian ini adalah riwayat dan sasaran lanjutan.

## Bukti yang bisa diuji

| Operasi saat ini | Batas pemakaian |
| --- | --- |
| GET /health/live dan GET /health/ready | [Rute](../../apps/web/routes/web.php) dan [controller](../../apps/web/app/Delivery/Http/HealthController.php). Status ok dan ready teramati pada oneQayDev. Tidak menguji akses data atau worker. |
| POST /auth/login dan POST /auth/logout | [Sesi web](../../apps/web/app/Delivery/Http/Identity/FirstPartySessionController.php) termasuk keadaan MFA tertunda. Jangan menyalin cookie atau menganggap sesi web memberi akses native. |
| POST /api/pos/desktop/v3/login, GET /api/pos/desktop/v2/snapshot dan POST /api/pos/desktop/v2/sync | [Provider desktop](../../apps/web/app/Providers/DesktopPosServiceProvider.php). Kontrak Windows. Tanpa penggunaan token, lease atau identitas Windows dari Android. |

Pemeriksaan publik dari Bash dengan curl dan jq. Tidak memakai kredensial, tidak mengikuti pengalihan dan tidak mencetak badan respons.

~~~bash
set -euo pipefail
for item in live:ok ready:ready; do
  path=${item%:*}
  curl -q --proto '=https' --max-time 15 --max-filesize 8192 -fsS \
    -w '\n%{http_code}' "https://oneqaydev.n07.my.id/health/$path" |
    jq -es --arg expected "${item#*:}" 'length == 2 and .[1] == 200 and .[0].status == $expected' >/dev/null
  echo "$path OK"
done
~~~

## MOB-ANDROID · Acuan paritas Office native

[OperationsHub.vue](../../apps/web/resources/js/pages/Pos/OperationsHub.vue) menampilkan [SalesTrend.vue](../../apps/web/resources/js/components/SalesTrend.vue) ketika intelijen tersedia. Endpoint web GET /pos/business/reports/sales-trend memerlukan sesi web same-origin. Unduhan PDF/XLSX di /pos/business/reports/sales/download juga perlu pemeriksaan izin. Keduanya merupakan acuan pengujian dan tidak memberikan akses kepada Android.

- Sesi mobile harus dapat masuk, menyelesaikan tantangan TOTP bila server memintanya, memuat konteks dan keluar tanpa Custom Tabs, WebView atau cookie dari browser. Jangan pernah menyimpan kata sandi. Saat status akses berubah, hapus grafik sebelumnya sebelum memuat laporan berikutnya.
- Bandingkan rentang inklusif 7 dan 30 hari dengan akhir hari kalender Asia/Jakarta yang sama. Kelompokkan menurut currency dan scale. Salin gross_atomic, active_atomic, refunded_atomic dan transactions secara independen. Isi tanggal yang hilang dengan nol hanya dalam grup valid. Jangan menampilkan nol untuk kegagalan atau akses terlarang.
- Uji klik titik, perubahan periode saat permintaan sebelumnya berjalan, tanpa data, lintas outlet, izin dicabut, mata uang kedua berskala 2, pembatalan dan pengembalian sebagian. Cocokkan hasil unduhan dengan filter dan izin. Jangan beri akses kendali platform berdasarkan peran pemilik usaha.

## Keputusan yang diperlukan sebelum koneksi native

Tim backend dan platform meninjau satu kontrak bersama. Catat metode, rute aktual, versi, masa dukungan, identitas klien, pembatasan laju, audit, dan contoh sintetis untuk tiap operasi yang disetujui. Jangan menebak URL dari nama operasi. Tanpa keputusan tersebut, pertahankan data uji lokal terpisah.

| Operasi | Hasil minimum dari server | Perilaku klien saat ditolak |
| --- | --- | --- |
| Masuk dan faktor kedua | Sesi perangkat dengan masa berlaku atau tantangan terbatas. OTP opsional secara bawaan untuk akun yang memenuhi kebijakan. Pertahankan kewajiban untuk akun istimewa. | Selama tantangan tertunda jangan berikan data bisnis. Tolak kode salah, kedaluwarsa, dan pemakaian ulang. |
| Konteks dan pencabutan | Identitas, tenant, outlet, ruang dan izin per tindakan, versi izin, masa berlaku dan pencabutan sesi. Server memeriksa lagi setiap permintaan. | Tanpa izin tutup akses. Satu ruang langsung dibuka. Dua ruang menampilkan pilihan. Bersihkan riwayat dan lindungi cache saat izin berubah. |
| Katalog dan foto | Produk dalam lingkup outlet, nominal atomik, mata uang dan skala, stok, versi foto atau tanda penghapusan, waktu sinkron dan penanda halaman. | Jangan tampilkan data tenant lain. Hapus foto usang termasuk setelah akses dicabut. |
| Laporan Office | Rentang waktu, zona waktu outlet, definisi penjualan dan pembatalan yang sama dengan web serta rincian menurut izin. | Tolak akses kasir tanpa izin laporan, termasuk tautan langsung. |
| Pembayaran dan status | Identitas shift, kunci idempotensi persisten, status final dan referensi struk yang dapat direkonsiliasi. | Jika status tidak diketahui, tahan perpindahan, jangan menerbitkan kunci baru. Transaksi offline tetap mati. |
| Keluar perangkat bersama | Batalkan otoritas sesi di server. | Hapus rahasia sesi dan riwayat. Karantina keranjang terikat pemilik, tenant, outlet, hak dan shift. |

## Skenario penerimaan di sandbox

1. Uji profil Office, kasir, gabungan, kosong dan dicabut. Saat izin dicabut ulangi permintaan langsung dan buka tautan lama. Pastikan tidak ada data yang terbaca. Periksa login tanpa tantangan, aktivasi mandiri, tantangan wajib dan logout.
2. Gunakan dua tenant dengan ID produk sama. Ganti foto di Office, sinkronkan POS, lalu hapus foto. Ulangi saat jaringan lambat dan setelah proses mati. Pastikan foto dan keranjang tetap terpisah.
3. Dengan harga sintetis 18500 atomik dan skala 0, beli dua unit tanpa potongan atau pajak. Putus koneksi setelah commit, mulai ulang dan rekonsiliasi kunci yang sama. Harus ada satu struk, satu perubahan stok dua unit dan satu penjualan sebesar 37000 di Office untuk outlet dan zona waktu yang sama.
4. Simpan bukti terpisah untuk simulasi, perangkat, sandbox dan aktivasi. Catat SHA sumber, hash artefak, versi API, status worker, receipt privat yang disamarkan, backup dan hasil rehearsal rollback. Jangan sertakan identitas pelanggan atau rahasia.

## Keputusan rilis

Pemilik backend dan keamanan memverifikasi skenario sebelum aktivasi terbatas. Hentikan perluasan jika ada sesi lintas tenant, pembayaran ganda, atau selisih laporan. Matikan akses mobile melalui mekanisme server yang telah diuji, pertahankan catatan transaksi, rekonsiliasi operasi tertunda dan pulihkan rilis sebelumnya sesuai prosedur operator. Usulan dokumen ini sendiri cukup dibatalkan dengan revert tanpa perubahan hosting.
