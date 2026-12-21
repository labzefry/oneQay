# AUTH-03 | Web Apps | 22 Desember 2026 WIB

Baseline main 5186086819839d7c5e97085f86368c33d23c5de6. [Bukti deploy dan tes PR #1008](https://github.com/labzefry/oneQay/pull/1008#issuecomment-7922390198). Worker sehat. Registrasi dan login Google sama-sama gagal OA21. Header Date publik tidak menunjukkan selisih besar, tetapi tidak mengukur jam PHP dan iat secara langsung. Penyebab persis di server belum diketahui.

Firebase memeriksa iat sebelum aturan aplikasi. Gunakan decoder terpisah untuk Google dengan toleransi 30 detik yang sudah ditetapkan aplikasi. Setelah verifikasi tanda tangan, tolak exp yang sudah lewat atau tidak melebihi iat, nbf mendatang, dan iat lebih dari 600 detik yang lalu. Apple tetap ketat. Tanpa perubahan database, kredensial, tampilan dan POS native.

OA21 berarti format waktu tidak sesuai. OA26 menunjukkan waktu penerbitan atau awal berlaku di masa mendatang, OA27 kedaluwarsa atau urutan waktu salah, OA28 penerbitan terlalu lama. Jangan salin token atau data pengguna ke log.

Pengujian lokal di apps/web dengan php tests/business-social.php berhasil setelah menetapkan OPENSSL_CONF ke openssl.cnf XAMPP untuk proses tes. Percobaan pertama gagal membuat kunci fixture tanpa konfigurasi ini. Cakupan tambahan termasuk selisih 20 dan 90 detik, nbf mendatang, kedaluwarsa dalam dan di luar toleransi, iat lama, urutan waktu serta isolasi Apple.

Setelah CI, otorisasi SHA dan deploy, ikuti uji penerimaan AUTH-02. Pastikan bisnis benar setelah keluar lalu masuk lagi lewat Google sebelum publikasi. Jika regresi, pulihkan rilis AUTH-02 dan worker terkait.

PR #1009 pada 3ca85a45 menemui batas jalur regresi historis. Perbarui pemilih PR #1008 yang sudah digabung menjadi #1009, bandingkan langkah lengkap dengan main dan kunci perubahan, pohon aplikasi, dependensi dan migrasi. Izin arsip #1008 tidak digunakan kembali. Catat hasil akhir pada PR.
