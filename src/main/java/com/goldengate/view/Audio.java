package com.goldengate.view;

import com.goldengate.config.GameConfig;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Efek suara dan musik (berkas WAV di resources/audio). Bila perangkat audio tidak ada atau error,
 * semua pemanggilan diabaikan dengan tenang sehingga game tetap jalan.
 */
public final class Audio {

    private static final Audio INSTANCE = new Audio();

    private final Map<String, byte[]> cache = new HashMap<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "audio");
        t.setDaemon(true);
        return t;
    });
    private final AtomicInteger activeSfx = new AtomicInteger();
    private volatile int musicVolume = 60;
    private volatile int sfxVolume = 80;
    private volatile boolean broken;
    private Clip music;
    private String musicName = "";
    private Path settingsFile = Path.of(GameConfig.SETTINGS_FILE);

    private Audio() {
    }

    public static Audio get() {
        return INSTANCE;
    }

    public void setSettingsFile(Path p) {
        this.settingsFile = p;
    }

    // ------------------------------------------------------------------ pengaturan
    public void loadSettings() {
        if (!Files.isRegularFile(settingsFile)) {
            return;
        }
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(settingsFile, StandardCharsets.UTF_8)) {
            p.load(r);
            musicVolume = clamp(Integer.parseInt(p.getProperty("music", "60")));
            sfxVolume = clamp(Integer.parseInt(p.getProperty("sfx", "80")));
        } catch (IOException | NumberFormatException e) {
            musicVolume = 60;
            sfxVolume = 80;
        }
    }

    public void saveSettings() {
        Properties p = new Properties();
        p.setProperty("music", Integer.toString(musicVolume));
        p.setProperty("sfx", Integer.toString(sfxVolume));
        try (Writer w = Files.newBufferedWriter(settingsFile, StandardCharsets.UTF_8)) {
            p.store(w, "Pengaturan THE GOLDEN GATE");
        } catch (IOException ignored) {
            // pengaturan tidak tersimpan; tidak fatal
        }
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }

    public int getMusicVolume() {
        return musicVolume;
    }

    public int getSfxVolume() {
        return sfxVolume;
    }

    public void setMusicVolume(int v) {
        musicVolume = clamp(v);
        worker.execute(() -> applyGain(music, musicVolume));
    }

    public void setSfxVolume(int v) {
        sfxVolume = clamp(v);
    }

    private static void applyGain(Clip clip, int volume) {
        if (clip == null) {
            return;
        }
        try {
            FloatControl c = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float db = volume <= 0 ? c.getMinimum() : (float) (20.0 * Math.log10(volume / 100.0));
            c.setValue(Math.max(c.getMinimum(), Math.min(c.getMaximum(), db)));
        } catch (RuntimeException e) {
            // kontrol volume tidak tersedia
        }
    }

    // ------------------------------------------------------------------ pemutaran
    private byte[] bytes(String name) {
        synchronized (cache) {
            byte[] b = cache.get(name);
            if (b == null) {
                try (InputStream in = Audio.class.getResourceAsStream("/audio/" + name + ".wav")) {
                    b = in == null ? new byte[0] : in.readAllBytes();
                } catch (IOException e) {
                    b = new byte[0];
                }
                cache.put(name, b);
            }
            return b;
        }
    }

    private Clip open(String name) throws Exception {
        byte[] b = bytes(name);
        if (b.length == 0) {
            return null;
        }
        try (AudioInputStream in = AudioSystem.getAudioInputStream(new BufferedInputStream(new ByteArrayInputStream(b)))) {
            Clip clip = AudioSystem.getClip();
            clip.open(in);
            return clip;
        }
    }

    public void sfx(String name) {
        if (broken || sfxVolume <= 0 || activeSfx.get() > 10) {
            return;
        }
        worker.execute(() -> {
            try {
                Clip clip = open(name);
                if (clip == null) {
                    return;
                }
                applyGain(clip, sfxVolume);
                activeSfx.incrementAndGet();
                clip.addLineListener(ev -> {
                    if (ev.getType() == LineEvent.Type.STOP) {
                        clip.close();
                        activeSfx.decrementAndGet();
                    }
                });
                clip.start();
            } catch (Exception | LinkageError e) {
                broken = true;
            }
        });
    }

    /** Memutar musik berulang; tidak memulai ulang bila musik yang sama sedang berjalan. */
    public void music(String name) {
        if (broken || name.equals(musicName)) {
            return;
        }
        musicName = name;
        worker.execute(() -> {
            try {
                stopNow();
                Clip clip = open(name);
                if (clip == null) {
                    return;
                }
                applyGain(clip, musicVolume);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                music = clip;
            } catch (Exception | LinkageError e) {
                broken = true;
            }
        });
    }

    public void stopMusic() {
        musicName = "";
        worker.execute(this::stopNow);
    }

    private void stopNow() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
    }
}
