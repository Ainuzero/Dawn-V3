# Riset 01 — UAPMD (kandidat engine/sequencer DAW)

> Tanggal inspeksi: 2026-12-14 (WIB). Sumber: GitHub REST API + file mentah yang disimpan di
> `docs/research/raw/`. Semua angka commit harus diverifikasi ulang saat spike build (ADR-0001).

## 1. Identitas repo

| Item | Nilai |
|---|---|
| URL | https://github.com/atsushieno/uapmd |
| Default branch | `main` |
| Commit SHA (terperiksa) | `56bc1b9e5b9c40af7a032cfb085e87eb3cd10b6b` |
| Commit date | 2026-12-13T13:59:51Z |
| Pushed at | 2026-12-13T14:00:12Z (aktif) |
| License (repo root) | **MIT** (`LICENSE`, Copyright (c) 2024-2026 Atsushi Eno) |
| Bahasa utama | C++ (core) + Kotlin/Java (Android app) |
| Deskripsi resmi | "MIDI 2.0 native audio plugin hosting and DAW sequencer engine libraries" |

Catatan lisensi: README menyatakan inti MIT; modul opt-in tertentu (mis. ARA support,
`aap-ara`) berlisensi Apache-2.0. Setiap dependency transitif dan file native harus diaudit
ulang (lihat `docs/research/license-matrix.md`).

## 2. Klaim kemampuan (dari README `uapmd-README.md`)

- Sequencer engine lintas platform: Android, Linux, iOS, desktop, web (wasm).
- Import Standard MIDI File (SMF) sebagai clip atau split per-track; MIDI 2.0 clips.
- Project save/load (format `.uapmdz`).
- Audio clip recording; offline WAV renderer (`uapmd-apply` merender `.uapmdz` ke WAV tanpa GUI).
- Plugin hosting AAP di Android; track freezing, latency compensation, DAG, plugin scan.
- Proof-of-concept aplikasi `uapmd-app` (desktop / Android / iOS / web).
- Autosave/Recovery di Android (checkpoint periodik, menu Project → Load from autosave).

Klaim ini **belum diverifikasi build/run** untuk DAWN; statusnya "klaim upstream", bukan bukti DAWN.

## 3. Bukti struktur Android (path `android/`)

Berdasarkan tree `docs/research/raw/uapmd-tree.txt`:

- `android/settings.gradle.kts` — `rootProject.name = "uapmd"`, `include(":app")`;
  repository `mavenLocal()`, `google()`, `mavenCentral()`; plugin foojay toolchains resolver.
- `android/app/build.gradle.kts`:
  - `namespace = "dev.atsushieno.uapmd"`, `applicationId = "dev.atsushieno.uapmd"`
  - `compileSdk = 37`, `targetSdk = 37`, `minSdk = 31`
  - `ndkVersion = "29.0.14206865"`; `externalNativeBuild cmake` path `src/main/cpp/CMakeLists.txt`,
    CMake `version = "4.1.2"`, `cppFlags -std=c++23 -fexceptions`, `ANDROID_STL=c++_shared`
  - ABI filter: `arm64-v8a`, `x86_64`
  - Argumen CMake: `UAPMD_ENABLE_ARA=ON`, `MIR=ON`, `BASIC_PITCH=ON`, `DEMUCS_CPP=ON`,
    `LIBROSA_CPP=ON`, `DRUM_SCRIPT=ON`, `JSFX=ON`; `AAP_DIR`; CPM cache
  - Dependency: `androidx.core-ktx`, `appcompat`, `startup-runtime`, `material`,
    `files("../external/SDL3-3.4.0.aar")`, `androidaudioplugin` 0.12.2 (+manager, +ara 0.1.2),
    `oboe` 1.11.0
  - Java compatibility 11 (host native C++ tetap butuh toolchain NDK)
- `android/gradle/libs.versions.toml`: `agp = "9.4.1"`, `androidSdkTools = "36.1"`.
- `android/.gitmodules`: submodule `external/uapmd` (core) dan `external/aap-core`;
  README Android juga membutuhkan `external/aap-ara` (di-checkout terpisah, bukan di gitmodules ini).
