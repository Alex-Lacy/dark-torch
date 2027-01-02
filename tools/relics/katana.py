"""Katana. Import for worn.py, or run from the repo root to redraw the hand models and icon."""
import json
import math
from pathlib import Path

from PIL import Image


# Distance from the guard, in player pixels. Positive offset is towards the spine.
def curve(d):
    return .0068 * d * d


def chord(a, b):
    dx = curve(b) - curve(a)
    return ((curve(a) + curve(b)) / 2, (a + b) / 2,
            math.hypot(dx, b - a), -math.degrees(math.atan2(dx, b - a)))


INK = dict(k='161619', n='25252b', l='414650', b='77604a', g='bb8851', G='ebc582',
           s='657687', m='a2b5c1', h='d5e2de', w='fff8df', p='ebd7af',
           r='591b23', R='892532', t='bf4640')
ICON = [
    '..............kk',
    '.............kwk',
    '............kwhk',
    '...........kwmsk',
    '..........khmsk.',
    '.........kwmsk..',
    '........khmsk...',
    '.......kwmsk....',
    '...kk.kwhsk.....',
    '...kGkgmsk......',
    '...klGgbk.......',
    '..ktRRklk.......',
    '.ktRprknk.......',
    'kRprrr.kk.......',
    'kGrrk...........',
    'kbkk............',
]


def paint(root):
    pic = Image.new('RGBA', (16, 16))
    for y, row in enumerate(ICON):
        assert len(row) == 16
        for x, key in enumerate(row):
            if key != '.':
                pic.putpixel((x, y), (*bytes.fromhex(INK[key]), 255))
    pic.save(root / 'textures/item/relic/katana.png')


def swatch(key):
    for y, row in enumerate(ICON):
        if key in row:
            x = row.index(key)
            return [x, y, x + 1, y + 1]
    raise ValueError(key)


def held(state):
    boxes = []
    closed = bool(state)
    lift = 1.35 if state == '_loosened' else 0

    def box(x, d, z, w, length, depth, colour, angle=0, flat=None, edge=None):
        centre = (x + 8, d + 1.5, z + 8)
        half = (w / 2, length / 2, depth / 2)
        faces = {}
        for side in ('north', 'south', 'east', 'west', 'up', 'down'):
            uv = swatch(edge if edge and side == 'west' else colour)
            if flat and side in ('north', 'south'):
                u, v, r, b = flat
                uv = [u, v, r, b] if side == 'south' else [r, v, u, b]
            faces[side] = {'uv': [round(t, 4) for t in uv], 'texture': '#all'}
        boxes.append({'from': [round(a - b, 4) for a, b in zip(centre, half)],
                      'to': [round(a + b, 4) for a, b in zip(centre, half)],
                      'rotation': {'origin': [round(t, 4) for t in centre],
                                   'x': 0, 'y': 0, 'z': round(angle, 4)}, 'faces': faces})

    # Six turns of silk, each framing a pale window.
    for i in range(6):
        box(0, -1.15 - i - lift, 0, 1.26, 1, 1, 'r', flat=(3, 11, 6, 14), edge='R')
    box(0, -6.91 - lift, 0, 1.4, .54, 1.14, 'b', flat=(4, 10, 6, 11))
    box(0, -.44 - lift, 0, 1.48, .46, 1.18, 'g', edge='G')
    # Stepped iron disc with a single rectangular piercing on the spine side.
    box(-.36, -lift, 0, 2.1, .46, 3.04, 'n', edge='l')
    box(-1.55, -lift, 0, .5, .36, 1.8, 'l')
    for sign in (-1, 1):
        box(.98, -lift, sign * .94, .74, .4, 1.02, 'n')
        box(-.05, -lift, sign * 1.63, 1.76, .34, .33, 'l')
    box(1.54, -lift, 0, .44, .32, 1.86, 'b')
    box(0, .49 - lift, 0, 1.36, .56, .69, 'g', edge='G')
    if not closed or lift:
        # Slide the boundary between adjacent ivory and blue-grey texels across
        # the blade. The back stays dark and the cutting edge stays continuous.
        for i in range(17 if not closed else 1):
            x, d, length, angle = chord(.75 + i, 1.75 + i)
            u = (0, .35, .58, .3, .08, .46, .6)[i % 7]
            col, row = (10, 5) if i % 6 != 4 else (9, 6)
            box(x, d - lift, 0, 1.18 - .019 * i, length + .028, .39 - .009 * i,
                's', angle, (col + u, row, col + 2.36, row + 1), 'w')
        if not closed:
            for i, (a, b, shift, width) in enumerate(((17.75, 18.5, .06, .74),
                                                     (18.5, 19, .16, .52), (19, 19.45, .29, .26))):
                x, d, length, angle = chord(a, b)
                box(x + shift, d, 0, width, length + .07, .23 - .04 * i,
                    'h', angle, (10, 5, 11.85, 6), 'w')
    if closed:
        for i in range(5):
            x, d, length, angle = chord(.25 + 4 * i, 4.25 + 4 * i)
            box(x, d, 0, 1.62 - .04 * i, length + .08, 1.06 - .04 * i, 'k', angle,
                (7.65, 11, 9, 12), 'n')
        box(0, .48, 0, 1.84, .54, 1.29, 'b', edge='g')
        box(curve(20), 20, 0, 1.6, .78, 1.12, 'n', -15, edge='b')
        for i in range(4):
            d = 4.8 + .46 * i
            box(curve(d), d, 0, 1.94, .45, 1.38, 'r' if i % 2 else 'R', -4, edge='t')
        box(.2, 5.6, .79, 1, 1.12, .56, 'R', 32, edge='t')
        for i in range(2):
            box(.42 + i * .5, 7.4 - .35 * i, .66, .35, 3.6 - .7 * i, .32, 'r' if i else 'R', -7 - i * 9)
    assert len(boxes) <= 40
    display = {}
    for view, yaw, turn, at, scale in (
            ('thirdperson', -90, 160 if closed else 10, (0, -5.55, 2.3) if closed else (0, 7.5, 1.62), 1),
            ('firstperson', -40 if closed else -66, -124 if closed else 24,
             (-2.4, 2.4, 1.4) if closed else (-2.4, 5.9, -1.9), .64)):
        for hand, sign in (('right', 1), ('left', -1)):
            display[view + '_' + hand + 'hand'] = dict(rotation=[0, sign * yaw, sign * turn],
                                                       translation=at, scale=[scale] * 3)
    return dict(parent='minecraft:item/handheld', gui_light='front',
                textures=dict.fromkeys(('all', 'particle'), 'darktorch:item/relic/katana'),
                elements=boxes, display=display)


