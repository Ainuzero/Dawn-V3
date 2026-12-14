# REPORT.md — Dawn-V3 basic shell

Tanggal: 2026-12-14 (WIB). Mode: local source; APK belum ada sampai CI pertama hijau.

## Asal-usul

- Dawn-V3 adalah saluran bersih dari Phase 0/1 shell `DAWN-V1`, disesuaikan menjadi repo basic baru.
- Package/applicationId: `com.dawnv3.studio`; root project `dawn-v3`; versi `0.1.0-v3-baseline`.
- Tidak menyalin history Git lama; commit baru dibuat di folder ini setelah perubahan branding.

## Isi

- Governance: MIT `LICENSE`, SECURITY/CONTRIBUTING/CoC/GEMINI, lima registry lisensi, template issue/PR.
- ADR-0001…0005; research matriks UAPMD, OpenUtau Mobile, dan stack lain; data mentah SHA/license.
- Modul `:app` Kotlin/Compose: Home, Timeline, Piano Roll, Mixer, AI Director, Credits.
- Logika JVM murni: validasi MIDI, compiler plan→MIDI (480 PPQ), generator offline, penulis SMF Type 1,
  penyimpanan proyek JSON privat; lima berkas unit test.
- Workflow: `android-ci` (JDK 17 + Gradle 8.9), `android-debug-apk`, `dependency-audit`,
  `android-release` gated keystore, tiga workflow agent gated `GEMINI_API_KEY` lewat step guard.

## Status gate

| Gate | Status |
|---|---|
| 0 Governance | Selesai lokal |
| 1 Riset feasibility | Selesai; build spike belum dijalankan |
| 2 CI | File siap; belum dieksekusi di repo ini |
| 3 DAW MVP | Shell data/UI basic; playback/editing interaktif menyusul |
| 4 Audio engine | Ditunda (ADR-0002) |
| 5 AI Director | Skema + generator lokal; adapter cloud opsional |
| 6 Vocal editor | Model `VocalNote`; render belum |
| 7 Voicebank JP/EN/ID | Registry kosong; belum ada voicebank berizin |
| 8–11 | Belum mulai |

## Bukti lokal

- `scripts/dependency-audit.sh` memeriksa koordinator dependency di `app/build.gradle.kts` dan
  kelima registry lisensi; fail-closed bila ada yang hilang/tidak tercatat.
- Host tidak memiliki Android SDK/Gradle; unit test dan APK dibangun di GitHub Actions JDK 17.

## Bukti build (CI)

- Repo publik: https://github.com/Ainuzero/Dawn-V3
- `android-ci` run `49207630419` — **success**: JDK 17, SDK, Gradle 8.9, `testDebugUnitTest` + `assembleDebug`.
- `android-debug-apk` run `49207836641` — **success**: artifact `dawn-v3-debug-apk-build1`.
- APK: `app-debug.apk` ≈ 16.7 MB; SHA-256:
  `c03e0b101d1cad68dfbd0e3529ce37feb8f30ead1e834bec9ffc14abe07fbac6`.
- Catatan: build debug melalui CI, bukan klaim fitur audio. Belum ada pengujian peluncuran di
  Infinix GT 30 Pro; playback, mixer audio, dan render vokal belum terbukti.

## Blocker / langkah berikut

1. Unduh artifact debug APK dari Actions, pasang ke HP, smoke test Home/Piano Roll/Credits,
   dan laporkan crash melalui template issue.
2. Perbaiki temuan uji perangkat; lanjutkan piano roll interaksi, undo/redo, dan ekspor SMF.
3. Baru lanjut spike UAPMD/OpenUtau Mobile dan fitur audio/vokal berdasarkan bukti build.

## Larangan klaim

Belum ada pemutaran audio, synthesizer, atau render vokal yang terbukti. Bobot non-komersial,
SoundFont tanpa lisensi, dan voicebank tak terverifikasi tidak dibundel.
