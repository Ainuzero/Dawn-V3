# DAWN V3 — Basic Android DAW Shell (MIDI-first, offline core)

DAWN V3 adalah Digital Audio Workstation (DAW) berbasis MIDI untuk Android: pengguna membuat
proyek multi-track, mengedit note di piano roll, memutar instrumen, dan (tahap lanjutan) menghasilkan
vokal sintetis. Desain mengikuti blueprint riset (lampiran `DAWN_V1_DEVELOPMENT_BLUEPRINT.pdf`
dan `DAWN_V1_MASTER_PROMPT.txt`). Nama teknis boleh bahasa Inggris; dokumentasi utama dicampur Indonesia/Inggris.

> **Status jujur (recheck 2026-12-14, branch `phase/0-1-completion`):** Gate 0 otomatis
> selesai (milestone/labels/issue, proteksi `main`, registry audit PASS). Shell DAWN V3
> terbukti build: `android-ci` hijau (runs `49207630419`, `49208104643`); artifact debug
> APK `16714344652` (`android-debug-apk` run `49207836641`, 16.212.505 byte,
> SHA-256 `c03e0b10…fbac6`). Riset Phase 1 ter-SHA pass 2 untuk UAPMD, OpenUtau Mobile,
> dan 11 kandidat lain; spike UAPMD/OpenUtau Mobile terisolasi (`_spikes/`, workflow dispatch-only).
> APK belum diuji sentuh di Infinix GT 30 Pro, dan belum ada pemutaran audio/render vokal yang
> terbukti. Jangan mengklaim fitur audio/synth/vokal sebelum ada bukti uji perangkat.
> PR #9 https://github.com/Ainuzero/Dawn-V3/pull/9 **merged** (merge commit `d370391`);
> head final `d2ddf79`: `android-ci` `49215479098`, `dependency-audit` `49215479077` success;
> pasca-merge `android-ci` `49215617718` success di `main`.
> Detail: `docs/gates/phase-0-checklist.md`, `docs/gates/phase-1-checklist.md`.

## Prinsip produk

- Hybrid AI: cloud opsional + generator lokal deterministik; inti DAW tetap jalan offline.
- MIDI/struktur musik editable menjadi pusat; output audio AI bukan pengganti MIDI.
- Lisensi terbukti untuk kode, model, voicebank, dan sampel; tidak membundel aset tanpa izin.
- Target biaya Rp0: free tier dipakai dengan kuota yang dijelaskan, tanpa klaim unlimited.
- Pengembangan terkendali dari HP; APK dibangun di cloud CI, bukan mewajibkan Android Studio.

## Peta fase (gate wajib blueprint)

| Fase | Gate utama | Status saat ini |
|---|---|---|
| 0 Governance & repo | README, LICENSE, notices, ADR, threat model, templates, milestone/labels/issue, proteksi branch | ✅ Selesai (`docs/gates/phase-0-checklist.md`) |
| 1 Build feasibility spike | Bukti build fondasi; ADR berbasis bukti; matriks lisensi/kompatibilitas; spike terisolasi | 🟡 Build shell hijau; riset pass 2 selesai; reproduksi spike upstream + uji device blocked |
| 2 CI/CD & agent | Build/test artifact tanpa secret berlebih | 🟡 Workflow aktif; audit dispatch; `GEMINI_API_KEY` belum diisi pemilik |
| 3 DAW MVP | Project simpan/buka, piano roll, MIDI, playback, WAV export | Shell + model + test disiapkan; fitur audio menyusul |
| 4 Audio & instrumen | Engine stabil, SoundFont legal, gain/pan/mute/solo | Belum mulai (ADR-0002) |
| 5 AI Music Director | Plan JSON tervalidasi → multitrack MIDI editable | Generator lokal + skema disiapkan |
| 6 Vocal editor | Lyric→note, phoneme, render async | Model `VocalNote` disiapkan; render belum |
| 7 Voicebank & bahasa JP/EN/ID | Registry izin + uji fonetik | Registry kosong (belum ada voicebank disetujui) |
| 8 Mixer, mastering, export | WAV/stems tervalidasi | Belum mulai |
| 9 Offline & reliabilitas | Airplane mode, recovery, storage | Desain offline-first; pengujian menunggu |
| 10 Security, lisensi, QA | SBOM, audit lisensi, uji HP | Pipeline audit dasar disiapkan |
| 11 Release candidate | Signed APK, checksum, release notes | Belum |
| 12 Maintenance | Dependency patch, review kuota, crash report | Belum |

