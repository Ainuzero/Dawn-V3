# Matriks lisensi dan dependency

> Aturan utama (blueprint C/L): lisensi **kode** ≠ lisensi model, voicebank, dataset, SoundFont,
> sampel, font, atau plugin. Setiap aset diaudit terpisah sebelum dibundel.

## 1. Kode (library/repo)

| Komponen | SPDX | Kewajiban bila dipakai | Putusan |
|---|---|---|---|
| DAWN V3 kode baru | **MIT** (file `LICENSE`) | Pertahankan copyright notice | Dipakai |
| AndroidX / Compose / Material3 / Navigation / Lififecycle | Apache-2.0 | NOTICES, attribution di Credits screen | Dipakai di shell |
| kotlinx.serialization | Apache-2.0 | Notices | Dipakai (model JSON) |
| DataStore Preferences | Apache-2.0 | Notices | Dipakai (pengaturan) |
| JUnit | EPL-1.0 / BSD-3-Clause (dual) | Test scope; notice bila didistribusikan | Test saja |
| atsushieno/uapmd | MIT inti; modul opt-in Apache-2.0 | Keep LICENSE/NOTICE; catat modifikasi; audit transitif | **Spike terpisah**, belum di-bundle |
| atsushieno/aap-core / aap-ara | Periksa LICENSE tiap checkout (README menyebut SDK kompatibel MIT/Apache) | Audit sebelum dipublish ke build | Dependency spike UAPMD |
| vocoder712/OpenUtauMobile | Apache-2.0 | LICENSE.txt + NOTICE; tidak menyebut produk resmi OpenUtau | Spike terisolasi / format USTX |
| openutau/OpenUtau (desktop) | MIT (`LICENSE.txt`) | Notice; referensi arsitektur | Riset saja |
| openvpi/DiffSinger | Apache-2.0 kode | Notices; **model/voicebank terpisah** | Abstraksi render; tidak bundle bobot |
| google/oboe | Apache-2.0 | Notices | Opsional native |
| FluidSynth/fluidsynth | **LGPL-2.1** (`LICENSE`, terverifikasi; tag `v2.6.4`) | Relinkable library (dynamic), keep LGPL notice; hindari dependency GPL; jangan static-link ke app tertutup | Defer; proof-build dulu (Phase 4) |
| mackron/miniaudio | **Unlicense (public domain) ATAU MIT-0 (MIT No Attribution)** — file `LICENSE` terverifikasi; API GitHub `NOASSERTION`; bukan MIT standar | Pilih salah satu; keduanya tanpa kewajiban notice; simpan berkas LICENSE saat distribusi | Cadangan ringan |
| facebookresearch/audiocraft | Kode **MIT** (`LICENSE`); bobot **CC-BY-NC-4.0** (`LICENSE_weights`, lihat section 2) | Kode: notices bila dipakai; bobot: non-komersial | Tidak dipakai sebagai dependency; bobot tidak di-bundle |
| magenta/magenta | Apache-2.0 (`LICENSE`); **repo archived=true** (recheck 2026-12-14) | Tidak ada pembaruan; tidak dipakai dependency | Riset historis saja |
| mido/mido | MIT (`LICENSE`; folder `LICENSES/`); tag/PyPI `1.3.3` | Tooling Python terpisah | Opsional test backend |
| google-github-actions/run-gemini-cli | Apache-2.0 (`LICENSE`) | Pin SHA penuh; catalog actions; notices; secret `GEMINI_API_KEY` hanya di GitHub Secrets | Workflow ter-gate (Phase 2); pin lokal `07d4f8d2ee4a891b5e2541e0ea2c78536ed7147d` |

### 1a. Verifikasi file LICENSE aktual (recheck pass 2, 2026-12-14 via GitHub API + raw file)

| Repo | Berkas lisensi terlihat di commit dipin | API SPDX | Isi / keterangan | Putusan |
|---|---|---|---|---|
| openutau/OpenUtau | `LICENSE.txt` | MIT | Teks MIT standar | Riset referensi; notice bila dikutip |
| openvpi/DiffSinger | `LICENSE` | Apache-2.0 | Apache-2.0 standar; kode saja; model/voicebank terpisah | Tidak bundle bobot |
| google/oboe | `LICENSE` + `MODULE_LICENSE_APACHE2` | Apache-2.0 | Apache-2.0 standar | Opsional native |
| FluidSynth/fluidsynth | `LICENSE` | LGPL-2.1 | LGPL-2.1; kewajiban dynamic linking (lihat section D compatibility-matrix) | Defer proof-build |
| mackron/miniaudio | `LICENSE` | NOASSERTION | Dua alternatif: Unlicense / MIT No Attribution (MIT-0); README "public domain or MIT-0" | Cadangan; pilih satu lisensi saat dipakai |
| facebookresearch/audiocraft | `LICENSE` + `LICENSE_weights` | MIT (kode) | `LICENSE_weights` = CC-BY-NC 4.0 International (non-komersial) | Kode tidak dipakai; ⛔ bobot jangan bundle |
| magenta/magenta | `LICENSE` | Apache-2.0 | Apache-2.0; repo archived | Tidak dipakai |
| mido/mido | `LICENSE`, `LICENSES/` | MIT | MIT standar | Tooling Python |
| mrbumpy409/GeneralUser-GS | **tidak ada** di root (`GeneralUser-GS.sf2`, `README.md`, `demo MIDIs/`, `documentation/`, `support/`) | null | Tanpa izin tertulis; default all rights reserved | ⛔ Jangan bundle |
| Meowchestra/SoundFonts | `LICENSE` (prosa; tidak ada `COPYING` meski dirujuk) | NOASSERTION | Klaim MIT untuk teks MS Basic; aset sampel warisan FluidR3 (Frank Wen) + kontribusi pihak ketiga; `Sample_Sources.csv` 227 baris | ⛔ Audit provenance per-sampel sebelum bundle; default unduh in-app |
| google-github-actions/run-gemini-cli | `LICENSE` | Apache-2.0 | Apache-2.0 standar; TypeScript action | Pin SHA; workflow ter-gate |

