package com.goldengate.view;

import com.goldengate.controller.AppController;

import javax.swing.JPanel;
import java.awt.GridBagLayout;

/** Menu utama: Mulai, Lanjutkan, Papan Skor, Pengaturan, Ganti Pemain. */
public class MainMenuScreen extends MenuPanel {

    public MainMenuScreen(AppController app) {
        super("title_bg", 90);
        setLayout(new GridBagLayout());
        JPanel col = Ui.column();
        Ui.add(col, Ui.label("THE GOLDEN GATE", Theme.title(72), Theme.GOLD), 0, 0);
        Ui.add(col, Ui.label("Pemain: " + app.getProfile().nickname(), Theme.ui(20), Theme.TEXT), 1, 4);
        PixelButton start = new PixelButton("Mulai Permainan Baru", 380, 56);
        PixelButton cont = new PixelButton("Lanjutkan", 380, 56);
        PixelButton board = new PixelButton("Papan Skor", 380, 56);
        PixelButton set = new PixelButton("Pengaturan", 380, 56);
        PixelButton change = new PixelButton("Ganti Pemain", 380, 56);
        PixelButton quit = new PixelButton("Keluar", 380, 56);
        boolean hasSave = app.hasSave(app.getProfile().nickname());
        cont.setEnabled(hasSave);
        start.addActionListener(e -> app.showDifficulty());
        cont.addActionListener(e -> app.continueGame());
        board.addActionListener(e -> app.showLeaderboard());
        set.addActionListener(e -> app.showSettings());
        change.addActionListener(e -> app.showProfiles());
        quit.addActionListener(e -> System.exit(0));
        int row = 2;
        for (PixelButton b : new PixelButton[]{start, cont, board, set, change, quit}) {
            Ui.add(col, b, row++, row == 3 ? 30 : 12);
        }
        if (!hasSave) {
            Ui.add(col, Ui.label("Belum ada simpanan untuk pemain ini.", Theme.plain(14), Theme.DIM), row, 8);
        }
        add(col);
    }

    @Override
    public void onShow() {
        Audio.get().music("music_menu");
    }
}
