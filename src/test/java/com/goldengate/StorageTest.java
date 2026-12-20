package com.goldengate;

import com.goldengate.dao.*;
import com.goldengate.exception.*;
import com.goldengate.logic.*;
import com.goldengate.model.*;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tes simpan/muat, penyimpanan lokal, dan papan skor. */
class StorageTest {

    private static SaveData sample() {
        SaveData d = new SaveData();
        d.nickname = "Budi";
        d.difficulty = Difficulty.VETERAN;
        d.seed = 99;
        d.score = 1234;
        d.xp = 77;
        d.lives = 2;
        d.keys.add(KeyType.PLATO);
        return d;
    }

    @Test
    void saveLoadRoundTrip() throws Exception {
        Path dir = Files.createTempDirectory("gg-save");
        SaveManager sm = new SaveManager(dir);
        sm.save(sample());
        assertTrue(sm.exists("Budi"));
        SaveData r = sm.load("Budi");
        assertEquals(1234, r.score);
        assertEquals(Difficulty.VETERAN, r.difficulty);
        assertTrue(r.keys.contains(KeyType.PLATO));
        assertEquals(2, r.lives);
    }

    @Test
    void corruptedSaveDetected() throws Exception {
        Path dir = Files.createTempDirectory("gg-save");
        SaveManager sm = new SaveManager(dir);
        sm.save(sample());
        Path f = sm.pathFor("Budi");
        Files.writeString(f, Files.readString(f).replace("score=1234", "score=9999"));
        assertThrows(SaveFileException.class, () -> sm.load("Budi"));
    }

    @Test
    void missingSaveThrows() throws Exception {
        SaveManager sm = new SaveManager(Files.createTempDirectory("gg-save"));
        assertFalse(sm.exists("Nope"));
        assertThrows(SaveFileException.class, () -> sm.load("Nope"));
    }

    @Test
    void deleteRemovesSave() throws Exception {
        SaveManager sm = new SaveManager(Files.createTempDirectory("gg-save"));
        sm.save(sample());
        sm.delete("Budi");
        assertFalse(sm.exists("Budi"));
    }

    @Test
    void localProfileCrud() throws Exception {
        LocalRepository repo = new LocalRepository(Files.createTempDirectory("gg-db"));
        PlayerProfile p = repo.create("Andi");
        assertEquals(1, repo.findAll().size());
        repo.rename(p.id(), "Andi2");
        assertEquals("Andi2", repo.findAll().get(0).nickname());
        repo.delete(p.id());
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void localDuplicateNicknameRejected() throws Exception {
        LocalRepository repo = new LocalRepository(Files.createTempDirectory("gg-db"));
        repo.create("Andi");
        assertThrows(DuplicateNicknameException.class, () -> repo.create("andi"));
        assertThrows(InvalidNicknameException.class, () -> repo.create("x"));
    }

    @Test
    void leaderboardOrderScoreThenTime() throws Exception {
        LocalRepository repo = new LocalRepository(Files.createTempDirectory("gg-db"));
        PlayerProfile a = repo.create("Aaa");
        PlayerProfile b = repo.create("Bbb");
        PlayerProfile c = repo.create("Ccc");
        repo.add(a.id(), 500, 300, Difficulty.ADVENTURER);
        repo.add(b.id(), 900, 400, Difficulty.ADVENTURER);
        repo.add(c.id(), 900, 200, Difficulty.ADVENTURER);
        List<ScoreRecord> top = repo.top(10);
        assertEquals("Ccc", top.get(0).nickname());
        assertEquals("Bbb", top.get(1).nickname());
        assertEquals("Aaa", top.get(2).nickname());
    }

    @Test
    void scoreOrderComparatorDirect() {
        List<ScoreRecord> l = new ArrayList<>();
        LocalDateTime t = LocalDateTime.now();
        l.add(new ScoreRecord(1, "a", 10, 50, Difficulty.ROOKIE, t));
        l.add(new ScoreRecord(2, "b", 10, 20, Difficulty.ROOKIE, t));
        l.sort(ScoreOrder.LEADERBOARD);
        assertEquals("b", l.get(0).nickname());
    }

    @Test
    void csvExportEscapesAndWrites() throws Exception {
        Path f = Files.createTempFile("gg", ".csv");
        List<ScoreRecord> rows = List.of(new ScoreRecord(1, "Bu,di", 10, 20, Difficulty.ROOKIE, LocalDateTime.now()));
        CsvExporter.export(rows, f);
        String text = Files.readString(f);
        assertTrue(text.contains("\"Bu,di\""));
    }
}
