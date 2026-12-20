package com.goldengate.model;

import com.goldengate.config.GameConfig;

import java.util.EnumSet;

/**
 * William, sang Knight. Berisi statistik, level, stamina, combat (serangan ringan/berat,
 * parry), inventory, kunci, dan nyawa. Tidak ada kode penggambaran di sini.
 */
public class Player extends Entity {

    private final int[] levels = {1, 1, 1};
    private int xp;
    private int lives = GameConfig.MAX_LIVES;
    private double stamina = GameConfig.PLAYER_BASE_STAMINA;
    private double maxStamina = GameConfig.PLAYER_BASE_STAMINA;
    private final Inventory inventory = new Inventory();
    private final EnumSet<KeyType> keys = EnumSet.noneOf(KeyType.class);

    private double lightCd;
    public static final double LIGHT_ANIM = 0.18;
    public static final double HEAVY_ANIM = 0.4;
    private int buffAmount;
    private final int[] materials = new int[Material.values().length];
    private double heavyCd;
    private double heavyWindup;
    private double heavyAngle;
    private double staminaDelay;
    private boolean exhausted;
    private boolean guarding;
    private double guardTime;
    private double parryCd;
    private boolean guardLatch;
    private double guardBroken;
    private double invuln;
    private double damageBuffTime;
    private double attackAnimTime;
    private double attackAnimAngle;
    private boolean attackAnimHeavy;
    private boolean moving;
    private double blockFlash;

    public Player(double x, double y) {
        super(x, y, 0.6, 0.6, GameConfig.PLAYER_BASE_HEALTH);
    }

    // ------------------------------------------------------------------ update
    @Override
    public void update(double dt, World world) {
        tickCommon(dt);
        lightCd = Math.max(0, lightCd - dt);
        heavyCd = Math.max(0, heavyCd - dt);
        parryCd = Math.max(0, parryCd - dt);
        invuln = Math.max(0, invuln - dt);
        guardBroken = Math.max(0, guardBroken - dt);
        blockFlash = Math.max(0, blockFlash - dt);
        attackAnimTime = Math.max(0, attackAnimTime - dt);
        damageBuffTime = Math.max(0, damageBuffTime - dt);
        if (dead) {
            moving = false;
            return;
        }
        InputState in = world.getInput();
        facing = in.aimAngle;
        updateGuard(dt, in, world);
        updateHeavy(dt, world);
        updateMovement(dt, in, world);
    }

    private void updateGuard(double dt, InputState in, World world) {
        boolean want = in.guardHeld;
        if (!want) {
            guardLatch = false;
        }
        if (guarding) {
            guardTime -= dt;
            if (!want) {
                endGuard(false, world);
            } else if (guardTime <= 0) {
                endGuard(true, world);
                guardLatch = true;
            }
        } else if (want && !guardLatch && parryCd <= 0 && heavyWindup <= 0) {
            guarding = true;
            guardTime = GameConfig.GUARD_MAX;
        }
    }

    private void endGuard(boolean timedOut, World world) {
        guarding = false;
        parryCd = GameConfig.PARRY_COOLDOWN;
        if (timedOut) {
            guardBroken = 0.6;
            world.playSound("guard_break");
        }
    }

    private void updateHeavy(double dt, World world) {
        if (heavyWindup > 0) {
            heavyWindup -= dt;
            if (heavyWindup <= 0) {
                heavyWindup = 0;
                world.resolvePlayerAttack(heavyAngle, GameConfig.HEAVY_RANGE, GameConfig.HEAVY_ARC, getHeavyDamage(), true);
            }
        }
    }

