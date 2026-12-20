package com.goldengate.model;

import com.goldengate.config.GameConfig;

/** Lurker: tanki yang bersembunyi di kegelapan dan baru terlihat saat pemain sangat dekat. */
public class Lurker extends Enemy {

    public static final double REVEAL_DISTANCE = 3.0;

    public Lurker(double x, double y, Difficulty d) {
        super("lurker", x, y, d.scale(GameConfig.LURKER_HP), d.scale(GameConfig.LURKER_DMG),
                2.4, 5.5, 1.0, GameConfig.LURKER_XP, GameConfig.LURKER_SCORE);
    }

    @Override
    public boolean isVisibleTo(Player player) {
        return distanceTo(player) <= REVEAL_DISTANCE || hurtFlash > 0 || state == State.WINDUP;
    }

    @Override
    public double getSpriteOffsetY() {
        return -0.05;
    }
}
