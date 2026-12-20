package com.goldengate.logic;

import java.util.Random;

/**
 * Minigame Socrates: sliding puzzle 4x4 dengan angka 1-16 (16 adalah petak kosong).
 * Acakan dibuat dengan gerakan sah dari keadaan selesai, jadi pasti bisa diselesaikan.
 */
public class SlidingPuzzle {

    public static final int SIZE = 4;
    public static final int BLANK = SIZE * SIZE;

    private final int[] cells = new int[SIZE * SIZE];
    private int blank;
    private int moves;

    public SlidingPuzzle(Random rnd) {
        shuffle(rnd);
    }

    /** Untuk pengujian: susunan tertentu (16 angka, 16 = kosong). */
    public SlidingPuzzle(int[] layout) {
        if (layout.length != cells.length) {
            throw new IllegalArgumentException("Susunan harus 16 angka.");
        }
        System.arraycopy(layout, 0, cells, 0, cells.length);
        blank = indexOf(BLANK);
        if (blank < 0) {
            throw new IllegalArgumentException("Susunan tidak punya petak kosong (16).");
        }
    }

    public final void shuffle(Random rnd) {
        for (int i = 0; i < cells.length; i++) {
            cells[i] = i + 1;
        }
        blank = cells.length - 1;
        int last = -1;
        do {
            for (int i = 0; i < 220; i++) {
                int[] nb = neighbors(blank);
                int pick;
                do {
                    pick = nb[rnd.nextInt(nb.length)];
                } while (pick == last && nb.length > 1);
                last = blank;
                swapBlank(pick);
            }
        } while (isSolved());
        moves = 0;
    }

    private int[] neighbors(int idx) {
        int r = idx / SIZE;
        int c = idx % SIZE;
        int[] tmp = new int[4];
        int n = 0;
        if (r > 0) {
            tmp[n++] = idx - SIZE;
        }
        if (r < SIZE - 1) {
            tmp[n++] = idx + SIZE;
        }
        if (c > 0) {
            tmp[n++] = idx - 1;
        }
        if (c < SIZE - 1) {
            tmp[n++] = idx + 1;
        }
        return java.util.Arrays.copyOf(tmp, n);
    }

    private void swapBlank(int other) {
        cells[blank] = cells[other];
        cells[other] = BLANK;
        blank = other;
    }

    private int indexOf(int v) {
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] == v) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Menggeser petak di (r, c). Bila petak berada satu baris/kolom dengan petak kosong,
     * semua petak di antaranya ikut bergeser.
     *
     * @return true bila ada pergeseran
     */
    public boolean tryMove(int r, int c) {
        if (r < 0 || c < 0 || r >= SIZE || c >= SIZE) {
            return false;
        }
        int br = blank / SIZE;
        int bc = blank % SIZE;
        if (r != br && c != bc) {
            return false;
        }
        if (r == br && c == bc) {
            return false;
        }
        if (r == br) {
            int step = c > bc ? 1 : -1;
            for (int cc = bc; cc != c; cc += step) {
                swapBlank(br * SIZE + cc + step);
            }
        } else {
            int step = r > br ? 1 : -1;
            for (int rr = br; rr != r; rr += step) {
                swapBlank((rr + step) * SIZE + bc);
            }
        }
        moves++;
        return true;
    }

    public boolean isSolved() {
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] != i + 1) {
                return false;
            }
        }
        return true;
    }

    public int get(int r, int c) {
        return cells[r * SIZE + c];
    }

    public int getMoves() {
        return moves;
    }

    /** Apakah susunan bisa diselesaikan (paritas inversi); dipakai untuk pengujian. */
    public boolean isSolvable() {
        int inv = 0;
        for (int i = 0; i < cells.length; i++) {
            for (int j = i + 1; j < cells.length; j++) {
                if (cells[i] != BLANK && cells[j] != BLANK && cells[i] > cells[j]) {
                    inv++;
                }
            }
        }
        int rowFromBottom = SIZE - blank / SIZE;
        return rowFromBottom % 2 == 0 ? inv % 2 == 1 : inv % 2 == 0;
    }
}
