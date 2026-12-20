package com.goldengate.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pencarian jalur terpendek (BFS, 4 arah) pada grid tile. */
public final class Pathfinder {

    private Pathfinder() {
    }

    /**
     * @return daftar tile dari sesudah titik awal sampai tujuan; daftar kosong bila
     *         sudah di tujuan atau tidak ada jalan.
     */
    public static List<int[]> find(TileMap map, int sx, int sy, int tx, int ty, int maxNodes) {
        if (map.isSolid(tx, ty) || map.isSolid(sx, sy) || (sx == tx && sy == ty)) {
            return new ArrayList<>();
        }
        int w = map.getWidth();
        int[] prev = new int[w * map.getHeight()];
        java.util.Arrays.fill(prev, -2);
        ArrayDeque<Integer> q = new ArrayDeque<>();
        int s = sy * w + sx;
        int goal = ty * w + tx;
        prev[s] = -1;
        q.add(s);
        int visited = 0;
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};
        while (!q.isEmpty() && visited++ < maxNodes) {
            int cur = q.poll();
            if (cur == goal) {
                break;
            }
            int cx = cur % w;
            int cy = cur / w;
            for (int i = 0; i < 4; i++) {
                int nx = cx + dx[i];
                int ny = cy + dy[i];
                if (map.isSolid(nx, ny)) {
                    continue;
                }
                int n = ny * w + nx;
                if (prev[n] == -2) {
                    prev[n] = cur;
                    q.add(n);
                }
            }
        }
        List<int[]> path = new ArrayList<>();
        if (prev[goal] == -2) {
            return path;
        }
        for (int c = goal; c != s; c = prev[c]) {
            path.add(new int[]{c % w, c / w});
        }
        Collections.reverse(path);
        return path;
    }
}
