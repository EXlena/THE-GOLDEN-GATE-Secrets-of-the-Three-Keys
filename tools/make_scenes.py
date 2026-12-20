#!/usr/bin/env python3
"""Membuat ilustrasi cutscene 320x180 (ditampilkan x4 = 1280x720) dan latar menu."""
import os
import sys
import math
import random
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pixlib import *  # noqa

ROOT = sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets'
os.makedirs(ROOT, exist_ok=True)
W, H = 320, 180


def canvas(top, bottom):
    im = Image.new('RGBA', (W, H))
    d = ImageDraw.Draw(im)
    for y in range(H):
        t = y / (H - 1)
        c = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(3)) + (255,)
        d.line([(0, y), (W, y)], fill=c)
    return im


def dither_noise(im, seed, amount=18, density=0.12, box=None):
    rnd = random.Random(seed)
    x0, y0, x1, y1 = box or (0, 0, im.width, im.height)
    for y in range(y0, y1):
        for x in range(x0, x1):
            if rnd.random() < density:
                r, g, b, a = im.getpixel((x, y))
                dv = rnd.randint(-amount, amount)
                im.putpixel((x, y), (max(0, min(255, r + dv)), max(0, min(255, g + dv)), max(0, min(255, b + dv)), a))


def sprite(im, spec, x, y, k=4, direction='down', frame=0):
    # HERO = William, LILITH = Lilith (sprite 28x28; posisi kaki disamakan dengan sprite lama 16x16)
    import heroes
    if spec is HERO or spec is LILITH:
        k2 = max(2, round(k * 0.75))
        s = heroes.hero_image('william' if spec is HERO else 'lilith', direction, frame)
        im.alpha_composite(scaled(s, k2), (x + 8 * k - 14 * k2, y + 14 * k - 25 * k2))
        return
    s = humanoid(direction, frame, spec)
    im.alpha_composite(scaled(s, k), (x, y))


def stars(im, seed, n=50, ymax=90):
    rnd = random.Random(seed)
    for _ in range(n):
        px(im, rnd.randint(0, W - 1), rnd.randint(0, ymax), (255, 255, 230, rnd.randint(120, 255)))


