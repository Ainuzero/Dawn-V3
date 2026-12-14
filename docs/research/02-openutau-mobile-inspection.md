# Riset 02 — OpenUtau Mobile (kandidat vocal editor Android terpisah)

> Tanggal inspeksi: 2026-12-14. File mentah: `docs/research/raw/om-*.yml`, `om-csproj-mobile`,
> `om-README.md`.

## 1. Identitas repo

| Item | Nilai |
|---|---|
| URL | https://github.com/vocoder712/OpenUtauMobile |
| Default branch (API) | `master` (README: **legacy**; pengembangan aktif di `dev`) |
| SHA `master` | `11a8cf62bbaec7c8317a228121318be2a0c3d73d` (2026-12-04T14:49:41Z) |
| Pushed at | 2026-12-05T15:18:14Z |
| License | **Apache-2.0** (`LICENSE.txt`) |
| Stack | **.NET 9 MAUI** (`OpenUtauMobile.sln`, `OpenUtauMobile/OpenUtauMobile.csproj`), C#/XAML |
| ApplicationId | `pers.vocoder712.openutaumobile`; versi aplikasi 1.1.7 (csproj) |
| Status resmi README | "currently very unstable … memory management issues may occur frequently. Remember to save often"; file recovery `.autosave.ustx` |

README secara eksplisit: **V2 rewrite in progress**, `master` legacy, aktif di `dev`;
nightly tersedia via nightly.link dari workflow `main` branch `dev`.

## 2. Struktur dan target build

- Solution: `OpenUtauMobile.sln`; project `OpenUtauMobile` (`UseMaui=true`, `SingleProject=true`).
- `TargetFrameworks`: `net9.0-android; net9.0-ios`; di Windows tambahan `net9.0-windows...`.
- SupportedOSPlatformVersion Android: **21.0**; iOS 15.0.
- Reference project: `../OpenUtau.Core/OpenUtau.Core.csproj` dan
  `../OpenUtau.Plugin.Builtin/OpenUtau.Plugin.Builtin.csproj` (patch OpenUtau desktop core).
- Native: prebuilt `libworldline.so` untuk `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`
  di `Platforms/Android/Lib/` (binary sudah dikomit; provenance build-nya harus ditanyakan/ditelusuri).
- Nuget penting: `Microsoft.Maui.Controls` 9.0.100, `CommunityToolkit.Maui` 11.2.0,
  `ReactiveUI.Maui` 20.2.45, `SkiaSharp.Views.Maui.Controls` 3.119.0-stable.1,
  `SharpCompress` 0.38.0, `Serilog.*`, `Vapolia.Svg` 1.0.5.
- Singer types didukung (klaim README): **DiffSinger, UTAU, Vogen**; format proyek **USTX**.
- Workflow `main.yml` (canary push ke `dev`): setup .NET dari `global.json`,
  `dotnet workload install android`, Java 17, **swap 6 GB** di runner,
  `dotnet publish OpenUtauMobile.Android/OpenUtauMobile.Android.csproj -c Release
  -f net10.0-android36.0 -p:AndroidPackageFormat=apk` dengan secrets keystore;
  artifact APK signed ARM64. Workflow `build-all-platforms.yml` untuk build full multi-platform.
- Catatan: tree `master` yang diperiksa punya `OpenUtauMobile/Platforms/Android`; workflow
  menyebut project `OpenUtauMobile.Android/...csproj` (kemungkinan struktur V2 di `dev`).
  Spike berikutnya **wajib checkout branch `dev`** dan memetakan struktur sebenarnya.

## 3. Penilaian terhadap DAWN V3

