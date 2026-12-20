package com.goldengate.logic;

import com.goldengate.config.GameConfig;
import com.goldengate.exception.MapLoadException;
import com.goldengate.model.Altar;
import com.goldengate.model.Chest;
import com.goldengate.model.Crystal;
import com.goldengate.model.Difficulty;
import com.goldengate.model.Effect;
import com.goldengate.model.Enemy;
import com.goldengate.model.GameObject;
import com.goldengate.model.GoldenGate;
import com.goldengate.model.Hazard;
import com.goldengate.model.Hydra;
import com.goldengate.model.InputState;
import com.goldengate.model.Interactable;
import com.goldengate.model.Inventory;
import com.goldengate.model.ItemType;
import com.goldengate.model.KeyType;
import com.goldengate.model.Player;
import com.goldengate.model.StatType;
import com.goldengate.model.TileMap;
import com.goldengate.model.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Seluruh keadaan satu permainan: peta, pemain, musuh, objek, skor, waktu, nyawa, dan aturan
 * kematian. Kelas ini tidak menggambar apa pun; view membacanya dan controller mengirim
 * input ke sini. Method publik disinkronkan karena game loop dan EDT Swing mengaksesnya.
 */
public class GameWorld implements World {

    public enum Stage { EXPLORE, BOSS }

    public enum EventType { MINIGAME, CUTSCENE, GAME_OVER, VICTORY }

    /** Kejadian yang perlu ditangani layar (membuka minigame, cutscene, dsb). */
    public record GameEvent(EventType type, String arg, KeyType key) {
    }

    private final List<String> mapLines;
    private final String nickname;
    private final Difficulty difficulty;
    private final InputState input = new InputState();
    private final Random rng = new Random();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<GameObject> objects = new ArrayList<>();
    private final List<Interactable> interactables = new ArrayList<>();
    private final List<Hazard> hazards = new ArrayList<>();
    private final List<Effect> effects = new ArrayList<>();
    private final Deque<GameEvent> events = new ArrayDeque<>();

    private TileMap map;
    private Player player;
    private Hydra hydra;
    private long seed;
    private double playSeconds;
    private int score;
    private Stage stage = Stage.EXPLORE;
    private boolean finished;
    private boolean failed;
    private boolean dying;
    private double deathTimer;
    private String toastText = "";
    private double toastTime;
    private double resetNotice;
    private Consumer<String> soundSink = s -> { };

    public GameWorld(List<String> mapLines, Difficulty difficulty, String nickname, long seed) throws MapLoadException {
        this.mapLines = new ArrayList<>(mapLines);
        this.difficulty = difficulty;
        this.nickname = nickname;
        buildLevel(seed);
    }

    // ------------------------------------------------------------------ membangun level
    private void buildLevel(long newSeed) throws MapLoadException {
        this.seed = newSeed;
        map = TileMap.parse(mapLines);
        Random gen = new Random(newSeed);
        enemies.clear();
        objects.clear();
        interactables.clear();
        hazards.clear();
        effects.clear();
        events.clear();
        hydra = null;
        stage = Stage.EXPLORE;
        finished = false;
        failed = false;
        dying = false;
        enemies.addAll(EnemyFactory.spawnAll(map, difficulty, gen));

        int ci = 0;
        for (TileMap.Pos p : map.getChests()) {
            int n = 1 + gen.nextInt(2);
            List<ItemType> loot = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                loot.add(rollLoot(gen));
            }
            Chest c = new Chest(p.cx(), p.cy(), ci++, loot);
            objects.add(c);
            interactables.add(c);
        }
        for (KeyType k : KeyType.values()) {
            TileMap.Pos p = map.getAltars().get(k);
            Altar a = new Altar(p.cx(), p.cy(), k);
            objects.add(a);
            interactables.add(a);
        }
        TileMap.Pos mid = map.getGateTiles().get(1);
        GoldenGate gate = new GoldenGate(mid.cx(), mid.cy());
        objects.add(gate);
        interactables.add(gate);
        objects.add(new Crystal(map.getCrystal().cx(), map.getCrystal().cy() - 0.5));

