package com.goldengate.view;

import com.goldengate.config.GameConfig;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** Menu Esc: lanjutkan, simpan, volume musik/efek, dan keluar ke menu utama. */
public class PauseOverlay {

    private final Rectangle resume = new Rectangle(500, 210, 280, 48);
    private final Rectangle save = new Rectangle(500, 270, 280, 48);
    private final Rectangle music = new Rectangle(500, 360, 280, 18);
    private final Rectangle sfx = new Rectangle(500, 420, 280, 18);
    private final Rectangle quit = new Rectangle(500, 490, 280, 48);
    private final Runnable onResume;
    private final Runnable onSave;
    private final Runnable onQuit;
    private int hover = -1;

    public PauseOverlay(Runnable onResume, Runnable onSave, Runnable onQuit) {
        this.onResume = onResume;
        this.onSave = onSave;
        this.onQuit = onQuit;
    }

    private void button(Graphics2D g, Rectangle r, String text, boolean hot) {
        g.setColor(hot ? Theme.PANEL_LIGHT : Theme.PANEL);
        g.fillRect(r.x, r.y, r.width, r.height);
        g.setColor(hot ? Theme.GOLD : Theme.GOLD_DARK);
        g.drawRect(r.x, r.y, r.width, r.height);
        g.setFont(Theme.ui(19));
        Theme.centered(g, text, r.x + r.width / 2, r.y + 31, hot ? Theme.GOLD : Theme.TEXT);
    }

    private void slider(Graphics2D g, Rectangle r, String label, int value) {
        g.setFont(Theme.ui(15));
        Theme.shadow(g, label + ": " + value + "%", r.x, r.y - 8, Theme.TEXT);
        g.setColor(new Color(30, 26, 52));
        g.fillRect(r.x, r.y, r.width, r.height);
        g.setColor(Theme.GOLD);
        g.fillRect(r.x, r.y, r.width * value / 100, r.height);
        g.setColor(Theme.GOLD_DARK);
        g.drawRect(r.x, r.y, r.width, r.height);
    }

    public void render(Graphics2D g) {
        Theme.smooth(g);
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, GameConfig.VIEW_W, GameConfig.VIEW_H);
        Theme.panel(g, 440, 120, 400, 450);
        g.setFont(Theme.title(38));
        Theme.centered(g, "JEDA", GameConfig.VIEW_W / 2, 175, Theme.GOLD);
        button(g, resume, "Lanjutkan", hover == 0);
        button(g, save, "Simpan Permainan", hover == 1);
        slider(g, music, "Musik", Audio.get().getMusicVolume());
        slider(g, sfx, "Efek Suara", Audio.get().getSfxVolume());
        button(g, quit, "Keluar ke Menu Utama", hover == 4);
        Theme.pixel(g);
    }

    public void onMove(int x, int y) {
        hover = resume.contains(x, y) ? 0 : save.contains(x, y) ? 1 : quit.contains(x, y) ? 4 : -1;
    }

    public void onPress(int x, int y) {
        if (resume.contains(x, y)) {
            onResume.run();
        } else if (save.contains(x, y)) {
            onSave.run();
        } else if (quit.contains(x, y)) {
            onQuit.run();
        } else {
            onDrag(x, y);
        }
    }

    public void onDrag(int x, int y) {
        if (music.contains(x, y) || (y >= music.y - 6 && y <= music.y + music.height + 6 && x >= music.x - 4 && x <= music.x + music.width + 4)) {
            Audio.get().setMusicVolume((int) Math.round((x - music.x) * 100.0 / music.width));
        } else if (y >= sfx.y - 6 && y <= sfx.y + sfx.height + 6 && x >= sfx.x - 4 && x <= sfx.x + sfx.width + 4) {
            Audio.get().setSfxVolume((int) Math.round((x - sfx.x) * 100.0 / sfx.width));
        }
    }

    public void onRelease() {
        Audio.get().saveSettings();
        Audio.get().sfx("click");
    }
}
