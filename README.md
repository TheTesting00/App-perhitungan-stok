# GudangNexus — Aplikasi Stok Gudang, Barcode & Rekap Bulanan (Android)

Aplikasi mobile Android (Kotlin + Jetpack Compose) bertema **Cyber-Industrial Dark Glass** untuk menghitung jumlah stok gudang, mencatat keluar-masuk barang otomatis maupun manual, scan barcode kamera, serta rekap perhitungan bulanan & stock opname.

## Fitur Utama

1. **Hitung Stok Gudang Real-Time**
   - Total jenis barang (SKU), total seluruh unit stok di gudang, kategori, lokasi rak, dan peringatan otomatis saat stok menipis atau habis.
2. **Catat Otomatis & Manual Keluar-Masuk Barang**
   - **Mode Otomatis**: Scan barcode kamera (atau ketik/scan kode barang dengan scanner eksternal) langsung `+1 Masuk` atau `-1 Keluar`.
   - **Mode Manual**: Pilih barang, tentukan jenis transaksi (**Masuk**, **Keluar**, atau **Opname/Penyesuaian**), jumlah, dan catatan keterangan.
3. **Akses Multi-Pengguna dengan Akun Buatan Developer**
   - Tidak ada pendaftaran bebas untuk publik. Seluruh staf login menggunakan akun yang dibuat oleh **Developer / Admin** di menu **Akun** (atau lewat Firebase Authentication).
   - Setiap transaksi mencatat identitas petugas (`userName` & `userEmail`).
4. **Tema Cyber-Industrial Dark Glass**
   - Latar gelap obsidian dengan kartu efek kaca modern, aksen Neon Cyan / Emerald / Amber / Coral, dan angka tabular agar mudah dibaca di gudang.
5. **Scan Barcode Kamera (CameraX + ML Kit) & Input Kode Barang**
   - Mendukung scan EAN-13, EAN-8, UPC, Code 128, Code 39, QR Code, lengkap dengan tombol senter.
   - Jika barcode/kode belum terdaftar, aplikasi otomatis membuka formulir pendaftaran barang baru dengan kode barcode sudah terisi.
6. **Rekap Perhitungan Bulanan & Stock Opname + Ekspor CSV**
   - Menghitung **Stok Awal Bulan**, **Total Masuk**, **Total Keluar**, **Opname**, dan **Stok Akhir** setiap bulan secara otomatis.
   - Fitur **Input Jumlah Fisik (Stock Opname)** agar staf tidak lelah menghitung ulang semua barang dari nol.
   - Ekspor/Bagikan laporan bulanan dalam format CSV.

---

## Mode Operasi (Otomatis Terdeteksi)

### 1. Mode Demo Lokal (Siap Langsung Jalan Tanpa Setup Server)
Jika file `app/google-services.json` belum ditambahkan, aplikasi otomatis berjalan menggunakan database SQLite lokal dengan data contoh & akun bawaan developer:
- **Developer / Admin**: `dev@gudang.id` / `admin123`
- **Staf Gudang 1**: `staf1@gudang.id` / `staf123`
- **Staf Gudang 2**: `staf2@gudang.id` / `staf123`

### 2. Mode Cloud Sync (Firebase Auth + Cloud Firestore)
Agar seluruh staf di berbagai HP mengakses stok gudang yang sama secara real-time:
1. Buat project di [Firebase Console](https://console.firebase.google.com/).
2. Aktifkan **Authentication** (provider **Email/Password**) dan **Cloud Firestore**.
3. Daftarkan aplikasi Android dengan package name `com.gudangnexus.app`.
4. Unduh file `google-services.json` dan letakkan di folder `app/google-services.json`.
5. Deploy aturan keamanan Firestore (`firestore.rules`):
   ```bash
   npx -y firebase-tools@latest deploy --only firestore:rules
   ```
6. Buat akun Developer pertama di Firebase Authentication Console, lalu di Firestore buat dokumen `users/{UID}` dengan field:
   - `email`: email akun developer
   - `fullName`: nama developer
   - `role`: `"DEVELOPER"`
   - `isActive`: `true`
   - `createdAt`: timestamp (angka milidetik)
7. Setelah itu, Developer dapat langsung membuatkan akun untuk semua staf gudang dari dalam aplikasi di tab **Akun**.

---

## Cara Build APK Otomatis (GitHub Actions)

1. Push folder project `GudangNexus` ini ke repository GitHub (branch `main`).
2. Buka tab **Actions** di GitHub, lalu jalankan workflow **Build GudangNexus APK**.
3. Setelah selesai, unduh file APK dari bagian **Artifacts** (`GudangNexus-debug-apk`).
