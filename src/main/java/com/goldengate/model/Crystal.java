package com.goldengate.model;

/** Kristal Mana berisi Lilith di ruang boss (hanya dekorasi). */
public class Crystal extends GameObject {

    public Crystal(double x, double y) {
        super(x, y, 2, 2);
    }

    @Override
    public void update(double dt, World world) {
        // statis
    }

    @Override
    public String getSpriteKey() {
        return "crystal";
    }

    @Override
    public double getSpriteWidth() {
        return 2.0;
    }

    @Override
    public double getSpriteHeight() {
        return 2.0;
    }

    @Override
    public double getSpriteOffsetY() {
        return 0.5;
    }

    @Override
    public double getLightRadius() {
        return 3.2;
    }
}
