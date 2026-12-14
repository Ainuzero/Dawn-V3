# Gate 1 Checklist — Foundation Verification (Build Feasibility Spikes)

> Acuan: master prompt F PHASE 1 (baris ~284–295) dan blueprint halaman 9 PHASE 1.
> Tanggal recheck: 2026-12-14 (WIB), branch `phase/0-1-completion`.
> Legenda: ✅ terbukti · 🟡 terdokumentasi/parsial · ⛔ blocked (device/toolchain/kuota).
> Prinsip: CI build success = **bukti build**, bukan bukti launch/audio. Jangan menandai Gate 1
> hijau penuh sebelum uji perangkat.

## A. Bukti build fondasi yang sudah ada (shell Kotlin/Compose DAWN V3)

| Item | Status | Bukti |
|---|---|---|
| `android-ci` hijau: `testDebugUnitTest` + `assembleDebug` | ✅ | Run `49207630419` success (push `16da106`); run `49208104643` success (push `badfdf8`) — https://github.com/Ainuzero/Dawn-V3/actions/runs/49207630419 ; PR #9: `f18103a` `49214576930`, `1f8ca0f` `49214909932`, head final `b938056` run `49215109141` (success, `pull_request`) |
| Debug APK artifact dari `android-debug-apk` | ✅ | Run `49207836641` success; artifact `dawn-v3-debug-apk-build1` ID `16714344652`; ukuran `16,212,505` byte (~15.5 MiB); https://github.com/Ainuzero/Dawn-V3/actions/runs/49207836641 |
| Checksum APK | ✅ | SHA-256 `c03e0b101d1cad68dfbd0e3529ce37feb8f30ead1e834bec9ffc14abe07fbac6` (`dist/Dawn-V3-debug.apk.sha256.txt`; artifact zip di Actions) |
| Unit test JVM (validator, SMF writer, compiler, repository, generator) | ✅ | Dieksekusi `testDebugUnitTest` pada run CI hijau; lokasi `app/src/test/java/com/dawnv3/studio/**` |
| Launch di Infinix GT 30 Pro | ⛔ | Device tidak terhubung ke VM; tidak ada adb/log artefak. Blocked hardware/user. |
| Audio playback / synth | ⛔ | Belum ada backend audio (ADR-0002); tidak ada sinyal pengukuran di host. |
| MIDI import/playback device test | ⛔ | Data model + SMF writer + test ada; playback butuh engine dan device. |
| Project save/load di device | ⛔ | `ProjectRepository` + unit test ada; uih file nyata di HP belum. |
| Render/ekspor WAV | ⛔ | Belum ada renderer (ADR-0002); tidak ada sampel WAV terbukti. |

## B. Item riset/spike Phase 1

