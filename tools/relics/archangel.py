"""Michael's five vestments and the two attitudes of the sword wings."""
from math import atan2, cos, pi, radians, sin

from sculpt import hexes, pick
from worn import Worn


class Vestment(Worn):
    def part(self, name, parent, at, *boxes, rot=(0, 0, 0)):
        # Share paired skins. Give large solid castings broader facets by
        # inflating a smaller core to the exact outside dimensions.
        packed = []
        for x, y, z, w, h, d, paint in boxes:
            trim = min(6, min(w, h, d)-1) if d >= 5 and w >= 4 else 0
            if paint is boss:
                trim = 1
            if paint is mask:
                trim = 2
            grow = trim / 2
            key = (w, h, d, paint, y if paint is sun else None)
            packed.append((x+grow, y+grow, z+grow, w-trim, h-trim, d-trim, paint,
                           dict(grow=grow, share=key)))
        return super().part(name, parent, at, *packed, rot=rot)


silver = hexes('363b40 717a81 a4adb2 d6dcde f2f5f4 fffffb')
gold = hexes('5a3818 986125 ce9032 f4c252 ffe398 fff6cf')
fire = hexes('df8820 ffb92e ffda57 fff293 fffcd9 fffffa')


def bevel(s, ramp):
    if s.face in ('top', 'bottom'):
        return ramp[4 if s.face == 'top' else 1]
    x, y = s.x, s.y
    if s.h == 1:
        return ramp[3 if x < s.w*.7 else 2]
    if y == s.h - 1:
        return ramp[1]
    if not y or x == 0:
        return ramp[5]
    if x == s.w - 1:
        return ramp[2]
    t = (x + y // 3) % s.w
    return pick(ramp, 3 + (t < s.w * .45) + (t < s.w * .2) - (y > s.h * .75) + s.light)


def gilt(s):
    return bevel(s, gold)


def steel(s):
    return bevel(s, silver)


def plate(s):
    if s.face not in ('top', 'bottom'):
        y = s.y + int(abs(s.x - (s.w - 1) / 2) * .46)
        if y == s.h - 3 and s.h >= 6:
            return gold[3]
        if y == s.h - 2:
            return silver[2]
        if y >= s.h - 1:
            return silver[1 if y == s.h - 1 else 2]
    return steel(s)


def blaze(s):
    d = min(s.x, s.w - 1 - s.x)
    return pick(fire, 1 + d + 3 * s.y / s.h), True


def hot(s):
    """A flame seen from any side: white at the root and heart, amber only at its very tip."""
    d = min(s.x, s.w - 1 - s.x)
    return pick(fire, 2.1 + .9*d + 2.4 * s.y / s.h), True


def tongue(s):
    if s.face not in ('front', 'back'):
        return None
    t = s.y / s.h
    x = (2*s.x + 1) / s.w - 1
    r = abs(x + .21 * (1 - t) - .22 * (t > .36)) / max(.12, min(1, t*1.6 + .13, (1-t)*3.7))
    if r <= 1:
        return pick(fire, 1 + 4*t - 2*r), True


def fire_row(heights, start, step):
    """Touching tongues in a row from front to back, broad at the root and fine at the tip."""
    boxes = []
    for i, h in enumerate(heights):
        z = start + i*step
        low = max(3, round(h*.5))
        wide = 2 if i in (0, len(heights)-1) else 3
        boxes.append((-wide, -low, z, 2*wide, low + 1, step, hot))
        boxes.append((-wide+1.5, -round(h*.8), z+.6, 2*wide-3, round(h*.8)-low, step-.4, hot))
        if h > 7:
            boxes.append((-.5, -h-(i % 2)*2, z+1.6, 1, h+(i % 2)*2-round(h*.8), 1.6, hot))
    return boxes


def boots(w):
    w.pair('leg', (.45, 0, 0),
           (-4.5, -.3, -5, 9, 25, 10, plate),
           (-4.6, 16, -7.5, 10, 8, 13, steel),
           (-4.5, 22, -8, 10, 3, 14, gilt),
           (-4, 8, -6.35, 8, 6, 2, plate),
           (-1.5, 10, -6.7, 3, 4, 1, tongue))
    w.pair('leg', (2.6, 10, 0), (-1, -7, -2, 2, 8, 4, blaze), rot=(-24, 0, 10))


def skirts(w):
    w.on('body', (0, 11.2, 0), (-9, -1, -6.2, 18, 5, 12, steel),
         (-4, -1.5, -7, 8, 6, 2, steel), (-2, 0, -7.5, 4, 3, 1, gilt))
    for side in (-1, 1):
        for z in (-1, 1):
            w.on('body', (side*2.8, 12.8, z*2.8), (-3.5, 0, -1, 7, 12, 2, plate),
                 (-2.5, 4, z*1.25-.5, 5, 9, 1, tongue),
                 rot=(z*9, -side*z*10, -side*6), sway=3, hem=6 if z>0 else 0)
        w.on('body', (side*4.35, 12.8, 0), (-1, 0, -5, 2, 10, 10, plate),
             rot=(0, 0, -side*7), sway=3)
    w.on('body', (0, 13.2, -3.4), (-3, 0, -1, 6, 14, 2, gilt),
         (-2, 3, -1.4, 4, 11, 1, blaze), rot=(-8, 0, 0), sway=4)


def waist(s):
    return silver[4 if s.x < s.w*.65 else 3]


def cuirass(w):
    w.on('body', (0, 0, 0), (-8.5, -.4, -5, 17, 22, 10, waist),
         (-10, -.7, -6, 20, 15, 12, plate),
         (-6, .2, -6.6, 12, 15, 2, steel),
         (-5, .5, -7, 10, 14, 1, tongue))
    w.pair('arm', (1, 0, 0), (-5, -4.3, -5, 10, 25, 10, plate),
           (-5.5, 7, -5.5, 11, 10, 11, plate),
           (-6, 6, -6, 12, 3, 12, steel), wide=True)
    w.pair('arm', (1, -1, 0), (-4, -3, -6.5, 13, 10, 13, plate),
           (-3, -5, -6, 11, 4, 12, gilt),
           (0, -6, -5, 6, 3, 10, steel), rot=(0, 0, -13), wide=True)
    # One fire along each shoulder, its tongues grown together at the root.
    w.pair('arm', (3.6, -3.1, 0), *fire_row((5, 8, 10, 7), -6, 3), rot=(0, 0, 24), beat=.02, wide=True)


def sun(s):
    if s.face not in ('front', 'back'):
        return fire[2], True
    x, y = s.X - .5, s.Y - .5
    radius = (x*x + y*y)**.5
    # A continuous white-hot edge, with short golden tongues pointing inward.
    wave = (atan2(y, x) * 14 / (2 * pi)) % 1
    edge = 10.3 - 3.2 * max(0, 1 - abs(wave - .4)*2.8)
    if radius >= edge:
        return pick(fire, 1.5 + (radius-edge)*1.7), True
    if radius < 6:
        return gold[3]
    return silver[3 if y > x else 4]


def boss(s):
    if s.face not in ('front', 'back'):
        return silver[2]
    x, y = s.X - .5, s.Y - .5
    return pick(silver, 5 - (x+y)*.24 - (abs(x)+abs(y) > 5))


def shield(w):
    steps = [(0, 10, 24), (7, 4, 22), (10, 2, 18), (11.5, 1, 10)]
    disc = []
    for i, (y, h, width) in enumerate(steps):
        for sign in ((1, -1) if i else (1,)):
            disc.append((.5-width/2, .5+sign*y-h/2, -2+i*.24, width, h, 4, sun))
    w.on('left_arm', (4.45, 5.8, -1.4), *disc,
         (-4, -3, -3, 9, 7, 2, boss), (-2, -4, -3.35, 5, 9, 2, boss),
         rot=(0, -64, 0), wide=True)


def mask(s):
    if s.face == 'front':
        x = abs(s.x - (s.w-1)/2)
        y = s.y - int((9-x)*.27)
        if 5 <= y <= 6:
            return (29, 25, 19)
        if y == 4:
            return gold[3]
        if y == 7:
            return silver[1]
        if x < 1 and y > 7:
            return gold[2]
    return steel(s)


def crown(w):
    w.on('head', (0, 0, 0), (-9, -17, -9, 18, 18, 18, mask),
         (-9.5, -16, -9.5, 19, 4, 19, gilt),
         (-2, -19, -10, 4, 7, 18, gilt))
    for side in (-1, 1):
        w.on('head', (side*4, -4.5, -3.6), (-2, -1, -2.5, 4, 11, 6, plate),
             rot=(9, side*17, -side*6))
    w.on('head', (0, 0, 0), (-1.5, -18, 7, 3, 10, 3, gilt))
    # A single crest of fire from brow to nape, highest behind the crown and blown back.
    w.on('head', (0, -9.3, 0), *fire_row((5, 8, 11, 15, 17, 14, 10, 6), -11, 3), beat=.02)


whole = Vestment('archangel')
for index, dress in enumerate((boots, skirts, cuirass, shield, crown), 1):
    dress(whole)
    dress(Vestment(f'archangel_{index}'))


def feather(s):
    # The bright cutting edge follows the taper all the way to the point.
    t = (s.y + .5) / s.h
    if s.face not in ('front', 'back'):
        if s.face == 'left' and t < .7:
            return silver[4]
        if s.face == 'right' and t < .31:
            return fire[3], True
        return None
    low = int(s.w * .78 * t**2.55)
    high = s.w - 1 - int(s.w * .22 * t**4)
    x = int(s.X + s.w/2)
    if x < low or x > high:
        return None
    if x == low:
        return fire[3 if t < .65 else 2], True
    if x == low + 1:
        return silver[2]
    if x == high:
        return silver[5]
    if x == high-1:
        return silver[2]
    ridge = (x - low) / (high - low)
    return silver[5 if ridge > .78 else 4 if ridge > .48 else 3]


def mantle(s):
    if s.face not in ('front', 'back'):
        if s.face == 'left' and 8 < s.y < 29:
            return silver[4]
        return None
    x = int(s.X + s.w/2)
    t = s.y / s.h
    cut = int(6*max(0, 1-4*t) + 9*max(0, 8*t-7))
    if min(x, s.w-1-x) < cut:
        return None
    if x == cut:
        return gold[3] if t < .3 else (fire[3], True)
    if x == s.w-2:
        return silver[2]
    if s.y < 6:
        return gilt(s)
    return silver[2 if x < cut+2 else 3 if x < 8 else 4]


for spread in (False, True):
    wings = Vestment('archangel_wings' + ('_open' if spread else ''))
    for side in (-1, 1):
        wings.on('body', (side*2.8, 3, 4.7), (-4, -5, -4, 8, 12, 9, gilt),
                 (-3, -4, 4, 6, 10, 3, plate))
        # Each blade slides under its coverts when the wing closes.
        for i, length in enumerate((44, 41, 38, 35, 32)):
            angle = 117-11*i if spread else 4-1.5*i
            sweep = 10 if spread else 0
            turn = (side*sweep, 0 if side == 1 else 180, -side*angle)
            x, y, z = (3.2 if spread else 4.7), 3+i*.38, 7.15-i*.68
            extension = (28-4*i if spread else i*.8) / 2
            wings.on('body', (side*x, y, z),
                     (-9, 0, -.5, 18, 32, 1, mantle), rot=turn, sway=1)
            reach = extension*cos(radians(sweep))
            tip = (side*(x + reach*sin(radians(angle))),
                   y + reach*cos(radians(angle)) - (0 if spread else 1.6),
                   z + .31 + extension*sin(radians(sweep)))
            wings.on('body', tip,
                     (-9, 0, -.5, 18, length, 1, feather), rot=turn, sway=1)