- Manifest: permission `RECORD_AUDIO`; `AudioPluginClientInitializer` via androidx.startup;
  `attribution audioPlayback`; activity fullscreen; receiver untuk JS automation.
- Native: `android/app/src/main/cpp/` (CMake) + SDL3 AAR di `android/external/SDL3-3.4.0.aar`.

## 4. Bukti CI upstream (`docs/research/raw/uapmd-android.yml`)

Workflow `build android` **opt-in** (`workflow_call` / `workflow_dispatch`), bukan dijalankan tiap push:

- Runner `ubuntu-24.04`; JDK 17 temurin.
- `actions/checkout@v6` dengan `submodules: recursive`.
- Checkout eksplisit `atsushieno/aap-core` → `android/external/aap-core` dan
  `atsushieno/aap-ara` → `android/external/aap-ara` (ref dapat diinput).
- Cache Gradle dan cache CPM (`~/.cache/CPM/uapmd`).
- `cd android/external/aap-core && ./gradlew publishToMavenLocal`
- `cd android/external/aap-ara && :androidaudioplugin-ara:publishToMavenLocal`
- `cd android && ./gradlew assembleDebug bundleRelease` (env `CPM_SOURCE_CACHE`)
- Release bundle ditandatangani dengan secrets `SIGNING_KEY_BASE64 / SIGNING_KEY_ALIAS /
  SIGNING_KEY_STORE_PASSWORD / SIGNING_KEY_PASSWORD`; artifacts upload `build-android`;
  log kegagalan (reports, outputs, `.cxx`) diupload saat gagal.

Implikasi: proof-of-build Android UAPMD butuh NDK 29 + CMake 4.1 + CPM dependency download
+ dua repo sibling yang dipublish ke mavenLocal. Bukan build Gradle ringan.

## 5. Penilaian awal (bukan keputusan final)

| Kriteria | Temuan |
|---|---|
| Lisensi kode | MIT (inti); modul Apache-2.0; native dependency harus diaudit |
| Kesiapan build Android | Ada workflow upstream, tapi berat: NDK, CMake C++23, submodule + sibling repo |
| Fitur inti DAW | SMF import, project save/load, offline WAV renderer (klaim upstream) |
| Beban integrasi | Tinggi kalau dijadikan fondasi UI DAWN; UI upstream berbasis SDL/ImGui + SurfaceView |
| Kesesuaian free CI | Mungkin, tapi konsumsi menit tinggi (NDK/CMake/CPM cache) dan perlu diperhitungkan kuota |
| Rekomendasi | **Spike terpisah** (ADR-0001), jangan merge buta ke shell Compose DAWN V3 |

## 6. Langkah spike berikutnya (belum dijalankan di sesi ini)

1. Fork/pin `atsushieno/uapmd` pada SHA di atas setelah token GitHub tersedia.
2. Jalankan `android.yml` lewat `workflow_dispatch` di runner publik; simpan log durasi,
   ukuran APK, dan konsumsi menit.
3. Pasang debug APK di Infinix GT 30 Pro; uji launch, import SMF contoh, save/load, WAV render.
4. Catat hasil di `docs/research/build-feasibility-report.md` dan perbarui ADR-0001 dengan bukti.

## 7. Recheck 2026-12-14 (pass 2)

> Sumber: GitHub REST API refresh 2026-12-14; data mentah terstruktur di
> `docs/research/raw/uapmd-metadata.json`. **Semua run CI dan aset APK di bawah adalah
> bukti pihak ketiga** dari repositori `atsushieno/*` milik upstream; bukan build, artefak,
> atau kepemilikan DAWN V3. Bagian 1–6 di atas tidak diubah; deltas dicatat di 7.6.

### 7.1 Metadata repo terbaru (`atsushieno/uapmd`)

