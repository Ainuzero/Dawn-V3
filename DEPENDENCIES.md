# DEPENDENCIES.md — Inventaris dependensi kode

Format: nama/koordinat, versi, lisensi, tujuan, sumber, status. Untuk repo eksternal
wajib ada **branch/tag, commit SHA, tanggal commit, URL sumber, lisensi, dan tujuan**
(blueprint Phase 0.6). Status: `used` (dipakai build), `evaluated` (riset saja),
`spike` (percobaan terisolasi, tidak di-merge ke shell). Audit: `scripts/dependency-audit.sh`
menolak build bila coordinate di `app/build.gradle.kts` tidak tercatat di berkas ini.

Tanggal recheck registry: 2026-12-14 (pass 2, branch `phase/0-1-completion`).

## A. Dependensi aktif shell (modul `:app`)

| Koordinat | Versi | Lisensi | Tujuan | Sumber | Status |
|---|---|---|---|---|---|
| com.android.application (AGP) | 8.5.2 | Apache-2.0 | Plugin Android build | Google Maven / Gradle Plugin Portal | used (build tool) |
| org.jetbrains.kotlin.android | 1.9.24 | Apache-2.0 | Plugin Kotlin | Maven Central | used (build tool) |
| androidx.core:core-ktx | 1.13.1 | Apache-2.0 | Runtime Kotlin | Google Maven | used |
| androidx.activity:activity-compose | 1.9.0 | Apache-2.0 | Entry Compose | Google Maven | used |
| androidx.compose:compose-bom (compose-bom) | 2024.06.00 | Apache-2.0 | Bill of materials versi UI | Google Maven | used |
| androidx.compose.ui:ui | BOM | Apache-2.0 | UI toolkit dasar | Google Maven | used |
| androidx.compose.ui:ui-graphics | BOM | Apache-2.0 | Grafis UI | Google Maven | used |
| androidx.compose.ui:ui-tooling-preview | BOM | Apache-2.0 | Preview tooling | Google Maven | used |
| androidx.compose.material3:material3 | BOM | Apache-2.0 | Material3 | Google Maven | used |
| androidx.compose.material:material-icons-extended | 1.6.8 | Apache-2.0 | Ikon Material lengkap | Google Maven | used |
| androidx.compose.ui:ui-tooling (debug) | BOM | Apache-2.0 | Tooling debug only | Google Maven | used (debug) |
| androidx.navigation:navigation-compose | 2.7.7 | Apache-2.0 | Navigasi | Google Maven | used |
| androidx.lifecycle:lifecycle-viewmodel-compose | 2.8.2 | Apache-2.0 | ViewModel | Google Maven | used |
| org.jetbrains.kotlinx:kotlinx-serialization-json | 1.6.3 | Apache-2.0 | Model JSON proyek/plan | Maven Central | used |
| androidx.datastore:datastore-preferences | 1.1.1 | Apache-2.0 | Pengaturan lokal | Google Maven | used |
| junit:junit | 4.13.2 | EPL-1.0 / BSD-3-Clause | Unit test JVM | Maven Central | used (test) |

## B. Repo upstream dievaluasi / dipakai spike (belum tentu masuk build shell)

> SHA/tanggal diambil dari GitHub API pada tanggal recheck; metadata mesin:
> `docs/research/raw/*-metadata.json`. Audit ulang sebelum integrasi nyata.

