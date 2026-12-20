package com.goldengate.dao;

import com.goldengate.exception.DatabaseException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** Koneksi MySQL (JDBC). Pengaturan dibaca dari berkas db.properties. */
public class Database {

    private final String host;
    private final int port;
    private final String name;
    private final String user;
    private final String password;

    public Database(String host, int port, String name, String user, String password) {
        this.host = host;
        this.port = port;
        this.name = name;
        this.user = user;
        this.password = password;
    }

    public static Database fromFile(Path file) throws DatabaseException {
        if (!Files.isRegularFile(file)) {
            throw new DatabaseException("Berkas " + file.getFileName() + " tidak ditemukan.");
        }
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException e) {
            throw new DatabaseException("Gagal membaca " + file.getFileName() + ".", e);
        }
        try {
            String dbName = p.getProperty("db.name", "goldengate").trim();
            if (!dbName.matches("[A-Za-z0-9_]{1,64}")) {
                throw new DatabaseException("db.name hanya boleh huruf, angka, dan underscore.");
            }
            return new Database(p.getProperty("db.host", "localhost").trim(),
                    Integer.parseInt(p.getProperty("db.port", "3306").trim()), dbName,
                    p.getProperty("db.user", "root").trim(), p.getProperty("db.password", ""));
        } catch (NumberFormatException e) {
            throw new DatabaseException("db.port harus berupa angka.", e);
        }
    }

    private String baseUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/";
    }

    private static final String OPTIONS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
            + "&connectTimeout=3000&socketTimeout=8000&characterEncoding=UTF-8";

    private void loadDriver() throws DatabaseException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("Driver MySQL (mysql-connector-j) tidak ada di classpath. "
                    + "Jalankan lewat Maven atau pakai JAR hasil 'mvn package'.", e);
        }
    }

    public Connection connect() throws DatabaseException {
        loadDriver();
        try {
            return DriverManager.getConnection(baseUrl() + name + OPTIONS, user, password);
        } catch (SQLException e) {
            throw new DatabaseException("Tidak bisa tersambung ke MySQL (" + host + ":" + port + "): " + e.getMessage(), e);
        }
    }

    /** Membuat database dan tabel bila belum ada. */
    public void initSchema() throws DatabaseException {
        loadDriver();
        try (Connection c = DriverManager.getConnection(baseUrl() + OPTIONS, user, password);
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + name + "` CHARACTER SET utf8mb4");
        } catch (SQLException e) {
            throw new DatabaseException("Tidak bisa tersambung ke MySQL (" + host + ":" + port + "): " + e.getMessage(), e);
        }
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS players ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "nickname VARCHAR(16) NOT NULL UNIQUE,"
                    + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS score_records ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "player_id INT NOT NULL,"
                    + "score INT NOT NULL,"
                    + "play_seconds INT NOT NULL,"
                    + "difficulty VARCHAR(16) NOT NULL,"
                    + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "CONSTRAINT fk_score_player FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE"
                    + ") ENGINE=InnoDB");
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membuat tabel database: " + e.getMessage(), e);
        }
    }
}
