package com.goldengate.view;

import com.goldengate.config.GameConfig;
import com.goldengate.logic.GameWorld;
import com.goldengate.logic.Scoring;
import com.goldengate.model.Hazard;
import com.goldengate.model.Hydra;
import com.goldengate.model.Interactable;
import com.goldengate.model.Inventory;
import com.goldengate.model.ItemType;
import com.goldengate.model.KeyType;
import com.goldengate.model.Player;
import com.goldengate.model.StatType;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Path2D;

/** Tampilan HUD di atas dunia: health, stamina, nyawa, skor, hotbar, kunci, boss bar, peringatan. */
public class HudRenderer {

    private static final int W = GameConfig.VIEW_W;
    private static final int H = GameConfig.VIEW_H;

    public void render(Graphics2D g, GameWorld world, double time) {
        Player p = world.getPlayer();
        Theme.smooth(g);
        drawLowHealth(g, p, time);
        drawHazardWarning(g, world, time);
        drawTopLeft(g, p, time);
        drawTopRight(g, world, p);
        drawBossBar(g, world, p, time);
        drawHotbar(g, p);
        drawPromptAndToast(g, world);
        drawHint(g, world);
        drawNotices(g, world, time);
        Theme.pixel(g);
    }

    private void drawLowHealth(Graphics2D g, Player p, double time) {
        double frac = p.getHealth() / (double) p.getMaxHealth();
        if (frac > 0.3 || p.isDead()) {
            return;
        }
        float a = (float) (0.25 + 0.2 * Math.sin(time * 6)) * (float) (1 - frac / 0.3);
        a = Math.max(0.05f, Math.min(0.6f, a));
        RadialGradientPaint rp = new RadialGradientPaint(W / 2f, H / 2f, W * 0.62f, new float[]{0.55f, 1f},
                new Color[]{new Color(180, 0, 0, 0), new Color(180, 0, 0, (int) (255 * a))});
        g.setPaint(rp);
        g.fillRect(0, 0, W, H);
        g.setPaint(null);
    }

    private void bar(Graphics2D g, int x, int y, int w, int h, double frac, Color fill, Color back) {
        g.setColor(new Color(0, 0, 0, 220));
        g.fillRect(x - 2, y - 2, w + 4, h + 4);
        g.setColor(back);
        g.fillRect(x, y, w, h);
        g.setColor(fill);
        g.fillRect(x, y, (int) (w * Math.max(0, Math.min(1, frac))), h);
        g.setColor(new Color(255, 255, 255, 50));
        g.fillRect(x, y, (int) (w * Math.max(0, Math.min(1, frac))), h / 3);
    }

    private void drawTopLeft(Graphics2D g, Player p, double time) {
        Theme.panel(g, 16, 16, 372, 128);
        for (int i = 0; i < GameConfig.MAX_LIVES; i++) {
            g.drawImage(Assets.get(i < p.getLives() ? "icon_heart_full" : "icon_heart_empty"), 30 + i * 34, 26, 28, 28, null);
        }
        g.setFont(Theme.ui(13));
        Theme.shadow(g, "NYAWA", 140, 46, Theme.DIM);
        bar(g, 30, 64, 340, 22, p.getHealth() / (double) p.getMaxHealth(), new Color(222, 56, 70), new Color(70, 20, 28));
        g.setFont(Theme.ui(14));
        Theme.shadow(g, "HP " + p.getHealth() + " / " + p.getMaxHealth(), 38, 80, Color.WHITE);
        Color sc = p.isExhausted() ? new Color(200, 120, 60) : new Color(70, 200, 100);
        bar(g, 30, 96, 280, 14, p.getStamina() / p.getMaxStamina(), sc, new Color(20, 60, 30));
        g.setFont(Theme.ui(12));
        Theme.shadow(g, "STAMINA " + Math.round(p.getStamina()) + " / " + Math.round(p.getMaxStamina()), 36, 107, Color.WHITE);
        g.drawImage(Assets.get("icon_xp"), 30, 116, 20, 20, null);
        g.setFont(Theme.ui(14));
        Theme.shadow(g, "XP " + p.getXp(), 54, 132, Theme.GOLD);
        boolean can = false;
        for (StatType s : StatType.values()) {
            can |= p.canUpgrade(s);
        }
        if (can && (int) (time * 2) % 2 == 0) {
            Theme.shadow(g, "[Tab] Naikkan statistik!", 130, 132, new Color(255, 230, 120));
        }
    }

