package com.goldengate.model;

/** Efek visual singkat (angka damage, percikan, cincin) yang hanya berisi data. */
public class Effect {

    public enum Kind { TEXT, SPARK, RING }

    private final Kind kind;
    private final double x;
    private final double y;
    private final double maxLife;
    private final String text;
    private final int rgb;
    private double life;

    public Effect(Kind kind, double x, double y, double life, String text, int rgb) {
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.life = life;
        this.maxLife = life;
        this.text = text;
        this.rgb = rgb;
    }

    public void update(double dt) {
        life -= dt;
    }

    public boolean isDone() {
        return life <= 0;
    }

    /** Kemajuan efek dari 0 (baru) ke 1 (selesai). */
    public double progress() {
        return 1.0 - Math.max(0, life) / maxLife;
    }

    public Kind getKind() {
        return kind;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public String getText() {
        return text;
    }

    public int getRgb() {
        return rgb;
    }
}
