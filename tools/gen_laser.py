#!/usr/bin/env python3
"""Membuat dan memverifikasi layout puzzle laser Plato (8x8) secara konstruktif.
Aturan: target menyala saat dilewati sinar (sinar terus berjalan), dinding dan emitter menghentikan sinar,
cermin '/' dan '\\' bisa diputar. Setiap layout: tidak langsung selesai, tetapi pasti bisa diselesaikan."""
import itertools, random, sys

W = H = 8
DIRS = {'>': (1, 0), '<': (-1, 0), 'v': (0, 1), '^': (0, -1)}

def reflect(ch, d):
    dx, dy = d
    return (-dy, -dx) if ch == '/' else (dy, dx)

def trace(g):
    em = [(x, y, DIRS[g[y][x]]) for y in range(H) for x in range(W) if g[y][x] in DIRS]
    lit = set()
    for x, y, d in em:
        for _ in range(300):
            x += d[0]; y += d[1]
            if not (0 <= x < W and 0 <= y < H): break
            c = g[y][x]
            if c == '#' or c in DIRS: break
            if c == 'T': lit.add((x, y))
            elif c in '/\\': d = reflect(c, d)
    return lit

def targets(g):
    return {(x, y) for y in range(H) for x in range(W) if g[y][x] == 'T'}

def solvable(g):
    ms = [(x, y) for y in range(H) for x in range(W) if g[y][x] in '/\\']
    for combo in itertools.product('/\\', repeat=len(ms)):
        gg = [list(r) for r in g]
        for (x, y), c in zip(ms, combo): gg[y][x] = c
        if trace(gg) == targets(g): return True
    return False

def mirror_for(d_in, d_out):
    for ch in '/\\':
        if reflect(ch, d_in) == d_out: return ch

def build(seed, bends, ntargets, ndecoy, nwall):
    rnd = random.Random(seed)
    for _ in range(5000):
        g = [['.'] * W for _ in range(H)]
        ey = rnd.randrange(1, H - 1)
        g[ey][0] = '>'
        x, y, d = 0, ey, (1, 0)
        path_cells, mirrors = [], []
        ok = True
        for b in range(bends):
            maxlen = {(1, 0): W - 1 - x, (-1, 0): x, (0, 1): H - 1 - y, (0, -1): y}[d]
            if maxlen < 2: ok = False; break
            ln = rnd.randint(2, min(maxlen, 5))
            for _i in range(ln - 1):
                x += d[0]; y += d[1]
                if g[y][x] != '.': ok = False; break
                path_cells.append((x, y))
            if not ok: break
            x += d[0]; y += d[1]
            if g[y][x] != '.': ok = False; break
            nd = rnd.choice([(d[1], d[0]), (-d[1], -d[0])])
            nd = nd if nd != (-d[0], -d[1]) else (d[1], d[0])
            if nd[0] == 0 and nd[1] == 0: ok = False; break
            ch = mirror_for(d, nd)
            g[y][x] = ch
            mirrors.append((x, y, ch))
            d = nd
        if not ok: continue
        # segmen akhir sampai tepi/kebuntuan
        while True:
            nx, ny = x + d[0], y + d[1]
            if not (0 <= nx < W and 0 <= ny < H) or g[ny][nx] != '.': break
            x, y = nx, ny
            path_cells.append((x, y))
        if len(path_cells) < ntargets + 2: continue
        cand = [c for c in path_cells if g[c[1]][c[0]] == '.']
        rnd.shuffle(cand)
        for (tx, ty) in cand[:ntargets]: g[ty][tx] = 'T'
        free = [(a, b) for b in range(H) for a in range(1, W) if g[b][a] == '.' and (a, b) not in path_cells]
        rnd.shuffle(free)
        for (a, b) in free[:ndecoy]: g[b][a] = rnd.choice('/\\')
        for (a, b) in free[ndecoy:ndecoy + nwall]: g[b][a] = '#'
        sol = [''.join(r) for r in g]
        # acak orientasi cermin jalur dan umpan
        for yy in range(H):
            for xx in range(W):
                if g[yy][xx] in '/\\': g[yy][xx] = rnd.choice('/\\')
        if trace(g) == targets(g): continue
        if len(targets(g)) < 2: continue
        # pastikan solusi benar
        sg = [list(r) for r in sol]
        assert trace(sg) == targets(sg)
        return [''.join(r) for r in g], sol
    return None, None

if __name__ == '__main__':
    out = []
    for seed, bends, nt, nd, nw in ((3, 3, 2, 2, 6), (8, 4, 3, 2, 7), (21, 4, 3, 3, 8)):
        g, sol = build(seed, bends, nt, nd, nw)
        assert g and solvable(g)
        out.append(g)
        print('\n'.join(g)); print('-- solusi:'); print('\n'.join(sol)); print()
    open(sys.argv[1], 'w').write('\n\n'.join('\n'.join(g) for g in out) + '\n')