## 2. Model, bobot, dataset, voicebank, sampel (BUKAN otomatis bebas)

| Aset | Status lisensi | Aturan DAWN V3 |
|---|---|---|
| Bobot AudioCraft/MusicGen (`LICENSE_weights`) | **CC-BY-NC-4.0** (non-komersial); berkas terverifikasi ada di root repo per 2026-12-14 (raw: "Attribution-NonCommercial 4.0 International"); `LICENSE` MIT untuk kode tidak mengubah lisensi bobot | ⛔ Tidak di-bundle ke APK; tidak dijadikan aset wajib; bila dipakai hanya via layanan eksternal dan patuh ketentuan non-komersial |
| Bobot/model DiffSinger | Berkas model/voicebank punya lisensi masing-masing; README DiffSinger: dilarang cloning suara tanpa izin | Registry `VOICEBANK_LICENSES.md`; butuh bukti izin tertulis rekaman, pelatihan, distribusi, output |
| Voicebank DiffSinger/UTAU/Vogen pihak ketiga | Bervariasi; banyak tidak jelas | Unduh sadar (ZIP), jangan bundle; tampilkan lisensi sebelum install |
| GeneralUser-GS SoundFont | **Tanpa LICENSE/COPYING** di root; contents API 2026-12-14 hanya: `GeneralUser-GS.sf2`, `README.md`, `demo MIDIs/`, `documentation/`, `support/`; API SPDX `null` | Default "all rights reserved"; ⛔ dilarang reuse/bundle; hanya rujukan format; butuh izin resmi tertulis sebelum pemakaian |
| MS Basic (Meowchestra/SoundFonts) | API `NOASSERTION`; `LICENSE` prosa klaim MIT "as described in COPYING" tetapi `COPYING` tidak ditemukan; sampel warisan FluidR3 (Frank Wen 2000-2002) + FluidR3Mono (Cowgill) + kredit Ethan Winer (2002) & Michael Schorsch (2016) tanpa syarat eksplisit; `Sample_Sources.csv` 227 baris; `samples/` ~1000 entri | ⛔ Jangan bundle sebelum audit provenance per-sampel (kredit, lisensi, checksum SHA-256); lebih baik download-in-app saat dipakai; klaim MIT pada teks repo tidak otomatis mencakup sampel pihak ketiga |
| Font, ikon, screenshot upstream | Aset dapat melanggar merek | Jangan saling merek/logo OpenUtau/FL/BandLab; pakai ikon Compose/vektor netral |

## 3. Tabel dependency aktif shell (akan diperbarui `DEPENDENCIES.md` saat build CI pertama)

| Dependency | Versi | Lisensi | Tujuan | Sumber |
|---|---|---|---|---|
| androidx.core:core-ktx | 1.13.1 | Apache-2.0 | Runtime Kotlin | Google Maven |
| androidx.activity:activity-compose | 1.9.0 | Apache-2.0 | Entry Compose | Google Maven |
| compose-bom | 2024.06.00 | Apache-2.0 | UI toolkit | Google Maven |
| material3 | (BOM) | Apache-2.0 | Material You | Google Maven |
| navigation-compose | 2.7.7 | Apache-2.0 | Navigasi layar | Google Maven |
| lifecycle-viewmodel-compose | 2.8.2 | Apache-2.0 | ViewModel | Google Maven |
| kotlinx-serialization-json | 1.6.3 | Apache-2.0 | Proyek/MusicPlan JSON | Maven Central |
| datastore-preferences | 1.1.1 | Apache-2.0 | Pengaturan/offline flag | Google Maven |
| junit | 4.13.2 | EPL-1.0/BSD | Unit test | Maven Central |

## 4. Prosedur audit saat menambah dependency/asset (wajib)

1. Catat repo URL, versi/tag/commit SHA, lisensi SPDX, tujuan, platform (`DEPENDENCIES.md` / aset registry).
2. Verifikasi file LICENSE di commit yang dipin; bukan hanya badge README.
3. Untuk binary native/voicebank/SoundFont: simpan provenance (download URL, checksum SHA-256, tanggal).
4. Fail closed: workflow audit gagal bila aset terdaftar tanpa baris lisensi (`dependency-audit.yml`).
5. Tidak ada token/keystore di git; secret hanya di GitHub Secrets (lihat `SECURITY.md`).
