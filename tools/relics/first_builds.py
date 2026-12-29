"""Small things at the belt, on the fingers and before one eye."""
from sculpt import hexes
from worn import Worn


def metal(ramp):
    def shade(s):
        if s.face == 'top':
            return ramp[4]
        if s.face == 'bottom':
            return ramp[0]
        return ramp[3 - int(s.x >= s.w*.65) - int(s.y == s.h-1) + int(s.y == 0)]
    return shade


# A doubled thong through the cap. The seed is seen through the centre.
w = Worn('mustard_seed')
thong = metal(hexes('39251a 56351e 80502a a16b32 c88b42'))
water = hexes('102c38 14556a 26889b 61cccf b3f6ec ffffff')
glass = metal(water)


def bead(s):
    if s.face in ('front', 'back') and s.w == 3:
        key = ('543', '3.2', '221')[s.y][s.x]
        return water[int(key)] if key != '.' else (255, 198, 74)
    return glass(s)


w.on('body', (3, 9.9, -2.85),
     (-1, -.4, -.2, 2, 1, 2, thong),
     (-1.2, .2, -.5, 1, 4, 1, thong), (.2, .3, -.7, 1, 4, 1, thong),
     (-1, 3.8, -1, 2, 1, 2, thong),
     (-1.5, 4.4, -1.5, 3, 3, 3, bead),
     *[(x, 4.9, -1.1, 1, 2, 2, bead) for x in (-1.9, .9)],
     sway=4, over=(0, 0, -1))

# Og's Measure. The square ends slide out from under the face on a gauntlet.
w = Worn('ogs_measure')
iron = hexes('15191e 29303a 414d59 667583 95a5af c8d3d5')
steel = metal(iron)


def bar(s):
    if s.face == 'front':
        if s.y == 1 and 3 <= s.x <= 5:
            return (209, 140, 53) if s.x != 4 else (255, 224, 130)
        return iron[(5, 3, 1)[s.y] - int(s.x > 5)]
    return steel(s)


w.pair('arm', (1, 8.75, -2.6), (-4.5, -1.5, -1, 9, 3, 2, bar), over=(0, .85, -1))
for side in (-1, 1):
    w.pair('arm', (1 + side*2.16, 8.75, -2.28),
           (-1.5 - side, -1.3, -.8, 3, 3, 2, steel),
           (-.5, -1, .8, 1, 2, 3, steel), over=(side*1.25, .85, -1))

# The Scrip. Running stitch cinches the folds under the turned lip.
w = Worn('scrip')
hide = hexes('2e1915 53291c 7c3b20 a85429 c87539 e79b54')
leather = metal(hide)


def purse(s):
    if s.face == 'back':
        return hide[int(('3453321', '4343221', '3333221', '2222110', '1111000')[s.y][s.x])]
    return leather(s)


def seam(s):
    if s.face == 'back' and s.x % 2 == 0 and s.y == 0:
        return (255, 229, 162)
    return hide[3 - s.y]


w.on('body', (-2.1, 9.8, 2.55),
     (-1, -.5, -1.2, 2, 4, 2, leather),
     (-2.5, .4, -.6, 5, 2, 3, leather),
     (-3, .1, .2, 6, 1, 2, leather),
     (-3.5, 2, -.9, 7, 5, 4, purse),
     (-3.5, 2.4, 2.5, 7, 2, 1, seam, {'grow': -.12}),
     (-2.5, 6.6, -.5, 5, 1, 3, leather),
     sway=3, hem=5, over=(0, 0, 1))

# The Reading-Glass. A single temple folds down behind the ear.
w = Worn('reading_glass')
brass = metal(hexes('291b17 563324 90613d c39860 f2db9a'))
lens = hexes('291b17 563324 90613d c39860 f2db9a fffbe3 cce5d9 88b7b7')


def rim(s):
    if s.face in ('front', 'back'):
        key = ('..443..', '.45..3.', '36....2', '3.....2', '2....71', '.1..71.', '..110..')[s.y][s.x]
        if key != '.' and (s.face == 'front' or int(key) < 5):
            return lens[int(key)]


w.on('head', (-2, -3.5, -4.65),
     (-3.5, -3.5, -.5, 7, 7, 1, rim),
     (-1.5, -3.4, -.3, 3, 1, 1, brass), (-1.5, 2.4, -.3, 3, 1, 1, brass),
     (-3.4, -1.5, -.3, 1, 3, 1, brass), (2.4, -1.5, -.3, 1, 3, 1, brass),
     (-5, -.32, -.1, 2, 1, 1, brass), over=(0, 0, -1))
w.on('head', (-4.35, -3.5, -4.5),
     (-.5, -.5, -.5, 1, 1, 12, brass), (-.25, .1, 10.2, 1, 2, 1, brass),
     over=(-1, 0, -1))
w.on('head', (-4.4, -3.5, -4.6), (-.5, -.65, -.5, 3, 1, 1, brass), over=(-1, 0, -1))

# Wheel-mite. The belly of the ring turns under the little finger.
w = Worn('wheel_mite')
shell = metal(hexes('311910 663714 99551b cd8832 f7c264'))
w.on('right_arm', (-3.5, 10.12, -.75),
     (-.65, -1, -1.5, 2, 2, 3, shell),
     (-1.15, -1.35, -.7, 1, 2, 2, shell),
     (-.85, -.6, -1.9, 1, 1, 1, lambda s: (233, 69, 33) if s.face == 'right' else shell(s)),
     (-.4, .6, -.5, 4, 1, 1, shell),
     (2.4, -.9, -.65, 1, 2, 1, shell),
     *[(-.9, .8, z, 2, 1, 1, shell) for z in (-1.78, .78)],
     over=(-1.25, 1, 0))
