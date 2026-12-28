# OptiMill — Pengukur PD & Lensa (Indonesian)

**OptiMill** (`com.northfield.optimill`) adalah ruang kerja pengukuran jarak pupil (PD) optik offline, tinggi segmen progresif, dan pas bingkai ANSI untuk Android, yang direkayasa oleh **Northfield Software LTD**.

## Kapasitas Utama
- **Kunci Perspektif Lebar Kartu:** Penskalaan milimeter planar yang dikalibrasi terhadap kartu ISO/IEC 7810 ID-1 (`85.60 mm`), koin referensi (`24.26 mm`), atau bentang penggaris `50.00 mm` dengan kompensasi kemiringan perspektif.
- **Lup Pupil Sub-Milimeter Diperbesar 6x Mata Ganda:** Retikel `Canvas` Compose terpisah interaktif untuk penyelarasan batang hidung OD (Kanan), OS (Kiri), dengan tanda vernier `0.5 mm`, haptik taktil, dan penyesuaian D-pad presisi `0.1 mm`.
- **Lab Tinggi Segmen Progresif & Pas Bingkai ANSI:** Mengukur tinggi segmen pelek bawah, PD bingkai (`A + DBL`), desentrasi per mata, dan putusan pas klinis.
- **Pemrosesan Offline Tanpa Akun & Impor Pemilih Foto:** Semua perhitungan inti PD dan pas bingkai berjalan secara lokal tanpa login, iklan, atau paywall.
- **OptiMill Pro (Google Play Billing v8):** Membuka kunci OCR resep Rx & cap tangkai multimodal Gemini 2.5 Flash, profil optik keluarga tak terbatas, ekspor PDF optisien bermerek, prasetel konvergensi jarak baca kustom, dan sinkronisasi Khasanah Cloud opsional yang diisolasi tenan.

## Arsitektur & Pembuatan
- **Bahasa & UI:** Kotlin, Jetpack Compose, Material 3 (palet `Precision Optometry Lab`, angka tabular), Widget Layar Beranda Jetpack Glance.
- **Persistensi:** Room (`exportSchema = true`) + Preferensi DataStore.
- **Cloud & AI (Opsional / Pro):** Logika AI Firebase (`gemini-2.5-flash`), Google Credential Manager + Otentikasi Firebase Multi-Tenan (`opti-mill-v4zb0`), Cloud Firestore Bernama (`opti-mill`).
- **Target SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.