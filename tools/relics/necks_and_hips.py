"""Worn at the throat, on the chest and at the hip."""
import math

from sculpt import *
from worn import Worn, band, cord, necklace, open_ended

ROPE = hexes('5a3f26 8b633a b98f58')
GOLD = hexes('5a3a12 a86f1f e0a93a ffe28c fff4c0')
WHITE = hexes('8fa0ae c4cdd6 e4e9ec fbfcf8')
STEEL = hexes('2c333d 4e5966 7a8794 a9b4bd dbe2e6')
IRON = hexes('16191e 2a3037 434c56 66717c 8f9aa3')
CLAY = hexes('5a2c18 8d4b2a b86c42 d59468 ecc096')
BLACK = (6, 5, 9)
HIP, OVER = (-3.4, 11, -2.6), (0, 0, -1)
FLAME = {'a': (160, 104, 30), 'b': (214, 160, 60), 'c': (240, 204, 110)}
flame = ['.b.', '.cb', 'bcb', 'acb', '.a.']


def hung(w, *boxes, at=HIP, long=3, colour=ROPE, **more):
    """At the right hip from a loop of cord."""
    w.on('body', at, (-.5, -long, -.5, 1, long + 1, 1, cloth(colour, folds=.4)), *boxes, over=OVER, sway=9, **more)


# Shading for small curved surfaces, with a narrow highlight off centre.
def rounded(ramp):
    def shade(s):
        u, v = (s.x + .5) / s.w, (s.y + .5) / s.h
        return pick(ramp, len(ramp) - 1.4 + s.light - 6 * (u - .34)**2 - 3 * (v - .3)**2)
    return shade


def hooked(w, *boxes, at, colour=ROPE, **more):
    # Return the cord to the belt behind the pendant.
    reach = math.ceil((-2 - at[2]) * 2) + 1
    w.on('body', at, (-.5, -3.2, -.5, 1, 4, 1, rounded(colour)), *boxes,
         (-.25, -3.4, -.2, 1, 1, reach, rounded(colour)),
         over=OVER, sway=4, **more)


# Tie the feet together. The near wing folds down the back of the neck.
w = Worn('albatross', 1)
for side in (-1, 1):
    w.on('body', (0, 3, -2.35), (-.5, -9, -.5, 1, 10, 1, rounded(ROPE)),
         over=OVER, rot=(0, 0, side * 48))
    w.on('body', (side * 3.3, 0, 0), (-.5, -.55, -6, 1, 1, 12, rounded(ROPE)),
         over=(0, -.9, 0))
w.on('body', (0, 0, 2.3), (-7, -.35, -.5, 14, 1, 1, rounded(ROPE)), over=(0, 0, 1))
down = rounded(WHITE)
flight = rounded(hexes('202533 333c50 505d74 77859a a6b5c2'))
bill = rounded(hexes('92421c cd7023 ef9e35 ffda79'))
bird = w.on('body', (0, 3, -3.1),
            (-1.5, -.6, -1, 3, 2, 2, bill),
            (-2.5, 1, -1.6, 5, 6, 3, down),
            (-3, 2, -.8, 2, 7, 2, down),
            (-4, 8, -1.4, 4, 3, 3, down),
            (-6, 9.3, -1, 3, 1, 2, bill), (-6.2, 10, -.7, 1, 1, 1, bill),
            (-1.6, 1.5, -2.3, 5, 4, 2, flight),
            (-.8, 5.2, -2, 4, 2, 2, flight), (1, 6, -1.7, 2, 3, 2, flight),
            (1.75, 8, -1.4, 1, 2, 2, flight),
            (-2, .2, -1.3, 4, 1, 2, rounded(ROPE)),
            over=OVER, sway=3, rot=(-3, 0, -7))
w.paint(bird, 3, 'front', 1, 1, ['x'], {'x': BLACK})
w.paint(bird, 6, 'front', 0, 0, ['wwhi.', 'whii.', 'hiis.', 'iss..'],
        dict(zip('whis', hexes('f4f7f4 c1ced8 8895a8 59657a'))))

