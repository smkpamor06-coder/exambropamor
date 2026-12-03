# SAS SMK PAMOR - Safe Exam Browser (Android)

Proyek Android siap-build untuk ujian CBT (`https://sas.tkjpamor.my.id`).

## Cara Menghasilkan File `.apk` Tanpa Install Android Studio (Otomatis via GitHub)
1. Buat repository baru di GitHub (gratis), lalu upload seluruh isi folder ini ke repository tersebut.
2. Buka tab **Actions** pada repository GitHub Anda, pilih **Build Android APK**, lalu klik **Run workflow**.
3. Setelah selesai (~2 menit), unduh file APK siap instal pada bagian **Artifacts -> SAS-SMK-PAMOR-APK**.

## Cara Build Lokal via Android Studio
1. Buka folder `ExamPamorSafeBrowser` di Android Studio.
2. Pilih menu **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. Ambil file `.apk` di `app/build/outputs/apk/debug/app-debug.apk`.
