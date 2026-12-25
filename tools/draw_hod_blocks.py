"""
Draws the blocks of Hod, the Halls: one building with no outside, lamplit, all dark wood, brass, cream paper and red clay (16x16).
Run from the repository: python3 tools/draw_hod_blocks.py
"""
import math, random, sys
from pathlib import Path
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
from draw_abyss_blocks import S, boards, canvas, field, laid, lay, nudge, put, ramp, ringed, runs, scatter, stamp, step

OUT = Path('src/main/resources/assets/darktorch/textures/block/abyss')
ART = {}

WOOD = ramp('24140d', '3d2416', '533320', '6a432a', '835738', 'a0714a')
FLOOR = ramp('5a3018', '8a5228', 'a0632f', 'b5763b', 'cb8f50')
CREAM = ramp('b89368', 'cfac7d', 'dcbc8d', 'e6ca9d', 'f0d9b2')
CLAY = ramp('5f2a1c', '8c4229', 'a35234', 'b46342', 'c97c58')
BRASS = ramp('4a3012', '7c5520', 'ae7e30', 'd7a84a', 'f4d684', 'fff4c4')
PAPER = ramp('a58a62', 'cdb488', 'e6d3a8', 'f5e8c8')
SHADE = ramp('120a08', '1d110c', '2a1912')
LEAD = ramp('3a3d42', '4d5157', '5f646a', '70767c', '868c92', 'a2a8ac')
CHAR = ramp('0e0c0c', '191616', '262120', '353030', '4a4442')
INK = ramp('1a1a22')[0]
# Bindings: calf, red goat, green cloth, blue cloth, vellum, black. Dark, middle and light of each.
BOUND = [ramp('4e2c17', '74451f', '9a6433'), ramp('54171a', '7f2826', 'a5423a'), ramp('24382a', '3a5640', '587658'), ramp('222f47', '37496a', '56698a'),
         ramp('8c7147', 'b89c68', 'd9c290'), ramp('1e1a1c', '322b2d', '4a4144')]


def save(name, im):
    ART[name] = im


def book(im, x, top, bottom, wide, cloth, mark):
    """One spine: light on its left, dark on its right, bands or a label across it."""
    for y in range(top, bottom + 1):
        for d in range(wide): put(im, x + d, y, cloth[1 if wide == 1 else 2 if d == 0 else 0 if d == wide - 1 else 1])
    for d in range(wide): put(im, x + d, top, cloth[0])
    tall = bottom - top
    if mark == 'bands':
        for y in (top + 1, bottom - 1):
            for d in range(wide): put(im, x + d, y, BRASS[1 if d else 2])
    elif mark == 'label' and wide > 1:
        for d in range(wide):
            put(im, x + d, top + 2, PAPER[2 if d < wide - 1 else 1])
            if tall > 5: put(im, x + d, top + 3, PAPER[1])


def case(im):
    """The shelf the books stand in: a board along the top of each half, dark behind."""
    for y in range(S):
        for x in range(S): put(im, x, y, SHADE[0 if y % 8 < 3 else 1])
    for top in (0, 8):
        for x in range(S): put(im, x, top, WOOD[4 if x % 5 else 5]); put(im, x, top + 1, WOOD[2 if top + x % 7 else 1])
    return im


