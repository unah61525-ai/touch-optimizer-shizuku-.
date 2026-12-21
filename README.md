# Touch & Display Optimizer (Shizuku)

Aplikasi Android utilitas berbasis Kotlin + Jetpack Compose dengan dukungan **Shizuku (Wireless Debugging / ADB)**.

## Fitur
- **Pointer Maks**: Mengatur `pointer_speed` ke maksimum (`7`).
- **Optimasi Layar Sentuh**: Menurunkan `long_press_timeout` dan `multi_press_timeout` ke `250ms`.
- **Lock 60 FPS**: Mengatur `min_refresh_rate` dan `peak_refresh_rate` ke `60 Hz`.
- **Custom DPI**: Mengubah kerapatan layar (`wm density`) dalam rentang aman `240–720` serta tombol Reset.

## Cara Build APK di GitHub Actions
1. Upload/push isi proyek ini ke repositori GitHub dengan branch utama `main`.
2. Buka tab **Actions** -> pilih workflow **Build Android APK** (berjalan otomatis saat push atau klik **Run workflow**).
3. Setelah selesai, unduh file **`app-debug-apk`** dari bagian **Artifacts**.
