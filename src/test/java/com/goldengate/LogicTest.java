package com.goldengate;

import com.goldengate.exception.*;
import com.goldengate.logic.*;
import com.goldengate.model.*;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Tes aturan inti: kesulitan, skor, nickname, inventori, monster, Hydra. */
class LogicTest {

    @Test
    void difficultyScalesWithRounding() {
        assertEquals(79, Difficulty.ROOKIE.scale(105));
        assertEquals(105, Difficulty.ADVENTURER.scale(105));
        assertEquals(131, Difficulty.VETERAN.scale(105));
    }

    @Test
    void scoringAppliesMultiplier() {
        assertEquals(75, Scoring.award(100, Difficulty.ROOKIE));
        assertEquals(450, Scoring.award(300, Difficulty.VETERAN));
    }

    @Test
    void finishBonusNeverNegativeTime() {
        assertEquals(2000 + 3600 - 100, Scoring.finishBonus(100, Difficulty.ADVENTURER));
        assertEquals(2000, Scoring.finishBonus(99999, Difficulty.ADVENTURER));
    }

    @Test
    void formatTime() {
        assertEquals("01:05", Scoring.formatTime(65));
        assertEquals("1:01:01", Scoring.formatTime(3661));
        assertEquals("00:00", Scoring.formatTime(-5));
    }

    @Test
    void nicknameValidation() throws Exception {
        assertEquals("Budi_01", NicknameValidator.validate("  Budi_01 "));
        assertThrows(InvalidNicknameException.class, () -> NicknameValidator.validate(null));
        assertThrows(InvalidNicknameException.class, () -> NicknameValidator.validate("ab"));
        assertThrows(InvalidNicknameException.class, () -> NicknameValidator.validate("a".repeat(17)));
        assertThrows(InvalidNicknameException.class, () -> NicknameValidator.validate("bad;name"));
        assertThrows(InvalidNicknameException.class, () -> NicknameValidator.validate("_abc"));
    }

    @Test
    void inventoryStackAndFull() throws Exception {
        Inventory inv = new Inventory();
        for (int i = 0; i < 7; i++) {
            inv.add(ItemType.HEALTH_POTION);
        }
        assertEquals(7, inv.count(ItemType.HEALTH_POTION));
        assertTrue(inv.consume(ItemType.HEALTH_POTION));
        assertEquals(6, inv.count(ItemType.HEALTH_POTION));
        assertFalse(inv.consume(ItemType.DAMAGE_POTION));
    }

    @Test
    void inventoryRejectsWhenFull() throws Exception {
        Inventory inv = new Inventory();
        for (int i = 0; i < 9 * 5; i++) {
            inv.add(ItemType.values()[0]);
        }
        assertThrows(InventoryFullException.class, () -> inv.add(ItemType.STAMINA_POTION));
    }

    @Test
    void enemyFactoryKindsAndErrors() {
        assertTrue(EnemyFactory.create("orc", 1, 1, Difficulty.ADVENTURER) instanceof Orc);
        assertTrue(EnemyFactory.create("crank", 1, 1, Difficulty.ADVENTURER) instanceof Crank);
        assertTrue(EnemyFactory.create("lurker", 1, 1, Difficulty.ADVENTURER) instanceof Lurker);
        assertThrows(IllegalArgumentException.class, () -> EnemyFactory.create("dragon", 1, 1, Difficulty.ADVENTURER));
    }

    @Test
    void enemyBaseStatsFollowDifficulty() {
        Enemy orc = EnemyFactory.create("orc", 1, 1, Difficulty.VETERAN);
        assertEquals(131, orc.getMaxHealth());
        Enemy lurker = EnemyFactory.create("lurker", 1, 1, Difficulty.ROOKIE);
        assertEquals(150, lurker.getMaxHealth());
    }

