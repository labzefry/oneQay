# QA-03 | Hak akses dan pencetakan Windows

19 Desember 2026 WIB. Lab | zefry. [PR #1001](https://github.com/labzefry/oneQay/pull/1001), main a822b5db, baseline UI-02 2c02609d. Kandidat belum dirilis.

## Web dan layanan

- php apps/web/tests/business-role-administration.php memakai SQLite sementara. Delapan preset kasir, supervisor shift, manajer bisnis, pembelian, keuangan, pelanggan, SDM dan pengamat menghasilkan 256 kombinasi termasuk tanpa peran. Setiap langkah mengganti satu penugasan. Cek gabungan izin terhadap 29 izin, navigasi modul, aksi, penolakan lintas outlet, pencabutan, replay dan penolakan target lintas tenant. Ada pemeriksaan konteks kosong, pengelola tenant dan admin perangkat. Lulus 15.386 asersi. Ekspektasi gabungan berasal dari daftar preset. Cakupan ini tidak membuktikan setiap endpoint HTTP atau setiap konfigurasi peran kustom.
- desktop-enterprise.php (86), desktop-pos-sync.php (84), desktop-settings-routing.php (38), desktop-persistent-session.php (98) lulus lokal. Jumlah masing-masing termasuk fixture bersama.
- Modul menu-book berbagi izin katalog. Pengujian lama gagal pada delapan modul dan proses tetap sukses. Uji sekarang memeriksa daftar sembilan modul dan mengembalikan kegagalan proses saat muncul exception. Kesalahan awal pembanding aksi memakai kunci alih-alih nilai izin, dikoreksi sebelum uji ulang.

## POS dan perangkat

Dari apps/pos-desktop jalankan npm run build. Gunakan PowerShell 7 pada Windows dengan runtime Edge WebView2 dan direktori SDK tepercaya yang memuat Microsoft.Web.WebView2.Core.dll, Microsoft.Web.WebView2.WinForms.dll serta WebView2Loader.dll.

```powershell
pwsh -NoProfile -STA -File tests/webview2.ps1 -SdkDirectory $sdk
pwsh -NoProfile -File tests/virtual-printer.ps1
```

- WebView2 159.0.4402.55 merender dist pada WinForms dengan profil sementara tersendiri, Playwright lokal dan IPC Tauri sintetis. Profil uji dan PDF sementara berada di folder temp. Login, PIN, pembukaan shift, jual, QR, antrean, cetak ulang, dapur, perangkat, bahasa dan delapan kombinasi fitur stok/member/QR lulus. Pengujian mengubah snapshot saat tab stok aktif. POS kembali ke ringkasan jika fitur hilang dan membersihkan pilihan member atau hitungan tanpa hak. Validasi backend tetap berlaku.
- Kegagalan jaringan printer dan hasil spool tidak pasti memerlukan pesan spesifik. Uji salinan eksplisit berhasil tanpa pesan gagal yang tertinggal. Driver virtual Microsoft Print to PDF menerima dua pekerjaan sintetis GDI, memilih A4 untuk keduanya. PDF dibuat di test-results. WebView2 mencetak teks struk sintetis dari POS ke PDF secara terpisah dengan pemeriksaan MediaBox 58/80 mm (toleransi 1 mm).
- Chrome lokal dengan service-ui.cjs lulus pada laundry, kos dan homestay termasuk menu admin tersembunyi bagi kasir, shift, laporan, isolasi cetak dan lebar 1024.
- Rust memeriksa keberhasilan tulis, akhir halaman dan akhir dokumen. Tes delapan kombinasi dan pengirim TCP loopback berada di suite cargo test Windows. Hasil CI dicatat pada PR. Tidak ada Cargo lokal.
- Belum ada printer termal USB, Bluetooth, LAN atau laci kas di host. Uji fisik perlu memeriksa hasil ESC/POS, potong, buka laci, pemilihan dapur, putus koneksi dan salinan. Instalasi Tauri dengan akun pilot dan transaksi nyata tidak dijalankan.

## Risiko dan pemulihan

Hindari mencetak ulang otomatis jika status tidak pasti. Pastikan kasir memeriksa kertas dan transaksi terlebih dahulu. Sebelum rilis, uji perubahan izin ketika kasir offline dan setelah lease diperbarui. Jika ada regresi, revert commit QA-03 bersama pin snapshot CI lewat PR. Jangan hapus antrean kasir atau mengubah kebijakan produksi. Tidak ada migrasi, deployment atau perubahan kredensial.
