package com.goldengate.dao;

import com.goldengate.exception.DatabaseException;
import com.goldengate.exception.DuplicateNicknameException;
import com.goldengate.exception.InvalidNicknameException;
import com.goldengate.logic.NicknameValidator;
import com.goldengate.model.Difficulty;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** DAO MySQL untuk profil dan skor. Semua query memakai PreparedStatement. */
public class MySqlRepository implements PlayerDao, ScoreDao {

    private static final int DUPLICATE_ENTRY = 1062;
    private final Database db;

    public MySqlRepository(Database db) {
        this.db = db;
    }

    @Override
    public List<PlayerProfile> findAll() throws DatabaseException {
        String sql = "SELECT id, nickname, created_at FROM players ORDER BY nickname";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<PlayerProfile> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new PlayerProfile(rs.getInt(1), rs.getString(2), toLdt(rs.getTimestamp(3))));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca daftar pemain: " + e.getMessage(), e);
        }
    }

    @Override
    public PlayerProfile create(String nickname) throws InvalidNicknameException, DuplicateNicknameException, DatabaseException {
        String nick = NicknameValidator.validate(nickname);
        String sql = "INSERT INTO players (nickname) VALUES (?)";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nick);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                int id = rs.next() ? rs.getInt(1) : -1;
                return new PlayerProfile(id, nick, LocalDateTime.now());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_ENTRY) {
                throw new DuplicateNicknameException("Nickname \"" + nick + "\" sudah dipakai. Pilih yang lain.");
            }
            throw new DatabaseException("Gagal menyimpan pemain baru: " + e.getMessage(), e);
        }
    }

    @Override
    public void rename(int id, String newNickname) throws InvalidNicknameException, DuplicateNicknameException, DatabaseException {
        String nick = NicknameValidator.validate(newNickname);
        String sql = "UPDATE players SET nickname = ? WHERE id = ?";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nick);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_ENTRY) {
                throw new DuplicateNicknameException("Nickname \"" + nick + "\" sudah dipakai. Pilih yang lain.");
            }
            throw new DatabaseException("Gagal mengubah nama pemain: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseException {
        String sql = "DELETE FROM players WHERE id = ?";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus pemain: " + e.getMessage(), e);
        }
    }

    @Override
    public void add(int playerId, int score, int playSeconds, Difficulty difficulty) throws DatabaseException {
        String sql = "INSERT INTO score_records (player_id, score, play_seconds, difficulty) VALUES (?, ?, ?, ?)";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            ps.setInt(2, score);
            ps.setInt(3, playSeconds);
            ps.setString(4, difficulty.name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan skor: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ScoreRecord> top(int limit) throws DatabaseException {
        String sql = "SELECT s.id, p.nickname, s.score, s.play_seconds, s.difficulty, s.created_at "
                + "FROM score_records s JOIN players p ON p.id = s.player_id "
                + "ORDER BY s.score DESC, s.play_seconds ASC LIMIT ?";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<ScoreRecord> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new ScoreRecord(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getInt(4),
                            Difficulty.valueOf(rs.getString(5)), toLdt(rs.getTimestamp(6))));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca papan skor: " + e.getMessage(), e);
        }
    }

    private static LocalDateTime toLdt(Timestamp t) {
        return t == null ? LocalDateTime.now() : t.toLocalDateTime();
    }
}
