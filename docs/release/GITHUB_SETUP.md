# Setup GitHub Dawn-V3 (jalur SSH, repo publik baru)

Tujuan: repo baru **Dawn-V3** berisi shell Compose basic, tanpa menimpa repo lama.
SSH sudah dikonfigurasi pada kunci `~/.ssh/id_ed25519_dawnv1` (public key dipasang di
akun GitHub `Ainuzero`). `gh` tidak memakai token, jadi pembuatan repo dilakukan di web;
push memakai SSH.

## 1. Pastikan SSH dikenali

```bash
ssh -T git@github.com
# Harus: Hi Ainuzero! You've successfully authenticated, but GitHub does not provide shell access.
```

## 2. Buat repo kosong baru di web

1. Buka <https://github.com/new>.
2. Repository name: `Dawn-V3`.
3. Visibility: **Public**.
4. Jangan centang **Add a README file**, **.gitignore**, atau license — repo harus kosong
   agar push pertama tidak konflik.
5. Klik **Create repository**. Jangan menyalin perintah dari halaman berikut.

## 3. Push dari sesi ini

Dari root folder `Dawn-V3/`:

```bash
bash scripts/push-remote.sh Ainuzero Dawn-V3 main
```

Script memeriksa SSH, memasang remote SSH, dan menolak menimpa `main` bila remote ternyata
sudah berisi sejarah berbeda (kecuali `FORCE_MAIN=1` secara sadar).

## 4. Build pertama

1. Tab **Actions**: `android-ci` terpicu otomatis pada push `main` (JDK 17, Gradle 8.9,
   `testDebugUnitTest` + `assembleDebug`).
2. Jalankan manual **Android Debug APK** (`android-debug-apk.yml`) untuk artifact
   `dawn-v3-debug-apk` + `apk-sha256.txt`.
3. Verifikasi checksum, pasang ke Infinix GT 30 Pro sesuai `docs/release/install-guide.md`.
4. Bila CI merah, unduh artifact `ci-failure-reports` dan buka issue dengan template bug.

## 5. Fork sebagai spike (terpisah, bukan isi repo ini)

Repo upstream berat tidak di-fork ke dalam Dawn-V3 sebelum Phase 1 punya bukti build:

| Kandidat | Alasan terpisah |
|---|---|
| `atsushieno/uapmd` | AGP/NDK/CMake berat; butuh `aap-core` + `aap-ara` publish ke mavenLocal |
| `vocoder712/OpenUtauMobile` | .NET MAUI, bukan Kotlin; README menyatakan belum stabil |
| Engine lain (Oboe/FluidSynth/miniaudio) | Dipilih setelah shell basic dapat APK teruji |

Bila sebuah repo di-fork nanti, simpan di ruas terpisah, pertahankan LICENSE/NOTICE asli,
dan hubungkan melalui interface kecil (ADR-0001/0002).

## Secret opsional

| Secret | Kapan dipakai |
|---|---|
| `GEMINI_API_KEY` | Workflow agent; dilewati bila kosong |
| `ANDROID_KEYSTORE_BASE64` + `ANDROID_KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD` | Rilis signed APK (Phase 11); debug APK tidak perlu |

Jangan commit keystore/token; `.gitignore` sudah menutup `*.jks`, `*.keystore`, `secrets.properties`.
