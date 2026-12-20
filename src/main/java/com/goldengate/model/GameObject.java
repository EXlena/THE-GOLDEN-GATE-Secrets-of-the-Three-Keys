package com.goldengate.model;

/**
 * Induk semua benda di dunia game. Posisi (x, y) adalah titik tengah dalam satuan tile;
 * w dan h adalah ukuran hitbox. Kelas model tidak boleh memakai Graphics2D:
 * penggambaran dilakukan di paket view lewat {@link #getSpriteKey()}.
 */
public abstract class GameObject {

    protected double x;
    protected double y;
    protected double w;
    protected double h;
    protected boolean removed;

    protected GameObject(double x, double y, double w, double h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public abstract void update(double dt, World world);

    /** Kunci gambar (tanpa ekstensi) di folder assets, atau null bila tidak digambar. */
    public abstract String getSpriteKey();

    public double getSpriteWidth() {
        return 1.0;
    }

    public double getSpriteHeight() {
        return 1.0;
    }

    /** Pergeseran vertikal sprite (tile) agar kaki karakter pas dengan titik tengah. */
    public double getSpriteOffsetY() {
        return -0.12;
    }

    /** Apakah objek terlihat oleh pemain (Lurker bersembunyi di kegelapan). */
    public boolean isVisibleTo(Player player) {
        return true;
    }

    public boolean showHealthBar() {
        return false;
    }

    /** Radius cahaya yang dipancarkan objek ini (tile); 0 berarti tidak bercahaya. */
    public double getLightRadius() {
        return 0;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getW() {
        return w;
    }

    public double getH() {
        return h;
    }

    public void setPosition(double nx, double ny) {
        this.x = nx;
        this.y = ny;
    }

    public boolean isRemoved() {
        return removed;
    }

    public double distanceTo(GameObject other) {
        return Math.hypot(other.x - x, other.y - y);
    }
}
