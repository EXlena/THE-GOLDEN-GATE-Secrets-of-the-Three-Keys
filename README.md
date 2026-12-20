# THE GOLDEN GATE

Game dungeon 2D top-down pixel-art (labirin + puzzle + dungeon crawler) dengan cahaya dinamis. Java 17+, Swing/Java2D, MySQL (JDBC), Maven.

## Menjalankan

**NetBeans / IDE:** buka folder ini sebagai *Maven Project*, lalu Run (kelas utama `com.goldengate.Main`).

**Maven:** `mvn clean package` lalu `java -jar target/the-golden-gate-1.0.0.jar` (JAR memuat driver MySQL lewat shade).

**Tanpa Maven:** `the-golden-gate.jar` (sudah jadi, tanpa driver MySQL, memakai penyimpanan lokal) dijalankan dengan `run.sh` atau `run.bat`.

## Database

Salin `db.properties.example` ke `db.properties`, isi host/user/password MySQL. Database dan tabel dibuat otomatis (lihat `db/schema.sql`). Jika MySQL tidak tersambung, game otomatis memakai penyimpanan lokal CSV di folder `saves/data` dan menampilkan statusnya di layar profil.

## Kontrol

WASD gerak (karakter menghadap arah jalan, bukan kursor), Shift lari, klik kiri light attack/interaksi, klik kanan heavy attack (25 stamina), tahan Space parry, E interaksi, 2/3 pakai potion, Tab menu (Profil, Tas, Crafting), Esc jeda. Mouse hanya untuk menyerang, interaksi, dan menu.

## Aturan penting

- 3 nyawa. Mati sebelum gerbang terbuka mengurangi 1 nyawa dan kamu respawn di pintu masuk dungeon. Nyawa habis: level, XP, item, kunci, peta, skor, dan timer di-reset.
- Gerbang terbuka: nyawa pulih ke 3. Kalah dari Hydra dengan nyawa 0 = game over, skor tidak tercatat.
- Tidak ada auto-save. Simpan hanya lewat menu jeda (Simpan Permainan).
- Skor tercatat di papan skor hanya untuk permainan yang tamat (skor turun, waktu naik).

## Crafting

Musuh menjatuhkan bahan: Taring (Orc, 70%), Lendir (Crank, 70%), Kristal (Lurker, 100%). Di tab Crafting: 3 Taring = Health, 3 Lendir = Stamina, 3 Kristal = Damage, 2 Taring + 2 Kristal = Super Health (+100 HP), 2 Lendir + 2 Kristal = Super Damage (+30 selama 10 dtk). Resep ada di `logic/Crafting.java`.

## Penglihatan

Dungeon gelap total; hanya area sekitar William dan obor dinding terdekat yang terlihat (`GameConfig.TORCH_RADIUS`).

## Struktur

`config, exception, model, logic, dao, controller, view` di `com.goldengate`. Diagram: `docs/CLASS_DIAGRAM.md`. Aset: `docs/ASSETS.md`. Tes JUnit 5: `src/test/java` (`mvn test`).
