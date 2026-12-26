"""Draw the inventory textures of the relics added floor by floor. Run with Python and Pillow."""

import math

from draw_relics import outlined


def rows(palette, art, x=0, y=0):
    """Cells from a drawing: a digit is a colour of the palette, a dot is clear."""
    colours = palette.split()
    return {(x + i, y + j): colours[int(k, 16)] for j, row in enumerate(art.split()) for i, k in enumerate(row) if k != '.'}


def ring(palette, cx, cy, inside, outside):
    """A ring lit from the top left."""
    colours, cells = palette.split(), {}
    for x in range(16):
        for y in range(16):
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            if inside <= r <= outside:
                light = -(dx + dy) / (r * 1.42) * (1 if r > (inside + outside) / 2 else -.6)
                cells[x, y] = colours[max(0, min(len(colours) - 1, round((light + 1) / 2 * (len(colours) - 1))))]
    return cells


def albatross():
    cells = rows('6d4a2c a9824f', '1......1 .0....0. ..1..0.. ...10...', 4, 0)
    cells |= rows('5d6573 8f9aa8 bcc6cf dde4e8 fbfcf8 3a414d', '''
        .....55.....
        ....4432....
        ...444321...
        ..54444315..
        .5544443155.
        .5.444321.5.
        5..444321..5
        5...4432...5
        ....443.....
        ...4443.....
        ...4543.....
        ....43......''', 2, 3)
    cells |= {(5, 14): 'f2c14e', (5, 15): 'd9952c', (6, 15): 'f2c14e'}
    outlined('albatross', cells, lambda c: '4a2f18' if c in ('6d4a2c', 'a9824f') else '2f3440')


def cestus():
    cells = rows('47291a 6d4327 93613a b98555 d9ab78 f0cf9f', '''
        .444.433.332.
        4443243323321
        4433133213210
        4333133213210
        1111011101110
        544443333210.
        443333332210.
        .1111111100..
        .5444333210..
        .4433322210..
        ..111111100..''', 2, 4)
    cells |= rows('6d4327 93613a b98555 e6bd8a', '.3332. 333221 222110', 1, 8)       # The thumb, over the fingers.
    for x in (3, 7, 11):
        cells |= {(x, 3): 'e4e8e8', (x + 1, 3): '9aa4ac', (x, 4): '79828e', (x + 1, 4): '555d68'}
    cells |= {(13, 13): 'b98555', (14, 14): '93613a'}
    outlined('cestus_of_eryx', cells, lambda c: '26140d')


def owls_eye():
    cells = {}
    for x in range(16):             # Short feathers, every other one pale and longer.
        for y in range(16):
            r, k = math.hypot(x - 7.5, y - 7.5), int((math.atan2(y - 7.5, x - 7.5) / math.tau + 1) * 20 + .5)
            if r < (7.6 if k % 2 else 6.7):
                cells[x, y] = (('4a4541', '77706a'), ('8f877e', 'dcd4c8'))[k % 2][r > 6]
    for x in range(16):
        for y in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if r < 5.1:
                cells[x, y] = '0b0908' if r < 2.6 else ('ffe98a' if x + y < 12 else 'ffc53d' if x + y < 16 else 'e88f1c') if r < 4.2 else 'b5570f'
    cells |= {(6, 6): 'ffffff', (6, 5): 'fff3c4', (9, 9): '5b4a22'}
    outlined('owls_eye', cells, lambda c: '25211f')


def greaves():
    bronze = '553414 875620 b77f31 dda94b f5d27f'
    plate = '''
        343321
        443321
        .4321.
        .4321.
        .4221.
        .4321.
        .4321.
        .3321.
        .4321.
        .3221.
        443221
        332110'''
    cells = rows(bronze, plate, 1, 2) | rows(bronze, plate, 9, 2)
    for x in (1, 9):
        for y in (5, 10):       # The rope, knotted at the outer side.
            cells |= {(x + i, y): 'd3b98a' if i % 2 else 'a48a5b' for i in range(1, 5)}
            cells[x if x == 1 else x + 5, y] = 'c0a573'
        cells |= {(x + 3, 7): '875620', (x + 2, 8): '6f8a6a', (x + 2, 9): '4f7058'}     # A dent, and green where it holds the wet.
    outlined('goliaths_greaves', cells, lambda c: '2a1a0e')


