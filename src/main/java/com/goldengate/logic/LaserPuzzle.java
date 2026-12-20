package com.goldengate.logic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Minigame Plato: puzzle cahaya dan cermin di grid 8x8. Putar cermin ('/' atau '\') dengan klik
 * sampai sinar laser melewati semua target. Dinding '#' dan emitter menghentikan sinar;
 * target menyala saat dilewati dan sinar terus berjalan.
 */
public class LaserPuzzle {

    public static final int SIZE = 8;

    private static final String[][] LAYOUTS = {
        {".\\./....", "...T#.##", ">T.\\....", "........", "....#...", "........", "../..#..", "../...#."},
        {".#....\\.", ">T./.#..", "..#T#...", "....#...", ".\\./....", ".T.#....", "........", ".\\\\#...."},
        {".\\..#...", "..#..#.#", ".....#\\#", "..\\....#", "........", ">..\\.T\\.", "...T....", "..#/.T/."},
    };

    private final char[][] grid = new char[SIZE][SIZE];

    /** Hasil penelusuran sinar. */
    public record Trace(List<int[]> path, Set<Integer> lit) {
    }

    public LaserPuzzle(String[] rows) {
        if (rows.length != SIZE) {
            throw new IllegalArgumentException("Layout harus 8 baris.");
        }
        for (int y = 0; y < SIZE; y++) {
            if (rows[y].length() != SIZE) {
                throw new IllegalArgumentException("Baris " + (y + 1) + " harus 8 karakter.");
            }
            for (int x = 0; x < SIZE; x++) {
                grid[y][x] = rows[y].charAt(x);
            }
        }
    }

    public static LaserPuzzle random(Random rnd) {
        return new LaserPuzzle(LAYOUTS[rnd.nextInt(LAYOUTS.length)]);
    }

    public static int layoutCount() {
        return LAYOUTS.length;
    }

    public static LaserPuzzle layout(int i) {
        return new LaserPuzzle(LAYOUTS[i]);
    }

    public char get(int x, int y) {
        return grid[y][x];
    }

    public void set(int x, int y, char c) {
        grid[y][x] = c;
    }

    public boolean isMirror(int x, int y) {
        return grid[y][x] == '/' || grid[y][x] == '\\';
    }

    /** Memutar cermin 90 derajat; false bila petak bukan cermin. */
    public boolean rotate(int x, int y) {
        if (x < 0 || y < 0 || x >= SIZE || y >= SIZE || !isMirror(x, y)) {
            return false;
        }
        grid[y][x] = grid[y][x] == '/' ? '\\' : '/';
        return true;
    }

    private static int[] dirOf(char c) {
        return switch (c) {
            case '>' -> new int[]{1, 0};
            case '<' -> new int[]{-1, 0};
            case 'v' -> new int[]{0, 1};
            case '^' -> new int[]{0, -1};
            default -> null;
        };
    }

    /** Menelusuri sinar dari setiap emitter. */
    public Trace trace() {
        List<int[]> path = new ArrayList<>();
        Set<Integer> lit = new HashSet<>();
        for (int sy = 0; sy < SIZE; sy++) {
            for (int sx = 0; sx < SIZE; sx++) {
                int[] d = dirOf(grid[sy][sx]);
                if (d == null) {
                    continue;
                }
                int x = sx;
                int y = sy;
                int dx = d[0];
                int dy = d[1];
                path.add(new int[]{x, y, 1});
                for (int step = 0; step < 300; step++) {
                    x += dx;
                    y += dy;
                    if (x < 0 || y < 0 || x >= SIZE || y >= SIZE) {
                        path.add(new int[]{x, y, 0});
                        break;
                    }
                    char c = grid[y][x];
                    if (c == '#' || dirOf(c) != null) {
                        break;
                    }
                    path.add(new int[]{x, y, 0});
                    if (c == 'T') {
                        lit.add(y * SIZE + x);
                    } else if (c == '/') {
                        int ndx = -dy;
                        dy = -dx;
                        dx = ndx;
                    } else if (c == '\\') {
                        int ndx = dy;
                        dy = dx;
                        dx = ndx;
                    }
                }
            }
        }
        return new Trace(path, lit);
    }

    public int targetCount() {
        int n = 0;
        for (char[] row : grid) {
            for (char c : row) {
                if (c == 'T') {
                    n++;
                }
            }
        }
        return n;
    }

    public boolean isSolved() {
        int t = targetCount();
        return t > 0 && trace().lit().size() == t;
    }

    /** Mencoba semua orientasi cermin (untuk pengujian: setiap layout harus bisa diselesaikan). */
    public boolean isSolvable() {
        List<int[]> mirrors = new ArrayList<>();
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (isMirror(x, y)) {
                    mirrors.add(new int[]{x, y});
                }
            }
        }
        char[][] backup = new char[SIZE][];
        for (int y = 0; y < SIZE; y++) {
            backup[y] = grid[y].clone();
        }
        boolean ok = false;
        for (int mask = 0; mask < (1 << mirrors.size()) && !ok; mask++) {
            for (int i = 0; i < mirrors.size(); i++) {
                int[] m = mirrors.get(i);
                grid[m[1]][m[0]] = (mask >> i & 1) == 0 ? '/' : '\\';
            }
            ok = isSolved();
        }
        for (int y = 0; y < SIZE; y++) {
            grid[y] = backup[y];
        }
        return ok;
    }
}
