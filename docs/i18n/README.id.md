# HangCraft (`com.northfield.hangcraft`)

HangCraft adalah studio tata letak dinding galeri profesional offline-pertama dan kalkulator koordinat paku presisi untuk Android, yang dirancang untuk unduhan organik tanpa pemasaran.

## Arsitektur &amp; Fitur

- **Studio Kanvas Geser/Zum Spasial**: Dibangun dengan grafis Jetpack Compose dan detektor gerakan multisentuh, memungkinkan pengguna mengatur karya seni berbingkai dengan presisi tingkat piksel pada dimensi dinding yang dapat disesuaikan.
- **Aturan Garis Tengah Setinggi Mata Museum 57 Inci**: Secara otomatis menghitung tinggi gantung optimal berdasarkan standar galeri profesional (57 inci / 145 cm dari lantai ke garis tengah bingkai).
- **Mesin Koordinat Paku Perangkat Keras**: Model matematis offset presisi untuk gantungan gigi gergaji, gantungan kawat, braket cincin-D, dan cleat titik ganda. Langsung mengeluarkan koordinat X/Y paku persis relatif terhadap referensi kiri atas dinding atau lantai.
- **Kalibrasi Dinding Kamera**: Menggunakan CameraX dan objek pengukuran referensi (kartu kredit, pita pengukur, atau penanda AR) untuk mengkalibrasi rasio skala dinding yang tepat.
- **Kurator Dinding Gemini 2.5 Flash Pro**: Saran tata letak AI perangkat/cloud dan rekomendasi keharmonisan palet warna bingkai.
- **Ekspor Cetak Biru PDF Pengeboran 1:1**: Menghasilkan templat pengeboran berskala penuh yang dapat dicetak dan ditempelkan langsung ke dinding.
- **Tingkat Play Billing v8 Pro &amp; Sinkronisasi Awan Firebase Opsional**: Mendukung penyimpanan offline lokal melalui Room dan sinkronisasi penyewa aman opsional melalui Firebase Firestore (`maani-apps`).

## Dual Rasa (Dual Flavors)
- `foss`: 100% sumber terbuka, nol analitik, nol pelacak, nol SDK berpemilik.
- `play`: Termasuk dukungan Google Credential Manager OAuth, Firebase Auth, dan Play Billing.

## Kebijakan Privasi
[Kebijakan Privasi](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## Lisensi
Apache License 2.0 - Copyright 2026 Northfield Software LTD