def cupped_hand():
    skin = '74432f a66a4a cf9670 eabb94 f8d9b8'
    left = '''
        .44...
        .433..
        4342..
        4343..
        4342..
        44333.
        444333
        444433
        .44433
        ..3332'''
    cells = rows(skin, left, 1, 4)
    cells |= {(15 - x, y): {'f8d9b8': 'eabb94', 'eabb94': 'cf9670', 'cf9670': 'a66a4a'}.get(c, c) for (x, y), c in cells.items()}
    cells |= rows('123b63 1f6a9c 3fa6cd 9be4ef e8fbff', '''
        .1111.
        122221
        234322
        223221
        .2211.''', 5, 6)
    cells |= {(7, 14): 'cf9670', (8, 14): 'a66a4a', (7, 11): 'eabb94', (8, 11): 'cf9670', (3, 5): 'a66a4a', (2, 6): 'a66a4a', (12, 5): '74432f', (13, 6): '74432f'}
    outlined('cupped_hand', cells, lambda c: '3b1f17')


def ouroboros():
    cells = ring('2a4231 46654a 6b8a62 94ad80 c0cfa3', 8, 8.5, 3.9, 6.4)
    for k in range(0, 24):          # Scales along the outer edge.
        a = k / 24 * math.tau
        p = round(8 + math.cos(a) * 6), round(8.5 + math.sin(a) * 6)
        if p in cells and k % 2:
            cells[p] = '3a5540'
    cells |= rows('46654a 6b8a62 94ad80 c0cfa3 e2ecc6', '''
        .4432.
        444321
        343321
        .33210
        ..210.''', 1, 1)
    cells |= {(3, 2): 'f0b82e', (6, 4): '7a1f1a', (6, 3): '7a1f1a', (7, 3): '94ad80', (8, 2): '46654a'}
    outlined('ouroboros', cells, lambda c: '142018')


def the_lot():
    cells = rows('65492b 94744a bfa071 dfc79a f5e6c4 fffbe9', '''
        .444.....443.
        45443...44332
        44443444443321
        .444444444321.
        ..4443343321..
        ..4433233321..
        .444434333321.
        44443333333221
        4433321.333211
        .32210...2210.''', 1, 5)
    cells |= {(7, 9): 'd63a2c', (8, 9): '8f1717', (7, 10): '8f1717', (6, 9): 'ef6a55', (7, 8): 'd63a2c'}
    cells |= {(7, 4): 'a9824f', (8, 3): 'b98f58', (8, 2): '8b633a', (7, 1): 'a9824f', (7, 6): '8b633a', (7, 5): 'b98f58'}
    outlined('the_lot', cells, lambda c: '2f2114')


def shoes_of_peace():
    white = '857a6a b5aa96 d8cfbd f0eadc ffffff 5e5446'
    shoe = '''
        4555......
        44553.....
        443323....
        4433332...
        34444333..
        2344443332
        1111111110'''
    cells = {k: {'ffffff': 'e4ddcf', 'f0eadc': 'd2c8b5', 'd8cfbd': 'b5aa96', 'b5aa96': '9a8f7c'}.get(c, c) for k, c in rows(white, shoe, 5, 1).items()}
    cells |= rows(white, shoe, 2, 7)
    cells |= {(3, 10): 'f0c65a', (3, 9): 'ffe79a', (4, 10): 'c08b2b', (6, 9): 'b5aa96', (7, 10): 'b5aa96'}
    cells |= {(8, 9): 'e6cb98', (9, 9): 'c9a870', (10, 10): 'e6cb98', (12, 11): 'c9a870', (11, 10): 'e6cb98', (13, 12): 'e6cb98', (13, 13): 'c9a870', (14, 14): 'e6cb98'}
    outlined('shoes_of_peace', cells, lambda c: '4a4238')


def widows_cruse():
    clay = '70391f a35a33 c97f4f e3a878 f4cda2'
    cells = rows(clay, '''
        ....2221....
        ....0000....
        ....4321....
        ..34333211..
        .3443332211.
        344433322110
        344333322110
        333333222110
        233332222100
        .2333222100.
        ..22221110..
        ...211100...''', 2, 3)
    cells |= rows('5a4a35 8f7a57 c2ac80', '.21. 2211 1100', 6, 0)
    cells |= {(12, 5): 'c97f4f', (13, 6): 'a35a33', (13, 7): 'a35a33', (13, 5): 'c97f4f', (13, 8): '70391f'}
    cells |= {(5, 5): 'ffe98a', (5, 6): 'f5bd2e', (5, 7): 'f5bd2e', (4, 8): 'f5bd2e', (5, 8): 'fff0a0', (5, 9): 'd99a1c', (4, 9): 'f5bd2e'}
    outlined('widows_cruse', cells, lambda c: '3a1c10')


