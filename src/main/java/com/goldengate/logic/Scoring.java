package com.goldengate.logic;

import com.goldengate.config.GameConfig;
import com.goldengate.model.Difficulty;

/** Aturan penghitungan skor. Semua perolehan dikali pengali tingkat kesulitan. */
public final class Scoring {

    private Scoring() {
    }

    /** Skor dasar dikali pengali kesulitan, dibulatkan. */
    public static int award(int base, Difficulty d) {
        return (int) Math.round(base * d.getScoreMultiplier());
    }

    /** Bonus saat tamat: 2.000 + sisa detik dari 3.600 (tidak negatif), dikali pengali. */
    public static int finishBonus(double playSeconds, Difficulty d) {
        int timeBonus = Math.max(0, GameConfig.TIME_BONUS_BASE - (int) playSeconds);
        return award(GameConfig.WIN_BONUS + timeBonus, d);
    }

    /** Format waktu mm:ss atau h:mm:ss. */
    public static String formatTime(long seconds) {
        long s = Math.max(0, seconds);
        long h = s / 3600;
        long m = (s % 3600) / 60;
        long sec = s % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, sec) : String.format("%02d:%02d", m, sec);
    }
}
