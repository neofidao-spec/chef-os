# CHEF OS — Android (Kotlin + Compose + Room)

Aplikasi dapur offline untuk Android dengan data lokal di Room. Proyek ini ditulis native Kotlin dan dikompilasi lewat GitHub Actions.

## Status build

- Workflow: `.github/workflows/build-apk.yml`
- Run terakhir yang berhasil: `49865193519`
- Hasil: **BUILD SUCCESS**
- APK: `app-debug.apk`
- Ukuran: 16,481,355 bytes (~15,7 MB)
- SHA-256: `24605aca4d74f15bada68d2295fdaaa1baec8bd02ad6b78f200cdf4256636f1c`
- File lokal: `releases/chefos-debug-1.0.0.apk`

APK ini **debug build** dan belum ditandatangani untuk rilis. Untuk distribusi luar, perlu release signing dengan keystore sendiri.

## Cara build

Butuh JDK 17 dan Android SDK (AGP 8.2.2, Kotlin 1.9.22, KSP 1.9.22-1.0.17, Room).

```bash
./gradlew clean assembleDebug
```

APK hasilnya ada di `app/build/outputs/apk/debug/app-debug.apk`.

Di GitHub Actions:

```bash
gh run download 49865193519 -n chefos-debug-apk -D .
```

## Cara pasang

1. Kirim `chefos-debug-1.0.0.apk` ke HP.
2. Di HP, izinkan instalasi aplikasi dari sumber tidak dikenal untuk aplikasi file manager/browser yang dipakai.
3. Buka APK dan instal.
4. Buka CHEF OS, masuk dengan akun demo. Data demo di-seed otomatis saat pertama kali dibuka.

Catatan: APK debug tidak memakai Play Store testing; instal manual.

## Yang sudah berjalan

- Login lokal dengan hash PBKDF2.
- Dashboard ringkasan.
- Inventori: lihat bahan/batch dan tambah stok.
- Laporan: ringkasan pengeluaran.
- Menu More dan navigasi bottom.

## Yang masih placeholder

Halaman Resep dan modul lainnya masih menampilkan placeholder, belum form/CRUD penuh. Jadi APK ini membuktikan foundation, build, dan navigasi berjalan, tetapi belum merupakan versi dengan semua modul finished. Implementasi lanjutan diperlukan untuk Resep, Produksi, Pembelian, Waste, Menu, Asisten, Keamanan, dan Pengaturan.

## Batasan

- Satu perangkat, sinkronisasi multi-perangkat belum ada.
- Data hanya di Room pada perangkat.
- Belum diuji di emulator/perangkat fisik di lingkungan ini.
- Tidak ada PDF/export lanjut di versi ini.