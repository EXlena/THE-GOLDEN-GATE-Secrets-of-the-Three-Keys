package com.goldengate.model;

import java.awt.Color;

/** Tiga kunci THE GOLDEN GATE; masing-masing didapat dari satu minigame. */
public enum KeyType {
    SOCRATES("Socrates", "Sliding Puzzle", new Color(80, 220, 255), "S"),
    PLATO("Plato", "Laser & Cermin", new Color(190, 110, 255), "L"),
    PYTHAGORAS("Pythagoras", "Sambung Kabel", new Color(255, 150, 50), "W");

    private final String label;
    private final String puzzle;
    private final Color color;
    private final String mapChar;

    KeyType(String label, String puzzle, Color color, String mapChar) {
        this.label = label;
        this.puzzle = puzzle;
        this.color = color;
        this.mapChar = mapChar;
    }

    public String getLabel() {
        return label;
    }

    public String getPuzzle() {
        return puzzle;
    }

    public Color getColor() {
        return color;
    }

    public char getMapChar() {
        return mapChar.charAt(0);
    }

    public String getIconKey() {
        return "icon_key_" + name().toLowerCase();
    }

    public String getAltarKey() {
        return "altar_" + name().toLowerCase();
    }
}
