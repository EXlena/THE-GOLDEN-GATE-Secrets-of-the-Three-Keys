package com.goldengate.view;

import com.goldengate.controller.AppController;
import com.goldengate.model.Difficulty;

import javax.swing.JPanel;
import java.awt.GridBagLayout;

/** Memilih tingkat kesulitan setelah menekan Mulai. */
public class DifficultyScreen extends MenuPanel {

    public DifficultyScreen(AppController app) {
        super("title_bg", 130);
        setLayout(new GridBagLayout());
        JPanel col = Ui.column();
        Ui.add(col, Ui.label("Pilih Tingkat Kesulitan", Theme.title(46), Theme.GOLD), 0, 0);
        int row = 1;
        for (Difficulty d : Difficulty.values()) {
            PixelButton b = new PixelButton(d.getTitle() + "  (" + d.getAlias() + ")", 420, 58);
            b.addActionListener(e -> app.startNewGame(d));
            Ui.add(col, b, row++, 22);
            String detail = String.format("%s  Spawn %d%%, HP & Damage %s%d%%, skor x%.2f",
                    d.getDescription(), Math.round(d.getSpawnChance() * 100),
                    d.getStatFactor() >= 1 ? "+" : "-", Math.round(Math.abs(d.getStatFactor() - 1) * 100),
                    d.getScoreMultiplier());
            Ui.add(col, Ui.label(detail, Theme.plain(14), Theme.TEXT), row++, 4);
        }
        PixelButton back = new PixelButton("Kembali", 420, 48);
        back.addActionListener(e -> app.showMainMenu());
        Ui.add(col, back, row, 26);
        add(col);
    }
}
