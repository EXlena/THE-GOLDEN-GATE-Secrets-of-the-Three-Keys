package com.goldengate.model;

/** Makhluk atau benda yang bisa menerima damage (pemain dan semua musuh). */
public interface Damageable {

    /**
     * Mengurangi Health.
     *
     * @return true bila damage benar-benar masuk; false bila ditangkis (parry),
     *         kebal sementara, atau target sudah mati.
     */
    boolean takeDamage(int amount);

    boolean isDead();

    int getHealth();

    int getMaxHealth();
}
