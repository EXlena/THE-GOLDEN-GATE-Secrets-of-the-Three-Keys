package com.goldengate.view;

import java.util.ArrayList;
import java.util.List;

/** Naskah semua cutscene (slide gambar + teks), disusun dari lore THE GOLDEN GATE. */
public final class CutsceneLibrary {

    /** Satu slide cutscene. */
    public record Slide(String image, String speaker, String text) {
    }

    private CutsceneLibrary() {
    }

    private static Slide s(String image, String speaker, String text) {
        return new Slide(image, speaker, text);
    }

    public static List<Slide> get(String id) {
        List<Slide> l = new ArrayList<>();
        switch (id) {
            case "intro" -> {
                l.add(s("cs_village_morning", "", "Di sebuah desa yang damai di dunia sihir, hiduplah William, seorang mantan Knight kerajaan, bersama istrinya, Lilith, di sebuah rumah sederhana."));
                l.add(s("cs_orb", "", "Pada suatu pagi, sebuah bola sihir berbentuk seperti lubang hitam dengan cincin merah di tepinya muncul di atas langit desa."));
                l.add(s("cs_orb", "", "Saat itu, William sedang tidak berada di desa."));
                l.add(s("cs_explosion", "", "Tepat ketika matahari berada di titik tertinggi, bola itu meledak dan memancarkan cahaya biru keputihan yang sangat terang ke seluruh desa."));
                l.add(s("cs_explosion", "", "Ledakan itu meneleportasi beberapa warga desa secara acak, termasuk Lilith. Insiden ini dikenal sebagai TELEPORTATION INCIDENT."));
                l.add(s("cs_village_ruin", "", "Sepulangnya, William mendapati desa dalam keadaan kacau. Ia berlari ke rumahnya dan sadar istrinya tidak ada di sana. Ia mencari ke seluruh desa, namun hasilnya nihil."));
                l.add(s("cs_village_ruin", "William", "Pak Kepala Desa! Di mana Lilith? Apa Bapak melihat istriku?"));
                l.add(s("cs_village_ruin", "Kepala Desa", "William... istrimu ikut terteleportasi bersama warga lainnya dalam ledakan cahaya itu. Maafkan aku, aku tidak bisa berbuat apa-apa."));
                l.add(s("cs_village_ruin", "William", "Ke mana pun ia dibawa pergi, aku akan menemukannya."));
                l.add(s("cs_journey", "", "Setahun penuh William mengelilingi banyak desa dan beberapa kerajaan untuk mencari kabar tentang istrinya."));
                l.add(s("cs_city", "", "Hingga suatu hari ia mendengar sebuah kabar dari Adventurer's Guild, Guild Petualang."));
                l.add(s("cs_guild", "Petualang", "Beberapa kelompok petualang Dungeon melihat seorang perempuan yang terjebak di dalam sebuah Kristal Mana."));
                l.add(s("cs_guild", "William", "Seperti apa rupa perempuan itu? Ini foto istriku. Apakah dia orangnya?"));
                l.add(s("cs_guild", "Petualang", "Ya, tidak salah lagi! Perempuan di dalam kristal itu persis seperti yang ada di foto."));
                l.add(s("cs_guild", "William", "Di mana letak Kristal Mana itu?"));
                l.add(s("cs_guild", "Petualang", "Di Dungeon THE GOLDEN GATE, dungeon yang belum sepenuhnya terjelajahi dan ditaklukkan."));
                l.add(s("cs_guild", "Petualang", "Di titik terdalamnya ada pintu emas raksasa dengan tiga lubang kunci berbeda. Kristal itu terlihat ada di balik pintu tersebut."));
                l.add(s("cs_dungeon_gate", "", "Tanpa pikir panjang, William bersiap. Dengan pedang yang selalu menemaninya dan sebuah obor, ia tiba di pintu masuk Dungeon THE GOLDEN GATE."));
                l.add(s("cs_dungeon_gate", "", "Dungeon ini dihuni Orc, Crank, dan Lurker. Temukan tiga kunci (Socrates, Plato, Pythagoras) dengan menyelesaikan puzzle tiap altar, lalu buka THE GOLDEN GATE."));
                l.add(s("cs_dungeon_gate", "Petunjuk", "WASD gerak, Shift lari, klik kiri serang/interaksi, klik kanan heavy attack, tahan Space untuk parry, E interaksi, 2/3 pakai potion, Tab inventori dan statistik, Esc jeda."));
            }
            case "hydra_intro" -> {
                l.add(s("cs_hydra", "", "Pintu emas besar itu bergerak terbuka dengan sendirinya. Cahaya putih kebiruan yang terang menyeruak dari celahnya."));
                l.add(s("cs_hydra", "William", "Lilith...! Dia berdiri kaku di dalam kristal itu!"));
                l.add(s("cs_hydra", "", "Namun dari bayangan gelap di belakang Kristal Mana, muncul sang penjaga ruangan THE GOLDEN GATE: seekor Hydra berkepala tiga!"));
                l.add(s("cs_hydra", "William", "Siapa pun yang menghalangiku, akan kutebas!"));
            }
            case "crystal_break" -> {
                l.add(s("cs_crystal_break", "", "Setelah pertarungan yang sengit, Hydra akhirnya takluk ketika ketiga kepalanya terpotong."));
                l.add(s("cs_crystal_break", "", "William menghampiri istrinya yang masih terjebak. Dengan satu tebasan, Kristal Mana hancur berkeping-keping."));
                l.add(s("cs_crystal_break", "Lilith", "Will...iam...?"));
                l.add(s("cs_crystal_break", "", "William memeluk istrinya yang masih lemas dan setengah sadar akibat Kristal Mana."));
            }
            case "ending" -> {
                l.add(s("cs_ending", "", "William menggendong Lilith di belakang pundaknya dan berjalan menuju pintu keluar dungeon."));
                l.add(s("cs_ending", "", "Siluet cahaya matahari yang terik perlahan membangunkan Lilith yang masih berada di pundak sang Knight."));
                l.add(s("cs_ending", "", "Dan cerita pun berakhir.  ~ THE END ~"));
            }
            default -> throw new IllegalArgumentException("Cutscene tidak dikenal: " + id);
        }
        return l;
    }
}
