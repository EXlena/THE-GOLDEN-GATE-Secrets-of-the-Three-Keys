package com.goldengate.model;

import com.goldengate.config.GameConfig;

/** Orc: petarung jarak dekat yang mengejar lurus lalu memukul. */
public class Orc extends Enemy {

    public Orc(double x, double y, Difficulty d) {
        super("orc", x, y, d.scale(GameConfig.ORC_HP), d.scale(GameConfig.ORC_DMG),
                2.0, 5.0, 0.9, GameConfig.ORC_XP, GameConfig.ORC_SCORE);
    }
}