def house(im, x, y, w=36, h=26, wall=(140, 104, 70, 255), roof=(150, 52, 48, 255), ruined=False):
    d = ImageDraw.Draw(im)
    d.rectangle([x, y, x + w, y + h], fill=wall, outline=OL)
    d.polygon([(x - 4, y), (x + w // 2, y - 16), (x + w + 4, y)], fill=roof, outline=OL)
    d.rectangle([x + w // 2 - 4, y + h - 12, x + w // 2 + 4, y + h], fill=(70, 46, 30, 255), outline=OL)
    d.rectangle([x + 4, y + 6, x + 11, y + 13], fill=(240, 220, 120, 255) if not ruined else (30, 24, 30, 255), outline=OL)
    if ruined:
        d.polygon([(x + w // 2 - 4, y - 10), (x + w // 2 + 2, y - 4), (x + w // 2 + 8, y - 12), (x + w // 2 + 8, y)],
                  fill=(30, 22, 28, 255))
        d.polygon([(x + w - 8, y), (x + w + 4, y), (x + w + 2, y + 10)], fill=(60, 50, 56, 255))
        for i in range(5):
            d.rectangle([x - 6 + i * 9, y + h + 1, x - 3 + i * 9, y + h + 3], fill=(90, 76, 70, 255))


def tree(im, x, y, s=1.0):
    d = ImageDraw.Draw(im)
    d.rectangle([x, y, x + int(4 * s), y + int(14 * s)], fill=(92, 62, 38, 255), outline=OL)
    d.ellipse([x - int(8 * s), y - int(18 * s), x + int(12 * s), y + int(4 * s)], fill=(56, 130, 60, 255), outline=OL)


def ground(im, y0, col, seed):
    d = ImageDraw.Draw(im)
    d.rectangle([0, y0, W, H], fill=col)
    dither_noise(im, seed, 16, 0.25, (0, y0, W, H))


def vignette(im, strength=110):
    ov = Image.new('RGBA', im.size, (0, 0, 0, 0))
    for y in range(im.height):
        for x in range(im.width):
            dx, dy = (x - W / 2) / (W / 2), (y - H / 2) / (H / 2)
            r = dx * dx + dy * dy
            if r > 0.5:
                ov.putpixel((x, y), (0, 0, 0, min(strength, int((r - 0.5) * strength))))
    im.alpha_composite(ov)


def glow(im, cx, cy, r, col, amount=140):
    ov = Image.new('RGBA', im.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    for i in range(r, 0, -2):
        a = int(amount * (1 - i / r) ** 1.5)
        d.ellipse([cx - i, cy - i, cx + i, cy + i], fill=col[:3] + (a,))
    im.alpha_composite(ov)


def sv(im, name):
    save(ROOT, im, name)


# 1. desa pagi
im = canvas((120, 190, 240), (210, 235, 255))
ImageDraw.Draw(im).ellipse([250, 18, 276, 44], fill=(255, 240, 150, 255))
d = ImageDraw.Draw(im)
d.polygon([(0, 110), (50, 80), (100, 108), (160, 76), (230, 110), (320, 84), (320, 120), (0, 120)], fill=(96, 150, 120, 255))
ground(im, 118, (96, 170, 80, 255), 1)
house(im, 30, 92, 40, 28)
house(im, 210, 96, 36, 24)
house(im, 262, 88, 34, 28, roof=(70, 96, 150, 255))
tree(im, 120, 100)
tree(im, 190, 104, 0.8)
d = ImageDraw.Draw(im)
d.rectangle([0, 136, W, 146], fill=(170, 140, 96, 255))
sprite(im, HERO, 118, 112, 4, 'down')
sprite(im, LILITH, 160, 112, 4, 'down')
vignette(im, 60)
sv(im, 'cs_village_morning')

# 2. bola sihir
im = canvas((40, 20, 70), (140, 70, 90))
stars(im, 2, 30, 50)
d = ImageDraw.Draw(im)
d.polygon([(0, 120), (60, 96), (130, 118), (200, 90), (320, 116), (320, 130), (0, 130)], fill=(40, 40, 70, 255))
ground(im, 126, (40, 70, 50, 255), 3)
house(im, 40, 100, 40, 28, roof=(110, 40, 44, 255))
house(im, 220, 104, 36, 24, roof=(110, 40, 44, 255))
glow(im, 160, 48, 60, (220, 40, 40, 255), 150)
d = ImageDraw.Draw(im)
d.ellipse([140, 28, 180, 68], fill=(255, 60, 50, 255))
d.ellipse([146, 34, 174, 62], fill=(8, 2, 12, 255))
d.ellipse([152, 40, 168, 56], fill=(0, 0, 0, 255))
sprite(im, LILITH, 150, 112, 4, 'up')
vignette(im, 120)
sv(im, 'cs_orb')

# 3. ledakan cahaya
im = Image.new('RGBA', (W, H), (255, 255, 255, 255))
d = ImageDraw.Draw(im)
for r in range(170, 0, -6):
    t = r / 170
    col = (int(120 + 135 * (1 - t)), int(180 + 75 * (1 - t)), 255, 255)
    d.ellipse([160 - r, 90 - r, 160 + r, 90 + r], fill=col)
rnd = random.Random(7)
for _ in range(60):
    a = rnd.uniform(0, math.tau)
    r0, r1 = rnd.randint(20, 60), rnd.randint(70, 190)
    d.line([(160 + math.cos(a) * r0, 90 + math.sin(a) * r0), (160 + math.cos(a) * r1, 90 + math.sin(a) * r1)],
           fill=(255, 255, 255, 255), width=1)
sv(im, 'cs_explosion')

# 4. desa hancur
im = canvas((70, 50, 90), (200, 120, 90))
d = ImageDraw.Draw(im)
d.polygon([(0, 110), (60, 90), (130, 112), (210, 84), (320, 108), (320, 124), (0, 124)], fill=(60, 56, 84, 255))
ground(im, 124, (74, 90, 60, 255), 4)
house(im, 24, 98, 40, 28, ruined=True)
house(im, 232, 100, 40, 26, ruined=True)
d = ImageDraw.Draw(im)
rnd = random.Random(9)
for _ in range(30):
    x, y = rnd.randint(0, W - 8), rnd.randint(128, 170)
    d.rectangle([x, y, x + rnd.randint(2, 6), y + rnd.randint(1, 3)], fill=(96, 76, 60, 255))
sprite(im, HERO, 100, 108, 5, 'right') if False else sprite(im, HERO, 96, 104, 5, 'left')
sprite(im, CHIEF, 190, 104, 5, 'down')
glow(im, 60, 96, 30, (255, 120, 40, 255), 90)
vignette(im, 100)
sv(im, 'cs_village_ruin')

# 5. perjalanan setahun
im = canvas((250, 160, 100), (255, 220, 150))
d = ImageDraw.Draw(im)
d.polygon([(0, 100), (70, 60), (140, 96), (210, 50), (320, 100), (320, 120), (0, 120)], fill=(120, 96, 120, 255))
d.polygon([(0, 120), (90, 92), (190, 118), (260, 90), (320, 116), (320, 130), (0, 130)], fill=(86, 110, 96, 255))
ground(im, 130, (112, 140, 84, 255), 5)
d = ImageDraw.Draw(im)
d.polygon([(130, 180), (190, 180), (170, 130), (158, 130)], fill=(176, 146, 100, 255))
ImageDraw.Draw(im).ellipse([40, 20, 70, 50], fill=(255, 250, 200, 255))
sprite(im, HERO, 146, 118, 3, 'up')
tree(im, 40, 120, 0.8)
tree(im, 260, 124, 0.9)
vignette(im, 70)
sv(im, 'cs_journey')

# 6. kota
im = canvas((100, 150, 210), (190, 210, 240))
d = ImageDraw.Draw(im)
ground(im, 130, (130, 120, 112, 255), 6)
d = ImageDraw.Draw(im)
for i, x in enumerate(range(-10, 320, 60)):
    hh = 50 + (i * 17) % 30
    d.rectangle([x, 130 - hh, x + 50, 130], fill=(150 + i * 4 % 40, 140, 150, 255), outline=OL)
    d.polygon([(x - 3, 130 - hh), (x + 25, 130 - hh - 20), (x + 53, 130 - hh)], fill=(90, 60, 110, 255), outline=OL)
    for wx in range(x + 6, x + 44, 14):
        d.rectangle([wx, 130 - hh + 10, wx + 6, 130 - hh + 18], fill=(250, 230, 130, 255), outline=OL)
d.rectangle([120, 70, 200, 130], fill=(120, 110, 130, 255), outline=OL)
d.rectangle([145, 98, 175, 130], fill=(80, 50, 30, 255), outline=OL)
d.rectangle([100, 52, 220, 72], fill=(170, 40, 40, 255), outline=OL)
d.rectangle([128, 36, 192, 50], fill=(60, 50, 80, 255), outline=OL)
sprite(im, HERO, 156, 132, 3, 'up')
vignette(im, 50)
sv(im, 'cs_city')

# 7. guild
im = Image.new('RGBA', (W, H), (70, 44, 30, 255))
d = ImageDraw.Draw(im)
for y in range(0, H, 12):
    d.line([(0, y), (W, y)], fill=(54, 34, 24, 255))
dither_noise(im, 8, 14, 0.2)
d.rectangle([0, 120, W, H], fill=(96, 70, 48, 255))
dither_noise(im, 9, 12, 0.25, (0, 120, W, H))
d.rectangle([110, 20, 210, 70], fill=(120, 90, 56, 255), outline=OL)
for i in range(6):
    d.rectangle([116 + (i % 3) * 30, 26 + (i // 3) * 22, 134 + (i % 3) * 30, 42 + (i // 3) * 22], fill=(230, 220, 180, 255), outline=OL)
d.rectangle([40, 100, 280, 112], fill=(126, 88, 50, 255), outline=OL)
glow(im, 60, 40, 40, (255, 190, 80, 255), 110)
glow(im, 260, 40, 40, (255, 190, 80, 255), 110)
sprite(im, ADV_MAGE, 30, 112, 4, 'down')
sprite(im, ADV_ARCHER, 80, 112, 4, 'down')
sprite(im, ADV_PRIEST, 210, 112, 4, 'down')
sprite(im, ADV_ROGUE, 258, 112, 4, 'down')
sprite(im, HERO, 146, 118, 5, 'up')
d = ImageDraw.Draw(im)
d.rectangle([150, 100, 166, 114], fill=(240, 230, 200, 255), outline=OL)
d.rectangle([154, 103, 162, 111], fill=(222, 168, 70, 255))
vignette(im, 100)
sv(im, 'cs_guild')

# 8. gerbang dungeon
im = canvas((30, 28, 60), (90, 60, 80))
stars(im, 11, 40, 60)
d = ImageDraw.Draw(im)
d.polygon([(0, 140), (0, 70), (60, 50), (110, 30), (210, 30), (260, 50), (320, 70), (320, 140)], fill=(58, 54, 66, 255), outline=OL)
dither_noise(im, 12, 14, 0.25, (0, 30, W, 140))
d.rectangle([118, 62, 202, 140], fill=(14, 10, 20, 255), outline=(150, 130, 90, 255))
d.pieslice([118, 36, 202, 90], 180, 360, fill=(14, 10, 20, 255), outline=(150, 130, 90, 255))
for i in range(6):
    d.rectangle([118, 140 + i * 6, 202, 143 + i * 6], fill=(70 - i * 8, 64 - i * 8, 84 - i * 8, 255))
ground(im, 146, (46, 50, 44, 255), 13)
glow(im, 108, 100, 26, (255, 160, 60, 255), 120)
glow(im, 212, 100, 26, (255, 160, 60, 255), 120)
d = ImageDraw.Draw(im)
for tx in (106, 210):
    d.rectangle([tx, 98, tx + 3, 112], fill=(90, 60, 40, 255))
    d.rectangle([tx - 1, 90, tx + 4, 98], fill=(255, 190, 70, 255))
sprite(im, HERO, 146, 138, 4, 'up')
vignette(im, 110)
sv(im, 'cs_dungeon_gate')

# 9. Hydra muncul
im = Image.new('RGBA', (W, H), (8, 10, 24, 255))
dither_noise(im, 14, 8, 0.2)
d = ImageDraw.Draw(im)
d.rectangle([0, 130, W, H], fill=(20, 24, 50, 255))
for x in range(0, W, 32):
    d.line([(x, 130), (x - 40 + (x // 8) % 30, H)], fill=(60, 66, 112, 255))
glow(im, 160, 80, 90, (80, 180, 255, 255), 160)
cr = Image.open(os.path.join(ROOT, 'crystal.png')).convert('RGBA')
im.alpha_composite(scaled(cr, 3), (112, 20))
for i, (x, y, h) in enumerate(((20, 50, 88), (220, 40, 100), (100, 10, 60))):
    pass
hy = Image.open(os.path.join(ROOT, 'hydra_3.png')).convert('RGBA')
dark = Image.new('RGBA', hy.size, (0, 0, 0, 0))
for yy in range(hy.height):
    for xx in range(hy.width):
        r, g, b, a = hy.getpixel((xx, yy))
        if a:
            dark.putpixel((xx, yy), (r // 2, g // 2, b // 2 + 20, 255))
im.alpha_composite(scaled(dark, 4), (64, 6))
d = ImageDraw.Draw(im)
d.rectangle([130, 150, 190, H], fill=(230, 200, 90, 255))
glow(im, 160, 180, 50, (255, 230, 150, 255), 130)
sprite(im, HERO, 148, 140, 4, 'up')
vignette(im, 90)
sv(im, 'cs_hydra')

# 10. kristal pecah
im = Image.new('RGBA', (W, H), (10, 14, 34, 255))
glow(im, 160, 80, 120, (150, 220, 255, 255), 220)
rnd = random.Random(21)
d = ImageDraw.Draw(im)
for _ in range(36):
    cx, cy = rnd.randint(60, 260), rnd.randint(20, 150)
    s = rnd.randint(4, 12)
    a = rnd.uniform(0, math.tau)
    pts = [(cx + math.cos(a + i * 2.1) * s, cy + math.sin(a + i * 2.1) * s) for i in range(3)]
    d.polygon(pts, fill=(160, 225, 255, 200), outline=(240, 252, 255, 255))
sprite(im, HERO, 120, 100, 5, 'right') if False else sprite(im, HERO, 108, 96, 5, 'left')
sprite(im, LILITH, 170, 96, 5, 'down')
vignette(im, 70)
sv(im, 'cs_crystal_break')

# 11. akhir (matahari)
im = canvas((255, 170, 90), (255, 235, 170))
d = ImageDraw.Draw(im)
d.ellipse([130, 30, 190, 90], fill=(255, 248, 200, 255))
glow(im, 160, 60, 80, (255, 240, 160, 255), 160)
d = ImageDraw.Draw(im)
d.polygon([(0, 120), (50, 90), (110, 116), (170, 84), (240, 112), (320, 92), (320, 130), (0, 130)], fill=(106, 130, 96, 255))
ground(im, 128, (92, 150, 80, 255), 22)
d = ImageDraw.Draw(im)
d.polygon([(0, 180), (0, 150), (60, 140), (120, 150), (120, 180)], fill=(60, 54, 66, 255), outline=OL)
tree(im, 250, 108, 1.1)
tree(im, 280, 114, 0.8)
import heroes
im.alpha_composite(scaled(heroes.hero_image('william', 'right', 0), 4), (104, 52))
im.alpha_composite(scaled(heroes.hero_image('lilith', 'left', 0), 4), (168, 52))
vignette(im, 50)
sv(im, 'cs_ending')

# 12. latar judul
im = canvas((10, 12, 32), (40, 28, 60))
stars(im, 31, 70, 80)
d = ImageDraw.Draw(im)
d.polygon([(0, 180), (0, 110), (40, 96), (90, 112), (130, 84), (190, 84), (230, 112), (280, 96), (320, 110), (320, 180)], fill=(30, 28, 44, 255))
dither_noise(im, 32, 10, 0.2, (0, 84, W, H))
d.rectangle([128, 74, 192, 180], fill=(10, 8, 16, 255))
d.rectangle([134, 84, 186, 180], fill=(214, 168, 46, 255), outline=OL)
for y in range(86, 180, 6):
    d.line([(134, y), (186, y)], fill=(140, 100, 24, 255))
d.line([(160, 84), (160, 180)], fill=(60, 40, 10, 255), width=2)
d.ellipse([152, 124, 168, 140], fill=(246, 208, 80, 255), outline=OL)
glow(im, 160, 130, 90, (255, 210, 90, 255), 100)
glow(im, 100, 130, 26, (255, 160, 60, 255), 120)
glow(im, 220, 130, 26, (255, 160, 60, 255), 120)
vignette(im, 120)
sv(im, 'title_bg')

print('Cutscene selesai ->', ROOT)