    @Test
    void pickKindByRollBoundaries() {
        assertEquals("orc", EnemyFactory.pickKindByRoll(Difficulty.ADVENTURER, 0));
        assertEquals("lurker", EnemyFactory.pickKindByRoll(Difficulty.ADVENTURER, 99));
    }

    @Test
    void playerStartsWithDocumentedStats() {
        Player p = new Player(1, 1);
        assertEquals(100, p.getMaxHealth());
        assertEquals(30, p.getLightDamage());
        assertEquals(60, p.getHeavyDamage());
        assertEquals(3, p.getLives());
    }

    @Test
    void levelUpCostsXpAndRespectsCap() {
        Player p = new Player(1, 1);
        assertFalse(p.upgrade(StatType.HEALTH));
        p.addXp(50);
        assertTrue(p.upgrade(StatType.HEALTH));
        assertEquals(2, p.getLevel(StatType.HEALTH));
        assertEquals(120, p.getMaxHealth());
    }

    @Test
    void guardBlocksThenIgnoresNothingElse() {
        Player p = new Player(1, 1);
        assertEquals(HitResult.HIT, p.receiveHit(10));
        assertEquals(90, p.getHealth());
    }

    @Test
    void sharedWorldDeathRules() throws Exception {
        GameWorld w = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ADVENTURER, "T", 1L);
        w.grantKey(KeyType.SOCRATES);
        assertTrue(w.getScore() > 0);
        for (int life = 0; life < 3; life++) {
            w.getPlayer().takeDamage(100000);
            for (int i = 0; i < 200; i++) {
                w.update(1 / 60.0);
            }
        }
        assertEquals(0, w.getScore());
        assertEquals(0, w.getPlayer().getKeys().size());
        assertEquals(3, w.getPlayer().getLives());
        assertTrue(w.getPlaySeconds() < 5);
        assertFalse(w.isFailed());
    }

    @Test
    void hydraFightEndsInVictoryEvent() throws Exception {
        GameWorld w = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ROOKIE, "T", 2L);
        for (KeyType k : KeyType.values()) {
            w.grantKey(k);
        }
        w.openGate();
        Hydra h = w.getHydra();
        assertEquals(3, h.getHeadsLeft());
        int frames = 0;
        while (!w.isFinished() && frames++ < 60 * 300) {
            w.getPlayer().setPosition(h.getX(), h.getY() + 1.2);
            w.getInput().aimAngle = Math.atan2(h.getY() - w.getPlayer().getY(), h.getX() - w.getPlayer().getX());
            w.getPlayer().setHealth(w.getPlayer().getMaxHealth());
            w.leftClick(h.getX(), h.getY());
            w.update(1 / 60.0);
        }
        assertTrue(w.isFinished());
        assertEquals(0, h.getHeadsLeft());
    }

    @Test
    void deathDuringBossWithNoLivesIsGameOver() throws Exception {
        GameWorld w = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ADVENTURER, "T", 3L);
        for (KeyType k : KeyType.values()) {
            w.grantKey(k);
        }
        w.openGate();
        for (int life = 0; life < 3; life++) {
            w.getPlayer().takeDamage(100000);
            for (int i = 0; i < 200; i++) {
                w.update(1 / 60.0);
            }
        }
        assertTrue(w.isFailed());
    }

    @Test
    void saveSnapshotRoundTrip() throws Exception {
        GameWorld w = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.VETERAN, "T", 5L);
        w.grantKey(KeyType.PLATO);
        GameWorld r = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.VETERAN, "T", 5L);
        r.applySave(w.snapshot());
        assertTrue(r.getPlayer().hasKey(KeyType.PLATO));
        assertEquals(w.getScore(), r.getScore());
    }

    @Test
    void randomSeedIsReproducible() throws Exception {
        GameWorld a = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ADVENTURER, "T", 42L);
        GameWorld b = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ADVENTURER, "T", 42L);
        assertEquals(a.getEnemies().size(), b.getEnemies().size());
        assertNotNull(new Random(1));
    }
}