# The vanes share a pivot with the quill so the curved tips stay attached.
def vane(rows, colours, hot=''):
    def at(s):
        if s.face not in ('front', 'back'):
            return None
        ch = rows[s.y][s.x if s.face == 'front' else -1 - s.x]
        return (colours[ch], ch in hot) if ch != '.' else None
    return at


# A bent pin behind the lantern. Only the wick and lit panes emit light.
for step in range(4):
    w = Worn(f'pilgrims_badge/{step}' if step else 'pilgrims_badge', 2)
    tin = rounded(hexes('24303c 384c5c 587080 89a4b3 bbd2db') if not step else
                  hexes('2a3741 485d6c 7b96a6 b5cbd6 dfedf1'))
    w.on('body', (2, 2.7, -2.6),
         (-1.5, -3, -1, 3, 1, 2, tin), (-3, -2.2, -1.3, 6, 1, 2, tin),
         (-1.5, -1.3, -.8, 3, 4, 1, tin), (-3, 2.5, -1.4, 6, 1, 2, tin),
         *[(x, -1.4, -1.15, 1, 4, 2, tin) for x in (-2.5, 1.5)],
         (2, -1.6, -.4, 2, 1, 1, tin), (3.7, -2.25, -.6, 2, 1, 1, tin),
         (4.9, -1.9, -.1, 1, 2, 1, tin),
         (-1.5, -5, -.5, 3, 2, 1, vane(['.t.', 't.t'], {'t': STEEL[1]})),
         over=OVER, rot=(0, 0, 6))
    panes = [['abb', 'bcb', 'bbb', 'aaa'], ['aaa', 'ada', 'ded', 'ddd'],
             ['ada', 'ded', 'efe', 'ded'], ['eee', 'efe', 'fff', 'efe']]
    w.paint('p0', 2, 'front', 0, 0, panes[step],
            dict(zip('abcdef', hexes('1d2b36 394b57 68808b 995021 f3a838 fff2a8'))),
            ('', '', 'f', 'ef')[step])

# The Lot: worn corners, a shallow waist and cinnabar in the pits.
w = Worn('the_lot', 3)
bone = rounded(hexes('85512d b48450 d5ac72 f6d897 fff0c4'))
hooked(w, (-2.5, .6, -2.5, 5, 5, 5, bone),
     (-2, .2, -2, 4, 1, 4, bone), (-2, 5, -2, 4, 1, 4, bone),
     (-2.8, 1, -2.2, 1, 2, 4, bone), (1.8, 3.2, -2.2, 1, 2, 4, bone),
     at=(-3.4, 11.2, -3.6), rot=(-8, 14, -12))
for face, pits in [('front', ['r..', '.r.', '..r']), ('left', ['..r', '...', 'r..']),
                   ('right', ['r.r', '...', 'r.r']), ('top', ['...', '.r.', '...'])]:
    w.paint('p0', 1, face, 1, 1, pits, {'r': (182, 47, 26)})

# Clay loop, flared lip, and separate runs of oil.
for k in range(4):
    w = Worn('widows_cruse' + (f'/{k}' if k else ''), 4)
    pot = rounded(hexes('632812 943b1c bd572a de793b f2ac62'))
    hooked(w, (-1.5, -.8, -1.5, 3, 1, 3, rounded(ROPE)),
         (-2, 0, -2, 4, 1, 4, pot), (-1.5, .8, -1.5, 3, 2, 3, pot),
         (-2.5, 2.5, -2.5, 5, 1, 5, pot), (-3.5, 3.4, -3, 7, 4, 6, pot),
         (-2.5, 7.2, -2.5, 5, 1, 5, pot), (-3, 8, -2, 6, 1, 4, pot),
         (1.4, 1, -.8, 4, 1, 2, pot), (4.6, 1.6, -.6, 1, 3, 2, pot),
         (3.4, 4, -.9, 2, 1, 2, pot), at=(-3.7, 11, -3.75), rot=(-4, -8, 4))
    for x, length in [(1, 3), (3, 4), (5, 2)][:k]:
        w.paint('p0', 5, 'front', x, 0, ['g'] * (length - 1) + ['h'],
                {'g': GOLD[2], 'h': GOLD[4]})

