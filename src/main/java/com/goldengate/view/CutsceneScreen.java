package com.goldengate.view;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;

/** Mesin cutscene: slide gambar + teks dengan efek mengetik. Klik/Spasi lanjut, Esc melewati semua. */
public class CutsceneScreen extends JPanel implements Screen {

    private final List<CutsceneLibrary.Slide> slides;
    private final Runnable onFinish;
    private final Timer timer;
    private final String music;
    private int index;
    private double chars;
    private double fade = 1;
    private String prevImage;
    private boolean done;

    public CutsceneScreen(List<CutsceneLibrary.Slide> slides, String music, Runnable onFinish) {
        this.slides = slides;
        this.onFinish = onFinish;
        this.music = music;
        setBackground(Color.BLACK);
        setFocusable(true);
        timer = new Timer(25, e -> tick());
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER) {
                    advance();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    finish();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (e.getX() > getWidth() - 150 && e.getY() < 50) {
                    finish();
                } else {
                    advance();
                }
            }
        });
    }

    @Override
    public void onShow() {
        timer.start();
        requestFocusInWindow();
        Audio.get().music(music);
    }

    @Override
    public void onHide() {
        timer.stop();
    }

    private void tick() {
        chars += 1.6;
        if (fade < 1) {
            fade = Math.min(1, fade + 0.05);
        }
        repaint();
    }

    private void advance() {
        if (done) {
            return;
        }
        String text = slides.get(index).text();
        if (chars < text.length()) {
            chars = text.length();
            return;
        }
        if (index + 1 >= slides.size()) {
            finish();
            return;
        }
        Audio.get().sfx("slide");
        String old = slides.get(index).image();
        index++;
        chars = 0;
        if (!old.equals(slides.get(index).image())) {
            prevImage = old;
            fade = 0;
        }
    }

    private void finish() {
        if (done) {
            return;
        }
        done = true;
        timer.stop();
        onFinish.run();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        Theme.pixel(g);
        int w = getWidth();
        int h = getHeight();
        CutsceneLibrary.Slide s = slides.get(Math.min(index, slides.size() - 1));
        BufferedImage img = Assets.get(s.image());
        double k = Math.min(w / (double) img.getWidth(), h / (double) img.getHeight());
        int iw = (int) (img.getWidth() * k);
        int ih = (int) (img.getHeight() * k);
        int ix = (w - iw) / 2;
        int iy = (h - ih) / 2;
        if (fade < 1 && prevImage != null) {
            g.drawImage(Assets.get(prevImage), ix, iy, iw, ih, null);
            g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, (float) fade));
        }
        g.drawImage(img, ix, iy, iw, ih, null);
        g.setComposite(java.awt.AlphaComposite.SrcOver);

        int boxH = Math.max(150, h / 4);
        int bx = Math.max(20, w / 14);
        int bw = w - bx * 2;
        int by = h - boxH - 24;
        Theme.panel(g, bx, by, bw, boxH);
        int tx = bx + 28;
        int ty = by + 38;
        if (!s.speaker().isEmpty()) {
            g.setFont(Theme.title(Math.max(20, h / 32)));
            Theme.shadow(g, s.speaker(), tx, ty, Theme.GOLD);
            ty += 34;
        }
        g.setFont(Theme.ui(Math.max(16, h / 38)));
        FontMetrics fm = g.getFontMetrics();
        String shown = s.text().substring(0, Math.min(s.text().length(), (int) chars));
        for (String line : Theme.wrap(shown, fm, bw - 56)) {
            Theme.shadow(g, line, tx, ty, Theme.TEXT);
            ty += fm.getHeight() + 2;
        }
        g.setFont(Theme.plain(14));
        boolean typed = chars >= s.text().length();
        Theme.shadow(g, (typed ? "Klik / Spasi: lanjut" : "Klik / Spasi: tampilkan semua") + "     ("
                + (index + 1) + "/" + slides.size() + ")", bx + bw - 330, by + boxH - 14, Theme.DIM);
        g.setFont(Theme.ui(14));
        Theme.shadow(g, "[Esc] Lewati", w - 130, 30, Theme.DIM);
        g.dispose();
    }
}
