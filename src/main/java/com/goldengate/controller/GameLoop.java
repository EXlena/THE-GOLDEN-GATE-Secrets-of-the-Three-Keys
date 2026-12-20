package com.goldengate.controller;

import com.goldengate.config.GameConfig;

/**
 * Game loop dengan langkah waktu tetap (60 UPS) di thread sendiri. Berhenti dengan aman
 * lewat flag volatile lalu join, jadi tidak ada thread yatim saat layar ditutup.
 */
public class GameLoop implements Runnable {

    private final Runnable update;
    private final Runnable render;
    private volatile boolean running;
    private volatile boolean paused;
    private Thread thread;

    public GameLoop(Runnable update, Runnable render) {
        this.update = update;
        this.render = render;
    }

    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;
        thread = new Thread(this, "game-loop");
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        Thread t;
        synchronized (this) {
            running = false;
            t = thread;
            thread = null;
        }
        if (t != null && t != Thread.currentThread()) {
            try {
                t.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void setPaused(boolean p) {
        this.paused = p;
    }

    public boolean isRunning() {
        return running;
    }

    @Override
    public void run() {
        long last = System.nanoTime();
        double acc = 0;
        while (running) {
            long now = System.nanoTime();
            acc += (now - last) / 1e9;
            last = now;
            if (acc > 0.25) {
                acc = 0.25;
            }
            while (acc >= GameConfig.DT && running) {
                if (!paused) {
                    try {
                        update.run();
                    } catch (RuntimeException ex) {
                        ex.printStackTrace();
                    }
                }
                acc -= GameConfig.DT;
            }
            render.run();
            try {
                Thread.sleep(4);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