# Tehom: nothing at all, and no light on it.
w = Worn('tehom', 5)
hung(w, (-3, 0, -2, 6, 8, 4, flat(BLACK)), (-4, 1, -2, 8, 6, 4, flat(BLACK)), (-2, 0, -3, 4, 8, 6, flat(BLACK)), (-3, 1, -3, 6, 6, 6, flat(BLACK)), (-2, 1, -4, 4, 6, 8, flat(BLACK)), (-3, 2, -4, 6, 4, 8, flat(BLACK)), (-4, 2, -3, 8, 4, 6, flat(BLACK)))

# A single uninterrupted eclipse, with a torn edge of cold light.
w = Worn('black_sun', 6)
eclipse = vane([
    '...dhhh...', '..hd###h..', '.h######d.', 'd########h',
    'h########d', 'h########h', 'd########h', '.h######h.',
    '..dh###d..', '....hhhd..'],
    {'#': BLACK, 'h': (224, 218, 233), 'd': (133, 120, 149)}, 'h')
hooked(w, (-5, .5, -.6, 10, 10, 1, eclipse),
       (-3, 2.5, -.38, 6, 6, 1, flat(BLACK)), at=(-3.5, 11, -3.05), rot=(-3, 0, 5))

w = Worn('phoenix_feather', 7)
fire = dict(zip('drsogwy', hexes('741610 b22214 e33916 fa7921 ffaf30 ffe06b fff4bc')))
plume = vane([
    '....d....', '...rr....', '...rsr...', '..rsosr..',
    '..rsgosr.', '.rsoyosr.', '.drogws..', '.rswygor.',
    '..owyosr.', '.swywgr..', '.owywo...', '..gywg...',
    '..ogywg..', '...owywg.', '....gwyy.', '......wg.'], fire, 'y')
w.on('body', (-3.5, 11, -3.25),
     (-4.5, 0, -.5, 9, 16, 1, plume),
     (-.5, -2, -.8, 1, 6, 1, rounded(hexes('741610 a42011 dc3c16 f57a25'))),
     (-1, -1, -1.1, 2, 1, 4, rounded(ROPE)),
     (1.6, 14, -.8, 2, 1, 1, lit(flat((255, 236, 148)))),
     over=OVER, sway=5, rot=(-4, 0, 12))

w = Worn('peacock_feather', 8)
GREEN = hexes('0d3a34 14594a 1f8262 43ad7c 86d8a0')
eye = vane([
    '...hhh...', '..hlllt..', '.hlggglt.', '.lgbbbgt.',
    'tlgbvbgtf', 'tlgbvvgtf', 'ftgbbbgtf', '.tlggglt.',
    '.fttlttf.', '..ftltf..', '.f.tlt.f.', '..ftltf..',
    '...flf...', '..f.l.f..', '...flf...'],
    dict(zip('ftlhgbv', hexes('104639 167658 39ae81 89ddb0 ecb541 274bbb 241950'))))
w.on('body', (-3.45, 11, -3.25), (-4.5, -18, -.5, 9, 15, 1, eye),
     (-.5, -7, -.85, 1, 9, 1, rounded(GREEN)),
     (-1, -1, -1.15, 2, 2, 4, rounded(ROPE)),
     over=OVER, sway=2, rot=(3, 0, -6))

# The Sun Disc: the sun half up, and spent.
def short_chain(w, ramp, drop):
    def links(s):
        return ramp[(2, 1, 3, 0)[s.y % 4]]
    for k in (-1, 1):
        w.on('body', (0, drop, -2.41 + k*.06), (-.5, -10, -.5, 1, 10, 1, links),
             rot=(0, 0, k*48), over=OVER)
        w.on('body', (k*3.6, -.12, 0), (-.5, -.5, -5.5, 1, 1, 11, links), over=(0, -.8, 0))
        for end in (-1, 1):
            w.on('body', (k*3.6, -.32, end*2.38), (-.8, -.5, -1, 1, 2, 2, links),
                 over=(0, -.42, end*.72))
    w.on('body', (0, 0, 2.25), (-7.5, -.5, -.5, 15, 1, 1, links), over=(0, -.8, 1))