    private void drawTopRight(Graphics2D g, GameWorld w, Player p) {
        int x = W - 16 - 300;
        Theme.panel(g, x, 16, 300, 128);
        g.setFont(Theme.ui(14));
        Theme.shadow(g, "SKOR", x + 20, 46, Theme.DIM);
        g.setFont(Theme.ui(24));
        String score = String.format("%,d", w.getScore());
        Theme.shadow(g, score, x + 280 - g.getFontMetrics().stringWidth(score), 48, Theme.GOLD);
        g.setFont(Theme.ui(14));
        Theme.shadow(g, "WAKTU", x + 20, 74, Theme.DIM);
        g.setFont(Theme.ui(20));
        String t = Scoring.formatTime((long) w.getPlaySeconds());
        Theme.shadow(g, t, x + 280 - g.getFontMetrics().stringWidth(t), 76, Theme.TEXT);
        g.setFont(Theme.ui(12));
        Theme.shadow(g, w.getNickname() + "  |  " + w.getDifficulty().getTitle(), x + 20, 98, Theme.DIM);
        int kx = x + 20;
        for (KeyType k : KeyType.values()) {
            boolean has = p.hasKey(k);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, has ? 1f : 0.25f));
            g.drawImage(Assets.get(k.getIconKey()), kx, 106, 28, 28, null);
            g.setComposite(AlphaComposite.SrcOver);
            kx += 36;
        }
        g.setFont(Theme.ui(12));
        Theme.shadow(g, "Kunci " + p.getKeys().size() + "/3", kx + 6, 126, Theme.TEXT);
    }

    private void drawHotbar(Graphics2D g, Player p) {
        Inventory inv = p.getInventory();
        int size = 64;
        int gap = 8;
        int x0 = W / 2 - (3 * size + 2 * gap) / 2;
        int y = H - size - 22;
        for (int i = 0; i < 3; i++) {
            int x = x0 + i * (size + gap);
            Theme.panel(g, x, y, size, size);
            g.setFont(Theme.ui(12));
            Theme.shadow(g, Integer.toString(i + 1), x + 8, y + 18, Theme.DIM);
            if (i == 0) {
                g.drawImage(Assets.get("icon_sword"), x + 12, y + 12, 40, 40, null);
                g.setColor(new Color(0, 0, 0, 200));
                g.fillRect(x + 8, y + size - 10, size - 16, 5);
                g.setColor(p.getHeavyCooldownFraction() >= 1 ? new Color(255, 190, 60) : new Color(140, 100, 40));
                g.fillRect(x + 8, y + size - 10, (int) ((size - 16) * p.getHeavyCooldownFraction()), 5);
            } else {
                ItemType t = inv.getHotbar(i - 1);
                if (t != null) {
                    int c = inv.count(t);
                    g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, c > 0 ? 1f : 0.3f));
                    g.drawImage(Assets.get(t.getIconKey()), x + 12, y + 12, 40, 40, null);
                    g.setComposite(AlphaComposite.SrcOver);
                    g.setFont(Theme.ui(16));
                    Theme.shadow(g, "x" + c, x + size - 28, y + size - 8, Color.WHITE);
                }
            }
        }
        if (p.getDamageBuffTime() > 0) {
            g.setFont(Theme.ui(15));
            Theme.centered(g, String.format("DAMAGE +%d  (%.1fs)", GameConfig.DAMAGE_POTION, p.getDamageBuffTime()),
                    W / 2, y - 12, new Color(255, 170, 60));
        }
    }

    private void drawPromptAndToast(Graphics2D g, GameWorld w) {
        Interactable it = w.nearestInteractable();
        if (it != null) {
            g.setFont(Theme.ui(18));
            Theme.centered(g, "[E] / Klik Kiri:  " + it.getPrompt(), W / 2, H - 126, Theme.GOLD);
        }
        String toast = w.getToast();
        if (!toast.isEmpty()) {
            g.setFont(Theme.ui(18));
            FontMetrics fm = g.getFontMetrics();
            int tw = fm.stringWidth(toast) + 40;
            float a = (float) w.getToastAlpha();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.05f, a)));
            Theme.panel(g, W / 2 - tw / 2, H - 196, tw, 44);
            Theme.centered(g, toast, W / 2, H - 167, Theme.TEXT);
            g.setComposite(AlphaComposite.SrcOver);
        }
    }

    private void drawHint(Graphics2D g, GameWorld w) {
        if (w.getPlaySeconds() > 25) {
            return;
        }
        float a = (float) Math.min(1.0, (25 - w.getPlaySeconds()) / 4.0);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
        g.setFont(Theme.plain(14));
        String[] lines = {
            "WASD  gerak     Shift  lari     Klik kiri  serang / interaksi     Klik kanan  heavy attack",
            "Tahan Space  parry     E  interaksi     2 / 3  pakai potion     Tab  inventori & statistik     Esc  jeda"
        };
        for (int i = 0; i < lines.length; i++) {
            Theme.shadow(g, lines[i], 24, H - 118 + i * 20, Theme.TEXT);
        }
        g.setComposite(AlphaComposite.SrcOver);
    }

    private void drawBossBar(Graphics2D g, GameWorld w, Player p, double time) {
        Hydra h = w.getHydra();
        if (h == null || h.isDead() || !w.getMap().isInBossRoom(p.getX(), p.getY())) {
            return;
        }
        int bw = 560;
        int x = W / 2 - bw / 2 - 40;
        int y = 156;
        g.setFont(Theme.ui(18));
        Theme.shadow(g, h.getPhase().name() + "  -  Fase " + h.getPhase().number() + "/3", x, y + 16, new Color(255, 215, 120));
        Color col = switch (h.getPhase().number()) {
            case 1 -> new Color(60, 190, 150);
            case 2 -> new Color(230, 70, 60);
            default -> new Color(160, 120, 220);
        };
        bar(g, x, y + 26, bw, 22, h.getHealth() / (double) h.getMaxHealth(), col, new Color(20, 20, 30));
        g.setFont(Theme.ui(13));
        Theme.shadow(g, h.getHealth() + " / " + h.getMaxHealth() + (h.isTransitioning() ? "   KEBAL - kepala terpotong!" : ""),
                x + 8, y + 42, Color.WHITE);
        for (int i = 0; i < 3; i++) {
            boolean alive = i < h.getHeadsLeft();
            int cx = x + bw + 28 + i * 34;
            g.setColor(alive ? new Color(70, 200, 160) : new Color(60, 40, 50));
            g.fillOval(cx - 12, y + 24, 26, 26);
            g.setColor(alive ? Color.WHITE : new Color(160, 60, 70));
            g.drawOval(cx - 12, y + 24, 26, 26);
            if (!alive) {
                g.drawLine(cx - 7, y + 29, cx + 7, y + 45);
                g.drawLine(cx + 7, y + 29, cx - 7, y + 45);
            }
        }
    }

    private void drawHazardWarning(Graphics2D g, GameWorld w, double time) {
        Hazard best = null;
        for (Hazard h : w.getHazards()) {
            if (!h.isFired() && (best == null || h.getAge() < best.getAge())) {
                best = h;
            }
        }
        if (best == null) {
            return;
        }
        boolean on = (int) (time * 8) % 2 == 0;
        g.setFont(Theme.title(40));
        String s = "AWAS!  " + best.getLabel();
        FontMetrics fm = g.getFontMetrics();
        int cx = W / 2;
        int y = 190;
        g.setColor(new Color(0, 0, 0, 130));
        g.fillRect(cx - fm.stringWidth(s) / 2 - 70, y - 44, fm.stringWidth(s) + 140, 62);
        Theme.centered(g, s, cx, y, on ? new Color(255, 70, 60) : new Color(255, 190, 80));
        for (int side = -1; side <= 1; side += 2) {
            int tx = cx + side * (fm.stringWidth(s) / 2 + 36);
            Path2D tri = new Path2D.Double();
            tri.moveTo(tx, y - 36);
            tri.lineTo(tx + 22, y + 6);
            tri.lineTo(tx - 22, y + 6);
            tri.closePath();
            g.setColor(on ? new Color(255, 200, 60) : new Color(255, 80, 60));
            g.fill(tri);
            g.setColor(Color.BLACK);
            g.setFont(Theme.ui(26));
            g.drawString("!", tx - 4, y + 2);
            g.setFont(Theme.title(40));
        }
    }

    private void drawNotices(Graphics2D g, GameWorld w, double time) {
        if (w.getResetNotice() > 0) {
            g.setFont(Theme.ui(22));
            Theme.panel(g, W / 2 - 400, 170, 800, 54);
            Theme.centered(g, "NYAWA HABIS!  Level, item, kunci, skor, dan timer di-reset.", W / 2, 205, new Color(255, 120, 110));
        }
        if (w.isDying() || w.getPlayer().isDead()) {
            g.setColor(new Color(90, 0, 0, 120));
            g.fillRect(0, 0, W, H);
            g.setFont(Theme.title(64));
            Theme.centered(g, "KAMU MATI", W / 2, H / 2, new Color(255, 90, 90));
        }
    }
}
