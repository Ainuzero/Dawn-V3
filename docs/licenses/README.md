# docs/licenses — Indeks registry lisensi

Blueprint (bagian L) mewajibkan pemisahan registry: kode library, aset (SoundFont/sampel/
gambar/font), bobot model/vocoder, dan voicebank. Tidak ada satu berkas yang mencampur
lisensi kode dengan liseksi aset biner.

| Registry | Cakupan | Aturan fail-closed |
|---|---|---|
| [`../../THIRD_PARTY_NOTICES.md`](../../THIRD_PARTY_NOTICES.md) | Library/kode runtime + upstream dievaluasi; teks lisensi & atribusi | Setiap coordinate di `app/build.gradle.kts` wajib tercatat (`scripts/dependency-audit.sh`) |
| [`../../DEPENDENCIES.md`](../../DEPENDENCIES.md) | Inventory dependensi: versi/tag, commit SHA, tanggal commit, URL sumber, lisensi, tujuan, status | Repo eksternal wajib commit SHA terpinned, bukan tag mengambang |
| [`../../ASSET_LICENSES.md`](../../ASSET_LICENSES.md) | SoundFont, sampel audio, gambar, ikon, font | Aset tanpa bukti lisensi = tidak di-bundle; checksum + provenance wajib |
| [`../../MODEL_LICENSES.md`](../../MODEL_LICENSES.md) | Bobot model, vocoder, tokenizer, embedding, dataset | Kode Apache/MIT tidak membuat bobot bebas; CC-BY-NC tidak di-bundle |
| [`../../VOICEBANK_LICENSES.md`](../../VOICEBANK_LICENSES.md) | Penanyi, bahasa, izin rekam/latih/distribusi/output | Registry kosong sampai ada bukti izin tertulis; tidak ada klaim dukungan suara |
| [`../research/license-matrix.md`](../research/license-matrix.md) | Matriks SPDX keputusan pakai/spike/tolak untuk semua kandidat riset | Verifikasi file LICENSE pada commit terpinned, bukan badge README |

## Prosedur audit

1. Tambah dependency/aset/model/voicebank hanya lewat PR yang memperbarui registry terkait.
2. `dependency-audit.yml` (dispatch + jadwal Senin) menjalankan `scripts/dependency-audit.sh`;
   gagal (`exit 1`) bila registry kosong atau coordinate tak tercatat.
3. Biner native (mis. `.so`, `.sf2`, bobot) menyimpan provenance: URL unduh, SHA-256,
   tanggal verifikasi, auditor.
4. Secret/token/keystore tidak pernah masuk registry, log, atau artifact (lihat
   [`../architecture/threat-model.md`](../architecture/threat-model.md)).

Status verifikasi terakhir tercatat di [`../gates/phase-0-checklist.md`](../gates/phase-0-checklist.md).
