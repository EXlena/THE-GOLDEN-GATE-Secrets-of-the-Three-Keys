package com.goldengate.dao;

import com.goldengate.exception.DatabaseException;
import com.goldengate.exception.DuplicateNicknameException;
import com.goldengate.exception.InvalidNicknameException;
import com.goldengate.logic.NicknameValidator;
import com.goldengate.model.Difficulty;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Penyimpanan cadangan berbasis berkas CSV, dipakai otomatis bila MySQL tidak tersedia sehingga
 * game tetap bisa dimainkan. Perilakunya sama dengan {@link MySqlRepository}.
 */
public class LocalRepository implements PlayerDao, ScoreDao {

    private final Path playersFile;
    private final Path scoresFile;

    public LocalRepository(Path dir) {
        this.playersFile = dir.resolve("players.csv");
        this.scoresFile = dir.resolve("scores.csv");
    }

    private record Row(int id, String nick, LocalDateTime at) {
    }

    private record Sc(int id, int playerId, int score, int secs, Difficulty diff, LocalDateTime at) {
    }

    private List<Row> readPlayers() throws DatabaseException {
        List<Row> rows = new ArrayList<>();
        if (!Files.exists(playersFile)) {
            return rows;
        }
        try {
            for (String l : Files.readAllLines(playersFile, StandardCharsets.UTF_8)) {
                if (l.isBlank()) {
                    continue;
                }
                String[] p = l.split(",", 3);
                rows.add(new Row(Integer.parseInt(p[0]), p[1], LocalDateTime.parse(p[2])));
            }
        } catch (IOException | RuntimeException e) {
            throw new DatabaseException("Berkas data pemain lokal rusak (" + playersFile.getFileName() + ").", e);
        }
        return rows;
    }

    private void writePlayers(List<Row> rows) throws DatabaseException {
        List<String> lines = new ArrayList<>();
        for (Row r : rows) {
            lines.add(r.id + "," + r.nick + "," + r.at);
        }
        write(playersFile, lines);
    }

    private List<Sc> readScores() throws DatabaseException {
        List<Sc> rows = new ArrayList<>();
        if (!Files.exists(scoresFile)) {
            return rows;
        }
        try {
            for (String l : Files.readAllLines(scoresFile, StandardCharsets.UTF_8)) {
                if (l.isBlank()) {
                    continue;
                }
                String[] p = l.split(",");
                rows.add(new Sc(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                        Integer.parseInt(p[3]), Difficulty.valueOf(p[4]), LocalDateTime.parse(p[5])));
            }
        } catch (IOException | RuntimeException e) {
            throw new DatabaseException("Berkas skor lokal rusak (" + scoresFile.getFileName() + ").", e);
        }
        return rows;
    }

    private void writeScores(List<Sc> rows) throws DatabaseException {
        List<String> lines = new ArrayList<>();
        for (Sc s : rows) {
            lines.add(s.id + "," + s.playerId + "," + s.score + "," + s.secs + "," + s.diff.name() + "," + s.at);
        }
        write(scoresFile, lines);
    }

    private void write(Path file, List<String> lines) throws DatabaseException {
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DatabaseException("Gagal menulis " + file.getFileName() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public synchronized List<PlayerProfile> findAll() throws DatabaseException {
        List<PlayerProfile> out = new ArrayList<>();
        for (Row r : readPlayers()) {
            out.add(new PlayerProfile(r.id, r.nick, r.at));
        }
        out.sort(Comparator.comparing(p -> p.nickname().toLowerCase(Locale.ROOT)));
        return out;
    }

    @Override
    public synchronized PlayerProfile create(String nickname)
            throws InvalidNicknameException, DuplicateNicknameException, DatabaseException {
        String nick = NicknameValidator.validate(nickname);
        List<Row> rows = readPlayers();
        int next = 1;
        for (Row r : rows) {
            if (r.nick.equalsIgnoreCase(nick)) {
                throw new DuplicateNicknameException("Nickname \"" + nick + "\" sudah dipakai. Pilih yang lain.");
            }
            next = Math.max(next, r.id + 1);
        }
        Row row = new Row(next, nick, LocalDateTime.now().withNano(0));
        rows.add(row);
        writePlayers(rows);
        return new PlayerProfile(row.id, nick, row.at);
    }

    @Override
    public synchronized void rename(int id, String newNickname)
            throws InvalidNicknameException, DuplicateNicknameException, DatabaseException {
        String nick = NicknameValidator.validate(newNickname);
        List<Row> rows = readPlayers();
        for (Row r : rows) {
            if (r.id != id && r.nick.equalsIgnoreCase(nick)) {
                throw new DuplicateNicknameException("Nickname \"" + nick + "\" sudah dipakai. Pilih yang lain.");
            }
        }
        List<Row> out = new ArrayList<>();
        for (Row r : rows) {
            out.add(r.id == id ? new Row(r.id, nick, r.at) : r);
        }
        writePlayers(out);
    }

    @Override
    public synchronized void delete(int id) throws DatabaseException {
        List<Row> rows = readPlayers();
        rows.removeIf(r -> r.id == id);
        writePlayers(rows);
        List<Sc> sc = readScores();
        sc.removeIf(s -> s.playerId == id);
        writeScores(sc);
    }

    @Override
    public synchronized void add(int playerId, int score, int playSeconds, Difficulty difficulty) throws DatabaseException {
        List<Sc> rows = readScores();
        int next = 1;
        for (Sc s : rows) {
            next = Math.max(next, s.id + 1);
        }
        rows.add(new Sc(next, playerId, score, playSeconds, difficulty, LocalDateTime.now().withNano(0)));
        writeScores(rows);
    }

    @Override
    public synchronized List<ScoreRecord> top(int limit) throws DatabaseException {
        List<Row> players = readPlayers();
        List<ScoreRecord> out = new ArrayList<>();
        for (Sc s : readScores()) {
            for (Row p : players) {
                if (p.id == s.playerId) {
                    out.add(new ScoreRecord(s.id, p.nick, s.score, s.secs, s.diff, s.at));
                }
            }
        }
        out.sort(ScoreOrder.LEADERBOARD);
        return out.size() > limit ? new ArrayList<>(out.subList(0, limit)) : out;
    }
}
