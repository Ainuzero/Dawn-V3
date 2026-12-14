# Riset 03 — Matriks kandidat teknologi lain

> Inspeksi 2026-12-14 via GitHub API; SHA lengkap di `docs/research/raw/repo-metadata.json`.
> Pass 2 recheck 2026-12-14 (GitHub API, 11 repo di luar UAPMD/OpenUtauMobile):
> metadata mesin di `docs/research/raw/stack-metadata.json`; tabel "Recheck pass 2" di bawah.
> Status lisensi model/aset **terpisah** dari lisensi kode (aturan blueprint bagian C/L).

| Area | Repo | SHA / branch | License kode | Temuan ringkas | Keputusan awal DAWN V3 |
|---|---|---|---|---|---|
| Vocal synthesis | openvpi/DiffSinger | `17d8140b04…` / main | Apache-2.0 (kode) | PyTorch SVS; README melarang cloning suara tanpa persetujuan; bobot model/voicebank/vocoder punya lisensi masing-masing | Abstraksi render asinkron/cloud; **jangan bundle bobot**; audit tiap voicebank (ADR-0004) |
| Audio I/O low-latency | google/oboe | `e1ec366ce0…` / main | Apache-2.0 | Library C++ Android; prefab; sudah dipakai UAPMD Android | Integrasikan hanya bila backend native dipakai; tidak dua callback engine (ADR-0002) |
| SoundFont synth | FluidSynth/fluidsynth | `c18957085f…` / master | **LGPL-2.1** | Android via NDK+vcpkg (NDK 27.3.13750724, API 24+, arm64 dulu); static link ke app tertutup melanggar LGPL; opsi dependency GPL wajib dihindari; prebuilt artifacts tersedia | Defer sampai proof-of-build; dynamic linking/relibrary; audit flag build (ADR-0002) |
| Audio I/O ringan | mackron/miniaudio | `877ea4a7c2…` / master | MIT **atau** Unlicense (dual; `LICENSE` berisi kedua teks) | Single-header C; bukan DAW; fallback alternatif bila Oboe berlebihan | Cadangan evaluasi; bukan fondasi sequencer |
| AI audio generatif | facebookresearch/audiocraft | `896ec7c47f…` / main | Kode MIT; **bobot model CC-BY-NC-4.0** (`LICENSE_weights`) | Text/audio generation, bukan MIDI-first | Bobot non-komersial tidak di-bundle; bukan sumber MIDI (ADR-0003) |
| Riset AI musik | magenta/magenta | `c15687ebd1…` / main | Apache-2.0 | Repo rendah aktivitas; referensi riset saja | Bukan dependency wajib |
| MIDI utilitas test | mido/mido | `d261ee41db…` / main | MIT | Python; untuk tooling/test backend, bukan MIDI engine real-time Android | Tooling CI/test bila diperlukan; bukan runtime HP |
| SoundFont kandidat | mrbumpy409/GeneralUser-GS | `684543d5e5…` / main | **Tidak ada LICENSE file** | 261 preset GM/GS, 30.7 MB; distribusi sampel tidak jelas | **Jangan bundle**; hanya titik awal riset; aset wajib manifest lisensi |
| SoundFont kandidat | Meowchestra/SoundFonts (MS Basic) | `112717949a…` / main | NOASSERTION (bukan SPDX tunggal) | Berbasis FluidR3/MuseScore_General; `Sample_Sources.csv`; butuh audit per sampel | Audit per-file dulu; model unduhan opsional dalam-app |
| AI coding agent | google-github-actions/run-gemini-cli | `07d4f8d2ee…` / main | Apache-2.0 | Butuh secret `GEMINI_API_KEY`; aksi PR/issue; pin SHA; permission minimal | Dipakai di workflow ter-gate (Phase 2); secret hanya di GitHub Secrets |
| Desktop vocal referensi | openutau/OpenUtau | `5177f468ae…` / master | MIT (`LICENSE.txt`) | Win/macOS/Linux; OpenUtau.Core, phonemizer, singer system | Referensi arsitektur/format; bukan drop-in Android |

## Recheck pass 2 — 2026-12-14 (GitHub API, 11 kandidat di luar UAPMD/OpenUtauMobile)

> Kolom lengkap (pushed_at, stars, sources API) di `docs/research/raw/stack-metadata.json`.
> **Kesimpulan umum: tidak ada head SHA / commit date yang berubah vs pass 1.** Perubahan berada pada
> fakta tambahan: tag rilis terbaru, verifikasi isi file LICENSE, status archived, dan keputusan aset.
> Penanda: 🔄 = fakta baru/diperbaiki vs tabel lama; ⛔ = keputusan "jangan bundle" ditegaskan.

