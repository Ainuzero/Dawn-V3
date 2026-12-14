# Spike-plan — OpenUtauMobile (isolated, Phase 1)

> Rencana ini mengubah temuan riset menjadi eksekusi terukur. Tidak ada langkah yang boleh
> menambahkan solusi .NET ke shell Gradle/Kotlin DAWN V3. Perintah di bawah ditranskripsi dari
> workflow upstream pihak ketiga (`dev`: `pr-requirements.yml`, `build-android.yml`; V1:
> `raw/om-workflow-main.yml`); sesuaikan ke fork spike bila dijalankan.

## 1. Keluaran yang dibuktikan spike

| Metrik | Cara ukur | Bukti yang diterima |
|---|---|---|
| Build sukses (V2 arm64) | Run CI spike; log `dotnet build`/`publish` | URL run hijau + nama artefak + durasi menit |
| Ukuran APK | `ls -l` artefak; bandingkan dengan APK rilis V1 (189.9 MB arm64 / 250.1 MB universal) | Angka bytes + screenshot/listing |
| Startup time + heap | `adb logcat` / `dumpsys meminfo` setelah launch di HP target | Angka rata-rata 3 launch; PSS/Java heap |
| Sinyal crash | Reproduksi buka aplikasi, buka USTX minimal, simpan; cek crash log / `.autosave.ustx` | Jumlah crash; isi autosave bila ada |
| Round-trip USTX minimal | Buat 1 note + 1 vokal, simpan `.ustx`, tutup, buka kembali; bandingkan teks/XML | Bukti berkas terdokumentasi; bukan klaim rendering |
| Audit native `worldline` | Hash file hasil build; cek MIT `LICENSE.worldline.txt`; catat NDK/Bazel versi | Tabel hash + versi toolchain; status vs binary master |
| Beban kuota menit | Catat menit CI per run | Angka; alasan pilihan Debug/build |

## 2. Pin commit (jangan mengambang)

| Cabang | SHA penuh | Tanggal | Catatan |
|---|---|---|---|
| dev (V2, utama spike) | `1d354f06115cbcee1bab36d6c446213481965ab4` | 2026-12-04T14:30:49Z | Avalonia 12.2.0; `net11.0-android37.0`; min API 24 |
| master (V1, pembanding) | `11a8cf62bbaec7c8317a228121318be2a0c3d73d` | 2026-12-04T14:49:41Z | .NET 9 MAUI; min API 21; hanya untuk perbandingan toolchain |

Checkout eksak (di mesin CI spike, bukan host VM):

```bash
git clone -b dev https://github.com/vocoder712/OpenUtauMobile.git spike-om
cd spike-om
git checkout 1d354f06115cbcee1bab36d6c446213481965ab4
```

## 3. Prasyarat lingkungan (dari workflow `dev` upstream)

| Komponen | Versi / nilai | Sumber |
|---|---|---|
| .NET SDK | `11.0.100` (`global.json`, rollForward latestPatch) | `dev/global.json` |
| .NET workload | `dotnet workload install android` | `pr-requirements.yml`, `build-android.yml` |
| Java | Temurin 21 | `build-android.yml` |
| Android SDK | `platforms;android-37.0`, `build-tools;37.0.0`, `platform-tools` | `pr-requirements.yml` |
| Android NDK | `30.0.16248370` (`native/android-ndk-version.txt`) | workflow `build-android.yml` |
| Native build | Python 3.13 + Bazelisk 1.29.0 (`.github/actions/setup-worldline`) | `native/worldline/README.md` |
| Memori runner | swap 6 GB (fallocate 6G) seperti upstream | `build-android.yml` |
| Telemetri | `AVALONIA_TELEMETRY_OPTOUT=1` | workflow upstream |

Catatan: host Phase 1 (`build-feasibility-report.md` §1) tidak memiliki satupun komponen ini;
spike tidak boleh diklaim berhasil tanpa run CI yang terlihat.

## 4. Langkah build persis (urutan)

### 4.1 Checkout dan restore

```bash
AVALONIA_TELEMETRY_OPTOUT=1
dotnet restore OpenUtauMobile.Android/OpenUtauMobile.Android.csproj
```

### 4.2 Verifikasi PR-style (paling ringan; meniru `pr-requirements.yml`)

```bash
dotnet build OpenUtauMobile.Android/OpenUtauMobile.Android.csproj \
  --runtime android-arm64
```

Catat: exit code, durasi menit, peringatan XA0141 (16 KB alignment) bila muncul, dan apakah
native `worldline`/`game` ter-build dari `native/` via Bazel (bukan dari binary pra-built).

### 4.3 Debug publish APK arm64 (untuk pengukuran runtime; hindari Release AOT dulu)

```bash
dotnet publish OpenUtauMobile.Android/OpenUtauMobile.Android.csproj \
  --runtime android-arm64 \
  -c Debug \
  -p:AndroidPackageFormat=apk \
  -p:AndroidKeyStore=false
```

Release penuh (hanya jika kuota memungkinkan; pola `build-android.yml`):

```bash
dotnet publish OpenUtauMobile.Android/OpenUtauMobile.Android.csproj \
  --runtime android-arm64 \
  -c Release \
  -p:AndroidPackageFormat=apk \
  -p:AndroidKeyStore=false
```

