# Gate 0 Checklist — Phase 0 Governance & Repository

> Acuan: master prompt bagian F PHASE 0 (baris ~274–282) dan blueprint halaman 9 PHASE 0.
> Tanggal recheck: 2026-12-14 (WIB), branch `phase/0-1-completion`.
> Legenda: ✅ selesai/terbukti · 🟡 parsial/terdokumentasi · ⛔ blocked oleh kendala eksternal.

## A. Item checklist otomatis

| # | Item Phase 0 | Status | Bukti / lokasi |
|---|---|---|---|
| 0.1 | Repo publik | ✅ | https://github.com/Ainuzero/Dawn-V3 (public, default `main`, `has_issues=true`) |
| 0.2 | README untuk proyek baru | ✅ | `README.md` (peta fase, build, lisensi, backlog) |
| 0.3 | LICENSE untuk kode baru | ✅ | `LICENSE` MIT, `Copyright (c) 2026 DAWN V3 contributors` |
| 0.4 | SECURITY policy | ✅ | `SECURITY.md` (secret, permission workflow, keystore, pelaporan) |
| 0.5 | CONTRIBUTING | ✅ | `CONTRIBUTING.md` (alur PR, standar teknis, kebijakan branch) |
| 0.6 | CODE_OF_CONDUCT | ✅ | `CODE_OF_CONDUCT.md` |
| 0.7 | `docs/architecture` | ✅ | `docs/architecture/threat-model.md`, `decisions-log.md` |
| 0.8 | `docs/research` | ✅ | `01-uapmd-inspection.md`, `02-openutau-mobile-inspection.md`, `03-other-stack-matrix.md`, `compatibility-matrix.md`, `license-matrix.md`, `build-feasibility-report.md`, `raw/` |
| 0.9 | `docs/licenses` | ✅ (pass recheck) | `docs/licenses/README.md` indeks lima registry + aturan fail-closed |
| 0.10 | `docs/decisions` | ✅ (pass recheck) | `docs/decisions/README.md` indeks ADR; ADR asli tetap di `docs/adr/`; log kronologis `docs/architecture/decisions-log.md` dipertahankan |
| 0.11 | `THIRD_PARTY_NOTICES.md` | ✅ | Dependensi runtime Apache-2.0 + upstream evaluasi + aset tidak dibundel |
| 0.12 | `ASSET_LICENSES.md` | ✅ | SoundFont/gambar/font; fail-closed: tanpa bukti lisensi = jangan bundle |
| 0.13 | `MODEL_LICENSES.md` | ✅ | Bobot CC-BY-NC ditolak bundle; template provenance model |
| 0.14 | `VOICEBANK_LICENSES.md` | ✅ | Registry kosong sampai ada izin tertulis; status JP/EN/ID jujur |
| 0.15 | Dependency registry: branch/tag, commit SHA, tanggal commit, URL sumber, lisensi, tujuan | ✅ (pass recheck) | `DEPENDENCIES.md` bagian B (kolom Branch/tag, Commit SHA, Commit date, Source URL, License, Tujuan, Status); metadata mesin `docs/research/raw/*-metadata.json` |
| 0.16 | Threat model: API keys | ✅ | `docs/architecture/threat-model.md` aset token/GEMINI key + mitigasi bocor (skenario 1, 11) |
| 0.17 | Threat model: build secrets | ✅ | Keystore/signing (skenario 5, 10); workflow permission minimal |
| 0.18 | Threat model: AI agent | ✅ | Prompt injection, PR fork, action gating (skenario 2, 3, 11) |
| 0.19 | Threat model: keystore | ✅ | Skenario 5 + 10 (Secrets, `$RUNNER_TEMP`, tidak ke artifact; backup off-repo) |
| 0.20 | Threat model: provenance artifact build | ✅ (pass recheck) | Skenario 9 + tabel aset: workflow name, run ID, artifact ID, commit SHA, byte size, SHA-256 |
| 0.21 | GitHub milestone + label dengan acceptance criteria | ✅ | Milestone **#1** "Phase 0 — Governance & repository", https://github.com/Ainuzero/Dawn-V3/milestone/1; Milestone **#2** "Phase 1 — Foundation verification", https://github.com/Ainuzero/Dawn-V3/milestone/2; label: `phase-0`, `phase-1`, `research`, `spike`, `gate-blocker`, `evidence`, `dependencies` (+ label bawaan). Issue acceptance criteria dibuat terpisah (bagian C) |
| 0.22 | Issue/PR template | ✅ | `.github/ISSUE_TEMPLATE/bug_report.yml`, `feature_request.md`, `config.yml`; `.github/PULL_REQUEST_TEMPLATE.md` |
| 0.23 | Kebijakan branch terdokumentasi | ✅ | `CONTRIBUTING.md` bagian "Kebijakan branch dan proteksi `main`" |
| 0.24 | Kebijakan branch enforced (bila token/platform mendukung) | ✅ | Branch protection `main` aktif: required status check level job Actions `Test + compile debug` (workflow `android-ci`) + `audit` (workflow `dependency-audit`), strict; `allow_force_pushes=false`, `allow_deletions=false`; `enforce_admins=false` (free tier, dicatat jujur). Koreksi nama konteks dicatat setelah run PR: Actions melaporkan check name = nama job, bukan nama file workflow. |
| 0.25 | Dependency audit lulus | ✅ | Lokal: `scripts/dependency-audit.sh` PASS (13 coordinate tercatat, lima registry non-kosong). CI: dispatch `49214609716` / `49214911181` / `49215121675`; pada head final `d2ddf79` PR-triggered run **`49215479077`** success (`dependency-audit.yml`, job `audit`); workflow kini juga terpicu `pull_request` agar check wajib tampil di rollup PR. |
| 0.26 | Git state bersih | ✅ | Working tree bersih sebelum push PR; tidak ada secret ter-commit (scan token pattern); `dist/` dan build output di-gitignore |

