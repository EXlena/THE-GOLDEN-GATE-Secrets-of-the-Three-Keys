package com.goldengate.model;

import com.goldengate.config.GameConfig;

/** Crank: robot cepat dengan pola hit-and-run (mundur sebentar setelah menyerang). */
public class Crank extends Enemy {

    public Crank(double x, double y, Difficulty d) {
        super("crank", x, y, d.scale(GameConfig.CRANK_HP), d.scale(GameConfig.CRANK_DMG),
                3.0, 6.0, 0.9, GameConfig.CRANK_XP, GameConfig.CRANK_SCORE);
    }

    @Override
    protected void afterAttack() {
        state = State.RETREAT;
        timer = 0.8;
    }
}