    private void updateMovement(double dt, InputState in, World world) {
        double mx = in.moveX;
        double my = in.moveY;
        double len = Math.hypot(mx, my);
        moving = len > 0.01 && heavyWindup <= 0;
        boolean sprinting = false;
        if (moving) {
            mx /= len;
            my /= len;
            sprinting = in.sprint && !guarding && stamina > 0 && !exhausted;
            double speed = sprinting ? GameConfig.SPRINT_SPEED : GameConfig.WALK_SPEED;
            if (guarding) {
                speed *= GameConfig.GUARD_MOVE_FACTOR;
            }
            world.moveEntity(this, mx * speed * dt, my * speed * dt);
            animTime += dt * (sprinting ? 1.4 : 1.0);
        }
        if (sprinting) {
            stamina -= GameConfig.SPRINT_COST * dt;
            staminaDelay = GameConfig.STAMINA_REGEN_DELAY;
            if (stamina <= 0) {
                stamina = 0;
                exhausted = true;
            }
        } else {
            staminaDelay -= dt;
            if (staminaDelay <= 0) {
                stamina = Math.min(maxStamina, stamina + GameConfig.STAMINA_REGEN * dt);
            }
        }
        if (exhausted && stamina >= 15) {
            exhausted = false;
        }
    }

    // ------------------------------------------------------------------ combat
    public boolean tryLightAttack(World world) {
        if (dead || guarding || heavyWindup > 0 || lightCd > 0) {
            return false;
        }
        lightCd = GameConfig.LIGHT_COOLDOWN;
        startAttackAnim(world.getInput().aimAngle, false, LIGHT_ANIM);
        world.playSound("swing");
        world.resolvePlayerAttack(world.getInput().aimAngle, GameConfig.LIGHT_RANGE, GameConfig.LIGHT_ARC, getLightDamage(), false);
        return true;
    }

    public boolean tryHeavyAttack(World world) {
        if (dead || guarding || heavyWindup > 0 || heavyCd > 0) {
            return false;
        }
        if (stamina < GameConfig.HEAVY_STAMINA) {
            world.toast("Stamina kurang untuk Heavy Attack!");
            world.playSound("error");
            return false;
        }
        stamina -= GameConfig.HEAVY_STAMINA;
        staminaDelay = GameConfig.STAMINA_REGEN_DELAY;
        heavyCd = GameConfig.HEAVY_COOLDOWN;
        heavyWindup = GameConfig.HEAVY_WINDUP;
        heavyAngle = world.getInput().aimAngle;
        startAttackAnim(heavyAngle, true, HEAVY_ANIM);
        world.playSound("heavy");
        return true;
    }

    private void startAttackAnim(double angle, boolean heavy, double time) {
        attackAnimAngle = angle;
        attackAnimHeavy = heavy;
        attackAnimTime = time;
    }

    /** Dipanggil musuh/hazard saat menyerang pemain. */
    public HitResult receiveHit(int amount) {
        if (dead || amount <= 0) {
            return HitResult.IGNORED;
        }
        if (guarding) {
            blockFlash = 0.25;
            return HitResult.BLOCKED;
        }
        if (invuln > 0) {
            return HitResult.IGNORED;
        }
        super.takeDamage(amount);
        invuln = GameConfig.PLAYER_INVULN;
        return HitResult.HIT;
    }

    @Override
    public boolean takeDamage(int amount) {
        return receiveHit(amount) == HitResult.HIT;
    }

    public int getLightDamage() {
        return GameConfig.PLAYER_BASE_LIGHT + GameConfig.LIGHT_PER_LEVEL * (levels[StatType.DAMAGE.ordinal()] - 1) + damageBuff();
    }

    public int getHeavyDamage() {
        return GameConfig.PLAYER_BASE_HEAVY + GameConfig.HEAVY_PER_LEVEL * (levels[StatType.DAMAGE.ordinal()] - 1) + damageBuff();
    }

    private int damageBuff() {
        return damageBuffTime > 0 ? buffAmount : 0;
    }

