package com.goldengate.view;

import com.goldengate.config.GameConfig;
import com.goldengate.controller.AppController;
import com.goldengate.controller.GameLoop;
import com.goldengate.exception.SaveFileException;
import com.goldengate.logic.GameWorld;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;

/** Layar permainan: kanvas dunia, HUD, input keyboard/mouse, menu Tab dan Esc. */
public class GameScreen extends JPanel implements Screen {

    private enum Mode { PLAY, INVENTORY, PAUSE }

    private final AppController app;
    private final GameWorld world;
    private final WorldRenderer renderer = new WorldRenderer();
    private final HudRenderer hud = new HudRenderer();
    private final InventoryOverlay inventory = new InventoryOverlay();
    private final PauseOverlay pause;
    private final GameLoop loop;

    private volatile Mode mode = Mode.PLAY;
    private volatile boolean up;
    private volatile boolean down;
    private volatile boolean left;
    private volatile boolean right;
    private volatile boolean shift;
    private volatile boolean space;
    private volatile boolean leftHeld;
    private volatile double lastAim = Math.PI / 2;
    private volatile int mouseX = GameConfig.VIEW_W / 2;
    private volatile int mouseY = GameConfig.VIEW_H / 2;
    private volatile boolean handlingEvent;
    private double time;
    private double scale = 1;
    private int offX;
    private int offY;

    public GameScreen(AppController app, GameWorld world) {
        this.app = app;
        this.world = world;
        this.pause = new PauseOverlay(this::resume, this::saveGame, this::quitToMenu);
        this.loop = new GameLoop(this::tick, this::repaint);
        setBackground(Color.BLACK);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        setDoubleBuffered(true);
        world.setSoundSink(name -> Audio.get().sfx(name));
        installInput();
    }

    public GameWorld getWorld() {
        return world;
    }

    // ------------------------------------------------------------------ siklus layar
    @Override
    public void onShow() {
        up = down = left = right = shift = space = leftHeld = false;
        mode = Mode.PLAY;
        handlingEvent = false;
        loop.setPaused(false);
        loop.start();
        requestFocusInWindow();
        Audio.get().music(world.getStage() == GameWorld.Stage.BOSS ? "music_boss" : "music_dungeon");
    }

    @Override
    public void onHide() {
        loop.setPaused(true);
        loop.stop();
    }

    /** Dipanggil saat layar dibuang untuk selamanya. */
    public void dispose() {
        loop.stop();
    }

    // ------------------------------------------------------------------ logika per tick (thread loop)
    private void tick() {
        if (mode != Mode.PLAY || handlingEvent) {
            return;
        }
        time += GameConfig.DT;
        var in = world.getInput();
        in.moveX = (right ? 1 : 0) - (left ? 1 : 0);
        in.moveY = (down ? 1 : 0) - (up ? 1 : 0);
        in.sprint = shift;
        in.guardHeld = space;
        // arah hadap mengikuti WASD (mouse hanya untuk klik serang / interaksi)
        if (in.moveX != 0 || in.moveY != 0) {
            lastAim = Math.atan2(in.moveY, in.moveX);
        }
        in.aimAngle = lastAim;
        if (leftHeld) {
            synchronized (world) {
                world.getPlayer().tryLightAttack(world);
            }
        }
        world.update(GameConfig.DT);
        Audio.get().music(world.getStage() == GameWorld.Stage.BOSS ? "music_boss" : "music_dungeon");
        if (world.hasEvents()) {
            GameWorld.GameEvent ev = world.pollEvent();
            if (ev != null) {
                handlingEvent = true;
                SwingUtilities.invokeLater(() -> {
                    up = down = left = right = shift = space = leftHeld = false;
                    app.handleGameEvent(this, ev);
                });
            }
        }
    }

