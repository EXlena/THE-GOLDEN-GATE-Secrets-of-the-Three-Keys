package com.goldengate.model;

/** Tiga statistik pemain yang bisa dinaikkan dengan XP. */
public enum StatType {
    HEALTH("Health"), STAMINA("Stamina"), DAMAGE("Damage");

    private final String label;

    StatType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
