#!/usr/bin/env python3
"""Sintesis efek suara dan musik (WAV 16-bit mono 22050 Hz). Pemakaian: python3 make_audio.py <folder>"""
import math
import os
import random
import struct
import sys
import wave

ROOT = sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/audio'
os.makedirs(ROOT, exist_ok=True)
SR = 22050
rnd = random.Random(42)


def write(name, samples, gain=0.8):
    peak = max(1e-9, max(abs(s) for s in samples))
    k = gain / max(peak, 1.0) if peak > 1.0 else gain
    with wave.open(os.path.join(ROOT, name + '.wav'), 'wb') as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(b''.join(struct.pack('<h', int(max(-1, min(1, s * k)) * 32767)) for s in samples))


def osc(kind, phase):
    p = phase % 1.0
    if kind == 'sine':
        return math.sin(2 * math.pi * p)
    if kind == 'square':
        return 1.0 if p < 0.5 else -1.0
    if kind == 'saw':
        return 2 * p - 1
    if kind == 'tri':
        return 4 * abs(p - 0.5) - 1
    return rnd.uniform(-1, 1)


def tone(freq, dur, kind='sine', vol=0.5, a=0.005, r=0.08, sweep=0.0, decay=None):
    n = int(dur * SR)
    out = []
    phase = 0.0
    for i in range(n):
        t = i / SR
        f = freq + sweep * t
        phase += max(1.0, f) / SR
        env = min(1.0, t / a) if a > 0 else 1.0
        rem = dur - t
        if rem < r:
            env *= max(0.0, rem / r)
        if decay:
            env *= math.exp(-t * decay)
        out.append(osc(kind, phase) * vol * env)
    return out


def noise(dur, vol=0.4, decay=8.0, a=0.002):
    n = int(dur * SR)
    return [rnd.uniform(-1, 1) * vol * math.exp(-i / SR * decay) * min(1.0, i / SR / a) for i in range(n)]


def mix(*tracks, offsets=None):
    offsets = offsets or [0] * len(tracks)
    length = max(int(o * SR) + len(t) for t, o in zip(tracks, offsets))
    out = [0.0] * length
    for t, o in zip(tracks, offsets):
        s = int(o * SR)
        for i, v in enumerate(t):
            out[s + i] += v
    return out


def seq(notes, kind='sine', vol=0.4, step=0.12, dur=0.2, **kw):
    tracks, offs = [], []
    for i, n in enumerate(notes):
        tracks.append(tone(n, dur, kind, vol, **kw))
        offs.append(i * step)
    return mix(*tracks, offsets=offs)


def lowpass(x, k=0.2):
    y, prev = [], 0.0
    for v in x:
        prev += k * (v - prev)
        y.append(prev)
    return y


NOTE = {'C': 0, 'D': 2, 'E': 4, 'F': 5, 'G': 7, 'A': 9, 'B': 11}


def hz(name, octave):
    return 440.0 * 2 ** ((NOTE[name] + (octave - 4) * 12 - 9) / 12.0)


# ------------------------------------------------------------------ SFX
write('swing', mix(lowpass(noise(0.16, 0.7, 14), 0.5), tone(600, 0.14, 'sine', 0.15, sweep=-3000, r=0.05)), 0.7)
write('heavy', mix(lowpass(noise(0.3, 0.8, 7), 0.35), tone(200, 0.28, 'saw', 0.25, sweep=-500, r=0.1)), 0.8)
write('hit', mix(noise(0.14, 0.7, 24), tone(140, 0.16, 'sine', 0.7, sweep=-400, r=0.05)), 0.85)
write('hurt', mix(tone(320, 0.3, 'saw', 0.4, sweep=-700, r=0.1), noise(0.12, 0.4, 20)), 0.8)
write('parry', mix(tone(1800, 0.45, 'sine', 0.35, decay=7), tone(2650, 0.4, 'sine', 0.25, decay=9),
                   tone(1200, 0.3, 'square', 0.1, decay=14), noise(0.05, 0.5, 40)), 0.8)
write('guard_break', mix(noise(0.45, 0.6, 9), tone(900, 0.4, 'square', 0.15, sweep=-1500, r=0.1),
                         tone(3000, 0.3, 'sine', 0.2, decay=10)), 0.8)