| Item | Repo · branch/tag | Commit SHA | Commit date (UTC) | Source URL | Lisensi | Tujuan | Status |
|---|---|---|---|---|---|---|---|
| atsushieno/uapmd Android app | tag `0.7.0`; HEAD `main` | HEAD `0e89a09df20fa440b277e2f70495c889941402c8`; tag `9f708d3300b4a6f8109eee0fadccf286db8b7a45` | HEAD 2026-12-14T04:17:26Z; tag 0.7.0 2026-11-25T04:24:37Z | https://github.com/atsushieno/uapmd | MIT inti; modul opt-in Apache-2.0 (ARA/MIR); native transitif (SDL3/Oboe/CPM) audit tertunda | Kandidat engine sequencer; spike terisolasi | spike |
| atsushieno/aap-core | tag `v0.12.2`; catalog `androidaudioplugin=0.12.2` | HEAD `8f87d406e5bd1b551617bb23220143c8577d3f6a`; tag `cfd220babd200e59a938829ef7536c0a3bef788a` | HEAD 2026-12-13T10:04:16Z; tag 2026-11-22T08:37:07Z | https://github.com/atsushieno/aap-core | MIT | Syarat build Android UAPMD; `publishToMavenLocal` ke `android/external/aap-core` | spike |
| atsushieno/aap-ara | tag `v0.1.2`; catalog `aapAra=0.1.2` | HEAD `8bc7bb10185ac04431e38ec7f683a01ad918091a`; tag `c91a22bb77eb12c755e653fee3976bc12ccbd6a0` | HEAD 2026-12-13T08:25:54Z; tag 2026-11-22T10:16:18Z | https://github.com/atsushieno/aap-ara | Apache-2.0 (LICENSE file; API NOASSERTION) | Fitur ARA; `:androidaudioplugin-ara:publishToMavenLocal`; boleh OFF pada spike awal | spike |
| vocoder712/OpenUtauMobile — `master` (V1 legacy .NET 9 MAUI) | HEAD master; rilis 1.1.7 (universal APK ~250.1 MB) | `11a8cf62bbaec7c8317a228121318be2a0c3d73d` | 2026-12-04T14:49:41Z | https://github.com/vocoder712/OpenUtauMobile/tree/master | Apache-2.0 repo; paket NuGet utama MIT/Serilog Apache-2.0; `libworldline.so` 4 ABI **audit provenance blocked** | Spike vocal terisolasi; referensi format USTX; bukan fondasi produksi | evaluated/spike |
| vocoder712/OpenUtauMobile — `dev` (V2 Avalonia 12.2 / .NET 10–11) | HEAD dev; tag `v2.0.10` @ `4488c34898ce610f26cb37108731282f3b3aaf5a` | `1d354f06115cbcee1bab36d6c446213481965ab4` | 2026-12-04T14:30:49Z | https://github.com/vocoder712/OpenUtauMobile/tree/dev | Apache-2.0 repo; `native/worldline` MIT source; ONNX/SDL3-CS/Jint/closure transitive **perlu audit** | Spike V2; format/arsitektur USTX; tidak digabung ke shell Kotlin; build lokal blocked | evaluated/spike (blocked build) |
| openutau/OpenUtau (desktop) | `master`; Release 0.1.576 (2026-10-20) | `5177f468ae50e19205981de7fd11a84cbb718eec` | 2026-12-13T23:57:02Z | https://github.com/openutau/OpenUtau | MIT (`LICENSE.txt`) | Referensi arsitektur/format USTX; desktop .NET, bukan Android drop-in | evaluated |
| openvpi/DiffSinger | `main`; tag `v2.5.1` @ `323a569` | `17d8140b04baf8ad0cff8338bb59d3c6325e3ead` | 2026-11-19T04:54:49Z | https://github.com/openvpi/DiffSinger | Apache-2.0 kode; bobot/voicebank terpisah | Abstraksi render vokal async/cloud; jangan bundle bobot | evaluated |
| google/oboe | `main`; tag `1.11.2` @ `a36d098` | `e1ec366ce03864d4b2bbe67e2f499035c8dc4e0b` | 2026-12-11T00:53:18Z | https://github.com/google/oboe | Apache-2.0 (`LICENSE`) | Audio native low-latency bila backend dipakai (ADR-0002) | evaluated |
| FluidSynth/fluidsynth | `master`; tag `v2.6.4` @ `38a82374` (rilis 2026-12-13) | `c18957085f37a3213fb31f4a6a38c5174259df37` | 2026-12-13T09:55:20Z | https://github.com/FluidSynth/fluidsynth | LGPL-2.1 (`LICENSE`) | Synth SoundFont Phase 4; proof-build dulu; dynamic/relinkable; NDK 27.3.13750724 + vcpkg | evaluated |
| mackron/miniaudio | `master`; tag `0.11.26` @ `877ea4a7` | `877ea4a7c2601c7b0f2a44e83dfac42e6470fea6` | 2026-10-31T03:40:09Z | https://github.com/mackron/miniaudio | Unlicense (public domain) **atau** MIT-0 (MIT No Attribution); API GitHub NOASSERTION | Cadangan audio I/O ringan single-header C; bukan engine DAW | evaluated |
| facebookresearch/audiocraft | `main`; tag `v1.3.0` @ `72cb16f` (tanpa GitHub Release) | `896ec7c47f5e5d1e5aa1e4b260c4405328bf009d` | 2025-03-13T16:01:11Z | https://github.com/facebookresearch/audiocraft | Kode MIT; **bobot CC-BY-NC-4.0** (`LICENSE_weights`) | Riset audio generatif; tidak di-bundle; bukan sumber MIDI | evaluated (blocked asset) |
| magenta/magenta | `main`; tag `v2.1.4` (2022); **archived=true** | `c15687ebd1c1cc12658cd468c737d3c24c02b918` | 2026-01-06T01:17:53Z | https://github.com/magenta/magenta | Apache-2.0; repo diarsipkan, tanpa maintenance | Referensi riset historis; bukan dependency wajib | evaluated (archived) |
| mido/mido | `main`; tag/PyPI `1.3.3` | `d261ee41db32717fb73dfaa14162159fb6529ef5` | 2026-11-09T17:10:01Z | https://github.com/mido/mido | MIT (`LICENSE`) | Tooling MIDI Python (test/backend); bukan engine real-time Android | evaluated |
| google-github-actions/run-gemini-cli | `main`; tag `v0.1.22`; workflow pin full SHA tip | `07d4f8d2ee4a891b5e2541e0ea2c78536ed7147d` | 2026-11-29T23:22:10Z | https://github.com/google-github-actions/run-gemini-cli | Apache-2.0 (`LICENSE`) | Aksi agent ter-gate; pin SHA; secret `GEMINI_API_KEY` hanya Secrets | spike (workflow) |
| mrbumpy409/GeneralUser-GS | `main` | `684543d5e5efaef08d02be50dcda8d552478fa60` | 2026-02-23T15:44:03Z | https://github.com/mrbumpy409/GeneralUser-GS | **Tanpa LICENSE file** (default all-rights) | Kandidat SoundFont; **dilarang bundle** sebelum izin jelas | evaluated (blocked asset) |
| Meowchestra/SoundFonts (MS Basic) | `main` | `112717949aa21c2efffb77a65c5ba34c38b00338` | 2026-02-04T19:37:08Z | https://github.com/Meowchestra/SoundFonts | NOASSERTION | Audit per sampel; unduhan opsional dalam-app | evaluated (blocked asset) |

## C. Aturan penambahan dan pemeliharaan registry

1. Tambahkan baris bersamaan dengan PR yang memperkenalkan coordinate/kode.
2. Repo eksternal: cantumkan branch/tag **dan** commit SHA penuh 40 karakter, tanggal commit
   ISO-8601, URL sumber, SPDX lisensi, tujuan, dan status; jangan hanya menandai tag mengambang.
3. Verifikasi berkas LICENSE pada commit terpinned (bukan hanya badge README); binary native/
   SoundFont/bobot tambahkan provenance: URL unduh, SHA-256, tanggal verifikasi, auditor.
4. Hapus baris saat dependensi dihapus; sinkronkan dengan `THIRD_PARTY_NOTICES.md`,
   `docs/licenses/`, dan matriks di `docs/research/license-matrix.md`.
5. Fail closed: `scripts/dependency-audit.sh` (CI `dependency-audit.yml`) gagal bila coordinate
   build tidak tercatat atau registry lisensi kosong.
6. Lisensi kode tidak mencakup model/bobot/voicebank/SoundFont; cek registry masing-masing:
   `MODEL_LICENSES.md`, `VOICEBANK_LICENSES.md`, `ASSET_LICENSES.md`.
