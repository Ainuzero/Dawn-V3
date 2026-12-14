# docs/decisions — Indeks keputusan arsitektur (ADR)

Arsitektur Decision Record disimpan di [`../adr/`](../adr/); berkas ini adalah indeks
yang diminta blueprint struktur `docs/decisions`. Log keputusan kronologis juga ada di
[`../architecture/decisions-log.md`](../architecture/decisions-log.md) dan tetap dijaga.

| ADR | Judul | Status | Ringkasan keputusan |
|---|---|---|---|
| [0001](../adr/ADR-0001-foundation-shell-and-spikes.md) | Fondasi UI shell Kotlin/Compose; UAPMD & OpenUtau Mobile spike terpisah | Provisional (bukti Phase 1 diperbarui) | Greenfield Compose untuk shell; dua kandidat upstream dievaluasi terisolasi sebelum integrasi |
| [0002](../adr/ADR-0002-audio-backend-deferred.md) | Audio backend MVP ditunda; native menyusul berbasis bukti | Provisional | Data/MIDI dulu; satu abstraksi renderer; Oboe/FluidSynth belum masuk build MVP |
| [0003](../adr/ADR-0003-ai-music-plan-pipeline.md) | MusicPlan JSON → compiler MIDI deterministik; LLM adapter opsional | Accepted (MVP generator) | Generator lokal offline sebagai fallback; LLM hanya mengubah struktur, bukan mentah event |
| [0004](../adr/ADR-0004-vocal-data-and-render-boundary.md) | Data vocal + render async; voicebank berlisensi wajib terdaftar | Provisional | Model `VocalNote` disiapkan; render asinkron; tidak ada bundle voicebank tanpa izin |
| [0005](../adr/ADR-0005-governance-and-secrets.md) | MIT code, secret di GitHub Secrets, CI permission minimal | Accepted | Conventional commits; branch+PR; secret hanya Secrets; action permission minimal |

## Aturan penulisan ADR

1. ADR baru bernomor lanjut (`ADR-0006-...md`), ditambah ke tabel ini dan decisions-log.
2. Keputusan yang berubah karena bukti baru: tandai lama `Superseded oleh ADR-xxxx`,
   jangan hapus berkas lama.
3. Keputusan wajib berbasis bukti (run CI, ukuran APK, lisensi terverifikasi, uji perangkat),
   bukan preferensi (blueprint bagian 2, ADR wajib).
4. Status: `Provisional` (menunggu bukti), `Accepted`, `Superseded`, `Rejected`.
