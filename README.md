# TypeFlow

TypeFlow adalah aplikasi Android native Kotlin yang menyediakan editor teks dan keyboard Android (IME) untuk memasukkan teks yang disiapkan pengguna ke kolom yang dipilih sendiri.

## Fitur
- Editor teks panjang dan penghitung karakter.
- Jeda antar karakter 0–1000 ms.
- Keyboard Android khusus melalui `InputMethodService`.
- Mulai, Jeda/Lanjut, Stop, progres karakter, dan Bersihkan.
- Pengiriman hanya dimulai setelah pengguna memilih kolom tujuan dan menekan **Mulai** di keyboard TypeFlow.
- Teks dan status disimpan di memori proses saja. Tidak memakai akun, database, riwayat, file, atau SharedPreferences.

## Persyaratan build
- JDK 17
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Compile/Target SDK 35
- Minimum SDK 23

## Build lokal
```bash
gradle --version
gradle assembleDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`

## Build melalui GitHub Actions
Workflow `.github/workflows/android.yml` berjalan saat push ke branch `main` atau secara manual melalui tab Actions. Artifact yang dihasilkan bernama **TypeFlow-debug-apk**.

## Cara menggunakan
1. Install APK TypeFlow.
2. Tulis atau tempel teks, lalu atur jeda.
3. Buka pengaturan keyboard melalui tombol **Aktifkan / atur keyboard TypeFlow** dan aktifkan TypeFlow.
4. Buka aplikasi tujuan dan pilih kolom teks.
5. Ganti keyboard aktif menjadi TypeFlow melalui pemilih keyboard Android.
6. Tekan **Mulai** pada keyboard TypeFlow. Jeda/Lanjut dan Stop tersedia di panel yang sama.

## Batasan dan privasi
- Tidak ada penyamaran ketikan manusia, anti-deteksi, atau penghindaran pemantauan.
- Kolom password, kolom sensitif, dan aplikasi tertentu dapat membatasi atau menolak input IME.
- Input dihentikan saat kolom kehilangan fokus, keyboard ditutup, pengguna menekan Stop, atau input ditolak.
- Karena hanya memakai memori proses, teks akan hilang ketika proses aplikasi dihentikan atau perangkat melakukan restart.
- Tidak menjanjikan kompatibilitas dengan semua aplikasi Android.

## Catatan verifikasi
Build harus diverifikasi melalui hasil GitHub Actions. Keberadaan source code atau workflow saja bukan bukti bahwa APK sudah berhasil dibuat.
