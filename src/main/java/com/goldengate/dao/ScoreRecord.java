package com.goldengate.dao;

import com.goldengate.model.Difficulty;

import java.time.LocalDateTime;

/** Satu baris papan skor. */
public record ScoreRecord(int id, String nickname, int score, int playSeconds, Difficulty difficulty,
                          LocalDateTime createdAt) {
}
