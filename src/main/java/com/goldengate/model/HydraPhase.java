package com.goldengate.model;

/**
 * State pattern untuk fase Hydra. Tiap fase membawa HP dan damage-nya sendiri
 * serta tahu fase berikutnya. Alasan memakai pola ini: perilaku/angka berbeda per
 * fase tanpa rantai if-else di kelas Hydra. Dua kemungkinan nyata: menambah fase
 * keempat ("Enrage") atau varian boss lain yang memakai urutan fase berbeda.
 */
public interface HydraPhase {

    String name();

    int baseHealth();

    int physical();

    int breath();

    int stomp();

    /** Fase berikutnya, atau null bila ini fase terakhir. */
    HydraPhase next();

    /** Nomor fase (1..3). */
    int number();
}
