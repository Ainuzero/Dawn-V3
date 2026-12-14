# ADR-0001 — Fondasi UI shell: Kotlin/Compose greenfield; UAPMD & OpenUtau Mobile sebagai spike terpisah

- Status: **Provisional** (build shell terbukti hijau; keputusan engine final menunggu run spike kita + uji perangkat)
- Tanggal: 2026-12-14 (pass 1); diperbarui 2026-12-14 pass 2 dengan bukti recheck
- Pemutus: tim DAWN V3 (autopilot), berdasarkan `docs/research/`

## Konteks

Blueprint mengunci pilihan berdasarkan bukti: build success, runtime, audio, MIDI, save/load,
memori, lisensi, durasi build, ukuran APK, kenyamanan sentuh. Saat inspeksi:

- UAPMD Android memerlukan NDK 29, CMake 4.1 C++23, CPM, dan publish `aap-core` + `aap-ara` ke
  mavenLocal; workflow hanya opt-in (`docs/research/01-uapmd-inspection.md`).
- OpenUtau Mobile adalah .NET MAUI, README sendiri menyatakan tidak stabil dan bermasalah memori;
  V2 rewrite aktif di branch `dev` (`docs/research/02-openutau-mobile-inspection.md`).
- Host tidak memiliki SDK/Gradle; belum ada satu pun APK terbukti di sesi ini.

## Keputusan

1. Shell aplikasi DAWN V3 dibangun **greenfield Kotlin + Jetpack Compose**, satu modul `:app`,
   data MIDI-first, offline-first untuk inti DAW.
2. UAPMD dievaluasi sebagai **spike engine terisolasi** (fork/spike repo atau workflow terpisah);
   tidak menggabungkan kode native-nya ke shell sebelum build/runtime terbukti.
3. OpenUtau Mobile dievaluasi sebagai **kandidat vocal editor terpisah / sumber format USTX**;
   tidak mencampur solusi MAUI ke kode Kotlin.
4. Keputusan final engine ditunda sampai ada metrik build dan uji perangkat (feasibility report §4).

## Konsekuensi positif

- Iterasi UI cepat, ukuran APK kecil, dependency Apache/MIT ringan; cocok free CI.
- Model data milik sendiri (project manifest, MIDI note, Music Plan) tidak terkunci ke framework satu vendor.

## Konsekuensi negatif / trade-off

- Fitur engine matang UAPMD (plugin host, offline renderer) tidak langsung ada; dibangun/terintegrasi bertahap.
- Butuh disiplin ADR saat spike membuktikan UAPMD unggul: migrasi dapat dilakukan via adapter, bukan rewrite besar.

## Bukti yang akan mengubah keputusan

- Spike UAPMD hijau di free CI + uji playback/save-load di GT 30 Pro dengan biaya menit wajar →
  naik prioritas sebagai engine di balik Compose UI (ADR baru).
- OpenUtau Mobile `dev` stabil di uji memori/USTX → opsi aplikasi vokal terpisah dengan protokol USTX.

## Bukti pass 2 — recheck 2026-12-14 (gate Phase 1)

> Sumber: `docs/research/01-uapmd-inspection.md` §7, `02-openutau-mobile-inspection.md` §6,
> `03-other-stack-matrix.md` recheck, `docs/research/raw/*-metadata.json`. Bukti CI upstream
> ditandai **pihak ketiga**; bukan build DAWN V3.

| Metrik blueprint (bagian 2) | Shell Compose DAWN V3 | UAPMD (`main` @ `0e89a09d…`; tag 0.7.0 @ `9f708d33…`) | OpenUtau Mobile (master @ `11a8cf62…`; dev @ `1d354f06…`) |
|---|---|---|---|
| Build success | ✅ `android-ci` runs `49207630419`, `49208104643` success; `android-debug-apk` `49207836641` success | 🟡 Pihak ketiga: workflow `build android` 24 run (21 sukses); sukses terbaru `45523451708` (~28,8 mnt); belum ada run spike kita | 🟡 Pihak ketiga: `main.yml` canary dev sukses `47354743286`; full build `47147077502`; PR Build 16 sukses/9 gagal; belum ada run spike kita |
| Artefak APK terukur | ✅ Artifact `16714344652`, 16.212.505 byte; SHA-256 `c03e0b10…fbac6` | 🟡 Release maintainer 0.7.0: `app-debug.apk` 77.803.542 B, AAB 48.743.354 B (bukan artefak kita) | 🟡 Rilis V1 universal 1.1.7 = 250.085.470 B; arm64 189.868.483 B; V2 tanpa release asset; berat untuk free tier |
| Lisensi kode | Apache-2.0/MIT ringan; audit lokal PASS | MIT inti; modul opt-in Apache-2.0; native transitif (SDL3/Oboe/CPM) belum diaudit | Apache-2.0 repo; NuGet utama MIT/Apache terverifikasi; ONNX/Vapolia/NumSharp dsb. perlu audit; closure transitif belum diaudit |
| Beban toolchain build | Ringan: JDK 17 + Gradle 8.9, tanpa NDK | Berat: AGP 9.4.1, SDK 37, NDK 29.0.14206865, CMake 4.1.2 C++23, CPM, sibling publish mavenLocal | Berat: .NET 11 (dev) / MAUI 9 (master), NDK 30.0.16248370, Bazelisk+Python native, swap 6 GB; release AOT 20–40 mnt |
| Runtime stabilitas | ⛔ Belum diuji device | ⛔ Belum diuji device kita; klaim fitur dari README upstream | ⛔ README master: "very unstable … memory management issues … save often"; 12 issue crash/impor/save terbuka (#265, #278, #215, #237, #435, …) |
| MIDI/DAW core | Model + SMF writer + 5 unit test hijau; playback menunggu engine | Klaim SMF import, `.uapmdz` save/load, offline WAV render (belum diverifikasi untuk kita) | Fokus vocal USTX; bukan sequencer multitrack umum |
| Kecocokan UI touch | Native Compose touch-first | UI upstream SDL/ImGui/SurfaceView campuran | master MAUI/XAML; dev Avalonia; bukan komponen UI Kotlin |
| Jalur integrasi ADR | Fondasi utama | Kandidat engine di balik abstraksi renderer (ADR-0002), setelah spike hijau + audit lisensi | Aplikasi terpisah / tukar file USTX / referensi format; tidak digabung ke shell |

### Implikasi keputusan pada pass 2

1. **Fondasi tetap shell Kotlin/Compose**: satu-satunya bukti build milik kita yang hijau,
   APK kecil, lisensi ringan, dan cocok free CI.
2. **UAPMD dipertahankan sebagai kandidat engine**, bukan fondasi UI; syarat naik: spike
   `assembleDebug` kita hijau, metrik menit/APK terukur, audit lisensi transitif, dan uji
   playback/save-load di device.
3. **OpenUtau Mobile diturunkan ke referensi format USTX + kandidat aplikasi terpisah**;
   bukti pass 2 memperkuat keputusan: framework berubah antar branch (MAUI → Avalonia),
   APK V1 berat, issue stabilitas terbuka, dan binary `.so` master belum berlisensi provenan.
4. Keputusan engine final tetap **Provisional** sampai bukti runtime perangkat tersedia;
   ADR ini tidak memutuskan preferensi, melainkan mengurutkan bukti.
