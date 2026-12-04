# oneQayDev — email pengajuan, TOTP, dan kesiapan rilis

Pemeriksaan read-only pada 4 Desember 2026 (WIB), target `oneqaydev.n07.my.id` dengan document root cPanel `public_html/oneqaydev.n07.my.id`. Bukti di bawah berlaku untuk oneQayDev.

## Bukti host dan antrean

| Pemeriksaan | Hasil |
| --- | --- |
| Runtime | API kapabilitas native publik melaporkan source `f628b946c2a369317f041f5da63b3f534b0c852b` dan `persistent_native_session=true`. |
| Deployment | Receipt privat `update-result.json` pada paket aktif mencatat `PERSISTENT_POS_RELEASE_PUBLISHED_ACCEPTANCE_PENDING`, `PERSISTENT_SESSION_MODULE_MIGRATION_VERIFIED`, 46 receipt migrasi dan 116 tabel. Bukti ini memenuhi rekonsiliasi source dan penerapan migrasi sesi historis pada target ini. |
| Worker | Satu cron oneQayDev berjalan setiap menit. Receipt 4 Desember 2026 pukul 15.46 WIB melaporkan source yang sama, `failed=false`, `mail.state=completed` dan `mail_processed=0`. |
| SMTP | Konfigurasi enabled dan tidak sedang pause. Agregat outbox menunjukkan empat pesan historis berstatus `SMTP_ACCEPTED`, semuanya pada percobaan pertama. Penerimaan server SMTP belum membuktikan penerimaan inbox. |
| Pengajuan | Satu pengajuan historis aktif memiliki email verifikasi awal dengan `SMTP_ACCEPTED`. Satu pengajuan historis masih `pending` dan tidak memiliki email verifikasi awal di outbox. Tidak ada email `queued`, `retry`, atau `failed` saat pemeriksaan. Belum ada korelasi antara pengajuan `pending` dan keluhan terbaru. |

Cek dilakukan pada receipt privat cPanel dan agregat database tanpa menyalin identitas merchant, token aktivasi, payload email, atau kredensial. Pengajuan `pending` masuk sebelum alur verifikasi otomatis terkini. Endpoint kirim ulang sudah dapat menerbitkan verifikasi untuk pengajuan `pending`/`invited` setelah pengguna menyetujui ketentuan saat ini. Endpoint tetap memberi respons generik bagi akun yang tidak memenuhi syarat.

## Hasil uji inbox

- Pada 4 Desember 2026, pendaftaran uji lewat halaman publik tercatat `invited` pukul 16.02.19 WIB. Outbox berubah ke `accepted` dengan kode `SMTP_ACCEPTED` pada percobaan pertama pukul 16.03.05 WIB, 46 detik setelah pendaftaran.
- Pemilik inbox mengonfirmasi pesan verifikasi masuk ke Inbox Gmail sekitar pukul 16.03 WIB. Uji ini menutup penerimaan inbox untuk satu pengajuan baru pada source live `f628b946`. Kirim ulang, pengajuan lama, aktivasi akun, dan login TOTP masih memerlukan uji tersendiri.

## Perubahan yang disiapkan

- Halaman pendaftaran membaca kode dan referensi dari struktur error HTTP yang sebenarnya. Untuk email yang sudah terdaftar, formulir kirim ulang terbuka dan menggunakan alamat yang tadi dimasukkan. Kegagalan kirim ulang tampil di formulirnya sendiri.
- Pengingat TOTP muncul di workspace bagi pemilik bisnis dengan profil yang menetapkan TOTP belum wajib. Dialog dapat ditunda, atau membuka pengaturan keamanan untuk setup dengan Google Authenticator, Microsoft Authenticator, atau aplikasi TOTP kompatibel. Verifikasi kata sandi, konfirmasi kode dan pencabutan sesi tetap memakai alur yang sudah ada.
- Jika Product Owner memilih alur login pertama sebelum enrollment untuk pendaftaran publik baru, host dapat mengaktifkan `ONEQAY_REGISTRATION_TOTP_AFTER_LOGIN=true` setelah review dan pilot. Default flag `false` mempertahankan kebijakan pendaftaran saat ini. Flag bekerja saat privileged TOTP aktif. Pengaturan akun yang sudah ada dan kebijakan pemilik platform tetap berlaku.
- Audit Composer pada baseline menemukan advisory untuk framework, TOTP dan Symfony, termasuk dua severity tinggi pada Laravel. Kandidat memperbarui enam paket terarah. Audit CI tetap wajib pada head final.

