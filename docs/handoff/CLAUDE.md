# CLAUDE.md — THE GOLDEN GATE (Game 2D Java)

> Dokumen serah-terima konteks untuk melanjutkan proyek ini di akun Claude lain.
> Terakhir diperbarui: 12 Desember 2026 (akhir fase DESAIN, belum ada kode).

---

## 0. INSTRUKSI UNTUK CLAUDE BERIKUTNYA (BACA DULU)

1. **Baca seluruh file ini sebelum menjawab atau mengubah apa pun.**
2. Baca juga `Rancangan.pdf` (LORE & KONSEP GAME THE GOLDEN GATE, versi revisi pengguna). PDF itu adalah **sumber kebenaran utama** untuk lore, kontrol, dan sistem game. Bila ada bagian PDF yang bertentangan dengan file ini, **bagian "REVISI TAMBAHAN YANG DISARANKAN" di halaman 7-8 PDF dan keputusan pengguna terbaru menang**, kecuali dinyatakan lain di Bagian 4.
3. Baca `PROMPT_PEMBANGUNAN_GAME.md` untuk cara kerja bertahap (fase harian + commit).
4. Jangan menulis ulang seluruh game sekaligus. Kerjakan **satu fase per balasan**, pastikan bisa dikompilasi dan dijalankan, lalu beri pesan commit.
5. Jangan mengarang keputusan baru untuk hal yang tercatat "BELUM DIKETAHUI" (Bagian 4D). Tanyakan, atau pakai default yang tertulis dan beri tahu pengguna.
6. Setiap selesai satu fase atau ada keputusan penting, **perbarui Bagian 10 (Progres) dan Bagian 4** lalu tampilkan versi terbarunya agar pengguna bisa menyimpannya.
7. Bahasa: **Bahasa Indonesia**. Komentar kode dan JavaDoc boleh Indonesia atau Inggris, konsisten satu pilihan (default: nama kelas/method Inggris, komentar Indonesia).

---

## 1. RINGKASAN PROYEK

- **Nama game:** THE GOLDEN GATE
- **Genre:** labirin + puzzle + dungeon crawler, 2D pixel art, **top-down POV**, **dynamic light** (gelap, hanya area sekitar obor yang terlihat).
- **Tujuan pemain:** menjelajahi dungeon berbentuk labirin, mencari pintu THE GOLDEN GATE, mengumpulkan 3 kunci (Socrates, Plato, Pythagoras) lewat 3 minigame, membuka pintu, mengalahkan boss **Hydra** (3 fase), lalu menyelamatkan istri.
- **Bentuk:** aplikasi desktop Java dengan Swing + Java2D, tanpa game engine.
- **Status konteks:** awalnya proyek mandiri mata kuliah PBO II (Polmed). Sekarang pengguna menyatakan **ini proyek mandiri pribadinya, bukan lagi proyek kampus**. Aturan kampus (rubrik, checkpoint, atribusi AI, showcase) **tidak lagi mengikat**. Pengguna tetap ingin membuat **commit harian bertahap**.
- **Aset game (sprite, UI, suara, peta gambar):** akan diberikan pengguna belakangan. UI akan berupa sketsa tulisan tangan pengguna. Sebelum aset ada, pakai **placeholder** (kotak/warna) dengan sistem pemuatan aset yang mudah diganti.

---

## 2. RIWAYAT PERCAKAPAN (RINGKAS)

