package com.goldengate.config;

/**
 * Semua konstanta keseimbangan (balance) dan tampilan game dikumpulkan di sini
 * supaya mudah diubah tanpa mencari angka yang tersebar di banyak kelas.
 * Satuan jarak adalah <b>tile</b>, satuan waktu adalah <b>detik</b>.
 */
public final class GameConfig {

    private GameConfig() {
    }

    // ---------------------------------------------------------------- tampilan
    public static final int TILE = 48;
    public static final int VIEW_W = 1280;
    public static final int VIEW_H = 720;
    public static final int UPS = 60;
    public static final double DT = 1.0 / UPS;

    // ---------------------------------------------------------------- pemain
    public static final int PLAYER_BASE_HEALTH = 100;
    public static final int PLAYER_BASE_STAMINA = 100;
    public static final int PLAYER_BASE_LIGHT = 30;
    public static final int PLAYER_BASE_HEAVY = 60;
    public static final int MAX_LEVEL = 5;
    /** Biaya XP naik dari level n ke n+1 (indeks 0 = Lv1 -> Lv2). */
    public static final int[] LEVEL_COSTS = {50, 75, 113, 169};
    public static final int HEALTH_PER_LEVEL = 20;
    public static final int STAMINA_PER_LEVEL = 15;
    public static final int LIGHT_PER_LEVEL = 5;
    public static final int HEAVY_PER_LEVEL = 10;

    public static final double WALK_SPEED = 3.0;
    public static final double SPRINT_SPEED = 5.0;
    public static final double SPRINT_COST = 15.0;
    public static final double STAMINA_REGEN = 12.0;
    public static final double STAMINA_REGEN_DELAY = 1.0;

    public static final double LIGHT_COOLDOWN = 0.45;
    public static final double LIGHT_RANGE = 1.1;
    public static final double LIGHT_ARC = 90;
    public static final double HEAVY_WINDUP = 0.25;
    public static final double HEAVY_COOLDOWN = 1.8;
    public static final double HEAVY_RANGE = 1.4;
    public static final double HEAVY_ARC = 120;
    public static final double HEAVY_STAMINA = 25;

    public static final double GUARD_MAX = 1.0;
    public static final double PARRY_COOLDOWN = 1.5;
    public static final double GUARD_MOVE_FACTOR = 0.5;
    public static final double PLAYER_INVULN = 0.5;

    public static final int MAX_LIVES = 3;
    public static final int BACKPACK_SLOTS = 9;
    public static final int STACK_MAX = 5;
    public static final int HEALTH_POTION = 50;
    public static final int STAMINA_POTION = 35;
    public static final int DAMAGE_POTION = 15;
    public static final double DAMAGE_POTION_TIME = 7.0;
    public static final int SUPER_HEALTH = 100;
    public static final int SUPER_DAMAGE = 30;
    public static final double SUPER_DAMAGE_TIME = 10.0;

    // ---------------------------------------------------------------- cahaya
    public static final double TORCH_RADIUS = 3.6;
    public static final double WALL_TORCH_RADIUS = 2.4;
    public static final double BOSS_LIGHT_RADIUS = 6.5;
    public static final int AMBIENT_DARKNESS = 255;

    // ---------------------------------------------------------------- musuh
    public static final double ENEMY_WINDUP = 0.4;
    public static final double ENEMY_COOLDOWN = 2.0;
    public static final double ENEMY_STAGGER = 0.5;

    public static final int ORC_HP = 105;
    public static final int ORC_DMG = 10;
    public static final int CRANK_HP = 105;
    public static final int CRANK_DMG = 15;
    public static final int LURKER_HP = 200;
    public static final int LURKER_DMG = 20;

    public static final int ORC_XP = 20;
    public static final int CRANK_XP = 25;
    public static final int LURKER_XP = 50;
    public static final int ORC_SCORE = 100;
    public static final int CRANK_SCORE = 150;
    public static final int LURKER_SCORE = 300;

    // ---------------------------------------------------------------- Hydra
    public static final double HYDRA_ATTACK_COOLDOWN = 3.0;
    public static final double HYDRA_TRANSITION = 2.0;
    public static final double HYDRA_RADIUS = 1.4;
    public static final int HYDRA_HEAD_SCORE = 500;

    // ---------------------------------------------------------------- skor
    public static final int KEY_SCORE = 500;
    public static final int WIN_BONUS = 2000;
    public static final int TIME_BONUS_BASE = 3600;

    // ---------------------------------------------------------------- berkas
    public static final String SAVE_DIR = "saves";
    public static final String DB_CONFIG = "db.properties";
    public static final String SETTINGS_FILE = "settings.properties";
}
