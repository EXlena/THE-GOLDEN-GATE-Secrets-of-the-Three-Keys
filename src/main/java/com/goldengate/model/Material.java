package com.goldengate.model;

/** Bahan crafting yang dijatuhkan musuh. */
public enum Material {
    FANG("Taring Orc", "icon_fang", "orc", 0.70),
    SLIME("Lendir Crank", "icon_slime", "crank", 0.70),
    SHARD("Kristal Lurker", "icon_shard", "lurker", 1.00);

    public static final int MAX_STACK = 99;

    private final String label;
    private final String iconKey;
    private final String droppedBy;
    private final double dropChance;

    Material(String label, String iconKey, String droppedBy, double dropChance) {
        this.label = label;
        this.iconKey = iconKey;
        this.droppedBy = droppedBy;
        this.dropChance = dropChance;
    }

    public String getLabel() {
        return label;
    }

    public String getIconKey() {
        return iconKey;
    }

    public String getDroppedBy() {
        return droppedBy;
    }

    public double getDropChance() {
        return dropChance;
    }

    /** Bahan yang dijatuhkan jenis musuh tertentu (null bila tidak ada). */
    public static Material forEnemy(String kind) {
        for (Material m : values()) {
            if (m.droppedBy.equals(kind)) {
                return m;
            }
        }
        return null;
    }
}
