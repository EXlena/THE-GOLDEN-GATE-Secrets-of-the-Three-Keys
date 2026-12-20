package com.goldengate.logic;

import com.goldengate.model.Crank;
import com.goldengate.model.Difficulty;
import com.goldengate.model.Enemy;
import com.goldengate.model.Lurker;
import com.goldengate.model.Orc;
import com.goldengate.model.TileMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Factory pembuat musuh. Dipakai agar pembulatan statistik dan bobot spawn per tingkat
 * kesulitan terpusat di satu tempat. Dua kemungkinan nyata: menambah jenis monster baru
 * atau menambah tingkat kesulitan baru tanpa mengubah kode game loop.
 */
public final class EnemyFactory {

    public static final String[] KINDS = {"orc", "crank", "lurker"};

    private EnemyFactory() {
    }

    public static Enemy create(String kind, double x, double y, Difficulty d) {
        return switch (kind) {
            case "orc" -> new Orc(x, y, d);
            case "crank" -> new Crank(x, y, d);
            case "lurker" -> new Lurker(x, y, d);
            default -> throw new IllegalArgumentException("Jenis monster tidak dikenal: " + kind);
        };
    }

    /** Memilih jenis monster sesuai bobot kesulitan [Orc, Crank, Lurker]. */
    public static String pickKind(Difficulty d, Random rnd) {
        int[] w = d.getWeights();
        int total = w[0] + w[1] + w[2];
        int r = rnd.nextInt(total);
        return pickKindByRoll(d, r);
    }

    /** Versi deterministik untuk pengujian: roll di [0, total bobot). */
    public static String pickKindByRoll(Difficulty d, int roll) {
        int[] w = d.getWeights();
        if (roll < w[0]) {
            return KINDS[0];
        }
        return roll < w[0] + w[1] ? KINDS[1] : KINDS[2];
    }

    /**
     * Membuat musuh di setiap titik spawn 'M' berdasarkan peluang kesulitan. Dua angka acak
     * selalu diambil per titik supaya hasil tetap sama untuk seed yang sama.
     */
    public static List<Enemy> spawnAll(TileMap map, Difficulty d, Random rnd) {
        List<Enemy> list = new ArrayList<>();
        int i = 0;
        for (TileMap.Pos p : map.getSpawns()) {
            double chance = rnd.nextDouble();
            int[] w = d.getWeights();
            int roll = rnd.nextInt(w[0] + w[1] + w[2]);
            if (chance < d.getSpawnChance()) {
                Enemy e = create(pickKindByRoll(d, roll), p.cx(), p.cy(), d);
                e.setSpawnIndex(i);
                list.add(e);
            }
            i++;
        }
        return list;
    }
}