Bandingkan dengan perintah canary V1 lama bila mengevaluasi `master`:
`dotnet publish OpenUtauMobile.Android/OpenUtauMobile.Android.csproj -c Release -f net10.0-android36.0`
(snapshot `raw/om-workflow-main.yml`; struktur master sebenarnya memakai `OpenUtauMobile/OpenUtauMobile.csproj`).

### 4.4 Pengukuran di perangkat (setelah artefak tersedia)

1. Pasang APK ke HP target (adb atau salin manual; host Phase 1 tanpa adb, jadi langkah ini di
   perangkat yang terhubung ke mesin yang punya SDK).
2. Catat cold-start time (timestamp launch → layar utama).
3. `adb shell dumpsys meminfo <applicationId>` pada idle, setelah buka proyek, dan setelah impor satu suara.
4. Reproduksi USTX minimal: New project → 1 note → isi lirik → Save (`.ustx`) → tutup paksa →
   buka kembali; periksa `.autosave.ustx`; catat crash/restart (logcat filter `AndroidRuntime|worldline|OpenUtau`).
5. Jangan menguji rendering DiffSinger/Vogen pada spike awal; cukup jalur buka/simpandata.

### 4.5 Audit lisensi dan native

- [ ] Tutup tabel paket di `docs/research/raw/om-metadata.json`; bangun closure transitif dengan
      `dotnet list package --include-transitive` dan audit lisensi (terutama Vapolia.Svg,
      Microsoft.ML.OnnxRuntime, NumSharp, SDL3-CS, Jint, NAudio, NetMQ).
- [ ] Untuk `worldline`: verifikasi `native/worldline/LICENSE.worldline.txt` (MIT, © 2014 StAkira),
      `upstream-revision.txt` = `08222cb7c48c4ab47faa34a6efc34e2c00898a1e`, dan hash `.so` hasil
      build. Jangan menyalin 4 binary `master` (6.5/4.0/5.4/6.2 MB) sebelum toolchain-nya terbukti.
- [ ] Catat lisensi model ONNX (Crepe/Vogen) secara terpisah dari lisensi kode.

## 5. Aturan integrasi (mengikat)

1. Solusi .NET (MAUI/Avalonia, csproj, DLL, `.so`) **tidak** dijadikan dependency modul `:app`
   Kotlin dan tidak di-build oleh Gradle.
2. Komunikasi antar-aplikasi hanya lewat berkas: `.ustx`, `.autosave.ustx`, dan folder export audio.
3. Sisi DAWN V3 mengadopsi **spesifikasi format USTX** (struktur proyek, note, phoneme, ekspresi)
   sebagai referensi; penyalinan kode Core menunggu keputusan lisensi (MIT) dan audit transitive.
4. Setiap kesimpulan feksibel menunggu angka dari §1; tanpa run/perangkat, status tetap `blocked/evaluated`.

## 6. Blocker eksplisit (build/launch di DAWN V3 saat ini)

| Blocker | Detail | Dampak |
|---|---|---|
| Tanpa .NET SDK | `global.json` mengunci 11.0.100; tidak ada SDK di host | Tidak ada `dotnet build/publish` lokal |
| Tanpa workload Android/MAUI/Avalonia | `dotnet workload install android` wajib di CI | Restore Android gagal tanpa workload |
| Tanpa Android SDK/NDK | platform-37.0, build-tools 37.0.0, NDK 30.0.16248370 | Package APK dan native build gagal |
| Tanpa adb/perangkat terhubung | Tidak ada launch/logcat/heap measurement | Ukuran runtime tidak dapat diverifikasi |
| Native toolchain V2 | Bazelisk 1.29.0 + Python 3.13 + NDK; `worldline`/`game` | Build tanpa langkah Bazel menghasilkan library native hilang (lihat issue #265 `DllNotFoundException`) |
| Kuota menit | Release AOT 20–40 menit + swap 6 GB; PR build campuran gagal 9/25 di jendela upstream | Spike manual, arm64 saja, utamakan Debug/build |
| Keystore upstream | Rahasia tidak boleh disalin; spike tanpa tanda tangan | Hanya APK debug/tidak ditandatangani |
| Stabilitas | Issue crash/impor/playback terbuka; README memperingatkan memori | Tidak ada klaim produksi; ukur sebelum ADR |

## 7. Kriteria henti (kill criteria)

- Build V2 arm64 gagal berulang setelah toolchain sesuai README upstream → catat sebagai blocked,
  tidak dieksalasi ke reuse kode.
- Heap atau frekuensi crash melampaui batas yang ditetapkan blueprint perangkat target pada
  reproduksi minimal → tetap pada opsi referensi format, bukan aplikasi terpisah.
- Audit lisensi menemukan paket penghambat (copyleft kuat tanpa kompatibilitas, atau native
  berlisensi tidak jelas) → hentikan reuse, pertahankan referensi format.

## 8. Rujukan eksekusi (pihak ketiga)

- Canary hijau terbaru: run `47354743286` (push `dev`, success, 2026-12-04T14:30:53Z)
  https://github.com/vocoder712/OpenUtauMobile/actions/runs/47354743286
- Full-platform dispatch: run `47147077502` (success, 2026-12-03T16:08:45Z, tag v2.0.10)
  https://github.com/vocoder712/OpenUtauMobile/actions/runs/47147077502
- PR Build hijau terbaru: run `47528304581` (2026-12-05T14:02:56Z)
  https://github.com/vocoder712/OpenUtauMobile/actions/runs/47528304581
- Metadata lengkap: `docs/research/raw/om-metadata.json`
