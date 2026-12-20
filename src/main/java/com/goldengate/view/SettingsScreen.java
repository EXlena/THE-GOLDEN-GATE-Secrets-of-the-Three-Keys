package com.goldengate.view;

import com.goldengate.controller.AppController;

import javax.swing.JPanel;
import javax.swing.JSlider;
import java.awt.Dimension;
import java.awt.GridBagLayout;

/** Pengaturan volume musik dan efek suara. */
public class SettingsScreen extends MenuPanel {

    public SettingsScreen(AppController app) {
        super("title_bg", 150);
        setLayout(new GridBagLayout());
        JPanel col = Ui.column();
        Ui.add(col, Ui.label("Pengaturan", Theme.title(48), Theme.GOLD), 0, 0);
        Ui.add(col, Ui.label("Volume Musik", Theme.ui(20), Theme.TEXT), 1, 28);
        Ui.add(col, slider(Audio.get().getMusicVolume(), v -> Audio.get().setMusicVolume(v)), 2, 6);
        Ui.add(col, Ui.label("Volume Efek Suara", Theme.ui(20), Theme.TEXT), 3, 22);
        Ui.add(col, slider(Audio.get().getSfxVolume(), v -> {
            Audio.get().setSfxVolume(v);
        }), 4, 6);
        PixelButton test = new PixelButton("Tes Suara", 260, 46);
        test.addActionListener(e -> Audio.get().sfx("levelup"));
        Ui.add(col, test, 5, 24);
        PixelButton back = new PixelButton("Kembali", 260, 46);
        back.addActionListener(e -> {
            Audio.get().saveSettings();
            app.showMainMenu();
        });
        Ui.add(col, back, 6, 14);
        add(col);
    }

    private JSlider slider(int value, java.util.function.IntConsumer onChange) {
        JSlider s = new JSlider(0, 100, value);
        s.setPreferredSize(new Dimension(380, 40));
        s.setOpaque(false);
        s.setForeground(Theme.GOLD);
        s.setPaintLabels(false);
        s.addChangeListener(e -> onChange.accept(s.getValue()));
        return s;
    }
}
