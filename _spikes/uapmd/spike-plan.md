# Spike plan — reproduksi debug APK UAPMD (isolated, Phase 1)

> Rencana, belum dieksekusi. Aturan isolasi: `README.md` folder ini. Target: `assembleDebug`
> pada commit terpin, tanpa modifikasi fungsional upstream, dengan metrik terukur.
> Sumber langkah: `docs/research/raw/uapmd-android.yml` + `uapmd-android_app_build.gradle.kts`
> + `uapmd-android_.gitmodules` + `uapmd-android_README.md`.

## 0. Status terbukti vs blocked

| Pertanyaan | Status |
|---|---|
| Alur build Android upstream terdokumentasi lengkap | PROVEN (dokumen + run pihak ketiga) |
| `assembleDebug` hijau di runner upstream | PROVEN sebagai pihak ketiga (run 45523451708, dll.) |
| `assembleDebug` hijau untuk fork/spike DAWN | BLOCKED — belum dijalankan |
| APK terukur (path, ukuran, durasi, menit runner) untuk spike | BLOCKED — menunggu run |
| Runtime di HP target (launch, SMF, save/load) | BLOCKED |
| Audit lisensi transitif native | BLOCKED |

## 1. Ref yang dipin (pin penuh, bukan tag mengambang)

| Repo | Kandidat SHA pin | Catatan |
|---|---|---|
| atsushieno/uapmd | `0e89a09df20fa440b277e2f70495c889941402c8` (HEAD `main`, 2026-12-14T04:17:26Z) | Alternatif aman: tag `0.7.0` @ `9f708d3300b4a6f8109eee0fadccf286db8b7a45` yang punya run hijau pihak ketiga 45523451708 |
| atsushieno/aap-core | `cfd220babd200e59a938829ef7536c0a3bef788a` (tag `v0.12.2`) atau HEAD `8f87d406e5bd1b551617bb23220143c8577d3f6a` | Catalog `androidaudioplugin = "0.12.2"`; workflow mempublish ref terpilih ke mavenLocal |
| atsushieno/aap-ara | `c91a22bb77eb12c755e653fee3976bc12ccbd6a0` (tag `v0.1.2`) atau HEAD `8bc7bb10185ac04431e38ec7f683a01ad918091a` | Hanya wajib bila `UAPMD_ENABLE_ARA=ON`; boleh dilewati pada percobaan awal |

Catat SHA aktual yang dipakai di laporan hasil; jangan hanya menulis `main`/`v0.12.2`.

## 2. Langkah reproduksi eksak (urut mengikuti `android.yml`)

Runner: `ubuntu-24.04`.

1. **Checkout uapmd** pada SHA pin dengan `actions/checkout` submodule `recursive`
   (mengisi `external/uapmd` core dan `external/aap-core` menurut `android/.gitmodules`).
2. **Checkout aap-core** ke `android/external/aap-core` pada ref pin, submodules recursive.
3. **Checkout aap-ara** ke `android/external/aap-ara` pada ref pin, submodules recursive;
   README Android juga menyebut `git submodule update --init --recursive` di dalamnya.
4. **Toolchain**: JDK 17 Temurin (`actions/setup-java@v4`); Android SDK platform 37 +
   build-tools (tools 36.1); **NDK `29.0.14206865`**; **CMake `4.1.2`** + Ninja.
   `compileSdk=targetSdk=37`, `minSdk=31`; ABI `arm64-v8a`, `x86_64`.
5. **Cache**: Gradle (`~/.gradle/caches`, wrapper); CPM (`~/.cache/CPM/uapmd`),
   env `CPM_SOURCE_CACHE=/home/runner/.cache/CPM/uapmd`.
6. **Publish aap-core**: `cd android/external/aap-core && ./gradlew --no-daemon publishToMavenLocal`.
7. **Publish aap-ara** (bila ARA ON): `cd android/external/aap-ara && ./gradlew --no-daemon :androidaudioplugin-ara:publishToMavenLocal`.
8. **Build debug**: `cd android && ./gradlew --no-daemon assembleDebug`
   (spike awal **tidak** menjalankan `bundleRelease`; signing dilewati karena debug APK
   tidak butuh keystore).
9. Kumpulkan artifact + log; bila gagal, unggah `build/reports`, `build/outputs`,
   `app/.cxx` menurut pola langkah failure upstream.

## 3. Flag CMake yang boleh dimatikan untuk percobaan awal

Upstream `build.gradle.kts` menyalakan semua flag di bawah. Untuk spike pertama yang
tujuan **mengukur build debug ringan**, flag fitur native berat boleh dimatikan lewat
override argumen CMake spike (setiap perubahan dicatat di laporan, bukan disamarkan):

| Flag upstream | Fungsi | Opsi spike awal |
|---|---|---|
| `UAPMD_ENABLE_BASIC_PITCH=ON` | transkripsi nada (model ONNX, Apache-2.0) | OFF |
| `UAPMD_ENABLE_DEMUCS_CPP=ON` | stem separation (eigen MPL) | OFF |
| `UAPMD_ENABLE_LIBROSA_CPP=ON` | analisis librosa.cpp (eigen MPL) | OFF |
| `UAPMD_ENABLE_DRUM_SCRIPT=ON` | klasifikasi drum (Apache-2.0) | OFF |
| `UAPMD_ENABLE_JSFX=ON` | plugin format EEL/JSFX (ysfx Apache-2.0) | OFF |
| `UAPMD_ENABLE_MIR=ON` | bundle fitur MIR | OFF bersama turunannya |
| `UAPMD_ENABLE_ARA=ON` | ARA via aap-ara (Apache-2.0) | OFF pada spike awal; bila OFF, langkah publish aap-ara dilewati |

