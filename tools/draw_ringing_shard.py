"""
Draws one of the shards round the Watcher's Court: a piece of a great halo hung as a gong in a frame of its stone, dark with
age but for the place where all who came have struck it, which is rubbed bright. Run from the repository: python3 tools/draw_ringing_shard.py
Its boxes are in client/RingingShardModel.java; the table here is the same, with y up from the ground.
"""
import math
import random
from PIL import Image

OUT = 'src/main/resources/assets/darktorch/textures/entity/keter/ringing_shard'
STONE = [(118, 104, 74), (156, 139, 101), (189, 172, 131), (212, 197, 158), (228, 216, 181), (241, 232, 204)]
GOLD = [(112, 74, 22), (163, 114, 36), (209, 158, 56), (240, 201, 98), (255, 236, 164)]
# The hanging piece is old bell metal, dark so that it stands out from the court, which is all pale stone and pale sky.
BELL = [(38, 28, 17), (55, 41, 23), (73, 54, 29), (91, 68, 35), (112, 85, 43), (142, 110, 55)]
GREEN = [(52, 78, 66), (72, 104, 86)]
BRIGHT = [(233, 178, 72), (255, 222, 130), (255, 246, 206)]
HUNG = ('cap', 'high', 'low', 'edge', 'tip')
# name: where it is on the sheet, its corner nearest west, ground and north, and its size
BOXES = {
    'foot': ((0, 0), (-12, 0, -6), (24, 3, 12)), 'step': ((0, 16), (-9, 3, -4), (18, 3, 8)), 'beam': ((54, 16), (-9, 54, -1.5), (18, 3, 3)),
    'post_left': ((0, 28), (9, 3, -2), (3, 55, 4)), 'post_right': ((16, 28), (-12, 3, -2), (3, 55, 4)),
    'horn_left': ((32, 28), (-1.5, 0, -2), (3, 16, 4)), 'horn_right': ((48, 28), (-1.5, 0, -2), (3, 7, 4)), 'point_left': ((64, 28), (-1, 0, -1.5), (2, 9, 3)), 'splinter': ((76, 28), (-1.5, 7, -2), (1, 4, 3)),
    'cord': ((90, 28), (-3, 48, -0.5), (1, 7, 1)), 'cap': ((74, 0), (-5, 44, -2.5), (10, 4, 5)),
    'high': ((32, 50), (-5, 30, -2), (12, 14, 4)), 'low': ((66, 50), (-6, 16, -2), (12, 14, 4)), 'edge': ((32, 70), (-7, 10, -2), (10, 6, 4)), 'tip': ((62, 70), (-7, 7, -1.5), (6, 3, 3)),
}


def faces(name):
    (u, v), _, (w, h, d) = BOXES[name]
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}


def draw():
    im, glow = Image.new('RGBA', (128, 128)), Image.new('RGBA', (128, 128))
    r = random.Random(41)

    def put(x, y, c, lit=None):
        im.putpixel((x, y), (*c, 255))
        glow.putpixel((x, y), (*c, lit) if lit else (0, 0, 0, 0))

    for name in BOXES:
        gold = name in ('cord',)
        for side, (x0, y0, w, h) in faces(name).items():
            tone = {'top': 4, 'bottom': 1, 'right': 2, 'left': 2, 'front': 3, 'back': 3}[side]
            for y in range(h):
                x, run, t = 0, 0, tone
                for x in range(w):
                    # Halo Stone's own grain: short level runs, close in tone.
                    if run == 0: run, t = r.choice((2, 3, 4)), tone + r.choices((-1, 0, 1), (3, 9, 2))[0]
                    run -= 1
                    edge = side in ('front', 'back') and (x == 0 or y == 0) and w > 2
                    under = side in ('front', 'back') and (x == w - 1 or y == h - 1) and w > 2
                    put(x0 + x, y0 + y, (GOLD if gold else BELL if name in HUNG else STONE)[max(0, min(4 if gold else 5, (2 + (y + x) % 2) if gold else t + edge - under))], 150 if gold else None)

    def line(name, side, points, t=2, lit=255):
        x0, y0, w, h = faces(name)[side]
        for x, y in points:
            if 0 <= x < w and 0 <= y < h: put(x0 + x, y0 + y, GOLD[t + (x + y) % 2], lit)

    # One thin line of gold, that ran round the whole halo once: up the frame, and down the piece that hangs in it.
    for n in ('post_left', 'post_right', 'horn_left', 'horn_right'):
        h = BOXES[n][2][1]
        for s in ('front', 'back'): line(n, s, [(1, y) for y in range(h) if not (n == 'post_right' and 21 < y < 25)])
        for s in ('left', 'right'):
            if n.startswith('post'): line(n, s, [(x, y) for x in range(4) for y in (4, 48)], 1, 170)
    for n in ('point_left',):
        for s in ('front', 'back'): line(n, s, [(0 if n.endswith('left') else 1, y) for y in range(1, 9)])
    for s in ('front', 'back', 'left', 'right'): line('cap', s, [(x, y) for x in range(10) for y in (1,)], 2); line('cap', s, [(x, 2) for x in range(0, 10, 3)], 1)
    for s in ('front', 'back'):
        line('beam', s, [(x, 1) for x in range(18) if x % 6], 1, 170)
        line('foot', s, [(x, 1) for x in range(22) if x % 7 != 3], 1, 170)
        # On the back the sheet runs the other way, and the line keeps to the same edge.
        bow = lambda y: 4 - round(3 * (y / 33) ** 1.6)
        for name, down in (('high', 0), ('low', 14), ('edge', 28)):
            _, (bx, _, _), (w, h, _) = BOXES[name]
            pts = [(bow(y + down) + round(-7 - bx) + 1, y) for y in range(h)]
            line(name, s, [(w - 1 - x, y) if s == 'back' else (x, y) for x, y in pts])
    # Green in the hollows, and run down from them.
    for name in ('high', 'low', 'edge'):
        for s in ('front', 'back', 'left', 'right'):
            x0, y0, w, h = faces(name)[s]
            for _ in range(w * h // 40 + 1):
                x, y = r.randrange(w), r.randrange(h - 2)
                for k in range(r.choice((2, 3, 4))):
                    if y + k < h and glow.getpixel((x0 + x, y0 + y + k))[3] == 0: put(x0 + x, y0 + y + k, GREEN[k == 0])
    # Where they've struck it: worn smooth, with cracks out from it, and the grain gone.
    for s in ('front', 'back'):
        x0, y0, w, h = faces('low')[s]
        for y in range(h):
            for x in range(w):
                q = math.hypot((x - 6 if s == 'front' else x - 5) / 4.3, (y - 7) / 4.9) + r.uniform(-0.07, 0.07)
                if q < 1: put(x0 + x, y0 + y, BELL[5] if q > 0.84 else BRIGHT[0 if q > 0.62 else 2 if q < 0.3 else 1], None if q > 0.84 else 190)
        for a, n in ((0.5, 4), (2.3, 3), (3.6, 4), (5.1, 4)):
            for k in range(n):
                x, y = round(5.5 + math.cos(a + k * 0.08) * (4.6 + k)), round(7 + math.sin(a + k * 0.08) * (5 + k))
                if 0 <= x < w and 0 <= y < h: put(x0 + x, y0 + y, BELL[0])
    return im, glow


if __name__ == '__main__':
    im, glow = draw()
    im.save(OUT + '.png')
    glow.save(OUT + '_glow.png')
