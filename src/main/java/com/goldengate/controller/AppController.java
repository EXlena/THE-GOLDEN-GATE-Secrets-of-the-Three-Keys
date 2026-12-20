package com.goldengate.controller;

import com.goldengate.dao.PlayerProfile;
import com.goldengate.dao.Repositories;
import com.goldengate.exception.GameException;
import com.goldengate.exception.MapLoadException;
import com.goldengate.exception.SaveFileException;
import com.goldengate.logic.GameWorld;
import com.goldengate.logic.SaveData;
import com.goldengate.logic.SaveManager;
import com.goldengate.model.Difficulty;
import com.goldengate.view.CutsceneLibrary;
import com.goldengate.view.CutsceneScreen;
import com.goldengate.view.DifficultyScreen;
import com.goldengate.view.GameOverScreen;
import com.goldengate.view.GameScreen;
import com.goldengate.view.LeaderboardScreen;
import com.goldengate.view.MainMenuScreen;
import com.goldengate.view.MinigameScreen;
import com.goldengate.view.ProfileScreen;
import com.goldengate.view.Screen;
import com.goldengate.view.SettingsScreen;
import com.goldengate.view.VictoryScreen;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.List;
import java.util.Random;

/**
 * Pengatur alur antar layar (controller dalam pola MVC): profil, menu, cutscene, permainan,
 * minigame, menang/kalah. Semua perpindahan layar terjadi di thread Swing (EDT).
 */
public class AppController {

    private final JFrame frame;
    private final JPanel host = new JPanel(new BorderLayout());
    private final Repositories repos;
    private final SaveManager saves;
    private final List<String> mapLines;
    private PlayerProfile profile;
    private JComponent current;

    public AppController(JFrame frame, Repositories repos, SaveManager saves, List<String> mapLines) {
        this.frame = frame;
        this.repos = repos;
        this.saves = saves;
        this.mapLines = mapLines;
        host.setBackground(java.awt.Color.BLACK);
        frame.setContentPane(host);
    }

    public Repositories getRepos() {
        return repos;
    }

    public SaveManager getSaves() {
        return saves;
    }

    public PlayerProfile getProfile() {
        return profile;
    }

    public boolean hasSave(String nickname) {
        return saves.exists(nickname);
    }

    public void renameSave(String oldNick, String newNick) {
        if (!saves.exists(oldNick)) {
            return;
        }
        try {
            SaveData d = saves.load(oldNick);
            d.nickname = newNick;
            saves.save(d);
            saves.delete(oldNick);
        } catch (SaveFileException e) {
            saves.delete(oldNick);
        }
    }

    // ------------------------------------------------------------------ navigasi
    public void setScreen(JComponent c) {
        if (current instanceof Screen s) {
            s.onHide();
        }
        host.removeAll();
        host.add(c, BorderLayout.CENTER);
        host.revalidate();
        host.repaint();
        current = c;
        if (c instanceof Screen s) {
            s.onShow();
        }
        c.requestFocusInWindow();
    }

    public void showProfiles() {
        setScreen(new ProfileScreen(this));
    }

    public void selectProfile(PlayerProfile p) {
        this.profile = p;
        showMainMenu();
    }

    public void showMainMenu() {
        if (current instanceof GameScreen gs) {
            gs.dispose();
        }
        setScreen(new MainMenuScreen(this));
    }

    public void showDifficulty() {
        if (saves.exists(profile.nickname())) {
            int r = JOptionPane.showConfirmDialog(frame,
                    "Mulai permainan baru akan menimpa simpanan lamamu saat kamu menyimpan lagi.\nLanjutkan?",
                    "Permainan baru", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
        }
        setScreen(new DifficultyScreen(this));
    }

    public void showLeaderboard() {
        setScreen(new LeaderboardScreen(this));
    }

    public void showSettings() {
        setScreen(new SettingsScreen(this));
    }

    // ------------------------------------------------------------------ permainan
    public void startNewGame(Difficulty diff) {
        try {
            GameWorld world = new GameWorld(mapLines, diff, profile.nickname(), new Random().nextLong());
            playCutscene("intro", "music_menu", () -> showGame(world));
        } catch (MapLoadException e) {
            error("Peta tidak bisa dimuat", e);
        }
    }

    public void continueGame() {
        try {
            SaveData d = saves.load(profile.nickname());
            GameWorld world = new GameWorld(mapLines, d.difficulty, profile.nickname(), d.seed);
            world.applySave(d);
            showGame(world);
        } catch (SaveFileException e) {
            int r = JOptionPane.showConfirmDialog(frame, e.getMessage() + "\n\nHapus berkas simpanan yang rusak ini?",
                    "Simpanan bermasalah", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
            if (r == JOptionPane.YES_OPTION) {
                saves.delete(profile.nickname());
                showMainMenu();
            }
        } catch (MapLoadException e) {
            error("Peta tidak bisa dimuat", e);
        }
    }

    private void showGame(GameWorld world) {
        setScreen(new GameScreen(this, world));
    }

    public void playCutscene(String id, String music, Runnable after) {
        setScreen(new CutsceneScreen(CutsceneLibrary.get(id), music, after));
    }

    /** Menangani kejadian dari dunia game (dipanggil di EDT oleh GameScreen). */
    public void handleGameEvent(GameScreen gs, GameWorld.GameEvent ev) {
        switch (ev.type()) {
            case MINIGAME -> setScreen(new MinigameScreen(ev.key(), solved -> {
                if (solved) {
                    gs.getWorld().grantKey(ev.key());
                }
                gs.eventHandled();
                setScreen(gs);
            }));
            case CUTSCENE -> playCutscene(ev.arg(), "hydra_intro".equals(ev.arg()) ? "music_boss" : "music_menu", () -> {
                gs.eventHandled();
                setScreen(gs);
            });
            case VICTORY -> {
                GameWorld w = gs.getWorld();
                gs.dispose();
                saves.delete(w.getNickname());
                setScreen(new VictoryScreen(this, w));
            }
            case GAME_OVER -> {
                gs.dispose();
                saves.delete(gs.getWorld().getNickname());
                setScreen(new GameOverScreen(this));
            }
            default -> gs.eventHandled();
        }
    }

    public void leaveGame(GameScreen gs) {
        gs.dispose();
        showMainMenu();
    }

    private void error(String title, GameException e) {
        JOptionPane.showMessageDialog(frame, e.getMessage(), title, JOptionPane.ERROR_MESSAGE);
    }
}
