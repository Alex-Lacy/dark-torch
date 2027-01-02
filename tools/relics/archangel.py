"""Michael's five vestments and the two attitudes of the sword wings."""
from sculpt import hexes, pick
from worn import Worn


class Vestment(Worn):
    def part(self, name, parent, at, *boxes, rot=(0, 0, 0)):
        # Share paired skins. Give large solid castings broader facets by
        # inflating a smaller core to the exact outside dimensions.
        packed = []
        for x, y, z, w, h, d, paint in boxes:
            trim = min(6, min(w, h, d)-1) if d >= 5 and w >= 4 else 0
            if paint is mask:
                trim = 2
            grow = trim / 2
            key = (w, h, d, paint, y if paint is sun else None)
            packed.append((x+grow, y+grow, z+grow, w-trim, h-trim, d-trim, paint,
                           dict(grow=grow, share=key)))
        return super().part(name, parent, at, *packed, rot=rot)


silver = hexes('383630 746f63 aaa89e d5d6cf f4f3e9 fffffb')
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
        if y == s.h - 3:
            return gold[3]
        if y == s.h - 2:
            return gold[1]
        if y >= s.h - 1:
            return silver[1 if y == s.h - 1 else 2]
    return steel(s)


def blaze(s):
    d = min(s.x, s.w - 1 - s.x)
    return pick(fire, 1 + d + 3 * s.y / s.h), True


def tongue(s):
    if s.face not in ('front', 'back'):
        return None
    t = s.y / s.h
    x = (2*s.x + 1) / s.w - 1
    r = abs(x + .21 * (1 - t) - .22 * (t > .36)) / max(.12, min(1, t*1.6 + .13, (1-t)*3.7))
    if r <= 1:
        return pick(fire, 1 + 4*t - 2*r), True


def boots(w):
    w.pair('leg', (.45, 0, 0),
           (-4.5, -.3, -5, 9, 25, 10, plate),
           (-4.6, 16, -7.5, 10, 8, 13, steel),
           (-4.5, 22, -8, 10, 3, 14, gilt),
           (-4, 8, -6.35, 8, 6, 2, plate),
           (-1.5, 10, -6.7, 3, 4, 1, tongue))
    w.pair('leg', (2.6, 10, 0), (-1, -7, -2, 2, 8, 4, blaze), rot=(-24, 0, 10))


def skirts(w):
    w.on('body', (0, 10, 0), (-9, -1, -6.2, 18, 5, 12, gilt),
         (-4, -1.5, -7, 8, 6, 2, steel), (-2, 0, -7.5, 4, 3, 1, gilt))
    for side in (-1, 1):
        for z in (-1, 1):
            w.on('body', (side*3.2, 11, z*2.7), (-3.5, 0, -1, 7, 12, 2, plate),
                 (-2.5, 4, z*1.25-.5, 5, 9, 1, tongue),
                 rot=(z*15, -side*z*16, -side*13), sway=3, hem=6 if z>0 else 0)
        w.on('body', (side*4.2, 11, 0), (-1, 0, -5, 2, 10, 10, plate),
             rot=(0, 0, -side*19), sway=3)
    w.on('body', (0, 11.7, -3.25), (-3, 0, -1, 6, 14, 2, gilt),
         (-2, 3, -1.4, 4, 11, 1, blaze), rot=(-12, 0, 0), sway=4)


def cuirass(w):
    w.on('body', (0, 0, 0), (-8.5, -.4, -5, 17, 22, 10, plate),
         (-10, -.7, -6, 20, 15, 12, plate),
         (-6, .2, -6.6, 12, 15, 2, steel),
         (-5, .5, -7, 10, 14, 1, tongue))
    w.pair('arm', (1, 0, 0), (-5, -4.3, -5, 10, 25, 10, plate),
           (-5.5, 7, -5.5, 11, 10, 11, plate),
           (-6, 6, -6, 12, 3, 12, gilt), wide=True)
    w.pair('arm', (1, -1, 0), (-4, -3, -6.5, 13, 10, 13, plate),
           (-3, -5, -6, 11, 4, 12, gilt),
           (0, -6, -5, 6, 3, 10, steel), rot=(0, 0, -13), wide=True)
    w.pair('arm', (4, -2, 0), (-2, -8, -3, 4, 10, 6, blaze),
           (-1, -12, -1.5, 2, 6, 3, blaze), rot=(-8, 0, 27), beat=.035, wide=True)


def sun(s):
    if s.face not in ('front', 'back'):
        return fire[2], True
    r = (s.X**2 + s.Y**2)**.5
    if r > 10:
        return gold[3]
    if r > 8.6:
        return fire[2], True
    return fire[5 if r < 7.5 else 4], True


def shield(w):
    steps = [(0, 10, 24), (7, 4, 22), (10, 2, 18), (11.5, 1, 10)]
    disc = []
    for i, (y, h, width) in enumerate(steps):
        for sign in ((1, -1) if i else (1,)):
            disc.append((.5-width/2, .5+sign*y-h/2, -2+i*.24, width, h, 4, sun))
    w.on('left_arm', (4.45, 5.8, -1.4), *disc,
         (-3, -3, -3, 7, 7, 2, gilt), (-1, -4, -3.4, 3, 7, 1, tongue),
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
    w.on('head', (0, -9, 0), (-3, -7, -5, 6, 8, 10, blaze),
         (-2, -12, -3, 4, 7, 7, blaze), (-1, -17, -.5, 2, 7, 4, blaze),
         rot=(-10, 0, 0), sway=3, beat=.045)


whole = Vestment('archangel')
for index, dress in enumerate((boots, skirts, cuirass, shield, crown), 1):
    dress(whole)
    dress(Vestment(f'archangel_{index}'))


def quill(s):
    if s.face not in ('front', 'back'):
        return gilt(s)
    x = min(s.x, s.w-1-s.x)
    if s.y > s.h - 11 and x == 0:
        return fire[4], True
    if s.y < 5:
        return gilt(s)
    if x == 0:
        return fire[2 if s.y < s.h*.5 else 4], True
    if x == 1:
        return gold[2 if s.y < s.h*.55 else 4]
    return steel(s)


for spread in (False, True):
    wings = Vestment('archangel_wings' + ('_open' if spread else ''))
    for side in (-1, 1):
        wings.on('body', (side*2.8, 3, 4.7), (-4, -5, -4, 8, 12, 9, gilt),
                 (-3, -4, 4, 6, 10, 3, plate))
        for i, length in enumerate((46, 44, 39, 33, 26, 19)):
            angle = 125-14*i if spread else 30-5*i
            wings.on('body', (side*3.1, 3+i*.45, 6.7-i*.42),
                     (-4, 0, -1, 8, length, 2, quill),
                     (-2.5+side*.65, length-1, -.75, 5, 10, 1, blaze),
                     (-1+side*1.6, length+8, -.45, 2, 8, 1, blaze),
                     rot=(5 if spread else 45, 0, -side*angle),
                     sway=2, hem=3, open=(0, 0, -side*3), late=i*.07)