| Aspek | Temuan | Konsekuensi |
|---|---|---|
| Lisensi | Apache-2.0; tetap wajib attribution + NOTICE; bukan aplikasi resmi OpenUtau | Boleh dipelajari/diintegrasi terbatas; jangan klaim produk resmi |
| Bahasa/UI | C# MAUI/XAML, bukan Kotlin/Compose | Tidak bisa dijadikan komponen UI Kotlin tanpa jembatan; evaluasi sebagai aplikasi/engine terpisah |
| Stabilitas | README sendiri menyatakan tidak stabil + masalah memori | Tidak layak menjadi fondasi produksi v1; jadilah kandidat spike terisolasi |
| Vocal value | USTX, singer management, phonemizer, DiffSinger/UTAU/Vogen | Nilai tinggi sebagai **referensi format** dan kandidat proses terpisah |
| Beban CI | .NET MAUI workload + AOT release 20–40 menit (FAQ README) + swap besar | Kuota menit GitHub gratis perlu dicermat; debug build lebih ringan |
| Aset binary | `.so` prebuilt dikomit | Audit asal/build/lisensi `.so` sebelum dipakai ulang |

## 4. Keputusan parsial (ADR-0001, ADR-0004)

- Jangan menggabungkan seluruh solusi MAUI ke shell Kotlin DAWN V3.
- Jalur yang dievaluasi, sesuai blueprint:
  1. aplikasi/vocal engine terpisah yang di-launch DAWN (sharing via file USTX), atau
  2. memakai **format USTX sebagai interchange** saat mengembangkan editor vokal DAWN sendiri,
  3. mengadaptasi komponen inti tertentu hanya setelah lisensi transitif diaudit,
  4. mempelajari arsitektur editor (lyrics→note, phoneme, curves) tanpa menyalin kode mentah.
- Spike: checkout branch `dev`; `dotnet workload install android`; `dotnet publish` debug APK;
  ukur ukuran, memori, crash, durasi build, impor/ekspor USTX minimal. Catat ke feasibility report.

## 5. Rujukan terkait

- OpenUtau desktop referensi: https://github.com/openutau/OpenUtau (MIT, `LICENSE.txt`;
  SHA `5177f468ae50e19205981de7fd11a84cbb718eec`, 2026-12-13). Platform resmi Windows/macOS/Linux;
  **bukan Android**; UI desktop tidak boleh diasumsikan pindah langsung ke HP.

## 6. Recheck 2026-12-14 (pass 2)

> Sumber: refresh GitHub API 2026-12-14; data mesin di `docs/research/raw/om-metadata.json`;
> raw tambahan branch `dev` (`README.md`, `THIRD_PARTY_NOTICES.md`, `OpenUtauMobile.Android.csproj`,
> `Directory.Build.props`, `global.json`, `native/worldline/*`). Semua run CI di bawah adalah
> **bukti pihak ketiga** dari repo upstream; DAWN V3 tidak mengeksekusi build tersebut dan tidak
> ada APK hasil build lokal pada pass ini.

### 6.1 Repo dan dua branch

| Field | Nilai (API 2026-12-14) |
|---|---|
| URL | https://github.com/vocoder712/OpenUtauMobile |
| Default branch | `master` (README: legacy; pengembangan aktif di `dev`) |
| License (SPDX) | Apache-2.0 (root `LICENSE.txt` di master; `LICENSE` di dev; keduanya Apache 2.0) |
| archived | `false` |
| Stars / forks | 412 / 112 |
| Open issues | 135 |
| pushed_at | 2026-12-05T15:18:14Z |
| updated_at | 2026-12-13T15:46:03Z |
| created_at | 2025-10-14T14:37:26Z |
| Language / size | C# / 139.029 KB |
| Description | Open-source free singing voice synthesis software for mobile devices |