1. **Pesan 1 (pengguna):** mengirim dua PDF: (a) *Panduan Proyek Mandiri PBO II* (aturan kampus, kategori Game dipilih), (b) *LORE & KONSEP GAME THE GOLDEN GATE*. Meminta: baca dulu, **jangan buat kode**, beri usulan, dan sebutkan apa yang kurang dari rancangan.
2. **Jawaban Claude:** menemukan kekurangan (skor/papan skor, profil MySQL, save/load `.properties`, minigame belum didefinisikan, sistem level up, Mana/Ability tidak terpakai, angka parry/combat, perilaku musuh, balance Hydra, difficulty, item, kematian, peta, risiko ruang lingkup desa/kota). Mengusulkan pemetaan arsitektur OOP (abstract class, interface, polimorfisme, generic/collection, eksepsi, DAO, MVC, State/Factory, JUnit). Menyarankan Maven. Mengingatkan soal aturan AI kampus. Mengajukan 5 pertanyaan.
3. **Pesan 2 (pengguna):** mengirim PDF rancangan revisi yang sudah menjawab poin 1 dan 2. Memutuskan: desa dan kota menjadi **cutscene slide gambar + teks di Swing** (poin 3); **poin 5 (catatan AI) dan 6 (pertanyaan) diabaikan** karena sekarang proyek pribadi. Meminta file `CLAUDE.md` (dokumen ini), serta **prompt lengkap pembangunan game** supaya cukup dikirim ke akun Claude lain bersama `Rancangan.pdf`.
4. **Jawaban Claude:** membuat dokumen ini dan `PROMPT_PEMBANGUNAN_GAME.md`. Semua angka yang didelegasikan pengguna ("kamu yang menentukan") ditetapkan di Bagian 4B.

Belum ada kode, repositori, atau error yang tercatat.

---

## 3. TEKNOLOGI DAN LINGKUNGAN

| Item | Nilai | Status |
|---|---|---|
| Bahasa | Java | Diputuskan pengguna |
| IDE | NetBeans 31 | Diputuskan pengguna |
| UI/Render | Swing + Java2D (JPanel kustom, tanpa game engine) | Diputuskan pengguna (cutscene "di Swing"; tanpa engine tercantum di panduan kampus) |
| Database | MySQL via JDBC | Diputuskan pengguna (profil pemain & skor) |
| Penyimpanan game | berkas `.properties` | Diputuskan pengguna |
| Peta | disimpan sebagai berkas | Diputuskan pengguna |
| Versi Java | 17 (default saran, dari panduan kampus) | **Belum dikonfirmasi** |
| Build tool | Maven (default saran, memudahkan JUnit & JAR) | **Belum dikonfirmasi** |
| OS pengguna | belum diketahui | Belum diketahui |
| Nama paket/groupId | `com.goldengate` (default saran) | **Belum dikonfirmasi** |
| Ukuran jendela/tile | 1280x720, tile 48 px (konstanta, mudah diubah) | Default Claude; menunggu ukuran aset |
| Versi MySQL, kredensial | belum diketahui (taruh di `db.properties`, jangan di-commit) | Belum diketahui |

---

## 4. STATUS KEPUTUSAN

### 4A. Keputusan FINAL dari pengguna (jangan dibahas ulang)

**Lore dan alur**
- Lore sesuai PDF (William, Lilith, Teleportation Incident, Guild, Dungeon The Golden Gate, Hydra berkepala 3, Kristal Mana).
- Karakter: William (Knight), Lilith (istri), kepala desa, 4 anggota kelompok petualang.
- Monster: Orc, Crank, Lurker, Hydra (boss).
- 3 kunci: Socrates, Plato, Pythagoras (PDF menulis "Phytagoras"; di kode pakai ejaan **Pythagoras**).
- **Alur permainan (PDF hal. 6):** Menu → Cutscene pembuka (Teleportation Incident) → tiba di pintu depan dungeon → masuk dungeon membawa obor → menjelajah → cari 3 kunci → puzzle → buka THE GOLDEN GATE → cutscene Hydra muncul → final fight → cutscene penutup / THE END.
- **Desa dan kota TIDAK dimainkan**. Prolog desa (bertemu kepala desa), transisi 1 tahun, dan kota/Guild (bertemu 4 petualang) dibuat sebagai **cutscene teks**. Semua cutscene = **slide gambar + teks di Swing**.
- Poin 5 (aturan AI kampus) dan 6 (pertanyaan) dari usulan Claude: **diabaikan**.

