# Kebijakan Privasi — OptiMill (`com.northfield.optimill`)

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontak:** maanindersinghsidhu@gmail.com  
**Referensi Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#opti-mill

## 1. Pemrosesan Optik Mengutamakan Lokal
OptiMill menghitung jarak pupil (PD), simetri OD/OS monokular, tinggi segmen progresif, dan rasio pas bingkai ANSI sepenuhnya di perangkat Anda. Tidak diperlukan pendaftaran akun, dan tidak ada SDK iklan atau analitik perilaku pihak ketiga yang dibundel dalam OptiMill.

## 2. Akses Kamera & Pemilih Foto
- **Pemilih Foto Android:** Memberikan akses baca satu kali secara ketat ke satu gambar yang Anda pilih untuk dimuat ke Rig Kalibrasi atau Pemindai Rx.
- **Kamera (`android.permission.CAMERA`):** Digunakan hanya ketika Anda secara eksplisit memilih untuk mengambil foto kalibrasi atau resep. Foto tetap berada dalam memori volatil atau penyimpanan aplikasi lokal kecuali Anda secara eksplisit memicu tindakan ekspor atau sinkronisasi cloud pro.

## 3. Layanan Pro Opsional
- **Google Play Billing:** Langganan dan pembelian seumur hidup diproses secara aman oleh Google Play.
- **OCR Resep Gemini 2.5 Flash (Pro):** Saat Anda memicu OCR Rx atau tangkai bingkai, hanya teks resep yang dikirimkan atau foto yang dipilih yang dikirimkan melalui Logika AI Firebase untuk memparse parameter optik terstruktur.
- **Khasanah Optik Cloud Opsional (Pro):** Jika Anda memilih untuk masuk dengan Google Credential Manager di Pengaturan Lab, profil optik Anda disimpan di bawah catatan pengguna berlingkup tenan (`users/{uid}`) di Cloud Firestore. Anda dapat keluar atau menghapus profil kapan saja.

## 4. Ekspor & Penghapusan Data
Anda dapat mengekspor pengukuran Anda sebagai teks biasa, CSV, atau lembar PDF siap-optisien, atau menghapus profil tersimpan langsung di dalam tab Khasanah. Untuk penghapusan data atau pertanyaan dukungan, email maanindersinghsidhu@gmail.com.