| Item | Pass 1 (2026-12-13) | Pass 2 (2026-12-14) | Status |
|---|---|---|---|
| Default branch | `main` | `main` | sama |
| HEAD full SHA | `56bc1b9e5b9c40af7a032cfb085e87eb3cd10b6b` | `0e89a09df20fa440b277e2f70495c889941402c8` | **BERUBAH** |
| Commit date (committer) | 2026-12-13T13:59:51Z | 2026-12-14T04:17:26Z | **BERUBAH** |
| Commit message | "slightly improve mars_sfizz_android.uapmdz." | "graph: fix volume node which was disconnected on DAG. (Codex)" | **BERUBAH** |
| Pushed at | 2026-12-13T14:00:12Z | 2026-12-14T04:18:56Z | **BERUBAH** (repo masih aktif) |
| License SPDX (root) | MIT | MIT | sama |
| Archived / stars / open issues | false / 44 / 16 | false / 44 / 16 | sama |
| Latest tag | (tidak tercatat) | `0.7.0` @ `9f708d3300b4a6f8109eee0fadccf286db8b7a45` | **BARU tercatat** |
| Latest release | (tidak tercatat) | `0.7.0`, published 2026-11-25T04:24:37Z; aset `app-debug.apk` 77.803.542 B (~74,2 MiB) + `app-release.aab` 48.743.354 B | **BARU tercatat** (prebuilt pihak ketiga) |

Lisensi ulang: root `LICENSE` = MIT (Copyright (c) 2024-2026 Atsushi Eno); modul
`uapmd-ara` dan `uapmd-mir` + opt-in native (ARA SDK, basic-pitch, DrumScript, ysfx)
berlisensi Apache-2.0 per README dan `LICENSE.APACHE-2.0.txt`. Dependency transitif native
tetap **belum diaudit biner** (lihat `license-matrix.md`).

### 7.2 Bukti run CI upstream — LABEL: PIHAK KETIGA, BUKAN BUILD DAWN V3

Workflow aktif (GET `/actions/workflows`):

| Workflow | File | State | Trigger |
|---|---|---|---|
| `build android` | `.github/workflows/android.yml` | active | `workflow_dispatch` + `workflow_call`; **tidak pernah jalan otomatis di push/PR** |
| `build dist` | `.github/workflows/actions.yml` | active | push / pull_request / `workflow_dispatch`; job `build-android` hanya jalan bila event = `workflow_dispatch` |
| `publish pages` | `.github/workflows/pages.yml` | active | `workflow_dispatch` |
| `pages-build-deployment` | dynamic (gh-pages) | active | otomatis deployment |

Ringkasan workflow `build android` (GET `/actions/workflows/266165839/runs`):
**total 24 run; success 21; failure 3; semua event `workflow_dispatch`.**

| Run ID | Conclusion | Event | Created_at | Head SHA | Catatan durasi (estimasi runner) | URL |
|---|---|---|---|---|---|---|
| 45523451708 | success | workflow_dispatch | 2026-11-25T01:08:09Z | `9f708d3300b4a6f8109eee0fadccf286db8b7a45` (= tag 0.7.0) | job wall ~1.728 s (~28,8 mnt) | https://github.com/atsushieno/uapmd/actions/runs/45523451708 |
| 42461627220 | success | workflow_dispatch | 2026-11-08T08:08:15Z | `9de56a8d77fb0a7dce0a983d1234b069940f6b86` | ~1.812 s (~30,2 mnt) | https://github.com/atsushieno/uapmd/actions/runs/42461627220 |
| 40919943103 | success | workflow_dispatch | 2026-10-29T17:17:44Z | `840b2388d74803b248fd77c54eaf7ec31886d786` | ~1.567 s (~26,1 mnt) | https://github.com/atsushieno/uapmd/actions/runs/40919943103 |
| 39397155839 | success | workflow_dispatch | 2026-10-20T08:57:28Z | `bba2bd85eef6c83dce5f1ca15c6783e0e241c9ce` | ~1.842 s (~30,7 mnt) | https://github.com/atsushieno/uapmd/actions/runs/39397155839 |
| 35977888060 | success | workflow_dispatch | 2026-09-24T08:53:19Z | `f5d490d53e6a1d02775e029e34558b90d1c0f605` | ~1.390 s (~23,2 mnt) | https://github.com/atsushieno/uapmd/actions/runs/35977888060 |
| 34573869324 | **failure** | workflow_dispatch | 2026-09-11T07:19:50Z | `7e2dc7cdb931003140677b39137c45db1935e9cf` | ~577 s (gagal lebih awal) | https://github.com/atsushieno/uapmd/actions/runs/34573869324 |
| 28281144222 | **failure** | workflow_dispatch | 2026-06-27T06:25:42Z | `49828c056a4cce4ae995542ffdee4e929b3bf4a9` | (durasi run lama tidak terukur andal dari API) | https://github.com/atsushieno/uapmd/actions/runs/28281144222 |
| 24924550123 | **failure** | workflow_dispatch | 2026-04-25T06:21:37Z | `65cc346d0b9dc0dd77d4dd3f21341754b437f91f` | (durasi run lama tidak terukur andal dari API) | https://github.com/atsushieno/uapmd/actions/runs/24924550123 |

