#!/usr/bin/env python3
"""Membuat semua sprite, tile, ikon UI. Pemakaian: python3 make_assets.py <folder_keluaran>"""
import os
import sys
import math
import random
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pixlib import *  # noqa

ROOT = sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets'
os.makedirs(ROOT, exist_ok=True)

# ------------------------------------------------------------ karakter
import heroes
heroes.save_sheets(ROOT)
humanoid_sheet(ROOT, 'chief', CHIEF)
monster_sheet(ROOT, 'orc', orc)
monster_sheet(ROOT, 'crank', crank)
monster_sheet(ROOT, 'lurker', lurker)

# ------------------------------------------------------------ tile lantai
for v in range(3):
    im = new()
    noise_fill(im, (54, 50, 62, 255), 10, 100 + v, 0.25)
    d = ImageDraw.Draw(im)
    d.line([(0, 0), (15, 0)], fill=(36, 33, 44, 255))
    d.line([(0, 0), (0, 15)], fill=(36, 33, 44, 255))
    d.line([(0, 8), (15, 8)], fill=(40, 36, 48, 255))
    d.line([(8 if v % 2 == 0 else 4, 0), (8 if v % 2 == 0 else 4, 7)], fill=(40, 36, 48, 255))
    d.line([(4 if v % 2 == 0 else 11, 8), (4 if v % 2 == 0 else 11, 15)], fill=(40, 36, 48, 255))
    if v == 1:
        d.line([(10, 10), (12, 12), (13, 15)], fill=(30, 28, 36, 255))
    if v == 2:
        d.line([(2, 3), (4, 4), (5, 6)], fill=(30, 28, 36, 255))
    save(ROOT, im, 'floor_%d' % v)

# lantai ruang boss
for v in range(2):
    im = new()
    noise_fill(im, (26, 30, 56, 255), 8, 200 + v, 0.2)
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 15, 15], outline=(60, 66, 112, 255))
    d.line([(0, 0), (15, 0)], fill=(212, 172, 60, 255))
    d.line([(0, 0), (0, 15)], fill=(212, 172, 60, 255))
    if v == 1:
        d.polygon([(8, 3), (13, 8), (8, 13), (3, 8)], outline=(212, 172, 60, 255))
        px(im, 8, 8, (120, 200, 255, 255))
    save(ROOT, im, 'floor_boss_%d' % v)

# dinding
im = new()
noise_fill(im, (30, 27, 38, 255), 6, 300, 0.3)
save(ROOT, im, 'wall_top')
im = new()
noise_fill(im, (86, 80, 98, 255), 8, 301, 0.2)
d = ImageDraw.Draw(im)
for row in range(4):
    y = row * 4
    d.line([(0, y + 3), (15, y + 3)], fill=(46, 42, 56, 255))
    off = 0 if row % 2 == 0 else 4
    for x in range(off, 16, 8):
        d.line([(x, y), (x, y + 3)], fill=(46, 42, 56, 255))
d.line([(0, 0), (15, 0)], fill=(120, 114, 134, 255))
d.line([(0, 15), (15, 15)], fill=(24, 22, 32, 255))
save(ROOT, im, 'wall_face')
face = im.copy()

for f in range(2):
    im = face.copy()
    d = ImageDraw.Draw(im)
    rect(im, 7, 7, 8, 12, (70, 50, 34, 255))
    rect(im, 6, 6, 9, 6, (90, 66, 44, 255))
    flame = (255, 170, 40, 255) if f == 0 else (255, 210, 70, 255)
    rect(im, 7, 3, 8, 6, flame)
    px(im, 7 + f, 2, (255, 120, 30, 255))
    px(im, 7, 5, (255, 250, 200, 255))
    save(ROOT, im, 'torch_%d' % f)

# pintu masuk
im = new()
noise_fill(im, (40, 38, 50, 255), 6, 400, 0.2)
rect(im, 2, 2, 13, 13, (14, 12, 20, 255))
for i in range(4):
    rect(im, 2, 3 + i * 3, 13, 4 + i * 3, (60 - i * 8, 56 - i * 8, 72 - i * 8, 255))
d = ImageDraw.Draw(im)
d.rectangle([2, 2, 13, 13], outline=(140, 120, 80, 255))
save(ROOT, im, 'entrance')

# ------------------------------------------------------------ pintu emas
GOLD_L, GOLD_M, GOLD_D = (246, 208, 80, 255), (214, 168, 46, 255), (140, 100, 24, 255)


