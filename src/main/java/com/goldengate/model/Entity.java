package com.goldengate.model;

/** Makhluk hidup: punya Health, arah hadap, dan efek berkedip saat terkena damage. */
public abstract class Entity extends GameObject implements Damageable {

    protected int health;
    protected int maxHealth;
    protected boolean dead;
    protected double hurtFlash;
    protected double facing = Math.PI / 2;
    protected double animTime;

    protected Entity(double x, double y, double w, double h, int maxHealth) {
        super(x, y, w, h);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    @Override
    public boolean takeDamage(int amount) {
        if (dead || amount <= 0) {
            return false;
        }
        health = Math.max(0, health - amount);
        hurtFlash = 0.15;
        if (health <= 0) {
            onHealthDepleted();
        }
        return true;
    }

    /** Dipanggil saat Health mencapai 0. Boss boleh menggantinya (pindah fase). */
    protected void onHealthDepleted() {
        dead = true;
    }

    protected void tickCommon(double dt) {
        if (hurtFlash > 0) {
            hurtFlash = Math.max(0, hurtFlash - dt);
        }
    }

    @Override
    public boolean isDead() {
        return dead;
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    public double getHurtFlash() {
        return hurtFlash;
    }

    public double getFacing() {
        return facing;
    }

    public void setFacing(double angle) {
        this.facing = angle;
    }

    /** Nama arah sprite: down, up, left, atau right. */
    public String facingName() {
        double c = Math.cos(facing);
        double s = Math.sin(facing);
        if (Math.abs(c) > Math.abs(s)) {
            return c > 0 ? "right" : "left";
        }
        return s > 0 ? "down" : "up";
    }

    public double getAnimTime() {
        return animTime;
    }

    @Override
    public boolean showHealthBar() {
        return false;
    }
}