| # | Item blueprint | Status | Bukti / lokasi |
|---|---|---|---|
| 1.1 | Pin & inspeksi commit/tag eksak `atsushieno/uapmd` | ✅ (inspeksi) | HEAD `main` `0e89a09df20fa440b277e2f70495c889941402c8` (2026-12-14T04:17:26Z); tag `0.7.0` @ `9f708d3300b4a6f8109eee0fadccf286db8b7a45`; `docs/research/01-uapmd-inspection.md` §7; `docs/research/raw/uapmd-metadata.json` |
| 1.2 | Baca workflow build Android resmi + dependency | ✅ | `docs/research/raw/uapmd-android.yml`, `uapmd-android_app_build.gradle.kts`, `libs.versions.toml`, `.gitmodules`; prerequisites: JDK 17, AGP 9.4.1, SDK 36.1/compileSdk 37, NDK `29.0.14206865`, CMake 4.1.2 C++23, CPM, submodule + sibling `aap-core`@v0.12.2 / `aap-ara`@v0.1.2 publishToMavenLocal; 7 flag CMake ON |
| 1.3 | Bukti spike terisolasi (CI dispatch-only atau `_spikes/`) | ✅ struktur + 🟡 eksekusi | `_spikes/uapmd/README.md`, `spike-plan.md`; `.github/workflows/spike-uapmd.yml` (`workflow_dispatch` saja, job `metadata-check` hijau tanpa SDK/NDK); tidak ada kode upstream masuk `app/` |
| 1.4 | Apakah debug APK UAPMD bisa dibangun tanpa modifikasi fungsional | 🟡 | Pihak ketiga: workflow `build android` 24 run (21 sukses/3 gagal); sukses terbaru `45523451708` di tag 0.7.0 (~28,8 mnt; publish aap-core ~559 dtk, aap-ara ~75 dtk, assemble+release ~17 mnt) — https://github.com/atsushieno/uapmd/actions/runs/45523451708. Reproduksi di runner kita ⛔ belum dijalankan: toolchain NDK/CMake/CPM berat, sibling publish, kuota free minutes; keputusan: spike terisolasi, jangan merge (ADR-0001) |
| 2.1 | Pin & inspeksi `vocoder712/OpenUtauMobile` (master + dev) | ✅ (inspeksi) | master `11a8cf62bbaec7c8317a228121318be2a0c3d73d` (2026-12-04T14:49:41Z); dev `1d354f06115cbcee1bab36d6c446213481965ab4` (2026-12-04T14:30:49Z); tag v2.0.10 `4488c34898ce610f26cb37108731282f3b3aaf5a`; `docs/research/02-openutau-mobile-inspection.md` §6; `docs/research/raw/om-metadata.json` |
| 2.2 | Status README branch/release; V2 rewrite | ✅ | master = V1 legacy .NET 9 MAUI (min API 21); dev = V2 Avalonia 12.2/.NET 10–11 (net11.0-android37.0, min API 24); dev ahead 306 / behind 12; tag v2.0.5–v2.0.10 tanpa GitHub Release asset (canary nightly); README master memperingatkan tidak stabil/memori; README dev: developer preview |
| 2.3 | Feasibility .NET/MAUI/Android | 🟡 | master: `net9.0-android`; dev: `net11.0-android37.0` + workload `android`; canary pihak ketiga hijau (`47354743286`, `47147077502`); release AOT 20–40 mnt + swap 6 GB; APK V1 universal 250.085.470 B (arm64 189.868.483 B); build kita ⛔ tanpa .NET SDK/NDK/Bazel di host |
| 2.4 | Lisensi + beban transitive | 🟡 | Repo Apache-2.0; worldline dev MIT (sumber C++ di `native/worldline`); NuGet terverifikasi MIT/Apache (Maui.Controls, CommunityToolkit.Maui, ReactiveUI, SkiaSharp, SharpCompress, Serilog, Avalonia.Android); **perlu audit**: Vapolia.Svg, ONNX Runtime 1.16/1.29, NumSharp, SDL3-CS, Jint, NeoLua; closure transitif menunggu `dotnet restore`; 4 `libworldline.so` master prebuilt tanpa resep = BLOCKED-audit |
| 2.5 | Catatan memory/crash/autosave/USTX | 🟡 | 12 issue terpilih di `02-…` §6.6: #265 DllNotFoundException worldline, #278/#215 impor USTX gagal, #237 IndexOutOfRange, #435 no sound/cursor, #253 save tidak berfungsi, #318 recent-list reset; README: `.autosave.ustx` recovery; heap/crash/USTX round-trip di device ⛔ belum terukur |
| 2.6 | Bukti spike terpisah (tidak merge kode) | ✅ struktur + 🟡 eksekusi | `_spikes/openutau-mobile/README.md`, `spike-plan.md`; `.github/workflows/spike-openutau-mobile.yml` dispatch-only metadata-check; tidak ada kode .NET masuk shell Kotlin; opsi integrasi: aplikasi terpisah / berkas USTX / referensi format |
| 3.1 | Re-check kandidat stack blueprint dengan SHA/lisensi/kendala build terkini | ✅ | `docs/research/03-other-stack-matrix.md` recheck pass 2 (11 repo); `compatibility-matrix.md` §D; `license-matrix.md` §1a; `docs/research/raw/stack-metadata.json`; koreksi: miniaudio Unlicense/MIT-0; magenta archived=true; FluidSynth v2.6.4 (NDK 27.3.13750724+vcpkg); audiocraft bobot CC-BY-NC-4.0 dikonfirmasi; GeneralUser-GS tanpa LICENSE; MS Basic NOASSERTION |
| 3.2 | Matriks kompatibilitas & lisensi jujur (termasuk CC-BY-NC, SoundFont tanpa lisensi, archived) | ✅ | `compatibility-matrix.md` §D (FluidSynth LGPL/NDK); `license-matrix.md` §2 (audiocraft weights CC-BY-NC-4.0; GeneralUser-GS tanpa LICENSE = jangan bundle; MS Basic audit per sampel) |
| 4.1 | Ukuran APK, memory, crash, USTX, durasi build bila ada bukti CI | 🟡 | Shell: artifact 16.212.505 byte (~15,5 MiB), run `49207836641`. UAPMD pihak ketiga: debug APK 77.803.542 B (release 0.7.0), durasi ~28,8 mnt run `45523451708`. OM pihak ketiga: APK V1 99–250 MB; canary dev tanpa asset release. Memory/crash: ⛔ tanpa device. USTX round-trip: ⛔ belum ada. Durasi spike kita: ⛔ belum diukur |
| 5.1 | ADR membandingkan UAPMD engine vs OpenUtau Mobile component vs UI Compose baru, berbasis bukti | ✅ diperbarui | `docs/adr/ADR-0001` bagian "Bukti pass 2" (tabel 8 metrik blueprint + keputusan berbasis bukti); keputusan: shell Compose fondasi, UAPMD kandidat engine terisolasi, OM referensi format/aplikasi terpisah; status Provisional menunggu run spike kita + device |
| 6.1 | Minimal satu fondasi DAW build terbukti | ✅ | Shell build CI hijau + debug APK artifact + checksum (bagian A) |
| 6.2 | Launch/UI/audio/MIDI/save-load/WAV di device | ⛔ | Blocked: Infinix GT 30 Pro tidak terhubung; tidak ada adb/log; lihat issue label `gate-blocker` |