**Kontrol**
| Input | Fungsi |
|---|---|
| W A S D | bergerak |
| Shift | sprint (lebih cepat, memakai stamina) |
| Klik kiri | Light Attack; juga interaksi |
| Klik kanan | Heavy Attack (ada cooldown, memakai stamina) |
| Tahan Space | Parry |
| Tab | Inventory + Profil/Statistik karakter (Health, Damage, Stamina) |
| E | Interaksi (NPC, ambil item, buka peti, altar, pintu) |
| Esc | Menu Setting |
| 1 / 2 / 3 | Slot hotbar. **1 = pedang (tetap)**, **2 dan 3 = potion**. Potion dipakai dengan tombol **2 atau 3**, bukan E. |

**Statistik dasar**
- Pemain (William): Health 100, Light Attack 30, Heavy Attack 60, Stamina 100.
- **Mana dan Ability DIBUANG.**
- Orc: HP 105, Damage 10, cooldown serangan 2 dtk.
- Crank: HP 105, Damage 15, cooldown 2 dtk.
- Lurker: HP 200, Damage 20, cooldown 2 dtk.
- Hydra: 3 fase, serangan acak tiap 3 dtk (physical, Napas Api Biru, Gelombang Hentakan Tanah). **Angka Hydra di PDF boleh diseimbangkan ulang** (abaikan label "fixed"). Lihat 4B.
- Di layar pemain, hanya **health bar monster** yang tampil sebagai informasi musuh.

**Difficulty:** Rookie (Easy), Adventurer (Normal), Veteran (Hard).
- Beda hanya pada **chance spawn tiap monster** dan **Health & Damage ±25%** dari default.
- ±25% **berlaku juga untuk Hydra**. HP dan damage monster dibulatkan.
- Difficulty dipilih setelah menekan Start.

**Item** (simple saja)
- Health Potion: +50 Health instan, habis sekali pakai.
- Damage Potion: +15 Damage selama 7 detik, sekali pakai.
- Stamina Potion: +35 Stamina instan, sekali pakai.
- Didapat dari **Chest** yang tersebar di peta.
- Meminum potion yang sama dua kali **tidak melipatgandakan efek**.
- Hotbar: 3 slot (1 pedang tetap, 2 dan 3 untuk potion).

**Kematian dan nyawa (sistem baru pengguna, menggantikan aturan IF/ELSE di PDF hal. 5)**
- Pemain punya **3 nyawa**.
- Mati **sebelum** pintu emas terbuka dan nyawa masih ada: **kehilangan 1 nyawa saja**. Level statistik, item, dan kunci **tetap**.
- Mati sebelum pintu emas dan **nyawa habis**: **kehilangan semua level statistik dan item/kunci**.
- Setelah pintu emas terbuka: **nyawa kembali ke 3** untuk melawan Hydra.
- Mati melawan Hydra dan 3 nyawa habis: pemain mati, kehilangan semua level statistik dan item/kunci, **dianggap gagal**.

**Skor dan papan skor**
- Skor dari membunuh monster (angka ditetapkan Claude, 4B).
- Papan skor memuat **skor + catatan waktu bermain (timer)** per pemain.

**Profil pemain (MySQL)**
- Sebelum menu game: layar pemain dengan tombol **Pemain Baru** (isi nickname lalu simpan) dan **Pemain Terdaftar** (daftar nickname yang pernah dibuat, pilih salah satu).

**Save/Load**
- Berkas `.properties` per nickname, memuat **semua data pemain termasuk timer**.

**Minigame kunci**
- **Socrates:** Sliding Puzzle angka 1-16 acak (grid 4x4).
- **Plato:** Laser Puzzle (cahaya dan cermin).
- **Pythagoras:** Connecting Wire Puzzle (menyambung kabel).

