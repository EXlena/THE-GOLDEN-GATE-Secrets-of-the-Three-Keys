package com.goldengate;

import com.goldengate.exception.InventoryFullException;
import com.goldengate.logic.*;
import com.goldengate.model.*;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

/** Tes crafting, bahan drop, potion Super, dan penyimpanan bahan. */
class CraftingTest {

    private static Crafting.Recipe recipe(ItemType t) {
        return Crafting.RECIPES.stream().filter(r -> r.result() == t).findFirst().orElseThrow();
    }

    @Test
    void craftConsumesMaterialsAndAddsItem() throws Exception {
        Player p = new Player(1, 1);
        p.addMaterial(Material.FANG, 4);
        assertTrue(Crafting.craft(p, recipe(ItemType.HEALTH_POTION)));
        assertEquals(1, p.getMaterial(Material.FANG));
        assertEquals(1, p.getInventory().count(ItemType.HEALTH_POTION));
    }

    @Test
    void craftFailsWithoutEnoughMaterials() throws Exception {
        Player p = new Player(1, 1);
        p.addMaterial(Material.FANG, 2);
        assertFalse(Crafting.craft(p, recipe(ItemType.HEALTH_POTION)));
        assertEquals(2, p.getMaterial(Material.FANG));
        assertEquals(0, p.getInventory().totalItems());
    }

    @Test
    void craftKeepsMaterialsWhenBagFull() throws Exception {
        Player p = new Player(1, 1);
        for (int i = 0; i < 9 * 5; i++) {
            p.getInventory().add(ItemType.STAMINA_POTION);
        }
        p.addMaterial(Material.FANG, 3);
        assertThrows(InventoryFullException.class, () -> Crafting.craft(p, recipe(ItemType.HEALTH_POTION)));
        assertEquals(3, p.getMaterial(Material.FANG));
    }

    @Test
    void materialStackIsCapped() {
        Player p = new Player(1, 1);
        p.addMaterial(Material.SHARD, 500);
        assertEquals(Material.MAX_STACK, p.getMaterial(Material.SHARD));
        p.addMaterial(Material.SHARD, -1000);
        assertEquals(0, p.getMaterial(Material.SHARD));
    }

    @Test
    void everyEnemyKindHasOneMaterial() {
        for (String k : com.goldengate.logic.EnemyFactory.KINDS) {
            assertNotNull(Material.forEnemy(k));
        }
        assertEquals(null, Material.forEnemy("hydra"));
    }

    @Test
    void superPotionsNeverDropFromChests() {
        for (ItemType t : ItemType.values()) {
            if (t == ItemType.SUPER_HEALTH || t == ItemType.SUPER_DAMAGE) {
                assertEquals(0, t.getLootWeight());
            }
        }
    }

    @Test
    void superDamageBuffIsStrongerThanNormal() throws Exception {
        GameWorld w = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ADVENTURER, "T", 1L);
        Player p = w.getPlayer();
        int base = p.getLightDamage();
        p.getInventory().add(ItemType.SUPER_DAMAGE);
        assertTrue(p.usePotion(ItemType.SUPER_DAMAGE, w));
        assertEquals(base + 30, p.getLightDamage());
    }

    @Test
    void superHealthRefusedAtFullHealth() throws Exception {
        GameWorld w = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ADVENTURER, "T", 1L);
        Player p = w.getPlayer();
        p.getInventory().add(ItemType.SUPER_HEALTH);
        assertFalse(p.usePotion(ItemType.SUPER_HEALTH, w));
        p.setHealth(10);
        assertTrue(p.usePotion(ItemType.SUPER_HEALTH, w));
        assertEquals(100, p.getHealth());
    }

    @Test
    void killingEnemyDropsMaterialEventually() throws Exception {
        GameWorld w = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ROOKIE, "T", 3L);
        Player p = w.getPlayer();
        int got = 0;
        for (Enemy e : new java.util.ArrayList<>(w.getEnemies())) {
            if (!"lurker".equals(e.getKind())) {
                continue;
            }
            for (int i = 0; i < 4000 && !e.isDead(); i++) {
                p.setPosition(e.getX() - 0.9, e.getY());
                w.getInput().aimAngle = 0;
                p.setHealth(p.getMaxHealth());
                w.leftClick(e.getX(), e.getY());
                w.update(1 / 60.0);
            }
            got = p.getMaterial(Material.SHARD);
            break;
        }
        assertEquals(1, got);
    }

    @Test
    void materialsSurviveSaveAndLoad() throws Exception {
        GameWorld w = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ADVENTURER, "Mat", 8L);
        w.getPlayer().addMaterial(Material.SLIME, 7);
        SaveManager sm = new SaveManager(Files.createTempDirectory("gg-mat"));
        sm.save(w.snapshot());
        GameWorld r = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ADVENTURER, "Mat", 8L);
        r.applySave(sm.load("Mat"));
        assertEquals(7, r.getPlayer().getMaterial(Material.SLIME));
    }

    @Test
    void resetClearsMaterials() throws Exception {
        Player p = new Player(1, 1);
        p.addMaterial(Material.FANG, 5);
        p.resetProgress();
        assertEquals(0, p.getMaterial(Material.FANG));
    }

    @Test
    void worldCraftTogglesToastOnFailure() throws Exception {
        GameWorld w = new GameWorld(MapLoader.loadResource("/maps/dungeon.map"), Difficulty.ADVENTURER, "T", 1L);
        assertFalse(w.craft(0));
        assertFalse(w.craft(99));
        w.getPlayer().addMaterial(Material.FANG, 3);
        assertTrue(w.craft(0));
    }
}