write('enemy_die', mix(tone(260, 0.4, 'saw', 0.4, sweep=-500, r=0.15), lowpass(noise(0.35, 0.5, 8), 0.3)), 0.8)
write('pickup', seq([hz('C', 5), hz('E', 5), hz('G', 5)], 'sine', 0.4, 0.06, 0.14), 0.7)
write('chest', mix(tone(180, 0.18, 'square', 0.25, decay=10), seq([hz('G', 5), hz('C', 6)], 'tri', 0.35, 0.1, 0.25)), 0.8)
write('key', seq([hz('C', 5), hz('E', 5), hz('G', 5), hz('C', 6), hz('E', 6)], 'sine', 0.4, 0.09, 0.3, decay=3), 0.8)
write('potion', mix(tone(300, 0.25, 'sine', 0.4, sweep=900, r=0.05), tone(500, 0.2, 'sine', 0.3, sweep=800, r=0.05)), 0.7)
write('levelup', seq([hz('C', 5), hz('E', 5), hz('G', 5), hz('C', 6)], 'tri', 0.45, 0.09, 0.3, decay=2), 0.8)
write('click', tone(900, 0.05, 'square', 0.2, decay=40), 0.5)
write('error', mix(tone(180, 0.18, 'square', 0.3, r=0.04), tone(140, 0.2, 'square', 0.3, r=0.04)), 0.6)
write('warning', mix(tone(880, 0.12, 'square', 0.25, r=0.02), tone(880, 0.12, 'square', 0.25, r=0.02), offsets=[0, 0.18]), 0.6)
write('gate_open', mix(lowpass(noise(2.0, 0.5, 0.4, 0.2), 0.08), tone(55, 2.0, 'saw', 0.4, sweep=25, r=0.4),
                       seq([hz('C', 5), hz('G', 5), hz('C', 6)], 'sine', 0.3, 0.5, 0.8, decay=2)), 0.85)
write('slide', tone(300, 0.08, 'sine', 0.3, sweep=300, r=0.03), 0.5)
write('wire', tone(1200, 0.12, 'sine', 0.3, sweep=800, r=0.04), 0.6)
write('mirror', tone(2000, 0.25, 'sine', 0.3, decay=12), 0.6)
write('solve', seq([hz('E', 5), hz('G', 5), hz('B', 5), hz('E', 6)], 'tri', 0.4, 0.11, 0.35, decay=2.5), 0.85)
write('hydra_roar', mix(lowpass(tone(70, 1.4, 'saw', 0.7, sweep=-25, a=0.1, r=0.5), 0.12),
                        lowpass(noise(1.3, 0.6, 1.5, 0.1), 0.15), tone(110, 1.2, 'square', 0.15, sweep=-40, r=0.4)), 0.9)
write('fire', mix(lowpass(noise(1.1, 0.9, 1.2, 0.15), 0.2), tone(90, 1.0, 'saw', 0.2, r=0.3)), 0.8)
write('stomp', mix(tone(60, 0.5, 'sine', 0.9, sweep=-30, decay=5), lowpass(noise(0.5, 0.8, 6), 0.1)), 0.95)
write('head_cut', mix(noise(0.2, 0.7, 12), tone(500, 0.5, 'saw', 0.3, sweep=-900, r=0.2),
                      lowpass(tone(70, 0.9, 'saw', 0.5, sweep=-20, r=0.4), 0.1)), 0.9)
write('win', seq([hz('C', 5), hz('E', 5), hz('G', 5), hz('C', 6), hz('G', 5), hz('C', 6), hz('E', 6), hz('G', 6)],
                 'tri', 0.45, 0.16, 0.5, decay=1.5), 0.85)
write('lose', seq([hz('A', 4), hz('F', 4), hz('D', 4), hz('A', 3)], 'saw', 0.3, 0.28, 0.5, decay=2), 0.7)
write('death', mix(tone(400, 0.9, 'saw', 0.4, sweep=-350, r=0.3), lowpass(noise(0.8, 0.4, 3), 0.2)), 0.8)

# ------------------------------------------------------------------ MUSIK
def fade_edges(x, ms=40):
    n = int(SR * ms / 1000)
    for i in range(n):
        k = i / n
        x[i] *= k
        x[-1 - i] *= k
    return x