**Level up statistik (menu Statistik di Tab)**
- Tiga statistik: **Health, Stamina, Damage**.
- Dinaikkan memakai **XP** dari membunuh monster.
- Level bertahap sampai **maksimum** tiap statistik; XP per level berbeda atau berpengali (angka ditetapkan Claude, 4B).

**Parry**
- Ada **indikator jendela waktu di samping karakter** dengan ikon efek pedang menangkis atau tameng.
- **Tidak ada batas jumlah serangan** yang bisa ditangkis.
- **Cooldown 1,5 detik.**
- Bisa menangkis **semua serangan monster termasuk Hydra**.

**Hydra**
- Pindah fase **setiap HP fase habis** (HP fase 1 habis → fase 2 → fase 3).
- Kaitan lore: **satu kepala terpotong setiap pergantian fase**; fase 3 habis = kepala terakhir terpotong = Hydra kalah.
- **Gelombang Hentakan Tanah** dan **Napas Api Biru** wajib punya **peringatan bentuk area + tanda peringatan di layar**.

**Peta dan cahaya**
- Peta disimpan sebagai **berkas**.
- Obor **tanpa batas bahan bakar**. Besar radius cahaya ditetapkan Claude (4B).

**Combat:** pengguna menyerahkan jarak/hitbox/cooldown/biaya stamina/regenerasi stamina ke Claude. **Heavy Attack sebaiknya memakai stamina.**

### 4B. Ditetapkan CLAUDE atas delegasi pengguna ("kamu yang menentukan")
> Boleh diubah pengguna kapan saja. Simpan semua angka ini sebagai **konstanta/berkas konfigurasi**, jangan hard-code tersebar.

**Gerak dan stamina**
- Jalan 3,0 tile/dtk. Sprint 5,0 tile/dtk, memakai 15 stamina/dtk.
- Regenerasi stamina 12/dtk, mulai 1 dtk setelah berhenti memakai stamina. Tidak bisa sprint bila stamina 0.

**Combat pemain**
- Arah serangan = arah kursor mouse.
- Light Attack: cooldown 0,45 dtk, **0 stamina**, jangkauan 1,1 tile, busur 90°.
- Heavy Attack: windup 0,25 dtk, cooldown 1,8 dtk, **biaya 25 stamina** (tidak bisa dipakai bila stamina kurang), jangkauan 1,4 tile, busur 120°.
- Klik kiri berfungsi sebagai interaksi hanya bila kursor berada pada objek interaktif dalam jangkauan; selain itu = Light Attack. Tombol E selalu interaksi.

**Parry (detail teknis yang belum disebut pengguna)**
- Tahan Space = guard aktif **maksimal 1,0 dtk**. Selama guard, semua serangan musuh yang mengenai pemain diblokir penuh (damage 0), tanpa batas jumlah.
- Saat Space dilepas atau 1,0 dtk habis → **cooldown 1,5 dtk** (indikator di samping karakter menampilkan sisa waktu guard lalu sisa cooldown).
- Efek "kaca pecah" diputar saat guard berakhir karena waktu habis.
- Selama guard: kecepatan gerak 50%, tidak bisa menyerang atau sprint. Musuh biasa yang serangannya diblok mengalami stagger 0,5 dtk. Hydra tidak.

**XP, level, skor**
- Tiap statistik: Level 1 sampai **Level 5**.
- Biaya XP naik level (pengali 1,5): Lv1→2 = 50, Lv2→3 = 75, Lv3→4 = 113, Lv4→5 = 169. Total 407 XP per statistik, 1.221 XP untuk menamatkan ketiganya.
- Tambahan per level: Health +20 (100→180), Stamina +15 (100→160), Damage Light +5 dan Heavy +10 (30→50, 60→100).
- XP dari monster: Orc 20, Crank 25, Lurker 50.
- Skor dari monster: Orc 100, Crank 150, Lurker 300. Per kepala Hydra: 500. Per kunci: 500. Bonus tamat: 2.000. Bonus waktu (saat tamat): `max(0, 3600 - detik_bermain)`.
- Pengali skor difficulty: Easy 0,75; Normal 1,0; Hard 1,5.
- Papan skor diurut: skor menurun, lalu waktu menaik.