| Repo | Area | Head SHA (40) | Commit date (ISO) | Latest tag (name @ sha pendek) | License kode (file terverifikasi) | Archived | Catatan perubahan vs pass 1 | Feasibility Android/DAWN singkat |
|---|---|---|---|---|---|---|---|---|
| openutau/OpenUtau | Desktop vocal referensi | `5177f468ae50e19205981de7fd11a84cbb718eec` | 2026-12-13T23:57:02Z | `build/0.1.539` @ `69d7ecd`; GitHub Release `0.1.576` (2026-10-20) | MIT (`LICENSE.txt`) | false | 🔄 tag/release tercatat; SHA/date tetap | .NET desktop Win/macOS/Linux; referensi arsitektur USTX/phonemizer; bukan drop-in Android |
| openvpi/DiffSinger | AI SVS engine | `17d8140b04baf8ad0cff8338bb59d3c6325e3ead` | 2026-11-19T04:54:49Z | `v2.5.1` @ `323a569` (2026-01-08) | Apache-2.0 (`LICENSE`, kode) | false | 🔄 tag v2.5.1; bobot/voicebank tidak ada di repo; SHA/date tetap | PyTorch berat → render async/cloud; ⛔ jangan bundle bobot; audit voicebank (ADR-0004); README larang cloning suara tanpa izin |
| google/oboe | Audio I/O native | `e1ec366ce03864d4b2bbe67e2f499035c8dc4e0b` | 2026-12-11T00:53:18Z | `1.11.2` @ `a36d098` (2026-11-23) | Apache-2.0 (`LICENSE`; `MODULE_LICENSE_APACHE2`) | false | 🔄 tag 1.11.2; SHA/date tetap | C++ low-latency Android (OpenSL ES/AAudio), prefab; dipakai hanya bila jalur native aktif; satu callback engine (ADR-0002) |
| FluidSynth/fluidsynth | SoundFont synth | `c18957085f37a3213fb31f4a6a38c5174259df37` | 2026-12-13T09:55:20Z | `v2.6.4` @ `38a8237` (Release 2026-12-13) | LGPL-2.1 (`LICENSE`) | false | 🔄 rilis baru v2.6.4; spesifikasi build Android terverifikasi dari workflow/dok resmi (lihat sub-bagian) | C SoundFont2; build NDK+vcpkg kompleks → Phase 4 proof-build; ⛔ static-link tertutup melanggar LGPL |
| mackron/miniaudio | Audio I/O ringan | `877ea4a7c2601c7b0f2a44e83dfac42e6470fea6` | 2026-10-31T03:40:09Z | `0.11.26` @ `877ea4a` | API `NOASSERTION`; file `LICENSE` = **Unlicense (public domain) ATAU MIT-0 (MIT No Attribution)**, pilih salah satu | false | 🔄 koreksi lisensi: bukan MIT standar; MIT-0 tanpa syarat notice | Single-header C, Android didukung; playback/capture/mixing; cadangan bila Oboe berlebihan; bukan synth/sequencer |
| facebookresearch/audiocraft | AI audio generatif | `896ec7c47f5e5d1e5aa1e4b260c4405328bf009d` | 2025-03-13T16:01:11Z | `v1.3.0` @ `72cb16f`; tanpa GitHub Release | Kode MIT (`LICENSE`); ⛔ bobot **CC-BY-NC-4.0** (`LICENSE_weights`, terverifikasi di root) | false | 🔄 `LICENSE_weights` dikonfirmasi ada & berteks CC-BY-NC 4.0 International; SHA/date tetap | PyTorch research lib (MusicGen/AudioGen/EnCodec); bukan MIDI-first; ⛔ bobot non-komersial tidak di-bundle; bukan runtime HP |
| magenta/magenta | Riset AI musik | `c15687ebd1c1cc12658cd468c737d3c24c02b918` | 2026-01-06T01:17:53Z | `v2.1.4` @ `82ef836` (2022-08-01) | Apache-2.0 (`LICENSE`) | **true (archived, terkonfirmasi)** | 🔄 status archived ditegaskan; commit tip = "Update status to indicate repository is archived" | Read-only, tanpa perawatan; bukan dependency; referensi historis saja |
| mido/mido | MIDI utilitas Python | `d261ee41db32717fb73dfaa14162159fb6529ef5` | 2026-11-09T17:10:01Z | `1.3.3` @ `7313549` (annotated); PyPI `1.3.3` (2024-10-25) | MIT (`LICENSE`; folder `LICENSES/`) | false | 🔄 versi PyPI & tag annotated dicatat; SHA/date tetap | Python SMF/ports; tooling test/CI terpisah; bukan engine real-time Android |
| mrbumpy409/GeneralUser-GS | Aset SoundFont | `684543d5e5efaef08d02be50dcda8d552478fa60` | 2026-02-23T15:44:03Z | null (tanpa tag/release) | API `null`; ⛔ **tidak ada file LICENSE/COPYING** di root (contents API: `.sf2`, `README.md`, `demo MIDIs/`, `documentation/`, `support/`) | false | 🔄 ketiadaan lisensi ditegaskan ulang via contents API | ⛔ jangan bundle (default all rights reserved); rujukan format GM/GS saja; wajib manifest lisensi aset |
| Meowchestra/SoundFonts (MS Basic) | Aset SoundFont | `112717949aa21c2efffb77a65c5ba34c38b00338` | 2026-02-04T19:37:08Z | `v2.0.0` @ `1127179` | API `NOASSERTION`; file `LICENSE` prosa mengklaim MIT "as described in COPYING" tetapi **COPYING tidak ada**; memuat ulang kredit FluidR3 Frank Wen + Ethan Winer/Michael Schorsch | false | 🔄 ditemukan `LICENSE` prosa (tidak mengubah NOASSERTION); `Sample_Sources.csv` 227 baris; folder `samples/` ~1000 entri, `instruments/` 204 berkas | ⛔ jangan bundle sebelum audit provenance per-sampel; lebih baik unduh in-app saat dipakai |
| google-github-actions/run-gemini-cli | AI coding action (CI) | `07d4f8d2ee4a891b5e2541e0ea2c78536ed7147d` | 2026-11-29T23:22:10Z | `v0.1.22` @ `f77273f` (2026-04-24; tag lebih lama dari tip) | Apache-2.0 (`LICENSE`) | false | 🔄 tiga workflow lokal memin **full SHA** `07d4f8d2ee4a891b5e2541e0ea2c78536ed7147d` (= tip main recheck ini) | Tooling CI ter-gate Phase 2; butuh secret `GEMINI_API_KEY` di GitHub Secrets; bukan kode aplikasi |

