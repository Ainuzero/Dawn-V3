# Contributing ke DAWN V3

## Alur kerja

1. Fork (bila repo publik) atau buat branch fitur dari `main`.
2. Satu perubahan koheren per PR; gunakan conventional commits:
   `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `ci:`, `chore:`.
3. Tambah/perbarui unit test untuk perubahan logika; jalankan `gradle :app:testDebugUnitTest`.
4. Pastikan tidak ada secret (lihat `SECURITY.md`) dan file lisensi tetap ada.
5. Isi `PULL_REQUEST_TEMPLATE.md`; jangan self-merge tanpa review yang disyaratkan pemilik.

## Kebijakan branch dan proteksi `main`

- Branch default: `main` (hijau: `android-ci` hijau di setiap PR sebelum merge).
- Prefix branch yang dipakai sesi ini: `phase/0-1-completion`; pola umum:
  `feat/<ringkasan>`, `fix/<ringkasan>`, `docs/<ringkasan>`, `spike/<nama-upstream>`.
- Aturan yang berlaku (dokumentasi; lihat status enforcement di `docs/gates/phase-0-checklist.md`):
  1. Tidak push langsung ke `main` untuk perubahan kode/docs governance; semua lewat PR.
  2. **Dilarang force-push `main`**, penghapusan branch `main`, atau rewrite history.
  3. PR wajib hijau `android-ci` (unit test + assembleDebug) dan `dependency-audit` lulus
     sebelum di-merge; spike yang gagal diisolasi di workflow `workflow_dispatch`/`_spikes/`,
     tidak boleh mematahkan `android-ci`.
  4. Repo upstream tak terkait (`Ainuzero/DAWN-V1`) tidak boleh di-push, di-rewrite, di-merge,
     atau dihapus dari pekerjaan repo ini.
  5. Bila enforcement branch protection API gagal pada plan akun gratis, kebijakan ini tetap
     berlaku secara manual dan kegagalannya dicatat persis (error API) di gate checklist.
- Target device Infinix GT 30 Pro adalah pengguna yang mengunduh APK artifact; agent di cloud
  VM tidak menginstal APK dan tidak menandai uji perangkat lulus tanpa bukti pengguna.

## Standar teknis

- Kotlin + Jetpack Compose; paket di bawah `com.dawnv3.studio`; model murni Kotlin agar bisa diuji JVM.
- Data MIDI divalidasi `core/model/MidiValidator.kt` sebelum dipakai renderer/komposer.
- Dependsikan library baru hanya bila ada URL repo, versi/commit, lisensi SPDX, dan rationale.
- Aset visual bersifat netral: tidak memakai logo/ merek BandLab, FL Studio, Vocaloid, OpenUtau, dsb.
- Aset suara/SoundFont/model/voicebank tidak ditambahkan ke kode tanpa baris di registry lisensi.

## Dokumen yang diperbarui saat berubah

- Dependency/aset/model/voicebank → `DEPENDENCIES.md`, `ASSET_LICENSES.md`, `MODEL_LICENSES.md`, `VOICEBANK_LICENSES.md`.
- Keputusan arsitektur baru → file ADR baru di `docs/adr/`.
- Status gate dan hasil build → `docs/REPORT.md`.

## Penjujuran teknis

Jangan mengklaim fitur berfungsi tanpa build/test/demonstrasi yang dapat diulang. Laporkan kegagalan
build dengan kutipan log, bukan menyembunyikannya. Status dukungan bahasa/JP/EN/ID dan ketersediaan
voicebank ditulis apa adanya.