**Musuh**
- Pembulatan: `Math.round` pada HP dan damage setelah dikali 0,75 / 1,0 / 1,25 (contoh Orc Easy: HP 79, damage 8; Hard: HP 131, damage 13).
- Semua serangan musuh punya windup (telegraf) 0,4 dtk berupa kilatan, damage diterapkan di akhir windup bila pemain masih dalam jangkauan dan tidak guard.
- Orc: melee, kecepatan 2,0 tile/dtk, deteksi 5 tile, jangkauan serang 0,9 tile. Mengejar lurus lalu memukul.
- Crank: kecepatan 3,0 tile/dtk, deteksi 6 tile, jangkauan 0,9. Pola **hit-and-run**: setelah menyerang mundur 0,8 dtk lalu maju lagi.
- Lurker: **bersembunyi di kegelapan** (tidak digambar sampai pemain dalam 3 tile), kecepatan 2,4 tile/dtk, jangkauan 1,0, tanki (HP 200).
- Semua musuh kehilangan target bila pemain lebih jauh dari 1,5x radius deteksi, lalu kembali ke titik asal. Pencarian jalur: BFS pada grid peta.
- Spawn: titik spawn `M` di peta, tiap titik punya peluang muncul: Easy 60%, Normal 80%, Hard 100%. Jenis monster berbobot: Easy Orc 60 / Crank 30 / Lurker 10; Normal 45 / 35 / 20; Hard 30 / 35 / 35. Monster yang sudah dibunuh tidak respawn (kecuali reset total, 4C).

**Hydra (disusun ulang untuk balance; pemain maksimal Lv5 punya 180 HP, 50/100 damage)**
| Fase | Nama | HP | Physical | Napas Api Biru | Hentakan Tanah | Cooldown |
|---|---|---|---|---|---|---|
| 1 | Prime Hydra | 800 | 30 | 20 | 20 | 3 dtk acak |
| 2 | Rage Hydra | 700 | 40 | 30 | 30 | 3 dtk acak |
| 3 | Weak Hydra | 500 | 20 | 12 | 12 | 3 dtk acak |
- Antar fase: Hydra kebal 2 dtk sambil satu kepala terpotong (animasi/efek), lalu fase baru dimulai dengan HP penuh fase tersebut.
- Telegraf: Physical = kerucut merah di depan (0,8 dtk). Napas Api Biru = persegi panjang panjang 6 tile berwarna biru (1,2 dtk). Hentakan Tanah = lingkaran merah memusat di Hydra lalu cincin gelombang meluas sampai radius 5 tile (1,0 dtk). Tiap serangan memberi tanda "!" di layar. Satu serangan mengenai pemain maksimal satu kali.
- Ruang boss lebih terang agar telegraf terlihat.

**Item, peti, inventory**
- Kapasitas backpack 9 slot, tumpukan maksimal 5 per jenis potion.
- Isi peti: 1-2 potion; bobot Health 45%, Stamina 30%, Damage 25%.
- Meminum Damage Potion saat efeknya aktif: durasi di-reset ke 7 dtk, bonus tetap +15 (tidak bertambah). Bonus berlaku untuk Light dan Heavy.
- Penempatan potion ke slot 2/3 lewat menu Tab (pilih item lalu pilih slot).

**Cahaya**
- Radius cahaya obor pemain 4,5 tile dengan gradien dan kedipan halus (±3%). Obor dinding statis `T` punya radius sendiri. Ruang boss radius 6,5 tile.

