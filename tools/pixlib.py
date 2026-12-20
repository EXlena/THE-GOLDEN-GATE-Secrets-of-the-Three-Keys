"""Pustaka kecil pixel art untuk THE GOLDEN GATE (dipakai make_assets.py dan make_scenes.py)."""
import os
import random
from PIL import Image, ImageDraw

OL = (22, 14, 28, 255)  # warna outline


def new(w=16, h=16):
    return Image.new('RGBA', (w, h), (0, 0, 0, 0))


def rect(im, x0, y0, x1, y1, c):
    if x1 < x0 or y1 < y0:
        return
    ImageDraw.Draw(im).rectangle([x0, y0, x1, y1], fill=c)


def px(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), c)


def outline(im, color=OL):
    w, h = im.size
    src = im.copy()
    for y in range(h):
        for x in range(w):
            if src.getpixel((x, y))[3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < w and 0 <= ny < h and src.getpixel((nx, ny))[3] > 0:
                        im.putpixel((x, y), color)
                        break
    return im


def mirror(im):
    return im.transpose(Image.FLIP_LEFT_RIGHT)


def save(root, im, name):
    im.save(os.path.join(root, name + '.png'))


def scaled(im, k):
    return im.resize((im.width * k, im.height * k), Image.NEAREST)


# ---------------------------------------------------------------- humanoid
HERO = dict(skin=(236, 188, 150, 255), hair=(92, 58, 36, 255), body=(150, 165, 190, 255),
            body_d=(96, 110, 140, 255), legs=(64, 70, 100, 255), weapon='sword', cape=(160, 40, 48, 255))
LILITH = dict(skin=(244, 200, 168, 255), hair=(222, 168, 70, 255), body=(206, 84, 132, 255),
              body_d=(150, 52, 100, 255), robe=True, longhair=True)
CHIEF = dict(skin=(226, 180, 146, 255), hair=(232, 232, 236, 255), body=(126, 92, 58, 255),
             body_d=(88, 62, 38, 255), robe=True, beard=True, weapon='staff')
ADV_MAGE = dict(skin=(236, 188, 150, 255), hair=(60, 60, 120, 255), body=(70, 90, 190, 255),
                body_d=(44, 58, 130, 255), robe=True, hat='pointed', weapon='staff')
ADV_ARCHER = dict(skin=(226, 176, 140, 255), hair=(80, 52, 30, 255), body=(70, 130, 70, 255),
                  body_d=(44, 90, 48, 255), legs=(80, 60, 40, 255), hat='hood', weapon='bow')
ADV_PRIEST = dict(skin=(240, 196, 160, 255), hair=(200, 180, 120, 255), body=(236, 232, 220, 255),
                  body_d=(190, 180, 150, 255), robe=True, weapon='staff')
ADV_ROGUE = dict(skin=(214, 166, 130, 255), hair=(30, 30, 40, 255), body=(70, 66, 84, 255),
                 body_d=(44, 40, 56, 255), legs=(50, 46, 60, 255), hat='hood', weapon='dagger')

SILVER = (214, 220, 232, 255)
WOOD = (122, 84, 46, 255)
GOLD = (240, 200, 70, 255)
EYE = (30, 22, 34, 255)


def _weapon(im, s, direction):
    wp = s.get('weapon')
    if not wp:
        return
    if wp == 'sword' or wp == 'dagger':
        ln = 6 if wp == 'sword' else 4
        if direction == 'down':
            rect(im, 13, 11 - ln, 13, 10, SILVER)
            rect(im, 12, 11, 14, 11, WOOD)
        elif direction == 'up':
            rect(im, 2, 11 - ln, 2, 10, SILVER)
            rect(im, 1, 11, 3, 11, WOOD)
        else:
            rect(im, 3, 12 - ln, 3, 11, SILVER)
            rect(im, 2, 12, 4, 12, WOOD)
    elif wp == 'staff':
        x = 13 if direction == 'down' else (2 if direction == 'up' else 3)
        rect(im, x, 3, x, 14, WOOD)
        rect(im, x - 1, 1, x + 1, 3, (120, 220, 255, 255))
    elif wp == 'bow':
        x = 13 if direction == 'down' else (2 if direction == 'up' else 3)
        for y in range(3, 13):
            px(im, x + (1 if 5 < y < 10 else 0), y, WOOD)
        rect(im, x + 1 if False else x, 3, x, 3, WOOD)


def humanoid(direction, frame, s):
    """Gambar karakter 16x16. direction: down/up/left. frame: 0 diam, 1/2 langkah."""
    im = new()
    skin, hair, body, bd = s['skin'], s['hair'], s['body'], s['body_d']
    legs = s.get('legs', bd)
    boots = (54, 40, 34, 255)
    robe, longhair, beard = s.get('robe', False), s.get('longhair', False), s.get('beard', False)
    hat, cape = s.get('hat'), s.get('cape')
    step = [(0, 0), (1, 0), (0, 1)][frame]
    if direction in ('down', 'up'):
        if robe:
            rect(im, 4, 10, 11, 13, bd)
            rect(im, 4, 13, 11, 13, body)
            if frame == 1:
                px(im, 4, 13, (0, 0, 0, 0))
            if frame == 2:
                px(im, 11, 13, (0, 0, 0, 0))
        else:
            rect(im, 5, 11, 6, 13 - step[0], legs)
            rect(im, 9, 11, 10, 13 - step[1], legs)
            rect(im, 5, 13 - step[0], 6, 13 - step[0], boots)
            rect(im, 9, 13 - step[1], 10, 13 - step[1], boots)
        rect(im, 4, 7, 11, 10, body)
        rect(im, 4, 10, 11, 10, bd)
        rect(im, 3, 7, 3, 10, bd)
        rect(im, 12, 7, 12, 10, bd)
        px(im, 3, 11, skin)
        px(im, 12, 11, skin)
        if cape and direction == 'up':
            rect(im, 4, 7, 11, 12, cape)
        if direction == 'down':
            rect(im, 5, 2, 10, 3, hair)
            rect(im, 4, 3, 4, 5, hair)
            rect(im, 11, 3, 11, 5, hair)
            rect(im, 5, 4, 10, 6, skin)
            px(im, 6, 5, EYE)
            px(im, 9, 5, EYE)
            if beard:
                rect(im, 5, 6, 10, 8, hair)
            if longhair:
                rect(im, 4, 6, 4, 10, hair)
                rect(im, 11, 6, 11, 10, hair)
        else:
            rect(im, 4, 2, 11, 6, hair)
            if longhair:
                rect(im, 4, 2, 11, 10, hair)
    else:
        if robe:
            rect(im, 5, 10, 10, 13, bd)
            rect(im, 5, 13, 10, 13, body)
        else:
            rect(im, 6, 11, 7, 13 - step[0], legs)
            rect(im, 8, 11, 9, 13 - step[1], legs)
            rect(im, 6, 13 - step[0], 7, 13 - step[0], boots)
            rect(im, 8, 13 - step[1], 9, 13 - step[1], boots)
        rect(im, 5, 7, 10, 10, body)
        rect(im, 5, 10, 10, 10, bd)
        rect(im, 5, 8, 6, 10, bd)
        px(im, 5, 11, skin)
        if cape:
            rect(im, 8, 7, 10, 12, cape)
        rect(im, 5, 2, 10, 3, hair)
        rect(im, 8, 3, 10, 6, hair)
        rect(im, 4, 4, 8, 6, skin)
        px(im, 5, 5, EYE)
        if beard:
            rect(im, 4, 6, 8, 8, hair)
        if longhair:
            rect(im, 8, 3, 10, 10, hair)
    if hat == 'pointed':
        rect(im, 4, 2, 11, 2, bd)
        rect(im, 5, 1, 10, 1, body)
        rect(im, 7, 0, 8, 0, body)
    elif hat == 'hood':
        rect(im, 4, 1, 11, 3, bd)
        if direction == 'up':
            rect(im, 4, 1, 11, 6, bd)
    _weapon(im, s, direction)
    return outline(im)


def humanoid_sheet(root, prefix, spec):
    for d in ('down', 'up', 'left'):
        for f in range(3):
            im = humanoid(d, f, spec)
            save(root, im, '%s_%s_%d' % (prefix, d, f))
            if d == 'left':
                save(root, mirror(im), '%s_right_%d' % (prefix, f))


# ---------------------------------------------------------------- monsters
def orc(direction, frame):
    im = new()
    skin, dark, leather = (98, 152, 72, 255), (60, 104, 52, 255), (122, 80, 48, 255)
    step = [(0, 0), (1, 0), (0, 1)][frame]
    if direction in ('down', 'up'):
        rect(im, 5, 12, 6, 14 - step[0], dark)
        rect(im, 9, 12, 10, 14 - step[1], dark)
        rect(im, 3, 7, 12, 11, leather)
        rect(im, 3, 11, 12, 11, (84, 54, 34, 255))
        rect(im, 2, 8, 2, 11, skin)
        rect(im, 13, 8, 13, 11, skin)
        rect(im, 4, 2, 11, 6, skin if direction == 'down' else dark)
        if direction == 'down':
            px(im, 5, 4, (230, 60, 50, 255))
            px(im, 10, 4, (230, 60, 50, 255))
            px(im, 5, 6, (240, 240, 220, 255))
            px(im, 10, 6, (240, 240, 220, 255))
            rect(im, 6, 5, 9, 5, dark)
        rect(im, 14, 4, 14, 11, WOOD)
        rect(im, 14, 3, 15, 5, (96, 66, 38, 255))
    else:
        rect(im, 6, 12, 7, 14 - step[0], dark)
        rect(im, 8, 12, 9, 14 - step[1], dark)
        rect(im, 4, 7, 11, 11, leather)
        rect(im, 4, 11, 11, 11, (84, 54, 34, 255))
        rect(im, 3, 8, 4, 11, skin)
        rect(im, 4, 2, 11, 6, skin)
        px(im, 5, 4, (230, 60, 50, 255))
        px(im, 5, 6, (240, 240, 220, 255))
        rect(im, 9, 2, 11, 3, dark)
        rect(im, 2, 5, 2, 12, WOOD)
        rect(im, 1, 4, 3, 6, (96, 66, 38, 255))
    return outline(im)


def crank(direction, frame):
    im = new()
    metal, metal_d, copper = (132, 142, 158, 255), (84, 92, 110, 255), (200, 130, 60, 255)
    red = (255, 70, 60, 255)
    step = [(0, 0), (1, 0), (0, 1)][frame]
    if direction in ('down', 'up'):
        rect(im, 5, 11, 5, 13 - step[0], metal_d)
        rect(im, 10, 11, 10, 13 - step[1], metal_d)
        rect(im, 4, 13 - step[0], 6, 13 - step[0], metal)
        rect(im, 9, 13 - step[1], 11, 13 - step[1], metal)
        rect(im, 4, 6, 11, 10, metal)
        rect(im, 4, 10, 11, 10, metal_d)
        rect(im, 3, 7, 3, 10, metal_d)
        rect(im, 12, 7, 12, 10, metal_d)
        rect(im, 5, 2, 10, 5, metal)
        rect(im, 5, 2, 10, 2, metal_d)
        if direction == 'down':
            rect(im, 6, 3, 9, 4, (30, 20, 24, 255))
            px(im, 7, 3, red)
            px(im, 8, 3, red)
            px(im, 7, 4, red)
            px(im, 8, 4, red)
            rect(im, 6, 8, 9, 9, copper)
            px(im, 7, 8, metal_d)
            px(im, 8, 9, metal_d)
        else:
            rect(im, 5, 7, 10, 10, copper)
            rect(im, 11, 2, 12, 5, copper)
            px(im, 7, 8, metal_d)
            px(im, 8, 9, metal_d)
        rect(im, 7, 0, 8, 1, copper)
    else:
        rect(im, 6, 11, 6, 13 - step[0], metal_d)
        rect(im, 9, 11, 9, 13 - step[1], metal_d)
        rect(im, 5, 13 - step[0], 7, 13 - step[0], metal)
        rect(im, 8, 13 - step[1], 10, 13 - step[1], metal)
        rect(im, 5, 6, 10, 10, metal)
        rect(im, 5, 10, 10, 10, metal_d)
        rect(im, 4, 2, 9, 5, metal)
        px(im, 5, 3, red)
        px(im, 5, 4, red)
        rect(im, 9, 7, 12, 10, copper)
        px(im, 10, 8, metal_d)
        px(im, 11, 9, metal_d)
        rect(im, 6, 0, 7, 1, copper)
    return outline(im)


def lurker(direction, frame):
    im = new()
    body, body_d, claw = (70, 46, 100, 255), (44, 28, 66, 255), (150, 130, 180, 255)
    glow = (255, 230, 70, 255)
    sway = [0, 1, 0][frame]
    if direction in ('down', 'up'):
        rect(im, 3, 5 + sway, 12, 12, body)
        rect(im, 4, 3 + sway, 11, 6, body)
        rect(im, 3, 11, 12, 12, body_d)
        rect(im, 1, 8, 2, 13 - sway, body_d)
        rect(im, 13, 8, 14, 12 + sway, body_d)
        px(im, 1, 14 - sway, claw)
        px(im, 2, 14 - sway, claw)
        px(im, 13, 13 + sway, claw)
        px(im, 14, 13 + sway, claw)
        rect(im, 4, 13, 5, 14, body_d)
        rect(im, 10, 13, 11, 14, body_d)
        if direction == 'down':
            rect(im, 5, 5 + sway, 6, 6 + sway, glow)
            rect(im, 9, 5 + sway, 10, 6 + sway, glow)
            for x in range(5, 11, 2):
                px(im, x, 9, (240, 240, 230, 255))
        else:
            rect(im, 5, 5, 10, 8, body_d)
    else:
        rect(im, 4, 5 + sway, 12, 12, body)
        rect(im, 3, 3 + sway, 9, 7, body)
        rect(im, 4, 11, 12, 12, body_d)
        rect(im, 1, 8, 3, 12 - sway, body_d)
        px(im, 1, 13 - sway, claw)
        px(im, 2, 13 - sway, claw)
        rect(im, 5, 13, 6, 14, body_d)
        rect(im, 10, 13, 11, 14, body_d)
        rect(im, 4, 5 + sway, 5, 6 + sway, glow)
        px(im, 3, 8, (240, 240, 230, 255))
        px(im, 4, 8, (240, 240, 230, 255))
    return outline(im)


def monster_sheet(root, prefix, fn):
    for d in ('down', 'up', 'left'):
        for f in range(3):
            im = fn(d, f)
            save(root, im, '%s_%s_%d' % (prefix, d, f))
            if d == 'left':
                save(root, mirror(im), '%s_right_%d' % (prefix, f))


# ---------------------------------------------------------------- textures
def noise_fill(im, base, var, seed, density=0.18):
    rnd = random.Random(seed)
    w, h = im.size
    for y in range(h):
        for x in range(w):
            c = list(base)
            if rnd.random() < density:
                d = rnd.randint(-var, var)
                c = [max(0, min(255, v + d)) for v in c[:3]] + [255]
            im.putpixel((x, y), tuple(c))