### FluidSynth — ringkasan persyaratan build Android (dok resmi + workflow, recheck 2026-12-14)

Sumber: `doc/android/README.md`, wiki `BuildingForAndroid`, `.github/workflows/android.yml`, `.github/scripts/android-build.sh`.

- **NDK**: `27.3.13750724` (workflow `NDK_VERSION`; wiki memuat versi yang sama); toolchain CMake NDK; **min Android API 24** (`ANDROID_API=24` default; build gagal di bawah itu).
- **vcpkg**: rilis `2026.10.16` (`VCPKG_VERSION`; checkout `microsoft/vcpkg` ref tag); manifest `.github/vcpkg-android/vcpkg.json` dengan overlay triplets Android.
- **Dependensi vcpkg**: `oboe` + `libsndfile` (FLAC, Ogg, Vorbis, Opus); paket build akhir: `fluidsynth`, `fluidsynth-assetloader`, `oboe`, `sndfile`, `flac`, `ogg`, `opus`, `vorbis*`.
- **Alur build**: `android-build.sh build-dependencies` → `build-and-install` → `package`; output `libfluidsynth.so` + `libfluidsynth-assetloader.so`; ABI arm64-v8a lebih dulu (matrix juga v7a/x86/x86_64).
- **Kewajiban LGPL-2.1**: dynamic linking / pustaka relinkable wajib; static link ke app tertutup = pelanggaran; simpan notice LGPL; **hindari dependency opsional GPL** (akan menjadikan fluidsynth + app berlisensi GPL). `libc++_shared.so` tidak dipaketkan oleh build; disediakan app dari NDK. Step `package` memeriksa 16 KB ELF page alignment (syarat Android 15+). Prebuilt archive tersedia di Releases/CI bila spike ingin menghindari kompilasi dari nol.

### Keputusan lisensi aset yang ditegaskan pass 2

- ⛔ **audiocraft bobot (MusicGen/AudioGen/EnCodec/MAGNeT/JASCO)**: `LICENSE_weights` = **CC-BY-NC-4.0** (non-komersial) → keputusan "tidak di-bundle ke APK/aset wajib" tetap berlaku; kode MIT tidak mengubah lisensi bobot.
- ⛔ **GeneralUser-GS**: tanpa file lisensi → tetap "jangan bundle"; tidak ada perubahan interpretasi.
- ⛔ **MS Basic (Meowchestra/SoundFonts)**: klaim MIT pada berkas `LICENSE` prosa tidak cukup untuk aset biner; audit `Sample_Sources.csv` + provenance setiap sampel sebelum bundle; default: unduh in-app, bukan embed.

## Catatan kuota dan biaya (target Rp0)

- GitHub Actions gratis untuk repo publik (menset jam/bulan terbatas; akun private jauh lebih kecil) —
  angka kuota wajib dicek ulang sebelum tiap rencana build besar (NDK/.NET AOT).
- Gemini API free tier punya kuota dan dapat berubah; jangan diklaim unlimited; sediakan
  fallback template lokal saat offline/kuita habis (ADR-0003).
- Tidak ada kartu kredit sebagai prasyarat; service berbayar tidak digunakan.