for name in ('sun_disc', 'sun_disc/spent'):
    w, spent = Worn(name, 9), name.endswith('spent')
    short_chain(w, GOLD, 3.35)

    def sun(s, spent=spent):
        if spent:
            return (213, 43, 22) if s.h == 1 or s.x in (0, s.w-1) else (23, 13, 18)
        return (GOLD[4], True) if s.h == 3 and s.y > 0 else pick(GOLD, 2 + s.light + (s.h == 3))

    w.on('body', (0, 3.15, -2.72),
         (-2, 0, -.6, 4, 1, 1, sun), (-4, .75, -.88, 8, 1, 1, sun),
         (-5, 1.5, -1.14, 10, 3, 2, sun),
         (-5.5, 4.25, -1.4, 11, 1, 2, rounded(GOLD if not spent else hexes('360d12 92201b bc271b'))),
         over=OVER, sway=3, beat=0 if spent else .035)

# The Kindler's Light: a coal in a loose cage; and cold.
for name in ('kindlers_light', 'kindlers_light/cold'):
    w, cold = Worn(name, 10), name.endswith('cold')
    short_chain(w, hexes('49351e 665137 88714d a28e67') if cold else GOLD, 3.35)
    cage = hexes('30251c 483726 655239 837054') if cold else hexes('522b10 7d4719 a86c25 d09743')
    bars = rounded(cage)
    coal = hexes('353338 4b494d 626064 79777a 979598 c5c3bf') if cold else hexes('9e260c c7370c e64a09 ff6812 ff9024 ffc355')

    def ember(s, ramp=coal, cold=cold):
        if s.face == 'front':
            level = int(('3321', '3221', '2210', '2110', '1100')[s.y][s.x])
        else:
            level = 3 if s.face == 'top' else 0 if s.face == 'bottom' else 2 if s.y < 2 else 1
        return ramp[level], not cold

    # A single fresh break on the front of the lump catches the light.
    def facet(s, ramp=coal, cold=cold):
        level = int(('453', '553', '432', '321')[s.y][s.x]) if s.face == 'front' else 2
        return ramp[level], not cold

    w.on('body', (0, 4.85, -3.6),
         (-2.2, -2.5, -2.2, 4, 5, 4, ember),
         (-1.9, -1.85, -3.45, 3, 4, 2, facet),
         (.9, -.95, -2.6, 2, 3, 4, ember),
         (-2.9, -1.3, -1.8, 2, 3, 3, ember),
         rot=(0, 0, -13), over=OVER, beat=0 if cold else .16)
    wire = {'grow': -.21}
    w.on('body', (0, 3.25, -3.58),
         (-1, -.75, -.5, 2, 2, 3, bars, wire),
         (-2, -.1, -2, 4, 1, 4, bars, wire), (-2, 5.55, -2, 4, 1, 4, bars, wire),
         *[(x, y, -2.75, 2, 1, 5, bars, wire) for x in (-2.8, .8) for y in (.25, 5.2)],
         *[(x, .8, z, 1, 5, 1, bars, wire) for x in (-3, 2) for z in (-2.95, 1.5)],
         over=OVER, sway=4)

# Each face moves out independently. Corner returns slide under the panels
# on bare clothing and bridge the extra two texels on an armoured torso.
def wrap(w, y, height, material):
    def panel(*faces):
        return lambda s: material(s) if s.face in faces else None

    for z, face in ((-1, 'front'), (1, 'back')):
        w.on('body', (0, y, z * 2.2), (-8, 0, -.5, 16, height, 1, panel(face)),
             over=(0, 0, z))
        for x, side in ((-1, 'right'), (1, 'left')):
            w.on('body', (x * 3.3, y, z * 1.3),
                 (-2, 0, -2, 4, height, 4, panel(face, side)), over=(x, 0, z))
    for x, side in ((-1, 'right'), (1, 'left')):
        w.on('body', (x * 4.2, y, 0), (-.5, 0, -4, 1, height, 8, panel(side)),
             over=(x, 0, 0))


