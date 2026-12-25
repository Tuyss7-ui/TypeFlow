# TypeFlow

TypeFlow adalah aplikasi Android native Kotlin yang menyediakan editor teks dan keyboard Android (IME) untuk memasukkan teks yang disiapkan pengguna ke kolom yang dipilih sendiri.

## Fitur
- Editor teks panjang dan penghitung karakter.
- Jeda antar karakter 0–1000 ms.
- Keyboard Android khusus melalui `InputMethodService`.
- Mulai, Jeda/Lanjut, Stop, progres karakter, dan Bersihkan.
- Pengiriman hanya dimulai setelah pengguna memilih kolom tujuan dan menekan **Mulai** di keyboard TypeFlow.
- Teks dan status disimpan di memori proses saja. Tidak memakai akun, database, riwayat, file, atau SharedPreferences.

## Keamanan dan privasi
- Backup Android dinonaktifkan (`allowBackup=false`).
- Cleartext network traffic dinonaktifkan. Aplikasi tidak memerlukan izin internet.
- Layanan keyboard hanya dapat diikat oleh komponen yang memiliki izin sistem `BIND_INPUT_METHOD`.
- TypeFlow menolak menjalankan pengetikan otomatis pada kolom password teks, password web, visible password, dan password angka.
- Tidak ada clipboard reader, analytics, akun, database, riwayat, file, atau penyimpanan permanen.
- Teks draft tetap berada di memori proses sampai dibersihkan atau proses dihentikan. Jangan masukkan data rahasia ke draft.
- Pengguna tetap harus memilih kolom tujuan dan menekan **Mulai** sendiri.
- Tidak ada penyamaran ketikan manusia, anti-deteksi, atau penghindaran pemantauan.

## Persyaratan build
- JDK 17
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Compile/Target SDK 35
- Minimum SDK 26

## Build lokal
```bash
gradle --version
gradle assembleDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`

## Build melalui GitHub Actions
Workflow `.github/workflows/android.yml` menjalankan unit test dan build saat pull request ke `main`, push ke `main` atau branch `stabilization/**`, dan saat dijalankan manual. Workflow menghasilkan APK debug sebagai artifact untuk pengujian. Rilis publik ditahan sampai signing key permanen tersedia agar pembaruan tidak gagal karena tanda tangan APK berbeda. Artifact yang dihasilkan bernama **TypeFlow-debug-apk**.

## Cara menggunakan
1. Install APK TypeFlow.
2. Tulis atau tempel teks, lalu atur jeda.
3. Buka pengaturan keyboard melalui tombol **Aktifkan / atur keyboard TypeFlow** dan aktifkan TypeFlow.
4. Buka aplikasi tujuan dan pilih kolom teks.
5. Ganti keyboard aktif menjadi TypeFlow melalui pemilih keyboard Android.
6. Tekan **Mulai** pada keyboard TypeFlow. Jeda/Lanjut dan Stop tersedia di panel yang sama.

## Batasan
- Input dihentikan saat kolom kehilangan fokus, keyboard ditutup, pengguna menekan Stop, atau input ditolak.
- Beberapa aplikasi membatasi atau menolak input dari IME pihak ketiga.
- Tidak menjanjikan kompatibilitas dengan semua aplikasi Android.
- Build APK tidak sama dengan pengujian pada perangkat fisik. Uji kembali pada perangkat target sebelum dipakai rutin.

## Catatan verifikasi
Build harus diverifikasi melalui hasil GitHub Actions. Keberadaan source code atau workflow saja bukan bukti bahwa APK sudah berhasil dibuat.
