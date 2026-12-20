"""Sprite William (ksatria rambut hitam) dan Lilith, kanvas 28x28 (digambar 24x24 lalu digeser).

William: armor perak-biru, jubah pendek biru tua, pedang lurus bergagang emas. Orisinal.
Lilith: rambut pirang berkepang, gaun krem, selendang mauve.
Bingkai William: jalan (0-2), serang ringan (atk 0-2), serang berat (hvy 0-3).
"""
from pixlib import new, rect, px, outline, mirror, save

SZ = 28
OFX, OFY = 2, 3          # geseran 24x24 -> 28x28 (kaki di y=25)

SKIN = (244, 204, 170, 255)
SKIN_D = (220, 170, 136, 255)
EYE = (30, 24, 40, 255)
WHITE = (255, 255, 255, 255)

W_HAIR = (30, 30, 44, 255)
W_HAIR_L = (66, 70, 96, 255)
W_ARM = (170, 188, 218, 255)
W_ARM_L = (210, 224, 244, 255)
W_ARM_D = (104, 124, 170, 255)
W_CAPE = (44, 70, 140, 255)
W_CAPE_D = (30, 48, 100, 255)
W_LEG = (52, 62, 104, 255)
BOOT = (86, 58, 40, 255)
GOLD = (244, 202, 74, 255)
BLADE = (214, 224, 238, 255)
BLADE_D = (150, 166, 196, 255)

L_HAIR = (226, 176, 84, 255)
L_HAIR_D = (186, 136, 58, 255)
L_HAIR_L = (248, 210, 128, 255)
L_DRESS = (246, 232, 218, 255)
L_DRESS_D = (206, 186, 176, 255)
L_SHAWL = (196, 134, 138, 255)
L_SHAWL_D = (152, 98, 108, 255)
L_EYE = (92, 104, 140, 255)


def line(im, x0, y0, x1, y1, c, ox=OFX, oy=OFY):
    """Garis Bresenham (koordinat lokal 24x24 -> kanvas 28x28)."""
    x0, y0, x1, y1 = int(round(x0)) + ox, int(round(y0)) + oy, int(round(x1)) + ox, int(round(y1)) + oy
    dx, dy = abs(x1 - x0), -abs(y1 - y0)
    sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
    err = dx + dy
    while True:
        px(im, x0, y0, c)
        if x0 == x1 and y0 == y1:
            break
        e2 = 2 * err
        if e2 >= dy:
            err += dy
            x0 += sx
        if e2 <= dx:
            err += dx
            y0 += sy


def sword(im, hand, tip, heavy=False):
    hx, hy = hand
    tx, ty = tip
    dx, dy = tx - hx, ty - hy
    n = max(1.0, (dx * dx + dy * dy) ** 0.5)
    ux, uy = dx / n, dy / n
    nx, ny = -uy, ux
    # gagang + pommel
    line(im, hx - ux * 1.5, hy - uy * 1.5, hx + ux * 0.5, hy + uy * 0.5, BOOT)
    px(im, int(round(hx - ux * 2)) + OFX, int(round(hy - uy * 2)) + OFY, GOLD)
    # pelindung emas
    gx, gy = hx + ux * 1.5, hy + uy * 1.5
    line(im, gx - nx * 2, gy - ny * 2, gx + nx * 2, gy + ny * 2, GOLD)
    # bilah
    bx, by = hx + ux * 2.5, hy + uy * 2.5
    line(im, bx, by, tx, ty, BLADE)
    line(im, bx + nx, by + ny, tx + nx, ty + ny, BLADE_D)
    if heavy:
        line(im, bx - nx, by - ny, tx - nx, ty - ny, BLADE_D)


