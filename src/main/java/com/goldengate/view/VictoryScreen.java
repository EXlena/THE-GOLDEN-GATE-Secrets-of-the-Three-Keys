package com.goldengate.view;

import com.goldengate.config.GameConfig;
import com.goldengate.controller.AppController;
import com.goldengate.logic.GameWorld;
import com.goldengate.logic.Scoring;

import javax.swing.JPanel;
import javax.swing.SwingWorker;
import java.awt.Color;
import java.awt.GridBagLayout;

/** Layar menang: ringkasan skor dan waktu, lalu skor disimpan ke papan skor. */
public class VictoryScreen extends MenuPanel {

    public VictoryScreen(AppController app, GameWorld world) {
        super("title_bg", 110);
        setLayout(new GridBagLayout());
        int seconds = (int) world.getPlaySeconds();
        JPanel col = Ui.column();
        Ui.add(col, Ui.label("THE END", Theme.title(80), Theme.GOLD), 0, 0);
        Ui.add(col, Ui.label("Lilith berhasil diselamatkan!", Theme.ui(24), Theme.TEXT), 1, 4);
        Ui.add(col, Ui.label(world.getNickname() + "  -  " + world.getDifficulty().getTitle(), Theme.plain(18), Theme.DIM), 2, 14);
        Ui.add(col, Ui.label("SKOR AKHIR   " + String.format("%,d", world.getScore()), Theme.title(44), Theme.GOLD), 3, 22);
        Ui.add(col, Ui.label("Waktu bermain   " + Scoring.formatTime(seconds), Theme.ui(24), Theme.TEXT), 4, 8);
        int tb = Math.max(0, GameConfig.TIME_BONUS_BASE - seconds);
        Ui.add(col, Ui.label("(termasuk bonus tamat " + String.format("%,d", GameConfig.WIN_BONUS) + " dan bonus waktu "
                + String.format("%,d", tb) + ", dikali x" + world.getDifficulty().getScoreMultiplier() + ")",
                Theme.plain(14), Theme.DIM), 5, 4);
        javax.swing.JLabel status = Ui.label("Menyimpan skor...", Theme.plain(16), Theme.TEXT);
        Ui.add(col, status, 6, 18);
        PixelButton board = new PixelButton("Lihat Papan Skor", 340, 52);
        PixelButton menu = new PixelButton("Menu Utama", 340, 52);
        board.addActionListener(e -> app.showLeaderboard());
        menu.addActionListener(e -> app.showMainMenu());
        board.setEnabled(false);
        menu.setEnabled(false);
        Ui.add(col, board, 7, 16);
        Ui.add(col, menu, 8, 10);
        add(col);

        int id = app.getProfile().id();
        int score = world.getScore();
        var diff = world.getDifficulty();
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                app.getRepos().scores().add(id, score, seconds, diff);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    status.setForeground(Theme.GREEN);
                    status.setText("Skor tersimpan di papan skor.");
                } catch (Exception ex) {
                    status.setForeground(new Color(255, 140, 120));
                    status.setText("Skor gagal disimpan: " + ProfileScreen.messageOf(ex));
                }
                board.setEnabled(true);
                menu.setEnabled(true);
            }
        }.execute();
    }

    @Override
    public void onShow() {
        Audio.get().music("music_menu");
        Audio.get().sfx("win");
    }
}
