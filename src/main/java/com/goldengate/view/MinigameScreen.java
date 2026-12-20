package com.goldengate.view;

import com.goldengate.logic.LaserPuzzle;
import com.goldengate.logic.SlidingPuzzle;
import com.goldengate.logic.WirePuzzle;
import com.goldengate.model.KeyType;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/** Layar minigame altar: Socrates (sliding), Plato (laser dan cermin), Pythagoras (sambung kabel). */
public class MinigameScreen extends JPanel implements Screen {

    private final KeyType key;
    private final Consumer<Boolean> onFinish;
    private final Puzzle puzzle;
    private boolean finished;

    public MinigameScreen(KeyType key, Consumer<Boolean> onFinish) {
        this.key = key;
        this.onFinish = onFinish;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        puzzle = switch (key) {
            case SOCRATES -> new SlidingPanel();
            case PLATO -> new LaserPanel();
            case PYTHAGORAS -> new WirePanel();
        };
        add(puzzle, BorderLayout.CENTER);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 12));
        south.setOpaque(false);
        PixelButton shuffle = new PixelButton("Acak Ulang", 220, 46);
        shuffle.addActionListener(e -> puzzle.restart());
        PixelButton leave = new PixelButton("Tinggalkan Altar", 260, 46);
        leave.addActionListener(e -> finish(false));
        south.add(shuffle);
        south.add(leave);
        add(south, BorderLayout.SOUTH);
        add(new Header(), BorderLayout.NORTH);
    }

    @Override
    public void onShow() {
        Audio.get().music("music_menu");
        puzzle.requestFocusInWindow();
    }

    private void finish(boolean solved) {
        if (finished) {
            return;
        }
        finished = true;
        onFinish.accept(solved);
    }

    private void solved() {
        Audio.get().sfx("solve");
        Timer t = new Timer(1100, e -> finish(true));
        t.setRepeats(false);
        t.start();
    }

    private final class Header extends JPanel {
        Header() {
            setOpaque(false);
            setPreferredSize(new java.awt.Dimension(10, 110));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.smooth(g);
            g.setFont(Theme.title(34));
            Theme.centered(g, "Altar " + key.getLabel() + "  -  " + key.getPuzzle(), getWidth() / 2, 48, key.getColor());
            g.setFont(Theme.plain(16));
            Theme.centered(g, puzzle.instruction(), getWidth() / 2, 82, Theme.TEXT);
            g.dispose();
        }
    }

    private abstract class Puzzle extends JPanel {
        protected boolean solved;

        Puzzle() {
            setOpaque(false);
            setFocusable(true);
        }

        abstract String instruction();

        abstract void restart();

        protected void checkSolved(boolean ok) {
            if (ok && !solved) {
                solved = true;
                solved();
            }
            repaint();
        }

        protected void bg(Graphics2D g) {
            g.setPaint(new RadialGradientPaint(getWidth() / 2f, getHeight() / 2f, Math.max(getWidth(), getHeight()) * 0.7f,
                    new float[]{0f, 1f}, new Color[]{new Color(48, 40, 84), new Color(10, 8, 20)}));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setPaint(null);
        }
    }

    // ================================================================== Socrates
    private final class SlidingPanel extends Puzzle {
        private SlidingPuzzle model = new SlidingPuzzle(new Random());
        private int bx;
        private int by;
        private int cell;

        SlidingPanel() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (solved || cell == 0) {
                        return;
                    }
                    int c = (e.getX() - bx) / cell;
                    int r = (e.getY() - by) / cell;
                    if (e.getX() >= bx && e.getY() >= by && model.tryMove(r, c)) {
                        Audio.get().sfx("slide");
                        checkSolved(model.isSolved());
                    }
                }
            });
        }

        @Override
        String instruction() {
            return "Geser petak sampai angka 1-15 berurutan dan petak kosong (16) di pojok kanan bawah.   Langkah: " + model.getMoves();
        }

        @Override
        void restart() {
            model = new SlidingPuzzle(new Random());
            solved = false;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.smooth(g);
            bg(g);
            int size = Math.min(getWidth(), getHeight()) - 40;
            cell = Math.max(40, size / SlidingPuzzle.SIZE);
            bx = (getWidth() - cell * SlidingPuzzle.SIZE) / 2;
            by = (getHeight() - cell * SlidingPuzzle.SIZE) / 2;
            Theme.panel(g, bx - 14, by - 14, cell * 4 + 28, cell * 4 + 28);
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    int v = model.get(r, c);
                    if (v == SlidingPuzzle.BLANK) {
                        continue;
                    }
                    int x = bx + c * cell;
                    int y = by + r * cell;
                    boolean home = v == r * 4 + c + 1;
                    g.setColor(home ? new Color(72, 120, 150) : new Color(52, 44, 90));
                    g.fillRect(x + 4, y + 4, cell - 8, cell - 8);
                    g.setColor(key.getColor());
                    g.drawRect(x + 4, y + 4, cell - 8, cell - 8);
                    g.setFont(Theme.title(cell / 2));
                    Theme.centered(g, Integer.toString(v), x + cell / 2, y + cell / 2 + cell / 6, Theme.TEXT);
                }
            }
            if (solved) {
                g.setFont(Theme.title(48));
                Theme.centered(g, "TERPECAHKAN!", getWidth() / 2, getHeight() / 2, Theme.GOLD);
            }
            g.dispose();
        }
    }

    // ================================================================== Plato
    private final class LaserPanel extends Puzzle {
        private LaserPuzzle model = LaserPuzzle.random(new Random());
        private int bx;
        private int by;
        private int cell;

        LaserPanel() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (solved || cell == 0 || e.getX() < bx || e.getY() < by) {
                        return;
                    }
                    int x = (e.getX() - bx) / cell;
                    int y = (e.getY() - by) / cell;
                    if (x < LaserPuzzle.SIZE && y < LaserPuzzle.SIZE && model.rotate(x, y)) {
                        Audio.get().sfx("mirror");
                        checkSolved(model.isSolved());
                    }
                }
            });
        }

        @Override
        String instruction() {
            LaserPuzzle.Trace t = model.trace();
            return "Klik cermin untuk memutarnya. Arahkan laser agar melewati semua target.   Target menyala: "
                    + t.lit().size() + " / " + model.targetCount();
        }

        @Override
        void restart() {
            model = LaserPuzzle.random(new Random());
            solved = false;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.smooth(g);
            bg(g);
            int size = Math.min(getWidth(), getHeight()) - 40;
            cell = Math.max(30, size / LaserPuzzle.SIZE);
            int n = LaserPuzzle.SIZE;
            bx = (getWidth() - cell * n) / 2;
            by = (getHeight() - cell * n) / 2;
            Theme.panel(g, bx - 12, by - 12, cell * n + 24, cell * n + 24);
            LaserPuzzle.Trace trace = model.trace();
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    int px = bx + x * cell;
                    int py = by + y * cell;
                    g.setColor(((x + y) & 1) == 0 ? new Color(26, 22, 46) : new Color(32, 28, 56));
                    g.fillRect(px, py, cell, cell);
                    if (model.get(x, y) == '#') {
                        g.setColor(new Color(90, 84, 104));
                        g.fillRect(px + 3, py + 3, cell - 6, cell - 6);
                        g.setColor(new Color(50, 46, 62));
                        g.drawRect(px + 3, py + 3, cell - 7, cell - 7);
                    }
                }
            }
            // sinar
            Path2D beam = new Path2D.Double();
            boolean first = true;
            for (int[] p : trace.path()) {
                double cx = bx + p[0] * cell + cell / 2.0;
                double cy = by + p[1] * cell + cell / 2.0;
                if (p[2] == 1 && !first) {
                    g.setColor(new Color(255, 80, 70, 120));
                    g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(beam);
                    g.setColor(new Color(255, 230, 220));
                    g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(beam);
                    beam = new Path2D.Double();
                    first = true;
                }
                if (first) {
                    beam.moveTo(cx, cy);
                    first = false;
                } else {
                    beam.lineTo(cx, cy);
                }
            }
            g.setColor(new Color(255, 80, 70, 120));
            g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(beam);
            g.setColor(new Color(255, 230, 220));
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(beam);
            g.setStroke(new BasicStroke(1f));
            // objek
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    int px = bx + x * cell;
                    int py = by + y * cell;
                    char c = model.get(x, y);
                    int m = cell / 6;
                    if (c == '/' || c == '\\') {
                        g.setColor(new Color(40, 60, 90, 200));
                        g.fillRect(px + 4, py + 4, cell - 8, cell - 8);
                        g.setColor(new Color(190, 225, 255));
                        g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        if (c == '/') {
                            g.drawLine(px + m, py + cell - m, px + cell - m, py + m);
                        } else {
                            g.drawLine(px + m, py + m, px + cell - m, py + cell - m);
                        }
                        g.setStroke(new BasicStroke(1f));
                        g.setColor(key.getColor());
                        g.drawRect(px + 4, py + 4, cell - 9, cell - 9);
                    } else if (c == 'T') {
                        boolean lit = trace.lit().contains(y * n + x);
                        g.setColor(lit ? new Color(255, 215, 90) : new Color(80, 70, 100));
                        g.fill(new Ellipse2D.Double(px + cell * 0.2, py + cell * 0.2, cell * 0.6, cell * 0.6));
                        g.setColor(lit ? Color.WHITE : new Color(160, 150, 180));
                        g.setStroke(new BasicStroke(3f));
                        g.draw(new Ellipse2D.Double(px + cell * 0.2, py + cell * 0.2, cell * 0.6, cell * 0.6));
                        g.setStroke(new BasicStroke(1f));
                    } else if ("><v^".indexOf(c) >= 0) {
                        g.setColor(new Color(240, 200, 70));
                        g.fillRect(px + 6, py + 6, cell - 12, cell - 12);
                        g.setColor(new Color(120, 20, 20));
                        g.setFont(Theme.ui(cell / 2));
                        String arrow = c == '>' ? ">" : c == '<' ? "<" : c == 'v' ? "v" : "^";
                        Theme.centered(g, arrow, px + cell / 2, py + cell / 2 + cell / 6, new Color(120, 20, 20));
                    }
                }
            }
            if (solved) {
                g.setFont(Theme.title(48));
                Theme.centered(g, "TERPECAHKAN!", getWidth() / 2, getHeight() / 2, Theme.GOLD);
            }
            g.dispose();
        }
    }

    // ================================================================== Pythagoras
    private static final Color[] WIRE = {
        new Color(235, 64, 64), new Color(70, 205, 100), new Color(70, 140, 255), new Color(245, 210, 60), new Color(190, 100, 245)
    };

    private final class WirePanel extends Puzzle {
        private WirePuzzle model = new WirePuzzle(new Random());
        private int dragFrom = -1;
        private int mx;
        private int my;

        WirePanel() {
            MouseAdapter ma = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (solved) {
                        return;
                    }
                    for (int i = 0; i < WirePuzzle.COUNT; i++) {
                        if (Math.hypot(e.getX() - leftX(), e.getY() - termY(i)) < 28) {
                            dragFrom = i;
                            model.disconnect(i);
                            mx = e.getX();
                            my = e.getY();
                            repaint();
                            return;
                        }
                    }
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    mx = e.getX();
                    my = e.getY();
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (dragFrom < 0) {
                        return;
                    }
                    int from = dragFrom;
                    dragFrom = -1;
                    for (int r = 0; r < WirePuzzle.COUNT; r++) {
                        if (Math.hypot(e.getX() - rightX(), e.getY() - termY(r)) < 34) {
                            model.connect(from, r);
                            Audio.get().sfx("wire");
                            checkSolved(model.isSolved());
                            return;
                        }
                    }
                    repaint();
                }
            };
            addMouseListener(ma);
            addMouseMotionListener(ma);
        }

        private int leftX() {
            return getWidth() / 2 - Math.min(getWidth() / 2 - 80, 330);
        }

        private int rightX() {
            return getWidth() / 2 + Math.min(getWidth() / 2 - 80, 330);
        }

        private int termY(int i) {
            int top = 40;
            int span = getHeight() - 80;
            return top + span * (2 * i + 1) / (2 * WirePuzzle.COUNT);
        }

        @Override
        String instruction() {
            return "Tarik kabel dari tiap terminal kiri ke terminal kanan yang warnanya sama.   Benar: "
                    + model.correctCount() + " / " + WirePuzzle.COUNT;
        }

        @Override
        void restart() {
            model = new WirePuzzle(new Random());
            solved = false;
            dragFrom = -1;
            repaint();
        }

        private void wire(Graphics2D g, double x1, double y1, double x2, double y2, Color c) {
            double dx = Math.abs(x2 - x1) * 0.5;
            CubicCurve2D curve = new CubicCurve2D.Double(x1, y1, x1 + dx, y1, x2 - dx, y2, x2, y2);
            g.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(0, 0, 0, 160));
            g.draw(curve);
            g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(c);
            g.draw(curve);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(255, 255, 255, 120));
            g.draw(curve);
            g.setStroke(new BasicStroke(1f));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Theme.smooth(g);
            bg(g);
            int lx = leftX();
            int rx = rightX();
            g.setFont(Theme.title(120));
            Theme.centered(g, "a²+b²=c²", getWidth() / 2, getHeight() / 2 + 40, new Color(255, 255, 255, 14));
            for (int i = 0; i < WirePuzzle.COUNT; i++) {
                if (model.getLink(i) >= 0) {
                    wire(g, lx, termY(i), rx, termY(model.getLink(i)), WIRE[i]);
                }
            }
            if (dragFrom >= 0) {
                wire(g, lx, termY(dragFrom), mx, my, WIRE[dragFrom]);
            }
            for (int i = 0; i < WirePuzzle.COUNT; i++) {
                terminal(g, lx, termY(i), WIRE[i], false);
                int rc = model.getRightColor(i);
                terminal(g, rx, termY(i), WIRE[rc], true);
                boolean ok = false;
                for (int l = 0; l < WirePuzzle.COUNT; l++) {
                    if (model.getLink(l) == i && model.isCorrect(l)) {
                        ok = true;
                    }
                }
                if (ok) {
                    g.setColor(Color.WHITE);
                    g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine(rx + 36, termY(i), rx + 44, termY(i) + 9);
                    g.drawLine(rx + 44, termY(i) + 9, rx + 58, termY(i) - 9);
                    g.setStroke(new BasicStroke(1f));
                }
            }
            if (solved) {
                g.setFont(Theme.title(48));
                Theme.centered(g, "TERPECAHKAN!", getWidth() / 2, getHeight() / 2, Theme.GOLD);
            }
            g.dispose();
        }

        private void terminal(Graphics2D g, int x, int y, Color c, boolean right) {
            g.setColor(new Color(20, 18, 32));
            g.fill(new Ellipse2D.Double(x - 26, y - 26, 52, 52));
            g.setColor(c);
            g.fill(new Ellipse2D.Double(x - 19, y - 19, 38, 38));
            g.setColor(Theme.GOLD);
            g.setStroke(new BasicStroke(3f));
            g.draw(new Ellipse2D.Double(x - 26, y - 26, 52, 52));
            g.setStroke(new BasicStroke(1f));
        }
    }

    /** Untuk pengujian/riset: daftar nama minigame. */
    public static List<String> names() {
        return List.of("Sliding Puzzle", "Laser & Cermin", "Sambung Kabel");
    }
}
