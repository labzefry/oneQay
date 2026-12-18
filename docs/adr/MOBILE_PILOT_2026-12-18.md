# MOB-01 · Pilot katalog mobile

Usulan 18 Desember 2026, menunggu konfirmasi perangkat dan pemilik. Mulai dari [fixture offline baca](../operations/MOBILE.md) dengan scan atau input manual, katalog, keranjang lokal dan pemulihan setelah proses ditutup. Bandingkan satu klien lintas platform dengan implementasi native pada perangkat sasaran. Ukur latensi scan, keterbacaan, akses kamera dan printer, ukuran build, biaya pemeliharaan, kemampuan tim serta lisensi dependensi sebelum memilih framework dan OS minimum.

| Perangkat | Kriteria dan kebutuhan |
| --- | --- |
| Android ponsel | Kamera ditolak, input barcode manual, rotasi, pemulihan dan TalkBack. Siapkan SDK, JDK dan runner. |
| Android tablet | Dua panel, split screen, scanner HID dan printer. |
| Huawei dengan GMS | Uji build Android pada model dan versi OS yang disetujui. |
| Huawei tanpa GMS | Uji ponsel dan tablet dengan layanan Google dimatikan, adapter kamera lokal, refresh manual, kebutuhan HMS dan distribusi AppGallery. |
| HarmonyOS NEXT | Evaluasi SDK, runner, format paket dan kebutuhan klien terpisah di perangkat nyata sebelum menyatakan dukungan. |
| iPhone | Safe area, Dynamic Type, VoiceOver, background/resume, akses Keychain. Siapkan macOS, Xcode dan TestFlight. |
| iPad | Multitasking, ukuran jendela dinamis, pointer, keyboard, scanner dan printer. |
| TV | Pertahankan proyeksi antrean terbatas tanpa informasi pelanggan. Evaluasi kontras jarak jauh secara terpisah. |

Pemilik produk menetapkan model pilot, versi OS, kanal, periferal dan pemegang kunci. Tim implementasi menyiapkan sandbox sintetis, ID aplikasi per lingkungan dan prosedur rotasi kunci. Ponsel dan tablet mendapat hasil uji terpisah. Belum ada paket native, kredensial distribusi atau uji perangkat pada tahap ini.
