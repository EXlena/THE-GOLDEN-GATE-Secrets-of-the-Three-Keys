package com.goldengate.view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Pembuat komponen Swing bergaya tema game. */
final class Ui {

    private Ui() {
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(Theme.ui(22));
        f.setHorizontalAlignment(JTextField.CENTER);
        f.setBackground(new Color(10, 18, 40));
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.ACCENT_DARK, 3), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return f;
    }

    /** Panel tembus pandang dengan GridBagLayout vertikal di tengah. */
    static JPanel column() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    static void add(JPanel column, java.awt.Component c, int row, int topGap) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = row;
        gc.insets = new Insets(topGap, 0, 0, 0);
        gc.anchor = GridBagConstraints.CENTER;
        column.add(c, gc);
    }

    static JPanel card() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g0) {
                java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
                Theme.panel(g, 0, 0, getWidth(), getHeight());
                g.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(28, 44, 28, 44));
        return p;
    }
}