# --------------------------------------------------------------------- William
SWING = {
    # (arah): {'idle': (hand, tip), 'atk': [3 bingkai], 'hvy': [4 bingkai]}
    'down': {
        'idle': ((18, 17), (19, 9)),
        'atk': [((18, 15), (21, 5)), ((16, 15), (4, 12)), ((13, 17), (5, 22))],
        'hvy': [((18, 13), (17, -1)), ((19, 12), (22, -1)), ((15, 15), (5, 14)), ((12, 18), (6, 24))],
    },
    'up': {
        'idle': ((18, 17), (19, 9)),
        'atk': [((18, 14), (21, 9)), ((16, 12), (6, 4)), ((12, 11), (4, 7))],
        'hvy': [((18, 14), (21, 14)), ((19, 15), (22, 19)), ((16, 12), (8, 1)), ((12, 11), (3, 6))],
    },
    'left': {
        'idle': ((7, 17), (6, 9)),
        'atk': [((8, 15), (14, 4)), ((6, 15), (-2, 13)), ((5, 17), (0, 23))],
        'hvy': [((10, 13), (14, -1)), ((11, 12), (17, -1)), ((6, 14), (-2, 12)), ((4, 18), (1, 24))],
    },
}


def william(direction, kind='walk', idx=0):
    """direction: down/up/left. kind: walk(0-2) / atk(0-2) / hvy(0-3)."""
    d = new(24, 24)
    frame = idx if kind == 'walk' else 0
    lift = [(0, 0), (1, 0), (0, 1)][frame]
    arm_sw = [0, 1, -1][frame]
    attacking = kind != 'walk'
    side = direction == 'left'
    if direction == 'up':
        rect(d, 5, 12, 18, 19 - 0, W_CAPE)
        rect(d, 5, 19, 18, 19, W_CAPE_D)
    # kaki
    if not side:
        rect(d, 8, 18, 10, 21 - lift[0], W_LEG)
        rect(d, 13, 18, 15, 21 - lift[1], W_LEG)
        rect(d, 8, 21 - lift[0], 10, 22 - lift[0], BOOT)
        rect(d, 13, 21 - lift[1], 15, 22 - lift[1], BOOT)
    else:
        rect(d, 9, 18, 11, 21 - lift[0], W_LEG)
        rect(d, 12, 18, 14, 21 - lift[1], W_LEG)
        rect(d, 8, 21 - lift[0], 11, 22 - lift[0], BOOT)
        rect(d, 11, 21 - lift[1], 14, 22 - lift[1], BOOT)
    if direction == 'up':
        rect(d, 8, 12, 15, 17, W_ARM)
        rect(d, 8, 17, 15, 17, W_ARM_D)
        rect(d, 6, 12, 8, 13, W_ARM_L)
        rect(d, 15, 12, 17, 13, W_ARM_L)
        rect(d, 6, 14, 7, 16 + arm_sw, W_ARM_D)
        rect(d, 16, 14, 17, 16 - arm_sw, W_ARM_D)
        rect(d, 9, 13, 14, 15, W_CAPE)  # jubah di punggung
        rect(d, 6, 1, 17, 11, W_HAIR)
        rect(d, 8, 3, 12, 4, W_HAIR_L)
        rect(d, 7, 11, 16, 11, W_HAIR)
    elif direction == 'down':
        rect(d, 5, 13, 6, 19, W_CAPE)      # jubah terlihat di sisi
        rect(d, 17, 13, 18, 19, W_CAPE)
        rect(d, 8, 12, 15, 17, W_ARM)
        rect(d, 8, 17, 15, 17, W_ARM_D)
        rect(d, 11, 13, 12, 15, W_ARM_L)
        rect(d, 11, 14, 12, 14, GOLD)
        rect(d, 8, 16, 15, 16, BOOT)
        rect(d, 11, 16, 12, 16, GOLD)
        rect(d, 6, 12, 8, 13, W_ARM_L)
        rect(d, 15, 12, 17, 13, W_ARM_L)
        rect(d, 6, 14, 7, 16 + arm_sw, W_ARM_D)
        rect(d, 16, 14, 17, 16 - arm_sw, W_ARM_D)
        px(d, 6, 17 + arm_sw, SKIN)
        px(d, 17, 17 - arm_sw, SKIN)
        # kepala
        rect(d, 7, 5, 16, 11, SKIN)
        rect(d, 8, 11, 15, 11, SKIN_D)
        rect(d, 6, 1, 17, 5, W_HAIR)
        rect(d, 6, 5, 7, 9, W_HAIR)
        rect(d, 16, 5, 17, 9, W_HAIR)
        rect(d, 7, 5, 9, 7, W_HAIR)       # poni
        rect(d, 13, 5, 15, 6, W_HAIR)
        rect(d, 10, 5, 12, 5, W_HAIR)
        rect(d, 8, 2, 12, 2, W_HAIR_L)
        rect(d, 9, 8, 9, 9, EYE)
        rect(d, 14, 8, 14, 9, EYE)
        px(d, 9, 8, WHITE)
        px(d, 14, 8, WHITE)
        px(d, 11, 10, SKIN_D)
    else:
        rect(d, 5, 13, 8, 19, W_CAPE)      # jubah di belakang
        rect(d, 9, 12, 14, 17, W_ARM)
        rect(d, 9, 17, 14, 17, W_ARM_D)
        rect(d, 8, 16, 14, 16, BOOT)
        rect(d, 9, 12, 13, 13, W_ARM_L)
        rect(d, 7, 14, 9, 16 + arm_sw, W_ARM_D)
        px(d, 7, 17 + arm_sw, SKIN)
        rect(d, 6, 5, 15, 11, SKIN)
        rect(d, 6, 1, 17, 5, W_HAIR)
        rect(d, 11, 5, 17, 10, W_HAIR)
        rect(d, 6, 5, 8, 6, W_HAIR)
        rect(d, 8, 2, 13, 2, W_HAIR_L)
        rect(d, 8, 8, 8, 9, EYE)
        px(d, 8, 8, WHITE)
        px(d, 6, 10, SKIN_D)
    im = new(SZ, SZ)
    im.alpha_composite(d, (OFX, OFY))
    # pedang
    if kind == 'walk':
        hand, tip = SWING[direction]['idle']
        if direction == 'up':
            tmp = new(SZ, SZ)
            sword(tmp, hand, tip)
            tmp.alpha_composite(im)
            im = tmp
        else:
            sword(im, hand, tip)
    else:
        key = 'atk' if kind == 'atk' else 'hvy'
        hand, tip = SWING[direction][key][idx]
        if direction == 'up' and idx < (1 if kind == 'atk' else 2):
            tmp = new(SZ, SZ)
            sword(tmp, hand, tip, kind == 'hvy')
            tmp.alpha_composite(im)
            im = tmp
        else:
            sword(im, hand, tip, kind == 'hvy')
    return outline(im)


