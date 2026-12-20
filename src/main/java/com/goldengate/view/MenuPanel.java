package com.goldengate.view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Latar bersama untuk layar menu: gambar judul diperbesar menutupi seluruh panel lalu digelapkan. */
public class MenuPanel extends JPanel implements Screen {

    private final String bgKey;
    private final int darkness;

    public MenuPanel(String bgKey, int darkness) {
        this.bgKey = bgKey;
        this.darkness = darkness;
        setOpaque(true);
        setBackground(Theme.BG);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Theme.pixel(g);
        BufferedImage bg = Assets.get(bgKey);
        double s = Math.max(getWidth() / (double) bg.getWidth(), getHeight() / (double) bg.getHeight());
        int w = (int) Math.ceil(bg.getWidth() * s);
        int h = (int) Math.ceil(bg.getHeight() * s);
        g.drawImage(bg, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
        g.setColor(new Color(0, 0, 0, darkness));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
    }
}