# The Pectoral of Righteousness: white enamel, matte.
w = Worn('pectoral_of_righteousness', 11)
LEATHER = hexes('8a8172 b5aa96 d8cfbd efe8da')
wrap(w, 3.1, 2, rounded(LEATHER))
for x in (-2, 2):
    for z in (-1, 1):
        w.on('body', (x, 0, z * 2.1), (-1, -.4, -.5, 2, 7, 1, rounded(LEATHER)),
             over=(0, 0, z))
    w.on('body', (x, -.1, 0), (-1, -.5, -6, 2, 1, 12, rounded(LEATHER)),
         over=(0, -1, 0))
plate = w.on('body', (0, 2, -2.8),
             (-4, 0, -1, 8, 8, 1, rounded(GOLD)),
             (-3, 1, -1.3, 6, 6, 1, rounded(hexes('b9b4a8 d6d1c4 e8e4d8 f6f3ea fffdf4'))),
             over=OVER)
w.paint(plate, 1, 'front', 1, 0, flame, FLAME)

# The Belt of Truth: the rivet traps the tongue outside the steel frame.
w = Worn('belt_of_truth', 12)
def belt(s):
    return LEATHER[1 if s.y == s.h - 1 else 2 if s.y == 0 else 3]

wrap(w, 9.4, 4, belt)
steel = rounded(STEEL)
buckle = w.on('body', (0, 9, -2.65),
              (-3, 0, -1, 6, 1, 1, steel), (-3, 5, -1, 6, 1, 1, steel),
              (-3, 1, -1.25, 1, 4, 1, steel), (2, 1, -1.25, 1, 4, 1, steel),
              (-6, 2, -1.6, 7, 2, 1, rounded(LEATHER)),
              (-5, 2.3, -2, 1, 1, 1, steel), over=OVER)
w.paint(buckle, 4, 'front', 5, 0, ['s', 'd'], {'s': STEEL[4], 'd': STEEL[1]})
w.paint('p0', 0, 'front', 12, 0, ['.b.', '.cb', 'bcb', '.a.'], FLAME)

# The Devourer: the jaw swells around a cold blue throat.
for name in ('devourer', 'devourer/fed'):
    w, fed = Worn(name, 13), name.endswith('fed')
    DARK = hexes('12161f 1f2733 303c4c 49596c 6c8095')
    wrap(w, 9.8, 3, lambda s: DARK[2 if s.y == 0 else 1])
    jaw = rounded(DARK)
    throat = lit(rounded(hexes('102343 183961 245485 3976af'))) if fed else flat((8, 10, 18))
    a, h = (5, 5) if fed else (4, 3)
    teeth = rounded(hexes('967b51 bca57c e4d3ac fff1cf'))
    w.on('body', (0, 10.1, -2.8),
         (-a, 1 - h / 2 - 2, -2, 2*a, 2, 2, jaw),
         (-a, 1 + h / 2, -2, 2*a, 2, 2, jaw),
         (-a-.5, .5 - h / 2, -1.2, 2*a+1, h + 1, 1, throat),
         *[(x, 1 - h / 2, -1.8, 1, h, 2, jaw) for x in (-a - .6, a - .4)],
         *[(x, 1 - h / 2, -1.6, 1, length, 1, teeth)
           for x, length in [(-a+1, 1), (-1.8, 2), (.25, 1), (a-2, 1)]],
         *[(x, h / 2, -1.65, 1, 1, 1, teeth) for x in (-a+1, -.6, a-2)],
         over=OVER, beat=.05 if fed else 0)

