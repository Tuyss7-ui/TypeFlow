# TypeFlow

TypeFlow adalah aplikasi Android native Kotlin yang menyediakan editor teks dan keyboard Android (IME) untuk memasukkan teks yang disiapkan pengguna ke kolom yang dipilih sendiri.

## Fitur
- Editor teks panjang dan penghitung karakter.
- Jeda antar karakter 0–1000 ms.
- Keyboard Android khusus melalui `InputMethodService`.
- Mulai, Jeda/Lanjut, Stop, progres karakter, dan Bersihkan.
- Pengiriman hanya dimulai setelah pengguna memilih kolom tujuan dan menekan **Mulai** di keyboard TypeFlow.
- Teks dan status disimpan di memori proses saja. Draft dan status teks aktif berada di memori proses. Preferensi ukuran editor disimpan lokal melalui SharedPreferences.

## Keamanan dan privasi
- Backup Android dinonaktifkan (`allowBackup=false`).
- Cleartext network traffic dinonaktifkan. Aplikasi menggunakan koneksi HTTPS hanya untuk pemeriksaan metadata pembaruan.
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
Workflow `.github/workflows/android.yml` berjalan saat push ke branch `main` atau secara manual melalui tab Actions. Artifact yang dihasilkan bernama **TypeFlow-debug-apk**.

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

## Module status

| # | Module | Status |
|---:|---|---|
| 1 | Input Engine | Active |
| 2 | Compatibility | Active |
| 3 | Unicode Handler | Active |
| 4 | Focus Handler | Active |
| 5 | Error Handler | Active |
| 6 | Detection Diagnostics | Passive diagnostics only |
| 7 | False Positive Testing | Authorized false-positive evaluation |
| 8 | Automation Concealment | [RESEARCH ONLY — NOT IMPLEMENTED] |
| 9 | Transparency Mode | Default ON; configurable in app settings |

### Transparency Mode

Transparency Mode is enabled by default using the preference key `typeflow_transparency_enabled`. When enabled, the IME displays an automation disclosure in its keyboard panel and writes local Android logcat session markers under `TypeFlow-Automation`.

These local logs are not guaranteed to be visible to a target website. A web-side `CustomEvent('typeflow:start', { detail: { automated: true } })` is only an opt-in integration for a web application that explicitly installs a compatible bridge and listener; an Android IME cannot dispatch that event into arbitrary websites. It is not a universal detection or disclosure mechanism.

See [ETHICS.md](ETHICS.md), [automation concealment research](docs/research/automation-concealment.md), and [audit log](docs/research/audit-log.md).