    // ------------------------------------------------------------------ item
    /** Memakai satu potion. false bila tidak ada atau tidak ada gunanya (mis. Health sudah penuh). */
    public boolean usePotion(ItemType type, World world) {
        if (type == null || dead || inventory.count(type) <= 0) {
            return false;
        }
        switch (type) {
            case HEALTH_POTION -> {
                if (health >= maxHealth) {
                    world.toast("Health sudah penuh.");
                    return false;
                }
                inventory.consume(type);
                int before = health;
                health = Math.min(maxHealth, health + GameConfig.HEALTH_POTION);
                world.addEffect(new Effect(Effect.Kind.TEXT, x, y - 0.6, 0.9, "+" + (health - before), 0x55EE77));
            }
            case STAMINA_POTION -> {
                if (stamina >= maxStamina) {
                    world.toast("Stamina sudah penuh.");
                    return false;
                }
                inventory.consume(type);
                double before = stamina;
                stamina = Math.min(maxStamina, stamina + GameConfig.STAMINA_POTION);
                exhausted = false;
                world.addEffect(new Effect(Effect.Kind.TEXT, x, y - 0.6, 0.9, "+" + Math.round(stamina - before), 0x66DD55));
            }
            case SUPER_HEALTH -> {
                if (health >= maxHealth) {
                    world.toast("Health sudah penuh.");
                    return false;
                }
                inventory.consume(type);
                int before = health;
                health = Math.min(maxHealth, health + GameConfig.SUPER_HEALTH);
                world.addEffect(new Effect(Effect.Kind.TEXT, x, y - 0.6, 0.9, "+" + (health - before), 0x55EE77));
            }
            case SUPER_DAMAGE -> {
                inventory.consume(type);
                buffAmount = GameConfig.SUPER_DAMAGE;
                damageBuffTime = Math.max(damageBuffTime, GameConfig.SUPER_DAMAGE_TIME);
                world.addEffect(new Effect(Effect.Kind.TEXT, x, y - 0.6, 0.9, "+DMG", 0xFFAA33));
            }
            case DAMAGE_POTION -> {
                inventory.consume(type);
                buffAmount = Math.max(damageBuffTime > 0 ? buffAmount : 0, GameConfig.DAMAGE_POTION);
                damageBuffTime = Math.max(damageBuffTime, GameConfig.DAMAGE_POTION_TIME);
                world.addEffect(new Effect(Effect.Kind.TEXT, x, y - 0.6, 0.9, "+DMG", 0xFFAA33));
            }
            default -> {
                return false;
            }
        }
        world.playSound("potion");
        return true;
    }

    // ------------------------------------------------------------------ level
    public int getLevel(StatType s) {
        return levels[s.ordinal()];
    }

    public void setLevel(StatType s, int level) {
        levels[s.ordinal()] = Math.max(1, Math.min(GameConfig.MAX_LEVEL, level));
        recalcStats();
    }

    /** XP yang dibutuhkan untuk naik dari level sekarang; -1 bila sudah maksimum. */
    public int getUpgradeCost(StatType s) {
        int lv = getLevel(s);
        return lv >= GameConfig.MAX_LEVEL ? -1 : GameConfig.LEVEL_COSTS[lv - 1];
    }

    public boolean canUpgrade(StatType s) {
        int c = getUpgradeCost(s);
        return c > 0 && xp >= c && !dead;
    }

    public boolean upgrade(StatType s) {
        if (!canUpgrade(s)) {
            return false;
        }
        xp -= getUpgradeCost(s);
        levels[s.ordinal()]++;
        int oldMaxH = maxHealth;
        double oldMaxS = maxStamina;
        recalcStats();
        health += maxHealth - oldMaxH;
        stamina += maxStamina - oldMaxS;
        return true;
    }

    private void recalcStats() {
        maxHealth = GameConfig.PLAYER_BASE_HEALTH + GameConfig.HEALTH_PER_LEVEL * (levels[0] - 1);
        maxStamina = GameConfig.PLAYER_BASE_STAMINA + GameConfig.STAMINA_PER_LEVEL * (levels[1] - 1);
        health = Math.min(health, maxHealth);
        stamina = Math.min(stamina, maxStamina);
    }

    public void addXp(int amount) {
        if (amount > 0) {
            xp += amount;
        }
    }

    // ------------------------------------------------------------------ hidup
    public void respawn(double nx, double ny) {
        x = nx;
        y = ny;
        dead = false;
        health = maxHealth;
        stamina = maxStamina;
        invuln = 1.5;
        guarding = false;
        guardLatch = false;
        lightCd = 0;
        heavyCd = 0;
        heavyWindup = 0;
        parryCd = 0;
        damageBuffTime = 0;
        exhausted = false;
    }