Rincian job run sukses terbaru (45523451708, dari `/actions/runs/45523451708/jobs`):
job `build uapmd-app Android artifacts` started 2026-11-25T01:08:13Z → completed
01:36:51Z; langkah kunci: `publish aap-core to mavenLocal` ~559 s;
`publish aap-ara to mavenLocal` ~75 s (~1,2 mnt); `build uapmd-app` (`assembleDebug bundleRelease`)
~1.021 s (~17,0 mnt); `upload Android artifacts` sukses. Lima run sukses terbaru berurutan sejak
2026-09-24; tiga kegagalan terakhir semuanya lebih lama dari itu.

Catatan kejujuran: run success di atas dijalankan oleh runner upstream atas repositori
upstream. Artinya "alur build Android terbukti bisa hijau di CI pihak ketiga", **bukan**
"APK DAWN V3 sudah ada". Aset `app-debug.apk` di release 0.7.0 juga artefak maintainer,
bukan output fork/spike kita.

### 7.3 Dependency spike: `aap-core` dan `aap-ara` vs `libs.versions.toml`

| Repo | Default branch | HEAD SHA (full) | Commit date | License SPDX (API) | License file | Latest tag @ full SHA | Versi di `libs.versions.toml` | Kecocokan |
|---|---|---|---|---|---|---|---|---|
| atsushieno/aap-core | `main` | `8f87d406e5bd1b551617bb23220143c8577d3f6a` | 2026-12-13T10:04:16Z | MIT | MIT text (Copyright (c) 2019-* Audio Plugins For Android developers) | `v0.12.2` @ `cfd220babd200e59a938829ef7536c0a3bef788a` | `androidaudioplugin = "0.12.2"` (+manager 0.12.2) | Tag rilis cocok dengan koordinat; HEAD `main` lebih baru dari tag |
| atsushieno/aap-ara | `main` | `8bc7bb10185ac04431e38ec7f683a01ad918091a` | 2026-12-13T08:25:54Z | **NOASSERTION** (deteksi API) | **Apache-2.0 text** (Copyright 2026 Audio Plugins For Android developers) | `v0.1.2` @ `c91a22bb77eb12c755e653fee3976bc12ccbd6a0` | `aapAra = "0.1.2"` | Tag rilis cocok; lisensi dicatat dari isi `LICENSE`, bukan badge API |

Implikasi build: workflow upstream **tidak** mengunduh AAR rilis dari Maven/GitHub
Release; ia checkout ref `aap_core_ref` / `aap_ara_ref` (default `main`) lalu mempublish
ke `mavenLocal`. Saat spike, kedua ref harus dipin SHA eksplisit; versi catalog
(0.12.2 / 0.1.2) merefleksikan rilis terakhir, bukan HEAD.

### 7.4 Verifikasi persyaratan build Android (raw: `uapmd-android.yml`, `uapmd-android_app_build.gradle.kts`, `uapmd-android_.gitmodules`)