    // ------------------------------------------------------------------ menggambar
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        scale = Math.min(getWidth() / (double) GameConfig.VIEW_W, getHeight() / (double) GameConfig.VIEW_H);
        offX = (int) ((getWidth() - GameConfig.VIEW_W * scale) / 2);
        offY = (int) ((getHeight() - GameConfig.VIEW_H * scale) / 2);
        g.translate(offX, offY);
        g.scale(scale, scale);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setClip(0, 0, GameConfig.VIEW_W, GameConfig.VIEW_H);
        AffineTransform logical = g.getTransform();
        synchronized (world) {
            renderer.render(g, world, time);
            g.setTransform(logical);
            hud.render(g, world, time);
            if (mode == Mode.INVENTORY) {
                inventory.render(g, world, time);
            } else if (mode == Mode.PAUSE) {
                pause.render(g);
            }
        }
        g.dispose();
    }

    private int lx(MouseEvent e) {
        return (int) ((e.getX() - offX) / scale);
    }

    private int ly(MouseEvent e) {
        return (int) ((e.getY() - offY) / scale);
    }

    // ------------------------------------------------------------------ input
    private void installInput() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                onKey(e.getKeyCode(), true);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                onKey(e.getKeyCode(), false);
            }
        });
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                onMouse(e, true);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                onMouse(e, false);
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = lx(e);
                mouseY = ly(e);
                if (mode == Mode.INVENTORY) {
                    inventory.onMove(mouseX, mouseY);
                } else if (mode == Mode.PAUSE) {
                    pause.onMove(mouseX, mouseY);
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouseMoved(e);
                if (mode == Mode.PAUSE) {
                    pause.onDrag(lx(e), ly(e));
                }
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private void onKey(int code, boolean pressed) {
        switch (code) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> up = pressed;
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> down = pressed;
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> left = pressed;
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> right = pressed;
            case KeyEvent.VK_SHIFT -> shift = pressed;
            case KeyEvent.VK_SPACE -> space = pressed;
            default -> { }
        }
        if (!pressed) {
            return;
        }
        switch (code) {
            case KeyEvent.VK_TAB -> toggleInventory();
            case KeyEvent.VK_ESCAPE -> {
                if (mode == Mode.INVENTORY) {
                    setMode(Mode.PLAY);
                } else if (mode == Mode.PAUSE) {
                    resume();
                } else if (!handlingEvent) {
                    setMode(Mode.PAUSE);
                }
            }
            case KeyEvent.VK_E -> {
                if (mode == Mode.PLAY && !handlingEvent) {
                    world.interact();
                }
            }
            case KeyEvent.VK_1 -> {
                if (mode == Mode.PLAY) {
                    world.toast("Slot 1: Pedang (senjata utama, tidak bisa diganti).");
                }
            }
            case KeyEvent.VK_2 -> {
                if (mode == Mode.PLAY) {
                    world.useHotbar(0);
                }
            }
            case KeyEvent.VK_3 -> {
                if (mode == Mode.PLAY) {
                    world.useHotbar(1);
                }
            }
            default -> { }
        }
    }

    private void toggleInventory() {
        if (handlingEvent) {
            return;
        }
        if (mode == Mode.INVENTORY) {
            setMode(Mode.PLAY);
        } else if (mode == Mode.PLAY) {
            setMode(Mode.INVENTORY);
        }
    }

    private void setMode(Mode m) {
        mode = m;
        up = down = left = right = shift = space = leftHeld = false;
        loop.setPaused(m != Mode.PLAY);
    }

    private void resume() {
        setMode(Mode.PLAY);
        requestFocusInWindow();
    }

    private void onMouse(MouseEvent e, boolean pressed) {
        int x = lx(e);
        int y = ly(e);
        mouseX = x;
        mouseY = y;
        if (mode == Mode.INVENTORY) {
            if (pressed) {
                inventory.onClick(world, x, y, e.getButton());
            }
            return;
        }
        if (mode == Mode.PAUSE) {
            if (pressed) {
                pause.onPress(x, y);
            } else {
                pause.onRelease();
            }
            return;
        }
        if (handlingEvent) {
            return;
        }
        if (e.getButton() == MouseEvent.BUTTON1) {
            leftHeld = pressed;
            if (pressed) {
                world.leftClick(renderer.worldX(x), renderer.worldY(y));
            }
        } else if (e.getButton() == MouseEvent.BUTTON3 && pressed) {
            world.rightClick();
        }
    }

    // ------------------------------------------------------------------ aksi menu jeda
    private void saveGame() {
        if (world.getPlayer().isDead()) {
            world.toast("Tidak bisa menyimpan saat mati.");
            return;
        }
        var data = world.snapshot();
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                app.getSaves().save(data);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    world.toast("Permainan tersimpan.");
                    Audio.get().sfx("key");
                } catch (Exception ex) {
                    Throwable c = ex.getCause() != null ? ex.getCause() : ex;
                    String msg = c instanceof SaveFileException ? c.getMessage() : "Gagal menyimpan: " + c.getMessage();
                    JOptionPane.showMessageDialog(GameScreen.this, msg, "Simpan gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void quitToMenu() {
        int r = JOptionPane.showConfirmDialog(this,
                "Keluar ke menu utama?\nKemajuan yang belum disimpan akan hilang.", "Keluar",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            app.leaveGame(this);
        } else {
            requestFocusInWindow();
        }
    }

    /** Dipanggil controller setelah sebuah kejadian (cutscene/minigame) selesai. */
    public void eventHandled() {
        handlingEvent = false;
    }
}
