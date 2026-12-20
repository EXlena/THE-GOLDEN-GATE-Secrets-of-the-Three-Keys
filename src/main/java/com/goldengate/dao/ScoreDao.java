package com.goldengate.dao;

import com.goldengate.exception.DatabaseException;
import com.goldengate.model.Difficulty;

import java.util.List;

/** Catatan skor dan papan skor. */
public interface ScoreDao {

    void add(int playerId, int score, int playSeconds, Difficulty difficulty) throws DatabaseException;

    /** Papan skor: skor terbesar dulu, waktu tercepat sebagai pemutus seri. */
    List<ScoreRecord> top(int limit) throws DatabaseException;
}
