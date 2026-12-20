package com.goldengate.logic;

import com.goldengate.exception.InventoryFullException;
import com.goldengate.model.ItemType;
import com.goldengate.model.Material;
import com.goldengate.model.Player;

import java.util.List;

/** Resep crafting: bahan dari musuh diubah menjadi potion. */
public final class Crafting {

    /** Satu resep. cost diurutkan menurut {@link Material#values()} (Taring, Lendir, Kristal). */
    public record Recipe(String name, ItemType result, int[] cost) {
        public int costOf(Material m) {
            return cost[m.ordinal()];
        }
    }

    public static final List<Recipe> RECIPES = List.of(
            new Recipe("Health Potion", ItemType.HEALTH_POTION, new int[]{3, 0, 0}),
            new Recipe("Stamina Potion", ItemType.STAMINA_POTION, new int[]{0, 3, 0}),
            new Recipe("Damage Potion", ItemType.DAMAGE_POTION, new int[]{0, 0, 3}),
            new Recipe("Super Health", ItemType.SUPER_HEALTH, new int[]{2, 0, 2}),
            new Recipe("Super Damage", ItemType.SUPER_DAMAGE, new int[]{0, 2, 2}));

    private Crafting() {
    }

    public static boolean canAfford(Player p, Recipe r) {
        for (Material m : Material.values()) {
            if (p.getMaterial(m) < r.costOf(m)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Membuat satu item. Bahan baru dipotong setelah item berhasil masuk tas.
     *
     * @return false bila bahan kurang
     * @throws InventoryFullException bila tas penuh (bahan tidak berkurang)
     */
    public static boolean craft(Player p, Recipe r) throws InventoryFullException {
        if (!canAfford(p, r)) {
            return false;
        }
        p.getInventory().add(r.result());
        for (Material m : Material.values()) {
            p.addMaterial(m, -r.costOf(m));
        }
        return true;
    }
}