**Skema peta (berkas teks, default; pengguna belum mendesain peta)**
- Legenda: `#` dinding, `.` lantai, `P` start, `G` Golden Gate, `S` altar Socrates, `L` altar Plato, `W` altar Pythagoras, `C` peti, `M` titik spawn monster, `T` obor dinding, `B` titik Hydra, `X` Kristal Mana. Claude membuat draf labirin awal; pengguna boleh menggantinya.

**Skema tabel MySQL (default)**
- `players(id PK, nickname UNIQUE, created_at)`
- `score_records(id PK, player_id FK, score, play_time_seconds, difficulty, finished BOOLEAN, created_at)`

### 4C. USULAN yang BELUM dikonfirmasi pengguna (pakai default, tandai di jawaban, minta konfirmasi)
1. Respawn setelah mati dengan nyawa tersisa: di **pintu masuk dungeon**, HP dan stamina penuh. Monster yang sudah mati dan peti yang sudah dibuka **tetap** demikian.
2. Reset total saat nyawa habis sebelum pintu emas: level statistik, item, dan kunci hilang; peta di-reset (monster/peti ulang), pemain kembali ke pintu masuk dengan 3 nyawa. **Skor dan timer tetap berjalan** (tidak di-reset).
3. Gagal melawan Hydra: layar Game Over, lalu progres game dihapus dan kembali ke menu. Rekaman skor dengan `finished = false` disimpan; papan skor default menampilkan yang `finished = true`.
4. Auto-save saat: ambil kunci, buka peti, naik level, keluar game; plus menu Esc "Simpan". Tombol "Lanjutkan" muncul bila berkas save ada.
5. Ekspor papan skor ke CSV (tombol di layar papan skor).
6. Arsitektur dari usulan Claude (Bagian 6) tetap dipakai sebagai baseline kualitas kode walau rubrik kampus tidak lagi berlaku. Pengguna belum menyatakan menolaknya.
7. Minigame Pythagoras: gaya "kabel warna" (5 kabel, tarik dari kiri ke kanan sesuai warna, urutan kanan diacak). Plato: grid 8x8, emitter laser, target, 3-5 cermin bisa diputar 90° dengan klik, beberapa blok tetap. Pythagoras dan Plato selesai dianggap menang bila tersambung/tercapai; boleh diulang tanpa batas, tanpa waktu. Tidak ada penalti gagal.
8. Cutscene bisa dilewati (Skip) dan dilanjut dengan klik atau Space; teks tampil efek mengetik.

### 4D. BELUM DIKETAHUI
- Versi JDK, OS, versi MySQL, nama database dan kredensial.
- Jumlah dan isi slide cutscene, naskah dialog persis (pengguna akan memberi aset gambar; naskah boleh disusun dari lore).
- Desain peta final, ukuran sprite dan tile, daftar aset suara dan musik.
- Sistem Setting yang diinginkan selain volume (PDF hanya menyebut volume).
- Desain UI (akan dikirim pengguna sebagai sketsa tulisan tangan).
- Nama repositori GitHub dan apakah akan dirilis (JAR di Releases tidak lagi diwajibkan).

---

## 5. LORE DAN ALUR (ringkas, rincian ada di PDF)

William (mantan Knight kerajaan) tinggal bersama istrinya Lilith di desa. Sebuah bola sihir seperti lubang hitam bertepi cincin merah muncul di langit, meledak tepat siang hari dengan cahaya biru keputihan, dan meneleportasi sebagian warga secara acak termasuk Lilith (Teleportation Incident). William sedang tidak di desa. Kepala desa mengonfirmasi Lilith ikut teleportasi. Setahun William mencari. Guild Petualang mengabarkan seorang perempuan terjebak di Kristal Mana di Dungeon The Golden Gate; 4 petualang membenarkan dari foto Lilith. Di pusat dungeon ada pintu emas dengan 3 lubang kunci (Socrates, Plato, Pythagoras), Kristal Mana ada di baliknya. William mengalahkan puzzle dan monster (Orc, Crank, Lurker), membuka pintu, mengalahkan Hydra berkepala 3, menghancurkan Kristal dengan satu tebasan, menggendong Lilith keluar dan disambut cahaya matahari. TAMAT.

