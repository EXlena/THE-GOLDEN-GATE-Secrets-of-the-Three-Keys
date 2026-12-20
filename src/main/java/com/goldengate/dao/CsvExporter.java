package com.goldengate.dao;

import com.goldengate.exception.GameException;
import com.goldengate.logic.Scoring;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Ekspor papan skor ke berkas CSV (bisa dibuka di Excel). */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static void export(List<ScoreRecord> rows, Path file) throws GameException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write("peringkat,nickname,skor,waktu,kesulitan,tanggal\n");
            int rank = 1;
            for (ScoreRecord r : rows) {
                w.write(rank++ + "," + escape(r.nickname()) + "," + r.score() + ","
                        + Scoring.formatTime(r.playSeconds()) + "," + r.difficulty().getTitle() + ","
                        + r.createdAt().format(fmt) + "\n");
            }
        } catch (IOException e) {
            throw new GameException("Gagal menulis berkas CSV: " + e.getMessage(), e);
        }
    }

    static String escape(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