Flag yang tetap dipertahankan untuk inti sequencer: konfigurasi dasar C++23
(`-std=c++23 -fexceptions`, `ANDROID_STL=c++_shared`), `AAP_DIR` menunjuk aap-core,
`MIDICCI_SKIP_TOOLS=ON`, `CMAKE_BUILD_TYPE=Release`. Mematikan flag bisa berdampak pada
sumber yang direferensikan Gradle/CMake; setiap error konfigurasi dicatat sebagai hasil
spike, bukan ditambal diam-diam.

## 4. Output yang diukur (wajib dicatat per run)

1. **Path APK**: `android/app/build/outputs/apk/debug/*.apk` (daftar file, ada/split per ABI).
2. **Ukuran byte**: `stat -c %s` / `ls -l` untuk setiap APK; bandingkan dengan ekspektasi
   kasar upstream (release 0.7.0 `app-debug.apk` = 77.803.542 B, pihak ketiga).
3. **Durasi build** per langkah: checkout, publish aap-core, publish aap-ara (jika jalan),
   konfigurasi CMake, `assembleDebug`; total wall job. Pembanding upstream run hijau:
   publish aap-core ~559 s; publish aap-ara ~75 s; `assembleDebug bundleRelease` ~1.021 s;
   job total ~1.728 s (45523451708, pihak ketiga).
4. **Konsumsi menit runner**: durasi Linux × 1 (atau faktor billing runner apa pun yang
   dipakai); catat apakah repo privat/republik dan sisa kuota free tier.
5. **Versi tercetak**: AGP, Gradle wrapper, compileSdk/NDK/CMake; SHA ketiga repo;
   daftar flag CMake yang aktif/nonaktif.
6. **Bukti lulus perangkat** (tahap lanjutan setelah APK ada): launch tanpa crash di
   Infinix GT 30 Pro; import file SMF contoh; save lalu reload proyek; (opsional) render
   WAV offline; logcat ringkas.

## 5. Kriteria keputusan (masukan ADR, bukan keputusan otomatis)

- **A. Lanjut integrasi engine**: `assembleDebug` hijau pada SHA pin; APK terukur;
  durasi wajar (perbandingan kasar: setidaknya tidak jauh melebihi ~35 menit Linux/run);
  launch + SMF + save/load lulus; audit lisensi transitif tidak memunculkan blocker
  (mis. copyleft yang tidak kompatibel dibundel).
- **B. Tunda beralasan**: build hijau tetapi berat/kuota tidak masuk akal, atau ada
  blocker lisensi/runtime; catat metrik dan kembalikan ke shell greenfield.
- **C. Tinggalkan jalur ini**: build gagal tersistemik (toolchain tak terjangkau,
  kegagalan dependen jaringan/sibling) atau runtime tidak memadai; simpan arsip log.

## 6. Non-goals (tidak dikerjakan di spike ini)

- Tidak mengubah kode fungsional `atsushieno/uapmd` (sumber `source/`, `android/app/src/`).
- Tidak mem-port UI SDL/ImGui/SurfaceView ke Compose; tidak memasukkan modul ke `app/`.
- Tidak menandatangani release bundle; tidak mengelola keystore.
- Tidak membundel bobot model (basic-pitch/demucs/BSRoformer); flag terkait OFF saat awal.
- Tidak menyimpulkan kecocokan produk dari screenshot README; hanya bukti run/perangkat.

## 7. Blocker yang diketahui sebelum run

1. **Host VM tidak ber-toolchain**: tanpa Android SDK, NDK, CMake, Gradle, adb
   (lihat `docs/research/build-feasibility-report.md` bagian 1); eksekusi butuh CI runner.
2. **NDK `29.0.14206865` + CMake `4.1.2`**: versi baru; runner harus menyediakan versi
   persis (AGP 9.4.1 `libs.versions.toml` juga sangat baru; pastikan wrapper Gradle dan
   SDK tools 36.1 kompatibel; SDK 37 harus diterima lisensi SDK).
3. **CPM**: sumber dependency CMake diunduh saat configure; tanpa cache CPM run pertama
   lambat dan rentan gagal jaringan.
4. **Sibling repo tidak di Maven Central**: `aap-core` dan `aap-ara` wajib checkout +
   `publishToMavenLocal`; kegagalan salah satu menghentikan build; submodule recursive
   keduanya ikut di-clone.
5. **Kuota free minutes**: run hijau upstream ~29 menit Linux; bila repo privat
   (free tier umum 2.000 menit/bulan), hitung jumlah run eksplorasi sebelum dispatch;
   repo publik tidak ditagih menit tetapi tetap kena batas waktu job dan kuota artefak.
6. **Lisensi transitif belum diaudit**: CPM/native (eigen MPL, SDL3 AAR, Oboe, fmt,
   libremidi, dll.) harus diperiksa sebelum APK dibagikan; modul Apache-2.0 opt-in butuh
   NOTICE bila diaktifkan.
7. **Secret signing tidak ada di spike**: `bundleRelease` dijalankan pada tahap berikutnya
   setelah kebijakan keystore ditetapkan (lihat `SECURITY.md`).
8. **Belum ada pengukuran konfigurasi flag-OFF**: durasi/ukuran setelah mematikan fitur
   berat adalah data baru; jangan diklaim dari data upstream.
