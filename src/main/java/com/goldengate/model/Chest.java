package com.goldengate.model;

import com.goldengate.exception.InventoryFullException;

import java.util.ArrayList;
import java.util.List;

/** Peti berisi 1-2 potion yang sudah ditentukan saat dungeon dibuat. */
public class Chest extends GameObject implements Interactable {

    private final int index;
    private final List<ItemType> loot;
    private boolean opened;

    public Chest(double x, double y, int index, List<ItemType> loot) {
        super(x, y, 1, 1);
        this.index = index;
        this.loot = new ArrayList<>(loot);
    }

    @Override
    public boolean canInteract(Player p) {
        return !opened;
    }

    @Override
    public String getPrompt() {
        return "Buka peti";
    }

    @Override
    public double getInteractRange() {
        return 1.6;
    }

    @Override
    public void interact(Player p, World world) {
        List<ItemType> left = new ArrayList<>();
        StringBuilder got = new StringBuilder();
        for (ItemType t : loot) {
            try {
                p.getInventory().add(t);
                if (got.length() > 0) {
                    got.append(", ");
                }
                got.append(t.getLabel());
            } catch (InventoryFullException e) {
                left.add(t);
            }
        }
        loot.clear();
        loot.addAll(left);
        if (left.isEmpty()) {
            opened = true;
            world.playSound("chest");
            world.toast("Peti terbuka: " + got);
        } else if (got.length() > 0) {
            world.playSound("chest");
            world.toast("Tas penuh! Diambil: " + got + ". Sisanya tetap di peti.");
        } else {
            world.playSound("error");
            world.toast("Tas penuh! Pakai potion dulu.");
        }
    }

    @Override
    public void update(double dt, World world) {
        // peti diam
    }

    @Override
    public String getSpriteKey() {
        return opened ? "chest_open" : "chest_closed";
    }

    @Override
    public double getSpriteOffsetY() {
        return 0;
    }

    public int getIndex() {
        return index;
    }

    public boolean isOpened() {
        return opened;
    }

    public void markOpened() {
        opened = true;
        loot.clear();
    }

    public List<ItemType> getLoot() {
        return loot;
    }
}