**Urutan cutscene yang dibuat:** (1) Teleportation Incident, (2) desa hancur + percakapan kepala desa (teks), (3) transisi 1 tahun, (4) kota + Guild + 4 petualang + foto Lilith (teks), (5) tiba di pintu dungeon, (6) Hydra muncul, (7) penutup: Kristal pecah, William menggendong Lilith keluar.

---

## 6. ARSITEKTUR YANG DISARANKAN (baseline, belum dikonfirmasi pengguna)

Paket (root `com.goldengate`): `model`, `logic`, `dao`, `controller`, `view`, `exception`, `util`, `config`.

- **Pemisahan logika dan gambar:** kelas `model`/`logic` **tidak boleh menyentuh `Graphics2D`**, supaya bisa diuji JUnit. Rendering di `view` lewat renderer terpisah.
- **Abstract class:** `GameObject` (posisi, ukuran, `update(dt)`) → `Entity` → `Player`, `Enemy` (abstract) → `Orc`, `Crank`, `Lurker`, `Hydra`; `Item` → potion; objek dunia lain (Chest, Altar, Gate).
- **Interface:** `Damageable` (Player + semua musuh), `Interactable` (Chest, Altar, Gate, NPC), opsional `Saveable`.
- **Polimorfisme:** satu `List<GameObject>` diproses via `update()` dan metode seperti `getRenderLayer()`/`getSpriteKey()` tanpa rantai `instanceof`.
- **Collection/Generic:** `List`, `Map<String, ...>` untuk inventory/konfigurasi; papan skor diurut pakai `Comparator`/lambda.
- **Eksepsi kustom:** induk `GameException` + turunan `InvalidNicknameException`, `DuplicateNicknameException`, `SaveFileException`, `MapLoadException`, `DatabaseException`, `InventoryFullException`. Pesan jelas untuk pengguna awam; tidak ada `catch` kosong; game tidak crash karena input salah.
- **DAO:** `PlayerDao`, `ScoreDao` dengan JDBC `PreparedStatement`. Operasi DB lewat `SwingWorker` agar UI tidak membeku.
- **Design pattern:** **State** untuk fase Hydra (alasan: tiap fase punya HP/damage/perilaku sendiri; kemungkinan nyata: fase tambahan atau varian boss), **Factory** untuk spawn monster per difficulty (alasan: pembulatan dan bobot spawn terpusat; kemungkinan nyata: monster baru atau difficulty baru). Opsional Strategy untuk perilaku AI musuh.
- **Game loop:** thread sendiri, fixed timestep 60 UPS, flag `volatile`, berhenti aman dengan `join`.
- **Testing JUnit 5:** nilai batas (HP 0, overheal Health Potion, stamina 0, level maksimum, pembulatan difficulty) dan keadaan gagal (berkas save rusak, nickname duplikat, peta tidak valid), logika parry/cooldown, pelacak sinar laser, kecocokan solusi sliding puzzle, penyelesaian kabel.
- `.gitignore`: `target/`, `build/`, `nbproject/private/`, `db.properties`, `saves/`. Sediakan `db.properties.example`.

---

## 7. MASALAH / ERROR YANG BELUM SELESAI

Tidak ada (belum ada kode). Catatan risiko yang sudah diketahui:
- Ruang lingkup besar; jaga dengan membuat cutscene sebagai slide (sudah diputuskan).
- Aset belum ada, jadi semua fase harus berjalan dengan placeholder.
- Sinkronisasi spesifikasi: bila PDF dan dokumen ini berbeda, ikuti Bagian 0 butir 2.

---

## 8. PREFERENSI KOMUNIKASI DAN CARA BANTU

