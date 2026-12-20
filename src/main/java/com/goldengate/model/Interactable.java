package com.goldengate.model;

/** Objek dunia yang bisa dipakai pemain lewat tombol E atau klik kiri. */
public interface Interactable {

    boolean canInteract(Player player);

    /** Teks petunjuk yang tampil di atas objek, mis. "Buka peti". */
    String getPrompt();

    /** Jarak maksimum (tile) dari pemain agar interaksi diizinkan. */
    double getInteractRange();

    void interact(Player player, World world);

    double getX();

    double getY();
}