def pilgrims_badge():
    """Its lantern comes alight as it sees camps: dull glass over a cold wick, a coal, a small flame, and full."""
    tins = ('343b43 4d565e 6a747c 8a949a a9b1b4', '38414a 565f69 77838c 9ba6ac c0c8ca', '3d4751 626e78 8b98a0 b5bfc3 dde3e2', '3d4751 626e78 8b98a0 b5bfc3 dde3e2')
    panes = (('1c2127 262d34 333c44 47525b 0d0f12', '2221 2332 1241 1441 0110'),
             ('241a18 3a221a 5c2c18 a8431c f08a34', '0110 1221 1331 2442 1331'),
             ('5a3212 9a5c1c d8942f f7c65c fff0b0', '0110 1331 1431 2442 1331'),
             ('8a5a1a c98a24 f5c04e fff0b0', '1221 1332 2332 1221 0110'))
    for step, (tin, (glass, window)) in enumerate(zip(tins, panes)):
        cells = rows(tin, '''
            ...33...
            ..3..2..
            ..3..1..
            .443321.
            44333211
            .1....0.
            .3....1.
            .3....1.
            .3....1.
            .2....0.
            44333211
            43322110''', 3, 2)
        cells |= rows(glass, window, 5, 7)
        dark, _, low, mid, high = tin.split()
        cells |= {(x, 13): dark for x in (4, 6, 8)}
        cells |= {(11, 9): high, (12, 8): mid, (13, 7): mid, (14, 6): low, (14, 5): high, (13, 4): low}
        if step == 3:       # Full, its light runs down the posts.
            cells |= {(4, 8): 'f3d9a0', (4, 9): 'f3d9a0', (4, 10): 'd9b878', (9, 8): 'b98d4c', (9, 9): 'b98d4c', (5, 12): 'f3d9a0', (6, 12): 'e8c98c', (7, 12): 'c9a566'}
        outlined('pilgrims_badge' + (f'_{step}' if step else ''), cells, lambda c: '1d232a')


def bridle():
    """Straps only, and the shape of the horse between them."""
    cells = rows('ffffff dfe6ec a9b4c2 2f6cc0 73a9ea', '''
        ......01...
        .....0302..
        ....01..02.
        ...401003..
        ...01..102.
        ..03....02.
        ..01....31.
        .01....02..
        .4100301...
        01...02....
        03...01....
        2100012....''', 3, 0)
    cells |= {(x, y): c for x, y, c in ((9, 10, '8f9db0'), (9, 11, 'dfe9f2'), (10, 10, 'dfe9f2'), (10, 11, '6f7d90'))}      # The bit's ring.
    for i, (x, y) in enumerate(((10, 12), (10, 13), (11, 14), (12, 14), (13, 14), (14, 13), (14, 12), (14, 11), (13, 10), (13, 9), (13, 8), (12, 7))):
        cells[x, y] = '2f6cc0' if i % 4 == 2 else 'dfe6ec' if i % 2 else 'ffffff'
    outlined('unicorns_bridle', cells, lambda c: '3b4152')


def halo():
    cells = ring('8a6a2c d9b45a ffe9a8 fffbe0 ffffff', 7.5, 8, 2.9, 4.2)
    for k in range(6):
        a = (k + .5) / 6 * math.tau
        for r, c in ((4.9, 'fff3b8'), (5.8, 'ffc94a'), (6.7, 'f58a1f'), (7.5, 'c9480f')):
            lean = a + (r - 4.9) * .09
            x, y = round(7.5 + math.cos(lean) * r), round(8 + math.sin(lean) * r)
            cells[x, y] = c
            if r < 6:
                cells.setdefault((round(7.5 + math.cos(lean + .17) * r), round(8 + math.sin(lean + .17) * r)), 'ffb838')
    outlined('seraphs_halo', cells, lambda c: '5a2208')


def lantern():
    iron = '222830 3a444f 5a6672 8390 b4c0c8'.replace('8390', '839099')
    cells = rows(iron, '''
        ....43....
        ...4..1...
        ...3..1...
        ....21....
        ...4321...
        ..443211..
        .44332110.
        ..322110..
        .43....10.
        .3......0.
        .3......0.
        .3......0.
        .32....10.
        ..222110..
        .44332110.''', 3, 0)
    cells |= rows('b5570f e88f1c ffc53d ffe98a fffbe0', '.1221. 123321 234432 234432 123321 .1221.', 5, 7)
    cells |= {(5, 7): '5a6672', (10, 7): '222830', (5, 12): '3a444f', (10, 12): '222830'}
    outlined('doorkeepers_lantern', cells, lambda c: '14161b')


if __name__ == "__main__":
  for draw in (albatross, cestus, owls_eye, greaves, cupped_hand, ouroboros, the_lot, shoes_of_peace, widows_cruse, pilgrims_badge, bridle, halo, lantern):
    draw()