        TileMap.Pos s = map.getStart();
        player = new Player(s.cx(), s.cy());
    }

    private static ItemType rollLoot(Random gen) {
        int total = 0;
        for (ItemType t : ItemType.values()) {
            total += t.getLootWeight();
        }
        int r = gen.nextInt(total);
        for (ItemType t : ItemType.values()) {
            r -= t.getLootWeight();
            if (r < 0) {
                return t;
            }
        }
        return ItemType.HEALTH_POTION;
    }

    /** Mengulang seluruh permainan dari nol: level, item, kunci, peta, skor, dan timer. */
    private void resetAll() {
        try {
            buildLevel(rng.nextLong());
        } catch (MapLoadException e) {
            throw new IllegalStateException(e);
        }
        playSeconds = 0;
        score = 0;
        resetNotice = 6;
    }

    // ------------------------------------------------------------------ update
    public synchronized void update(double dt) {
        if (finished || failed) {
            tickCosmetics(dt);
            return;
        }
        tickCosmetics(dt);
        if (!player.isDead()) {
            playSeconds += dt;
        }
        player.update(dt, this);
        for (GameObject o : objects) {
            o.update(dt, this);
        }
        for (Enemy e : new ArrayList<>(enemies)) {
            e.update(dt, this);
        }
        for (int i = hazards.size() - 1; i >= 0; i--) {
            Hazard h = hazards.get(i);
            h.update(dt, this);
            if (h.isDone()) {
                hazards.remove(i);
            }
        }
        handleDeath(dt);
        checkVictory();
    }

    private void tickCosmetics(double dt) {
        for (int i = effects.size() - 1; i >= 0; i--) {
            effects.get(i).update(dt);
            if (effects.get(i).isDone()) {
                effects.remove(i);
            }
        }
        if (toastTime > 0) {
            toastTime -= dt;
        }
        if (resetNotice > 0) {
            resetNotice -= dt;
        }
    }

    private void handleDeath(double dt) {
        if (!player.isDead()) {
            dying = false;
            return;
        }
        if (!dying) {
            dying = true;
            deathTimer = 1.6;
            playSound("death");
            hazards.clear();
            return;
        }
        deathTimer -= dt;
        if (deathTimer > 0) {
            return;
        }
        dying = false;
        player.loseLife();
        TileMap.Pos s = map.getStart();
        if (player.getLives() > 0) {
            player.respawn(s.cx(), s.cy());
            if (hydra != null && !hydra.isDead()) {
                hydra.resetCurrentPhase();
            }
            toast("Kamu mati! Kembali ke pintu masuk. Sisa nyawa: " + player.getLives());
        } else if (stage == Stage.EXPLORE) {
            resetAll();
            toast("Nyawa habis! Semua level, item, kunci, skor, dan timer di-reset.");
        } else {
            failed = true;
            events.add(new GameEvent(EventType.GAME_OVER, "", null));
        }
    }

    private void checkVictory() {
        if (hydra != null && hydra.isDead() && !finished) {
            finished = true;
            score += Scoring.finishBonus(playSeconds, difficulty);
            events.add(new GameEvent(EventType.CUTSCENE, "crystal_break", null));
            events.add(new GameEvent(EventType.CUTSCENE, "ending", null));
            events.add(new GameEvent(EventType.VICTORY, "", null));
        }
    }

    // ------------------------------------------------------------------ input dari controller
    public synchronized void leftClick(double worldX, double worldY) {
        if (player.isDead()) {
            return;
        }
        Interactable target = interactableAt(worldX, worldY);
        if (target != null) {
            target.interact(player, this);
        } else {
            player.tryLightAttack(this);
        }
    }

    public synchronized void rightClick() {
        player.tryHeavyAttack(this);
    }

    /** Tombol E. */
    public synchronized boolean interact() {
        Interactable t = nearestInteractable();
        if (t == null) {
            return false;
        }
        t.interact(player, this);
        return true;
    }

    /** Tombol 2 / 3 (slot hotbar 0 / 1). */
    public synchronized boolean useHotbar(int slot) {
        Inventory inv = player.getInventory();
        if (slot < 0 || slot > 1) {
            return false;
        }
        ItemType t = inv.getHotbar(slot);
        if (t == null) {
            toast("Slot kosong. Atur potion lewat menu Tab.");
            return false;
        }
        if (inv.count(t) <= 0) {
            toast("Tidak ada " + t.getLabel() + " lagi.");
            playSound("error");
            return false;
        }
        return player.usePotion(t, this);
    }

    public synchronized boolean upgrade(StatType s) {
        boolean ok = player.upgrade(s);
        if (ok) {
            playSound("levelup");
            addEffect(new Effect(Effect.Kind.TEXT, player.getX(), player.getY() - 0.7, 1.0, s.getLabel() + " naik!", 0xFFE066));
        } else {
            playSound("error");
        }
        return ok;
    }

    private Interactable interactableAt(double wx, double wy) {
        Interactable best = null;
        double bestD = 1e9;
        for (Interactable i : interactables) {
            if (!i.canInteract(player)) {
                continue;
            }
            double reachX = i instanceof GoldenGate ? 1.6 : 0.8;
            double reachY = i instanceof GoldenGate ? 0.8 : 0.8;
            if (Math.abs(i.getX() - wx) > reachX || Math.abs(i.getY() - wy) > reachY) {
                continue;
            }
            double pd = Math.hypot(i.getX() - player.getX(), i.getY() - player.getY());
            if (pd <= i.getInteractRange() && pd < bestD) {
                best = i;
                bestD = pd;
            }
        }
        return best;
    }

    /** Objek interaktif terdekat dalam jangkauan (untuk tombol E dan petunjuk di layar). */
    public synchronized Interactable nearestInteractable() {
        Interactable best = null;
        double bestD = 1e9;
        for (Interactable i : interactables) {
            if (!i.canInteract(player)) {
                continue;
            }
            double d = Math.hypot(i.getX() - player.getX(), i.getY() - player.getY());
            if (d <= i.getInteractRange() && d < bestD) {
                best = i;
                bestD = d;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------ World (dipakai model)
    @Override
    public TileMap getMap() {
        return map;
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public InputState getInput() {
        return input;
    }

    @Override
    public Random rng() {
        return rng;
    }

    @Override
    public Difficulty getDifficulty() {
        return difficulty;
    }

    @Override
    public List<Enemy> getEnemies() {
        return enemies;
    }

    @Override
    public boolean moveEntity(GameObject obj, double dx, double dy) {
        boolean moved = false;
        double hw = obj.getW() / 2;
        double hh = obj.getH() / 2;
        if (dx != 0) {
            double applied = tryAxis(obj, dx, 0, hw, hh);
            if (applied != 0) {
                obj.setPosition(obj.getX() + applied, obj.getY());
                moved = true;
            }
        }
        if (dy != 0) {
            double applied = tryAxis(obj, 0, dy, hw, hh);
            if (applied != 0) {
                obj.setPosition(obj.getX(), obj.getY() + applied);
                moved = true;
            }
        }
        return moved;
    }

    private double tryAxis(GameObject obj, double dx, double dy, double hw, double hh) {
        for (double f : new double[]{1.0, 0.5, 0.25}) {
            double nx = obj.getX() + dx * f;
            double ny = obj.getY() + dy * f;
            if (!collides(nx, ny, hw, hh) && !blockedByBoss(obj, nx, ny)) {
                return (dx + dy) * f;
            }
        }
        return 0;
    }

    private boolean collides(double cx, double cy, double hw, double hh) {
        int x0 = (int) Math.floor(cx - hw);
        int x1 = (int) Math.floor(cx + hw);
        int y0 = (int) Math.floor(cy - hh);
        int y1 = (int) Math.floor(cy + hh);
        for (int ty = y0; ty <= y1; ty++) {
            for (int tx = x0; tx <= x1; tx++) {
                if (map.isSolid(tx, ty)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean blockedByBoss(GameObject obj, double nx, double ny) {
        if (hydra == null || hydra.isDead() || obj == hydra) {
            return false;
        }
        double nd = Math.hypot(nx - hydra.getX(), ny - hydra.getY());
        double cd = Math.hypot(obj.getX() - hydra.getX(), obj.getY() - hydra.getY());
        return nd < 1.15 && nd < cd;
    }

    @Override
    public void addHazard(Hazard hazard) {
        hazards.add(hazard);
    }

    @Override
    public void addEffect(Effect effect) {
        effects.add(effect);
    }

    @Override
    public void playSound(String name) {
        soundSink.accept(name);
    }

    @Override
    public void toast(String message) {
        toastText = message;
        toastTime = 3.2;
    }

    @Override
    public void resolvePlayerAttack(double angle, double range, double arcDeg, int damage, boolean heavy) {
        Player p = player;
        double half = Math.toRadians(arcDeg) / 2;
        for (Enemy e : new ArrayList<>(enemies)) {
            if (e.isDead()) {
                continue;
            }
            double dx = e.getX() - p.getX();
            double dy = e.getY() - p.getY();
            double dist = Math.hypot(dx, dy);
            if (dist - e.getHitRadius() > range) {
                continue;
            }
            if (dist > 0.5) {
                double diff = Math.atan2(Math.sin(Math.atan2(dy, dx) - angle), Math.cos(Math.atan2(dy, dx) - angle));
                if (Math.abs(diff) > half) {
                    continue;
                }
            }
            if (!e.isBoss() && !map.lineClear(p.getX(), p.getY(), e.getX(), e.getY())) {
                continue;
            }
            if (!e.takeDamage(damage)) {
                if (e.isBoss()) {
                    addEffect(new Effect(Effect.Kind.TEXT, e.getX(), e.getY() - 1.2, 0.7, "KEBAL", 0xAAAAAA));
                }
                continue;
            }
            playSound("hit");
            addEffect(new Effect(Effect.Kind.TEXT, e.getX(), e.getY() - (e.isBoss() ? 1.2 : 0.6), 0.7,
                    Integer.toString(damage), heavy ? 0xFFCC33 : 0xFFFFFF));
            addEffect(new Effect(Effect.Kind.SPARK, e.getX(), e.getY(), 0.2, "", 0xFFFFFF));
            if (!e.isBoss()) {
                e.knockback(this, p.getX(), p.getY(), heavy ? 0.5 : 0.25);
            }
            if (e.isDead() && !e.isBoss()) {
                onEnemyKilled(e);
            }
        }
    }

    private void onEnemyKilled(Enemy e) {
        enemies.remove(e);
        player.addXp(e.getXpReward());
        score += Scoring.award(e.getScoreReward(), difficulty);
        playSound("enemy_die");
        addEffect(new Effect(Effect.Kind.TEXT, e.getX(), e.getY() - 0.9, 1.0, "+" + e.getXpReward() + " XP", 0xFFE066));
        com.goldengate.model.Material drop = com.goldengate.model.Material.forEnemy(e.getKind());
        if (drop != null && rng.nextDouble() < drop.getDropChance()) {
            player.addMaterial(drop, 1);
            addEffect(new Effect(Effect.Kind.TEXT, e.getX(), e.getY() - 0.4, 1.2, "+1 " + drop.getLabel(), 0x9FE8FF));
        }
    }

    /** Membuat item dari resep ke-{@code index} (menu Tab). */
    public synchronized boolean craft(int index) {
        if (index < 0 || index >= Crafting.RECIPES.size() || player.isDead()) {
            return false;
        }
        Crafting.Recipe r = Crafting.RECIPES.get(index);
        try {
            if (!Crafting.craft(player, r)) {
                toast("Bahan untuk " + r.name() + " belum cukup.");
                playSound("error");
                return false;
            }
        } catch (com.goldengate.exception.InventoryFullException ex) {
            toast("Tas penuh! Buang atau pakai item dulu.");
            playSound("error");
            return false;
        }
        toast(r.name() + " berhasil dibuat.");
        playSound("levelup");
        return true;
    }

    @Override
    public void requestMinigame(KeyType key) {
        events.add(new GameEvent(EventType.MINIGAME, key.name(), key));
    }

    /** Dipanggil layar setelah pemain menyelesaikan minigame. */
    public synchronized void grantKey(KeyType key) {
        if (player.hasKey(key)) {
            return;
        }
        player.addKey(key);
        score += Scoring.award(GameConfig.KEY_SCORE, difficulty);
        playSound("key");
        toast("Kunci " + key.getLabel() + " didapatkan! (" + player.getKeys().size() + "/3)");
    }

    @Override
    public void openGate() {
        if (map.isGateOpen()) {
            return;
        }
        map.setGateOpen(true);
        player.restoreLives();
        stage = Stage.BOSS;
        spawnHydra();
        playSound("gate_open");
        toast("THE GOLDEN GATE terbuka! Nyawa pulih ke 3.");
        events.add(new GameEvent(EventType.CUTSCENE, "hydra_intro", null));
    }

    private void spawnHydra() {
        TileMap.Pos b = map.getBoss();
        hydra = new Hydra(b.cx(), b.cy() + 0.5, difficulty, this);
        enemies.add(hydra);
    }

    @Override
    public void onHydraHeadCut(int headsLeft) {
        hazards.clear();
        score += Scoring.award(GameConfig.HYDRA_HEAD_SCORE, difficulty);
        if (headsLeft > 0) {
            toast("Satu kepala Hydra terpotong! Sisa kepala: " + headsLeft);
        } else {
            toast("Kepala terakhir Hydra terpotong!");
        }
    }

    // ------------------------------------------------------------------ simpan / muat
    public synchronized SaveData snapshot() {
        SaveData d = new SaveData();
        d.nickname = nickname;
        d.difficulty = difficulty;
        d.seed = seed;
        d.playSeconds = playSeconds;
        d.score = score;
        d.lives = player.getLives();
        for (StatType s : StatType.values()) {
            d.levels[s.ordinal()] = player.getLevel(s);
        }
        d.xp = player.getXp();
        for (com.goldengate.model.Material m : com.goldengate.model.Material.values()) {
            d.materials[m.ordinal()] = player.getMaterial(m);
        }
        d.health = Math.max(1, player.getHealth());
        d.stamina = player.getStamina();
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            d.slotType[i] = inv.get(i).isEmpty() ? null : inv.get(i).getType();
            d.slotCount[i] = inv.get(i).getCount();
        }
        d.hotbar[0] = inv.getHotbar(0);
        d.hotbar[1] = inv.getHotbar(1);
        d.keys.addAll(player.getKeys());
        d.gateOpen = map.isGateOpen();
        d.px = player.getX();
        d.py = player.getY();
        java.util.Set<Integer> alive = new java.util.HashSet<>();
        for (Enemy e : enemies) {
            if (e.getSpawnIndex() >= 0) {
                alive.add(e.getSpawnIndex());
            }
        }
        List<Integer> allSpawned = new ArrayList<>();
        Random gen = new Random(seed);
        List<Enemy> original = EnemyFactory.spawnAll(map, difficulty, gen);
        for (Enemy e : original) {
            allSpawned.add(e.getSpawnIndex());
        }
        for (int idx : allSpawned) {
            if (!alive.contains(idx)) {
                d.killed.add(idx);
            }
        }
        for (GameObject o : objects) {
            if (o instanceof Chest c && c.isOpened()) {
                d.chestsOpened.add(c.getIndex());
            }
        }
        if (hydra != null) {
            d.hydraHeads = hydra.getHeadsLeft();
            d.hydraHp = hydra.getHealth();
        } else {
            d.hydraHeads = 3;
            d.hydraHp = 0;
        }
        return d;
    }

    /** Menerapkan data simpanan ke dunia yang baru dibuat dengan seed yang sama. */
    public synchronized void applySave(SaveData s) {
        playSeconds = s.playSeconds;
        score = s.score;
        for (StatType st : StatType.values()) {
            player.setLevel(st, s.levels[st.ordinal()]);
        }
        player.setXp(s.xp);
        for (com.goldengate.model.Material m : com.goldengate.model.Material.values()) {
            player.setMaterial(m, s.materials[m.ordinal()]);
        }
        player.setLives(s.lives);
        player.setHealth(s.health);
        player.setStamina(s.stamina);
        Inventory inv = player.getInventory();
        inv.clear();
        for (int i = 0; i < inv.size(); i++) {
            inv.setSlot(i, s.slotType[i], s.slotCount[i]);
        }
        inv.assignHotbar(0, s.hotbar[0]);
        inv.assignHotbar(1, s.hotbar[1]);
        for (KeyType k : s.keys) {
            player.addKey(k);
        }
        enemies.removeIf(e -> s.killed.contains(e.getSpawnIndex()));
        for (GameObject o : objects) {
            if (o instanceof Chest c && s.chestsOpened.contains(c.getIndex())) {
                c.markOpened();
            }
        }
        if (s.gateOpen) {
            map.setGateOpen(true);
            stage = Stage.BOSS;
            spawnHydra();
            hydra.restore(s.hydraHeads, s.hydraHp);
        }
        player.setPosition(s.px, s.py);
    }

    // ------------------------------------------------------------------ getter
    public synchronized GameEvent pollEvent() {
        return events.poll();
    }

    public synchronized boolean hasEvents() {
        return !events.isEmpty();
    }

    public void setSoundSink(Consumer<String> sink) {
        this.soundSink = sink == null ? s -> { } : sink;
    }

    public List<GameObject> getObjects() {
        return objects;
    }

    public List<Hazard> getHazards() {
        return hazards;
    }

    public List<Effect> getEffects() {
        return effects;
    }

    public Hydra getHydra() {
        return hydra;
    }

    public String getNickname() {
        return nickname;
    }

    public int getScore() {
        return score;
    }

    public double getPlaySeconds() {
        return playSeconds;
    }

    public Stage getStage() {
        return stage;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isFailed() {
        return failed;
    }

    public boolean isDying() {
        return dying;
    }

    public long getSeed() {
        return seed;
    }

    public String getToast() {
        return toastTime > 0 ? toastText : "";
    }

    public double getToastAlpha() {
        return Math.max(0, Math.min(1, toastTime / 0.6));
    }

    public double getResetNotice() {
        return resetNotice;
    }
}
