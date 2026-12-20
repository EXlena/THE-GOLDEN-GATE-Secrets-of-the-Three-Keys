package com.goldengate.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/** Warna, huruf, dan fungsi gambar kecil yang dipakai bersama oleh semua layar. */
public final class Theme {

    // Gaya pixel-art bersih: biru tua, aksen cyan, teks putih kontras tinggi.
    public static final Color BG = new Color(8, 14, 30);
    public static final Color PANEL = new Color(18, 30, 60);
    public static final Color PANEL_LIGHT = new Color(34, 56, 104);
    public static final Color ACCENT = new Color(110, 205, 255);
    public static final Color ACCENT_DARK = new Color(48, 104, 168);
    public static final Color GOLD = new Color(255, 214, 90);          // sorotan skor / XP / judul
    public static final Color GOLD_DARK = ACCENT_DARK;                 // nama lama: bingkai
    public static final Color TEXT = new Color(244, 248, 255);
    public static final Color DIM = new Color(150, 168, 200);
    public static final Color RED = new Color(220, 60, 70);
    public static final Color GREEN = new Color(90, 210, 120);
    public static final Color BLUE = new Color(90, 170, 255);

    private Theme() {
    }

    public static Font title(int size) {
        return new Font(Font.MONOSPACED, Font.BOLD, size);
    }

    public static Font ui(int size) {
        return new Font(Font.MONOSPACED, Font.BOLD, size - 2);
    }

    public static Font plain(int size) {
        return new Font(Font.MONOSPACED, Font.PLAIN, size - 1);
    }

    public static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    public static void pixel(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }

    /** Menggambar teks berbayang, rata tengah pada cx. */
    public static void centered(Graphics2D g, String s, int cx, int y, Color c) {
        FontMetrics fm = g.getFontMetrics();
        int x = cx - fm.stringWidth(s) / 2;
        g.setColor(new Color(0, 0, 0, 170));
        g.drawString(s, x + 2, y + 2);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    public static void shadow(Graphics2D g, String s, int x, int y, Color c) {
        g.setColor(new Color(0, 0, 0, 170));
        g.drawString(s, x + 2, y + 2);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    /** Panel pixel-art bersih: isi biru tua, bingkai 2 lapis, sudut bertakik. */
    public static void panel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(10, 18, 40, 242));
        g.fillRect(x, y, w, h);
        g.setColor(ACCENT_DARK);
        g.fillRect(x, y, w, 4);
        g.fillRect(x, y + h - 4, w, 4);
        g.fillRect(x, y, 4, h);
        g.fillRect(x + w - 4, y, 4, h);
        g.setColor(ACCENT);
        g.drawRect(x + 4, y + 4, w - 9, h - 9);
        g.setColor(BG);
        for (int[] c : new int[][]{{x, y}, {x + w - 8, y}, {x, y + h - 8}, {x + w - 8, y + h - 8}}) {
            g.fillRect(c[0], c[1], 8, 8);
        }
    }

    /** Memecah teks menjadi baris-baris yang muat dalam lebar tertentu. */
    public static List<String> wrap(String text, FontMetrics fm, int width) {
        List<String> lines = new ArrayList<>();
        for (String para : text.split("\n")) {
            StringBuilder line = new StringBuilder();
            for (String word : para.split(" ")) {
                String test = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(test) > width && line.length() > 0) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(test);
                }
            }
            lines.add(line.toString());
        }
        return lines;
    }
}