# Wide front opening between the bars keeps the bird in profile.
for name in ('canary', 'canary/asleep'):
    w, asleep = Worn(name, 14), name.endswith('asleep')
    bars = rounded(hexes('111723 212b37 394858 657483 93a3ae'))
    yellow = rounded(hexes('ad6413 df9617 ffc82b ffe85a fff7ab'))
    beak = rounded(hexes('ae4716 e7771a ffb238'))
    drop = 1.45 if asleep else 0
    hooked(w, (-1.5, -.5, -1.5, 3, 1, 3, bars),
         (-3, .4, -2.5, 6, 1, 5, bars), (-4, 1.3, -3, 8, 1, 6, bars),
         (-4.5, 9, -3.5, 9, 1, 7, bars), (-4, 9.8, -3, 8, 1, 6, bars),
         *[(x, 2.15, z, 1, 7, 1, bars) for x in (-3.85, 2.85) for z in (-2.85, -.5, 1.85)],
         (-.5, 2.15, 1.85, 1, 7, 1, bars),
         (-1.5, 5.4, -1.5, 4, 3, 3, yellow),
         (-2, 3 + drop, -1.7, 3, 3, 3, yellow),
         (0, 5.65, -1.95, 2, 2, 1, rounded(GOLD)),
         (-3, 4.1 + drop, -1, 1, 1, 1, beak),
         (-2.8, 5.8 + drop * .35, -1.2, 1, 1, 1, beak),
         (-.5, 8.1, -.6, 1, 1, 1, beak),
         at=(-3.45, 11.3, -4), colour=IRON, rot=(-3, -20, 0))
    w.paint('p0', 14, 'front', 0, 1, ['xx.' if asleep else '.x.'], {'x': BLACK})

# A single split flight stands proud of the rolled leather rim.
w = Worn('full_quiver', 15)
RUSSET = hexes('50200e 873815 ad5221 d17932 f1a651')
hide = rounded(RUSSET)
trim = rounded(GOLD)
flight = rounded(hexes('ad6423 dd9d3f f3c466 ffe5a1 fff5d6'))
w.on('body', (-3.6, 11, -3.65),
     (-2, 0, -2, 4, 10, 4, hide), (-2.5, -.5, -2.5, 5, 2, 5, hide),
     (-2.6, 1, -2.6, 5, 1, 5, trim), (-2.3, 8.6, -2.3, 5, 1, 5, hide),
     (-1.5, 9.6, -1.5, 3, 1, 3, hide),
     (-.5, -6.5, -.5, 1, 7, 1, rounded(ROPE)),
     (-1.5, -6, -.3, 1, 3, 1, flight), (.5, -6, -.3, 1, 3, 1, flight),
     (-.35, -5.6, -1.4, 1, 3, 1, flight),
     (.5, 1.7, 1.6, 1, 2, 3, hide), over=OVER, sway=3, rot=(-2, 0, 13))
w.paint('p0', 0, 'front', 0, 3, ['.h..', '.h..', '.h..', '.h..', 'h...'], {'h': RUSSET[4]})

# The Tide Stone, half full.
w = Worn('tide_stone', 16)
SEA = hexes('0b1426 172b43 294866 446c89 87abc1')
sea = rounded(SEA)
water = rounded(hexes('16577c 3688a9 68bfd8 b4eff2'))
hooked(w, (-2.5, 0, -1, 5, 1, 2, sea),
       (-3.5, .75, -1.35, 7, 1, 3, sea),
       (-4.5, 1.45, -1.05, 3, 4, 2, sea), (1.5, 1.45, -1.05, 3, 4, 2, sea),
       (-3.5, 5.15, -1.4, 7, 1, 3, sea), (-2.5, 5.9, -.9, 5, 1, 2, sea),
       (-1.5, 3.55, -.55, 3, 2, 1, water), at=(-3.4, 11, -3.1))
w.paint('p0', 7, 'front', 0, 0, ['hhh','bbb'], {'h': (168, 235, 242), 'b': (65, 169, 205)})

