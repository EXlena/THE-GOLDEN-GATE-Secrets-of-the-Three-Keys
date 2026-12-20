package com.goldengate;

import com.goldengate.config.GameConfig;
import com.goldengate.controller.AppController;
import com.goldengate.dao.Repositories;
import com.goldengate.exception.MapLoadException;
import com.goldengate.logic.MapLoader;
import com.goldengate.logic.SaveManager;
import com.goldengate.view.Audio;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.nio.file.Path;
import java.util.List;

/** Titik masuk game THE GOLDEN GATE. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Path work = Path.of(System.getProperty("goldengate.home", System.getProperty("user.dir"))).toAbsolutePath();
        Audio.get().setSettingsFile(work.resolve(GameConfig.SETTINGS_FILE));
        Audio.get().loadSettings();
        Path saveDir = work.resolve(GameConfig.SAVE_DIR);
        Repositories repos = Repositories.open(work, saveDir.resolve("data"));
        SwingUtilities.invokeLater(() -> start(repos, saveDir));
    }

    private static void start(Repositories repos, Path saveDir) {
        List<String> map;
        try {
            map = MapLoader.loadResource(MapLoader.DEFAULT_RESOURCE);
        } catch (MapLoadException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "THE GOLDEN GATE", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JFrame frame = new JFrame("THE GOLDEN GATE");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(960, 540));
        frame.setSize(GameConfig.VIEW_W, GameConfig.VIEW_H + 28);
        frame.setLocationRelativeTo(null);
        AppController app = new AppController(frame, repos, new SaveManager(saveDir), map);
        app.showProfiles();
        frame.setVisible(true);
    }
}
