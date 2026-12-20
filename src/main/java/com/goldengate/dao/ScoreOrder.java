package com.goldengate.dao;

import java.util.Comparator;

/** Urutan papan skor: skor menurun, lalu waktu menaik (lebih cepat lebih baik). */
public final class ScoreOrder {

    public static final Comparator<ScoreRecord> LEADERBOARD =
            Comparator.comparingInt(ScoreRecord::score).reversed()
                    .thenComparingInt(ScoreRecord::playSeconds);

    private ScoreOrder() {
    }
}