## Struktur repository (disesuaikan dari blueprint; tidak ada folder kosong)

```
DAWN-V3/
├── app/                         # Modul Android tunggal (Kotlin + Compose)
│   ├── build.gradle.kts
│   └── src/
│       ├── main/java/com/dawnv3/studio/
│       │   ├── ui/              # Home, Timeline, PianoRoll, Mixer, AI, Credits
│       │   ├── core/model/      # Project, Track, MidiNote, VocalNote, MusicPlan
│       │   ├── core/midi/       # Penulis SMF minimal + validasi
│       │   ├── core/plan/       # Skema MusicPlan + compiler ke MIDI
│       │   └── core/ai/         # Generator fallback lokal (offline)
│       └── test/java/...        # Unit test JVM murni
├── docs/
│   ├── spec.md, plan.md, REPORT.md
│   ├── adr/                     # ADR-0001 … 0005
│   ├── research/                # Inspeksi upstream + matriks + feasibility
│   └── architecture/           # Threat model
├── .github/
│   ├── workflows/               # CI, debug APK, audit, release (gated), Gemini (gated)
│   ├── ISSUE_TEMPLATE/
│   └── PULL_REQUEST_TEMPLATE.md
├── scripts/
├── LICENSE (MIT, kode baru)
├── THIRD_PARTY_NOTICES.md, DEPENDENCIES.md
├── ASSET_LICENSES.md, MODEL_LICENSES.md, VOICEBANK_LICENSES.md
├── GEMINI.md, SECURITY.md, CONTRIBUTING.md, CODE_OF_CONDUCT.md
└── README.md
```

## Build

### Di GitHub Actions (jalur utama; pengguna tidak perlu SDK lokal)

1. Push ke `main` atau buka PR → `android-ci.yml` menjalankan unit test + assemble debug.
2. Jalankan `android-debug-apk.yml` (workflow_dispatch) → unduh artifact APK debug + checksum SHA-256.
3. Pasang APK di HP: salin file dan tap (izinkan sumber tak dikenal untuk installer itu), atau
   `adb install app-debug.apk` bila adb tersambung.

### Lokal (opsional, untuk yang punya SDK)

- JDK 17, Android SDK compileSdk 34; buka di Android Studio atau:
  `gradle wrapper --gradle-version 8.9` lalu `./gradlew :app:assembleDebug`.
- Host ber-JDK 11 tanpa SDK hanya menghasilkan source; tidak dipaksa build di mesin tersebut.

## Lisensi dan kredit

- Kode baru: MIT (`LICENSE`).
- Dependensi AndroidX/Compose: Apache-2.0 (lihat `THIRD_PARTY_NOTICES.md`).
- Riset upstream (belum tentu dipakai): UAPMD MIT inti (modul opt-in Apache-2.0); OpenUtau Mobile
  Apache-2.0; OpenUtau MIT; DiffSinger Apache-2.0 (kode); Oboe Apache-2.0; FluidSynth LGPL-2.1;
  miniaudio Unlicense/MIT-0; audiocraft kode MIT (bobot CC-BY-NC-4.0, tidak dibundle).
- Detail dan status aset/model/voicebank ada di file registry lisensi. Jangan menganggap kode
  berlisensi berarti model/sampel juga bebas.

## Roadmap backlog (kecil, actionable)

1. ~~Menghubungkan repo ke GitHub dan push `main`~~ ✅ https://github.com/Ainuzero/Dawn-V3 (public); proteksi branch `main` aktif.
2. ~~Memastikan `android-ci` hijau di CI; simpan log dan ukuran APK~~ ✅ runs `49207630419`, `49208104643`; artifact `16714344652` (`android-debug-apk` run `49207836641`, 16.212.505 byte) + SHA-256.
3. Unduh artifact debug APK, pasang di Infinix GT 30 Pro, smoke test Home/Piano Roll/Credits; laporkan crash via `bug_report.yml`.
4. Dispatch `spike-uapmd.yml` / `spike-openutau-mobile.yml` pada window kuota; ukur durasi, ukuran APK, menit runner; perbarui ADR-0001 dengan metrik nyata.
5. Piano roll interaksi sentuh (grid, tambah/geser/resize note, velocity lane, snap, undo/redo).
6. Adapter AI cloud dengan schema MusicPlan + fallback lokal; indikator status offline.
7. Vocal track: lyrics→note editor; integrasi render async; registry voicebank berizin.
8. Mixer/export WAV/stem dengan validasi durasi, kanal, sample rate.