| Persyaratan | Nilai terverifikasi | Sumber |
|---|---|---|
| JDK | 17, Temurin, `actions/setup-java@v4` | `uapmd-android.yml` ("set up JDK 17") |
| AGP / Android SDK tools | AGP `9.4.1`; `androidSdkTools = "36.1"` | `libs.versions.toml` |
| compileSdk / targetSdk / minSdk | 37 / 37 / 31 | `build.gradle.kts` + `libs.versions.toml` |
| NDK | `29.0.14206865` | `android/app/build.gradle.kts` (`ndkVersion`) |
| CMake | `version = "4.1.2"`; path `src/main/cpp/CMakeLists.txt`; `cppFlags -std=c++23 -fexceptions`; `-DANDROID_STL=c++_shared`; `-DCMAKE_BUILD_TYPE=Release` | `build.gradle.kts` |
| ABI filters | `arm64-v8a`, `x86_64` | `build.gradle.kts` (`ndk.abiFilters`) |
| CPM | `source/cmake/CPM.cmake`; Actions cache `~/.cache/CPM/uapmd` (key `cpm-android-...`); env `CPM_SOURCE_CACHE=/home/runner/.cache/CPM/uapmd` | `uapmd-android.yml` + `uapmd-tree.txt` |
| Submodules | `actions/checkout@v6` `submodules: recursive`; `android/.gitmodules` → `external/uapmd` (core) + `external/aap-core` | `uapmd-android.yml`, `uapmd-android_.gitmodules` |
| Sibling publish (mavenLocal) | aap-core: `cd android/external/aap-core && ./gradlew --no-daemon publishToMavenLocal`; aap-ara: `cd android/external/aap-ara && ./gradlew --no-daemon :androidaudioplugin-ara:publishToMavenLocal` | `uapmd-android.yml` |
| CMake feature flags ON upstream | `UAPMD_ENABLE_ARA=ON`, `UAPMD_ENABLE_MIR=ON`, `UAPMD_ENABLE_BASIC_PITCH=ON`, `UAPMD_ENABLE_DEMUCS_CPP=ON`, `UAPMD_ENABLE_LIBROSA_CPP=ON`, `UAPMD_ENABLE_DRUM_SCRIPT=ON`, `UAPMD_ENABLE_JSFX=ON`; plus `MIDICCI_SKIP_TOOLS=ON`, `AAP_DIR=<abs path aap-core>`, `CPM_SOURCE_CACHE=<cache>` | `build.gradle.kts` (`arguments`) |
| Perintah build | `cd android && ./gradlew --no-daemon assembleDebug bundleRelease`; spike debug-only boleh `assembleDebug` lebih dulu | `uapmd-android.yml` |
| Signing | `bundleRelease` butuh secrets `SIGNING_KEY_BASE64 / _ALIAS / _STORE_PASSWORD / _PASSWORD`; **debug APK tidak butuh keystore** | `uapmd-android.yml` |
| Dependency biner/lokal | `files("../external/SDL3-3.4.0.aar")`; `androidaudioplugin` 0.12.2, manager 0.12.2, ara 0.1.2; `oboe` 1.11.0 | `build.gradle.kts` + `libs.versions.toml` |

### 7.5 Verdict terbaru per metrik (terbukti vs blocked)

