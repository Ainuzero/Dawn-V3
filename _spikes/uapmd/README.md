# Spike terisolasi — UAPMD Android debug APK (Phase 1 gate, DAWN V3)

> Status spike: **belum dijalankan**. Folder ini hanya berisi rencana, metadata bukti,
> dan workflow metadata-check dispatch-only. Tidak ada kode upstream yang disalin ke
> modul shell DAWN (`app/`), dan tidak ada perubahan fungsional pada kode upstream.

## 1. Tujuan

Menjawab gate Phase 1: **apakah debug APK Android UAPMD bisa dibangun ulang dari commit
terpin tanpa modifikasi fungsional**, dan berapa biayanya (durasi, ukuran APK, menit
runner, lisensi). Hasilnya menjadi masukan ADR (bukan keputusan subjektif):

- Jika `assembleDebug` hijau dan terukur → kandidat integrasi engine Phase 2 dengan
  syarat audit lisensi transitif.
- Jika blocked/gagal/berat → catat alasan tertulis dan pertahankan shell Compose
  greenfield sebagai jalur utama.

Bukti yang sudah ada (pihak ketiga, lihat bawah):

- Inspeksi + recheck: `docs/research/01-uapmd-inspection.md` (bagian 7, pass 2).
- Metadata terstruktur: `docs/research/raw/uapmd-metadata.json`.
- Workflow upstream: `docs/research/raw/uapmd-android.yml`,
  `docs/research/raw/uapmd-android_app_build.gradle.kts`,
  `docs/research/raw/uapmd-android_.gitmodules`,
  `docs/research/raw/uapmd-android_gradle_libs.versions.toml`.

## 2. Aturan isolasi

1. **Jangan merge ke shell.** Berkas UAPMD tidak dimasukkan ke `app/`; tidak ada `import`
   atau dependency Gradle shell yang menunjuk ke repo ini. Spike hidup mandiri di
   `_spikes/uapmd/` dan (nanti) di workflow dispatch-only.
2. **Tidak mengubah kode fungsional upstream.** Repo `atsushieno/uapmd` di-checkout pada
   SHA pin; perubahan hanya pada lapisan spike (flag CMake yang dicatat, konfigurasi
   spike, catatan hasil), bukan sumber `source/` atau `android/app/src/`.
3. **Workflow tidak otomatis.** `.github/workflows/spike-uapmd.yml` hanya
   `workflow_dispatch`; tidak ada `push`, `pull_request`, atau `schedule`. Job build NDK
   dibiarkan sebagai placeholder komentar sampai anggaran menit disetujui.
4. **Pemisahan bukti.** Setiap baris hasil menandai sumber: `upstream-third-party`
   (run/release milik maintainer) vs `dawn-spike` (run fork/spike kita). Tidak ada klaim
   APK DAWN sebelum ada run `dawn-spike` yang sukses.
5. **Tidak menyimpan secret.** Keystore release tidak dibawa ke spike; debug APK tidak
   memerlukan signing. Secret apa pun hanya di GitHub Secrets, tidak di file ini.

## 3. Catatan lisensi

- `atsushieno/uapmd` inti: **MIT** (`LICENSE`, Copyright (c) 2024-2026 Atsushi Eno).
- Modul opt-in upstream: **Apache-2.0** — `uapmd-ara`, `uapmd-mir`, serta dependency
  native opt-in (ARA SDK, basic-pitch, DrumScript, ysfx) menurut README dan
  `LICENSE.APACHE-2.0.txt`.
- `atsushieno/aap-core`: **MIT** (file LICENSE; API SPDX MIT).
- `atsushieno/aap-ara`: isi file LICENSE = **Apache-2.0** (deteksi GitHub API
  `NOASSERTION`; audit mengikuti teks file, bukan badge).
- Belum diaudit (blocker sebelum bundle): dependency transitif native via CPM
  (mis. eigen MPL, SDL3, Oboe Apache-2.0, fmt, libremidi BSD/MIT, dll.) dan
  `android/external/SDL3-3.4.0.aar`. Lihat `docs/research/license-matrix.md`.
- Aturan: bila spike hanya mematikan fitur opt-in berat, catat modul Apache-2.0 mana
  yang tidak ikut ter-build; bila diaktifkan, wajib NOTICE/attribution sebelum distribusi.

## 4. Tautan bukti (per 2026-12-14)

- Repo: https://github.com/atsushieno/uapmd
- HEAD pass 2: `0e89a09df20fa440b277e2f70495c889941402c8` (2026-12-14T04:17:26Z)
- Tag rilis terbaru: `0.7.0` @ `9f708d3300b4a6f8109eee0fadccf286db8b7a45`
- Release 0.7.0 (aset pihak ketiga): https://github.com/atsushieno/uapmd/releases/tag/0.7.0
  berisi `app-debug.apk` 77.803.542 B dan `app-release.aab` 48.743.354 B.
- Run CI Android sukses terbaru (pihak ketiga):
  https://github.com/atsushieno/uapmd/actions/runs/45523451708
  (success, workflow_dispatch, 2026-11-25T01:08:09Z, job wall ~1.728 s).
- Ringkasan workflow `build android`: 24 run, 21 success, 3 failure (semua dispatch).
- Dependency: https://github.com/atsushieno/aap-core (HEAD `8f87d406…`, tag `v0.12.2`),
  https://github.com/atsushieno/aap-ara (HEAD `8bc7bb10…`, tag `v0.1.2`).

## 5. Batas kejujuran (apa yang belum terbukti)

- **Belum ada APK dari spike DAWN.** Host VM tidak memiliki Android SDK, NDK, CMake,
  Gradle, maupun adb; build lokal tidak mungkin di sesi ini.
- Run hijau upstream dan APK release upstream adalah bukti pihak ketiga bahwa toolchain
  maintainer berhasil — bukan bukti bahwa fork/spike kita berhasil, dan bukan bukti
  aplikasi berjalan di Infinix GT 30 Pro.
- Klaim fitur (import SMF, save/load `.uapmdz`, render WAV offline, plugin hosting ARA)
  tetap klaim upstream sampai diuji runtime pada perangkat target.
- Pengukuran ukuran APK, durasi build sebenarnya, dan konsumsi menit runner untuk
  konfigurasi spike kita belum ada; lihat `spike-plan.md` untuk metrik yang harus dicatat.