## C. Blocker eksplisit (tidak diklaim lulus)

1. **Hardware**: tidak ada device Android di VM; tidak bisa `adb install`, launch, rekam crash,
   ukur memory, atau uji audio/MIDI/save-load/WAV. Butuh pengguna mengunduh artifact dan
   melaporkan log/tanpa secret (alur `docs/release/install-guide.md`).
2. **Toolchain spike UAPMD**: NDK 29 + CMake 4.1.2 + CPM + dua sibling repo; belum dieksekusi
   di runner kita; kuota free minutes dicermati sebelum build berat.
3. **Toolchain spike OpenUtau Mobile**: .NET 9/10 MAUI workload + AOT release berat + swap;
   `.so` prebuilt belum terbukti provenance lisensinya.
4. **Aset**: bobot CC-BY-NC, SoundFont tanpa LICENSE, voicebank tak berizin → tetap tidak dibundel.
5. **Secret release**: keystore belum dibuat pemilik; `android-release.yml` aman berhenti tanpa secret.

## D. Verdict Gate 1

- **Build evidence**: LULUH untuk shell Compose (CI test+assemble hijau, APK artifact + checksum).
- **Research/spike evidence**: LULUH untuk inspeksi ter-SHA, matriks lisensi/kompatibilitas,
  dan rencana spike terisolasi; build reproduksi UAPMD/OpenUtau Mobile di runner kita belum dijalankan.
- **Runtime evidence**: BLOCKED di device fisik.
- **Gate 1 secara penuh (launch + audio + MIDI + save-load + WAV)**: BELUM HIJAU; status
  `build-green / runtime-blocked`. Lanjut Phase 2 hanya dengan catatan blocker ini terbuka.

## E. Langkah kecil berikutnya (issue backlog menuju Phase 2/3)

1. User unduh artifact run terakhir → install di GT 30 Pro → smoke test Home/Piano Roll/Credits;
   laporkan crash via `bug_report.yml`.
2. Dispatch `spike-uapmd.yml` pada window kuota; ukur durasi, ukuran APK, konsumsi menit; bila
   hijau, masukkan metrik ke ADR-0001.
3. Dispatch `spike-openutau-mobile.yml` (dev SHA) untuk metadata; jadwalkan build `.NET debug`
   terpisah dengan anggaran menit.
4. Piano roll interaksi sentuh, undo/redo, ekspor SMF ke storage (Phase 3).
5. Pilih abstraksi renderer sebelum backend audio (ADR-0002 trigger).
