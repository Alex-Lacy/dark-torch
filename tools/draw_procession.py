"""The skin of the Procession, the centipede of Gevurah: dark shell with a worn orange edge, blood-red legs, pale human arms, and lamps.
A first draft by Opus, for Astra to go over. The boxes are those of client/fight/ProcessionModel.java."""
import math
import random
from pathlib import Path

from PIL import Image

DEST = Path('src/main/resources/assets/darktorch/textures/entity/gevurah')
W, H = 128, 256
skin, glow = Image.new('RGBA', (W, H)), Image.new('RGBA', (W, H))
r = random.Random(41)


def hexes(s):
    return [tuple(bytes.fromhex(c)) for c in s.split()]


SHELL = hexes('120a0c 1b1013 26161a 332022 42292a 543533 6b4640')
EDGE = hexes('6a2f16 8c4319 b05c20 cf7a2c e89c48')
BELLY = hexes('140a0a 1f0f0e 2e1614 42201c 5a2d25')
LEG = hexes('2a0708 450c0c 65120f 8a1a14 ad271b cc3d28')
SKIN = hexes('6b4a3e 8f6752 b08268 cb9d80 dfb898 efd0b2')
BONE = hexes('7a6650 a08a6c c4ae8a dfcba6 f2e6c8')
IRON = hexes('141214 221e20 332d2e 4a4140 655955')
LIGHT = hexes('ff9a20 ffb838 ffd35c ffe996 fff8d8')


def noise(seed, scale):
    at = {}
    q = random.Random(seed)

    def p(i, j):
        if (i, j) not in at:
            at[i, j] = random.Random(f'{seed}/{i}/{j}').random()
        return at[i, j]

    def f(x, y):
        x, y = x / scale, y / scale
        i, j = math.floor(x), math.floor(y)
        a, b = x - i, y - j
        a, b = a * a * (3 - 2 * a), b * b * (3 - 2 * b)
        return (p(i, j) * (1 - a) + p(i + 1, j) * a) * (1 - b) + (p(i, j + 1) * (1 - a) + p(i + 1, j + 1) * a) * b
    return f


def faces(u, v, w, h, d):
    """Where each side of a box is: its corner, its size, and which way its rows run."""
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h),
            'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}


def put(im, x, y, ramp, t):
    im.putpixel((int(x), int(y)), (*ramp[max(0, min(len(ramp) - 1, round(t)))], 255))


def box(u, v, w, h, d, ramp, paint):
    for name, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
        for y in range(fh):
            for x in range(fw):
                got = paint(name, x, y, fw, fh)
                put(skin, x0 + x, y0 + y, *(got if isinstance(got, tuple) else (ramp, got)))


# --- The shell -------------------------------------------------------------------------------------------------------
big, fine = noise(3, 9), noise(4, 2.6)


def shell(back_low, outer=None):
    """Long growth lines along it, scuffs, a pit here and there, and an edge worn down to orange where it rubs on the next."""
    def paint(name, x, y, w, h):
        t = 1.3 + 2.6 * big(x + 40 * (name == 'top'), y * 1.7) + 1.1 * (fine(x, y) - 0.5)
        if name in ('top', 'bottom'):
            # z runs up the sheet on top: the back edge is at one end.
            back = y if back_low else h - 1 - y
            if back < 2:
                return EDGE, 2.6 - back * 1.3 + 1.6 * (fine(x * 2, 7) - 0.4)
            if back == 2:
                return 0.4
            if outer is not None:
                out = x if outer < 0 else w - 1 - x
                if out < 2:
                    return EDGE, 2.2 - out * 1.2 + 1.6 * (fine(3, y * 1.5) - 0.4)
                if out == 2:
                    return 0.7
            if (x * 3 + y) % 37 == 0 and fine(x, y) > 0.5:
                t -= 1.6
            if name == 'top':
                ridge = min(abs(x - w * 0.3), abs(x - w * 0.7))
                t += 0.9 if ridge < 0.8 and outer is None else -0.5 if ridge < 1.8 and outer is None else 0
            return t
        if name == 'back':
            return EDGE, 2.4 + 1.3 * (fine(x, y) - 0.5) - (y > h * 0.6)
        return t - 0.3 - 1.2 * y / max(1, h)
    return paint


box(0, 46, 24, 5, 36, SHELL, shell(False))
box(0, 87, 15, 4, 36, SHELL, shell(False, 1))
box(0, 171, 30, 12, 30, SHELL, shell(False))
box(0, 213, 22, 9, 12, SHELL, lambda n, x, y, w, h: (EDGE, 1.6 + fine(x, y)) if n == 'front' and y > h - 3 or n == 'top' and y > h - 2 else 2 + 2.6 * big(x, y) + fine(x, y) * 1.2 - (n == 'bottom') * 2)
box(100, 234, 5, 3, 7, EDGE, lambda n, x, y, w, h: 1 + 2.4 * fine(x, y))