def wear(empty):
    from sculpt import hexes, pick
    from worn import Worn

    sword = Worn('katana/empty' if empty else 'katana')
    black = hexes('101116 19191e 25252b 353943 505560')
    silk = hexes('35151b 591b23 892532 a63537 bf4640')
    brass = hexes('49392e 77604a a57748 bb8851 ebc582')

    def finish(ramp):
        return lambda s: pick(ramp, 2 + s.light + (.9 if s.y == 0 else -.6 if s.y == s.h - 1 else 0))

    def braid(s):
        if s.face in ('left', 'right') and s.y == 1 and s.x % 3 == 1:
            return tuple(bytes.fromhex(INK['p']))
        return pick(silk, 1 + (s.x + s.y) % 3 + s.light)

    lacquer, red, bronze = map(finish, (black, silk, brass))
    # A waist cord and a loop down to the binding on the scabbard.
    # Overlap the two ends so each corner can move out with the armour.
    for x in (-1, 1):
        for z in (-1, 1):
            sword.on('body', (x * 1.18, 10.6, z * 2.34),
                     (-6, 0, -.5, 12, 2, 1, red, {'grow': .24 if x == 1 else 0}),
                     over=(x, 0, z))
            sword.on('body', (x * 4.27, 10.6, z * .26),
                     (-.5, 0, -4, 1, 2, 8, red, {'grow': .12 * z}),
                     over=(x, 0, z))
    sword.on('body', (4.25, 11, 0), (-.7, -1, -1, 3, 8, 2, red), over=(1, .5, 0))
    # The local y/z plane is the plane of the curve. Edge up, point aft.
    tilt = -14
    t = math.radians(tilt)

    def hang(x, d, angle, *boxes, **motion):
        sword.on('body', (5.45, 12.55 + x * math.cos(t) - d * math.sin(t),
                          -5.35 + d * math.cos(t) + x * math.sin(t)), *boxes,
                 rot=(tilt + angle, 0, 0), over=(1, 1, 0), **motion)

    for i in range(5):
        x, d, length, angle = chord(.25 + 4 * i, 4.25 + 4 * i)
        hang(x, d, angle, (-1, -1.5, -4, 2, 3, 8, lacquer, {'grow': .15 if i % 2 else .28}))
    hang(curve(20), 20, -15, (-1.5, -2, -1, 3, 4, 2, bronze))
    def mouth(s):
        return black[0] if s.face == 'front' and s.x == 1 and s.y in (1, 2) else bronze(s)
    hang(0, .5, 0, (-1.5, -2, -.6, 3, 4, 1, mouth))
    hang(curve(5.5), 5.5, -4, (-1.5, -2, -2, 3, 4, 4, braid, {'grow': .22}),
         (1.2, -1, -1.5, 2, 3, 3, red))
    hang(curve(5.5), 5.5, 0, (2, 1, -1, 1, 7, 1, red), (1.6, 1, .3, 1, 5, 1, braid), sway=6)
    if not empty:
        def disc(s):
            if s.face not in ('front', 'back'):
                return lacquer(s) if 2 <= max(s.x, s.y) <= 4 else None
            if (s.x == 3 and s.y == 5) or min(s.x, 6 - s.x) + min(s.y, 6 - s.y) < 2:
                return None
            return lacquer(s)
        hang(0, 0, 0, (-3.5, -3.5, -.5, 7, 7, 1, disc),
             (-1, -1.5, -13.5, 2, 3, 13, braid), (-1.5, -2, -14.4, 3, 4, 1, bronze),
             (-1.5, -2, -1.6, 3, 4, 1, bronze))


if __name__ == '__main__':
    root = Path('src/main/resources/assets/darktorch')
    paint(root)
    for suffix in ('', '_sheathed', '_loosened'):
        path = root / f'models/item/katana{suffix}_held.json'
        path.write_text(json.dumps(held(suffix), indent=1) + '\n')
else:
    wear(False)
    wear(True)
