package com.goldengate.logic;

import com.goldengate.exception.SaveFileException;
import com.goldengate.model.Difficulty;
import com.goldengate.model.ItemType;
import com.goldengate.model.KeyType;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.CRC32;

/**
 * Simpan dan lanjutkan lewat berkas .properties, satu berkas per nickname. Berkas dijaga
 * dengan checksum CRC32 sehingga berkas yang rusak atau diubah manual terdeteksi.
 */
public class SaveManager {

    private static final String VERSION = "1";
    private final Path dir;

    public SaveManager(Path dir) {
        this.dir = dir;
    }

    public Path getDir() {
        return dir;
    }

    public static String fileNameFor(String nickname) {
        return nickname.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "_") + ".properties";
    }

    public Path pathFor(String nickname) {
        return dir.resolve(fileNameFor(nickname));
    }

    public boolean exists(String nickname) {
        return Files.isRegularFile(pathFor(nickname));
    }

    public void delete(String nickname) {
        try {
            Files.deleteIfExists(pathFor(nickname));
        } catch (IOException ignored) {
            // gagal menghapus berkas simpanan tidak boleh mengganggu game
        }
    }

    // ------------------------------------------------------------------ tulis
    public void save(SaveData d) throws SaveFileException {
        if (d.nickname == null || d.nickname.isBlank()) {
            throw new SaveFileException("Nickname kosong, data tidak bisa disimpan.");
        }
        Properties p = toProperties(d);
        List<String> keys = new ArrayList<>(p.stringPropertyNames());
        Collections.sort(keys);
        try {
            Files.createDirectories(dir);
            Path tmp = dir.resolve(fileNameFor(d.nickname) + ".tmp");
            try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                w.write("# THE GOLDEN GATE - berkas simpanan. Jangan diubah manual (ada checksum).\n");
                for (String k : keys) {
                    w.write(k + "=" + p.getProperty(k) + "\n");
                }
                w.write("check=" + checksum(p) + "\n");
            }
            Files.move(tmp, pathFor(d.nickname), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new SaveFileException("Gagal menulis berkas simpanan: " + e.getMessage(), e);
        }
    }

    private Properties toProperties(SaveData d) {
        Properties p = new Properties();
        p.setProperty("version", VERSION);
        p.setProperty("nickname", d.nickname);
        p.setProperty("difficulty", d.difficulty.name());
        p.setProperty("seed", Long.toString(d.seed));
        p.setProperty("playSeconds", Double.toString(d.playSeconds));
        p.setProperty("score", Integer.toString(d.score));
        p.setProperty("lives", Integer.toString(d.lives));
        p.setProperty("level.health", Integer.toString(d.levels[0]));
        p.setProperty("level.stamina", Integer.toString(d.levels[1]));
        p.setProperty("level.damage", Integer.toString(d.levels[2]));
        p.setProperty("xp", Integer.toString(d.xp));
        StringBuilder mats = new StringBuilder();
        for (int i = 0; i < d.materials.length; i++) {
            mats.append(i > 0 ? "," : "").append(d.materials[i]);
        }
        p.setProperty("materials", mats.toString());
        p.setProperty("health", Integer.toString(d.health));
        p.setProperty("stamina", Double.toString(d.stamina));
        for (int i = 0; i < d.slotType.length; i++) {
            p.setProperty("slot." + i, d.slotType[i] == null ? "NONE:0" : d.slotType[i].name() + ":" + d.slotCount[i]);
        }
        for (int i = 0; i < d.hotbar.length; i++) {
            p.setProperty("hotbar." + i, d.hotbar[i] == null ? "NONE" : d.hotbar[i].name());
        }
        StringBuilder ks = new StringBuilder();
        for (KeyType k : d.keys) {
            ks.append(ks.length() > 0 ? "," : "").append(k.name());
        }
        p.setProperty("keys", ks.toString());
        p.setProperty("gateOpen", Boolean.toString(d.gateOpen));
        p.setProperty("pos.x", Double.toString(d.px));
        p.setProperty("pos.y", Double.toString(d.py));
        p.setProperty("killed", join(d.killed));
        p.setProperty("chestsOpened", join(d.chestsOpened));
        p.setProperty("hydra.heads", Integer.toString(d.hydraHeads));
        p.setProperty("hydra.hp", Integer.toString(d.hydraHp));
        p.setProperty("savedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return p;
    }

    private static String join(Set<Integer> s) {
        StringBuilder b = new StringBuilder();
        for (int v : s) {
            b.append(b.length() > 0 ? "," : "").append(v);
        }
        return b.toString();
    }

    private static String checksum(Properties p) {
        List<String> keys = new ArrayList<>(p.stringPropertyNames());
        keys.remove("check");
        Collections.sort(keys);
        CRC32 crc = new CRC32();
        for (String k : keys) {
            crc.update((k + "=" + p.getProperty(k) + "\n").getBytes(StandardCharsets.UTF_8));
        }
        return Long.toHexString(crc.getValue());
    }

    // ------------------------------------------------------------------ baca
    public SaveData load(String nickname) throws SaveFileException {
        Path path = pathFor(nickname);
        if (!Files.isRegularFile(path)) {
            throw new SaveFileException("Belum ada data simpanan untuk \"" + nickname + "\".");
        }
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException | IllegalArgumentException e) {
            throw new SaveFileException("Berkas simpanan tidak bisa dibaca (rusak).", e);
        }
        String stored = p.getProperty("check");
        if (stored == null || !stored.equals(checksum(p))) {
            throw new SaveFileException("Berkas simpanan rusak atau sudah diubah manual (checksum tidak cocok).");
        }
        try {
            return parse(p);
        } catch (RuntimeException e) {
            throw new SaveFileException("Isi berkas simpanan tidak lengkap atau salah format: " + e.getMessage(), e);
        }
    }

    private static String req(Properties p, String k) {
        String v = p.getProperty(k);
        if (v == null) {
            throw new IllegalArgumentException("kunci '" + k + "' hilang");
        }
        return v;
    }

    private SaveData parse(Properties p) {
        if (!VERSION.equals(req(p, "version"))) {
            throw new IllegalArgumentException("versi berkas tidak didukung");
        }
        SaveData d = new SaveData();
        d.nickname = req(p, "nickname");
        d.difficulty = Difficulty.valueOf(req(p, "difficulty"));
        d.seed = Long.parseLong(req(p, "seed"));
        d.playSeconds = Double.parseDouble(req(p, "playSeconds"));
        d.score = Integer.parseInt(req(p, "score"));
        d.lives = Integer.parseInt(req(p, "lives"));
        d.levels[0] = Integer.parseInt(req(p, "level.health"));
        d.levels[1] = Integer.parseInt(req(p, "level.stamina"));
        d.levels[2] = Integer.parseInt(req(p, "level.damage"));
        d.xp = Integer.parseInt(req(p, "xp"));
        String ms = p.getProperty("materials", "");
        if (!ms.isBlank()) {
            String[] parts = ms.split(",");
            for (int i = 0; i < Math.min(parts.length, d.materials.length); i++) {
                d.materials[i] = Math.max(0, Integer.parseInt(parts[i].trim()));
            }
        }
        d.health = Integer.parseInt(req(p, "health"));
        d.stamina = Double.parseDouble(req(p, "stamina"));
        for (int i = 0; i < d.slotType.length; i++) {
            String[] parts = req(p, "slot." + i).split(":");
            d.slotType[i] = "NONE".equals(parts[0]) ? null : ItemType.valueOf(parts[0]);
            d.slotCount[i] = Integer.parseInt(parts[1]);
        }
        for (int i = 0; i < d.hotbar.length; i++) {
            String v = req(p, "hotbar." + i);
            d.hotbar[i] = "NONE".equals(v) ? null : ItemType.valueOf(v);
        }
        for (String k : req(p, "keys").split(",")) {
            if (!k.isBlank()) {
                d.keys.add(KeyType.valueOf(k.trim()));
            }
        }
        d.gateOpen = Boolean.parseBoolean(req(p, "gateOpen"));
        d.px = Double.parseDouble(req(p, "pos.x"));
        d.py = Double.parseDouble(req(p, "pos.y"));
        d.killed = parseSet(req(p, "killed"));
        d.chestsOpened = parseSet(req(p, "chestsOpened"));
        d.hydraHeads = Integer.parseInt(req(p, "hydra.heads"));
        d.hydraHp = Integer.parseInt(req(p, "hydra.hp"));
        d.savedAt = p.getProperty("savedAt", "");
        for (int l : d.levels) {
            if (l < 1 || l > 5) {
                throw new IllegalArgumentException("level di luar jangkauan");
            }
        }
        if (d.lives < 1 || d.lives > 3 || d.playSeconds < 0 || d.score < 0) {
            throw new IllegalArgumentException("nilai di luar jangkauan");
        }
        return d;
    }

    private static Set<Integer> parseSet(String s) {
        Set<Integer> out = new TreeSet<>();
        for (String t : s.split(",")) {
            if (!t.isBlank()) {
                out.add(Integer.parseInt(t.trim()));
            }
        }
        return out;
    }
}
