#!/usr/bin/env python3
"""Membuat peta dungeon berisi ruangan (9x9) yang dihubungkan pintu lebar 3 petak:
labirin sel besar dengan putaran. Dulu bernama peta labirin 1 petak. Peta dungeon THE GOLDEN GATE (berkas teks).

Legenda: # dinding, . lantai, , lantai ruang boss, P pintu masuk (start), G pintu emas (3 petak),
S/L/W altar Socrates/Plato/Pythagoras, C peti, M titik spawn monster, T obor dinding,
B titik Hydra, X Kristal Mana.
Pemakaian: python3 make_map.py <berkas_keluaran> [seed]
"""
import random
import sys
from collections import deque

OUT = sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/maps/dungeon.map'
SEED = int(sys.argv[2]) if len(sys.argv) > 2 else 2026
rnd = random.Random(SEED)


P_ = 11                  # jarak antar sel (ruang 9x9 + dinding 2)
CW, CH = 9, 5            # jumlah sel
OX, OY = 1, 15           # koordinat tile pojok kiri-atas sel (0,0)
W, H = OX + CW * P_, OY + CH * P_
CX = W // 2              # sumbu tengah (pintu emas di CX-1..CX+1)
grid = [['#'] * W for _ in range(H)]


def cell_origin(i, j):
    return OX + P_ * i, OY + P_ * j


def center(i, j):
    x, y = cell_origin(i, j)
    return x + 4, y + 4


# --- ruangan 9x9 dengan beberapa pilar 2x2 (jalur tengah 4..6 tetap bebas)
for j in range(CH):
    for i in range(CW):
        x0, y0 = cell_origin(i, j)
        for y in range(y0, y0 + 9):
            for x in range(x0, x0 + 9):
                grid[y][x] = '.'
        for px_, py_ in ((2, 2), (7, 2), (2, 7), (7, 7)):
            if rnd.random() < 0.55:
                for dy in (0, 1):
                    for dx in (0, 1):
                        grid[y0 + py_ + dy - (1 if py_ == 7 else 0)][x0 + px_ + dx - (1 if px_ == 7 else 0)] = '#'


def open_door(i, j, i2, j2):
    x0, y0 = cell_origin(i, j)
    if i2 == i + 1:
        for y in range(y0 + 3, y0 + 6):
            grid[y][x0 + 9] = '.'
            grid[y][x0 + 10] = '.'
    elif j2 == j + 1:
        for x in range(x0 + 3, x0 + 6):
            grid[y0 + 9][x] = '.'
            grid[y0 + 10][x] = '.'


