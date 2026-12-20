package com.goldengate.model;

/** Jenis potion. Tiga yang pertama ada di peti, dua Super hanya bisa dibuat lewat crafting. */
public enum ItemType {
    HEALTH_POTION("Health Potion", "Memulihkan 50 Health seketika.", "icon_health_potion", 45),
    STAMINA_POTION("Stamina Potion", "Memulihkan 35 Stamina seketika.", "icon_stamina_potion", 30),
    DAMAGE_POTION("Damage Potion", "+15 Damage selama 7 detik.", "icon_damage_potion", 25),
    SUPER_HEALTH("Super Health", "Memulihkan 100 Health seketika. Hasil crafting.", "icon_super_health", 0),
    SUPER_DAMAGE("Super Damage", "+30 Damage selama 10 detik. Hasil crafting.", "icon_super_damage", 0);

    private final String label;
    private final String description;
    private final String iconKey;
    private final int lootWeight;

    ItemType(String label, String description, String iconKey, int lootWeight) {
        this.label = label;
        this.description = description;
        this.iconKey = iconKey;
        this.lootWeight = lootWeight;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public String getIconKey() {
        return iconKey;
    }

    public int getLootWeight() {
        return lootWeight;
    }
}
