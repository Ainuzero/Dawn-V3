# Spike — OpenUtauMobile (vocoder712/OpenUtauMobile) terisolasi

> Status gate Phase 1: **riset + metadata selesai; build APK belum dieksekusi.**
> Host DAWN V3 tidak punya .NET SDK, workload MAUI/Avalonia, Android SDK/NDK, maupun adb.
> Bukti yang ada berasal dari **CI pihak ketiga upstream** dan artefak rilis publik — bukan build
> DAWN V3, dan bukan sertifikasi stabilitas aplikasi.

## Tujuan

1. Menilai OpenUtau Mobile sebagai kandidat **vocal editor terpisah** yang berinteraksi dengan DAWN V3
   lewat format berkas (USTX), tanpa menggabungkan solusi .NET ke shell Kotlin/Compose.
2. Memetakan branch `master` (V1 .NET 9 MAUI legacy) vs `dev` (V2 Avalonia 12 / .NET 10–11) secara
   ber-SHA, termasuk toolchain build native `worldline`.
3. Menyiapkan rencana spike yang dapat dijalankan di CI dengan kuota minimal, dengan ukuran yang
   dapat diukur (menit build, ukuran APK, heap, sinyal crash, round-trip USTX).

## Bukan tujuan (non-goals)

- Memindahkan UI/logic C#/.NET ke dalam modul `:app` Kotlin.
- Mengklaim aplikasi ini stabil atau siap produksi; README resmi memperingatkan ketidakstabilan dan
  masalah memori (lihat `docs/research/02-openutau-mobile-inspection.md` §6.6).
- Menggunakan ulang binary `libworldline.so` pra-built di `master` sebelum audit provenance.
- Memakai secret keystore upstream; spike debug tidak perlu tanda tangan release.

## Aturan isolasi

- Seluruh catatan spike berada di bawah `_spikes/openutau-mobile/` dan `docs/research/`.
- Tidak ada salinan solusi .NET yang ditambahkan ke `app/`; tidak ada proyek .NET dalam Gradle build.
- Repo upstream tidak di-push dari sesi ini; bila spike dijalankan, gunakan fork/branch terpisah dan
  `workflow_dispatch` manual.
- Bukti pihak ketiga diberi label jelas; angka tanpa run/artefak tidak ditulis sebagai hasil sendiri.

## Peta bukti

| Butir | Lokasi |
|---|---|
| Inspeksi utama + recheck pass 2 | `docs/research/02-openutau-mobile-inspection.md` (§6) |
| Metadata mesin (repo, branch, tag, rilis, run, paket, issue, binary) | `docs/research/raw/om-metadata.json` |
| Rencana langkah eksak + metrik | `_spikes/openutau-mobile/spike-plan.md` |
| Workflow metadata-only (tanpa SDK) | `.github/workflows/spike-openutau-mobile.yml` |
| Kelayakan build Phase 1 (status host) | `docs/research/build-feasibility-report.md` §1, §2.3 |

## Poin pin referensi (2026-12-14)

- `master` V1: `11a8cf62bbaec7c8317a228121318be2a0c3d73d` (2026-12-04T14:49:41Z), Apache-2.0.
- `dev` V2: `1d354f06115cbcee1bab36d6c446213481965ab4` (2026-12-04T14:30:49Z), Apache-2.0.
- Desktop referensi `openutau/OpenUtau`: `5177f468ae50e19205981de7fd11a84cbb718eec` (MIT, 2026-12-13).

## Opsi integrasi yang dievaluasi

1. **Aplikasi terpisah + pertukaran berkas USTX** (disarankan untuk dicoba lebih dulu): DAWN V3
   menulis/membuka `.ustx` lewat share file atau direktori bersama; tidak ada jembatan kode.
2. **Referensi format dan arsitektur saja**: mempelajari model note/phoneme/kurva dari `OpenUtau.Core`
   tanpa menyalin kode mentah; lisensi MIT untuk Core (lihat `THIRD_PARTY_NOTICES.md` upstream).
3. **Reuse komponen terbatas**: ditunda sampai audit lisensi transitif dan provenance native selesai.

## Blocker yang harus disadari sebelum menjalankan spike

- Tidak ada .NET SDK / workload / Android SDK / NDK / adb di host sesi ini; build hanya mungkin di CI.
- V2 butuh NDK 30.0.16248370 + Bazelisk 1.29.0 + Python 3.13 untuk native `worldline`/`game`.
- Release AOT berat (20–40 menit pada FAQ upstream, swap 6 GB); APK rilis V1 ~99–250 MB.
- Stabilitas perangkat belum terbukti: issue crash/impor USTX/playback masih terbuka.