# --- Underneath ------------------------------------------------------------------------------------------------------
def belly(name, x, y, w, h):
    t = 1.1 + 1.9 * big(x * 1.3, y) + fine(x, y) * 0.9
    if name == 'bottom':
        # Soft, in folds across, and lighter down the middle: this is the side to strike.
        t += 1.3 * math.exp(-((x - w / 2) / 6) ** 2) - (y % 8 == 0) * 1.7 + (y % 8 == 1) * 0.6
    elif name in ('left', 'right'):
        t -= (x % 8 == 0) * 1.2
        t += 0.7 * (y > h * 0.5)
    return t


box(0, 0, 26, 14, 32, BELLY, belly)


# --- Legs, arms, jaws, feelers ---------------------------------------------------------------------------------------
def leg(dark):
    def paint(name, x, y, w, h):
        along = x / max(1, w - 1) if name not in ('left', 'right') else 0.5
        t = 3.1 - dark * along + 1.3 * (fine(x, y) - 0.5) + {'top': 1, 'bottom': -1.4}.get(name, 0) - (y == h - 1) * 0.6
        if name not in ('left', 'right') and (x < 1 or x >= w - 1):
            t -= 1.5
        return t
    return paint


box(0, 127, 16, 5, 5, LEG, leg(0.3))
box(42, 127, 20, 4, 4, LEG, leg(1.2))
box(90, 127, 8, 3, 3, LEG, leg(3.4))


def flesh(name, x, y, w, h):
    t = 3.3 + 1.2 * (big(x * 1.4 + 9, y * 2) - 0.5) + 0.7 * (fine(x, y) - 0.5) + {'top': 0.8, 'bottom': -1.3}.get(name, 0) - (name != 'top' and y == h - 1) * 0.6
    # A tendon and a vein along it.
    if name == 'top' and w > 10 and y == h // 2:
        t += 0.6
    if name == 'front' and w > 10 and y == 1 + (x // 5) % 2:
        t -= 0.9
    return t


box(0, 139, 14, 6, 6, SKIN, flesh)
box(40, 139, 14, 5, 5, SKIN, flesh)
box(78, 139, 6, 3, 7, SKIN, lambda n, x, y, w, h: flesh(n, x, y, w, h) - (n == 'top' and y % 2 == 0 and x > 3) * 1.1)
box(104, 139, 4, 2, 2, SKIN, lambda n, x, y, w, h: 4.4 if n == 'top' and x == 3 else 3.2 - (n == 'bottom') + fine(x, y) * 0.6 - (x == 0) * 1.2)
box(68, 213, 5, 5, 14, BONE, lambda n, x, y, w, h: 1.2 + 2 * big(x * 2, y) + {'top': 0.8, 'bottom': -1}.get(n, 0))
box(0, 234, 4, 4, 12, BONE, lambda n, x, y, w, h: 2.4 + 1.6 * big(x * 2, y * 2) + {'top': 0.8, 'bottom': -1}.get(n, 0))
box(32, 230, 3, 3, 20, LEG, lambda n, x, y, w, h: 2.6 + (1.3 if (y if n in ('top', 'bottom') else x) % 4 < 2 else -0.6) + {'top': 0.8, 'bottom': -0.8}.get(n, 0))


# --- The lamps and its eyes ------------------------------------------------------------------------------------------
def cage(name, x, y, w, h):
    """An iron cage with four panes: open between the bars, so that what burns in it is seen."""
    if name in ('top', 'bottom'):
        return 1.4 + fine(x, y)
    if x in (0, w - 1) or y in (0, h - 1):
        return 2.4 + fine(x, y) - (y == h - 1)
    return None


for name, (x0, y0, fw, fh) in faces(0, 153, 8, 10, 8).items():
    for y in range(fh):
        for x in range(fw):
            t = cage(name, x, y, fw, fh)
            if t is not None:
                put(skin, x0 + x, y0 + y, IRON, t)
            else:
                # The glass holds the light.
                c = LIGHT[max(0, min(4, round(2.6 - math.hypot(x - 3.5, (y - 5.5) * 0.8) * 0.75 + fine(x, y) * 0.6)))]
                skin.putpixel((x0 + x, y0 + y), (*c, 255))
                glow.putpixel((x0 + x, y0 + y), (*c, 255))
box(52, 153, 10, 2, 10, IRON, lambda n, x, y, w, h: 2.2 + 1.3 * fine(x, y) + (n == 'top') * 0.8 - (n == 'bottom'))
for x in range(6):
    for y in range(4):
        if x in (0, 5) or y == 0:
            for side in range(2):
                put(skin, 92 + x + 6 * side, 153 + y, IRON, 3)
for im in (skin, glow):
    for name, (x0, y0, fw, fh) in faces(32, 153, 5, 7, 5).items():
        for y in range(fh):
            for x in range(fw):
                put(im, x0 + x, y0 + y, LIGHT, 4)
    for name, (x0, y0, fw, fh) in faces(84, 234, 5, 5, 2).items():
        for y in range(fh):
            for x in range(fw):
                put(im, x0 + x, y0 + y, LIGHT, 3.4 - math.hypot(x - 2, y - 2) if name == 'front' else 0.4)

DEST.mkdir(parents=True, exist_ok=True)
skin.save(DEST / 'procession.png')
glow.save(DEST / 'procession_glow.png')
