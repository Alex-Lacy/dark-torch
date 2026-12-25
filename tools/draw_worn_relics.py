"""Paints the relics worn on the body (client/relic/RelicLooks.java): the Sandal, the Thread, the Graeae's Eye, the
Mother's Tear, the Heart Scarab, the Talion, the Quality of Mercy, the Soot Jar, the Red Death's scars, the
Breastplate of Judgment (and the ephod it's worn on, an armour layer) and the Rings, each on its own sheet, in the colours of its item sprite.

Run from the repository root: python3 tools/draw_worn_relics.py
"""
import math
from pathlib import Path

from box_paint import Skin, digits

OUT = Path('src/main/resources/assets/darktorch/textures/entity/relic')
FACES = ('top', 'bottom', 'right', 'front', 'left', 'back')


def ramp(text):
    return [tuple(bytes.fromhex(c)) for c in text.split()]


BRONZE = ramp('462615 794218 b06a24 de9536 fac755')
RED = ramp('4d0f16 8f1c22 c92f2b ee5a43')
TEAL = ramp('0f2f45 116a86 1b97b0 4fcadb c9f8f7')
GOLD = ramp('5a3a12 a86f1f e0a93a ffe28c')
GREEN = ramp('12302e 1b5a45 2b8a5c 55bd80 b4ecc0')


def box(s, at, colours, by=(3, 0, 1, 2, 1, 1)):
    """A plain box, each side in its own shade, with a lit top edge."""
    for n, light in zip(FACES, by):
        x0, y0, w, h = s.face(at, n)
        for y in range(h):
            for x in range(w):
                s.put(x0 + x, y0 + y, colours[max(0, min(len(colours) - 1, light + (y == 0 and h > 1)))])


