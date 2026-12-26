# The Warriors (Android Port: ARM64 + ARMv7)

Port khusus **The Warriors (PSP)** berbasis **Jetpack Compose + Material 3 + Libretro (`PPSSPP`)** yang otomatis menyesuaikan performa untuk **semua kelas perangkat**:
- **Entry-Level (LOW — 32-bit / RAM ≤ 4 GB):** 1x PSP, Auto Frameskip, Skip Effects, Lazy Textures, Audio Mode Stabil anti-gremesek, dan fallback OpenGL ES 2.0.
- **Menengah (MID — Helio G100 / Mali-G57):** 1x PSP Buffered lancar (opsi 2x HD tersedia), Auto Frameskip, Lazy Textures, Audio Mode Seimbang, dan pembacaan ISO cepat bebas FUSE.
- **Flagship (HIGH — Snapdragon / Dimensity):** 2x–3x HD, Cache ISO di RAM, tekstur halus, Audio Mode Delay Rendah, dan dukungan 16 KB page-size (Android 15/16).

## Fitur Utama
- **Kunci Khusus The Warriors** — Memvalidasi header asli `UMD_DATA.BIN` / `PARAM.SFO` di file `.iso`, `.cso`, maupun `.pbp` (`ULUS-10213` USA / `ULES-00483` Europe) dan otomatis memblokir game lain termasuk seri Warriors lainnya.
- **Audio Low-Delay Anti-Gremesek** — Callback *ring buffer* AAudio (16K frame) dengan profil Delay Rendah / Seimbang / Stabil, *resampler* linear 44.1 kHz ↔ 48 kHz, *fade-in/out* halus di setiap underrun, serta pemulihan otomatis saat rute audio berubah.
- **Kontrol Sentuh & Gamepad** — Kontrol layar sentuh *frosted* bertema *The Warriors*, dukungan penuh Bluetooth/USB gamepad termasuk trigger analog `L2`/`R2`, `L3`/`R3`, dan Live Gamepad Tester.
- **Tampilan Kustom & Profil Grafis** — Tema gelap obsidian-crimson ala *The Warriors*, profil grafis instan, pengaturan driver/GPU, serta menu jeda dalam game dengan tombol kembali dan pengalih mode audio langsung.

## Hasil Build GitHub Actions (Pilih Sesuai HP)
Workflow **Build The Warriors APK** berjalan otomatis saat push ke `main`/`master` dan menghasilkan 3 artifact:
1. **`The Warriors (arm64-v8a)`** — Paling ringan untuk HP modern 64-bit.
2. **`The Warriors (armeabi-v7a)`** — Paling ringan untuk HP lama / 32-bit.
3. **`The Warriors (Universal)`** — Fallback untuk semua perangkat jika ragu memilih ABI.