| Metrik | Status pass 2 | Dasar |
|---|---|---|
| Jalur build Android terdokumentasi | **PROVEN (dokumen)** | Workflow + Gradle + `.gitmodules` tersimpan di `raw/`; urutan checkout → publish sibling → assemble jelas |
| APK debug dibangun DAWN V3 | **BLOCKED** | Host VM tanpa Android SDK/NDK/Gradle/CMake/adb; belum ada run fork/spike DAWN; tidak ada APK DAWN di sesi ini |
| Bukti build Android hijau (pihak ketiga) | **PROVEN (label pihak ketiga)** | 21 success / 3 failure di workflow `build android` upstream; success terbaru 45523451708 (~28,8 mnt job wall) |
| Berat toolchain | **BLOCKED (terukur sebagai risiko, bukan diukur untuk DAWN)** | NDK 29 + CMake 4.1.2 + CPM download + 2 sibling publish; job upstream terbaru ~28,8 mnt (publish aap-core ~9,3 mnt; aap-ara ~1,2 mnt; assemble ~17,0 mnt) |
| Lisensi inti uapmd | **PROVEN MIT** | Root LICENSE MIT; modul opt-in Apache-2.0 |
| Lisensi transitif native (CPM/SDL3/Oboe/eigen dll.) | **BLOCKED audit** | Belum ada audit per-binary; `license-matrix.md` menandai wajib sebelum bundle |
| Risiko kuota free minutes | **BLOCKED (perlu kuantifikasi di runner sendiri)** | ~29 menit Linux per run upstream; repo privat free tier (mis. 2.000 menit/bulan) bisa terkuras beberapa run; repo publik tidak ditagih menit tetapi job punya batas waktu |
| Pin versi dependency | **PARTIAL** | Tag rilis cocok dengan catalog (aap-core v0.12.2; aap-ara v0.1.2), tetapi CI memakai HEAD sibling; spike wajib pin SHA |
| Rilis upstream memuat APK/AAB | **PROVEN (aset pihak ketiga)** | Release 0.7.0: `app-debug.apk` 77.803.542 B, `app-release.aab` 48.743.354 B; bukan artefak DAWN |
| Kecocokan fitur DAW (SMF/project/WAV renderer) | **KLAIM UPSTREAM, belum diuji** | Lihat bagian 2; tidak ada uji runtime di perangkat target pada pass 2 |

### 7.6 Perubahan fakta signifikan vs inspeksi pertama (pass 1)

1. **HEAD bergerak**: `56bc1b9e…` (2026-12-13T13:59:51Z) → `0e89a09d…` (2026-12-14T04:17:26Z); `pushed_at` → 2026-12-14T04:18:56Z. Pin pass 1 sudah usang untuk keperluan spike; gunakan SHA pass 2 atau tag terverifikasi.
2. **Tag dan release belum dicatat di pass 1**: tag terbaru `0.7.0` @ `9f708d33…`; release 0.7.0 (2026-11-25) memuat `app-debug.apk` (~74,2 MiB) dan `app-release.aab` (~46,5 MiB) — artefak prebuilt upstream.
3. **Data CI baru**: workflow `build android` total 24 run (21 sukses / 3 gagal), semua `workflow_dispatch`; sukses terbaru 45523451708 di SHA tag 0.7.0 dengan rincian waktu per langkah.
4. **Dependency detail baru**: aap-core HEAD `8f87d406…` (2026-12-13T10:04:16Z, MIT); aap-ara HEAD `8bc7bb10…` (2026-12-13T08:25:54Z); tag `v0.12.2` / `v0.1.2` cocok dengan `libs.versions.toml`. Deteksi API atas aap-ara = NOASSERTION, tetapi isi file LICENSE = Apache-2.0.
5. **Prerequisites build kini terverifikasi per file** (Tabel 7.4): JDK 17, NDK 29.0.14206865, CMake 4.1.2, AGP 9.4.1, ABI arm64-v8a/x86_64, tujuh CMake flag ON, dua langkah publish sibling, cache CPM.
6. Yang **tidak berubah** dari pass 1: inti MIT, modul opt-in Apache-2.0, rekomendasi spike terpisah, dan fakta bahwa belum ada build APK untuk DAWN V3.

### 7.7 Batas kejujuran pass 2

Tidak ada APK yang dibangun pada pass ini. Pernyataan "debug APK Android bisa dibangun
tanpa modifikasi fungsional" untuk UAPMD terbukti sejauh ini hanya dari: (a) urutan
workflow upstream yang terdokumentasi dan (b) run success pihak ketiga beserta aset
release maintainer. Reproduksi pada fork/spike terisolasi, pengukuran ukuran APK + durasi
+ menit runner, dan uji runtime di perangkat target tetap **blocked** menunggu eksekusi
`_spikes/uapmd/spike-plan.md` pada CI bertoolchain NDK.
