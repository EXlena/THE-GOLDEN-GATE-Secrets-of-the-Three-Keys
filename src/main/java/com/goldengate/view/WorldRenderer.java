package com.goldengate.view;

import com.goldengate.config.GameConfig;
import com.goldengate.logic.GameWorld;
import com.goldengate.model.Effect;
import com.goldengate.model.Enemy;
import com.goldengate.model.GameObject;
import com.goldengate.model.Hazard;
import com.goldengate.model.Player;
import com.goldengate.model.TileMap;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Menggambar dunia game: tile, objek, karakter, telegraf serangan, efek, dan lapisan cahaya dinamis. */
public class WorldRenderer {

    private static final int T = GameConfig.TILE;
    private static final int LW = GameConfig.VIEW_W / 2;
    private static final int LH = GameConfig.VIEW_H / 2;

    private final BufferedImage lightLayer = new BufferedImage(LW, LH, BufferedImage.TYPE_INT_ARGB);
    private final Map<Integer, BufferedImage> holes = new HashMap<>();
    private final Map<Integer, BufferedImage> warm = new HashMap<>();
    private int camX;
    private int camY;

    public int getCamX() {
        return camX;
    }

    public int getCamY() {
        return camY;
    }

    /** Titik layar (piksel logis) dari koordinat dunia (tile). */
    public double screenX(double wx) {
        return wx * T - camX;
    }

    public double screenY(double wy) {
        return wy * T - camY;
    }

    public double worldX(double sx) {
        return (sx + camX) / T;
    }

    public double worldY(double sy) {
        return (sy + camY) / T;
    }

    public void updateCamera(GameWorld w) {
        Player p = w.getPlayer();
        TileMap m = w.getMap();
        double vw = GameConfig.VIEW_W;
        double vh = GameConfig.VIEW_H;
        double cx = p.getX() * T - vw / 2;
        double cy = p.getY() * T - vh / 2;
        double maxX = m.getWidth() * T - vw;
        double maxY = m.getHeight() * T - vh;
        camX = (int) Math.round(maxX <= 0 ? maxX / 2 : Math.max(0, Math.min(maxX, cx)));
        camY = (int) Math.round(maxY <= 0 ? maxY / 2 : Math.max(0, Math.min(maxY, cy)));
    }

    // ================================================================== render utama
    public void render(Graphics2D g, GameWorld w, double time) {
        updateCamera(w);
        AffineTransform base = g.getTransform();
        Theme.pixel(g);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, GameConfig.VIEW_W, GameConfig.VIEW_H);
        g.translate(-camX, -camY);

        drawTiles(g, w, time);
        drawTelegraphs(g, w, time);
        drawActors(g, w, time);
        drawEffects(g, w);

