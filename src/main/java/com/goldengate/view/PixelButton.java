package com.goldengate.view;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Tombol pixel-art bersih untuk semua menu. */
public class PixelButton extends JButton {

    private boolean hover;

    public PixelButton(String text) {
        super(text);
        setFont(Theme.ui(20));
        setForeground(Theme.TEXT);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(320, 52));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    Audio.get().sfx("click");
                }
            }
        });
    }

    public PixelButton(String text, int w, int h) {
        this(text);
        setPreferredSize(new Dimension(w, h));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Theme.smooth(g);
        int w = getWidth();
        int h = getHeight();
        boolean on = isEnabled();
        Color fill = !on ? new Color(22, 28, 44) : hover ? Theme.PANEL_LIGHT : Theme.PANEL;
        g.setColor(fill);
        g.fillRect(0, 0, w, h);
        g.setColor(!on ? new Color(60, 70, 96) : hover ? Theme.ACCENT : Theme.ACCENT_DARK);
        g.fillRect(0, 0, w, 3);
        g.fillRect(0, 0, 3, h);
        g.fillRect(w - 3, 0, 3, h);
        g.setColor(!on ? new Color(30, 36, 56) : new Color(6, 12, 28));
        g.fillRect(0, h - 5, w, 5);
        if (on && hover) {
            g.setColor(Theme.ACCENT);
            g.fillRect(8, h / 2 - 4, 6, 8);
        }
        g.setFont(getFont());
        String s = getText();
        int tx = (w - g.getFontMetrics().stringWidth(s)) / 2;
        int ty = (h + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2;
        g.setColor(!on ? Theme.DIM : hover ? Color.WHITE : Theme.TEXT);
        g.drawString(s, tx, ty);
        g.dispose();
    }
}