## Gate sebelum rollout

1. Jalankan CI pada head yang direview, termasuk pendaftaran, policy/auth, UI dan audit dependensi. Jangan gunakan commit dokumentasi sebagai pengganti sertifikasi aplikasi.
2. Ulangi pemeriksaan pengajuan pada kandidat yang terpasang dan uji kirim ulang lewat halaman publik dengan inbox yang disetujui. Catat waktu dan referensi HTTP, status outbox, hasil SMTP dan penerimaan inbox. Jika respons gagal sebelum outbox dibuat, telusuri referensi permintaan tersebut. Untuk pengajuan lama yang tepat, minta kirim ulang pemilik email melalui halaman pendaftaran dan verifikasi hasilnya. Jangan rotasi tautan merchant tanpa persetujuan.
3. Rehearsal opsi TOTP pada akun uji. Verifikasi login pertama, akses prompt dengan keyboard, penundaan, enrollment dan challenge setelah aktivasi. Cek pembatasan terhadap kasir dan pemilik platform. Sebelum mengaktifkan flag buat daftar akun pilot agar kebijakan enrollment mereka dapat direkonsiliasi. Mematikan flag memengaruhi pendaftaran berikutnya. Akun yang sudah dibuat dengan kebijakan opsional tetap memiliki kebijakan tersebut sampai ditangani lewat alur akun yang disetujui.
4. Gunakan artefak tersertifikasi dan operator yang terikat ke source, target dan predecessor aktual untuk rollout. Patch ini tidak membutuhkan DDL. Acceptance CASH, offline/reconnect, pemindai dan periferal Windows 0.2.8 masih memerlukan pilot terpisah. Issue [#856](https://github.com/labzefry/oneQay/issues/856) tetap mengikuti gate operasionalnya.

## Rekonsiliasi persiapan deploy

- Pemeriksaan wajib [PHP Foundation](https://github.com/labzefry/oneQay/actions/runs/47303599640) gagal saat pengujian memakai Laravel `12.69.0` sebagai versi runtime yang disetujui. Selaraskan pin runtime dan pengujian dengan `12.74.0`. Suite foundation lokal lulus, termasuk 312 verifikasi migrasi dan 127 verifikasi schema planning. Versi generator migrasi historis tetap `12.64.0`.
- Pin CI Laravel dan OTPHP diselaraskan dengan manifest dan lockfile kandidat. Pemeriksaan PHP untuk kedua pin lulus lokal. Pemeriksaan cakupan historis dan paket cPanel masih perlu direkonsiliasi pada PR. Contoh bukti sebelumnya adalah [Sprint30](https://github.com/labzefry/oneQay/actions/runs/47303598607), [Sprint268](https://github.com/labzefry/oneQay/actions/runs/47303600965) dan [cPanel onboarding](https://github.com/labzefry/oneQay/actions/runs/47303598326).
- [Kanal stable Windows](https://github.com/labzefry/oneQay/releases/tag/pos-windows-stable-v2) tetap menunjuk installer x64 `0.2.8`. URL installer dan tanda tangan manifest cocok dengan [aset rilis](https://github.com/labzefry/oneQay/releases/tag/pos-windows-v0.2.8). Kandidat web tidak mengubah source Windows atau paket UI bersama. Penerbitan versi Windows baru hanya berlaku setelah source dan gate publikasi untuk rilis itu terpenuhi.
- oneQayDev masih berjalan pada `f628b946`. Perubahan routing host memerlukan artefak `main` tersertifikasi, paket tanpa perubahan schema yang mengikat rilis aktif tersebut, dan otorisasi exact-source. Paket workspace lama mengikat predecessor yang berbeda.