    /** Menghapus semua kemajuan (level, XP, item, kunci) dan mengembalikan 3 nyawa. */
    public void resetProgress() {
        levels[0] = 1;
        levels[1] = 1;
        levels[2] = 1;
        xp = 0;
        inventory.clear();
        java.util.Arrays.fill(materials, 0);
        damageBuffTime = 0;
        keys.clear();
        lives = GameConfig.MAX_LIVES;
        recalcStats();
    }

    // ------------------------------------------------------------------ bahan crafting
    public int getMaterial(Material m) {
        return materials[m.ordinal()];
    }

    public void setMaterial(Material m, int n) {
        materials[m.ordinal()] = Math.max(0, Math.min(Material.MAX_STACK, n));
    }

    public void addMaterial(Material m, int n) {
        setMaterial(m, getMaterial(m) + n);
    }

    public void loseLife() {
        lives = Math.max(0, lives - 1);
    }

    public void restoreLives() {
        lives = GameConfig.MAX_LIVES;
    }

    public void setLives(int l) {
        lives = Math.max(0, Math.min(GameConfig.MAX_LIVES, l));
    }

    public void setHealth(int h) {
        health = Math.max(0, Math.min(maxHealth, h));
        dead = health <= 0;
    }

    public void setStamina(double s) {
        stamina = Math.max(0, Math.min(maxStamina, s));
    }

    // ------------------------------------------------------------------ getter
    public int getXp() {
        return xp;
    }

    public void setXp(int v) {
        xp = Math.max(0, v);
    }

    public int getLives() {
        return lives;
    }

    public double getStamina() {
        return stamina;
    }

    public double getMaxStamina() {
        return maxStamina;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public boolean hasKey(KeyType k) {
        return keys.contains(k);
    }

    public void addKey(KeyType k) {
        keys.add(k);
    }

    public EnumSet<KeyType> getKeys() {
        return keys;
    }

    public boolean isGuarding() {
        return guarding;
    }

    /** Sisa waktu guard (0..1). */
    public double getGuardFraction() {
        return guarding ? Math.max(0, guardTime / GameConfig.GUARD_MAX) : 0;
    }

    /** Kemajuan cooldown parry (0 = baru mulai, 1 = siap); 1 bila tidak sedang cooldown. */
    public double getParryReadyFraction() {
        return parryCd <= 0 ? 1.0 : 1.0 - parryCd / GameConfig.PARRY_COOLDOWN;
    }

    public boolean isParryOnCooldown() {
        return parryCd > 0 && !guarding;
    }

    public double getGuardBroken() {
        return guardBroken;
    }

    public double getBlockFlash() {
        return blockFlash;
    }

    public double getInvuln() {
        return invuln;
    }

    public double getDamageBuffTime() {
        return damageBuffTime;
    }

    public double getAttackAnimTime() {
        return attackAnimTime;
    }

    public double getAttackAnimAngle() {
        return attackAnimAngle;
    }

    public boolean isAttackAnimHeavy() {
        return attackAnimHeavy;
    }

    public double getHeavyWindup() {
        return heavyWindup;
    }

    public double getHeavyCooldownFraction() {
        return heavyCd <= 0 ? 1.0 : 1.0 - heavyCd / GameConfig.HEAVY_COOLDOWN;
    }

    public boolean isMoving() {
        return moving;
    }

    public boolean isExhausted() {
        return exhausted;
    }

    @Override
    public String getSpriteKey() {
        if (attackAnimTime > 0 && !dead) {
            double total = attackAnimHeavy ? HEAVY_ANIM : LIGHT_ANIM;
            double elapsed = Math.max(0, total - attackAnimTime);
            if (attackAnimHeavy) {
                return "player_hvy_" + facingName() + "_" + Math.min(3, (int) (elapsed / (total / 4)));
            }
            return "player_atk_" + facingName() + "_" + Math.min(2, (int) (elapsed / (total / 3)));
        }
        int frame = moving ? new int[]{0, 1, 0, 2}[(int) (animTime * 8) % 4] : 0;
        return "player_" + facingName() + "_" + frame;
    }

    @Override
    public double getSpriteWidth() {
        return 56.0 / 48.0;
    }

    @Override
    public double getSpriteHeight() {
        return 56.0 / 48.0;
    }

    @Override
    public double getLightRadius() {
        return GameConfig.TORCH_RADIUS;
    }
}
