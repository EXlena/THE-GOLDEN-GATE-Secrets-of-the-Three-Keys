# Aset

Semua aset dibuat lewat skrip Python di `tools/` (Pillow + numpy), jadi bisa dibuat ulang dan diubah:

| Skrip | Hasil |
|---|---|
| `heroes.py` | sprite William (jalan, light attack, heavy attack) dan Lilith, dipakai make_assets dan make_scenes |
| `make_assets.py <folder>` | sprite, tile, altar, peti, kristal, Hydra, ikon (`src/main/resources/assets`) |
| `make_scenes.py <folder>` | 12 gambar cutscene 320x180 |
| `make_audio.py <folder>` | efek suara WAV dan 3 musik (`src/main/resources/audio`) |
| `make_map.py` | `src/main/resources/maps/dungeon.map` (49x40, seed 2026) |
| `gen_laser.py` | tata letak puzzle laser yang dijamin bisa diselesaikan |

Semua aset dibuat khusus untuk proyek ini, tanpa sumber luar. Legenda peta: `# dinding, . lantai, , lantai boss, P mulai, G gerbang, S/L/W altar Socrates/Plato/Pythagoras, C peti, M spawn, T obor, B boss, X kristal`.
