package com.goldengate.view;

import com.goldengate.config.GameConfig;
import com.goldengate.logic.Crafting;
import com.goldengate.logic.GameWorld;
import com.goldengate.model.Inventory;
import com.goldengate.model.ItemType;
import com.goldengate.model.KeyType;
import com.goldengate.model.Material;
import com.goldengate.model.Player;
import com.goldengate.model.StatType;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;

/** Menu Tab: tiga tab, yaitu Profil (level & statistik), Tas (inventori & hotbar), dan Crafting. */
public class InventoryOverlay {

    private static final String[] TABS = {"PROFIL", "TAS", "CRAFTING"};

    private final Rectangle[] tabRect = new Rectangle[TABS.length];
    private final Rectangle[] upgradeBtn = new Rectangle[3];
    private final Rectangle[] slotRect = new Rectangle[GameConfig.BACKPACK_SLOTS];
    private final Rectangle[] craftBtn = new Rectangle[Crafting.RECIPES.size()];
    private int tab;
    private int hoverSlot = -1;
    private int hoverCraft = -1;

    public InventoryOverlay() {
        for (int i = 0; i < tabRect.length; i++) {
            tabRect[i] = new Rectangle();
        }
        for (int i = 0; i < upgradeBtn.length; i++) {
            upgradeBtn[i] = new Rectangle();
        }
        for (int i = 0; i < slotRect.length; i++) {
            slotRect[i] = new Rectangle();
        }
        for (int i = 0; i < craftBtn.length; i++) {
            craftBtn[i] = new Rectangle();
        }
    }

    public void render(Graphics2D g, GameWorld world, double time) {
        Player p = world.getPlayer();
        Theme.smooth(g);
        g.setColor(new Color(0, 4, 14, 190));
        g.fillRect(0, 0, GameConfig.VIEW_W, GameConfig.VIEW_H);
        int px = 130;
        int py = 60;
        Theme.panel(g, px, py, 1020, 600);
        g.setFont(Theme.title(32));
        Theme.shadow(g, "WILLIAM", px + 34, py + 56, Theme.ACCENT);
        // tab
        for (int i = 0; i < TABS.length; i++) {
            Rectangle r = tabRect[i];
            r.setBounds(px + 400 + i * 190, py + 22, 176, 44);
            boolean on = i == tab;
            g.setColor(on ? Theme.PANEL_LIGHT : Theme.PANEL);
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(on ? Theme.ACCENT : Theme.ACCENT_DARK);
            g.fillRect(r.x, r.y, r.width, 3);
            g.fillRect(r.x, r.y, 3, r.height);
            g.fillRect(r.x + r.width - 3, r.y, 3, r.height);
            g.setFont(Theme.ui(20));
            Theme.centered(g, TABS[i], r.x + r.width / 2, r.y + 29, on ? Color.WHITE : Theme.DIM);
        }
        g.setColor(Theme.ACCENT_DARK);
        g.fillRect(px + 20, py + 78, 980, 2);

        String info;
        switch (tab) {
            case 0 -> info = drawProfile(g, p, px, py, time);
            case 1 -> info = drawBag(g, p, px, py);
            default -> info = drawCrafting(g, p, px, py);
        }
        g.setFont(Theme.plain(16));
        Theme.shadow(g, info, px + 34, py + 576, Theme.TEXT);
        g.setFont(Theme.plain(15));
        Theme.shadow(g, "Tab / Esc: tutup", px + 1020 - 190, py + 576, Theme.DIM);
        Theme.pixel(g);
    }