# --------------------------------------------------------------------- Lilith
def lilith(direction, frame=0):
    d = new(24, 24)
    sway = [0, 1, -1][frame]
    lift = [0, 1, 0][frame]
    side = direction == 'left'
    # gaun
    if not side:
        rect(d, 6, 15, 17, 20, L_DRESS)
        rect(d, 5, 19, 18, 21, L_DRESS)
        rect(d, 5, 21, 18, 21, L_DRESS_D)
        for x in (8, 11, 14):
            rect(d, x, 17, x, 20, L_DRESS_D)
        rect(d, 8 + sway, 22, 10 + sway, 22, (96, 64, 48, 255))
        rect(d, 13 - sway, 22, 15 - sway, 22, (96, 64, 48, 255))
    else:
        rect(d, 7, 15, 16, 20, L_DRESS)
        rect(d, 6, 19, 17, 21, L_DRESS)
        rect(d, 6, 21, 17, 21, L_DRESS_D)
        rect(d, 8 + sway, 22, 11 + sway, 22, (96, 64, 48, 255))
        rect(d, 12 - sway, 22, 14 - sway, 22, (96, 64, 48, 255))
    rect(d, 8, 12, 15, 15, L_DRESS)
    if direction == 'down':
        rect(d, 11, 12, 12, 14, (214, 196, 184, 255))
        rect(d, 8, 15, 15, 15, L_DRESS_D)
        rect(d, 5, 12, 18, 14, L_SHAWL)
        rect(d, 5, 14, 7, 17, L_SHAWL)
        rect(d, 16, 14, 18, 17, L_SHAWL)
        rect(d, 5, 17, 7, 17, L_SHAWL_D)
        rect(d, 16, 17, 18, 17, L_SHAWL_D)
        px(d, 6, 18, SKIN)
        px(d, 17, 18, SKIN)
        rect(d, 7, 4, 16, 11, SKIN)
        rect(d, 6, 1, 17, 5, L_HAIR)
        rect(d, 5, 3, 6, 12, L_HAIR)
        rect(d, 17, 3, 18, 12, L_HAIR)
        rect(d, 7, 5, 10, 7, L_HAIR)
        rect(d, 13, 5, 16, 6, L_HAIR)
        rect(d, 8, 2, 14, 2, L_HAIR_L)
        rect(d, 9, 8, 9, 9, L_EYE)
        rect(d, 14, 8, 14, 9, L_EYE)
        px(d, 9, 8, WHITE)
        px(d, 14, 8, WHITE)
        rect(d, 17, 12, 18, 17, L_HAIR_D)     # kepang
        rect(d, 17, 15, 18, 17, L_HAIR)
    elif direction == 'up':
        rect(d, 5, 12, 18, 15, L_SHAWL)
        rect(d, 5, 15, 7, 17, L_SHAWL_D)
        rect(d, 16, 15, 18, 17, L_SHAWL_D)
        rect(d, 5, 1, 18, 13, L_HAIR)
        rect(d, 8, 3, 13, 4, L_HAIR_L)
        rect(d, 10, 8, 13, 17, L_HAIR_D)      # kepang di punggung
        rect(d, 11, 15, 12, 18, L_HAIR)
    else:
        rect(d, 8, 12, 15, 14, L_SHAWL)
        rect(d, 8, 14, 11, 17, L_SHAWL_D)
        px(d, 8, 18, SKIN)
        rect(d, 6, 4, 15, 11, SKIN)
        rect(d, 6, 1, 18, 5, L_HAIR)
        rect(d, 11, 4, 18, 13, L_HAIR)
        rect(d, 6, 5, 8, 6, L_HAIR)
        rect(d, 8, 2, 13, 2, L_HAIR_L)
        rect(d, 8, 8, 8, 9, L_EYE)
        px(d, 8, 8, WHITE)
        rect(d, 13, 13, 15, 18, L_HAIR_D)
    im = new(SZ, SZ)
    im.alpha_composite(d, (OFX, OFY))
    return outline(im)


def hero_image(who, direction='down', frame=0):
    """Untuk cutscene: kanvas 28x28 yang diam. direction boleh 'right' (dicerminkan)."""
    mir = direction == 'right'
    dd = 'left' if mir else direction
    im = william(dd, 'walk', frame) if who == 'william' else lilith(dd, frame)
    return mirror(im) if mir else im


def save_sheets(root):
    for d in ('down', 'up', 'left'):
        for f in range(3):
            w = william(d, 'walk', f)
            l = lilith(d, f)
            save(root, w, 'player_%s_%d' % (d, f))
            save(root, l, 'lilith_%s_%d' % (d, f))
            if d == 'left':
                save(root, mirror(w), 'player_right_%d' % f)
                save(root, mirror(l), 'lilith_right_%d' % f)
        for i in range(3):
            a = william(d, 'atk', i)
            save(root, a, 'player_atk_%s_%d' % (d, i))
            if d == 'left':
                save(root, mirror(a), 'player_atk_right_%d' % i)
        for i in range(4):
            a = william(d, 'hvy', i)
            save(root, a, 'player_hvy_%s_%d' % (d, i))
            if d == 'left':
                save(root, mirror(a), 'player_hvy_right_%d' % i)
