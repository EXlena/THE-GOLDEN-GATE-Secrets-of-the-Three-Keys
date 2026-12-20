# CLAUDE.md - THE GOLDEN GATE (status terkini)

Proyek pribadi (bukan tugas kampus lagi). Game 2D top-down Java Swing + MySQL + Maven. Komunikasi dengan pemilik: Bahasa Indonesia.

## Status
Game SUDAH SELESAI dibangun penuh sesuai rancangan revisi: seluruh kode, aset (digenerate skrip di `tools/`), peta, cutscene slide, 3 minigame, Hydra 3 fase, profil, papan skor, simpan/muat.

## Keputusan final
- Respawn di pintu masuk dungeon. Nyawa habis sebelum gerbang: reset level, XP, item, kunci, peta, skor, timer. Kalah Hydra pada nyawa 0: game over, skor tidak tercatat.
- Tidak ada auto-save; simpan hanya manual dari menu jeda.
- Hydra diseimbangkan: 800/700/500 HP per fase (disesuaikan kesulitan).
- Penyimpanan: MySQL, otomatis cadangan CSV lokal bila MySQL tidak tersambung.

## Perubahan terbaru (v1.1)
- Karakter baru: William (rambut hitam, armor perak-biru, pedang) dan Lilith; sprite 28x28 dari `tools/heroes.py`, dengan frame light attack (3) dan heavy attack (4).
- Arah hadap dari WASD; mouse hanya klik. Peta 100x70 berisi ruangan 9x9 dengan pintu lebar. Penglihatan hanya sekitar pemain (ambient gelap penuh).
- Crafting di menu Tab (bahan drop musuh), potion Super, UI pixel-art bersih (biru tua + cyan).
- 50 tes JUnit.

## Belum terverifikasi (jujur)
- `mvn` belum pernah dijalankan oleh pembuat (Maven Central diblokir di lingkungan pembuatan); kode dikompilasi dengan javac. Jalankan `mvn clean package` dulu.
- SQL MySQL belum diuji pada server asli. Tes JUnit dijalankan dengan shim, bukan Jupiter asli.
- Audio dan input mouse/keyboard nyata belum diuji di layar sungguhan.

## Berkas
`README.md` (cara pakai), `docs/` (aset, diagram, handoff lama), `tools/` (generator aset), `src/test/java` (50 tes).
`docs/handoff/` berisi CLAUDE.md dan prompt awal yang sebagian sudah usang; pakai berkas ini sebagai acuan.