def gate_tile(part, opened):
    im = new()
    if opened:
        noise_fill(im, (16, 20, 40, 255), 6, 500 + ord(part), 0.2)
        for y in range(16):
            for x in range(16):
                a = int(70 * (1 - abs(x - 7.5) / 8))
                if a > 0:
                    r, g, b, _ = im.getpixel((x, y))
                    im.putpixel((x, y), (min(255, r + a // 2), min(255, g + a), min(255, b + a), 255))
        if part == 'l':
            rect(im, 0, 0, 3, 15, GOLD_M)
            rect(im, 0, 0, 0, 15, GOLD_D)
            rect(im, 3, 0, 3, 15, GOLD_L)
        elif part == 'r':
            rect(im, 12, 0, 15, 15, GOLD_M)
            rect(im, 15, 0, 15, 15, GOLD_D)
            rect(im, 12, 0, 12, 15, GOLD_L)
        rect(im, 0, 0, 15, 1, GOLD_M)
        return im
    rect(im, 0, 0, 15, 15, GOLD_M)
    for y in range(0, 16, 4):
        rect(im, 0, y, 15, y, GOLD_L)
        rect(im, 0, y + 3, 15, y + 3, GOLD_D)
    rect(im, 0, 0, 15, 1, GOLD_D)
    if part == 'l':
        rect(im, 0, 0, 1, 15, GOLD_D)
    if part == 'r':
        rect(im, 14, 0, 15, 15, GOLD_D)
    # lubang kunci
    rect(im, 6, 5, 9, 8, (30, 22, 10, 255))
    rect(im, 7, 9, 8, 12, (30, 22, 10, 255))
    d = ImageDraw.Draw(im)
    d.ellipse([5, 4, 10, 9], outline=GOLD_L)
    return im


for part in ('l', 'm', 'r'):
    save(ROOT, gate_tile(part, False), 'gate_%s' % part)
    save(ROOT, gate_tile(part, True), 'gate_open_%s' % part)

# ------------------------------------------------------------ altar
KEYCOL = {'socrates': (80, 220, 255, 255), 'plato': (190, 110, 255, 255), 'pythagoras': (255, 150, 50, 255)}
for name, col in KEYCOL.items():
    for done in (False, True):
        im = new()
        rect(im, 3, 7, 12, 14, (98, 92, 110, 255))
        rect(im, 2, 12, 13, 14, (70, 66, 82, 255))
        rect(im, 4, 6, 11, 7, (130, 124, 146, 255))
        rect(im, 3, 7, 12, 7, (150, 144, 164, 255))
        dim = (70, 70, 84, 255)
        c = dim if done else col
        rect(im, 6, 9, 9, 11, c)
        px(im, 7, 10, (255, 255, 255, 255) if not done else (40, 40, 50, 255))
        if not done:
            rect(im, 7, 2, 8, 5, c)
            px(im, 7, 1, (255, 255, 255, 255))
            rect(im, 6, 3, 9, 3, c)
        save(ROOT, outline(im), 'altar_%s%s' % (name, '_done' if done else ''))

# ------------------------------------------------------------ peti
for opened in (False, True):
    im = new()
    wood, wood_d = (146, 98, 52, 255), (98, 64, 34, 255)
    if not opened:
        rect(im, 2, 5, 13, 13, wood)
        rect(im, 2, 5, 13, 7, (170, 118, 62, 255))
        rect(im, 2, 8, 13, 8, wood_d)
        rect(im, 2, 12, 13, 13, wood_d)
        rect(im, 7, 7, 8, 10, GOLD_L)
        rect(im, 2, 5, 2, 13, GOLD_M)
        rect(im, 13, 5, 13, 13, GOLD_M)
    else:
        rect(im, 2, 3, 13, 5, wood_d)
        rect(im, 2, 6, 13, 13, wood)
        rect(im, 3, 7, 12, 10, (28, 18, 12, 255))
        rect(im, 2, 12, 13, 13, wood_d)
        rect(im, 2, 6, 2, 13, GOLD_M)
        rect(im, 13, 6, 13, 13, GOLD_M)
    save(ROOT, outline(im), 'chest_open' if opened else 'chest_closed')

# ------------------------------------------------------------ Kristal Mana (2x2 tile, berisi Lilith)
cr = new(32, 32)
d = ImageDraw.Draw(cr)
for r in range(15, 3, -1):
    a = int(60 * (1 - r / 15))
    d.ellipse([16 - r, 18 - r, 16 + r, 18 + r], fill=(100, 200, 255, a))
li = heroes.hero_image('lilith', 'down', 0)
cr.alpha_composite(li, (2, 3))
ov = new(32, 32)
d2 = ImageDraw.Draw(ov)
d2.polygon([(16, 1), (26, 9), (26, 25), (16, 31), (6, 25), (6, 9)], fill=(120, 210, 255, 90), outline=(200, 245, 255, 255))
d2.line([(16, 1), (16, 31)], fill=(220, 250, 255, 140))
d2.line([(6, 9), (26, 25)], fill=(220, 250, 255, 90))
d2.line([(26, 9), (6, 25)], fill=(220, 250, 255, 90))
cr.alpha_composite(ov)
save(ROOT, cr, 'crystal')

# ------------------------------------------------------------ Hydra (48x40)
HEADS_X = [11, 24, 37]


def hydra(heads):
    """heads: daftar indeks kepala yang masih ada (0=kiri, 1=tengah, 2=kanan)."""
    im = new(48, 40)
    d = ImageDraw.Draw(im)
    green, green_d, belly = (44, 126, 112, 255), (24, 82, 80, 255), (120, 180, 130, 255)
    d.ellipse([8, 20, 40, 38], fill=green)
    d.ellipse([14, 28, 34, 38], fill=belly)
    d.rectangle([12, 34, 17, 39], fill=green_d)
    d.rectangle([30, 34, 35, 39], fill=green_d)
    for i in range(3):
        hx = HEADS_X[i]
        by = 24
        if i in heads:
            top = 5 if i == 1 else 8
            for t in range(0, 11):
                yy = by - t * (by - top) / 10
                xx = 24 + (hx - 24) * (t / 10) ** 0.8 + math.sin(t / 10 * math.pi) * (2 if i != 1 else 0)
                d.ellipse([xx - 3, yy - 3, xx + 3, yy + 3], fill=green)
            d.ellipse([hx - 5, top - 5, hx + 5, top + 4], fill=green)
            d.polygon([(hx - 5, top), (hx - 9, top + 2), (hx - 5, top + 3)], fill=green)
            d.rectangle([hx - 4, top + 3, hx + 4, top + 5], fill=(120, 20, 40, 255))
            for tx in range(hx - 3, hx + 4, 2):
                px(im, tx, top + 3, (245, 245, 235, 255))
            px(im, hx - 2, top - 2, (90, 240, 255, 255))
            px(im, hx + 2, top - 2, (90, 240, 255, 255))
        else:
            top = 17
            for t in range(0, 6):
                yy = by - t * (by - top) / 5
                xx = 24 + (hx - 24) * (t / 5)
                d.ellipse([xx - 3, yy - 3, xx + 3, yy + 3], fill=green)
            d.ellipse([hx - 3, top - 2, hx + 3, top + 2], fill=(170, 30, 50, 255))
    px(im, 18, 26, (90, 240, 255, 255))
    return outline(im)


save(ROOT, hydra([0, 1, 2]), 'hydra_3')
save(ROOT, hydra([1, 2]), 'hydra_2')
save(ROOT, hydra([1]), 'hydra_1')

# ------------------------------------------------------------ ikon UI (16x16)
def potion(col, glow):
    im = new()
    rect(im, 6, 2, 9, 3, (150, 110, 70, 255))
    rect(im, 7, 4, 8, 5, (200, 220, 230, 255))
    d = ImageDraw.Draw(im)
    d.ellipse([3, 5, 12, 14], fill=col)
    rect(im, 5, 8, 10, 8, glow)
    px(im, 5, 7, (255, 255, 255, 255))
    px(im, 5, 6, (255, 255, 255, 180))
    return outline(im)


save(ROOT, potion((220, 50, 60, 255), (255, 130, 140, 255)), 'icon_health_potion')
save(ROOT, potion((60, 200, 90, 255), (140, 255, 170, 255)), 'icon_stamina_potion')
save(ROOT, potion((240, 140, 40, 255), (255, 210, 120, 255)), 'icon_damage_potion')

im = new()
rect(im, 7, 1, 8, 9, SILVER)
rect(im, 4, 10, 11, 10, GOLD_M)
rect(im, 7, 11, 8, 14, WOOD)
px(im, 8, 1, (255, 255, 255, 255))
save(ROOT, outline(im), 'icon_sword')

im = new()
d = ImageDraw.Draw(im)
d.polygon([(2, 2), (13, 2), (13, 9), (7, 14), (2, 9)], fill=(120, 150, 210, 255))
d.polygon([(4, 4), (11, 4), (11, 8), (7, 12), (4, 8)], fill=(170, 200, 250, 255))
rect(im, 7, 3, 8, 12, (230, 240, 255, 255))
save(ROOT, outline(im), 'icon_shield')

for name, col in (('full', (230, 50, 70, 255)), ('empty', (70, 40, 52, 255))):
    im = new()
    d = ImageDraw.Draw(im)
    d.ellipse([2, 3, 8, 9], fill=col)
    d.ellipse([7, 3, 13, 9], fill=col)
    d.polygon([(2, 7), (13, 7), (7, 14)], fill=col)
    if name == 'full':
        px(im, 4, 5, (255, 190, 200, 255))
    save(ROOT, outline(im), 'icon_heart_%s' % name)

for name, col in KEYCOL.items():
    im = new()
    d = ImageDraw.Draw(im)
    d.ellipse([2, 2, 8, 8], fill=col)
    d.ellipse([4, 4, 6, 6], fill=(0, 0, 0, 0))
    rect(im, 7, 7, 13, 8, col)
    rect(im, 11, 9, 12, 11, col)
    rect(im, 13, 9, 13, 10, col)
    px(im, 3, 3, (255, 255, 255, 255))
    save(ROOT, outline(im), 'icon_key_%s' % name)

im = new()
d = ImageDraw.Draw(im)
d.polygon([(8, 1), (10, 6), (15, 6), (11, 9), (13, 14), (8, 11), (3, 14), (5, 9), (1, 6), (6, 6)], fill=(250, 220, 70, 255))
save(ROOT, outline(im), 'icon_xp')

# sparkle / efek kecil
im = new()
rect(im, 7, 3, 8, 12, (255, 255, 255, 255))
rect(im, 3, 7, 12, 8, (255, 255, 255, 255))
save(ROOT, im, 'fx_spark')


# ---- bahan crafting dan potion Super
def fang():
    im = new()
    d = ImageDraw.Draw(im)
    d.polygon([(4, 2), (11, 2), (9, 8), (7, 14), (6, 8)], fill=(238, 232, 210, 255))
    rect(im, 5, 3, 6, 5, (255, 255, 250, 255))
    rect(im, 8, 8, 8, 11, (190, 180, 150, 255))
    return outline(im)


def slime():
    im = new()
    d = ImageDraw.Draw(im)
    d.ellipse([2, 5, 13, 14], fill=(110, 220, 90, 255))
    d.ellipse([5, 2, 10, 8], fill=(110, 220, 90, 255))
    rect(im, 4, 9, 6, 10, (180, 255, 150, 255))
    px(im, 5, 7, (255, 255, 255, 255))
    rect(im, 9, 11, 11, 12, (70, 170, 60, 255))
    return outline(im)


def shard():
    im = new()
    d = ImageDraw.Draw(im)
    d.polygon([(8, 1), (12, 6), (10, 14), (6, 14), (4, 6)], fill=(150, 90, 230, 255))
    d.polygon([(8, 1), (8, 14), (6, 14), (4, 6)], fill=(190, 140, 255, 255))
    px(im, 7, 4, (255, 255, 255, 255))
    rect(im, 9, 8, 10, 11, (110, 60, 190, 255))
    return outline(im)


save(ROOT, fang(), 'icon_fang')
save(ROOT, slime(), 'icon_slime')
save(ROOT, shard(), 'icon_shard')


def super_potion(col, glow):
    im = potion(col, glow)
    base = new()
    d = ImageDraw.Draw(base)
    for (x, y) in ((1, 2), (13, 4), (2, 12)):
        px(base, x, y, (255, 240, 150, 255))
        px(base, x - 1, y, (255, 240, 150, 160))
        px(base, x + 1, y, (255, 240, 150, 160))
        px(base, x, y - 1, (255, 240, 150, 160))
        px(base, x, y + 1, (255, 240, 150, 160))
    rect(base, 6, 1, 9, 1, (250, 210, 70, 255))
    base.alpha_composite(im)
    return base


save(ROOT, super_potion((230, 40, 110, 255), (255, 150, 200, 255)), 'icon_super_health')
save(ROOT, super_potion((250, 90, 20, 255), (255, 200, 90, 255)), 'icon_super_damage')

print('Aset sprite selesai ->', ROOT)