def menu_theme():
    bpm = 78
    beat = 60.0 / bpm
    chords = [('A', 3, 'C', 'E'), ('F', 3, 'A', 'C'), ('C', 3, 'E', 'G'), ('G', 3, 'B', 'D')]
    tracks, offs = [], []
    t = 0.0
    for rep in range(2):
        for root, o, third, fifth in chords:
            r = hz(root, o)
            tracks.append(tone(r, beat * 4, 'tri', 0.28, a=0.1, r=0.3))
            offs.append(t)
            tracks.append(tone(r * 2, beat * 4, 'sine', 0.12, a=0.3, r=0.5))
            offs.append(t)
            arp = [r * 2, hz(third, 4), hz(fifth, 4), hz(third, 5)]
            for i in range(8):
                f = arp[[0, 1, 2, 3, 2, 1, 2, 1][i]]
                tracks.append(tone(f, beat * 0.8, 'tri', 0.2, a=0.004, r=0.1, decay=3))
                offs.append(t + i * beat / 2)
            t += beat * 4
    mel = [('E', 5), ('D', 5), ('C', 5), ('D', 5), ('E', 5), ('E', 5), ('E', 5)]
    t = 0.0
    seqs = [('E', 5, 2), ('D', 5, 1), ('C', 5, 1), ('A', 4, 4), ('C', 5, 2), ('A', 4, 1), ('C', 5, 1), ('E', 5, 4),
            ('G', 5, 2), ('E', 5, 1), ('C', 5, 1), ('E', 5, 4), ('D', 5, 2), ('B', 4, 1), ('D', 5, 1), ('G', 4, 4)]
    for n, o, d in seqs:
        tracks.append(tone(hz(n, o), beat * d * 0.95, 'sine', 0.25, a=0.02, r=0.2))
        offs.append(t)
        t += beat * d
    return fade_edges(mix(*tracks, offsets=offs))


def dungeon_theme():
    dur = 24.0
    n = int(dur * SR)
    out = [0.0] * n
    for i in range(n):
        t = i / SR
        wob = 1 + 0.01 * math.sin(2 * math.pi * 0.2 * t)
        out[i] = (math.sin(2 * math.pi * 55 * wob * t) * 0.35 + math.sin(2 * math.pi * 82.4 * t) * 0.18 +
                  math.sin(2 * math.pi * 110.3 * t) * 0.08) * (0.7 + 0.3 * math.sin(2 * math.pi * t / 6.0))
    rr = random.Random(5)
    scale = ['A', 'C', 'D', 'E', 'G']
    tr, of = [out], [0]
    t = 1.0
    while t < dur - 3:
        n_ = rr.choice(scale)
        o = rr.choice([4, 5])
        tr.append(tone(hz(n_, o), 2.5, 'sine', 0.16, a=0.01, r=0.5, decay=1.8))
        of.append(t)
        t += rr.uniform(1.4, 3.2)
    drips = [3.3, 9.1, 14.6, 20.2]
    for d in drips:
        tr.append(tone(1400, 0.2, 'sine', 0.12, decay=18, sweep=-400))
        of.append(d)
    return fade_edges(mix(*tr, offsets=of), 120)


def boss_theme():
    bpm = 148
    beat = 60.0 / bpm
    tracks, offs = [], []
    bass = ['A', 'A', 'F', 'G']
    t = 0.0
    for bar in range(8):
        root = bass[bar % 4]
        for i in range(8):
            tracks.append(tone(hz(root, 2), beat * 0.45, 'saw', 0.3, a=0.003, r=0.05))
            offs.append(t + i * beat / 2)
        t += beat * 4
    riff = [('A', 4, 1), ('C', 5, 1), ('E', 5, 2), ('D', 5, 1), ('C', 5, 1), ('A', 4, 2),
            ('F', 4, 1), ('A', 4, 1), ('C', 5, 2), ('B', 4, 1), ('D', 5, 1), ('G', 4, 2)]
    t = 0.0
    for rep in range(2):
        for n, o, d in riff:
            tracks.append(tone(hz(n, o), beat * d * 0.9, 'square', 0.14, a=0.004, r=0.04))
            offs.append(t)
            t += beat * d
    t = 0.0
    for bar in range(8):
        tracks.append(mix(noise(0.1, 0.5, 28), tone(70, 0.2, 'sine', 0.7, sweep=-30, decay=14)))
        offs.append(t)
        tracks.append(mix(noise(0.08, 0.35, 30)))
        offs.append(t + beat * 2)
        t += beat * 4
    return fade_edges(mix(*tracks, offsets=offs))


write('music_menu', menu_theme(), 0.7)
write('music_dungeon', dungeon_theme(), 0.75)
write('music_boss', boss_theme(), 0.7)
print('Audio selesai ->', ROOT)
