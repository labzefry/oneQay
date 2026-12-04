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