    // ------------------------------------------------------------------ tab Profil
    private String drawProfile(Graphics2D g, Player p, int px, int py, double time) {
        int lx = px + 34;
        int ly = py + 104;
        g.setFont(Theme.ui(22));
        Theme.shadow(g, "Level & Statistik", lx, ly + 14, Theme.TEXT);
        g.drawImage(Assets.get("icon_xp"), lx + 400, ly - 6, 26, 26, null);
        g.setFont(Theme.ui(24));
        Theme.shadow(g, "XP: " + p.getXp(), lx + 434, ly + 16, Theme.GOLD);
        int row = ly + 44;
        for (StatType s : StatType.values()) {
            drawStatRow(g, p, s, lx, row);
            row += 130;
        }
        // kanan: kunci dan ringkasan
        int rx = px + 600;
        g.setFont(Theme.ui(22));
        Theme.shadow(g, "Kunci", rx, ly + 14, Theme.TEXT);
        int kx = rx;
        for (KeyType k : KeyType.values()) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p.hasKey(k) ? 1f : 0.25f));
            g.drawImage(Assets.get(k.getIconKey()), kx, ly + 30, 56, 56, null);
            g.setComposite(AlphaComposite.SrcOver);
            kx += 80;
        }
        g.setFont(Theme.plain(17));
        int yy = ly + 130;
        String[] lines = {
            "Nyawa: " + p.getLives() + " / " + GameConfig.MAX_LIVES,
            "Health: " + p.getHealth() + " / " + p.getMaxHealth(),
            "Stamina: " + Math.round(p.getStamina()) + " / " + Math.round(p.getMaxStamina()),
            "Light attack: " + p.getLightDamage() + "   Heavy attack: " + p.getHeavyDamage(),
            p.getDamageBuffTime() > 0 ? "Buff damage: " + String.format("%.1f", p.getDamageBuffTime()) + " dtk" : "Buff damage: -"
        };
        for (String l : lines) {
            Theme.shadow(g, l, rx, yy, Theme.TEXT);
            yy += 30;
        }
        return "Naikkan Health, Stamina, dan Damage (maks. Lv " + GameConfig.MAX_LEVEL + ") dengan XP dari mengalahkan monster.";
    }

    private void drawStatRow(Graphics2D g, Player p, StatType s, int x, int y) {
        g.setFont(Theme.ui(22));
        Theme.shadow(g, s.getLabel(), x, y + 20, Theme.TEXT);
        int lv = p.getLevel(s);
        for (int i = 0; i < GameConfig.MAX_LEVEL; i++) {
            g.setColor(i < lv ? Theme.ACCENT : new Color(28, 40, 72));
            g.fillRect(x + 170 + i * 36, y + 2, 30, 22);
            g.setColor(Theme.ACCENT_DARK);
            g.drawRect(x + 170 + i * 36, y + 2, 30, 22);
        }
        g.setFont(Theme.ui(16));
        Theme.shadow(g, "Lv " + lv + "/" + GameConfig.MAX_LEVEL, x + 360, y + 20, Theme.DIM);
        g.setFont(Theme.plain(17));
        String value = switch (s) {
            case HEALTH -> "Health maks " + p.getMaxHealth() + "  (+" + GameConfig.HEALTH_PER_LEVEL + "/level)";
            case STAMINA -> "Stamina maks " + Math.round(p.getMaxStamina()) + "  (+" + GameConfig.STAMINA_PER_LEVEL + "/level)";
            case DAMAGE -> "Light " + (GameConfig.PLAYER_BASE_LIGHT + GameConfig.LIGHT_PER_LEVEL * (lv - 1))
                    + "  /  Heavy " + (GameConfig.PLAYER_BASE_HEAVY + GameConfig.HEAVY_PER_LEVEL * (lv - 1));
        };
        Theme.shadow(g, value, x, y + 52, Theme.TEXT);
        Rectangle r = upgradeBtn[s.ordinal()];
        r.setBounds(x, y + 64, 440, 36);
        int cost = p.getUpgradeCost(s);
        boolean can = p.canUpgrade(s);
        g.setColor(can ? Theme.PANEL_LIGHT : new Color(18, 24, 42));
        g.fillRect(r.x, r.y, r.width, r.height);
        g.setColor(can ? Theme.ACCENT : new Color(60, 70, 96));
        g.drawRect(r.x, r.y, r.width, r.height);
        g.setFont(Theme.ui(18));
        String label = cost < 0 ? "LEVEL MAKSIMUM" : "Naikkan  (" + cost + " XP)";
        Theme.centered(g, label, r.x + r.width / 2, r.y + 25, can ? Color.WHITE : Theme.DIM);
    }

    // ------------------------------------------------------------------ tab Tas
    private String drawBag(Graphics2D g, Player p, int px, int py) {
        Inventory inv = p.getInventory();
        int lx = px + 34;
        int ly = py + 104;
        g.setFont(Theme.ui(22));
        Theme.shadow(g, "Tas  (" + inv.totalItems() + " item)", lx, ly + 14, Theme.TEXT);
        int sz = 112;
        int sy0 = ly + 34;
        for (int i = 0; i < inv.size(); i++) {
            int cx = lx + (i % 3) * (sz + 12);
            int cy = sy0 + (i / 3) * (sz + 10) ;
            slotRect[i].setBounds(cx, cy, sz, sz - 14);
            g.setColor(i == hoverSlot ? Theme.PANEL_LIGHT : Theme.PANEL);
            g.fillRect(cx, cy, sz, sz - 14);
            g.setColor(i == hoverSlot ? Theme.ACCENT : Theme.ACCENT_DARK);
            g.drawRect(cx, cy, sz, sz - 14);
            Inventory.Stack st = inv.get(i);
            if (!st.isEmpty()) {
                g.drawImage(Assets.get(st.getType().getIconKey()), cx + 24, cy + 10, 64, 64, null);
                g.setFont(Theme.ui(18));
                Theme.shadow(g, "x" + st.getCount(), cx + sz - 44, cy + sz - 22, Color.WHITE);
            }
        }
        // kanan: hotbar
        int rx = px + 600;
        g.setFont(Theme.ui(22));
        Theme.shadow(g, "Hotbar", rx, ly + 14, Theme.TEXT);
        for (int i = 0; i < 3; i++) {
            int hx = rx + i * 96;
            int hy = ly + 34;
            g.setColor(Theme.PANEL);
            g.fillRect(hx, hy, 84, 84);
            g.setColor(Theme.ACCENT);
            g.drawRect(hx, hy, 84, 84);
            g.setFont(Theme.ui(14));
            Theme.shadow(g, Integer.toString(i + 1), hx + 6, hy + 16, Theme.DIM);
            if (i == 0) {
                g.drawImage(Assets.get("icon_sword"), hx + 14, hy + 14, 56, 56, null);
            } else if (inv.getHotbar(i - 1) != null) {
                g.drawImage(Assets.get(inv.getHotbar(i - 1).getIconKey()), hx + 14, hy + 14, 56, 56, null);
            }
        }
        g.setFont(Theme.plain(17));
        int yy = ly + 160;
        for (String l : new String[]{
            "Klik kiri pada potion: pasang ke slot 2.",
            "Klik kanan: pasang ke slot 3.",
            "Pakai dengan tombol 2 / 3 saat bermain.",
            "Slot 1 selalu pedang William."}) {
            Theme.shadow(g, l, rx, yy, Theme.TEXT);
            yy += 28;
        }
        if (hoverSlot >= 0 && !inv.get(hoverSlot).isEmpty()) {
            ItemType t = inv.get(hoverSlot).getType();
            return t.getLabel() + ": " + t.getDescription();
        }
        return "Tas berisi 9 slot, tiap slot menampung maksimal " + GameConfig.STACK_MAX + " potion.";
    }

    // ------------------------------------------------------------------ tab Crafting
    private String drawCrafting(Graphics2D g, Player p, int px, int py) {
        int lx = px + 34;
        int ly = py + 104;
        g.setFont(Theme.ui(22));
        Theme.shadow(g, "Bahan", lx, ly + 14, Theme.TEXT);
        int mx = lx + 120;
        for (Material m : Material.values()) {
            g.drawImage(Assets.get(m.getIconKey()), mx, ly - 8, 32, 32, null);
            g.setFont(Theme.ui(20));
            Theme.shadow(g, "x" + p.getMaterial(m), mx + 38, ly + 16, Color.WHITE);
            mx += 160;
        }
        Theme.shadow(g, "Tas: " + p.getInventory().totalItems() + "/" + (GameConfig.BACKPACK_SLOTS * GameConfig.STACK_MAX),
                px + 800, ly + 16, Theme.DIM);
        int y = ly + 44;
        for (int i = 0; i < Crafting.RECIPES.size(); i++) {
            Crafting.Recipe r = Crafting.RECIPES.get(i);
            boolean can = Crafting.canAfford(p, r);
            g.setColor(i == hoverCraft ? Theme.PANEL_LIGHT : Theme.PANEL);
            g.fillRect(lx, y, 950, 74);
            g.setColor(can ? Theme.ACCENT : Theme.ACCENT_DARK);
            g.drawRect(lx, y, 950, 74);
            g.drawImage(Assets.get(r.result().getIconKey()), lx + 12, y + 8, 56, 56, null);
            g.setFont(Theme.ui(22));
            Theme.shadow(g, r.name(), lx + 84, y + 32, Color.WHITE);
            g.setFont(Theme.plain(15));
            Theme.shadow(g, r.result().getDescription().replace(" Hasil crafting.", ""), lx + 84, y + 56, Theme.DIM);
            int cx = lx + 470;
            for (Material m : Material.values()) {
                int need = r.costOf(m);
                if (need <= 0) {
                    continue;
                }
                g.drawImage(Assets.get(m.getIconKey()), cx, y + 22, 30, 30, null);
                g.setFont(Theme.ui(18));
                boolean ok = p.getMaterial(m) >= need;
                Theme.shadow(g, p.getMaterial(m) + "/" + need, cx + 34, y + 44, ok ? Theme.GREEN : Theme.RED);
                cx += 112;
            }
            Rectangle b = craftBtn[i];
            b.setBounds(lx + 950 - 130, y + 17, 114, 40);
            g.setColor(can ? Theme.PANEL_LIGHT : new Color(18, 24, 42));
            g.fillRect(b.x, b.y, b.width, b.height);
            g.setColor(can ? Theme.ACCENT : new Color(60, 70, 96));
            g.drawRect(b.x, b.y, b.width, b.height);
            g.setFont(Theme.ui(18));
            Theme.centered(g, "BUAT", b.x + b.width / 2, b.y + 27, can ? Color.WHITE : Theme.DIM);
            y += 82;
        }
        return "Bahan didapat dari monster: Taring (Orc), Lendir (Crank), Kristal (Lurker).";
    }

    // ------------------------------------------------------------------ input
    public void onMove(int lx, int ly) {
        hoverSlot = -1;
        hoverCraft = -1;
        for (int i = 0; i < slotRect.length; i++) {
            if (tab == 1 && slotRect[i].contains(lx, ly)) {
                hoverSlot = i;
            }
        }
        for (int i = 0; i < craftBtn.length; i++) {
            if (tab == 2 && craftBtn[i].contains(lx, ly)) {
                hoverCraft = i;
            }
        }
    }

    /** Menangani klik. Dipanggil dari EDT. */
    public void onClick(GameWorld world, int lx, int ly, int button) {
        for (int i = 0; i < tabRect.length; i++) {
            if (tabRect[i].contains(lx, ly)) {
                tab = i;
                Audio.get().sfx("click");
                return;
            }
        }
        if (tab == 0) {
            for (StatType s : StatType.values()) {
                if (upgradeBtn[s.ordinal()].contains(lx, ly)) {
                    world.upgrade(s);
                    return;
                }
            }
        } else if (tab == 1) {
            for (int i = 0; i < slotRect.length; i++) {
                if (slotRect[i].contains(lx, ly)) {
                    Inventory inv = world.getPlayer().getInventory();
                    Inventory.Stack st = inv.get(i);
                    if (st.isEmpty()) {
                        return;
                    }
                    int target = button == MouseEvent.BUTTON3 ? 1 : 0;
                    synchronized (world) {
                        inv.assignHotbar(target, st.getType());
                    }
                    Audio.get().sfx("click");
                    world.toast(st.getType().getLabel() + " dipasang di slot " + (target + 2));
                    return;
                }
            }
        } else {
            for (int i = 0; i < craftBtn.length; i++) {
                if (craftBtn[i].contains(lx, ly)) {
                    world.craft(i);
                    return;
                }
            }
        }
    }
}