# The Silver Swarm: a cork, a rolled lip and silver settling in blue glass.
w = Worn('silver_swarm', 17)
glass = rounded(hexes('162e40 284559 45637a 7598ad b9d9e3'))
hooked(w, (-1.5, -.8, -1.5, 3, 2, 3, rounded(ROPE)),
     (-2, .5, -2, 4, 1, 4, glass), (-1.5, 1.3, -1.5, 3, 1, 3, glass),
     (-2.5, 2.1, -2, 5, 1, 4, glass), (-3.5, 3, -2.5, 7, 5, 5, glass),
     (-2.5, 7.8, -2, 5, 1, 4, glass),
     (-4, 1.6, -2.9, 3, 3, 1, rounded(hexes('a08b69 c6b590 e4d7af f9edcf'))),
     (-2.7, 1, -2.3, 2, 1, 1, rounded(ROPE)),
     colour=IRON, at=(-3.4, 11, -3.6), rot=(-3, 0, -6))
w.paint('p0', 5, 'front', 0, 0, ['.a...h.', '.a.h..s', '.a..sh.', '..shssh', '.sshhss'],
        dict(zip('ahs', hexes('aecfdc f6fcff 879bae'))))
w.paint('p0', 7, 'front', 0, 1, ['###', '##.'], {'#': (84, 60, 41)})

# The Iron Road: paired rails with timber ties and copper clips.
w = Worn('iron_road', 18)
timber = rounded(hexes('502c1c 784120 a96937 e1a45b'))
def rails(s):
    if s.y in (0, 3):
        return STEEL[1 if s.x % 8 == 7 else 4 if s.y == 0 else 3]
    return (119, 66, 34) if s.x % 4 < 2 else None

wrap(w, 9.3, 4, rails)
for z in (-1, 1):
    w.on('body', (0, 9, 2.6*z),
         *[(x, 0, -.5, 2, 5, 1, timber) for x in (-7, -3, 1, 5)],
         *[(-8, y, -.8 if z < 0 else -.2, 16, 1, 1, rounded(STEEL)) for y in (.6, 3.5)],
         over=(0, 0, z))
    for i in (4, 5):
        w.paint(f'p{len(w.pieces)-1}', i, 'front' if z < 0 else 'back', 0, 0,
                ['.c...c.dd.c...c.'], {'c': (229, 150, 66), 'd': STEEL[1]})

# Two staggered courses, alternating open and edge-on links.
w = Worn('golden_chain', 19)
def links(s):
    row, y = divmod(s.y, 3)
    x = (s.x + row * 2) % 4
    if y == 1:
        return None if x == 1 else GOLD[3 if x == 3 else 1]
    return None if x == 3 else GOLD[(3 if x == 0 else 2) - y // 2]

wrap(w, 8.8, 6, links)
loop = vane(['hhh', 'g.g', 'ggd'], dict(zip('hgd', GOLD[3:0:-1])))
w.on('body', (2.6, 11.45, -2.85),
     (-1.5, 0, -.5, 3, 3, 1, loop), (-.5, 2, -.9, 1, 3, 2, rounded(GOLD)),
     (-1.5, 4.1, -.5, 3, 3, 1, loop), over=OVER, sway=5, rot=(-9, 0, -9))

# Saturn's Hourglass: lead at both ends, and pale sand still running, on the left of the belt.
w = Worn('saturns_hourglass', 40)
LEAD = hexes('252d38 3d4858 5c6a7c 8494a6')
w.on('body', (0, 10.4, 0), (-8, 0, -4, 16, 2, 8, open_ended(cloth(hexes('20242c 343a46 4c5462'), folds=.4)), {'grow': .4}), over=(0, 0, -.4))
GLASS = lambda s: (222, 170, 96) if s.y >= s.h - 2 else (150, 178, 196) if s.edge else (206, 224, 234)
w.on('body', (3.6, 10.8, -2.9), (-2.5, 0, -2, 5, 1, 4, iron(LEAD, base=2)), (-2.5, 9, -2, 5, 1, 4, iron(LEAD, base=2)), (-1.5, 1, -1, 3, 3, 2, GLASS), (-.5, 4, -.5, 1, 2, 1, flat((236, 190, 112), 8)), (-1.5, 6, -1, 3, 3, 2, GLASS),
     *[(x, 1, z, 1, 8, 1, iron(LEAD, base=2.4)) for x, z in ((-2.5, -2), (1.5, -2), (-2.5, 1), (1.5, 1))], over=OVER, sway=6, rot=(0, 0, -5))
