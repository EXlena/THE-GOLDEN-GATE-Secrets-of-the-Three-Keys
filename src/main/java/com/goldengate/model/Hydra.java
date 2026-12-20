package com.goldengate.model;

import com.goldengate.config.GameConfig;

/**
 * Hydra berkepala tiga, penjaga The Golden Gate. Setiap kali HP sebuah fase habis, satu kepala
 * terpotong dan Hydra pindah ke fase berikutnya; kepala terakhir terpotong = Hydra kalah.
 */
public class Hydra extends Enemy {

    private final World world;
    private final Difficulty difficulty;
    private HydraPhase phase = new PrimeHydraState();
    private int headsLeft = 3;
    private double transition;
    private double attackTimer = 2.5;

    public Hydra(double x, double y, Difficulty d, World world) {
        super("hydra", x, y, d.scale(new PrimeHydraState().baseHealth()), 0, 0, 999, 0, 0, 0);
        this.world = world;
        this.difficulty = d;
        this.w = 2.2;
        this.h = 1.8;
    }

    @Override
    public void update(double dt, World w) {
        tickCommon(dt);
        if (dead) {
            return;
        }
        animTime += dt;
        if (transition > 0) {
            transition -= dt;
            return;
        }
        Player p = w.getPlayer();
        facing = Math.atan2(p.getY() - y, p.getX() - x);
        attackTimer -= dt;
        if (attackTimer <= 0 && !p.isDead()) {
            attackTimer = GameConfig.HYDRA_ATTACK_COOLDOWN;
            launchAttack(w, p);
        }
    }

    private void launchAttack(World w, Player p) {
        double ang = Math.atan2(p.getY() - y, p.getX() - x);
        switch (w.rng().nextInt(3)) {
            case 0 -> w.addHazard(new Hazard(Hazard.Shape.CONE, x, y, ang, 0.8, 0.25, difficulty.scale(phase.physical())));
            case 1 -> w.addHazard(new Hazard(Hazard.Shape.BEAM, x, y, ang, 1.2, 0.6, difficulty.scale(phase.breath())));
            default -> w.addHazard(new Hazard(Hazard.Shape.RING, x, y, ang, 1.0, 0.6, difficulty.scale(phase.stomp())));
        }
        w.playSound("warning");
    }

    @Override
    public boolean takeDamage(int amount) {
        if (transition > 0) {
            return false;
        }
        return super.takeDamage(amount);
    }

    @Override
    protected void onHealthDepleted() {
        headsLeft--;
        HydraPhase nxt = phase.next();
        if (nxt == null) {
            dead = true;
            world.playSound("head_cut");
            world.onHydraHeadCut(0);
            return;
        }
        phase = nxt;
        maxHealth = difficulty.scale(phase.baseHealth());
        health = maxHealth;
        transition = GameConfig.HYDRA_TRANSITION;
        attackTimer = GameConfig.HYDRA_ATTACK_COOLDOWN;
        world.playSound("head_cut");
        world.onHydraHeadCut(headsLeft);
    }

    /** Saat pemain mati dan kembali, fase berjalan diisi ulang HP-nya; kepala yang terpotong tetap. */
    public void resetCurrentPhase() {
        health = maxHealth;
        transition = 0;
        attackTimer = 2.5;
    }

    /** Memulihkan keadaan dari berkas simpanan. */
    public void restore(int headsLeft, int hp) {
        this.headsLeft = Math.max(1, Math.min(3, headsLeft));
        phase = new PrimeHydraState();
        for (int i = 3; i > this.headsLeft; i--) {
            phase = phase.next();
        }
        maxHealth = difficulty.scale(phase.baseHealth());
        health = Math.max(1, Math.min(maxHealth, hp));
        transition = 0;
    }

    public HydraPhase getPhase() {
        return phase;
    }

    public int getHeadsLeft() {
        return headsLeft;
    }

    public boolean isTransitioning() {
        return transition > 0;
    }

    @Override
    public boolean isBoss() {
        return true;
    }

    @Override
    public double getHitRadius() {
        return 1.1;
    }

    @Override
    public boolean showHealthBar() {
        return false;
    }

    @Override
    public String getSpriteKey() {
        return "hydra_" + Math.max(1, headsLeft);
    }

    @Override
    public double getSpriteWidth() {
        return 3.0;
    }

    @Override
    public double getSpriteHeight() {
        return 2.5;
    }

    @Override
    public double getSpriteOffsetY() {
        return 0.5;
    }

    @Override
    public double getLightRadius() {
        return 0;
    }
}
