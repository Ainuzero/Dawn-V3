# REPORT.md — Dawn-V3 Phase 0 & Phase 1 recheck (pass 2, 2026-12-14 WIB)

Dokumen ini menggantikan status laporan pass 1. Aturan kejujuran blueprint: bukti build CI
berhitung sebagai **bukti build**, bukan bukti launch/audio; item tanpa bukti perangkat
ditandai `blocked`, bukan dilewati. Gate detail: [`docs/gates/phase-0-checklist.md`](gates/phase-0-checklist.md),
[`docs/gates/phase-1-checklist.md`](gates/phase-1-checklist.md).

## 1. Ringkasan status gate

| Gate | Status ringkas |
|---|---|
| Gate 0 Governance & repository | **LULUH untuk item otomatis** (repo publik, registry, threat model, milestone/label/issue, proteksi branch, audit PASS) |
| Gate 1 Foundation verification | **Build evidence LULUH untuk shell Compose; research/spike evidence LULUH; runtime device BLOCKED.** Gate 1 penuh **belum hijau** (launch/audio/MIDI/save-load/WAV di HP menunggu perangkat) |
| Phase 2+ | Berjalan sebagai backlog berberkas + GitHub issues; tidak diklaim selesai |

Repo: https://github.com/Ainuzero/Dawn-V3 · default branch `main` (public) ·
branch kerja `phase/0-1-completion` · package `com.dawnv3.studio` · `versionName 0.1.0-v3-baseline`.

## 2. (a) Phase 0 — item selesai dan buktinya

| Item blueprint | Bukti |
|---|---|
| Repo publik | `GET repos/Ainuzero/Dawn-V3`: `private=false`, `has_issues=true` |
| README / LICENSE (kode baru MIT) / SECURITY / CONTRIBUTING / CODE_OF_CONDUCT | `README.md`, `LICENSE`, `SECURITY.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md` |
| `docs/architecture` | `threat-model.md` (11 skenario, termasuk artifact provenance & keystore), `decisions-log.md` |
| `docs/research` | 2 dokumen inspeksi utama + matriks + feasibility report + `raw/` metadata |
| `docs/licenses` | `docs/licenses/README.md` indeks lima registry + aturan fail-closed |
| `docs/decisions` | `docs/decisions/README.md` indeks ADR; ADR tetap di `docs/adr/`; log kronologis dipertahankan |
| THIRD_PARTY_NOTICES / ASSET / MODEL / VOICEBANK LICENSES | Keempat berkas non-kosong; fail-closed di `scripts/dependency-audit.sh` |
| Dependency registry: branch/tag, commit SHA, tanggal commit, URL, lisensi, tujuan | `DEPENDENCIES.md` bagian A/B (kolom lengkap); metadata mesin `docs/research/raw/*-metadata.json` |
| Threat model: API keys, build secrets, AI agent, keystore, artifact provenance | `docs/architecture/threat-model.md` skenario 1–11 + tabel lokasi aman |
| GitHub milestone + label + issue acceptance criteria | Milestone **#1** Phase 0, https://github.com/Ainuzero/Dawn-V3/milestone/1; Milestone **#2** Phase 1, https://github.com/Ainuzero/Dawn-V3/milestone/2; label `phase-0`, `phase-1`, `research`, `spike`, `gate-blocker`, `evidence`, `dependencies`; issue acceptance criteria tercantum di bagian 5 |
| Issue/PR template | `.github/ISSUE_TEMPLATE/*`, `.github/PULL_REQUEST_TEMPLATE.md` |
| Kebijakan branch terdokumentasi + diper enforced | `CONTRIBUTING.md` bagian "Kebijakan branch"; branch protection `main` aktif: required status check level job Actions — `Test + compile debug` (workflow `android-ci`) dan `audit` (workflow `dependency-audit`) — strict, `allow_force_pushes=false`, `allow_deletions=false`; `enforce_admins=false` (free tier, dicatat jujur) |
| Dependency audit lulus | Lokal `scripts/dependency-audit.sh` exit 0 (13 coordinate, 5 registry non-kosong). CI: run **`49214609716`** success (workflow `dependency-audit.yml`, job `audit`, `workflow_dispatch` pada `phase/0-1-completion` @ `f18103a`; laporan audit diunggah sebagai artifact job) |
| Git state bersih / tanpa secret ter-commit | Working tree bersih sebelum PR; pola token/keystore tidak ada di tracked file; `dist/` build output di-gitignore |

## 3. (b) Phase 1 — pekerjaan otomatis yang selesai

### 3.1 Fondasi shell Kotlin/Compose (bukti milik kita)

