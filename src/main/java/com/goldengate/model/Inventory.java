package com.goldengate.model;

import com.goldengate.config.GameConfig;
import com.goldengate.exception.InventoryFullException;

import java.util.Arrays;

/** Tas 9 slot (tumpukan maks 5 per slot) dan 2 slot hotbar potion (tombol 2 dan 3). */
public class Inventory {

    /** Satu slot tas. */
    public static final class Stack {
        private ItemType type;
        private int count;

        public ItemType getType() {
            return type;
        }

        public int getCount() {
            return count;
        }

        public boolean isEmpty() {
            return type == null || count <= 0;
        }
    }

    private final Stack[] slots = new Stack[GameConfig.BACKPACK_SLOTS];
    private final ItemType[] hotbar = new ItemType[2];

    public Inventory() {
        for (int i = 0; i < slots.length; i++) {
            slots[i] = new Stack();
        }
    }

    public int size() {
        return slots.length;
    }

    public Stack get(int i) {
        return slots[i];
    }

    /** Menambah satu item. Hotbar yang masih kosong terisi otomatis. */
    public void add(ItemType type) throws InventoryFullException {
        if (type == null) {
            throw new IllegalArgumentException("Jenis item tidak boleh null.");
        }
        for (Stack s : slots) {
            if (!s.isEmpty() && s.type == type && s.count < GameConfig.STACK_MAX) {
                s.count++;
                autoAssign(type);
                return;
            }
        }
        for (Stack s : slots) {
            if (s.isEmpty()) {
                s.type = type;
                s.count = 1;
                autoAssign(type);
                return;
            }
        }
        throw new InventoryFullException("Tas penuh! Pakai atau buang potion dulu.");
    }

    private void autoAssign(ItemType type) {
        if (hotbar[0] == type || hotbar[1] == type) {
            return;
        }
        for (int i = 0; i < hotbar.length; i++) {
            if (hotbar[i] == null) {
                hotbar[i] = type;
                return;
            }
        }
    }

    public int count(ItemType type) {
        int n = 0;
        for (Stack s : slots) {
            if (!s.isEmpty() && s.type == type) {
                n += s.count;
            }
        }
        return n;
    }

    /** Mengurangi satu item; false bila tidak ada. */
    public boolean consume(ItemType type) {
        for (int i = slots.length - 1; i >= 0; i--) {
            Stack s = slots[i];
            if (!s.isEmpty() && s.type == type) {
                s.count--;
                if (s.count <= 0) {
                    s.type = null;
                    s.count = 0;
                }
                return true;
            }
        }
        return false;
    }

    public int totalItems() {
        int n = 0;
        for (Stack s : slots) {
            if (!s.isEmpty()) {
                n += s.count;
            }
        }
        return n;
    }

    public ItemType getHotbar(int index) {
        return hotbar[index];
    }

    /** Menaruh jenis potion pada hotbar (index 0 = tombol 2, index 1 = tombol 3). */
    public void assignHotbar(int index, ItemType type) {
        if (type != null) {
            for (int i = 0; i < hotbar.length; i++) {
                if (i != index && hotbar[i] == type) {
                    hotbar[i] = null;
                }
            }
        }
        hotbar[index] = type;
    }

    public void clear() {
        for (Stack s : slots) {
            s.type = null;
            s.count = 0;
        }
        Arrays.fill(hotbar, null);
    }

    /** Memuat isi slot dari penyimpanan (dipakai SaveManager). */
    public void setSlot(int i, ItemType type, int count) {
        slots[i].type = count > 0 ? type : null;
        slots[i].count = count > 0 ? Math.min(count, GameConfig.STACK_MAX) : 0;
    }
}