- Pengguna menulis dalam **Bahasa Indonesia** santai (campur "aku/saya").
- Mau dibantu **bertahap** agar bisa **commit setiap hari**; Claude yang **menulis kode** (pengguna menyerahkan pembuatan kode ke Claude).
- Sering mendelegasikan keputusan ("kamu yang menentukan"): beri keputusan konkret beserta alasan singkat, jangan hanya menanyakan balik.
- Menginginkan keluaran **berkas yang bisa diunduh** (bukan sekadar teks panjang di chat).
- Menyukai jawaban terstruktur dan jelas. Tidak suka detail yang tidak diminta.

---

## 9. KODE / KONFIGURASI / NAMA BERKAS PENTING

Belum ada kode. Berkas dokumen yang sudah ada:
- `CLAUDE.md` (ini)
- `PROMPT_PEMBANGUNAN_GAME.md` (rencana fase dan aturan kerja)
- `Rancangan.pdf` (milik pengguna: LORE & KONSEP + revisi, halaman 7-8 berisi revisi)

Struktur repositori yang direncanakan:
```
the-golden-gate/
├─ pom.xml
├─ README.md
├─ CLAUDE.md
├─ .gitignore
├─ db/schema.sql          (tabel + data contoh)
├─ db.properties.example
├─ docs/                  (class diagram, rancangan)
├─ src/main/java/com/goldengate/{model,logic,dao,controller,view,exception,util,config}
├─ src/main/resources/{assets,maps,cutscenes}
└─ src/test/java/com/goldengate/...
```

---

## 10. PROGRES

**Selesai**
- [x] Pembacaan panduan kampus dan rancangan awal.
- [x] Analisis kekurangan rancangan dan usulan.
- [x] Revisi rancangan oleh pengguna (PDF halaman 7-8).
- [x] Keputusan cutscene untuk desa/kota.
- [x] Penetapan angka yang didelegasikan (Bagian 4B).
- [x] Dokumen serah-terima (`CLAUDE.md`, `PROMPT_PEMBANGUNAN_GAME.md`).

**Belum dikerjakan (urutan fase, rincian di `PROMPT_PEMBANGUNAN_GAME.md`)**
- [ ] Fase 0 Setup proyek, `.gitignore`, skema SQL
- [ ] Fase 1 Model inti + eksepsi + JUnit awal
- [ ] Fase 2 Jendela, game loop, input, pemuat peta, kamera, tabrakan
- [ ] Fase 3 Dynamic light
- [ ] Fase 4 Combat pemain (serang, stamina, parry)
- [ ] Fase 5 Musuh biasa + Factory + XP/skor
- [ ] Fase 6 Item, peti, inventory, hotbar, HUD
- [ ] Fase 7 Menu Statistik/level up
- [ ] Fase 8 MySQL: profil, skor, papan skor, ekspor CSV
- [ ] Fase 9 Menu, difficulty, setting, sistem cutscene
- [ ] Fase 10 Save/Load `.properties`
- [ ] Fase 11 Minigame Socrates
- [ ] Fase 12 Minigame Plato
- [ ] Fase 13 Minigame Pythagoras + kunci + pintu emas
- [ ] Fase 14 Sistem 3 nyawa dan kematian
- [ ] Fase 15 Boss Hydra (State, telegraf)
- [ ] Fase 16 Cutscene lengkap, ending, penyimpanan skor akhir
- [ ] Fase 17 Penyeimbangan, tes, README, JavaDoc, class diagram, JAR

---

## 11. ATURAN PERAWATAN DOKUMEN INI

Setelah setiap fase selesai atau keputusan berubah: perbarui Bagian 4 (pindahkan butir dari 4C/4D ke 4A bila pengguna sudah memutuskan), Bagian 7, dan Bagian 10, ubah tanggal di atas, lalu tampilkan isi terbarunya ke pengguna. Jangan mengarang informasi; bila tidak diketahui, tulis "belum diketahui".