- `android-ci` success: run **`49207630419`** (push `16da106`, 2026-12-14) dan
  run **`49208104643`** (push `badfdf8`); job `Test + compile debug` (`testDebugUnitTest` +
  `assembleDebug`) hijau. Pada PR #9: head `f18103a` run **`49214576930`**,
  `1f8ca0f` run **`49214909932`**, head final `b938056` run **`49215109141`**
  (semua success, event `pull_request`), membuktikan branch dokumentasi ini tidak
  mematahkan pipeline shell.
- `android-debug-apk` success: run **`492078366419`**; artifact **`16714344652`**
  `dawn-v3-debug-apk-build1`, ukuran **16.212.505 byte** (~15,5 MiB).
- APK SHA-256: `c03e0b101d1cad68dfbd0e3529ce37feb8f30ead1e834bec9ffc14abe07fbac6`
  (`dist/Dawn-V3-debug.apk.sha256.txt`; artifact zip di Actions).
- Unit test JVM: `LocalPlanGeneratorTest`, `SmfWriterTest`, `MidiValidatorTest`,
  `PlanCompilerTest`, `ProjectRepositoryTest`; dieksekusi `testDebugUnitTest` pada run hijau.

### 3.2 UAPMD — pin, workflow resmi, spike terisolasi

- Inspeksi pass 2: `docs/research/01-uapmd-inspection.md` §7; metadata `docs/research/raw/uapmd-metadata.json`.
- Pin: HEAD `main` `0e89a09df20fa440b277e2f70495c889941402c8` (2026-12-14T04:17:26Z);
  tag rilis **0.7.0** @ `9f708d3300b4a6f8109eee0fadccf286db8b7a45` (2026-11-25T04:24:37Z).
- Sibling: `aap-core` tag v0.12.2 @ `cfd220babd200e59a938829ef7536c0a3bef788a` (MIT);
  `aap-ara` tag v0.1.2 @ `c91a22bb77eb12c755e653fee3976bc12ccbd6a0` (Apache-2.0).
- Prerequisites terverifikasi dari file resmi: JDK 17, AGP 9.4.1, compileSdk/targetSdk 37,
  NDK `29.0.14206865`, CMake 4.1.2 (C++23, `c++_shared`), CPM cache, submodules recursive,
  publish `aap-core`/`aap-ara` ke mavenLocal, ABI `arm64-v8a`/`x86_64`, 7 flag CMake ON.
- Bukti CI pihak ketiga (bukan build DAWN): workflow `build android` ID `266165839`;
  24 run (21 sukses/3 gagal); sukses terbaru **`45523451708`** di tag 0.7.0 (~28,8 mnt) —
  https://github.com/atsushieno/uapmd/actions/runs/45523451708.
  Release maintainer 0.7.0 memuat `app-debug.apk` 77.803.542 B dan `app-release.aab` 48.743.354 B.
- Spike isolasi: `_spikes/uapmd/README.md`, `spike-plan.md`;
  `.github/workflows/spike-uapmd.yml` (`workflow_dispatch` saja; job metadata-check hijau tanpa SDK/NDK).

### 3.3 OpenUtau Mobile — master/dev, feasibility, beban lisensi, catatan crash

- Inspeksi pass 2: `docs/research/02-openutau-mobile-inspection.md` §6; metadata `docs/research/raw/om-metadata.json`.
- `master` V1 legacy (.NET 9 MAUI, min API 21): `11a8cf62bbaec7c8317a228121318be2a0c3d73d` (2026-12-04T14:49:41Z).
- `dev` V2 (Avalonia 12.2.0 / .NET 10–11, `net11.0-android37.0`, min API 24):
  `1d354f06115cbcee1bab36d6c446213481965ab4` (2026-12-04T14:30:49Z); tag v2.0.10
  `4488c34898ce610f26cb37108731282f3b3aaf5a`; dev ahead 306 / behind 12 (diverged).
- Bukti CI pihak ketiga: canary `main.yml` success **`47354743286`** (dev); full build #102
  success **`47147077502`** (v2.0.10); PR Build 16 sukses/9 gagal (contoh gagal `47268046259`).
- Ukuran APK pihak ketiga: rilis V1 universal 1.1.7 = 250.085.470 B; arm64 189.868.483 B;
  tag V2 tanpa GitHub Release asset (hanya canary nightly).
- Lisensi: repo Apache-2.0; worldline dev MIT (sumber C++ + Bazel); NuGet utama
  MIT/Apache terverifikasi; `Vapolia.Svg`, ONNX Runtime, NumSharp dsb. **perlu audit saat spike**;
  4 `libworldline.so` master prebuilt tanpa resep build = BLOCKED-audit.