def sandal():
    s = Skin((64, 32), 5)
    # The shin, unrolled: outer side, front, inner side, back. A tie at the top, laces crossing down to the ankle, the ankle
    # band with its buckle, a strap down the instep and another over the toes.
    for i in range(32):
        shade = (0, 1, 0, -1)[i // 8]
        for y in range(10):
            crossing = min((i - 12 - y * 1.6) % 16, (12 - i - 1 - y * 1.6) % 16) < 1.6
            if y == 0 or crossing and y < 8:
                s.put(i, 8 + y, BRONZE[2 + shade + (y == 0 and i % 4 == 1)])
        for y in (8, 9):
            s.put(i, 8 + y, BRONZE[max(0, (3 if y == 8 else 1) + shade)])
        if 5 <= i < 19:
            s.put(i, 8 + 12, BRONZE[3 + (i in (9, 10))])
            s.put(i, 8 + 13, BRONZE[1])
    s.rows(10, 8, '.44. .24.', digits(BRONZE))
    s.rows(10, 15, '3443 4114 3443 .34. .23. .34.', {**digits(BRONZE), '1': (255, 122, 38)})
    sole = (32, 0, 5, 1, 6)
    box(s, sole, BRONZE, (2, 0, 3, 3, 3, 2))
    x0, y0, w, h = s.face(sole, 'top')
    for y in range(h):
        for x in range(w):
            s.put(x0 + x, y0 + y, BRONZE[1 if 0 < x < w - 1 and 0 < y < h - 1 else 3])
    # The crack the volcano left in it still has fire in it.
    x0, y0, w, h = s.face(sole, 'right')
    s.put(x0 + 3, y0, (255, 122, 38))
    s.put(x0 + 2, y0, (196, 58, 24))
    heel = (32, 8, 3, 3, 1)
    box(s, heel, BRONZE, (4, 0, 2, 2, 1, 2))
    x0, y0, w, h = s.face(heel, 'back')
    s.rows(x0, y0, '343 232 232', digits(BRONZE))
    s.save(OUT / 'empedocles_sandal.png')


def thread():
    s = Skin((64, 32), 6)
    for v, w in ((0, 8), (16, 6)):
        around = 2 * (w + 8)
        for turn, top in enumerate((0, 2.4, 5)):
            for i in range(around):
                # Each turn slips down as it goes round, and the strands of it catch the light in turn.
                y = int(top + (0.3 + 0.9 * turn) * abs(i - around / 2) / around * 2 + 0.5)
                if y < 8:
                    s.put(i, v + 8 + y, RED[(3, 2, 2, 1)[i % 4]])
    box(s, (34, 0, 1, 2, 2), RED, (3, 1, 2, 2, 2, 2))
    for u in (42, 43):
        s.rows(u, 1, '3 2 1 2 3 1', digits(RED))
    s.save(OUT / 'ariadnes_thread.png')


def eye():
    s = Skin((64, 32), 7)
    skin, white = ramp('4a3b3a 7c6560 a38a80'), ramp('9fb0a8 c9d4c8 eef2e4')
    colours = {'a': skin[0], 'b': skin[1], 'c': skin[2], 'g': white[0], 'w': white[1], 'W': white[2], 'r': (176, 92, 84)}
    s.rows(1, 1, '_abbba_ abgggba bwWWWwr abwwwba _accca_', colours)
    for n in ('top', 'bottom', 'right', 'left'):
        x0, y0, w, h = s.face((0, 0, 7, 5, 1), n)
        for y in range(h):
            for x in range(w):
                if n in ('right', 'left') and y in (0, 4) or n in ('top', 'bottom') and x in (0, 6):
                    continue
                s.put(x0 + x, y0 + y, skin[0])
    s.rows(1, 9, 'dmd mkl dmd', {'d': (58, 98, 98), 'm': (104, 152, 146), 'k': (12, 18, 20), 'l': (196, 230, 220)})
    s.rows(1, 15, '_abbba_ abcccba bcccccb aaaaaaa _abbba_', colours)
    s.save(OUT / 'graeaes_eye.png')


def necklace(s, cord):
    """A cord or chain hanging in a curve from either side of the neck, on the sheet of a sleeve round the shoulders."""
    neck = (0, 12, 16, 8, 8)
    for n in ('front', 'back'):
        x0, y0, w, h = s.face(neck, n)
        for y in range(5 if n == 'front' else 3):
            for x in range(w):
                low = (4.6 if n == 'front' else 2) * (1 - (abs(x - 7.5) / 5.5) ** 1.7)
                if abs(x - 7.5) <= 5.5 and abs(y - low) < 0.75:
                    s.put(x0 + x, y0 + y, cord[2 if (x + y) % 3 == 0 else 1])
    x0, y0, w, h = s.face(neck, 'top')
    for y in range(h):
        for x in (2, 13):
            s.put(x0 + x, y0 + y, cord[1 + (y % 3 == 0)])


def tear():
    s, glow = Skin((64, 32), 8), Skin((64, 32), 8)
    necklace(s, ramp('2e221e 5c4436 86684c'))
    box(s, (0, 0, 2, 1, 2), GOLD, (3, 0, 1, 3, 2, 1))
    box(s, (10, 0, 2, 1, 2), TEAL, (3, 1, 2, 3, 2, 1))
    bulb = (20, 0, 4, 4, 3)
    box(s, bulb, TEAL, (3, 0, 1, 2, 1, 1))
    x0, y0, _, _ = s.face(bulb, 'front')
    s.rows(x0, y0, '2332 3421 2321 1210', digits(TEAL))
    box(s, (36, 0, 2, 1, 2), TEAL, (2, 0, 1, 1, 1, 1))
    glow.rows(x0, y0, '.33. 3443 .33. ..3.', digits(TEAL))
    for n in ('right', 'left'):
        x1, y1, _, _ = s.face(bulb, n)
        glow.rows(x1, y1, '... .33 .3. ...', digits(TEAL))
    s.save(OUT / 'mothers_tear.png')
    glow.save(OUT / 'mothers_tear_glow.png')


def scarab():
    s = Skin((64, 32), 9)
    legs = '__2__2__ 2_1221_2 _11__11_ ________ 21____12 ________ _1____1_ 2_1__1_2 2______2'
    s.rows(0, 0, legs, digits(GOLD))
    s.rows(8, 0, legs, digits(GOLD))
    cases, ridge, collar, head = (18, 0, 5, 5, 1), (32, 0, 3, 4, 1), (18, 8, 4, 2, 1), (32, 8, 2, 1, 1)
    box(s, cases, GREEN, (3, 0, 1, 2, 1, 1))
    s.rows(*s.face(cases, 'front')[:2], '23g21 32g21 22g11 21g10 _1g0_', {**digits(GREEN), 'g': GOLD[1]})
    box(s, ridge, GREEN, (4, 1, 2, 3, 1, 1))
    s.rows(*s.face(ridge, 'front')[:2], '4g2 3g2 3g1 2g1', {**digits(GREEN), 'g': GOLD[2]})
    box(s, collar, GREEN, (4, 1, 2, 3, 1, 1))
    s.rows(*s.face(collar, 'front')[:2], '3432 gGgg', {**digits(GREEN), 'g': GOLD[2], 'G': GOLD[3]})
    box(s, head, GOLD, (3, 1, 2, 2, 1, 1))
    s.save(OUT / 'heart_scarab.png')


def talion():
    s = Skin((64, 32), 10)
    glass = ramp('2a0a10 6e101c a81c28 d8343a ff7a66 ffe3d4')
    s.rows(0, 0, '_22_ 2__2 2__2 _12_ 0110', dict(zip('012', ramp('3a281e 4a3326 7a5a40'))))
    s.rows(4, 0, '_22_ 2__2 2__2 _12_ 0110', dict(zip('012', ramp('3a281e 4a3326 7a5a40'))))
    box(s, (10, 0, 5, 5, 3), glass, (3, 0, 1, 2, 1, 1))
    s.rows(*s.face((10, 0, 5, 5, 3), 'front')[:2], 'g333g 35k32 3GkG2 2gkg1 g211g', {**digits(glass), 'g': GOLD[2], 'G': GOLD[3], 'k': (18, 6, 8)})
    box(s, (28, 0, 3, 1, 2), GOLD, (3, 1, 2, 3, 1, 1))
    s.save(OUT / 'talion.png')


def mercy():
    s, glow = Skin((64, 32), 11), Skin((64, 32), 11)
    silver, rain = ramp('5f6b96 94a2cc c9d4f0 ffffff'), ramp('2a6f9c 6cc0e6 d2f4ff')
    necklace(s, ramp('5f6b96 a9b2cc e4e9f6'))
    box(s, (0, 0, 7, 2, 2), silver, (3, 0, 1, 2, 1, 1))
    s.rows(*s.face((0, 0, 7, 2, 2), 'front')[:2], '2332221 1121110', digits(silver))
    box(s, (20, 0, 4, 1, 2), silver, (3, 1, 2, 3, 2, 1))
    for u in (34, 40, 46):
        box(s, (u, 0, 1, 2, 1), rain, (2, 0, 1, 1, 1, 0))
        box(glow, (u, 0, 1, 2, 1), rain, (2, 1, 1, 1, 1, 1))
    s.save(OUT / 'quality_of_mercy.png')
    glow.save(OUT / 'quality_of_mercy_glow.png')


def rings():
    """A band seen on one finger's side of the hand, and its stone, each in the metal of its planet."""
    for name, metal, stone in (('ring_of_the_sun', '6b3f04 e39d12 ffd84a', 'ffe978 fff8d0'), ('ring_of_the_moon', '4c5784 a8b6e2 e6ecff', 'd3ddff ffffff'),
                               ('ring_of_mars', '432b28 8b6257 c69a86', 'a8776a e0b8a4'), ('ring_of_mercury', '17434b 3f9aa4 9be8e4', '6fd0d0 d8fffa'),
                               ('ring_of_jupiter', '4a5147 98a390 dbe5cf', 'c3cfb8 f6ffe9'), ('ring_of_venus', '6d2a1b c5603a f3a07a', 'e07c52 ffc4a4'),
                               ('ring_of_saturn', '1b2438 47557a 8593b8', '5b6c96 a9b8de'), ('ring_of_polycrates', '8a5a14 d39a2c f7cd5c', '1f7a5e 8fe0c0'), ('the_week', '7a4a10 e0a030 ffdc70', 'ffe08a ffffff')):
        s = Skin((64, 32), 12)
        band, gem = ramp(metal), ramp(stone)
        week = name == 'the_week'
        for i in range(32) if week else range(5, 12):
            s.put(i, 8, band[2 if i % 3 == 0 else 1])
            s.put(i, 9, band[0] if not week else band[1 if i % 4 else 0])
            if week and i % 3 == 1:
                s.put(i, 8, [(232, 60, 60), (88, 206, 190), (96, 150, 240), (240, 240, 250), (250, 170, 60), (240, 130, 160), (150, 160, 190)][i // 3 % 7])
        box(s, (0, 12, 2, 2, 1), [band[0], gem[0], gem[0], gem[1]], (3, 0, 1, 2, 1, 1))
        s.save(OUT / f'{name}.png')


def thunder():
    """A band two fingers wide round the wrist, three studs on its outer side; the light in each stud on a sheet of its own."""
    s = Skin((64, 32), 13)
    copper = ramp('2e1410 6b3020 a4532e d67f46 f6b27a')
    for i in range(32):
        for y, k in enumerate((4, 3, 2, 1)):
            s.put(i, 8 + y, copper[max(0, k - (i % 8 == 7))])
    for n in range(3):
        box(s, (34 + n * 8, 0, 1, 2, 2), ramp('16202e 22304a 3b4f6e'), (2, 0, 1, 1, 1, 1))
        glow = Skin((64, 32), 13)
        for k in range(n + 1):
            box(glow, (34 + k * 8, 0, 1, 2, 2), ramp('58c4ff a8e8ff f2fdff'), (2, 0, 1, 1, 1, 1))
        glow.save(OUT / f'thunder_band_glow_{n + 1}.png')
    s.save(OUT / 'thunder_band.png')


def jar():
    """The Soot Jar on its strap: a clay belly, black from the shoulder up, soot run down it here and there."""
    s = Skin((64, 32), 14)
    clay, soot, strap = ramp('5e2a18 8a4426 b0623a d68c5e'), ramp('0d0b0e 1c191f 302b34 4a434e'), ramp('2a1a12 46301f 65483b')
    belly, neck, cork = (0, 0, 7, 7, 6), (28, 0, 4, 1, 4), (46, 0, 3, 2, 3)
    box(s, belly, clay, (2, 0, 1, 2, 1, 0))
    for n in ('right', 'front', 'left', 'back', 'top'):
        x0, y0, w, h = s.face(belly, n)
        for x in range(w):
            for y in range(h if n == 'top' else (3, 4, 3, 3, 5, 4, 3)[(x * 3 + w) % 7]):
                s.put(x0 + x, y0 + y, soot[2 if n == 'front' and x in (1, 2) else 1 if (x + y) % 3 else 0])
    box(s, neck, soot, (2, 0, 1, 2, 1, 0))
    box(s, cork, ramp('5c4228 7a5a38 a07a4a b88f5c'), (3, 0, 1, 2, 1, 1))
    # The mote of soot, and the strap round the waist with its buckle.
    box(s, (60, 0, 1, 1, 1), soot, (1, 0, 0, 1, 0, 0))
    waist = (0, 14, 16, 2, 8)
    box(s, waist, strap, (0, 0, 0, 1, 0, 0))
    x0, y0, w, h = s.face(waist, 'front')
    for y in range(2):
        s.put(x0 + 9, y0 + y, GOLD[2 - y]), s.put(x0 + 10, y0 + y, GOLD[1])
    s.save(OUT / 'soot_jar.png')


# The face from the front in half-size texels: a cut through each brow, what ran down from the eyes, and a tear at each temple that
# goes on round the side. The eyes, in rows 8 and 9, stay clear. 1 is dry blood, 2 is red and 3 is wet.
FACE = """
................
................
...2............
...32.......1...
....31.....23...
....23.....3....
.....31...131...
......2....2....
1..............1
21............12
.32.........23..
..31.2....2.13..
..23.1....3..3..
...3......2..32.
...2......1..13.
..............2.
""".split()
TEMPLE = '...... .....1 ...132 ..2321 ..1...'.split()


def scars():
    """The Red Death, once it's in the face."""
    red = {'1': (92, 10, 20), '2': (170, 18, 30), '3': (236, 38, 42)}
    marks, glow = Skin((64, 32), 26), Skin((64, 32), 26)
    cells = {(16 + x, y): c for y, row in enumerate(FACE) for x, c in enumerate(row)}
    for y, row in enumerate(TEMPLE):
        for x, c in enumerate(row):
            cells[10 + x, 5 + y] = c
            cells[37 - x, 5 + y] = c
    for (x, y), c in cells.items():
        if c == '.':
            continue
        marks.put(x, 16 + y, red[c])
        if c != '1':
            glow.put(x, 16 + y, (255, 60, 48) if c == '3' else (170, 16, 24))
    marks.save(OUT / 'red_death.png'), glow.save(OUT / 'red_death_glow.png')


# The Breastplate's own colours: deeper than the other relics', since it is mostly cloth.
PLATE = ramp('2e1610 5e3016 9a5c1c d0902e f2c45a fff2b4')
BLUE = ramp('0c1230 152052 20307a 3048a4 5472c8')
SCARLET = ramp('3c0a14 6e1220 a8202c d8443c')
PURPLE = ramp('24103a 42205e 643488 8a54b0')
# In the order of Exodus 28: ruby, topaz, emerald, turquoise, sapphire, diamond, amber, agate, amethyst, aquamarine, onyx, jasper.
STONES = ramp('d42a30 f2bc34 26b060 1f8c8c 2f5ae0 e4f0ff f07c28 c08c78 9c4cd8 58d8d0 4a4668 78b83c')


def at(colours, k):
    return colours[max(0, min(len(colours) - 1, round(k)))]


def paint(s, box, colour, sides=('top', 'bottom', 'right', 'front', 'left', 'back')):
    for n in sides:
        x0, y0, w, h = s.face(box, n)
        for y in range(h):
            for x in range(w):
                c = colour(n, x, y, w, h)
                if c:
                    s.put(x0 + x, y0 + y, c)


SHADE = {'top': 1, 'bottom': -1.6, 'right': -0.8, 'front': 0, 'left': -0.8, 'back': -0.6}


def gold(n, x, y, w, h, base=3):
    """Polished: lit along the top and the left, dark along the bottom, with a streak of light across."""
    k = base + SHADE[n] + (y == 0) - (y == h - 1) * 1.2 + (x == 0) * 0.5 - (x == w - 1) * 0.8
    return at(PLATE, k + ((x + y) % 9 == 3) * 0.6)


FRAME, ONYX = (0, 0, 15, 15, 1), (102, 30, 4, 2, 4)
CHAIN, SASH, SASH2, BROOCH = (72, 16, 2, 6, 1), (82, 16, 4, 12, 1), (94, 16, 4, 9, 1), (102, 38, 6, 1, 6)


def onyx(s):
    paint(s, ONYX, lambda n, x, y, w, h: ((150, 146, 190) if (x, y) == (1, 1) and n == 'top' else (74, 70, 104) if n == 'top' and x + y < 4 else (22, 20, 36) if y == h - 1 else (44, 41, 66)))


def settings(s, ground):
    """The frame for the stones: a raised rim, and a claw of gold round each of the twelve."""
    def front(n, x, y, w, h):
        if n != 'front':
            return gold(n, x, y, w, h)
        if x in (0, w - 1) or y in (0, h - 1):
            return at(PLATE, 5 if x == 0 and y == 0 or (x + y) % 5 == 0 and (x == 0 or y == 0) else 4 if x == 0 or y == 0 else 2)
        # Stones sit at x 2..4, 6..8, 10..12 and y 2..3, 5..6, 8..9, 11..12.
        column, row = (x - 1) % 4 == 0, (y - 1) % 3 == 0
        if column and row:
            return at(PLATE, 4.6)
        return ground(x, y, column, row)
    paint(s, FRAME, front)


def weave(x, y):
    """The four colours of the ephod: blue, purple, scarlet and gold thread, in a small diamond pattern."""
    a, b = (x + y) % 8, (x - y) % 8
    if a == 0 or b == 0:
        return at(PLATE, 3 + (a == b))
    return at((PURPLE, SCARLET)[((x + y) // 8 + (x - y) // 8) % 2], 1.6 + (x + y) % 2 * 0.7)


def judgment():
    """The ephod: a blue robe woven with purple, scarlet and gold, and on it the square plate with its twelve settings."""
    s = Skin((128, 64), 23)
    settings(s, lambda x, y, column, row: at(SCARLET, 1.4) if column else at(PURPLE, 1.3) if row else at(BLUE, 0))
    paint(s, CHAIN, lambda n, x, y, w, h: at(PLATE, (4.4 if (x + y) % 2 else 2) + SHADE[n] * 0.6))
    for sash in (SASH, SASH2):
        def cloth(n, x, y, w, h):
            if y >= h - 2:
                return at(PLATE, 3.6) if x % 2 == 0 else None
            return at(PLATE, 3.4) if y in (h - 3, h - 6) else at((SCARLET, BLUE, PURPLE, SCARLET)[x % 4], 1.9 + SHADE[n] * 0.4 - (y < 2))
        paint(s, sash, cloth)
    paint(s, BROOCH, lambda n, x, y, w, h: at(PLATE, 4 if n == 'top' and (x + y) % 2 else 3 + SHADE[n] * 0.5))
    onyx(s)
    s.save(OUT / 'breastplate_of_judgment.png')

    a = Skin((128, 64), 24)
    body, arm = (32, 32, 16, 24, 8), (80, 32, 8, 24, 8)

    def robe(n, x, y, w, h):
        if n == 'bottom':
            return None
        if n == 'top':
            return weave(x, y)
        fold = math.sin(x * 1.25 + 0.5 * math.sin(y * 0.4)) * 0.8
        if n in ('front', 'back') and y < 17:
            d = abs(x - w / 2 + 0.5)
            if d > 6 and y > 2:
                return at(BLUE, 1.6 + fold + SHADE[n] * 0.5)
            return at(PLATE, 3.4) if d > 5 or y == 16 else weave(x, y)
        if 17 <= y < 20:
            return at((PLATE, SCARLET, PLATE)[y - 17], (3.6, 2.2, 2.4)[y - 17] + (x % 3 == 0) * 0.5 + SHADE[n] * 0.4)
        return at(BLUE, 2 + fold + SHADE[n] * 0.5) if y < 23 else at(PLATE, 3.4 if x % 2 else 2.2)
    paint(a, body, robe)

    def sleeve(n, x, y, w, h):
        if n == 'bottom' or n != 'top' and y > 15:
            return None
        if n == 'top':
            return weave(x, y)
        if y in (13, 15):
            return at(PLATE, 3.4 + SHADE[n] * 0.5)
        return at(SCARLET, 2) if y == 14 else weave(x, y) if y < 4 else at(PLATE, 2.6) if y == 4 else at(BLUE, 2 + math.sin(x * 1.25 + y * 0.12) * 0.8 + SHADE[n] * 0.5)
    paint(a, arm, sleeve)
    # The plate again, flat, for anyone who isn't a player: on a player the real one covers it.
    x0, y0, w, h = a.face(body, 'front')
    for y in range(15):
        for x in range(15):
            i, stone = (y - 2) // 3 * 3 + (x - 2) // 4, 1 < x < 13 and 1 < y < 13 and (x - 2) % 4 < 3 and (y - 2) % 3 < 2
            a.put(x0 + x, y0 + 2 + y, STONES[i] if stone else at(PLATE, 3.6 if x in (0, 14) or y in (0, 14) else 1))
    folder = OUT.parent / 'equipment/humanoid'
    folder.mkdir(parents=True, exist_ok=True)
    a.save(folder / 'judgment.png')


def stones():
    lit, dull, flash = (Skin((128, 64), 25) for _ in range(3))
    for i, stone in enumerate(STONES):
        box, grey = (i % 6 * 9, 18 + i // 6 * 4, 3, 2, 1), sum(stone) / 3
        # Cut with a bright corner at the top left and a deep one opposite.
        cut = {(0, 0): 3, (1, 0): 2, (2, 0): 1, (0, 1): 2, (1, 1): 1, (2, 1): 0}
        four = [tuple(int(c * k) for c in stone) for k in (0.5, 0.8, 1)] + [tuple(int(c + (255 - c) * 0.6) for c in stone)]
        out = [tuple(int((14 + grey * 0.1 + c * 0.1) * k) for c in stone) for k in (0.55, 0.8, 1.05, 1.9)]
        hot = [tuple(int(c + (255 - c) * k) for c in stone) for k in (0.15, 0.4, 0.65, 0.95)]
        for s, colours in ((lit, four), (dull, out), (flash, hot)):
            paint(s, box, lambda n, x, y, w, h: colours[cut[x, y]] if n == 'front' else colours[2 if n == 'top' else 0 if n == 'bottom' else 1])
    lit.save(OUT / 'breastplate_of_judgment_stones.png'), dull.save(OUT / 'breastplate_of_judgment_dull.png'), flash.save(OUT / 'breastplate_of_judgment_glow.png')


OUT.mkdir(parents=True, exist_ok=True)
for draw in (sandal, thread, eye, tear, scarab, talion, mercy, rings, thunder, jar, scars, judgment, stones):
    draw()
