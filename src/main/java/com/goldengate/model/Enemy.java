package com.goldengate.model;

import com.goldengate.config.GameConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Induk semua musuh. Mesin keadaan sederhana: IDLE -> CHASE -> WINDUP (telegraf) -> serang
 * -> pulih. Subkelas menentukan angka dan pola setelah menyerang lewat {@link #afterAttack()}.
 */
public abstract class Enemy extends Entity {

    public enum State { IDLE, CHASE, WINDUP, RETREAT, RETURN }

    protected final String kind;
    protected final int damage;
    protected final int xpReward;
    protected final int scoreReward;
    protected final double speed;
    protected final double detectRange;
    protected final double attackRange;
    protected final double homeX;
    protected final double homeY;
    protected State state = State.IDLE;
    protected double timer;
    protected double attackCd;
    protected double stagger;
    protected double repathTimer;
    protected List<int[]> path = new ArrayList<>();
    protected boolean moving;
    private int spawnIndex = -1;

    protected Enemy(String kind, double x, double y, int hp, int damage, double speed, double detect,
                    double attackRange, int xp, int score) {
        super(x, y, 0.6, 0.6, hp);
        this.kind = kind;
        this.damage = damage;
        this.speed = speed;
        this.detectRange = detect;
        this.attackRange = attackRange;
        this.xpReward = xp;
        this.scoreReward = score;
        this.homeX = x;
        this.homeY = y;
    }

    // ------------------------------------------------------------------ AI
    @Override
    public void update(double dt, World world) {
        tickCommon(dt);
        if (dead) {
            return;
        }
        moving = false;
        attackCd = Math.max(0, attackCd - dt);
        repathTimer -= dt;
        if (stagger > 0) {
            stagger -= dt;
            return;
        }
        Player p = world.getPlayer();
        double d = distanceTo(p);
        boolean playerAlive = !p.isDead();
        switch (state) {
            case IDLE -> idle(world, p, d, playerAlive);
            case CHASE -> chase(dt, world, p, d, playerAlive);
            case WINDUP -> windup(dt, world, p);
            case RETREAT -> retreat(dt, world, p);
            case RETURN -> returnHome(dt, world, p, d, playerAlive);
            default -> { }
        }
        if (moving) {
            animTime += dt;
        }
    }

    private void idle(World world, Player p, double d, boolean alive) {
        if (alive && d <= detectRange && senses(world, p)) {
            state = State.CHASE;
            repathTimer = 0;
        }
    }

    /** Musuh hanya sadar bila ada jalan yang wajar (tidak menembus dinding labirin). */
    private boolean senses(World world, Player p) {
        TileMap m = world.getMap();
        if (m.lineClear(x, y, p.getX(), p.getY())) {
            return true;
        }
        if (repathTimer > 0) {
            return false;
        }
        repathTimer = 0.5;
        List<int[]> pth = Pathfinder.find(m, (int) x, (int) y, (int) p.getX(), (int) p.getY(), 2500);
        return !pth.isEmpty() && pth.size() <= detectRange * 2.2;
    }

    private void chase(double dt, World world, Player p, double d, boolean alive) {
        if (!alive || d > detectRange * 1.5) {
            state = State.RETURN;
            path.clear();
            return;
        }
        facing = Math.atan2(p.getY() - y, p.getX() - x);
        TileMap m = world.getMap();
        boolean los = m.lineClear(x, y, p.getX(), p.getY());
        if (d <= attackRange && los) {
            if (attackCd <= 0) {
                state = State.WINDUP;
                timer = GameConfig.ENEMY_WINDUP;
            }
            return;
        }
        if (los && d < 7) {
            step(world, p.getX(), p.getY(), speed, dt);
        } else {
            followPath(dt, world, (int) p.getX(), (int) p.getY());
        }
    }

    private void windup(double dt, World world, Player p) {
        timer -= dt;
        facing = Math.atan2(p.getY() - y, p.getX() - x);
        if (timer > 0) {
            return;
        }
        if (distanceTo(p) <= attackRange + 0.35) {
            HitResult r = p.receiveHit(damage);
            if (r == HitResult.BLOCKED) {
                stagger = GameConfig.ENEMY_STAGGER;
                world.playSound("parry");
                world.addEffect(new Effect(Effect.Kind.SPARK, (x + p.getX()) / 2, (y + p.getY()) / 2, 0.3, "", 0xFFFFFF));
                world.addEffect(new Effect(Effect.Kind.TEXT, p.getX(), p.getY() - 0.7, 0.8, "TANGKIS!", 0x88CCFF));
            } else if (r == HitResult.HIT) {
                world.playSound("hurt");
                world.addEffect(new Effect(Effect.Kind.TEXT, p.getX(), p.getY() - 0.7, 0.9, "-" + damage, 0xFF4444));
            }
        }
        attackCd = GameConfig.ENEMY_COOLDOWN;
        afterAttack();
    }

    /** Dipanggil sesudah serangan; default kembali mengejar. */
    protected void afterAttack() {
        state = State.CHASE;
    }

    private void retreat(double dt, World world, Player p) {
        timer -= dt;
        double ang = Math.atan2(y - p.getY(), x - p.getX());
        step(world, x + Math.cos(ang), y + Math.sin(ang), speed, dt);
        if (timer <= 0) {
            state = State.CHASE;
        }
    }

    private void returnHome(double dt, World world, Player p, double d, boolean alive) {
        if (alive && d <= detectRange && senses(world, p)) {
            state = State.CHASE;
            return;
        }
        if (Math.hypot(homeX - x, homeY - y) < 0.3) {
            state = State.IDLE;
            health = maxHealth;
            return;
        }
        followPath(dt, world, (int) homeX, (int) homeY);
    }

    // ------------------------------------------------------------------ gerak
    protected void step(World world, double tx, double ty, double spd, double dt) {
        double dx = tx - x;
        double dy = ty - y;
        double len = Math.hypot(dx, dy);
        if (len < 1e-6) {
            return;
        }
        double move = Math.min(spd * dt, len);
        world.moveEntity(this, dx / len * move, dy / len * move);
        facing = Math.atan2(dy, dx);
        moving = true;
    }

    protected void followPath(double dt, World world, int gx, int gy) {
        if (path.isEmpty() || repathTimer <= 0) {
            path = Pathfinder.find(world.getMap(), (int) x, (int) y, gx, gy, 2500);
            repathTimer = 0.35;
        }
        if (path.isEmpty()) {
            return;
        }
        int[] wp = path.get(0);
        double tx = wp[0] + 0.5;
        double ty = wp[1] + 0.5;
        if (Math.hypot(tx - x, ty - y) < 0.12) {
            path.remove(0);
            return;
        }
        step(world, tx, ty, speed, dt);
    }

    @Override
    public boolean takeDamage(int amount) {
        boolean hit = super.takeDamage(amount);
        if (hit && (state == State.IDLE || state == State.RETURN)) {
            state = State.CHASE;
        }
        return hit;
    }

    /** Dorongan kecil ke belakang saat terkena serangan. */
    public void knockback(World world, double fromX, double fromY, double power) {
        double dx = x - fromX;
        double dy = y - fromY;
        double len = Math.hypot(dx, dy);
        if (len > 1e-6) {
            world.moveEntity(this, dx / len * power, dy / len * power);
        }
    }

    // ------------------------------------------------------------------ info
    public boolean isWindingUp() {
        return state == State.WINDUP;
    }

    public State getState() {
        return state;
    }

    public int getDamage() {
        return damage;
    }

    public int getXpReward() {
        return xpReward;
    }

    public int getScoreReward() {
        return scoreReward;
    }

    public String getKind() {
        return kind;
    }

    public double getHitRadius() {
        return 0.35;
    }

    public double getAttackRange() {
        return attackRange;
    }

    public boolean isBoss() {
        return false;
    }

    public int getSpawnIndex() {
        return spawnIndex;
    }

    public void setSpawnIndex(int i) {
        this.spawnIndex = i;
    }

    @Override
    public boolean showHealthBar() {
        return !dead && health < maxHealth;
    }

    @Override
    public String getSpriteKey() {
        int frame = moving ? new int[]{0, 1, 0, 2}[(int) (animTime * 7) % 4] : 0;
        return kind + "_" + facingName() + "_" + frame;
    }
}
