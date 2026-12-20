# THE GOLDEN GATE

Game dungeon 2D top-down pixel-art: labirin, puzzle, dan dungeon crawler dengan penglihatan terbatas di sekitar pemain. Dibuat dengan Java, Swing/Java2D (tanpa game engine), MySQL lewat JDBC, dan Maven.

> Seorang ksatria bernama William harus menembus dungeon, mengumpulkan tiga kunci dengan menyelesaikan puzzle para altar, membuka Golden Gate, lalu mengalahkan Hydra untuk menyelamatkan Lilith.

## Daftar isi

1. [Kebutuhan](#kebutuhan)
2. [Menjalankan game](#menjalankan-game)
3. [Database](#database)
4. [Kontrol](#kontrol)
5. [Cara bermain](#cara-bermain)
6. [Aturan penting](#aturan-penting)
7. [Musuh dan Hydra](#musuh-dan-hydra)
8. [Crafting](#crafting)
9. [Tingkat kesulitan dan skor](#tingkat-kesulitan-dan-skor)
10. [Simpan dan papan skor](#simpan-dan-papan-skor)
11. [Struktur proyek](#struktur-proyek)
12. [Membuat ulang aset](#membuat-ulang-aset)
13. [Tes](#tes)
14. [Pengaturan yang bisa diubah](#pengaturan-yang-bisa-diubah)
15. [Masalah umum](#masalah-umum)

## Kebutuhan

- JDK 17 atau lebih baru
- Maven 3.9+ (sudah termasuk di NetBeans)
- MySQL 8 (opsional; tanpa MySQL game memakai penyimpanan lokal)
- Python 3 dengan Pillow dan numpy (hanya bila ingin membuat ulang aset)

## Menjalankan game

**NetBeans (disarankan)**
1. File > Open Project, pilih folder ini (yang berisi `pom.xml`).
2. Klik kanan proyek, Clean and Build, lalu Run. Kelas utama: `com.goldengate.Main`.
3. Pertama kali dibuka NetBeans mengunduh dependensi Maven, jadi perlu internet.

**Maven (terminal)**
```
mvn clean package
java -jar target/the-golden-gate-1.0.0.jar
```
JAR hasil build sudah memuat driver MySQL (maven-shade-plugin).

**Tanpa Maven**
Jalankan `run.bat` (Windows) atau `./run.sh` (Linux/macOS). Skrip ini memakai `the-golden-gate.jar` yang sudah jadi. JAR itu tidak membawa driver MySQL, jadi data disimpan secara lokal.

## Database

1. Salin `db.properties.example` menjadi `db.properties`.
2. Isi host, port, nama database, user, dan password MySQL:
   ```
   db.host=localhost
   db.port=3306
   db.name=goldengate
   db.user=root
   db.password=
   ```
3. Jalankan game. Database dan tabel `players` serta `score_records` dibuat otomatis (lihat `db/schema.sql`).

Bila MySQL tidak tersambung atau driver tidak ada, game otomatis memakai penyimpanan lokal CSV di folder `saves/data`. Statusnya tampil di layar profil.

## Kontrol

| Input | Fungsi |
|---|---|
| W A S D | Bergerak. William menghadap arah jalan, bukan arah kursor |
| Shift | Lari (memakai stamina) |
| Klik kiri | Light attack (30 damage) dan interaksi |
| Klik kanan | Heavy attack (60 damage, 25 stamina, ada cooldown) |
| Tahan Space | Parry, maksimal 1 detik, lalu cooldown 1,5 detik |
| E | Interaksi (altar, peti, gerbang) |
| 1 / 2 / 3 | Hotbar: 1 pedang, 2 dan 3 potion |
| Tab | Menu karakter: Profil, Tas, Crafting |
| Esc | Jeda dan pengaturan |

Mouse hanya dipakai untuk menyerang, interaksi, dan menu. Arah serangan selalu ke arah hadap William.

## Cara bermain

1. Jelajahi dungeon yang gelap. Hanya area sekitar William dan obor dinding terdekat yang terlihat.
2. Kalahkan monster untuk mendapat XP, skor, dan bahan crafting. Buka peti untuk mendapat potion.
3. Capai tiga altar dan selesaikan puzzle masing-masing untuk mendapat kunci:
   - **Socrates:** sliding puzzle 4x4 (urutkan angka 1 sampai 16)
   - **Plato:** puzzle laser dan cermin 8x8
   - **Pythagoras:** hubungkan kabel dengan warna yang sama (5 warna)
4. Dengan tiga kunci, buka Golden Gate di ruang depan boss.
5. Kalahkan Hydra dalam tiga fase. Satu kepala terpotong di setiap fase.
6. Selamatkan Lilith dan lihat cutscene penutup.

Level naik lewat tab Profil. Health, Stamina, dan Damage masing-masing bisa dinaikkan dari Lv 1 sampai Lv 5 dengan XP (biaya 50, 75, 113, 169).

## Aturan penting

- Kamu punya 3 nyawa.
- Mati sebelum gerbang terbuka: nyawa berkurang 1 dan kamu respawn di pintu masuk dungeon.
- Nyawa habis: level, XP, item, kunci, peta, skor, dan timer di-reset.
- Saat gerbang terbuka: nyawa pulih menjadi 3.
- Mati dari Hydra: kamu respawn di pintu masuk, HP fase Hydra yang sedang berjalan pulih, kepala yang sudah terpotong tetap terpotong, dan skor di-reset. Bila nyawa sudah 0, game over, save dihapus, dan skor tidak tercatat.
- Tidak ada auto-save. Simpan hanya lewat menu jeda (Simpan Permainan).

## Musuh dan Hydra

| Musuh | HP | Damage | Perilaku |
|---|---|---|---|
| Orc | 105 | 10 | Mengejar dan menyerang langsung |
| Crank | 105 | 15 | Hit-and-run: menyerang lalu mundur |
| Lurker | 200 | 20 | Tersembunyi sampai pemain dekat (3 petak) |

Semua musuh menyerang dengan jeda 2 detik. HP dan damage dikalikan sesuai tingkat kesulitan.

**Hydra** (tiga fase, 2 detik kebal antar fase):

| Fase | HP | Damage |
|---|---|---|
| Prime | 800 | 30 / 20 / 20 |
| Rage | 700 | 40 / 30 / 30 |
| Weak | 500 | 25 / 15 / 15 |

Tiap 3 detik Hydra memilih serangan acak. Setiap serangan menampilkan area peringatan dan banner "AWAS!":
- **Cone:** serangan fisik berbentuk kipas (peringatan 0,8 detik)
- **Beam:** Napas Api Biru (1,2 detik)
- **Ring:** Hentakan Tanah, radius 5 petak (1,0 detik)

Parry dapat menahan semua serangan, termasuk serangan Hydra.

## Crafting

Monster menjatuhkan bahan: Taring (Orc, 70%), Lendir (Crank, 70%), dan Kristal (Lurker, 100%). Bahan dipakai di tab Crafting pada menu Tab.

| Hasil | Bahan | Efek |
|---|---|---|
| Health Potion | 3 Taring | +50 HP seketika |
| Stamina Potion | 3 Lendir | +35 stamina seketika |
| Damage Potion | 3 Kristal | +15 damage selama 7 detik |
| Super Health | 2 Taring + 2 Kristal | +100 HP seketika |
| Super Damage | 2 Lendir + 2 Kristal | +30 damage selama 10 detik |

Peti berisi 1 sampai 2 potion biasa. Potion Super hanya bisa dibuat lewat crafting. Tas punya 9 slot dengan tumpukan maksimal 5. Bila tas penuh, crafting ditolak dan bahan tidak berkurang. Resep ada di `logic/Crafting.java`.

## Tingkat kesulitan dan skor

| | Rookie | Adventurer | Veteran |
|---|---|---|---|
| HP dan damage musuh | x0,75 | x1,0 | x1,25 |
| Peluang spawn | 60% | 80% | 100% |
| Pengali skor | x0,75 | x1,0 | x1,5 |

Skor dasar: Orc 100, Crank 150, Lurker 300, kepala Hydra 500, kunci 500. Bonus kemenangan 2000 ditambah (3600 dikurangi detik bermain, minimal 0). Semua dikalikan pengali kesulitan.

## Simpan dan papan skor

- Simpan manual dari menu jeda. Setiap pemain punya satu file `.properties` di folder `saves/` yang dilindungi checksum CRC32. File yang rusak ditolak dengan pesan yang jelas.
- Profil pemain (buat, ubah nama, hapus) disimpan di MySQL, atau CSV lokal bila MySQL tidak tersedia.
- Papan skor hanya mencatat permainan yang tamat, diurutkan menurut skor (tertinggi dulu) lalu waktu (tercepat dulu), dan bisa diekspor ke CSV.

## Struktur proyek

```
the-golden-gate/
  pom.xml
  db/schema.sql
  db.properties.example
  run.sh, run.bat
  tools/                      generator aset (Python)
  docs/                       ASSETS.md, CLASS_DIAGRAM.md
  src/main/java/com/goldengate/
    config/      GameConfig (semua konstanta keseimbangan)
    exception/   GameException dan turunannya
    model/       entitas, pemain, musuh, Hydra, inventori, peta
    logic/       GameWorld, skor, crafting, puzzle, simpan/muat
    dao/         akses MySQL dan penyimpanan lokal
    controller/  AppController, GameLoop
    view/        renderer, HUD, menu, layar cutscene dan minigame
  src/main/resources/
    assets/      gambar (sprite, tile, ikon, cutscene)
    audio/       efek suara dan musik
    maps/        dungeon.map
  src/test/java/ tes JUnit 5
```

Prinsip desain: model tidak pernah memakai `Graphics2D`; game loop berjalan di thread sendiri dengan 60 update per detik; akses ke database lewat `SwingWorker` agar UI tidak macet. Diagram kelas ada di `docs/CLASS_DIAGRAM.md`.

## Membuat ulang aset

Semua aset dibuat lewat skrip di `tools/` (butuh Python 3, Pillow, numpy). Contoh:

```
python3 tools/make_assets.py src/main/resources/assets
python3 tools/make_scenes.py src/main/resources/assets
python3 tools/make_audio.py src/main/resources/audio
python3 tools/make_map.py src/main/resources/maps/dungeon.map
```

`tools/heroes.py` berisi sprite William dan Lilith. Untuk mengganti gambar secara manual, timpa file PNG dengan nama dan ukuran yang sama di `src/main/resources/assets/` lalu build ulang. Penjelasan lengkap ada di `docs/ASSETS.md`.

## Tes

```
mvn test
```

Ada 50 tes JUnit 5 yang mencakup kesulitan, skor, validasi nickname, inventori, crafting, monster, Hydra, puzzle, pemuatan peta, simpan/muat, penyimpanan lokal, dan papan skor.

## Pengaturan yang bisa diubah

Semua konstanta keseimbangan ada di `src/main/java/com/goldengate/config/GameConfig.java`, misalnya:

- `TORCH_RADIUS`: jarak pandang sekitar pemain (default 3,6 petak)
- `HYDRA_ATTACK_COOLDOWN`: jeda serangan Hydra (default 3 detik)
- biaya level, penambahan stat per level, durasi buff potion

Volume dan pengaturan lain tersedia di menu Pengaturan dalam game.

## Masalah umum

| Masalah | Solusi |
|---|---|
| NetBeans: "No main classes found" | Pakai `pom.xml` terbaru lalu Reload POM dan Clean and Build |
| Game tidak menyimpan ke MySQL | Periksa `db.properties` dan pastikan MySQL berjalan; game tetap bisa dimainkan dengan penyimpanan lokal |
| Layar terlalu gelap | Naikkan `TORCH_RADIUS` di `GameConfig.java` |
| Save lama gagal dimuat | Peta berubah pada v1.1; mulai permainan baru |
| Tidak ada suara | Periksa pengaturan volume di menu Pengaturan dan perangkat audio sistem |

## Status verifikasi

Kode sudah dikompilasi dan disimulasikan dengan bot sampai tamat di ketiga tingkat kesulitan. Hal yang belum diuji di lingkungan pembuatan: `mvn` (Maven Central tidak terjangkau), SQL pada server MySQL sungguhan, dan input serta audio di layar nyata.
