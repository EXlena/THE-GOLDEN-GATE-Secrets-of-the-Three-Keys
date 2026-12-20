package com.goldengate.view;

import com.goldengate.controller.AppController;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GridBagLayout;

/** Layar gagal melawan Hydra: semua progres hilang, skor tidak dicatat. */
public class GameOverScreen extends MenuPanel {

    public GameOverScreen(AppController app) {
        super("title_bg", 170);
        setLayout(new GridBagLayout());
        JPanel col = Ui.column();
        Ui.add(col, Ui.label("GAME OVER", Theme.title(80), new Color(230, 70, 70)), 0, 0);
        Ui.add(col, Ui.label("Tiga nyawamu habis saat melawan Hydra.", Theme.ui(22), Theme.TEXT), 1, 8);
        Ui.add(col, Ui.label("Semua level, item, kunci, dan skor hilang. Permainan dianggap gagal.", Theme.plain(17), Theme.DIM), 2, 8);
        PixelButton menu = new PixelButton("Menu Utama", 340, 54);
        menu.addActionListener(e -> app.showMainMenu());
        Ui.add(col, menu, 3, 34);
        add(col);
    }

    @Override
    public void onShow() {
        Audio.get().music("music_menu");
        Audio.get().sfx("lose");
    }
}
