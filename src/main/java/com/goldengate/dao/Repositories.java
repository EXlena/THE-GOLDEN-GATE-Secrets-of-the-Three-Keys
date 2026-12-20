package com.goldengate.dao;

import com.goldengate.config.GameConfig;
import com.goldengate.exception.DatabaseException;

import java.nio.file.Path;

/**
 * Memilih penyimpanan: MySQL bila tersambung, kalau tidak otomatis berkas lokal (CSV) supaya
 * game tetap bisa dimainkan. {@link #getStatus()} menjelaskan mode yang dipakai.
 */
public class Repositories {

    private final PlayerDao players;
    private final ScoreDao scores;
    private final boolean mysql;
    private final String status;

    private Repositories(PlayerDao p, ScoreDao s, boolean mysql, String status) {
        this.players = p;
        this.scores = s;
        this.mysql = mysql;
        this.status = status;
    }

    /** Mencoba MySQL dulu (db.properties di folder kerja), lalu cadangan lokal. */
    public static Repositories open(Path workDir, Path localDataDir) {
        try {
            Database db = Database.fromFile(workDir.resolve(GameConfig.DB_CONFIG));
            db.initSchema();
            MySqlRepository repo = new MySqlRepository(db);
            repo.findAll();
            return new Repositories(repo, repo, true, "MySQL tersambung");
        } catch (DatabaseException e) {
            LocalRepository local = new LocalRepository(localDataDir);
            return new Repositories(local, local, false, "Mode offline (MySQL tidak tersambung): " + e.getMessage());
        }
    }

    public static Repositories local(Path localDataDir) {
        LocalRepository local = new LocalRepository(localDataDir);
        return new Repositories(local, local, false, "Penyimpanan lokal");
    }

    public PlayerDao players() {
        return players;
    }

    public ScoreDao scores() {
        return scores;
    }

    public boolean isMysql() {
        return mysql;
    }

    public String getStatus() {
        return status;
    }
}
