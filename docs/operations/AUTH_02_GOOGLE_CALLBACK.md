## AUTH-02 | 21 Desember 2026 WIB | Perbaikan callback Google

Lab | zefry. Baseline main 2ded12c93c7e4f335e6d13fe9cd344a00a5f329e. Web oneqaydev dan worker pada 46b47763. PR #1007 lulus 106 pemeriksaan dan sudah digabung. Commit aplikasi berikutnya harus memakai hasil aktivasi sesudah pemasangan penyedia, bukan laporan sebelum rotasi.

### Bukti pada oneqaydev

[Catatan pengujian](https://github.com/labzefry/oneQay/pull/1006#issuecomment-7918275457). Google menerima akun penguji dan permintaan berbagi email. Setelah kembali ke register, formulir tidak terisi. Pada business-login muncul pesan yang sama tentang verifikasi belum selesai. Turnstile berhasil. Diagnostik CLI satu kali dengan kode tidak valid menghasilkan invalid_grant HTTP 400, JWKS HTTP 200 dan dua kunci dapat dibaca. Tidak ada kode otorisasi asli yang direkam. Cron diagnostik dicabut. Akar masalah callback belum terbukti.

### Perubahan dan verifikasi

Dukung kedua [issuer resmi Google](https://developers.google.com/identity/openid-connect/openid-connect#validatinganidtoken). Apple tetap terpisah. Pemeriksaan tanda tangan, waktu, audience, nonce, sub dan email terverifikasi tetap wajib. Referensi bantuan bersifat tetap dan tidak memuat rincian upstream.

| Referensi | Tahap |
|---|---|
| OA01 / OA02 / OA03 | Sesi atau origin / relay Apple / state atau kode callback |
| OA10 / OA11 / OA12 / OA13 | Koneksi token / klien / grant / respons token lain |
| OA20 / OA21 / OA22 | JWKS / waktu token / validasi JWT |
| OA23 / OA24 / OA25 | Penerbit atau penerima / nonce / identitas dan email |
| OA99 | Kesalahan tak terduga |

Pengujian lokal php tests/business-social.php dan npm run type-check berhasil. Cakupan termasuk kedua issuer Google, penolakan lintas penyedia, penerbit palsu, audience salah, token kedaluwarsa, nonce salah, email tanpa verifikasi dan penanganan kesalahan token. Tidak ada migrasi atau perubahan POS native.

OAuth tetap Testing. Setelah deploy uji kembali registrasi dan login. Untuk bisnis baru, gunakan data uji yang disetujui, verifikasi email dan buat kata sandi. Tautkan hanya browser pribadi setelah autentikasi lokal dan MFA bila berlaku. Keluar lalu masuk lagi dengan Google dan pastikan dashboard bisnis yang tepat terbuka. Pindahkan ke Production hanya setelah bukti tersebut tersedia. Bila regresi terjadi, pulihkan rilis sebelumnya dan worker dengan konfigurasi privat yang sesuai.
PR #1008 pada 1ddd5d0a memicu batas jalur sprint historis dan tes arsip cPanel. Gunakan pemeriksaan delta untuk branch ini dengan pohon aplikasi terkunci, manifest identik dan validasi langkah lama. Empat paket memerlukan izin sementara tersendiri. Hasil akhir dicatat pada PR.