        g.setTransform(base);
        drawLight(g, w, time);
    }

    // ================================================================== tile
    private void drawTiles(Graphics2D g, GameWorld w, double time) {
        TileMap m = w.getMap();
        int x0 = Math.max(0, camX / T);
        int y0 = Math.max(0, camY / T);
        int x1 = Math.min(m.getWidth() - 1, (camX + GameConfig.VIEW_W) / T + 1);
        int y1 = Math.min(m.getHeight() - 1, (camY + GameConfig.VIEW_H) / T + 1);
        int torchFrame = (int) (time * 6) % 2;
        for (int ty = y0; ty <= y1; ty++) {
            for (int tx = x0; tx <= x1; tx++) {
                char c = m.rawAt(tx, ty);
                int px = tx * T;
                int py = ty * T;
                if (c == '#' || c == 'T') {
                    boolean face = m.inBounds(tx, ty + 1) && !m.isWallLike(tx, ty + 1);
                    String key = !face ? "wall_top" : c == 'T' ? "torch_" + torchFrame : "wall_face";
                    g.drawImage(Assets.get(key), px, py, T, T, null);
                    continue;
                }
                boolean boss = m.isBossTile(tx, ty);
                int hash = (tx * 73856093 ^ ty * 19349663) & 0x7fffffff;
                String floor = boss ? "floor_boss_" + (hash % 7 == 0 ? 1 : 0) : "floor_" + (hash % 3);
                g.drawImage(Assets.get(floor), px, py, T, T, null);
                if (c == 'P') {
                    g.drawImage(Assets.get("entrance"), px, py, T, T, null);
                } else if (c == 'G') {
                    int idx = m.getGateTiles().indexOf(new TileMap.Pos(tx, ty));
                    String part = idx == 0 ? "l" : idx == 2 ? "r" : "m";
                    g.drawImage(Assets.get((m.isGateOpen() ? "gate_open_" : "gate_") + part), px, py, T, T, null);
                }
            }
        }
    }

    // ================================================================== telegraf
    private void drawTelegraphs(Graphics2D g, GameWorld w, double time) {
        Theme.smooth(g);
        AffineTransform old = g.getTransform();
        for (Hazard h : w.getHazards()) {
            double ox = h.getOx() * T;
            double oy = h.getOy() * T;
            double prog = h.getTelegraphProgress();
            boolean fired = h.isFired();
            switch (h.getShape()) {
                case CONE -> {
                    double r = Hazard.CONE_RANGE * T;
                    double deg = Math.toDegrees(Hazard.CONE_ARC);
                    Arc2D arc = new Arc2D.Double(ox - r, oy - r, r * 2, r * 2, -Math.toDegrees(h.getAngle()) - deg / 2, deg, Arc2D.PIE);
                    g.setColor(fired ? new Color(255, 230, 230, 200) : new Color(230, 40, 40, (int) (50 + 90 * prog)));
                    g.fill(arc);
                    g.setColor(new Color(255, 90, 90, 220));
                    g.setStroke(new BasicStroke(2f));
                    g.draw(arc);
                    if (!fired) {
                        double rr = r * prog;
                        g.setColor(new Color(255, 80, 80, 110));
                        g.fill(new Arc2D.Double(ox - rr, oy - rr, rr * 2, rr * 2, -Math.toDegrees(h.getAngle()) - deg / 2, deg, Arc2D.PIE));
                    }
                }
                case BEAM -> {
                    double len = Hazard.BEAM_LENGTH * T;
                    double hw = Hazard.BEAM_HALF_WIDTH * T;
                    g.translate(ox, oy);
                    g.rotate(h.getAngle());
                    g.setColor(fired ? new Color(170, 230, 255, 230) : new Color(60, 140, 255, (int) (50 + 90 * prog)));
                    g.fillRect(0, (int) -hw, (int) len, (int) (hw * 2));
                    if (!fired) {
                        g.setColor(new Color(90, 170, 255, 130));
                        g.fillRect(0, (int) -hw, (int) (len * prog), (int) (hw * 2));
                    } else {
                        g.setColor(new Color(255, 255, 255, 220));
                        g.fillRect(0, (int) (-hw * 0.4), (int) len, (int) (hw * 0.8));
                    }
                    g.setColor(new Color(120, 190, 255, 230));
                    g.setStroke(new BasicStroke(2f));
                    g.drawRect(0, (int) -hw, (int) len, (int) (hw * 2));
                    g.setTransform(old);
                    Theme.smooth(g);
                }
                case RING -> {
                    double r = Hazard.RING_RADIUS * T;
                    g.setColor(new Color(230, 40, 40, (int) (30 + 50 * prog)));
                    g.fill(new Ellipse2D.Double(ox - r, oy - r, r * 2, r * 2));
                    g.setColor(new Color(255, 90, 90, 200));
                    g.setStroke(new BasicStroke(3f));
                    g.draw(new Ellipse2D.Double(ox - r, oy - r, r * 2, r * 2));
                    if (!fired) {
                        double rr = r * prog;
                        g.setColor(new Color(255, 70, 70, 120));
                        g.fill(new Ellipse2D.Double(ox - rr, oy - rr, rr * 2, rr * 2));
                    } else {
                        double rr = h.getRingRadius() * T;
                        g.setColor(new Color(255, 240, 210, 230));
                        g.setStroke(new BasicStroke(8f));
                        g.draw(new Ellipse2D.Double(ox - rr, oy - rr, rr * 2, rr * 2));
                    }
                }
                default -> { }
            }
        }
        g.setStroke(new BasicStroke(1f));
        Theme.pixel(g);
    }

    // ================================================================== karakter dan objek
    private void drawActors(Graphics2D g, GameWorld w, double time) {
        Player p = w.getPlayer();
        List<GameObject> list = new ArrayList<>();
        for (GameObject o : w.getObjects()) {
            if (o.getSpriteKey() != null) {
                list.add(o);
            }
        }
        for (Enemy e : w.getEnemies()) {
            if (e.isVisibleTo(p)) {
                list.add(e);
            }
        }
        list.add(p);
        list.sort(Comparator.comparingDouble(o -> o.getY() + o.getSpriteOffsetY() * 0.2));
        int minX = camX - 3 * T;
        int maxX = camX + GameConfig.VIEW_W + 3 * T;
        int minY = camY - 3 * T;
        int maxY = camY + GameConfig.VIEW_H + 3 * T;
        for (GameObject o : list) {
            double ox = o.getX() * T;
            double oy = o.getY() * T;
            if (ox < minX || ox > maxX || oy < minY || oy > maxY) {
                continue;
            }
            if (o instanceof Enemy en) {
                drawEnemyUnder(g, en, time);
            }
            if (o == p) {
                drawPlayerUnder(g, p, time);
            }
            drawSprite(g, o, p, time);
            if (o instanceof Enemy en) {
                drawEnemyOver(g, en, time);
            }
            if (o == p) {
                drawPlayerOver(g, p, time);
            }
        }
    }

    private void drawSprite(Graphics2D g, GameObject o, Player p, double time) {
        BufferedImage img = Assets.get(o.getSpriteKey());
        double sw = o.getSpriteWidth() * T;
        double sh = o.getSpriteHeight() * T;
        double sx = o.getX() * T - sw / 2;
        double sy = (o.getY() + 0.5 + o.getSpriteOffsetY()) * T - sh;
        float alpha = 1f;
        if (o instanceof com.goldengate.model.Entity ent) {
            if (ent.getHurtFlash() > 0 && ((int) (time * 36) % 2 == 0)) {
                alpha = 0.45f;
            }
            if (ent.isDead() && o == p) {
                alpha = 0.35f;
            }
        }
        if (o == p && p.getInvuln() > 0 && !p.isDead() && ((int) (time * 14) % 2 == 0)) {
            alpha = Math.min(alpha, 0.6f);
        }
        if (alpha < 1f) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }
        // bayangan
        g.setColor(new Color(0, 0, 0, 70));
        double shw = Math.min(sw, T) * 0.7;
        g.fill(new Ellipse2D.Double(o.getX() * T - shw / 2, (o.getY() + 0.28) * T, shw, T * 0.2));
        g.drawImage(img, (int) Math.round(sx), (int) Math.round(sy), (int) Math.round(sw), (int) Math.round(sh), null);
        g.setComposite(AlphaComposite.SrcOver);
    }

    private void drawEnemyUnder(Graphics2D g, Enemy e, double time) {
        if (e.isWindingUp() && !e.isBoss()) {
            Theme.smooth(g);
            double r = e.getAttackRange() * T + 0.35 * T;
            int a = (int) (60 + 60 * Math.abs(Math.sin(time * 20)));
            g.setColor(new Color(255, 40, 40, a));
            g.fill(new Ellipse2D.Double(e.getX() * T - r, e.getY() * T - r, r * 2, r * 2));
            Theme.pixel(g);
        }
    }

    private void drawEnemyOver(Graphics2D g, Enemy e, double time) {
        double top = (e.getY() - 0.85) * T;
        if (e.isWindingUp() && !e.isBoss()) {
            Theme.smooth(g);
            g.setFont(Theme.ui(26));
            Theme.centered(g, "!", (int) (e.getX() * T), (int) top - 6, new Color(255, 70, 70));
            Theme.pixel(g);
        }
        if (e.showHealthBar()) {
            int bw = (int) (0.9 * T);
            int bx = (int) (e.getX() * T) - bw / 2;
            int by = (int) top;
            g.setColor(new Color(0, 0, 0, 200));
            g.fillRect(bx - 1, by - 1, bw + 2, 7);
            g.setColor(new Color(110, 20, 28));
            g.fillRect(bx, by, bw, 5);
            g.setColor(new Color(235, 60, 70));
            g.fillRect(bx, by, (int) (bw * Math.max(0, e.getHealth()) / (double) e.getMaxHealth()), 5);
        }
    }

    private void drawPlayerUnder(Graphics2D g, Player p, double time) {
        if (p.isGuarding()) {
            Theme.smooth(g);
            double cx = p.getX() * T;
            double cy = p.getY() * T - 0.1 * T;
            double r = 0.75 * T;
            g.setColor(new Color(120, 190, 255, 55));
            g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
            g.setColor(new Color(160, 215, 255, 190));
            g.setStroke(new BasicStroke(2.5f));
            g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
            g.setStroke(new BasicStroke(1f));
            Theme.pixel(g);
        }
    }

    private void drawPlayerOver(Graphics2D g, Player p, double time) {
        Theme.smooth(g);
        double cx = p.getX() * T;
        double cy = p.getY() * T - 0.1 * T;
        // busur serangan
        if (p.getAttackAnimTime() > 0) {
            boolean heavy = p.isAttackAnimHeavy();
            double total = heavy ? Player.HEAVY_ANIM : Player.LIGHT_ANIM;
            double k = p.getAttackAnimTime() / total;
            double range = (heavy ? GameConfig.HEAVY_RANGE : GameConfig.LIGHT_RANGE) * T + 12;
            double arc = heavy ? GameConfig.HEAVY_ARC : GameConfig.LIGHT_ARC;
            double ang = -Math.toDegrees(p.getAttackAnimAngle());
            int alpha = (int) (Math.max(0, Math.min(1, k)) * (heavy && p.getHeavyWindup() > 0 ? 120 : 230));
            g.setColor(heavy ? new Color(255, 190, 60, alpha) : new Color(255, 255, 255, alpha));
            g.setStroke(new BasicStroke(heavy ? 9f : 5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Arc2D.Double(cx - range, cy - range, range * 2, range * 2, ang - arc / 2, arc, Arc2D.OPEN));
            g.setStroke(new BasicStroke(1f));
        }
        // indikator parry di samping karakter
        double ix = cx + 0.78 * T;
        double iy = cy - 0.55 * T;
        double ir = 15;
        boolean guard = p.isGuarding();
        boolean cooling = p.isParryOnCooldown();
        g.setColor(new Color(10, 8, 20, 190));
        g.fill(new Ellipse2D.Double(ix - ir - 3, iy - ir - 3, (ir + 3) * 2, (ir + 3) * 2));
        if (guard) {
            g.setColor(new Color(110, 220, 255));
            g.setStroke(new BasicStroke(4f));
            g.draw(new Arc2D.Double(ix - ir, iy - ir, ir * 2, ir * 2, 90, 360 * p.getGuardFraction(), Arc2D.OPEN));
        } else if (cooling) {
            g.setColor(new Color(220, 150, 60));
            g.setStroke(new BasicStroke(4f));
            g.draw(new Arc2D.Double(ix - ir, iy - ir, ir * 2, ir * 2, 90, 360 * p.getParryReadyFraction(), Arc2D.OPEN));
        } else {
            g.setColor(new Color(110, 220, 255, 110));
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Double(ix - ir, iy - ir, ir * 2, ir * 2));
        }
        g.setStroke(new BasicStroke(1f));
        Theme.pixel(g);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, guard ? 1f : cooling ? 0.45f : 0.7f));
        g.drawImage(Assets.get("icon_shield"), (int) ix - 11, (int) iy - 11, 22, 22, null);
        g.setComposite(AlphaComposite.SrcOver);
        // efek kaca pecah saat guard habis
        if (p.getGuardBroken() > 0) {
            drawGlassBreak(g, cx, cy, p.getGuardBroken() / 0.6);
        }
        if (p.getBlockFlash() > 0) {
            Theme.smooth(g);
            double k = p.getBlockFlash() / 0.25;
            g.setColor(new Color(255, 255, 255, (int) (200 * k)));
            double r = (1 - k) * 0.9 * T + 8;
            g.setStroke(new BasicStroke(3f));
            g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
            g.setStroke(new BasicStroke(1f));
            Theme.pixel(g);
        }
    }

    private void drawGlassBreak(Graphics2D g, double cx, double cy, double k) {
        Theme.smooth(g);
        int alpha = (int) (255 * Math.max(0, Math.min(1, k)));
        g.setStroke(new BasicStroke(2f));
        double grow = (1 - k) * 14;
        for (int i = 0; i < 11; i++) {
            double a = i * Math.PI * 2 / 11 + 0.3;
            Path2D path = new Path2D.Double();
            double r0 = 8 + grow;
            path.moveTo(cx + Math.cos(a) * r0, cy + Math.sin(a) * r0);
            for (int s = 1; s <= 4; s++) {
                double rr = r0 + s * (11 + (i % 3) * 3) + grow;
                double aa = a + ((s % 2 == 0) ? 0.12 : -0.12) * (i % 2 == 0 ? 1 : -1);
                path.lineTo(cx + Math.cos(aa) * rr, cy + Math.sin(aa) * rr);
            }
            g.setColor(new Color(200, 235, 255, alpha));
            g.draw(path);
        }
        for (int i = 0; i < 14; i++) {
            double a = i * 0.9;
            double r = 26 + (i * 7) % 24 + grow * 1.5;
            double sx = cx + Math.cos(a) * r;
            double sy = cy + Math.sin(a) * r;
            Path2D tri = new Path2D.Double();
            tri.moveTo(sx, sy - 5);
            tri.lineTo(sx + 4, sy + 4);
            tri.lineTo(sx - 4, sy + 3);
            tri.closePath();
            g.setColor(new Color(190, 225, 255, alpha / 2));
            g.fill(tri);
            g.setColor(new Color(255, 255, 255, alpha));
            g.draw(tri);
        }
        g.setStroke(new BasicStroke(1f));
        Theme.pixel(g);
    }

    // ================================================================== efek
    private void drawEffects(Graphics2D g, GameWorld w) {
        Theme.smooth(g);
        g.setFont(Theme.ui(18));
        FontMetrics fm = g.getFontMetrics();
        for (Effect e : w.getEffects()) {
            double k = e.progress();
            int sx = (int) (e.getX() * T);
            int sy = (int) (e.getY() * T);
            Color base = new Color(e.getRgb());
            switch (e.getKind()) {
                case TEXT -> {
                    int a = (int) (255 * Math.min(1.0, (1 - k) * 2.2));
                    int y = sy - (int) (k * 30);
                    g.setColor(new Color(0, 0, 0, a * 2 / 3));
                    g.drawString(e.getText(), sx - fm.stringWidth(e.getText()) / 2 + 1, y + 1);
                    g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), a));
                    g.drawString(e.getText(), sx - fm.stringWidth(e.getText()) / 2, y);
                }
                case SPARK -> {
                    int a = (int) (255 * (1 - k));
                    g.setColor(new Color(255, 255, 255, a));
                    g.setStroke(new BasicStroke(2f));
                    for (int i = 0; i < 8; i++) {
                        double ang = i * Math.PI / 4;
                        double r0 = 4 + k * 10;
                        double r1 = 10 + k * 22;
                        g.drawLine((int) (sx + Math.cos(ang) * r0), (int) (sy + Math.sin(ang) * r0),
                                (int) (sx + Math.cos(ang) * r1), (int) (sy + Math.sin(ang) * r1));
                    }
                    g.setStroke(new BasicStroke(1f));
                }
                default -> { }
            }
        }
        Theme.pixel(g);
    }

    // ================================================================== cahaya dinamis
    private BufferedImage hole(int radius) {
        return holes.computeIfAbsent(radius, r -> {
            int d = r * 2;
            BufferedImage img = new BufferedImage(d, d, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < d; y++) {
                for (int x = 0; x < d; x++) {
                    double t = Math.hypot(x - r + 0.5, y - r + 0.5) / r;
                    double a = t >= 1 ? 0 : t < 0.28 ? 1 : Math.pow(1 - (t - 0.28) / 0.72, 1.7);
                    img.setRGB(x, y, ((int) (a * 255) << 24) | 0xFFFFFF);
                }
            }
            return img;
        });
    }

    private BufferedImage warmGlow(int radius) {
        return warm.computeIfAbsent(radius, r -> {
            int d = r * 2;
            BufferedImage img = new BufferedImage(d, d, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < d; y++) {
                for (int x = 0; x < d; x++) {
                    double t = Math.hypot(x - r + 0.5, y - r + 0.5) / r;
                    double a = t >= 1 ? 0 : Math.pow(1 - t, 2.0) * 0.20;
                    img.setRGB(x, y, ((int) (a * 255) << 24) | 0xFFA046);
                }
            }
            return img;
        });
    }

    private void cut(Graphics2D lg, double wx, double wy, double radiusTiles) {
        double sx = (wx * T - camX) / 2.0;
        double sy = (wy * T - camY) / 2.0;
        int r = Math.max(4, (int) Math.round(radiusTiles * T / 2.0));
        if (sx + r < 0 || sy + r < 0 || sx - r > LW || sy - r > LH) {
            return;
        }
        lg.drawImage(hole(r), (int) Math.round(sx) - r, (int) Math.round(sy) - r, null);
    }

    private void drawLight(Graphics2D g, GameWorld w, double time) {
        TileMap m = w.getMap();
        Player p = w.getPlayer();
        Graphics2D lg = lightLayer.createGraphics();
        lg.setComposite(AlphaComposite.Src);
        lg.setColor(new Color(0, 0, 0, GameConfig.AMBIENT_DARKNESS));
        lg.fillRect(0, 0, LW, LH);
        lg.setComposite(AlphaComposite.DstOut);

        double flicker = 1 + 0.03 * Math.sin(time * 13) + 0.015 * Math.sin(time * 29.7);
        double pr = GameConfig.TORCH_RADIUS * flicker;
        cut(lg, p.getX(), p.getY(), pr);

        double vx0 = camX / (double) T - 4;
        double vx1 = (camX + GameConfig.VIEW_W) / (double) T + 4;
        double vy0 = camY / (double) T - 4;
        double vy1 = (camY + GameConfig.VIEW_H) / (double) T + 4;
        int ti = 0;
        for (TileMap.Pos t : m.getTorches()) {
            ti++;
            if (t.x() < vx0 || t.x() > vx1 || t.y() < vy0 || t.y() > vy1) {
                continue;
            }
            double fl = 1 + 0.04 * Math.sin(time * 9 + ti * 1.7);
            cut(lg, t.cx(), t.cy() + 0.6, GameConfig.WALL_TORCH_RADIUS * fl);
        }
        for (GameObject o : w.getObjects()) {
            double r = o.getLightRadius();
            if (r > 0) {
                cut(lg, o.getX(), o.getY(), r);
            }
        }
        if (m.isGateOpen()) {
            TileMap.Pos b = m.getBoss();
            cut(lg, b.cx(), b.cy() + 0.5, GameConfig.BOSS_LIGHT_RADIUS);
            cut(lg, b.cx() - 4.2, b.cy() + 2.2, 5.0);
            cut(lg, b.cx() + 4.2, b.cy() + 2.2, 5.0);
        }
        for (Hazard h : w.getHazards()) {
            cut(lg, h.getOx(), h.getOy(), 2.0);
        }
        lg.dispose();

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(lightLayer, 0, 0, GameConfig.VIEW_W, GameConfig.VIEW_H, null);
        // pendar hangat obor
        int wr = (int) Math.round(pr * T);
        g.drawImage(warmGlow(wr), (int) Math.round(screenX(p.getX())) - wr, (int) Math.round(screenY(p.getY())) - wr, null);
        Theme.pixel(g);
    }
}