| Aspek | `master` (V1 legacy) | `dev` (V2 aktif) |
|---|---|---|
| HEAD SHA (40 char) | `11a8cf62bbaec7c8317a228121318be2a0c3d73d` | `1d354f06115cbcee1bab36d6c446213481965ab4` |
| Commit date | 2026-12-04T14:49:41Z | 2026-12-04T14:30:49Z |
| Commit message | Fix nightly build link in README_zh.md | ci: 修改工作流产物命名 (#432) |
| Peran | V1 legacy mode (README eksplisit) | V2 rewrite in progress, developer preview |
| UI framework | **.NET 9 MAUI / XAML** | **Avalonia 12.2.0** (bukan MAUI; lihat `Directory.Build.props` + `OpenUtauMobile.Android.csproj`) |
| TFM Android | `net9.0-android` (csproj V1) | `net11.0-android37.0` (head Android); core `net10.0`; `global.json` SDK `11.0.100` |
| Min Android | API 21.0 | API 24 (SupportedOSPlatformVersion 24) |
| Layout solusi | `OpenUtauMobile/` tunggal + `OpenUtau.Core` + `OpenUtau.Plugin.Builtin` | 12 csproj: `OpenUtauMobile.Android/.Browser/.DesktopUI/.Linux/.MacOS/.Windows/.iOS/.Plugin.Abstractions/.Plugin.Renderers` + shared `OpenUtauMobile` + Core + Plugin |
| Native worldline | 4 `.so` prebuilt dikomit (tanpa resep build) | sumber C++ di `native/upstream_cpp/worldline/` + adapter Bazel di `native/worldline/`; binary dibangun CI, tidak dikomit |
| Notices lisensi | hanya `LICENSE.txt` | `LICENSE` + `THIRD_PARTY_NOTICES.md` + `licenses/` (Avalonia Fluent MIT; OpenUtau.Core MIT; HifiSampler Apache-2.0) |
| Tree entries | 643 | 1.459 (keduanya `truncated=false`) |

Compare: https://github.com/vocoder712/OpenUtauMobile/compare/master...dev
`status=diverged`; `dev` **ahead_by 306**, **behind_by 12**; `total_commits=306`. Master hanya
menerima fix README/legacy; perubahan produk ada di `dev`.

Commit terbaru (SHA penuh di `om-metadata.json`):

| Branch | SHA | Date | Message |
|---|---|---|---|
| master | `11a8cf62bbaec7c8317a228121318be2a0c3d73d` | 2026-12-04T14:49:41Z | Fix nightly build link in README_zh.md |
| master | `ec7b11e8cf536241eb0508e10634ff1c8083fd78` | 2026-12-04T14:48:59Z | Fix nightly version download link in README |
| master | `17a86f602e054c345841684224903004eff1f536` | 2026-09-08T02:05:39Z | fix: Update nightly version download link in README |
| master | `5dee76de56da60f92b4c1dbbb6b3ea8ab583ec1a` | 2026-08-28T15:32:33Z | ci: 增加主调度入口 |
| master | `21a43b2df6c0303e3463253f4f05b2eeaafe91d5` | 2026-08-22T08:05:40Z | Add build workflow on `dev` branch for multiple platforms |
| dev | `1d354f06115cbcee1bab36d6c446213481965ab4` | 2026-12-04T14:30:49Z | ci: 修改工作流产物命名 (#432) |
| dev | `3248f8c4bfb02ee50184ac7c981b4b4be9742ad3` | 2026-12-04T05:24:12Z | Chore/upgrade dotnet11 (#430) |
| dev | `4488c34898ce610f26cb37108731282f3b3aaf5a` | 2026-12-03T15:45:20Z | Chore/plugin version check (#429) |
| dev | `adeb304696d889735e2883851c6c10f7a8cb4741` | 2026-12-01T12:33:03Z | Feature/more settings (#428) |
| dev | `8c108e66ab4d37f578c0001700c69447e3ed9162` | 2026-11-30T12:58:38Z | feature: 实现显示已渲染的歌声波形 (#426) |

### 6.2 Tags dan releases/nightly

Tags (12; `GET /tags`; SHA penuh di metadata JSON):

| Tag | SHA | Commit date |
|---|---|---|
| v2.0.10 | `4488c34898ce610f26cb37108731282f3b3aaf5a` | 2026-12-03T15:45:20Z |
| v2.0.9 | `6f1096449040de1f93dfbfebe83cffa0107c4594` | 2026-10-24T15:54:30Z |
| v2.0.8 | `ff0fb34b28c6becda2fee5230722d4eb98e23112` | 2026-09-17T16:23:56Z |
| v2.0.7 | `a2239de25b4cd5c4ebe886d2ebfdc3cbb610c5eb` | 2026-09-03T15:39:10Z |
| v2.0.6 | `35aa55f03ecbc0b9086f86417193c9978084864e` | 2026-08-29T13:04:17Z |
| v2.0.5 | `af31f17f91431e91cdef38983fea56524c` | 2026-08-28T15:29:10Z |
| 1.1.7 | `70382fb81b4357df6d37a30d8d12e9684843fda6` | 2025-12-31T16:04:05Z |
| 1.1.3 | `461857aec8247e0582aef141826d3aedf68423a1` | 2025-11-09T16:22:00Z |
| 1.0.7 | `e5597017d693475105d7253d1154f2388994df40` | — |
| 1.0.4 | `55373cad9abed9c5c96effcc5539235852ef4f20` | — |
| 1.0.3 | `a004a6090784024c61aea14b211ec8cf5e86cab8` | — |
| 1.0.2 | `87f437b95ce9d1aa5e7ba97f02ac5f276c7ee3f1` | — |

Releases GitHub (6, **semua v1.x**; ada APK asset di setiap rilis):

| Tag | Published | APK asset utama | Ukuran (bytes) | Downloads |
|---|---|---|---|---|
| 1.1.7 | 2025-12-31T16:25:36Z | `openutaumobile-v1.1.7-arm64-v8a.apk` | 189.868.483 | 62.154 |
| 1.1.7 | — | `openutaumobile-v1.1.7.apk` (universal) | 250.085.470 | 69.237 |
| 1.1.3 | 2025-11-09T16:39:46Z | arm64-v8a / universal | 189.614.122 / 249.695.941 | 4.872 / 4.361 |
| 1.0.7 | 2025-10-23T09:23:12Z | arm64-v8a / universal | 174.743.610 / 234.731.221 | 3.003 / 1.809 |
| 1.0.4 | 2025-10-17T11:15:22Z | arm64-v8a / universal / x86_64 | 101.261.054 / 122.101.917 / 102.931.553 | 999 / 571 / 344 |
| 1.0.3 | 2025-10-15T03:54:50Z | arm64-v8a / universal / x86_64 | 101.055.377 / 121.875.760 / 102.725.876 | 689 / 435 / 200 |
| 1.0.2 | 2025-10-14T15:15:09Z | arm64-v8a / universal / x86_64 | 99.384.134 / 118.533.277 / 101.054.636 | 636 / 345 / 284 |

Temuan penting: tag `v2.0.5`–`v2.0.10` ada tetapi **tidak ada GitHub Release object dan tidak ada
asset release V2**. Distribusi V2 hanya artifact canary workflow push ke `dev` (nightly.link);
APK rilis V1 berukuran ~99–250 MB (sangat berat; universal v1.1.7 ≈ 238 MiB).

### 6.3 CI upstream (pihak ketiga; bukan eksekusi DAWN V3)

Workflow registry (`GET /actions/workflows`; agregasi lintas branch):

| Nama | State | Path | Trigger |
|---|---|---|---|
| Build and Release | active | `.github/workflows/main.yml` | push `dev` (canary) + `workflow_dispatch` |
| PR Build | active | `.github/workflows/pr-requirements.yml` | `pull_request` ke `dev` |
| Build All Platforms | active | `.github/workflows/build-all-platforms.yml` | `workflow_call` (dipanggil main.yml) |
| Build Android Dev | active | `.github/workflows/build-android-dev.yml` | registri historis V1 (tidak ada di tree dev saat ini) |
| PR 405 iOS IPA smoke test | active | `.github/workflows/test-pr405-ios.yml` | branch/PR khusus |
| test-pr-232 | active | `.github/workflows/test-pr-232.yml` | branch/PR khusus |
| Copilot / Copilot coding agent | active | `dynamic/...` | non-build (reviewer) |

Tree dev aktif: `main.yml`, `pr-requirements.yml`, `build-all-platforms.yml`, `build-android.yml`,
`build-browser.yml`, `build-ios.yml`. Tree master: `main.yml`, `build-all-platforms.yml`.

Ringkasan 40 run terakhir (`GET /actions/runs?per_page=40`; total history 336 run):

| Workflow file | Jendela 40 run | Sukses | Gagal | Batal | Bukti hijau terbaru (pihak ketiga) |
|---|---|---|---|---|---|
| `main.yml` (canary push `dev` + dispatch) | 15 | 14 | 0 | 1 | run `47354743286`, push, success, `dev@1d354f06115c…`, 2026-12-04T14:30:53Z — https://github.com/vocoder712/OpenUtauMobile/actions/runs/47354743286 |
| `main.yml` dispatch full build | — | — | — | — | run `47147077502`, workflow_dispatch, success, `dev@4488c34898ce…` (tag v2.0.10), 2026-12-03T16:08:45Z — https://github.com/vocoder712/OpenUtauMobile/actions/runs/47147077502 ; run `47145570262` sebelumnya cancelled |
| `pr-requirements.yml` (PR Build) | 25 | 16 | 9 | 0 | run `47528304581`, pull_request, success, 2026-12-05T14:02:56Z — https://github.com/vocoder712/OpenUtauMobile/actions/runs/47528304581 ; contoh gagal: `47268046259` (`chore/upgrade-dotnet11`, 2026-12-04T04:38:24Z), `45021452461` (`feature/custom-resampler-manager`, 2026-11-22) |

Kesimpulan stabilitas CI: canary push `dev` pada sampel jendela terakhir (#93–#104) berstatus
success; dispatch full build #102 success (sebelumnya #101 cancelled). PR Build campuran
(16 sukses / 9 gagal). "CI hijau" hanya membuktikan artifact ter-build, **bukan** pengujian
startup/stabilitas di HP.

### 6.4 Struktur V2 (`dev`) vs master — perubahan yang tercatat dari tree API

| Area | master (V1) | dev (V2) |
|---|---|---|
| Proyek .csproj | 3 (`OpenUtauMobile`, Core, Plugin.Builtin) | 12 (tambahan head per-platform + Plugin.Abstractions/Renderers + DesktopUI + Browser) |
| Entri native build | tidak ada | `native/worldline/` (Bazel MODULE, adapter, lockfile) + `native/upstream_cpp/worldline/` (sumber C++ beku) + `native/game/`; `native/android-ndk-version.txt` = `30.0.16248370` |
| Binary native `.so` | 4 prebuilt di `OpenUtauMobile/Platforms/Android/Lib/<abi>/` | tidak ada `.so`/.dll/.dylib dikomit; dibangun CI via Bazel (Python 3.13 + Bazelisk 1.29.0, action `.github/actions/setup-worldline`) |
| Root governance | `LICENSE.txt`, `README_zh.md`, `UIIntroductions*.md`, `XcodeProject/` | `LICENSE`, `THIRD_PARTY_NOTICES.md`, `licenses/`, `Directory.Build.props/.targets`, `global.json`, `docs/`, `AGENTS.md`, `CONTRIBUTING.md` |
| Persyaratan build Android | .NET 9 SDK + MAUI workload; Java 17 di workflow canary lama; swap 6 GB | .NET SDK 11.0.100 (`global.json`); `dotnet workload install android`; Java 21; Android SDK platform-37.0 + build-tools 37.0.0; NDK 30.0.16248370; Bazelisk + Python 3.13 untuk native; swap 6 GB |
| Command build (dari workflow) | `dotnet publish OpenUtauMobile.Android/OpenUtauMobile.Android.csproj -c Release -f net10.0-android36.0` (snapshot raw lama; tidak lagi persis di dev) | PR check: `dotnet build OpenUtauMobile.Android/OpenUtauMobile.Android.csproj --runtime android-arm64`; Release publish: `dotnet publish OpenUtauMobile.Android/OpenUtauMobile.Android.csproj --runtime android-arm64` |

Provenance `libworldline.so`:

| Cabang | Bukti | Status |
|---|---|---|
| master | `arm64-v8a/libworldline.so` 6.506.648 B; `armeabi-v7a` 4.024.364 B; `x86` 5.423.620 B; `x86_64` 6.205.688 B; tidak ada sumber/toolchain/lisensi binary di tree | **BLOCKED-audit**: jangan dipakai ulang sebelum toolchain, hash, dan lisensi dicocokkan |
| dev | sumber beku `upstream_cpp/worldline`; `upstream-revision.txt` = `08222cb7c48c4ab47faa34a6efc34e2c00898a1e`; `native/worldline/LICENSE.worldline.txt` = MIT (Copyright (c) 2014 StAkira); adapter Bazel + `MODULE.bazel.lock` | provenance sumber terdokumentasi; lisensi MIT; audit lockfile/adapter saat spike; tidak memakai .so master |

### 6.5 Lisensi transitif — audit NuGet (per 2026-12-14)

Metode: `api.nuget.org/v3/registration5-gz-semver2/...` (SPDX expression) + flatcontainer nuspec.
Hanya yang terverifikasi yang dicantumkan sebagai SPDX; sisanya ditandai perlu audit.

| Paket (versi, branch/proyek) | Lisensi | Verifikasi |
|---|---|---|
| Microsoft.Maui.Controls 9.0.100 (master app) | MIT | nuspec expression MIT |
| CommunityToolkit.Maui 11.2.0 (master app) | MIT | registration API |
| ReactiveUI.Maui 20.2.45 (master app) | MIT | registration API |
| ReactiveUI 20.2.45 / ReactiveUI.Fody 19.5.41 | MIT | registration API |
| SkiaSharp.Views.Maui.Controls 3.119.0-stable.1 (master app) | MIT | registration; versi ternormalisasi `3.119.0-stable.1+3.119.0` expression MIT |
| SharpCompress 0.38.0 (master) / 0.48.1 (dev core) | MIT | registration API |
| Serilog 4.1.0; Serilog.Sinks.Console 6.0.0; File 6.0.0; Debug 3.0.0 | Apache-2.0 | registration API |
| CommunityToolkit.Mvvm 8.4.0 | MIT | registration API |
| Avalonia.Android 12.2.0 (dev Android) | MIT | nuspec expression MIT |
| Xamarin.AndroidX.Core.SplashScreen 1.0.1.1 (dev Android) | MIT AND Apache-2.0 | nuspec expression |
| Melanchall.DryWetMidi 7.2.0; Newtonsoft.Json 13.0.3 (master core) | MIT | registration API |
| Vapolia.Svg 1.0.5 (master app) | **perlu audit saat spike** | nuspec `<license type="file">LICENSE</license>`, tanpa SPDX expression; isi license belum dibongkar |
| Microsoft.ML.OnnxRuntime 1.16.0 (master) / 1.29.0 (dev Android) | **perlu audit saat spike** | nuspec license file; SPDX tidak diekspresikan; jangan diasumsikan |
| NumSharp 0.30.0 (master core) | **perlu audit saat spike** | nuspec license file |
| SDL3-CS 3.4.14; Jint 4.17.0; NeoLua 1.3.19; FftFlat 1.0.1; SharpJaad(.AAC) 0.1.1; NAudio.*; NWaves; NetMQ; YamlDotNet; Microsoft.Maui.Essentials; Microsoft.ML.OnnxRuntime.Managed/DirectML | **perlu audit saat spike** | belum dikueri pada pass ini |

Catatan beban: daftar di atas baru PackageReference langsung. Closure transitif penuh (AndroidX,
SkiaSharp native assets, ONNX Runtime AAR/NDK, Fody, workload packs MAUI/Avalonia) hanya bisa
diaudit setelah `dotnet restore` di mesin spike; jangan menyatakan beban lisensi bersih sebelum itu.

### 6.6 Stabilitas, memori, dan temuan issue (crash / USTX / startup / save)

Peringatan resmi yang sudah ada di README master (kutipan, `raw/om-README.md`):

> "The software is currently very unstable. Due to limitations of the development framework,
> memory management issues may occur frequently. Therefore, **remember to save often**. If the app
> crashes, you can find a recovery file ending in `.autosave.ustx` in the same directory as your
> project file."

README dev (V2) tidak lagi memuat kalimat yang sama, tetapi memberi peringatan baru:

> "This branch is under heavy development. Architecture may change frequently."
> "developer preview … integration does not mean every device, model, or accelerator has been tested."

Catatan kualitatif dari README dev: inferensi ONNX GPU bersifat kondisional (NNAPI di Android);
race EOF feature-cache pada pemanggilan `G0` straycat-rs bersamaan sudah direproduksi; APK belum
tersertifikasi untuk perangkat ber-page-size 16 KB (peringatan XA0141: `libworldline.so` ARM64 dan
`libSDL3.so` x64); perilaku perangkat iOS dan Browser belum divalidasi.

Issue terpilih (maks 12; daftar lengkap dengan label di `om-metadata.json`):

| # | State | Dibuka | Label | Judul / tema |
|---|---|---|---|---|
| 435 | open | 2026-12-12 | bug | My cursor won't move and there is no sound (startup/no-sound) |
| 431 | open | 2026-12-04 | — | Why OpenUtau Mobile crushing on me (crash report) |
| 410 | open | 2026-11-11 | — | Multiple Voicebank Compatibility Issues in OpenUtau Mobile V2 |
| 318 | open | 2026-09-06 | bug | “最近打开”列表每次重启会重置至空 (daftar recent-list reset saat restart; persistensi/startup) |
| 278 | open | 2026-08-23 | bug | V2 "Import Track/UST" not working (impor UST/USTX) |
| 265 | open | 2026-08-12 | bug | `System.DllNotFoundException: worldline` di `Worldline.cs:line 345` (native crash) |
| 253 | open | 2026-07-25 | bug | Confirm/Save button di settings tidak berfungsi (save) |
| 245 | open | 2026-07-21 | bug | vb not playing any sound (playback) |
| 237 | open | 2026-07-07 | bug | Index Out of Range error (crash) |
| 224 | open | 2026-06-06 | bug | Voicebank tertentu memunculkan error code dan tidak menyanyi |
| 215 | open | 2026-05-28 | bug | Ustx import not working (USTX round-trip belum terbukti) |
| 415 | closed | 2026-11-21 | bug | Tidak bisa simpan proyek dan keluar setelah impor track di proyek baru (save/crash; sudah ditutup) |

Tidak ada issue berjudul "memory"; peringatan memori utama berasal dari README master. Tidak ada
bukti ukuran heap/kurung crash di perangkat target pada pass ini.

### 6.7 Verdict kelayakan .NET (MAUI/Avalonia) Android dan beban memori/kuota

| Aspek | Bukti pass 2 | Verdict |
|---|---|---|
| Kelayakan .NET MAUI Android | Hanya berlaku untuk `master` V1 (net9.0-android, min API 21). Workflow canary hijau pihak ketiga; APK rilis besar (~190–250 MB) | Jangan dijadikan fondasi produksi v1; kandidat spike terisolasi saja |
| Koreksi framework V2 | `dev` = Avalonia 12.2.0 + .NET 10/11, bukan MAUI; target Android net11.0-android37.0 min API 24 | Asumsi "build MAUI" untuk V2 salah; spike dev harus mengikuti toolchain Avalonia/Bazel, bukan MAUI workload saja |
| Build lokal host DAWN | Tidak ada .NET SDK, workload MAUI/Avalonia, Android SDK/NDK, adb (lihat `build-feasibility-report.md` §1) | **BLOCKED**: tidak ada build lokal; bukti = run CI upstream + artefak rilis |
| Beban CI/kuota menit | Release AOT 20–40 menit (FAQ README master); Debug 2–5 menit; swap 6 GB; V2 menambah NDK 30 + Bazel build native; PR check `dotnet build` arm64 lebih ringan | Spike harus `workflow_dispatch` manual, arsitektur tunggal (arm64), lebih memilih Debug/build; pantau kuota free tier |
| Beban memori/runtime | README: masalah memori sering terjadi; issue crash/import terbuka; tidak ada ukuran heap di HP | Tidak layak klaim stabil; ukur heap PSS/Java heap + frekuensi crash saat spike di perangkat |
| Lisensi | Apache-2.0 repo; worldline dev MIT; sejumlah paket NuGet MIT/Apache terverifikasi; beberapa paket perlu audit; closure transitif belum diaudit | Studi/boleh dijadikan referensi; reuse kode tertunda sampai audit lisensi + .so selesai |
| Integrasi ke shell Kotlin | C#/.NET (MAUI/Avalonia) tidak dapat dipasang sebagai komponen UI Kotlin/Compose tanpa jembatan berat | Aturan tetap: solusi .NET **tidak digabung** ke shell; opsi = aplikasi terpisah/berkas USTX, atau referensi format/arsitektur |

### 6.8 Perubahan vs inspeksi pertama

1. Koreksi kerangka kerja: inspeksi pertama membaca snapshot workflow lama yang menyebut proyek
   `OpenUtauMobile.Android`; pass 2 memetakan bahwa `master` = .NET 9 MAUI proyek tunggal, sedangkan
   `dev` = rewrite Avalonia multi-proyek .NET 10/11. Tidak ada lagi asumsi satu TFM untuk seluruh repo.
2. Provenance native: inspeksi pertama hanya menandai `.so` perlu ditanyakan; pass 2 mencatat master
   4 binary prebuilt tanpa resep (BLOCKED), sedangkan dev menyediakan sumber C++ + MIT + Bazel build
   dan tidak mengcommit binary.
3. Rilis: terkonfirmasi tidak ada Release GitHub untuk V2; tag v2.0.5–v2.0.10 tanpa asset; distribusi
   V2 = artifact canary (nightly.link); APK V1 terdokumentasi berat (99–250 MB).
4. Lisensi transitif: tujuh paket prioritas ditelusuri ke NuGet; MIT/Apache terverifikasi, Vapolia.Svg
   dan ONNX Runtime/NumSharp dsb. ditandai perlu audit (tidak diasumsikan).
5. Stabilitas: bukti tambahan berupa 12 issue terpilih + peringatan README dev (developer preview,
   race EOF, peringatan 16 KB alignment); status tetap "jangan produksi", bukan "terbukti stabil".
6. Evidence CI: run canary/dev hijau (terbaru `47354743286`, 2026-12-04) dan full dispatch #102
   (`47147077502`, 2026-12-03) dicatat sebagai bukti pihak ketiga; PR Build campuran 16 sukses/9 gagal.
7. Desktop OpenUtau referensi diperbarui ke `5177f468ae50e19205981de7fd11a84cbb718eec` (MIT,
   2026-12-13T23:57:02Z); tetap desktop-only, bukan target Android.