## B. Bukti kunci Gate 0

- Repo: https://github.com/Ainuzero/Dawn-V3 · default `main` · public · push terakhir tercatat via API.
- Branch protection: `GET/ PUT /repos/Ainuzero/Dawn-V3/branches/main/protection` sukses (HTTP 200).
- PR #9: https://github.com/Ainuzero/Dawn-V3/pull/9 · merged `2026-12-14T04:55:07Z` ·
  merge commit `d370391925978876b34569f9036dfe898dff038f`; head final `d2ddf79`.
  Required checks pada head final: `android-ci` run **`49215479098`** success (job `Test + compile debug`);
  `dependency-audit` run **`49215479077`** success (job `audit`); `gemini-review` run `49215479047`
  success tanpa secret (gated no-op). Pasca-merge `android-ci` push run `49215617718` success di `main`.
- Workflow aktif: `android-ci`, `android-debug-apk`, `android-release` (gated keystore),
  `dependency-audit`, `gemini-dispatch`, `gemini-review`, `gemini-issue-task` (gated secret).
- Registry fail-closed: `scripts/dependency-audit.sh` mengembalikan `exit 1` bila coordinate
  build tak tercatat atau registry kosong; dijalankan ulang pada registry pass-2: `exit 0`.

## C. Issue acceptance criteria (milestone #1)

Daftar issue dibuat lewat REST API; nomor URL dicatat di `docs/REPORT.md` saat PR dibuka.
Setiap issue memuat checklist acceptance, label, dan milestone sesuai blueprint:

- P0-a: registry dependency ber-SHA/tanggal/URL/lisensi/tujuan (0.15).
- P0-b: dokumen governance `docs/licenses` + `docs/decisions` + threat model provenance (0.09–0.10, 0.20).
- P0-c: kebijakan branch + audit hijau (0.23–0.25).

## D. Catatan jujur

- Tidak ada keystore, `GEMINI_API_KEY`, atau PAT yang dikomit; token hanya dipakai in-memory
  untuk API sesi ini dan **wajib dicabut/dirotasi** setelah selesai (lihat `docs/REPORT.md`).
- Enforcement `enforce_admins=false` pada plan gratis; kebijakan force-push/deletion tetap ditolak
  oleh proteksi untuk akun non-admin; pemilik tetap memegang kendali akhir merge.
- Bila di masa depan API menolak pembuatan milestone/label, error HTTP persis dicatat di sini
  dan digantikan backlog berkas (`docs/plan.md`); pada sesi ini semua write API berhasil.

**Verdict Gate 0: LULUH untuk item yang dapat diotomatiskan di cloud VM.** Sisa gate perangkat
fisik bukan lingkup Gate 0 (lihat Gate 1 blocker).
