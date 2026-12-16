# CHEF OS — Android (Kotlin + Compose + Room)

Aplikasi dapur offline untuk Android dengan data lokal di Room. Proyek native Kotlin dikompilasi lewat GitHub Actions.

## Status build

- Workflow: `.github/workflows/build-apk.yml`
- Run terakhir yang berhasil: `49877859469`
- Hasil: **BUILD SUCCESS**
- APK: `app-debug.apk`
- Ukuran: 16.777.095 bytes (~16,0 MB)
- SHA-256: `3b5b982e332dc1c97eb194ed3261b6abc4d83d668a9b0c454ecb051bbd6fa723`
- File lokal: `releases/chefos-debug-1.0.0.apk`

APK ini **debug build** dan belum ditandatangani untuk rilis. Untuk distribusi luar, perlu release signing dengan keystore sendiri.

## Semua modul yang sudah ada layar

- Dasar: dashboard ringkasan penjualan, biaya, stok, tugas, dan safety.
- Resep: membuat resep, mengelola bahan, melihat biaya per hasil.
- Inventori: daftar bahan/batch dan penambahan stok.
- Laporan: ringkasan harian, pengeluaran operasional, dan waste.
- Produksi: rencana produksi dan eksekusi dengan pengurangan stok.
- Pembelian: supplier, pesanan (PO), dan penerimaan semua barang.
- Keamanan pangan: catatan suhu, checklist kebersihan, dan batas aman.
- Karyawan: karyawan, tugas, absensi, training, dan shift.
- Waste: catatan pemborosan dengan pengurangan stok otomatis.
- Menu: katalog menu, biaya/margin, dan catatan penjualan.
- Asisten dapur: panduan offline pencarian.
- Pengaturan: pengguna, audit, setelan, backup JSON, dan restore JSON.

Backup menyalin JSON ke clipboard. Restore menempelkan JSON yang sama; semua tabel akan diganti dalam satu transaksi.

## Cara build

Butuh JDK 17 dan Android SDK (AGP 8.2.2, Kotlin 1.9.22, KSP 1.9.22-1.0.17, Room).

```bash
./gradlew clean assembleDebug
```

APK hasilnya ada di `app/build/outputs/apk/debug/app-debug.apk`.

Di GitHub Actions:

```bash
gh run download 49877859469 -n chefos-debug-apk -D .
```

## Cara pasang

1. Kirim `chefos-debug-1.0.0.apk` ke HP.
2. Izinkan instalasi aplikasi dari sumber tidak dikenal untuk file manager/browser yang dipakai.
3. Buka APK dan instal.
4. Buka CHEF OS dan masuk dengan akun demo. Data demo di-seed otomatis saat pertama kali dibuka.

Catatan: APK debug tidak memakai Play Store testing; instal manual.

## Batasan

- Satu perangkat; sinkronisasi multi-perangkat belum ada.
- Data hanya di Room pada perangkat.
- Belum diuji di emulator atau HP fisik di lingkungan ini.
- Sebagian modul masih CRUD dasar; tidak semua punya edit/hapus di layar.
- Backup/restore memakai salinan teks JSON ke clipboard/tempel, bukan file picker.
- APK debug, bukan release-signed.