# --- labirin sempurna antar sel (DFS iteratif) lalu putaran tambahan
links = {(i, j): set() for i in range(CW) for j in range(CH)}
visited = {(0, CH - 1)}
stack = [(0, CH - 1)]
while stack:
    i, j = stack[-1]
    nb = [(i + dx, j + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
          if 0 <= i + dx < CW and 0 <= j + dy < CH and (i + dx, j + dy) not in visited]
    if not nb:
        stack.pop()
        continue
    n = rnd.choice(nb)
    visited.add(n)
    links[(i, j)].add(n)
    links[n].add((i, j))
    stack.append(n)
tree = {c: set(v) for c, v in links.items()}
for _ in range(16):
    i, j = rnd.randrange(CW), rnd.randrange(CH)
    n = rnd.choice([(i + 1, j), (i, j + 1)])
    if n in links and n not in links[(i, j)]:
        links[(i, j)].add(n)
        links[n].add((i, j))
for (i, j), ns in links.items():
    for (a, b) in ns:
        if (a, b) > (i, j):
            open_door(*sorted([(i, j), (a, b)])[0], *sorted([(i, j), (a, b)])[1])

# --- ruang depan pintu emas dan ruang boss (di atas sel (CW//2, 0))
for yy in range(12, 15):
    for xx in range(CX - 3, CX + 4):
        grid[yy][xx] = '.'
for xx in (CX - 1, CX, CX + 1):
    grid[11][xx] = '.'
for yy in range(1, 10):
    for xx in range(CX - 6, CX + 7):
        grid[yy][xx] = ','
for xx in (CX - 1, CX, CX + 1):
    grid[10][xx] = 'G'
grid[4][CX] = 'B'
grid[2][CX] = 'X'
for xx in (CX - 4, CX + 4):
    grid[0][xx] = 'T'

# --- mulai: ruang kiri-bawah
sx, sy = center(0, CH - 1)
grid[sy][sx] = 'P'


def neighbors(x, y):
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        nx, ny = x + dx, y + dy
        if 0 <= nx < W and 0 <= ny < H:
            yield nx, ny


def bfs(start):
    dist = {start: 0}
    q = deque([start])
    while q:
        x, y = q.popleft()
        for nx, ny in neighbors(x, y):
            if (nx, ny) not in dist and grid[ny][nx] in '.PM':
                dist[(nx, ny)] = dist[(x, y)] + 1
                q.append((nx, ny))
    return dist


dist = bfs((sx, sy))
cell_dist = {c: dist[center(*c)] for c in links}
boss_cell = (CW // 2, 0)
dead = [c for c, ns in tree.items() if len(ns) == 1 and c not in ((0, CH - 1), boss_cell)
        and cell_dist[c] > 20]

used = set()
alt = {}
for ch, region in (('S', lambda i, j: i < CW // 3 and j < CH - 1), ('L', lambda i, j: i >= 2 * CW // 3 and j < CH // 2 + 1),
                   ('W', lambda i, j: i >= 2 * CW // 3 and j >= CH // 2)):
    cand = [c for c in dead if region(*c) and c not in used]
    if not cand:
        cand = [c for c in links if region(*c) and c not in used and c not in ((0, CH - 1), boss_cell)]
    cand.sort(key=lambda c: -cell_dist[c])
    c = cand[0]
    used.add(c)
    x, y = center(*c)
    alt[ch] = (x, y)
    grid[y][x] = ch

# --- peti: sudut ruang-ruang lain (1 per ruang terpilih)
cells = [c for c in links if c not in used and c not in ((0, CH - 1), boss_cell)]
rnd.shuffle(cells)
chests = []
for c in cells:
    if len(chests) >= 14:
        break
    if all(abs(c[0] - d[0]) + abs(c[1] - d[1]) >= 2 for d in chests):
        x0, y0 = cell_origin(*c)
        cx_, cy_ = rnd.choice([(0, 0), (8, 0), (0, 8), (8, 8)])
        if grid[y0 + cy_][x0 + cx_] == '.':
            grid[y0 + cy_][x0 + cx_] = 'C'
            chests.append(c)

# --- titik spawn: 1 sampai 2 per ruang, jauh dari awal dan ruang depan gerbang
spawns = []
for c in cells + [u for u in links if u in used]:
    if cell_dist[c] < 14 or c == boss_cell:
        continue
    x0, y0 = cell_origin(*c)
    n = 2 if rnd.random() < 0.7 else 1
    for _ in range(n):
        for _try in range(20):
            x, y = x0 + rnd.randint(1, 7), y0 + rnd.randint(1, 7)
            if grid[y][x] == '.' and (x, y) in dist and all(abs(x - a) + abs(y - b) >= 4 for a, b in spawns):
                if not (CX - 3 <= x <= CX + 3 and 12 <= y <= 14):
                    spawns.append((x, y))
                    break
for x, y in spawns:
    grid[y][x] = 'M'

# --- obor dinding: tiap dinding atas ruang, berjarak
cands = [(x, y) for y in range(1, H - 1) for x in range(1, W - 1)
         if grid[y][x] == '#' and grid[y + 1][x] in '.PM' and y > 11]
rnd.shuffle(cands)
torches = []
for x, y in cands:
    if all(abs(x - a) + abs(y - b) >= 8 for a, b in torches):
        torches.append((x, y))
        grid[y][x] = 'T'
    if len(torches) >= 60:
        break
for x, y in ((CX - 2, 11), (CX + 2, 11), (CX - 4, 11), (CX + 4, 11)):
    if grid[y][x] == '#':
        grid[y][x] = 'T'
if grid[sy - 5][sx] == '#':
    grid[sy - 5][sx] = 'T'

# --- validasi keterjangkauan
reach = bfs((sx, sy))
for ch, (x, y) in alt.items():
    assert any((nx, ny) in reach for nx, ny in neighbors(x, y)), 'altar tidak terjangkau ' + ch
assert (CX, 12) in reach and (CX, 11) in reach, 'pintu emas tidak terjangkau'
for y in range(H):
    for x in range(W):
        if grid[y][x] == 'C':
            assert any((nx, ny) in reach for nx, ny in neighbors(x, y)), 'peti tidak terjangkau'
for x, y in spawns:
    assert (x, y) in reach, 'spawn tidak terjangkau'

with open(OUT, 'w', encoding='utf-8') as f:
    f.write('@name The Golden Gate Dungeon\n@seed %d\n' % SEED)
    for row in grid:
        f.write(''.join(row) + '\n')

print('Peta %dx%d | spawn %d | peti %d | obor %d | altar %s' % (
    W, H, len(spawns), sum(r.count('C') for r in grid), len(torches), alt))
for ch, (x, y) in alt.items():
    print(' jarak', ch, min(dist[(nx, ny)] for nx, ny in neighbors(x, y) if (nx, ny) in dist))