def shelves():
    im = case(canvas())
    rows = (((2, 0, None), (1, 5, None), (2, 1, 'label'), (3, 0, 'label'), (1, 4, None), (2, 2, 'bands'), (2, 0, None), (1, 3, None), (2, 1, 'bands')),
            ((3, 3, 'label'), (2, 0, None), (1, 1, None), (2, 4, None), (2, 0, 'bands'), (1, 5, None), (3, 2, 'bands'), (2, 0, 'bands')))
    tops = ((3, 4, 3, 3, 5, 3, 3, 4, 3), (11, 11, 12, 11, 11, 13, 11, 12))
    for row, bottom, heights in zip(rows, (7, 15), tops):
        x = 0
        for (wide, cloth, mark), top in zip(row, heights):
            book(im, x, top, bottom, wide, BOUND[cloth], mark); x += wide
    save('archive_shelf', im)

    # Read, and not always put back.
    im = case(canvas())
    for x, top, bottom, wide, cloth, mark in ((0, 4, 7, 2, 0, None), (2, 3, 7, 1, 1, None), (3, 3, 7, 2, 0, 'bands'), (11, 3, 7, 3, 2, 'label'), (14, 4, 7, 2, 5, None), (0, 11, 15, 2, 0, 'bands'), (13, 11, 15, 2, 1, 'label'), (15, 12, 15, 1, 0, None)):
        book(im, x, top, bottom, wide, BOUND[cloth], mark)
    for d, y in enumerate((3, 4, 5, 6, 7)): put(im, 6 + d // 2, y, BOUND[0][2]); put(im, 7 + d // 2, y, BOUND[0][0])  # one that leans
    for x in range(4, 11):  # three on their sides
        put(im, x, 15, BOUND[3][1 if x > 4 else 2]); put(im, x, 14, BOUND[3][0])
        if x < 10: put(im, x, 13, BOUND[0][1 if x > 4 else 2]); put(im, x, 12, PAPER[1 if x % 2 else 2])
    save('archive_shelf_worn', im)

    im = case(canvas())
    rnd = random.Random(1301)
    for top in (7, 15):
        for x in range(S):
            if rnd.random() < 0.6: put(im, x, top, WOOD[1])
            if rnd.random() < 0.22: put(im, x, top, PAPER[0])
    for x, y in ((9, 7), (10, 7), (11, 7), (10, 6), (3, 15), (4, 15), (4, 14)): put(im, x, y, PAPER[2 if x % 2 else 1])
    save('archive_shelf_empty', im)

    # The same case after the fire: boards eaten through, spines like cinders.
    im = canvas()
    for y in range(S):
        for x in range(S): put(im, x, y, CHAR[0])
    for x in range(S):
        for top in (0, 8):
            if not (top == 8 and 6 <= x <= 8): put(im, x, top + (1 if top == 8 and x in (4, 5, 9) else 0), CHAR[3 if x % 4 else 4]); put(im, x, top + 1 + (1 if top == 8 and x in (4, 5, 9) else 0), CHAR[1])
    for x, top, bottom in ((0, 4, 7), (1, 3, 7), (3, 5, 7), (4, 4, 7), (11, 4, 7), (12, 3, 7), (13, 5, 7), (15, 4, 7), (0, 12, 15), (2, 13, 15), (3, 12, 15), (10, 13, 15), (12, 11, 15), (13, 12, 15), (14, 14, 15)):
        for y in range(top, bottom + 1): put(im, x, y, CHAR[2 if x % 2 else 3] if y > top else CHAR[4])
    for x, y in ((5, 15), (6, 15), (7, 14), (7, 15), (8, 15), (9, 15), (6, 14)): put(im, x, y, CHAR[3 + (x + y) % 2])
    save('charred_shelf', im)

    # Letters: sixteen boxes, and post in most of them.
    im = canvas()
    letters = ((1, 0, 2, 3), (2, 3, 1, 0), (0, 1, 3, 2), (3, 2, 0, 1))
    for r in range(4):
        for c in range(4):
            x0, y0 = c * 4, r * 4
            for y in range(4):
                for x in range(4): put(im, x0 + x, y0 + y, WOOD[4] if y == 0 else WOOD[3 if y < 3 else 2] if x == 0 else SHADE[0 if y == 1 else 1])
            k = letters[r][c]
            for x in range(1, 4):
                if k >= 1: put(im, x0 + x, y0 + 3, PAPER[2 if x < 3 else 1])
                if k >= 2: put(im, x0 + x, y0 + 2, PAPER[3 if x == 1 else 2] if x < 3 or k == 3 else SHADE[1])
            if k == 3: put(im, x0 + 2, y0 + 2, BOUND[1][2])  # sealed
    save('pigeonholes', im)

    # Accounts: a wall of drawers, each with a card in a brass frame, and a pull.
    im = canvas()
    for r in range(4):
        for c in range(2):
            x0, y0 = c * 8, r * 4
            for y in range(4):
                for x in range(8): put(im, x0 + x, y0 + y, WOOD[0] if y == 3 or x == 7 else WOOD[5] if y == 0 else WOOD[4 if x == 0 else 3])
            for x in (2, 3, 4): put(im, x0 + x, y0 + 1, PAPER[(1, 2, 1, 0)[(r * 3 + c) % 4]])
            put(im, x0 + 1, y0 + 1, BRASS[2]); put(im, x0 + 5, y0 + 1, BRASS[2]); put(im, x0 + 3, y0 + 2, BRASS[3]); put(im, x0 + 4, y0 + 2, BRASS[1])
    save('card_drawers', im)

    # The scroll rooms, after Celsus: two tall niches of clay, the ends of the rolls showing.
    im = runs(CLAY[1:4], 1302, (18, 60, 22), (3, 4, 5), thick=6)
    for x0 in (1, 9):
        for y in range(1, 15):
            for x in range(6):
                if y == 1 and x in (0, 5): continue
                put(im, x0 + x, y, SHADE[1 if x else 0])
        for x in range(6): put(im, x0 + x, 15, CLAY[4])
        for y in range(2, 15): put(im, x0 + 6, y, CLAY[4])
        for i, (x, y) in enumerate(((0, 12), (3, 12), (1, 9), (4, 9), (0, 6), (3, 6))):
            if (i + x0) % 6 == 5: continue
            stamp(im, x0 + min(x, 3), y, ('.2.', '313', '.2.') if i % 3 else ('232', '303', '.1.'), {'0': SHADE[1], '1': PAPER[0], '2': PAPER[1], '3': PAPER[2]})
    save('scroll_niches', im)


def rooms():
    im = runs(CREAM[1:4], 1311, (14, 66, 20), (5, 6, 8), thick=8)
    for x, y in ((3, 4), (11, 11)): put(im, x, y, CREAM[1]); put(im, x + 1, y + 1, CREAM[1]); put(im, x + 1, y, CREAM[4])
    save('hall_plaster', im)

    # A rail along the top, a raised panel under it, a skirting board.
    im = runs(WOOD[2:5], 1312, (20, 60, 20), (4, 5, 7), upright=True)
    for x in range(S):
        for y, t in ((0, 5), (1, 4), (2, 1), (13, 1), (14, 4), (15, 2)): put(im, x, y, WOOD[t])
    for y in range(3, 13): put(im, 0, y, WOOD[1]); put(im, 15, y, WOOD[2])
    for i in range(3, 13): put(im, i, 4, WOOD[1]); put(im, i, 11, WOOD[5])
    for i in range(4, 12): put(im, 2, i, WOOD[1]); put(im, 13, i, WOOD[5])
    for i in range(4, 12): put(im, i, 6, WOOD[5]); put(im, i, 9, WOOD[1])
    for i in range(6, 10): put(im, 4, i, WOOD[5]); put(im, 11, i, WOOD[1])
    save('hall_wainscot', im)

    # Oak laid in baskets of four, so that it turns the light one way and the other.
    im = canvas()
    rnd = random.Random(1313)
    for by in range(2):
        for bx in range(2):
            flat = (bx + by) % 2 == 0
            for strip in range(4):
                tone = 2 + rnd.choice((0, 1, 0, -1))
                for along in range(8):
                    for w in range(2):
                        c = 0 if (w == 1 and strip == 3) or along == 7 else max(1, tone - 1) if w == 1 else min(4, tone + (1 if along in (0, 1) else 0))
                        a, b = bx * 8 + along, by * 8 + strip * 2 + w
                        put(im, a if flat else bx * 8 + strip * 2 + w, b if flat else by * 8 + along, FLOOR[c])
    save('hall_parquet', im)

    im = laid(CLAY, 1314, lambda x, y: ((x + y // 8 * 4) // 8, y // 8), lift=(0, 1, 0, -1), weights=(18, 62, 20), worn=0.3)
    for x, y in ((5, 5), (13, 10)): put(im, x, y, CLAY[0]); put(im, x + 1, y, CLAY[1])
    save('hall_flagstone', im)

    # A coffer: three frames going up into the dark, and a gilt rose at the top of it.
    im = canvas()
    for y in range(S):
        for x in range(S):
            k = min(x, y, 15 - x, 15 - y)
            lit = y == k or x == k and y != 15 - k
            put(im, x, y, WOOD[(4, 3, 5, 2, 1, 3, 0, 0)[k] if not lit else (5, 4, 1, 1, 0, 2, 0, 0)[k]])
    stamp(im, 6, 6, ('.32.', '3541', '2432', '.21.'), {str(k): c for k, c in enumerate(BRASS)})
    save('hall_ceiling', im)

    save('hallwood_planks', boards(WOOD, 1315, ((0, 4), (5, 8), (9, 13), (14, 15)), (6, 13, 2, None), (2, 1, 2, 1)))
    im = canvas()
    for x in range(S):
        for y in range(S): put(im, x, y, WOOD[(1, 2, 4, 5, 3, 1, 3, 5, 4, 2, 1, 3, 4, 3, 2, 0)[x]])
    rnd = random.Random(1316)
    for _ in range(26): nudge(im, WOOD, rnd.randrange(S), rnd.randrange(S), rnd.choice((-1, 1)))
    save('hallwood_post', im)
    save('hallwood_post_top', ringed(WOOD, (1, 4, 3, 4, 2, 4, 2), (WOOD[1], WOOD[3], WOOD[2]), squash=(1, -1)))
    im = lay(CHAR[:4], field(1317, ((6, 3, 1.0), (8, 8, 0.6))), (24, 38, 28, 10))
    for y in (4, 8, 13):
        for x in range(S): put(im, x, y, CHAR[0])
    for x, y in ((3, 1), (4, 1), (11, 6), (12, 6), (6, 10), (7, 10), (13, 14)): put(im, x, y, CHAR[4])
    for x in (3, 7, 12):  # it has split across the grain into blocks, as burnt wood does
        for y in range(S):
            if (x * 5 + y // 4 * 3) % 4: put(im, x, y, CHAR[0])
    save('charred_hallwood', im)


def fittings():
    im = canvas()
    for x in range(S):
        for y in range(S): put(im, x, y, BRASS[(1, 1, 2, 3, 4, 5, 4, 3, 3, 2, 2, 2, 1, 1, 1, 0)[y]])
    for y in range(S):  # a collar where two lengths are joined
        t = (1, 2, 3, 4, 5, 5, 5, 4, 3, 3, 2, 2, 2, 1, 1, 0)[y]
        for x, d in ((6, 0), (7, 1), (8, 0), (9, -1)): put(im, x, y, BRASS[max(0, min(5, t + d))])
        put(im, 5, y, BRASS[0]); put(im, 10, y, BRASS[0])
    for x, y in ((2, 11), (13, 9), (12, 12)): put(im, x, y, BRASS[1])
    save('hall_brass', im)

    # A lamp the size of a block: brass at the edges, amber glass, and the flame behind it.
    flame = ramp('b4611c', 'e08a30', 'f8b04c', 'ffd37c', 'fff0be')
    im, glow = canvas(), canvas()
    for y in range(S):
        for x in range(S):
            k = min(x, y, 15 - x, 15 - y)
            if k < 2 or x in (7, 8) and (y < 4 or y > 11): put(im, x, y, BRASS[(3 if x + y < 15 else 1) if k == 0 else (1 if x + y < 15 else 3)])
            else:
                d = math.hypot((x - 7.5) * 1.25, y - 8.5)
                c = flame[4 if d < 2 else 3 if d < 3.6 else 2 if d < 5.2 else 1 if d < 6.6 else 0]
                put(im, x, y, c); put(glow, x, y, c)
    save('hall_lamp', im); save('hall_lamp_glow', glow)

    # Lead, beaten flat and lapped, with a rolled seam down one side.
    im = runs(LEAD[1:4], 1321, (24, 52, 24), (4, 5, 6, 8), thick=10)
    for y in range(S): put(im, 0, y, LEAD[4]); put(im, 1, y, LEAD[5 if y % 6 else 4]); put(im, 2, y, LEAD[1]); put(im, 15, y, LEAD[0])
    for x in range(3, 15): put(im, x, 15, LEAD[0]); put(im, x, 0, LEAD[4 if x % 4 else 3])
    for x, y in ((6, 5), (11, 10), (8, 12)): put(im, x, y, LEAD[1]); put(im, x + 1, y, LEAD[1]); put(im, x, y + 1, LEAD[4])
    save('lead_sheet', im)
    im = runs(LEAD[1:4], 1322, (30, 50, 20), (3, 4, 5), thick=6)
    for i in range(S):
        put(im, i, 0, LEAD[4]); put(im, 0, i, LEAD[4]); put(im, i, 15, LEAD[0]); put(im, 15, i, LEAD[0])
    for x in range(1, 15):
        for y, t in ((3, 4), (4, 3), (5, 0), (10, 4), (11, 3), (12, 0)): put(im, x, y, LEAD[t])
    for x in (2, 7, 12):
        for y in (3, 10): put(im, x, y, LEAD[5]); put(im, x + 1, y + 1, LEAD[0])
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)): put(im, x, y, BOUND[1][1 if x + y > 14 else 2])  # a wax seal, unbroken
    put(im, 8, 9, BOUND[1][0]); put(im, 9, 8, BOUND[1][0])
    save('lead_door_leaf', im)

    im = canvas()
    for y in range(5, 11):
        for x in range(2, 14): im.putpixel((x, y), BRASS[3 if y == 5 or x == 2 else 1 if y == 10 or x == 13 else 2] if y in (5, 10) or x in (2, 13) else PAPER[3 if y < 8 else 2])
    for x, y in ((4, 7), (4, 8), (5, 7), (7, 7), (7, 8), (9, 7), (9, 8), (10, 8), (11, 7)): im.putpixel((x, y), INK)
    im.putpixel((3, 6), BRASS[0]); im.putpixel((12, 6), BRASS[0])
    save('shelfmark', im)

    im = canvas()
    for x0, y0, wide, tall, lean in ((1, 2, 6, 7, 0.0), (8, 6, 6, 7, 0.34), (3, 10, 6, 5, -0.25)):
        for y in range(-1, tall + 2):
            for x in range(-3, wide + 3):
                a, b = round(x0 + x - y * lean), round(y0 + y + x * lean * 0.6)
                if 0 <= x < wide and 0 <= y < tall and 0 <= a < S and 0 <= b < S:
                    im.putpixel((a, b), PAPER[1] if x == wide - 1 or y == tall - 1 else PAPER[0] if y % 2 and 0 < x < wide - 2 and (x * 3 + y) % 5 else PAPER[3])
    save('loose_paper', im)


if __name__ == '__main__':
    shelves(); rooms(); fittings()
    for name, im in ART.items(): im.save(OUT / f'{name}.png')
    print(f'{len(ART)} textures in {OUT}')
