package com.goldengate.model;

import com.goldengate.exception.MapLoadException;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Peta dungeon berbasis tile yang dibaca dari berkas teks.
 * <pre>
 * #  dinding        .  lantai          ,  lantai ruang boss   P  pintu masuk (start)
 * G  pintu emas     S/L/W altar Socrates/Plato/Pythagoras      C  peti
 * M  titik spawn    T  obor dinding    B  titik Hydra          X  Kristal Mana
 * </pre>
 */
public class TileMap {

    /** Koordinat tile. */
    public record Pos(int x, int y) {
        public double cx() {
            return x + 0.5;
        }

        public double cy() {
            return y + 0.5;
        }
    }

    private final int width;
    private final int height;
    private final char[][] raw;
    private final boolean[][] solid;
    private final boolean[][] bossRoom;
    private final List<Pos> spawns = new ArrayList<>();
    private final List<Pos> chests = new ArrayList<>();
    private final List<Pos> torches = new ArrayList<>();
    private final List<Pos> gateTiles = new ArrayList<>();
    private final Map<KeyType, Pos> altars = new EnumMap<>(KeyType.class);
    private Pos start;
    private Pos boss;
    private Pos crystal;
    private boolean gateOpen;
    private int bossMinX = Integer.MAX_VALUE;
    private int bossMaxX = -1;
    private int bossMaxY = -1;
    private int bossMinY = Integer.MAX_VALUE;

    private TileMap(int w, int h) {
        this.width = w;
        this.height = h;
        this.raw = new char[h][w];
        this.solid = new boolean[h][w];
        this.bossRoom = new boolean[h][w];
    }

    /** Membaca peta dari daftar baris. Baris berawalan '@' adalah metadata dan diabaikan. */
    public static TileMap parse(List<String> lines) throws MapLoadException {
        List<String> rows = new ArrayList<>();
        for (String l : lines) {
            if (l.startsWith("@") || l.isBlank()) {
                continue;
            }
            rows.add(l.stripTrailing());
        }
        if (rows.isEmpty()) {
            throw new MapLoadException("Berkas peta kosong.");
        }
        int w = rows.get(0).length();
        for (int y = 0; y < rows.size(); y++) {
            if (rows.get(y).length() != w) {
                throw new MapLoadException("Baris peta ke-" + (y + 1) + " tidak sama panjang dengan baris pertama.");
            }
        }
        TileMap m = new TileMap(w, rows.size());
        for (int y = 0; y < m.height; y++) {
            for (int x = 0; x < w; x++) {
                char c = rows.get(y).charAt(x);
                if ("#.,PGSLWCMTBX".indexOf(c) < 0) {
                    throw new MapLoadException("Karakter tidak dikenal '" + c + "' di baris " + (y + 1) + ", kolom " + (x + 1) + ".");
                }
                m.raw[y][x] = c;
                m.register(c, x, y);
            }
        }
        m.validate();
        return m;
    }

    private void register(char c, int x, int y) {
        Pos p = new Pos(x, y);
        switch (c) {
            case '#', 'T', 'X', 'C', 'S', 'L', 'W', 'G' -> solid[y][x] = true;
            default -> solid[y][x] = false;
        }
        switch (c) {
            case 'P' -> start = p;
            case 'G' -> gateTiles.add(p);
            case 'C' -> chests.add(p);
            case 'M' -> spawns.add(p);
            case 'T' -> torches.add(p);
            case 'B' -> boss = p;
            case 'X' -> crystal = p;
            case 'S' -> altars.put(KeyType.SOCRATES, p);
            case 'L' -> altars.put(KeyType.PLATO, p);
            case 'W' -> altars.put(KeyType.PYTHAGORAS, p);
            default -> { }
        }
        if (c == ',' || c == 'B' || c == 'X') {
            bossRoom[y][x] = true;
            bossMinX = Math.min(bossMinX, x);
            bossMaxX = Math.max(bossMaxX, x);
            bossMinY = Math.min(bossMinY, y);
            bossMaxY = Math.max(bossMaxY, y);
        }
    }

    private void validate() throws MapLoadException {
        if (start == null) {
            throw new MapLoadException("Peta tidak punya titik mulai 'P'.");
        }
        if (gateTiles.size() != 3) {
            throw new MapLoadException("Pintu emas 'G' harus tepat 3 petak (ditemukan " + gateTiles.size() + ").");
        }
        if (altars.size() != 3) {
            throw new MapLoadException("Peta harus punya altar S, L, dan W masing-masing satu.");
        }
        if (boss == null || crystal == null) {
            throw new MapLoadException("Peta harus punya titik Hydra 'B' dan Kristal Mana 'X'.");
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public char rawAt(int x, int y) {
        return inBounds(x, y) ? raw[y][x] : '#';
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    public boolean isSolid(int x, int y) {
        if (!inBounds(x, y)) {
            return true;
        }
        if (raw[y][x] == 'G') {
            return !gateOpen;
        }
        return solid[y][x];
    }

    /** Hanya dinding bangunan (bukan objek) - dipakai renderer untuk memilih tekstur. */
    public boolean isWallLike(int x, int y) {
        char c = rawAt(x, y);
        return c == '#' || c == 'T';
    }

    public boolean isBossTile(int x, int y) {
        return inBounds(x, y) && bossRoom[y][x];
    }

    public boolean isInBossRoom(double wx, double wy) {
        return wx >= bossMinX && wx <= bossMaxX + 1 && wy >= bossMinY && wy <= bossMaxY + 1;
    }

    /** Bebas dari penghalang antara dua titik (sampel tiap 0,2 tile). */
    public boolean lineClear(double x1, double y1, double x2, double y2) {
        double d = Math.hypot(x2 - x1, y2 - y1);
        int steps = Math.max(1, (int) Math.ceil(d / 0.2));
        for (int i = 1; i < steps; i++) {
            double t = (double) i / steps;
            if (isSolid((int) Math.floor(x1 + (x2 - x1) * t), (int) Math.floor(y1 + (y2 - y1) * t))) {
                return false;
            }
        }
        return true;
    }

    public boolean isGateOpen() {
        return gateOpen;
    }

    public void setGateOpen(boolean open) {
        this.gateOpen = open;
    }

    public List<Pos> getSpawns() {
        return spawns;
    }

    public List<Pos> getChests() {
        return chests;
    }

    public List<Pos> getTorches() {
        return torches;
    }

    public List<Pos> getGateTiles() {
        return gateTiles;
    }

    public Map<KeyType, Pos> getAltars() {
        return altars;
    }

    public Pos getStart() {
        return start;
    }

    public Pos getBoss() {
        return boss;
    }

    public Pos getCrystal() {
        return crystal;
    }
}
