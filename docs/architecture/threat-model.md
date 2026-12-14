# Model ancaman singkat — secret, build agent, dan aset (Phase 0)

Rujukan blueprint F Phase 0.7 dan I (aturan AI agent). Dokumen ini hidup; diperbarui tiap penambahan
dependency atau workflow.

## Aset yang dilindungi

| Aset | Nilai | Penyimpanan yang diizinkan |
|---|---|---|
| GitHub PAT / token | Akses akun, repo, PR | GitHub Secrets / env sesi; **bukan** repo, log, commit, chat, APK |
| `GEMINI_API_KEY` | Kuota/akun AI; biaya | Secrets `GEMINI_API_KEY`; workflow mem-bind ke env, tidak echo |
| Signing keystore + alias/password | Identitas rilis APK | Secrets (`ANDROID_KEYSTORE_BASE64`, dsb.); tidak dikomit; tidak di artifact log |
| File proyek pengguna (MIDI/lirik) | Pribadi | Storage privat aplikasi di HP; export via SAF eksplisi |
| Voicebank/sampel berizin | Lisensi distribusi | Unduhan sadar + manifest lisensi; bukan bundle diam-diam |

## Skenario ancaman dan mitigasi

1. **Token bocor lewat kode/commit/log**
   - Mitigasi: `.gitignore` menutup `local.properties`, build dir; audit pre-push pola `ghp_`,
     `BEGIN PRIVATE KEY`, `api_key=`; secret hanya di Secrets; rotasi token bila tersangkut.
2. **PR dari fork dieksekusi dengan secret**
   - Mitigasi: tidak memakai `pull_request_target` untuk menjalankan kode tak tepercaya;
     workflow PR hanya `contents: read`; job AI butuh secret hanya pada event issue/PR tepercaya
     dengan `permissions` minimal; tidak menjalankan perintah tak terverifikasi dari komentar fork.
3. **Prompt injection melalui issue/PR teks**
   - Mitigasi: agent baca `GEMINI.md`; aksi terbaca: tidak menghapus lisensi/atribusi, tidak menambah
     dependency tanpa URL+lisensi, tidak push ke `main`, tidak mengubah arsitektur terpilih diam-diam;
     hasil selalu berupa PR untuk review manusia.
4. **Workflow berlebihan / boros kuota gratis**
   - Mitigasi: concurrency `cancel-in-progress`; build berat (NDK/.NET) hanya `workflow_dispatch`;
     bukan tiap commit; tidak memicu panggilan AI pada setiap push.
5. **Keystore di artifact atau history**
   - Mitigasi: decode ke file sementara saat job, tidak diupload artifact; rilis memuat APK + checksums,
     bukan keystore; backup keystore oleh pemilik di luar repo.
6. **Aset berlisensi tidak jelas dibundel**
   - Mitigasi: `dependency-audit.yml` fail closed bila dependency/aset tanpa baris lisensi;
     SoundFont/model/voicebank punya registry sendiri; sampel tanpa lisensi = tidak dipakai.
7. **Audio/mic permission berlebihan**
   - Mitigasi: hanya deklarasi permission yang dipakai; `RECORD_AUDIO` ditambahkan pada fase rekaman
     dengan justifikasi, lalu diminta runtime.
8. **Aset proyek rusak saat cloud gagal**
   - Mitigasi: draft lokal aman; status offline ditampilkan jelas; cloud failure tidak menghapus proyek;
     simpan proyek sebagai JSON/MIDI di storage privat.
9. **Provenance artifact build (APK, checksum, run CI)**
   - Aset: APK debug artifact, SHA-256, nama workflow/run, commit SHA, runner.
   - Mitigasi: setiap APK yang dirujuk terdokumentasi dengan workflow name, run ID, artifact ID,
     commit SHA, ukuran byte, dan SHA-256 (lihat `docs/gates/phase-1-checklist.md`); artifact
     diunduh hanya dari Actions repo resmi; tidak menjalankan artifact dari fork tak tepercaya;
     debug APK tidak ditandatangani keystore produksi; keystore rilis tidak pernah masuk artifact.
10. **Keystore signing rilis (belum dipakai, desain aman)**
    - Aset: `ANDROID_KEYSTORE_BASE64`, `SIGNING_KEY_ALIAS`, password.
    - Mitigasi: hanya GitHub Secrets environment job release; decode ke file sementara (`$RUNNER_TEMP`)
      lalu dihapus; tidak di-upload artifact; tidak di-cache log; backup off-repo oleh pemilik;
      `android-release.yml` hanya jalan pada tag terproteksi, bukan push biasa.
11. **Agen AI (Gemini/action) bertindak atas issue/PR**
    - Mitigasi: workflow agent `workflow_dispatch`/issue_comment dengan secret `GEMINI_API_KEY`
      ter-gate; `permissions` terbatas; tidak ada `pull_request_target` untuk fork; agen tidak
      push ke `main`; hasil wajib PR untuk review manusia; tidak menghapus lisensi/atribusi
      atau menambah dependency tanpa URL+lisensi.

## Tabel aset & lokasi aman (diperbarui)

| Aset | Lokasi diizinkan | Lokasi dilarang |
|---|---|---|
| PAT / token akun | Env sesi / GitHub Secrets pengguna | Repo, commit, issue, log, APK, `dist/`, file teks |
| `GEMINI_API_KEY` | GitHub Secrets job ter-gate | Source code, workflow YAML, chat, artifact |
| Keystore rilis + password | GitHub Secrets (job release); backup offline pemilik | Repo, history git, artifact upload |
| APK debug + checksum | Artifact Actions (run resmi); `dist/` lokal gitignored | Tidak di-commit ke git |
| Model bobot / voicebank / SoundFont | Unduhan sadar + registry lisensi; cache lokal per-aset | Bundle diam-diam ke APK/repo |

## Prinsip

- Permission terendah yang cukup; pin action ke SHA yang ditinjau; audit log terbaca;
  tidak ada klaim "gratis tanpa batas"; kegagalan build dilaparkan dengan kutipan log, bukan disembunyikan.
