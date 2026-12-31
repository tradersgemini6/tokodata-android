# TokoData — Aplikasi Android Analitik E-Commerce (100% Gratis)

Aplikasi Android native (**Kotlin + Jetpack Compose + Material 3 + Room**) yang menghadirkan fitur dan alur riset e-commerce / TikTok Shop lengkap setara **kalodata.com** — **100% gratis**, tanpa langganan, tanpa login wajib, dan tanpa iklan.

## Fitur Lengkap (Setara Modul Kalodata)

1. **Jelajah (Explore)**
   - Ringkasan KPI GMV pasar, pertumbuhan, total terjual & bauran kanal.
   - Kartu pintasan ke **TokoPilot AI** dan seluruh modul.
   - Snapshot Top Produk, Kreator, Toko, Video Viral, dan Livestream.
   - Tab **Diikuti (My Following)** yang tersimpan permanen di database lokal (Room).
   - Tab **Panduan** riset produk, kreator, konten, dan impor CSV.

2. **Produk (Product Analytics)**
   - Ranking & pencarian produk, filter kategori L1/L2/L3, komisi minimum, harga maksimum, pertumbuhan minimum, kanal dominan.
   - **Simpan Preset Filter** kustom di Room DB.
   - Urutkan berdasarkan GMV, Terjual, Pertumbuhan %, Komisi %, atau Rating.
   - **Detail Produk**: grafik tren GMV interaktif (tap/geser), donut bauran kanal (Video/Live/Kartu Produk), **AI Ringkasan Produk**, **AI Analisis Ulasan Pembeli** (sentimen positif/netral/negatif, pujian, keluhan, pertanyaan), **Kalkulator Komisi & Profit** (afiliator & seller), serta daftar Kreator, Video & Live terkait.

3. **Kreator (Creator Analytics)**
   - Ranking & filter tier (`Nano`, `Micro`, `Macro`, `Mega`), fokus konten (`Video`, `Live`, `Hybrid`).
   - **Detail Kreator**: metrik GMV/GPM/Konversi/ER, grafik tren, **Demografi Audiens** (gender, usia, top kota + ringkasan AI kecocokan), **Kontak Outreach** (salin Email/WA/Telegram), **Ekspor CSV + kontak**, dan **Jadwal Pantau Live**.

4. **Konten — Video & Iklan + Livestream**
   - **Video & Iklan**: filter Organik vs Iklan (ROAS), Hook Score, breakdown **Skrip Video** (Hook, Masalah, Solusi & Demo, CTA), salin skrip, dan **AI Tulis Ulang Skrip** (Hard-Selling, Storytelling, Edukasi, POV).
   - **Livestream**: filter sumber produk (`Toko Sendiri` / `Afiliasi`), grafik **menit-ke-menit** penonton vs lonjakan GMV lengkap dengan marker **Key Moments**, tips host, daftar produk yang dipromosikan, dan pengingat jadwal live.

5. **Kategori & Gambaran Pasar**
   - **Gambaran Pasar (Overview)**: KPI makro, tren GMV, donut kontribusi kanal nasional, pangsa pasar kategori L1.
   - **Analisis Kategori (L1 / L2 / L3)**: indikator **CR5** dan **Blue Ocean Score** untuk mencari sub-kategori berpeluang tinggi.

6. **Toko & Brand**
   - Ranking toko, detail toko, bauran kanal, produk & kreator afiliasi.
   - **Analisis Brand** (portofolio toko terkait, pangsa pasar, positioning).
   - **Bandingkan Kompetitor** side-by-side & ekspor CSV toko.

7. **AI Studio (100% Gratis)**
   - **TokoPilot** (mirip Kalopilot): chat bahasa natural membaca database lokal (opsional: bisa dihubungkan ke kunci Gemini API milik pengguna sendiri di Pengaturan).
   - **SkripClip** (mirip Kaloclip): generator 3 variasi hook 3 detik, outline skrip, caption & hashtag.
   - **AfiliasiBoost** (mirip Kaloboost): generator pesan outreach DM/WA & **Pipeline CRM** kolaborasi (`Tersimpan → Dihubungi → Kirim Sampel → Sudah Tayang → Deal`).

8. **Impor / Ekspor Data CSV & Pengaturan**
   - **Impor CSV data asli** dari TikTok Seller Center / Shopee / Excel ke database lokal Room sehingga ikut dihitung di ranking, KPI, dan TokoPilot AI.
   - **Ekspor CSV** (Produk, Kreator + Kontak, Toko) lewat Android Sharesheet.
   - Pemilih **Pasar/Negara** (`ID, MY, TH, VN, PH, SG, US, UK`), **Platform** (`TikTok Shop, Shopee, Tokopedia`), **Rentang Waktu** (`7, 14, 30, 90, 180 Hari`), **Mata Uang** (`IDR, USD, MYR, SGD, THB, GBP`), **Bahasa** (`ID / EN`), dan **Tema** (`Sistem / Terang / Gelap`).

## Transparansi Sumber Data
Karena data transaksi real-time TikTok Shop bersifat tertutup/berbayar, data bawaan aplikasi adalah **dataset simulasi realistis pasar Indonesia** untuk riset dan pembelajaran. Anda dapat mengimpor data CSV asli Anda sendiri kapan saja secara gratis.

Format header CSV impor:
```csv
nama,kategori,toko,harga,komisi,gmv,terjual,growth,rating
Serum Vitamin C Brightening 20ml,Kecantikan & Perawatan,GlowSaya ID,75000,18,1250000000,16666,48.5,4.9
```

## Build & Jalankan
- Dibangun dengan `compileSdk = 35`, `minSdk = 24`, Gradle `8.8`, AGP `8.6.1`, Kotlin `2.0.21`.
- Jalankan unit test & build APK:
  ```bash
  gradle testDebugUnitTest assembleDebug
  ```
- Output APK debug: `app/build/outputs/apk/debug/app-debug.apk`
