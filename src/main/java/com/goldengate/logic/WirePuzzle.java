package com.goldengate.logic;

import java.util.Arrays;
import java.util.Random;

/**
 * Minigame Pythagoras: sambungkan 5 kabel berwarna dari terminal kiri ke terminal kanan
 * yang warnanya sama. Urutan warna di kanan diacak.
 */
public class WirePuzzle {

    public static final int COUNT = 5;
    public static final String[] COLOR_NAMES = {"Merah", "Hijau", "Biru", "Kuning", "Ungu"};

    private final int[] rightColor = new int[COUNT];
    private final int[] link = new int[COUNT];

    public WirePuzzle(Random rnd) {
        shuffle(rnd);
    }

    /** Untuk pengujian: warna di tiap terminal kanan. */
    public WirePuzzle(int[] rightColors) {
        if (rightColors.length != COUNT) {
            throw new IllegalArgumentException("Harus " + COUNT + " warna.");
        }
        System.arraycopy(rightColors, 0, rightColor, 0, COUNT);
        Arrays.fill(link, -1);
    }

    public final void shuffle(Random rnd) {
        int[] p = {0, 1, 2, 3, 4};
        int fixed;
        do {
            for (int i = COUNT - 1; i > 0; i--) {
                int j = rnd.nextInt(i + 1);
                int t = p[i];
                p[i] = p[j];
                p[j] = t;
            }
            fixed = 0;
            for (int i = 0; i < COUNT; i++) {
                if (p[i] == i) {
                    fixed++;
                }
            }
        } while (fixed > 1);
        System.arraycopy(p, 0, rightColor, 0, COUNT);
        Arrays.fill(link, -1);
    }

    /** Menyambung terminal kiri ke kanan; kabel lain yang memakai terminal kanan itu dilepas. */
    public void connect(int left, int right) {
        if (left < 0 || left >= COUNT || right < 0 || right >= COUNT) {
            throw new IllegalArgumentException("Terminal di luar jangkauan.");
        }
        for (int i = 0; i < COUNT; i++) {
            if (link[i] == right) {
                link[i] = -1;
            }
        }
        link[left] = right;
    }

    public void disconnect(int left) {
        link[left] = -1;
    }

    public int getLink(int left) {
        return link[left];
    }

    /** Warna terminal kanan ke-i (indeks sama dengan warna terminal kiri bernomor sama). */
    public int getRightColor(int right) {
        return rightColor[right];
    }

    /** Apakah kabel kiri-ke-i tersambung ke terminal berwarna sama. */
    public boolean isCorrect(int left) {
        return link[left] >= 0 && rightColor[link[left]] == left;
    }

    public int correctCount() {
        int n = 0;
        for (int i = 0; i < COUNT; i++) {
            if (isCorrect(i)) {
                n++;
            }
        }
        return n;
    }

    public boolean isSolved() {
        return correctCount() == COUNT;
    }
}
