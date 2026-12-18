# UI-02 | Ruang kerja lintas modul

19 Desember 2026 WIB. Lab | zefry. [Draft PR #1001](https://github.com/labzefry/oneQay/pull/1001), branch agent/enterprise-photo-mobile-20261218, main a822b5db, titik sebelumnya 238ca6bc. Status Unreleased.

## Cakupan

Kedua entry point mengimpor packages/ui-theme/workspace.css. Tema dipakai oleh 41 komponen halaman Web melalui entry point global. Cakupan ini berbeda dari jumlah halaman yang diuji visual. Aturan layar terpisah dari cetak. Navigasi desktop memakai NavigationToggle.vue dengan aria-controls dan aria-expanded. Status tampilan bersifat sementara. Hak akses dan tujuan menu tetap berasal dari aplikasi.

| Area | Dampak |
| --- | --- |
| Business dan POS Web | Bilah samping, pencarian, tab, formulir, indikator fokus, tabel, kartu, menu, laporan dan ringkasan operasional |
| Kinerja shift aktif, histori dan akuntabilitas stok | Tata letak laporan eksplisit, angka tabular, grid adaptif dan tabel bergulir lokal |
| Platform dan System | Navigasi panel kontrol, kartu, tindakan, masuk, pembaruan dan status |
| Preview, Foundation dan ErrorPage | Aturan tipografi, fokus, autentikasi dan panel melalui shell lokal |
| Website | Header, editor, fitur, pendaftaran, sampul dan lembar menu publik |
| POS Windows | Navigasi berkelompok, profil kasir, ringkasan, grafik, transaksi, shift, sinkronisasi, stok, pengaturan, dapur, keamanan, pembaruan dan dialog |
| Layanan bersama | Header, KPI, tab, daftar dan panel untuk laundry, kos dan homestay |

## Bukti lokal dengan data sintetis

[Web 1366](../evidence/workspace-2026-12-19/report-1366.png) | [Web 360](../evidence/workspace-2026-12-19/report-360.png) | [Ringkasan POS](../evidence/workspace-2026-12-19/pos-overview.png)

- Web npm run type-check dan npm run build, POS Windows npm run build (termasuk vue-tsc) lulus. Guard palet tujuh warna mencakup 31 stylesheet. Empat tes surface-colors lulus.
- Setelah kedua build, jalankan node apps/pos-desktop/tests/web-report.cjs dengan Playwright, atau CHROME_CHANNEL=chrome jika memakai Chrome lokal. Revisi setelah 7fe318cc memperluas sampel awal tujuh halaman menjadi 41 halaman Vue pada 1366 dan 360 piksel. Semua 82 render lulus pemeriksaan warna permukaan dan lebar dokumen. Pengujian mencocokkan daftar dengan berkas Vue, memuat bundel produksi lokal dan menyimulasikan data Inertia. Contoh kosong atau minimal tidak mencakup semua variasi data dan izin. Navigasi merchant diperiksa lewat Enter, Space serta Escape pada drawer.
- tests/ui.cjs pada Chrome dengan Tauri sintetis lulus termasuk navigasi keyboard, kasir, pembayaran, QR, kunci, ganti akun, dapur, perangkat, dashboard dan pembaruan. Bukti ini tidak mengesahkan instalasi fisik.
- Validasi CI mengunci perubahan UI dengan snapshot Git tambahan setelah 238ca6bc. Manifest workflow, pengujian regresi dan pembatasan migrasi dipertahankan. Empat tes arsip memerlukan izin sementara PR #1001. Catat hasil head dan pencabutan pada PR.

## Risiko dan pemulihan

Periksa tata letak setiap peran dengan label panjang, tabel padat, perangkat sentuh, WebView2 dan cetak sebelum rilis. Cek seluruh keadaan kosong, akses ditolak dan gagal jaringan. Risiko utama berupa prioritas CSS scoped dan ukuran panel. Jika bermasalah, revert semua commit UI-02 dan pin validasinya bersama melalui PR, lalu jalankan ulang tes. Tidak ada migrasi tambahan atau pergantian API dalam UI-02. Tidak ada merge, rilis atau deployment.