- Stabilitas: README master memperingatkan tidak stabil/masalah memori; 12 issue terbuka
  (#265 DllNotFound, #278/#215 impor USTX, #237 crash, #435 no sound, #253 save, #318 recent reset).
- Spike isolasi: `_spikes/openutau-mobile/README.md`, `spike-plan.md`;
  `.github/workflows/spike-openutau-mobile.yml` dispatch-only metadata-check.

### 3.4 Kandidat stack lain (11 repo) — matriks diperbarui

- `docs/research/03-other-stack-matrix.md` recheck pass 2; `compatibility-matrix.md` §D;
  `license-matrix.md` §1a; `docs/research/raw/stack-metadata.json` (11 entri).
- Koreksi fakta: miniaudio = Unlicense/MIT-0 (bukan MIT standar); magenta **archived=true**;
  FluidSynth tag v2.6.4 (NDK 27.3.13750724 + vcpkg; LGPL dynamic linking wajib);
  audiocraft bobot **CC-BY-NC-4.0** dikonfirmasi (tidak dibundle); GeneralUser-GS tanpa
  LICENSE (default all-rights, jangan bundle); MS Basic NOASSERTION (audit sampel dulu);
  gemini-cli dipin full SHA `07d4f8d2…` di tiga workflow.

### 3.5 ADR berbasis bukti

- `docs/adr/ADR-0001` ditambah tabel bukti 8 metrik blueprint untuk Shell Compose vs UAPMD vs
  OpenUtau Mobile; keputusan: shell Compose fondasi; UAPMD kandidat engine terisolasi;
  OpenUtau Mobile referensi format USTX / aplikasi terpisah. Status **Provisional** menunggu
  run spike kita + metrik device. ADR-0002 (audio deferred), ADR-0003 (pipeline AI),
  ADR-0004 (vocal/render boundary), ADR-0005 (governance/secrets) tetap berlaku.

## 4. (c) Blocker eksplisit (tidak ditandai lulus)

1. **Perangkat fisik**: Infinix GT 30 Pro tidak terhubung ke VM cloud; tidak ada `adb`,
   logcat, heap dump, atau screenshot. Launch, audio playback, MIDI playback, save/load
   runtime, render/WAV, USTX round-trip, dan ukuran memori/crash di device **belum terbukti**.
   Aksi pengguna: unduh artifact Actions, pasang APK, smoke test per `docs/release/install-guide.md`.
2. **Reproduksi build spike UAPMD di runner kita**: belum dieksekusi; butuh NDK 29/CMake 4.1.2/
   CPM/sibling publish dan anggaran menit free tier. Workflow spike siap dispatch; eksekusi
   pertama harus mencatat durasi, ukuran APK, dan konsumsi menit.
3. **Reproduksi build OpenUtau Mobile di runner kita**: host tanpa .NET SDK/workload/NDK/Bazel;
   debug build harus dispatch-only, arm64, metrik heap/crash/USTX dicatat saat device tersedia.
4. **Audit lisensi transitif biner/native**: SDL3, Oboe, CPM deps, ONNX Runtime, Vapolia.Svg,
   NumSharp, closure NuGet; belum diaudit sampai `dotnet restore`/build spike.
5. **Aset berlisensi tidak jelas**: bobot CC-BY-NC, SoundFont tanpa LICENSE (GeneralUser-GS,
   MS Basic), voicebank tak berizin → tetap tidak dibundel; registry kosong sampai ada izin.
6. **Secret pemilik**: `GEMINI_API_KEY` dan keystore rilis belum diisi; `android-release.yml`
   aman berhenti tanpa secret; tidak ada keystore di repo.
7. **Proteksi `enforce_admins=false`** pada plan gratis; force-push/delete tetap ditolak untuk
   non-admin, pemilik memegang kontrol merge akhir.

## 5. (d) Backlog kecil menuju Phase 2/3 (terbuka sebagai GitHub issues)

| Issue | Judul | Milestone |
|---|---|---|
| [#1](https://github.com/Ainuzero/Dawn-V3/issues/1) | Registry dependency lengkap SHA/tanggal/URL/lisensi/tujuan | #1 |
| [#2](https://github.com/Ainuzero/Dawn-V3/issues/2) | `docs/licenses`, `docs/decisions`, threat model provenance | #1 |
| [#3](https://github.com/Ainuzero/Dawn-V3/issues/3) | Kebijakan branch, proteksi `main`, template, audit hijau | #1 |
| [#4](https://github.com/Ainuzero/Dawn-V3/issues/4) | Spike terisolasi UAPMD | #2 |
| [#5](https://github.com/Ainuzero/Dawn-V3/issues/5) | Spike terisolasi OpenUtau Mobile master/dev | #2 |
| [#6](https://github.com/Ainuzero/Dawn-V3/issues/6) | Refresh matriks kompatibilitas & lisensi | #2 |
| [#7](https://github.com/Ainuzero/Dawn-V3/issues/7) | ADR evidence table + ledger metrik Gate 1 | #2 |
| [#8](https://github.com/Ainuzero/Dawn-V3/issues/8) | **Blocker** uji perangkat Infinix GT 30 Pro | #2 |

Sisa rencana: Phase 3 piano roll interaksi sentuh, undo/redo, ekspor SMF, autosave;
Phase 4 abstraksi renderer sebelum SoundFont legal (ADR-0002).

## 6. Ledger bukti teknis

| Jenis | Nilai |
|---|---|
| Repo | https://github.com/Ainuzero/Dawn-V3 |
| Milestone #1 | https://github.com/Ainuzero/Dawn-V3/milestone/1 |
| Milestone #2 | https://github.com/Ainuzero/Dawn-V3/milestone/2 |
| Branch protection | `main`: required check `Test + compile debug` (workflow `android-ci`) + `audit` (workflow `dependency-audit`), strict; force-push & deletion disabled; `enforce_admins=false` (free tier) |
| `android-ci` success (main) | run `49207630419` (`16da106`), run `49208104643` (`badfdf8`); pasca-merge run **`49215617718`** (`push` ke `main`, merge commit `d370391`, success) |
| PR #9 | https://github.com/Ainuzero/Dawn-V3/pull/9 · merged `2026-12-14T04:55:07Z` · merge commit **`d370391925978876b34569f9036dfe898dff038f`** · head final `d2ddf79` · branch `phase/0-1-completion` · base `main` (`badfdf8`) |
| `android-ci` pada PR #9 | `f18103a` `49214576930`; `1f8ca0f` `49214909932`; `b938056` `49215109141`; head final `d2ddf79` run **`49215479098`** (success, `pull_request`, job `Test + compile debug`) |
| `dependency-audit` pada PR #9 | `f18103a` `49214609716`; `1f8ca0f` `49214911181`; `b938056` `49215121675` (semula `workflow_dispatch`); head final `d2ddf79` run **`49215479077`** (success, `pull_request`; workflow kini juga terpicu PR agar check muncul di rollup proteksi) |
| `gemini-review` pada PR #9 | `f18103a` `49214580514`; `1f8ca0f` `49214909916`; `b938056` `49215109093`; `d2ddf79` `49215479047` (success; gated `GEMINI_API_KEY`, no-op aman tanpa secret) |
| `android-debug-apk` success | run `49207836641`; artifact `16714344652`; 16.212.505 byte |
| APK SHA-256 | `c03e0b101d1cad68dfbd0e3529ce37feb8f30ead1e834bec9ffc14abe07fbac6` |
| Upstream UAPMD CI (pihak ketiga) | `45523451708` success (~28,8 mnt, tag 0.7.0) |
| Upstream OM CI (pihak ketiga) | `47354743286` success (canary dev), `47147077502` success (v2.0.10) |
| Gate checklists | `docs/gates/phase-0-checklist.md`, `docs/gates/phase-1-checklist.md` |
| Issues | #1–#3 milestone #1; #4–#8 milestone #2 — https://github.com/Ainuzero/Dawn-V3/issues |
| Spike records | `_spikes/uapmd/`, `_spikes/openutau-mobile/`; workflows dispatch-only |
| Komit branch `phase/0-1-completion` | `1559908` Phase 0 governance · `8beef56` research pass 2 · `e905f4b` spike isolation · `f18103a` evidence ADR/Gate 1/ledger · `1f8ca0f` ledger PR runs · `b938056` head ledger · `0393efb` ledger final runs · `d2ddf79` audit trigger PR (urutan lama→baru) · merge `d370391` di `main` |

## 7. Keamanan token dan kebersihan repo

- PAT sesi dipakai hanya in-memory untuk REST API; tidak ditulis ke file, commit, issue,
  workflow, atau log. **Rekomendasi: cabut/rotasi token ini setelah pekerjaan selesai**
  (GitHub → Settings → Developer settings → Personal access tokens).
- Tidak ada `GEMINI_API_KEY`, keystore, atau credential di tracked files; `.gitignore`
  menutup `*.jks`, `*.keystore`, `secrets.properties`, `local.properties`, `dist/`, build dir.
- Repo lain `Ainuzero/DAWN-V1` tidak disentuh (tidak push/rewrite/merge/delete).

## 8. Larangan klaim (penutup)

Belum ada pemutaran audio, synthesizer, render vokal, atau WAV export yang terbukti. Bobot
CC-BY-NC, SoundFont tanpa lisensi, dan voicebank tak terverifikasi tidak dibundel. Keberhasilan
CI = kompilasi + unit test + artifact APK debug, bukan pengakuan fitur runtime.
