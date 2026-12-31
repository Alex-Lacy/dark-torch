"""First draft by Opus. NEEDS ASTRA REVIEW.

The kid: a coal-black baby goat with a head too big for it and ears too big for its head, a red thread round its left horn bud and a
blanket in its owner's colours. It only ever hops. What went wrong for its owner it wears, delighted, in four places: horns, fleece, legs
and eyes.

Besides the usual model, animations and two textures, this writes one texture for each of OVERLAYS, laid out like the skin and clear
everywhere else. HIDDEN names the parts that the renderer keeps out of sight until they're wanted."""
import math
import re

from sculpt import *

FLEECE = hexes('0b0d14 121620 1a202c 252c3b 343d4f 495468 626d80 7f8794')
FACE = hexes('15171d 1f2229 2b2e36 393c44 4a4e58 5f6572')
HORN = hexes('8d7f6a aa9a80 c6b799 ded1b4 f1e8d0')
MUZZLE = hexes('6d5055 8a676b a88287 c29ca0 d8b6b7')
EAR = hexes('5c4249 7a575e 96707a ad8890')
HOOF = hexes('4a4540 645d55 80776c')
RED = hexes('7d1018 a81a20 d22a2a f04a3e')
GOLD = hexes('8a5a14 c08a22 eab63a ffe27c')
TONGUE = hexes('b8485a d8647a ee8a9a')
WOOL = hexes('a9a9a9 c4c4c4 d9d9d9 ebebeb fafafa')
WHITE = hexes('a3adba c4ccd6 dfe5ec f3f6fa ffffff')
SOOT = hexes('35302e 4b4441 645b56 7f746d 9b8f86 b8aca1')
CHAR = hexes('0a0706 150e0c 221613 33211b')
EMBER = hexes('a82a08 e2560e ff9222 ffd868')
WEB = hexes('a4abb4 c6ccd3 e2e6ea ffffff')
SCORCH = hexes('4a3d3a 6b5a55 8f8078 b8b0a8 dcdfe6')
SPARK = hexes('8fd4ff c6ecff ffffff')
LAMP = hexes('f2dc8a fff2b8 fffdea')
SWIRL = hexes('2c7a4c 54b070 9fe39a e6ffd0')
SLICK = hexes('060b12 0c1520 14232f 203747 3a5c6e 86b4c0')
KELP = hexes('35591c 55862a 7bb23c aedb62')
WATER = hexes('1d4c58 2f6c76 4b8f94 78b7b2 a8d8cc')
DROP = hexes('6aa9c4 a6d8e6 e2f7fb')
SHELL = hexes('d9705a f49a7c ffd2bc')
PAPER = (252, 246, 226)
FROST = hexes('8fb0c8 b4cfe0 d3e6f0 ecf6fa ffffff')
SCULK = hexes('04141a 08222a 0d323b 14464e')
TEAL = hexes('1fb8b4 5ff0e0 c8fff4')
ROT = (hexes('3c6a2c 56923c 74b84e 98d870'), hexes('3e7462 54987f 74bc9e 9edcbe'), hexes('6c7a26 92a236 b6c64e d6e27c'), hexes('2c6e74 40949a 5cb8ba 8cdcd8'))
CACTUS = hexes('2f5a26 417a30 58983e 7cb854')
PETAL = hexes('c2417e ec6aa4 ffa6c9')
CRUST = hexes('d9d2c4 efeadf ffffff')
MOSS = hexes('3a5426 507234 6b9144 90b45c')
CLOUD = hexes('77839a 98a5ba bcc7d6 e2e9f0')
WINE = hexes('2a090e 4a0e16 6e1620 922430 b43a40')
BRAND = hexes('b81408 ff3a1c ff8a4a')
THIRD = hexes('7a5cff b9a4ff f1ecff')
CREAM = hexes('b9ad98 d2c8b2 e8e0cd f8f3e6')
AGED = hexes('1c1e24 2b2e36 41454e 5b606a 7b8089 a0a4aa c4c6c8 dedfde')
AGED_FACE = hexes('121318 1d1f26 30333b 4c5058 757a82 a5a9ae cfd1d2')
AGED_HORN = hexes('4a4236 655a49 83765f a39577 beb193')
BRASS = hexes('5e4718 8a6b26 b8943c e2c46a')
ASH = hexes('4c4c4c 646464 7c7c7c 949494 acacac c2c2c2 d6d6d6')
ASH_FACE = hexes('2a2a2a 3a3a3a 4a4a4a 5c5c5c 707070 868686')
QUARTERS = (hexes('5a2412 85381c ad4e28 cc6a3a e08c5a'), hexes('3a4614 566620 768a30 96aa48 b6c86c'), hexes('8c6a10 b88e1c dcb030 f0cc50 fae28c'), hexes('0c0b0e 17161a 232228 312f38 45424e'))
BRAMBLE = hexes('35201c 50322a 6e4a3a 8f664f b08868')
BLOSSOM = hexes('8c1412 c4221c e23a26 f8623c')
MOON = hexes('8b93ad b3bbcf d8deea f3f6fb ffffff')
NIGHT = hexes('141a30 1d2542 2c3760')
HALO = (112, 126, 172)
SHAFT = hexes('5a4128 7c5c38 9c7a4c')

HORNS = ('horns_buds', 'horns_grown', 'horns_old', 'mark_struck', 'mark_thrown', 'mark_pricked', 'mark_tiferet', 'mark_netzach')  # one of these at a time
SHAPES = ('prongs', 'spires', 'sabres', 'curls', 'corkscrews')
LEGS = ('front_left', 'front_right', 'back_left', 'back_right')
STAGES = [f'ripe_{n}' for n in ('ear_tufts_1_left', 'ear_tufts_2_left', 'ear_tufts_1_right', 'ear_tufts_2_right', 'tail_plume_1', 'tail_plume_2', 'belly_fringe_1', 'belly_fringe_2', 'cheek_tufts_1', 'cheek_tufts_2')]
FAMILY = ('elder_beard', 'elder_grizzle', 'elder_bell', *(f'patch_{n}' for n in range(1, 8)), *(f'patch_{n}_stitch' for n in range(1, 8)), *STAGES, *(f'ripe_blasted_{n}{w}' for n in (2, 3) for w in ('', '_head', '_tail')))
HIDDEN = ('horns_grown', 'mark_struck', 'mark_shot', 'mark_blasted', 'mark_blasted_head', 'mark_blasted_tail', *(f'mark_fell_{n}' for n in LEGS),
          'mark_dark_left', 'mark_dark_right', 'mark_dizzy_left', 'mark_dizzy_right', 'mark_webbed', *(f'mark_webbed_{n}' for n in LEGS), *(f'mark_binah_{n}' for n in LEGS), 'chokmah_speck', 'bead',
          'mark_drowned', 'mark_frozen', 'mark_frozen_beard', *(f'mark_mauled_{n}' for n in LEGS), 'mark_thrown', 'mark_pricked', 'mark_hungry_left', 'mark_hungry_right', 'mark_wheel',
          'mark_chokmah', 'mark_chesed', 'cloud', 'mark_tiferet', 'mark_netzach', 'mark_hod', 'mark_yesod', 'laden_horns', 'laden_eyes', *(f'bead_{n}' for n in range(1, 8)), 'horns_old', 'bell', 'beard_old', 'brows_old', *(f'horns_{n}' for n in SHAPES), 'horn_bands_left', 'horn_bands_right', *FAMILY)
OVERLAYS = ('struck', 'pricked', 'tiferet', 'burned', 'drowned', 'frozen', 'sculked', 'webbed', 'chesed', 'gevurah', 'binah', 'daat', 'malkuth', *(f'yesod_{n}' for n in range(8)), 'old', 'band_front', 'band_middle', 'band_back')


class Marked(Sculpt):
    """A creature with more than one skin. A box's 'over' says how it looks in each of the others; what doesn't say is left clear."""

    @staticmethod
    def dot(body, glow, x, y, c):
        """A fourth number on what shines is how much of it to lay over: a little shows a pale thing up at night and leaves it as it was by day."""
        faint = c and len(c) == 2 and not isinstance(c[1], bool) and len(c[1]) == 4
        Sculpt.dot(body, glow, x, y, c[0] if faint else c)
        if faint: glow.putpixel((x, y), tuple(c[1]))

    def draw(self):
        super().draw()
        path, decals = self.path, self.decals
        boxes = [b for p in self.parts.values() for b in p['boxes']]
        own = [b['mat'] for b in boxes]
        for name in OVERLAYS:
            # The old goat has a whole skin of its own, and the rest only what they change.
            self.decals = self.aged if name == 'old' else []
            for b, m in zip(boxes, own): b['mat'] = b.get('over', {}).get(name, m if name == 'old' else lambda s: None)
            self.path = f'{path}_{name}'
            super().draw()
            glow = ART / f'{self.path}_glow.png'
            if not Image.open(glow).getbbox(): glow.unlink()
        for b, m in zip(boxes, own): b['mat'] = m
        self.path, self.decals = path, decals

    def model(self):
        """And with it, the way to put her own horns on. They're out of sight from the start, so that nobody has to hide them."""
        java = super().model().replace('        super(root);\n    }\n\n', '        super(root);\n        named = root.createPartLookup();\n        findHorns();\n        findFamily();\n    }\n\n' + handy(self) + FAMILIAR % ', '.join(f'"{n}"' for n in FAMILY), 1)
        # All of it is nearly more than Java takes in one method, so her horns have one to themselves.
        cut = java.index('        PartDefinition hornsProngs = head')
        end = java.index('        return LayerDefinition.create', cut)
        java, mine, last = java[:cut], java[cut:end], java[end:]
        more = []
        for name, first in (('ownHorns', 'PartDefinition hornsProngs = '), ('elder', 'PartDefinition elderBeard = '), ('quilt', 'PartDefinition quilt = '), ('ripe', 'earTipLeft.addOrReplaceChild("ripe_')):
            more.append([name, mine.index('        ' + first)])
        for (name, a), b in zip(more, [m[1] for m in more[1:]] + [len(mine)]):
            has = set(re.findall(r'PartDefinition (\w+) =', mine[a:b]))
            needs = [v for v in dict.fromkeys(re.findall(r'(\w+)\.addOrReplaceChild', mine[a:b])) if v not in has]
            java += f'        {name}({", ".join(needs)});\n'
            last = last[:last.rindex('}')] + f'\n    private static void {name}({", ".join("PartDefinition " + v for v in needs)}) {{\n' + mine[a:b] + '    }\n}\n'
        return java + last

    def animations(self):
        """Each movement in a method of its own: together they are more than Java takes in one go."""
        def own(m):
            word = m[1].title().replace('_', '')
            return f'    public static final AnimationDefinition {m[1]} = of{word}();\n\n    private static AnimationDefinition of{word}() {{\n        return {m[2]}\n    }}\n'
        return re.sub(r'    public static final AnimationDefinition (\w+) = (AnimationDefinition\.Builder.*?\.build\(\);)\n', own, super().animations(), flags=re.S)


def curls(ramp, base=3.0, much=1.15):
    """Tight wool: rows of curls, each lit on its shoulder and dark in its eye."""
    curl = ((0.7, 1.5, 0.2), (1.0, -0.9, -0.3), (-0.2, -0.7, -1.4))

    def at(s):
        i = s.round if s.face not in ('top', 'bottom') else s.x + 1
        row = s.y // 3
        t = base + 0.8 * s.light + much * curl[s.y % 3][(i + row * 2 + s.box['n']) % 3] + 0.7 * s.noise(s.X, s.Y, s.Z, 4)
        # Its edges are lighter, so that it has an outline on dark ground.
        if s.edge and s.face != 'bottom': t = max(t, base + 0.6) + 0.5
        return pick(ramp, t + s.r.uniform(-0.25, 0.25))
    return at


def make():
    g = Marked('GoatKid', 'garden/goat/garden_goat_kid', seed=613, note='It wants what happened to you.')
    g.thin = 0.12
    wool = curls(FLEECE)
    hair = fur(FACE, base=2.5, shag=0.5)

    def face(p):
        return pick(FACE, 4.2 + p.r.uniform(-0.5, 0.5)) if p.edge and p.face != 'bottom' else hair(p)

    snout = skin(MUZZLE, base=2.7, rough=0.2)

    def muzzle(p):
        """Its rim is just bright enough to be made out in the dark."""
        c = snout(p)
        return (c, tuple(int(v * 0.72) for v in c)) if p.edge and p.face in ('front', 'left', 'right') else c

    def slick(p):
        """Wet through: no curl left in it, only streaks, with a pale line where the water stood and everything darker below."""
        i = p.round if p.face not in ('top', 'bottom') else p.x + 3
        line = -2 + 0.9 * p.noise(p.X, 0, p.Z, 2.5)
        if p.box['size'][1] > 2 and p.face not in ('top', 'bottom') and abs(p.Y - line) < 0.9: return pick(CRUST, 1.4 + p.r.uniform(-0.6, 0.6))
        t = 1.9 + 0.8 * p.light + 0.8 * p.noise(i * 1.5, p.y * 0.2, p.box['n'], 1.5) - (1.1 if p.Y > line and p.box['size'][1] > 2 else 0)
        if i % 4 == 1 and p.face != 'bottom': t += 1.4
        return pick(WATER, t + p.r.uniform(-0.2, 0.2))

    def sculk(p):
        """Specks that keep still. Nothing on it flashes."""
        if p.r.random() < 0.17: return pick(TEAL, p.r.uniform(0, 2)), True
        return pick(SCULK, 1.6 + 0.6 * p.light + 1.2 * p.noise(p.X, p.Y, p.Z, 2.5))

    def moss(p):
        if p.noise(p.X + 9, p.Y, p.Z, 3) + (0.5 if p.face == 'top' else 0.12) < 0: return None
        return pick(MOSS, 1.7 + 0.7 * p.light + 1.3 * p.noise(p.X, p.Y, p.Z, 1.6) + p.r.uniform(-0.4, 0.4))

    wine = curls(WINE, base=1.8, much=0.8)
    # On the chest: a hand of flame, as a smith would cut it.
    mark = ('..bb..', '.bBb.b', 'bBWBbb', '.bBWb.', '..bb..')

    def branded(p):
        ch = mark[p.y][p.x] if p.face == 'front' and p.w == 6 and p.h == 5 else '.'
        return wine(p) if ch == '.' else (BRAND['bBW'.index(ch)], True)

    def tide(p):
        return pick(CRUST, 1.6 + p.r.uniform(-0.8, 0.8)) if p.face not in ('top', 'bottom') and p.y >= p.h - 1 - (p.round % 3 == 0) else pick(SLICK, 1 + p.light) if p.face == 'bottom' else None

    def aged(p):
        """Going grey from the outside in, and not evenly."""
        return curls(AGED, base=3.2 + 1.5 * p.noise(p.X, p.Y, p.Z, 3.5) + (0.9 if p.face == 'top' else 0), much=0.9)(p)

    drained = curls(ASH, base=3, much=0.9)

    def quartered(p):
        """A quarter of it to each of the four: russet and citrine before, olive and black behind, and sewn together with white."""
        if p.box['size'][0] > 1:
            if p.face in ('front', 'back', 'top', 'bottom') and 0 <= p.X < 1: return pick(CREAM, 2.8 + p.r.uniform(-0.5, 0.5)) if (p.x if p.face in ('left', 'right') else p.y) % 3 != 2 else QUARTERS[3][1]
        before = p.box['at'][2] < -5 if p.box['size'][2] <= 2 else p.Z < -3.5
        if p.box['size'][2] > 2 and p.face in ('left', 'right', 'top', 'bottom') and -4 <= p.Z < -3: return pick(CREAM, 2.8 + p.r.uniform(-0.5, 0.5)) if (p.y + p.x) % 3 != 2 else QUARTERS[3][1]
        return curls(QUARTERS[(0 if p.X >= 0 else 2) if before else (1 if p.X >= 0 else 3)], base=2.6, much=0.8)(p)

    cold = curls(FROST, base=2.7, much=0.8)
    burnt = {'grow': 0.05, 'over': {'burned': ember(curls(CHAR, base=1.6, much=0.7), EMBER, much=0.55, size=2.6), 'drowned': slick, 'frozen': cold, 'sculked': sculk, 'chesed': moss, 'gevurah': branded, 'daat': drained, 'malkuth': quartered, 'old': aged}}
    belly = {**burnt, 'over': {**burnt['over'], 'binah': tide}}

    def leg(p):
        if p.face == 'bottom' or p.y >= p.h - 1: return pick(HOOF, 1.4 + 0.5 * p.light + p.r.uniform(-0.4, 0.4))
        return pick(FACE, 2.2 + p.light - 0.25 * p.y + p.r.uniform(-0.4, 0.4))

    def stocking(p):
        """Cobweb: threads round it and down it, thick at the top."""
        if p.face == 'bottom' or p.y >= p.h - 1: return None
        return pick(WEB, 2 + p.r.uniform(-0.5, 0.5)) if (p.round + p.y) % 3 == 0 or p.y == 3 else None

    def salted(p):
        """Black to the knee with the sea, if it had a knee, and the line that the sea left."""
        if p.face == 'top': return None
        if p.face == 'bottom': return SLICK[0]
        if p.y == 1 or p.y == 2 and p.round % 3 == 0: return pick(CRUST, 1.6 + p.r.uniform(-0.6, 0.6))
        return pick(SLICK, 4.6 if p.round % 4 == 1 else 1.4 + p.r.uniform(-0.4, 0.4)) if p.y > 1 else None

    def drained_face(p):
        return pick(ASH_FACE, 2.4 + 0.8 * p.light + (1.5 if p.edge and p.face != 'bottom' else 0) + 0.6 * p.noise(p.X, p.Y, p.Z, 3) + p.r.uniform(-0.3, 0.3))

    def drained_leg(p):
        return None if p.y >= p.h - 1 or p.face == 'bottom' else pick(ASH_FACE, 2 + p.light + p.r.uniform(-0.4, 0.4))

    def drained_ear(p):
        return None if p.face == 'front' and 0 < p.y < p.h - 1 else pick(ASH_FACE, 3 + 0.6 * p.light + p.r.uniform(-0.4, 0.4))

    def old_leg(p):
        if p.face == 'bottom' or p.y >= p.h - 1: return pick(HOOF, 0.8 + p.r.uniform(-0.4, 0.4))
        return pick(AGED_FACE, 1.6 + 0.8 * p.y + p.r.uniform(-0.5, 0.5))

    def old_face(p):
        """Dark round the eyes and pale again below them."""
        if p.face == 'front': return pick(AGED_FACE, (4.4, 4.2, 4, 3.8, 4.2, 4.9)[min(5, p.y)] + p.r.uniform(-0.5, 0.5))
        return pick(AGED_FACE, 2.5 + 0.8 * p.light + 1.2 * p.noise(p.X, p.Y, p.Z, 2.5) + (0.8 if p.edge else 0))

    def old_muzzle(p):
        c = pick(AGED_FACE, 5.2 + 0.4 * p.light + p.r.uniform(-0.7, 0.7))
        return (c, tuple(int(v * 0.55) for v in c)) if p.edge and p.face in ('front', 'left', 'right') else c

    def old_ear(p):
        if p.face == 'front' and 0 < p.y < p.h - 1: return pick(EAR, 0.8 - 0.1 * p.x + p.r.uniform(-0.4, 0.4))
        return pick(AGED_FACE, 3.6 + 0.6 * p.light + p.r.uniform(-0.8, 0.8))

    def ear(p):
        if p.face == 'front' and 0 < p.y < p.h - 1:
            c = pick(EAR, 2.2 - 0.2 * p.x + p.r.uniform(-0.4, 0.4))
            return c, tuple(int(v * 0.66) for v in c)
        return pick(FACE, 3 + 0.6 * p.light + p.r.uniform(-0.4, 0.4))

    def tail(p):
        return pick(WHITE, 0.9 + 0.5 * p.light + p.r.uniform(-0.6, 0.6)) if p.face == 'back' or p.face == 'top' or p.y == 0 else wool(p)

    def blanket(p):
        """Three bands, for its owner's colours, and a hem of undyed wool that shows it up on grass or on its own black back."""
        if p.face == 'bottom': return None
        if p.y == p.h - 1 and p.face != 'top': return None if p.x % 2 else pick(CREAM, 2.6 + p.r.uniform(-0.4, 0.4))
        return pick(WOOL, 3.3 + (0.7 if p.y % 2 else -0.3) + (0.4 if p.face in ('left', 'right') else 0) + p.r.uniform(-0.3, 0.3))

    def band(n):
        """One of the three bands. It keeps the weave, so that a tint over it still looks like cloth."""
        def at(p):
            z = {'front': 0, 'back': 5}.get(p.face, math.floor(p.Z - p.box['at'][2]))
            return blanket(p) if z // 2 == n and (p.y < p.h - 1 or p.face == 'top') else None
        return at

    def red(p): return pick(RED, 1.8 + 0.5 * p.light + p.r.uniform(-0.6, 0.6))

    def soot(p):
        """Frizz: every hair its own way, and pale where the blast turned it to ash."""
        t = 2.5 + 0.9 * p.light + p.r.uniform(-1.3, 1.3) + 0.9 * p.noise(p.X, p.Y, p.Z, 3)
        if p.edge and p.r.random() < 0.16: return None
        return pick(SOOT, t)

    horn_ = horn(HORN, ring=2, base=2.7)
    plume = feathers(WHITE, base=3.9, w=2, h=2)
    gold = metal(GOLD, base=1.7)

    g.part('body', None, (0, 24, 0))
    # Everything but the back legs hangs from its hips, so that it can rear.
    g.part('trunk', 'body', (0, -6, 3.5),
           (-3.5, -5, -8, 7, 7, 9, wool, burnt), (-4, -4, -7.4, 8, 5, 8, wool, burnt), (-2.5, -5.8, -7.2, 5, 1, 8, wool, burnt),
           (-2.5, -4, 0.6, 5, 5, 1, wool, burnt), (-3, -4.2, -8.8, 6, 5, 2, wool, burnt), (-3, 1.4, -6.6, 6, 1, 6, wool, belly))
    g.part('blanket', 'trunk', (0, 0, -3.5), (-4, -6, -3, 8, 5, 6, blanket, {'grow': 0.3, 'over': {'band_front': band(0), 'band_middle': band(1), 'band_back': band(2)}}))
    g.part('tail', 'trunk', (0, -3.6, 1), (-1, -3, -0.4, 2, 3, 2, tail, burnt), rot=(-32, 0, 0))
    for n in LEGS:
        k, before = 1 if n.endswith('left') else -1, n.startswith('front')
        hue = QUARTERS[(0 if k > 0 else 2) if before else (1 if k > 0 else 3)]
        dyed = lambda p, hue=hue: None if p.face == 'bottom' or p.y >= p.h - 1 else pick(CREAM, 2.8) if p.y == 3 and p.round % 2 else pick(hue, 2.2 + p.light + p.r.uniform(-0.5, 0.5))
        g.part(f'leg_{n}', 'trunk' if before else 'body', (2.2 * k, 1, -6.4) if before else (2.2 * k, -5, 3), (-1, 0, -1, 2, 5, 2, leg, {'over': {'webbed': stocking, 'binah': salted, 'daat': drained_leg, 'malkuth': dyed, 'old': old_leg}}))

    g.part('head', 'trunk', (0, -4, -7.5), (-4, -5, -5, 8, 6, 6, face, {'over': {'daat': drained_face, 'old': old_face}}), (-1.5, -5.9, -5.5, 3, 3, 2, wool, burnt), (-3, -5.6, -1.2, 6, 1, 3, wool, burnt),
           (-2, -0.9, -7.2, 4, 2, 3, muzzle, {'over': {'old': old_muzzle}}))
    g.paint('head', 3, 'front', 0, 0, ['nppn', 'd..d'], {'n': (66, 40, 46), 'p': MUZZLE[4], 'd': (112, 78, 84)})
    g.paint('head', 3, 'left', 0, 0, ['...', '.d.'], {'d': (112, 78, 84)})
    g.paint('head', 3, 'right', 0, 0, ['...', '.d.'], {'d': (112, 78, 84)})
    g.part('jaw', 'head', (0, 1, -4.6), (-1.5, 0.05, -2.2, 3, 1, 3, skin(MUZZLE, base=1.2, rough=0.3), {'over': {'old': old_muzzle}}))
    # Kept inside its mouth. Slide it forward to stick it out.
    g.part('tongue', 'head', (0, 0.4, -4.6), (-1, -0.2, -2.4, 2, 1, 3, lambda p: pick(TONGUE, 1.3 + p.light * 0.6 + p.r.uniform(-0.3, 0.3))))
    g.both('ear', 'head', (3.7, -3.4, -1.4), (0, -1.2, -0.5, 4, 3, 1, ear, {'over': {'daat': drained_ear, 'old': old_ear}}), rot=(0, 12, 4))
    g.both('ear_tip', 'ear_{}', (3.8, -1.2, 0), (0, 0, -0.5, 4, 3, 1, ear, {'grow': 0.04, 'over': {'daat': drained_ear, 'old': old_ear}}), rot=(0, 0, 38))
    gold_eye = lit(flat((246, 218, 112)))
    g.both('eye', 'head', (2.6, -1.9, -4), (-1.5, -2, -1.4, 4, 4, 2, gold_eye))
    for side, looks in (('left', ('LLLy', 'yWdy', 'bddb', 'yyoo')), ('right', ('yLLL', 'yWdy', 'bddb', 'ooyy'))):
        g.paint(f'eye_{side}', 0, 'front', 0, 0, looks, {'L': (255, 243, 178), 'y': (246, 218, 112), 'o': (214, 168, 66), 'd': (18, 14, 20), 'W': (255, 255, 255), 'b': (146, 98, 40)}, 'LyoWb')
        g.paint(f'eye_{side}', 0, side, 0, 0, ['yy', 'yy', 'by' if side == 'left' else 'yb', 'oo'], {'b': (146, 98, 40), 'y': (246, 218, 112), 'o': (200, 152, 58), 'd': (18, 14, 20)}, 'yob')

    # Kept inside its skull. SHUT brings them out over the eyes.
    def lid(p):
        # The lashes are pale, or a shut eye would be black on black.
        return HOOF[2] if p.y == p.h - 1 and p.face not in ('top', 'bottom') else pick(FACE, 3.5 + p.r.uniform(-0.3, 0.3))
    g.both('lid', 'head', (2.1, -1.9, -2.8), (-2.3, -2, -1.4, 4, 4, 2, lid, {'grow': 0.12, 'over': {'old': lambda p: AGED_FACE[5] if p.y == p.h - 1 else pick(AGED_FACE, 4.4 + p.r.uniform(-0.4, 0.4))}}))

    # ---- Horns ----
    both = lambda *bs: [b for x, y, z, w, h, d, m in bs for b in ((x, y, z, w, h, d, m), (-x - w, y, z, w, h, d, m))]
    g.part('horns_buds', 'head', (0, -5, -2.4))
    g.both('bud', 'horns_buds', (1.6, 0, 0), (-1, -1.9, -1, 2, 2, 2, horn_), (-0.4, -2.9, -0.2, 1, 1, 1, flat(HORN[4])))
    g.part('horns_grown', 'head', (0, -5, -2.4))
    g.both('grown', 'horns_grown', (1.6, 0.2, 0), (-1, -3, -1, 2, 3, 2, horn_), rot=(-10, 0, 10))
    g.both('grown_bend', 'grown_{}', (0, -2.7, 0), (-1, -3, -1, 2, 3, 2, horn(HORN, ring=2, base=3.1), {'grow': -0.15}), rot=(-38, 0, 8))
    g.both('grown_tip', 'grown_bend_{}', (0, -2.6, 0), (-0.5, -3, -0.5, 1, 3, 1, flat(HORN[4], 6)), rot=(-42, 0, 8))
    g.part('mark_struck', 'head', (0, -5, -2.4))
    burnt_horn = lambda p: pick(SCORCH, 0.6 - 0.42 * p.Y + p.r.uniform(-0.5, 0.5))
    tip = lambda p: pick(SCORCH, 3.4 - 0.3 * p.Y + p.r.uniform(-0.4, 0.4))
    spark = lit(lambda p: SPARK[2] if not p.edge else SPARK[p.r.randint(0, 1)])
    # Forked as lightning is: out, back in, and out again.
    g.both('struck', 'mark_struck', (1.6, 0.2, 0), (-1, -4, -1, 2, 4, 2, burnt_horn), rot=(0, 0, 24))
    g.both('struck_up', 'struck_{}', (0, -3.6, 0), (-0.5, -5, -0.5, 1, 5, 1, tip), (-0.5, -6.6, -0.5, 1, 2, 1, spark, {'grow': 0.25}), rot=(0, 0, -34))
    g.both('struck_out', 'struck_{}', (0.4, -2.6, 0), (-0.5, -4, -0.5, 1, 4, 1, tip), (-0.5, -5.6, -0.5, 1, 2, 1, spark, {'grow': 0.25}), rot=(0, 0, 46))
    # One right through, and the feathered half of another, snapped off short.
    dim = lambda c: (c, (*c, 176))
    quill = lambda p: dim((236, 44, 36) if (p.x if p.w > 2 else p.y) % 3 == 1 else (255, 255, 255))
    shaft = wood(hexes('7a5630 a47a48 c89c62'), along='x')
    g.part('mark_shot', 'head', (-0.6, -8, -2.6), (-7, -0.5, -0.5, 14, 1, 1, shaft, {'grow': 0.3}), (-10, -2.5, -0.5, 6, 5, 1, lambda p: quill(p) if p.face in ('front', 'back') and not (p.x == 5 and p.y in (0, 4) or p.x == 0 and p.y == 2) else None, {'grow': -0.1}),
           (-10, -0.5, -2.5, 6, 1, 5, lambda p: quill(p) if p.face in ('top', 'bottom') and not (p.x == 5 and p.y in (0, 4)) else None, {'grow': -0.1}), (7, -1.5, -1, 2, 3, 2, iron(hexes('7e848a a3a9ae ced3d6 eef2f4'))), (9, -0.5, -0.5, 1, 1, 1, flat((238, 242, 244))), rot=(0, -24, 13))
    g.part('shot_stub', 'mark_shot', (3, 0.6, 0.4), (-0.5, -5, -0.5, 1, 6, 1, wood(hexes('7a5630 a47a48 c89c62')), {'grow': 0.3}), (-2.5, -7.6, -0.5, 5, 4, 1, lambda p: quill(p) if p.face in ('front', 'back') and not (p.y == 3 and p.x in (0, 4)) else None, {'grow': -0.1}),
           (-0.5, -7.6, -2.5, 1, 4, 5, lambda p: quill(p) if p.face in ('left', 'right') and not (p.y == 3 and p.x in (0, 4)) else None, {'grow': -0.1}), rot=(-16, 20, 16))
    # The thread sits at the foot of whichever horn is there.
    g.part('thread', 'head', (1.6, -5.2, -2.4), (-1, -0.6, -1, 2, 1, 2, red, {'grow': 0.32}), (1.1, -0.9, -0.4, 2, 1, 1, red))
    g.part('thread_end', 'thread', (2.75, 0, 0.17), (-0.5, 0, -0.5, 1, 3, 1, red), rot=(0, 0, -14))
    g.part('bead', 'thread', (2.9, 0.9, 0.2), (-1, -0.4, -1, 2, 2, 2, gold))
    # One for each stranger, down the loose end, and it swings from the middle as well as the top. They're white, for the renderer to tint.
    def bead(p): return pick(WHITE, 3.4 + 0.7 * p.light)
    g.part('thread_low', 'thread_end', (0, 5.6, 0))
    for n in range(7):
        low = n > 2
        g.part(f'bead_{n + 1}', 'thread_low' if low else 'thread_end', (0, 2.4 + 1.25 * n - (5.6 if low else 0), 0), (-0.5, -0.5, -0.5, 1, 1, 1, bead, {'grow': 0.28 if n % 2 == 0 else 0}))

    # ---- Fleece ----
    # The blanket holds it in, so it stands out before and behind.
    g.part('mark_blasted', 'trunk', (0, 0, 0), (-5, -7, -9.6, 10, 9, 3, soot), (-6, -5.6, -9, 12, 6, 2, soot), (-5, -7, -0.4, 10, 9, 3, soot), (-6, -5.6, 0, 12, 6, 2, soot), (-4, -5.6, 2, 8, 7, 2, soot),
           (-4.6, -0.4, -6.8, 9, 3, 7, soot))
    g.part('mark_blasted_head', 'head', (0, -5, 0), (-4.5, -3.4, -1.2, 9, 6, 4, soot), (-3, -4.8, -0.8, 6, 2, 3, soot), (-5.3, -2, -0.6, 11, 4, 3, soot))
    g.part('mark_blasted_tail', 'tail', (0, -2, 0.6), (-2, -2.4, -2, 4, 4, 4, soot))

    # Inside it, every one, until BRISTLE brings them out: its fleece on end.
    hairs = [(x, -2.6, z, 1, 2, 1) for x, z in ((-2.8, -3), (-0.5, -3.4), (1.8, -3), (-2.8, 2), (-0.5, 2.6), (1.8, 2), (-1.6, 3), (0.7, -3.2))] + [(x, 0.6, z, 1, 2, 1) for x, z in ((-2.6, -2.8), (1.6, -1), (-2.4, 0.4), (1.8, 2.2), (-0.6, -2.6), (-0.2, 1.6))]
    hairs += [(x, y, z, 2, 1, 1) for x in (-3.3, 1.3) for y, z in ((-1.6, -3.2), (0.2, -2.4), (1.2, -0.6), (0.6, 1.2), (-1.4, 2.4), (1, 2.6))] + [(x, y, z, 1, 1, 2) for z in (-4.1, 2.1) for x, y in ((-2.4, -1.4), (-0.6, -0.4), (1.4, -1.6), (-1.6, 1), (0.8, 1.2))]
    g.part('bristles', 'trunk', (0, -1.6, -3.5), *[(*h, wool, {**burnt, 'grow': -0.22, 'share': f'hair{h[3]}{h[4]}{h[5]}'}) for h in hairs])

    # ---- Legs ----
    for n in LEGS:
        k = 1 if n.endswith('left') else -1
        # A cuff of down, and a wing that sweeps out and up behind it.
        g.part(f'mark_fell_{n}', f'leg_{n}', (0, 2, 0), (-1.5, -0.2, -1.5, 3, 2, 3, plume))
        g.part(f'fell_wing_{n}', f'mark_fell_{n}', (1.4 * k, 0.4, 0.2), (-0.5, -0.4, -1, 1, 2, 3, plume), (-0.45, -1.6, -0.2, 1, 2, 4, plume), (-0.4, -2.6, 1.4, 1, 1, 4, flat(WHITE[4], 4)), rot=(12, 48 * k, 0))
    # It went through somebody's web and took it along: wound round every leg, strung from one to the next, and a torn piece of it out behind.
    silk = lambda p: pick(WEB, 2.3 + 0.6 * p.light + p.r.uniform(-0.5, 0.5))
    wound = lambda p: None if p.face in ('top', 'bottom') or (p.round + 2 * p.y) % 4 == 0 else silk(p)

    def torn(name, up, at, rot, long, fans, step, rings):
        """A slice of a web, seen from its middle: threads out, and threads across."""
        g.part(name, up, at, rot=rot)
        for i in range(fans):
            reach = long - (i * 2) % 3
            g.part(f'{name}_out_{i}', name, (0, 0, 0), (-0.5, -0.5, -0.3, 1, 1, reach, silk, {'grow': -0.22}), rot=(-step * i, 0, 0))
            if i == fans - 1: break
            for k, far in enumerate(rings):
                a, b = math.radians(step * i), math.radians(step * (i + 1))
                # They sag towards the middle, as they do.
                y0, z0, y1, z1 = far * math.sin(a), far * math.cos(a), far * 0.96 * math.sin(b), far * 0.96 * math.cos(b)
                g.part(f'{name}_across_{i}_{k}', name, (0, y0, z0), (-0.5, -0.5, 0, 1, 1, max(1, round(math.hypot(y1 - y0, z1 - z0))), silk, {'grow': -0.26}), rot=(-math.degrees(math.atan2(y1 - y0, z1 - z0)), 0, 0))
    g.part('mark_webbed', 'trunk', (0, 0, 0), (-3, 3.4, -6.9, 6, 1, 1, silk, {'grow': -0.24}), (-3, 5, 0.6, 6, 1, 1, silk, {'grow': -0.24}), *[(x, y, -6, 1, 1, 7, silk, {'grow': -0.24}) for x, y in ((2.3, 3.2), (-3.3, 4.4))])
    torn('web_behind', 'mark_webbed', (2.2, -3.6, 0.6), (4, 26, 0), 11, 4, -26, (3.6, 6.4, 9.2))
    # And whoever made it, still holding on.
    g.part('web_spider', 'web_behind', (0, 0.6, 10), (-0.5, -1, -0.5, 1, 4, 1, silk, {'grow': -0.28}), (-1, 2.4, -1, 2, 2, 2, flat((44, 40, 50))), (-2, 2.9, -0.5, 4, 1, 1, flat((44, 40, 50)), {'grow': -0.1}), (-0.5, 2.9, -2, 1, 1, 4, flat((44, 40, 50)), {'grow': -0.1}))
    for i, n in enumerate(LEGS):
        g.part(f'mark_webbed_{n}', f'leg_{n}', (0, 0, 0), (-1.5, 1 + i % 2, -1.5, 3, 2, 3, wound, {'grow': 0.12}))
    torn('web_before', 'mark_webbed_front_right', (-1.2, 0.8, 0), (0, -72, 0), 6, 3, -34, (2.6, 4.6))

    # ---- Eyes ----
    ring = {'L': LAMP[2], 'l': LAMP[1], 'e': LAMP[0], 'd': (40, 30, 34), 'g': SWIRL[2], 'G': SWIRL[3], 'k': SWIRL[0], 'm': SWIRL[1]}
    for side in ('left', 'right'):
        x = -1.55 if side == 'left' else -2.45
        # Lamps, with a few beams off the outer side of each, and hardly any pupil.
        k = 1 if side == 'left' else -1
        beam = lit(flat(LAMP[1]))
        g.part(f'mark_dark_{side}', f'eye_{side}', (0, 0, 0), (x, -2.2, -2, 4, 4, 3, lit(flat(LAMP[1]))), *[(k * bx - w / 2, by, -1.5, w, h, 1, beam) for bx, by, w, h in ((0, -4.1, 1, 2), (2.8, -3.1, 1, 1), (3.7, -4, 1, 1), (3.3, -0.7, 2, 1), (2.8, 1.7, 1, 1), (3.7, 2.6, 1, 1))])
        g.paint(f'mark_dark_{side}', 0, 'front', 0, 0, ['lLLl', 'LLLL', 'LddL', 'lLLl'], ring, 'Lle')
        # Discs, so that each can be turned slowly about its middle. One is bigger than the other.
        rows = ['_ggg_', 'gYYYg', 'gYgYg', 'gYggg', '_YYY_'] if side == 'left' else ['_ggg_', 'gYYYg', 'gYgYg', 'gggYg', '_YYY_']
        rim = lambda p: 0 < (p.y if p.face in ('left', 'right') else p.x) < 4
        g.part(f'mark_dizzy_{side}', f'eye_{side}', ((0.6, -0.1, -2.1) if side == 'left' else (-0.5, 0.2, -2)), (-2.5, -2.5, -0.5 if side == 'left' else -1, 5, 5, 1 if side == 'left' else 2, lambda p: (SWIRL[2], True) if p.face in ('front', 'back') or rim(p) else None, {} if side == 'left' else {'grow': -0.4}))
        g.paint(f'mark_dizzy_{side}', 0, 'front', 0, 0, rows, {'g': (24, 96, 60), 'Y': (222, 255, 190)}, 'gY')
        # Eyes bigger than its stomach, and all stars.
        g.part(f'mark_hungry_{side}', f'eye_{side}', (0, 0, 0), (-1.6 if side == 'left' else -3.4, -2.8, -2.1, 5, 5, 3, lit(flat((255, 226, 150)))))
        stars = ['LLLLL', 'LWkkL', 'LkkkL', 'LkkWL', 'lLLLl']
        g.paint(f'mark_hungry_{side}', 0, 'front', 0, 0, stars, {'l': (226, 160, 84), 'L': (255, 236, 176), 'W': (255, 255, 255), 'k': (24, 14, 20)}, 'lLW')
        g.paint(f'mark_hungry_{side}', 0, side, 0, 0, ['lll', 'LLl', 'LLl', 'LLl', 'lll'], {'l': (226, 160, 84), 'L': (255, 226, 150)}, 'lL')
    more_horns(g, both)
    last_marks(g)
    more_fleece(g)
    laden(g)
    old_age(g)
    own_horns(g)
    elder(g)
    quilt(g)
    ripening(g)
    moves(g)
    return g


def more_horns(g, both):
    h = horn(HORN, ring=2, base=2.4)
    # Somebody else's, by the size of them: right round, and nearly round again.
    g.part('mark_thrown', 'head', (0, -5, -2))
    g.both('thrown', 'mark_thrown', (1.4, 0.6, 0), (-2, -4, -2, 4, 5, 4, h), rot=(0, 0, 66))
    up, last = 'thrown_{}', 4
    for i, (w, long, turn) in enumerate(((4, 5, -28), (4, 5, -52), (3, 5, -52), (3, 5, -54), (2, 4, -56), (2, 4, -56), (1, 3, -44))):
        # Out from its head, and then round beside it.
        g.both(f'thrown_{i}', up, (0, 0.8 - last, 0), (-w / 2, -long, -w / 2, w, long, w, h if i < 6 else flat(HORN[4]), {'grow': 0.02 * i}), rot=(turn, 0, -58 if i == 0 else 5))
        up, last = f'thrown_{i}_{{}}', long

    def spiny(p):
        if (p.x + 2 * p.y) % 4 == 0 and p.r.random() < 0.3: return CREAM[3]
        return pick(CACTUS, 1.5 + 0.7 * p.light + (0.9 if p.x % 2 else -0.6) + p.r.uniform(-0.3, 0.3))
    spine = flat(CREAM[2])
    g.part('mark_pricked', 'head', (0, -5, -2.4))
    g.both('pricked', 'mark_pricked', (1.7, 0.3, 0), (-1.5, -4, -1.5, 3, 4, 3, spiny), (-1, -6.5, -1, 2, 3, 2, spiny), (1.2, -4, -0.5, 2, 1, 1, spiny), (2.2, -6, -0.5, 1, 3, 1, spiny), (-2.3, -5, -0.4, 1, 1, 1, spine, {'grow': -0.3}), (-0.4, -3.6, -2.3, 1, 1, 1, spine, {'grow': -0.3}), (-0.6, -5.4, 1.2, 1, 1, 1, spine, {'grow': -0.3}), (1.1, -1.9, -0.2, 1, 1, 1, spine, {'grow': -0.3}), rot=(-6, 0, 16))
    petal = lambda p: PETAL[2] if p.edge else PETAL[1]
    g.part('pricked_flower', 'pricked_right', (0, -6.5, 0), (-2.5, -0.8, -2.5, 5, 1, 5, lambda p: None if p.face in ('top', 'bottom') and p.x in (0, 4) and p.y in (0, 4) else petal(p)), (-1.5, -1.8, -1.5, 3, 1, 3, lambda p: PETAL[0] if p.edge else GOLD[3]))

    vein = lambda p: ((255, 214, 96), True) if abs(p.noise(p.X * 1.3, p.Y, p.Z * 1.3 + 5, 2.6)) < 0.13 else pick(CREAM, 2 + 0.6 * p.light + p.r.uniform(-0.3, 0.3))
    g.part('mark_tiferet', 'head', (0, -5, -2.4))
    g.both('tiferet', 'mark_tiferet', (1.7, 0.3, 0), (-1.5, -4, -1.5, 3, 4, 3, vein), rot=(-8, 0, 16))
    g.both('tiferet_bend', 'tiferet_{}', (0, -3.7, 0), (-1, -4, -1, 2, 4, 2, vein), rot=(-34, 0, 10))
    g.both('tiferet_tip', 'tiferet_bend_{}', (0, -3.7, 0), (-0.5, -4, -0.5, 1, 4, 1, vein), rot=(30, 0, -14))

    # A small one, off a bigger thing. The hub is its own part, so that it can look about while the rim goes round.
    fire = lit(lambda p: pick(EMBER, 1.8 + p.r.uniform(-0.8, 1.2)))
    hoop = ('..oOOOo..', '.O..s..O.', 'o...s...o', 'O...s...O', 'Osss.sssO', 'O...s...O', 'o...s...o', '.O..s..O.', '..oOOOo..')

    def rim(p):
        if p.face in ('front', 'back'):
            ch = hoop[p.y][p.x]
            return None if ch == '.' else (EMBER[{'o': 1, 'O': 2, 's': 2}[ch]], True)
        return (EMBER[1], True) if 2 <= (p.x if p.face in ('top', 'bottom') else p.y) <= 6 else None
    g.part('mark_wheel', 'head', (-5, -9.4, -2.9), rot=(0, 14, -10))
    g.part('wheel_rim', 'mark_wheel', (0, 0, 0), (-4.5, -4.5, -0.5, 9, 9, 1, rim), *[(x, y, -0.5, 1, 1, 1, fire) for x, y in ((-2.5, -5.5), (2, -5.4), (4.4, -2.5), (4.5, 1.6), (1.5, 4.5), (-2.4, 4.4), (-5.4, 1.5), (-5.5, -2.4))])
    g.part('wheel_eye', 'mark_wheel', (0, 0, 0), (-1.5, -1.5, -1, 3, 3, 2, lit(flat((255, 206, 56)))))
    g.paint('wheel_eye', 0, 'front', 0, 0, ['WGg', 'GkG', 'gGg'], {'W': (255, 248, 200), 'G': (255, 206, 56), 'g': (232, 160, 34), 'k': (22, 18, 14)}, 'WGg')


def more_fleece(g):
    weed = lambda p: pick(KELP, 1.5 + 0.6 * p.light + (0.8 if (p.x + p.y) % 3 == 0 else -0.2) + p.r.uniform(-0.4, 0.4))
    drop = flat(DROP[1])
    # Weed over its back and down to its knees on both sides, standing off it, with somebody's dinner and a star caught in it.
    ribbon = lambda x, y, z, h: (x, y, z, 1, h, 2, lambda p: None if p.y == p.h - 1 and p.x % 2 or p.w == 2 and p.y % 4 == 3 and p.x == (p.y // 4) % 2 else weed(p))
    g.part('mark_drowned', 'trunk', (0, 0, -4), (-4.6, -6.9, -1, 9, 1, 2, weed), (-4.4, -6.8, 2.6, 9, 1, 2, weed), (-1, -7.7, -2, 1, 1, 6, weed), (1.4, -7.7, -1, 1, 1, 4, weed),
           ribbon(4.5, -6.6, -1.4, 10), ribbon(4.2, -3, 4.6, 5), ribbon(4.6, -6.4, 2.8, 7), ribbon(-5.5, -6.6, -1, 8), ribbon(-5.2, -4, 4.6, 7), ribbon(-5.6, -6.4, 2.8, 10), ribbon(3.7, -4, -4.6, 6), ribbon(-4.7, -4, -4.6, 5))
    g.part('drowned_drip', 'mark_drowned', (0, 0, 0), *[(x, 2.4, z, 1, h, 1, drop, {'grow': 0.1}) for x, z, h in ((2.8, -2.4, 3), (-3.4, 1.2, 2), (0.4, 3.4, 3), (-1.6, -3.4, 2), (1.6, 0.6, 2), (-3, -1.6, 3), (3, 2.6, 2))])
    bone = flat((250, 246, 232), 6)
    g.part('drowned_bone', 'mark_drowned', (-0.6, -7.2, 2.4), (-0.5, -0.5, 0, 1, 1, 6, bone), *[(-0.5, -1.5 - (i == 1) * 0.5, z, 1, 3 + (i == 1), 1, bone, {'grow': -0.1}) for i, z in enumerate((0.4, 2.2, 4))], (-0.5, -1.5, 5.4, 1, 1, 2, bone), (-0.5, 0.5, 5.4, 1, 1, 2, bone), (-1, -1.2, -2, 2, 2, 2, bone), rot=(28, 24, 0))
    g.part('drowned_star', 'mark_drowned', (3.4, -7.2, -0.6), (-2.5, 0, -0.5, 5, 1, 1, flat(SHELL[1], 8)), (-0.5, 0, -2.5, 1, 1, 5, flat(SHELL[1], 8)), (-1, -0.4, -1, 2, 1, 2, flat(SHELL[2], 6)), rot=(-14, 20, 26))
    ice = lambda p: pick(FROST, 1.4 + 0.45 * p.y + 0.4 * p.light + p.r.uniform(-0.4, 0.4))
    snow = flat(FROST[4], 4)
    g.part('mark_frozen', 'trunk', (0, 0, 0), *[(x, 1.8, z, 1, h, 1, ice, {'grow': -0.05}) for x, z, h in ((-3.2, -5, 2), (-2.4, -2.6, 3), (2.4, -4, 3), (1.9, -1, 2), (-1.6, -0.4, 2))], (-2, -6.6, -0.4, 4, 1, 2, snow))
    g.part('mark_frozen_beard', 'jaw', (0, 1, -1), (-1.5, 0, -1, 3, 2, 2, ice), (-1.6, 1.8, -0.8, 1, 3, 1, ice), (-0.4, 1.8, -0.9, 1, 5, 1, ice), (0.8, 1.8, -0.6, 1, 2, 1, ice))
    # No two of a pair.
    for i, n in enumerate(LEGS):
        # What the sea left: a ledge of salt round each leg, and lumps and drips off it, no two legs alike.
        salt = lambda p: pick(CRUST, 1.5 + 0.5 * p.light + p.r.uniform(-0.6, 0.6))
        k = (1, -1, 1, -1)[i]
        g.part(f'mark_binah_{n}', f'leg_{n}', (0, 0, 0), (-1.5, 0.7, -1.5, 3, 1, 3, salt, {'grow': 0.2}), (0.9 * k - 0.5, 1.6, -1.9, 1, (3, 2, 2, 3)[i], 1, salt), (1.5 * k - 0.5, 1.6, (0.4, -0.9, 0.8, -0.2)[i], 1, (2, 3, 3, 2)[i], 1, salt),
               (-1.1 * k - 0.5, 1.6, 1, 1, (1, 2, 2, 1)[i], 1, salt), (1.2 * k - 1, -0.4, (-1.6, 0.2, -0.4, -1.2)[i], 2, 2, 2, salt, {'grow': -0.3}))

        def shin(p, ramp=ROT[i], i=i):
            """Somebody's patches, sewn on by somebody else: two cloths, a dark seam, and thread over it."""
            if p.face in ('top', 'bottom'): return pick(ramp, 1)
            if p.y == 1: return (250, 240, 214) if (p.round + i) % 2 else (30, 34, 26)
            return pick(ramp if p.y > 1 else ROT[(i + 1) % 4], 2.3 + (0.6 if p.edge else 0) + p.r.uniform(-0.6, 0.6))
        high = (3, 4, 4, 3)[i]
        thread = flat((250, 240, 214), 4)
        g.part(f'mark_mauled_{n}', f'leg_{n}', (0, 0, 0), (-2, 4.1 - high, -2, 4, high, 4, shin, {'grow': -0.1}), (1.3 * k - 1, 2.9 - high, -1, 2, 2, 2, shin),
               *[(x, 4.6 - high, z, 1, 2, 1, thread, {'grow': -0.22}) for x, z in ((-1.6, -2.4), (0.6, -2.4), (1.7 * k - 0.5, -1.5), (1.7 * k - 0.5, 0.7))])
    turf = lambda p: pick(MOSS, 1.9 + 0.8 * p.light + p.r.uniform(-0.8, 0.8))
    g.part('mark_chesed', 'trunk', (0, 0, 0), (-2.6, -6.8, -0.4, 4, 2, 2, turf), (1.4, -5.4, -8, 3, 2, 2, turf), (-4.8, -2, -8.4, 2, 3, 2, turf), (3.4, -0.6, -0.8, 2, 3, 2, turf), (-4.8, 0, -3.4, 1, 3, 3, turf), (-1.2, -8.4, 0.2, 1, 2, 1, flat(MOSS[3])), (-1.7, -9.2, -0.3, 2, 1, 2, flat((246, 240, 250))))
    # Not fixed to its back: it hangs where it likes, a little behind.
    puff = lambda p: pick(CLOUD, 2.4 + 0.7 * p.light - 0.25 * p.y + p.r.uniform(-0.3, 0.3))
    g.part('cloud', None, (0, 3.5, 3), (-4, -2, -2.5, 8, 2, 5, puff), (-2.5, -3.5, -2, 5, 2, 4, puff), (-5, -1.4, -1.5, 10, 1, 3, puff), (0.4, -4.2, -0.8, 2, 1, 2, puff))
    streak = lambda p: DROP[1] if p.face in ('front', 'back', 'left', 'right') and (p.y + p.box['n']) % 4 < 3 else None
    g.part('cloud_rain', 'cloud', (0, 0.4, 0), *[(x, 0, z, 1, 6, 1, streak, {'grow': -0.28}) for x, z in ((-3.6, -1.6), (-1.4, 0.8), (0.6, -1.4), (2.6, 0.6))])
    # In the middle of its forehead, on end.
    g.part('mark_chokmah', 'head', (0, -5, -5.4), (-2, -2.5, -0.7, 4, 5, 1, lit(flat(THIRD[2]))))
    g.paint('mark_chokmah', 0, 'front', 0, 0, ['_vv_', 'vWpv', 'WpkW', 'vppv', '_vv_'], {'v': THIRD[1], 'W': (255, 255, 255), 'p': THIRD[0], 'k': (20, 8, 40)}, 'vWp')
    for side in ('left', 'right', 'top', 'bottom'):
        n = 5 if side in ('left', 'right') else 1
        g.paint('mark_chokmah', 0, side, 0, 0, ['_'] + ['v'] * 3 + ['_'] if n == 5 else ['_vv_'], {'v': THIRD[1]}, 'v')
    # The light that comes into it when somebody looks at a perch. It lies in the pupil, and keeps still.
    glint = lambda p: ((255, 214, 92), True) if p.face == 'front' and (p.x == 1 or p.y == 1) else None
    g.part('chokmah_speck', 'mark_chokmah', (0.5, 0, -0.95), (-1.5, -1.5, 0, 3, 3, 1, glint, {'grow': -0.2}), (-0.5, -0.5, -0.4, 1, 1, 1, lit(flat((255, 252, 224)))))


PHASES = {0: '#####', 1: '####.', 2: '##+..', 3: '#+...', 4: '.....', 5: '...+#', 6: '..+##', 7: '.####'}


def last_marks(g):
    """The marks of Netzach, Hod and Yesod."""
    stem = lambda p: pick(BRAMBLE, 1.7 + 0.8 * p.light + (0.9 if (p.y + p.round) % 3 == 0 else -0.3) + p.r.uniform(-0.3, 0.3))
    thorn = flat(BRAMBLE[4], 6)
    g.part('mark_netzach', 'head', (0, -5, -2.4))
    # Up, over and back on themselves, as brambles go, and thorns all the way.
    g.both('netzach', 'mark_netzach', (1.6, 0.5, 0), (-1, -4, -1, 2, 4, 2, stem), (0.8, -2.6, -0.5, 2, 1, 1, thorn), (-0.5, -3.4, -2, 1, 1, 1, thorn), rot=(-6, 0, 30))
    g.both('netzach_bend', 'netzach_{}', (0, -3.6, 0), (-1, -4, -1, 2, 4, 2, stem, {'grow': -0.12}), (-2.4, -2.2, -0.5, 2, 1, 1, thorn), (-0.5, -3, 0.8, 1, 1, 2, thorn), rot=(-18, 0, -42))
    g.both('netzach_arch', 'netzach_bend_{}', (0, -3.6, 0), (-0.5, -5, -0.5, 1, 5, 1, stem), (0.3, -2, -0.5, 2, 1, 1, thorn), (-0.5, -3.6, -2, 1, 1, 2, thorn), rot=(-30, 0, 64))
    g.both('netzach_shoot', 'netzach_{}', (0.6, -2, 0), (-0.5, -4, -0.5, 1, 4, 1, stem), (-0.5, -3, 0.2, 1, 1, 2, thorn), rot=(20, 0, 52))
    # The one thing on it that opened: a red cup, six points, and gold in it.
    cup = lambda p: pick(BLOSSOM, 0.6 + 0.5 * p.light + 0.3 * (p.h - p.y) + p.r.uniform(-0.3, 0.3))
    petal = lambda p: pick(BLOSSOM, 2.2 + (0.8 if p.edge else -0.6) + p.r.uniform(-0.3, 0.3))
    g.part('netzach_blossom', 'netzach_bend_right', (-0.2, -3.6, -0.6), (-1.5, -2, -1.5, 3, 2, 3, cup), (-2.5, -3, -2.5, 5, 1, 5, lambda p: None if p.face in ('top', 'bottom') and p.x in (0, 4) and p.y in (0, 4) else petal(p)), (-1, -4, -1, 2, 1, 2, flat((255, 214, 92), 14)), (-2.9, -3.8, -0.5, 1, 1, 1, petal), (1.9, -3.8, -0.5, 1, 1, 1, petal), (-0.5, -3.8, -2.9, 1, 1, 1, petal), (-0.5, -3.8, 1.9, 1, 1, 1, petal), rot=(38, 0, -4))

    # Labels with nothing on them, on a red string round it. Each hangs from its own knot, so that it can lift, and the last four hang out from it and swing.
    def paper(p):
        """Pale enough to be made out in the dark."""
        c = (206, 190, 152) if p.face in ('left', 'right', 'top', 'bottom') else pick([tuple(int(v * 0.93) for v in PAPER), PAPER], p.r.uniform(0, 1.4))
        return c, (*c, 112)
    cord = flat(RED[2], 8)
    g.part('mark_hod', 'trunk', (0, 0, 0), *[(x, -0.8, -8.6, 1, 1, 9, cord, {'grow': -0.2}) for x in (3.7, -4.7)], (-4.4, -0.8, -9.4, 9, 1, 1, cord, {'grow': -0.2}), (-4.4, -0.8, 1.2, 9, 1, 1, cord, {'grow': -0.2}))
    for i, (x, y, z, turn, out, tilt, down) in enumerate(((4.7, -5, -5, 90, -8, -5, 0), (4.6, -0.6, -6.6, 90, -14, 6, 0), (4.6, -0.6, -1.8, 90, -14, -6, 0), (-4.7, -5, -4.6, -90, -8, 5, 0), (-4.6, -0.6, -6.4, -90, -14, -7, 0), (-4.6, -0.6, -1.6, -90, -14, 6, 0), (-2, -0.6, 2, 180, -14, 7, 0), (0.4, -0.8, -9.4, 0, -10, -5, 0),
                                                          (4.2, -4.8, -8.4, 48, -52, 0, 2), (-4.2, -4.8, -8.2, -48, -52, 0, 2), (3.4, -4.8, 1.4, 138, -56, 0, 2), (-3.4, -4.8, 1.4, -138, -50, 0, 2))):
        n = f'hod_tag_{i + 1}'
        g.part(n, 'mark_hod', (x, y, z), (-2, 0.8 + down, -0.5, 4, 5 if down else 4, 1, paper, {'grow': -0.1}), (-0.5, -0.4, -0.5, 1, 1, 1, cord), (-0.5, 0.4, -0.5, 1, 1 + down, 1, flat(RED[1]), {'grow': -0.15}), rot=(out, turn, tilt))
        for face in ('front', 'back'): g.paint(n, 0, face, 0, 1, ['_kk_'], {'k': (96, 70, 48)})

    # Its right eye is the moon. As it stands the moon is full; yesod_0 to yesod_7 each paint one phase over it, by the game's own number.
    def moon(phase):
        def at(p):
            if p.face in ('left', 'right', 'top', 'bottom'): return (HALO, True) if 0 < (p.y if p.face in ('left', 'right') else p.x) < 4 else None
            corner = p.x in (0, 4) and p.y in (0, 4)
            if corner: return None
            if p.face == 'back': return NIGHT[0]
            # The shadow's edge is round, so it's a pixel further over at the middle.
            row = PHASES[phase]
            ch = row[p.x]
            if ch == '+': ch = '#' if p.y in (0, 4) else '.'
            if ch == '#': return (MOON[1] if (p.x, p.y) in ((1, 1), (3, 2), (2, 3)) else MOON[3], True)
            return (HALO if p.x in (0, 4) or p.y in (0, 4) else NIGHT[1], True)
        return at
    g.part('mark_yesod', 'eye_right', (-0.5, 0, -1.3), (-2.5, -2.5, -1, 5, 5, 2, moon(0), {'over': {f'yesod_{n}': moon(n) for n in range(8)}}))


def laden(g):
    """For the goat that has carried every floor's trouble: seven small horns, and seven eyes, and it couldn't be happier."""
    g.part('laden_horns', 'head', (0, -5, -2.4))
    ivory = horn(HORN, ring=2, base=3)
    for i, (x, z, out, back, long) in enumerate(((0, -0.9, 0, 0, 6), (1.9, -0.6, 18, -4, 5), (-1.9, -0.6, -18, -4, 5), (3.2, 0.9, 40, -12, 4), (-3.2, 0.9, -40, -12, 4), (1.8, 2.6, 20, -36, 4), (-1.8, 2.6, -20, -36, 4))):
        g.part(f'laden_horn_{i + 1}', 'laden_horns', (x, 0.4, z), (-1, -long + 1, -1, 2, long - 1, 2, ivory), (-0.5, -long - 0.8, -0.5, 1, 2, 1, flat(HORN[4], 6)), rot=(back, 0, out))
    # And a smile as wide as its face.
    g.part('laden_eyes', 'head', (0, 0, 0), (-3, 0, -7.3, 6, 2, 1, lambda p: None))
    g.paint('laden_eyes', 0, 'front', 0, 0, ['d....d', '.d..d.'], {'d': (74, 38, 46)})
    fluff = lambda p: pick(FACE, 1.2 + 0.5 * p.light + p.r.uniform(-0.4, 0.4))
    for i, (x, y, z, turn, tilt) in enumerate(((0, -5.3, -5.2, 0, 0), (2.9, -4.9, -4.7, 6, 10), (-2.9, -4.9, -4.7, -6, -10), (3.2, 1.1, -4.6, 8, -8), (-3.2, 1.1, -4.6, -8, 8))):
        n = f'laden_eye_{i + 1}'
        g.part(n, 'laden_eyes', (x, y, z), (-1.5, -1.5, -0.5, 3, 3, 4, fluff, {'grow': -0.3}), (-1, -1, -0.6, 2, 2, 1, lit(flat((255, 232, 140))), {'grow': -0.12}), rot=(0, -turn, tilt))
        g.paint(n, 1, 'front', 0, 0, ['yW', 'dy'] if x < 0 else ['Wy', 'yd'], {'y': (255, 232, 140), 'W': (255, 255, 255), 'd': (18, 14, 20)}, 'yW')


# Her own horns: where the left one goes, in units from the crown of her head, x out, y down and z back. Each row is what one more length adds.
GROWS = {
    'prongs': ((1.6, 0.4, -0.2), [(2.2, -2.3, -3)], [(2.6, -3.4, -4.4)], [(3, -4.5, -5.8)], [(3.5, -5.9, -7.6)]),
    'spires': ((1.9, 0.4, 0), [(1.9, -3.4, 0)], [(1.9, -6.6, 0)], [(1.9, -10.4, 0)], [(1.9, -15, 0)]),
    'sabres': ((1.8, 0.4, 0.4), [(4.2, -1.9, 3.4)], [(5.8, -3, 6.4)], [(7.2, -2.9, 9.8)], [(8.2, -2, 12.4), (9.2, -0.3, 14.6)]),
    'curls': ((1.6, 0.4, 0), [(4.6, -1.1, -0.2), (6.9, 1.3, -0.6)], [(7.9, 4.6, -0.9), (8.1, 7, -2)], [(8.2, 7.7, -4.6), (8.2, 6.5, -7)], [(8.2, 4.1, -8.2), (8.1, 2.2, -6.9), (8, 2.4, -4.8)]),
    'corkscrews': ((1.6, 0.3, 0), [(4.4, -0.3, 1.9), (4.8, -2.2, 2.1)], [(7.2, -2.7, -1.7), (7.6, -4.5, -2)], [(10.1, -4.9, 1.8), (10.5, -6.6, 2)], [(13.6, -7.2, -1.2)]),
}
# How her buds lean on the way there: about x, y and z in degrees for the left one, and how much longer they stand.
LEANS = {'prongs': ((42, 0, 6), 1.25), 'spires': ((0, 0, -4), 1.5), 'sabres': ((-44, 0, 26), 1.3), 'curls': ((22, 0, 82), 1.35), 'corkscrews': ((0, 0, 48), 1.4)}
KINDS = ('up', 'long', 'drop', 'twist')


def turned(was, to):
    """The least turn that takes one direction to another, as a matrix."""
    x, y, z = (was[1] * to[2] - was[2] * to[1], was[2] * to[0] - was[0] * to[2], was[0] * to[1] - was[1] * to[0])
    c = sum(a * b for a, b in zip(was, to))
    k = 1 / (1 + c)
    return ((c + x * x * k, x * y * k - z, x * z * k + y), (x * y * k + z, c + y * y * k, y * z * k - x), (x * z * k - y, y * z * k + x, c + z * z * k))


def times(a, b):
    return tuple(tuple(sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)) for i in range(3))


def spin(was, face):
    """What a part hung from one that faces was has to turn by to face that way."""
    m = times(tuple(zip(*was)), face)
    return tuple(math.degrees(a) for a in (math.atan2(m[2][1], m[2][2]), -math.asin(max(-1, min(1, m[2][0]))), math.atan2(m[1][0], m[0][0])))


def unit(v):
    long = math.sqrt(sum(a * a for a in v))
    return tuple(a / long for a in v), long


def copied(boxes, name):
    """Somebody else's boxes, and their skin with them."""
    out = []
    for i, b in enumerate(boxes):
        b.setdefault('share', f'{name}{i}')
        out.append((*b['at'], *b['size'], b['mat'], {'grow': b.get('grow', 0), 'share': b['share']}))
    return out


def own_horns(g):
    """The horns she grew, by how she was taught to hop. horns_<shape> holds horn_<shape>_1 to _4, left and right, each hung from the one
    before, and a horn_<shape>_end for each length. What a horn mark does to them is dress_<mark>_..., hung on the same bones, and a repaint
    that every shape shares. GoatKidModel.growHorns puts it all on."""
    scorched = lambda p: pick(SCORCH, 2.7 + 0.7 * p.light - 0.12 * p.y + p.r.uniform(-0.4, 0.4))
    green = lambda p: (236, 242, 196) if (p.round * 3 + p.y * 2) % 7 == 0 else pick(CACTUS, 1.9 + 0.7 * p.light + (0.6 if p.round % 2 else -0.3))

    def mended(p):
        """Cracked right round, and gold in the cracks."""
        crack = (p.y * 2 + (p.round * 5) % 7) % 9
        return ((255, 206, 72), True) if crack < 2 else (150, 130, 98) if crack == 2 else pick(CREAM, 2.8 + 0.6 * p.light)
    marks = {'struck': scorched, 'pricked': green, 'tiferet': mended}
    keep, tip = horn(HORN, ring=2, base=3.1), flat(HORN[4], 5)
    band = lambda p: pick(CREAM, 0.5 + 0.8 * p.light)
    thick = horn(CREAM, ring=3, base=2.2)
    thorn, spine = flat(BRAMBLE[4], 6), flat((240, 244, 206), 5)
    zap = lit(lambda p: SPARK[2] if not p.edge else SPARK[1])

    def bramble(p):
        """Round and round, with her horn showing between."""
        if p.face in ('top', 'bottom') or (p.round - 2 * p.y) % 8 > 2: return None
        return pick(BRAMBLE, 1.6 + 0.8 * p.light + p.r.uniform(-0.4, 0.4))
    flower, blossom = g.parts['pricked_flower']['boxes'], g.parts['netzach_blossom']['boxes']
    for shape, (at, *rows) in GROWS.items():
        g.part(f'horns_{shape}', 'head', (0, -5, -2.4))
        up, here, facing, face = f'horns_{shape}', at, (0, -1, 0), ((1, 0, 0), (0, 1, 0), (0, 0, 1))
        hung, curl = at, shape == 'curls'
        # The two that stand side by side have less room to swell.
        bulk = {'curls': 0.1, 'spires': 0, 'prongs': -0.1}.get(shape, 0.45)
        for n, row in enumerate(rows, 1):
            for i, to in enumerate(row):
                way, long = unit([b - a for a, b in zip(here, to)])
                was, face = face, times(turned(facing, way), face)
                bone = f'{shape}_{n}' + 'abc'[i - 1] * (i > 0)
                fat = {'prongs': (0.5, 0.4, 0.25, 0.1), 'spires': (0.1, 0.1, 0, -0.1), 'curls': (0.2, 0.1, 0, -0.2)}.get(shape, (0.3, 0.15, 0, -0.15))[n - 1]
                h = max(1, round(long + 0.4))
                g.both(f'horn_{bone}', up if up == f'horns_{shape}' else up + '_{}', hung, (-1, -h + 0.3, -1, 2, h, 2, keep, {'grow': fat, 'share': f'horn{h}', 'over': marks}), rot=spin(was, face))
                up, hung, here, facing = f'horn_{bone}', (0, -long, 0), to, way
                on = up + '_{}'
                # Thrown: twice as thick, and ringed like a barrel.
                g.both(f'dress_thrown_{bone}', on, (0, 0, 0), (-1.5, -h + 0.2, -1.5, 3, h, 3, thick, {'grow': fat + bulk, 'share': f'thick{h}'}),
                       *[(-2, -j - 0.4, -2, 4, 1, 4, band, {'grow': fat + bulk - 0.25, 'share': 'hoop'}) for j in range(1, h, 2 if not curl else 3)])
                # Pricked: spines, on whichever side comes next.
                sides = ((0.8 + fat, -0.5), (-0.5, 0.8 + fat), (-1.8 - fat, -0.5), (-0.5, -1.8 - fat))
                g.both(f'dress_pricked_{bone}', on, (0, 0, 0), *[(sides[(j + n) % 4][0], -j - 0.3, sides[(j + n) % 4][1], 1, 1, 1, spine, {'grow': -0.22, 'share': 'spine'}) for j in range(h)])
                # Netzach: a bramble round it, and thorns off that.
                sides = ((1.1 + fat, -0.5), (-0.5, 1.1 + fat), (-2.1 - fat, -0.5), (-0.5, -2.1 - fat))
                g.both(f'dress_netzach_{bone}', on, (0, 0, 0), (-1, -h + 0.3, -1, 2, h, 2, bramble, {'grow': fat + (0.22 if curl else 0.42), 'share': f'bramble{h}'}),
                       *[(sides[(j * 3 + i) % 4][0], -j - 0.4, sides[(j * 3 + i) % 4][1], 1, 1, 1, thorn, {'grow': -0.12 if curl else 0, 'share': 'thorn'}) for j in range(1, h, 3 if curl else 2)])
            g.both(f'horn_{shape}_end_{n}', up + '_{}', hung, (-1, -0.7, -1, 2, 1, 2, tip, {'grow': 0.1, 'share': 'horn_end', 'over': marks}) if shape == 'prongs' else (-0.5, -1.2, -0.5, 1, 2, 1, tip, {'grow': 0.15, 'share': 'horn_tip', 'over': marks}))
            end = f'horn_{shape}_end_{n}_'
            # Struck: a rod on each tip and one fork off it. On curls they turn up and out, clear of her eyes.
            away = spin(face, times(turned(facing, unit((0.7, -0.7, -0.1))[0]), face)) if curl else (0, 0, 0)
            g.both(f'dress_struck_{shape}_{n}', end + '{}', (0, 0, 0), (-0.5, -5, -0.5, 1, 5, 1, zap, {'grow': 0.3, 'share': 'rod'}), (0.4, -2.6, -0.5, 2, 1, 1, zap, {'grow': 0.05, 'share': 'fork'}), (1.8, -4.2, -0.5, 1, 2, 1, zap, {'grow': 0.05, 'share': 'prick'}), rot=away)
            g.part(f'dress_pricked_{shape}_flower_{n}', end + 'right', (0, -0.8, 0), *copied(flower, 'flower'), rot=(away[0], -away[1], -away[2]))
            g.part(f'dress_netzach_{shape}_blossom_{n}', end + 'right', (0, 0.6, 0), *copied(blossom, 'blossom'), rot=(away[0], -away[1], -away[2]))
    # Four rings for the foot of each horn, one for each kind of hop. growHorns lays them on whichever horns she has.
    for side in ('left', 'right'):
        g.part(f'horn_bands_{side}', 'head', (0, -5, -2.4))
        for i, kind in enumerate(KINDS):
            for name, mat in (('band', flat((206, 216, 240), 5)), ('gold', lambda p: ((255, 200, 56), (255, 200, 56, 110)))):
                g.part(f'horn_{name}_{kind}_{side}', f'horn_bands_{side}', (0, 0, 0), (-2, -1.5 - 0.8 * i, -2, 4, 1, 4, mat, {'grow': -0.24, 'share': name}))


HANDY = """    private static final String[] SHAPES = {%(shapes)s};
    /** For each shape, where the wheel hangs at each of the four lengths, and where the arrow goes through: in units from the middle of her head. */
    private static final float[][] WHEEL = {%(wheel)s}, ARROW = {%(arrow)s}, LEANS = {%(leans)s};

    /** One of the parts of her own horns: which shape it's for, or -1 for all; which length only, or 0 for all; and whose mark puts it there. */
    private record Grown(ModelPart part, int shape, int only, String mark) {}

    private final java.util.List<Grown> grown = new java.util.ArrayList<>();
    private final java.util.function.Function<String, ModelPart> named;
    private final ModelPart[] shapes = new ModelPart[SHAPES.length], feet = new ModelPart[SHAPES.length * 2], next = new ModelPart[SHAPES.length * 6], rings = new ModelPart[18], buds = new ModelPart[3];
    private final java.util.Map<String, ModelPart> instead = new java.util.HashMap<>();

    /** Finds the parts of her own horns, and puts them out of sight until growHorns is called. */
    private void findHorns() {
        for (int i = 0; i < SHAPES.length; i++) {
            shapes[i] = named.apply("horns_" + SHAPES[i]);
            for (int k = 0; k < 2; k++) {
                String side = k == 0 ? "_left" : "_right";
                feet[i * 2 + k] = named.apply("horn_" + SHAPES[i] + "_1" + side);
                for (int n = 2; n <= 4; n++) next[i * 6 + (n - 2) * 2 + k] = named.apply("horn_" + SHAPES[i] + "_" + n + side);
                for (int n = 1; n <= 4; n++) grown.add(new Grown(named.apply("horn_" + SHAPES[i] + "_end_" + n + side), i, n, null));
            }
        }
        for (String[] d : DRESSINGS) for (String n : d[1].split(" ")) grown.add(new Grown(named.apply("dress_" + d[0] + "_" + n), -1, 0, d[0]));
        String[] kinds = {%(kinds)s};
        for (int k = 0; k < 2; k++) {
            String side = k == 0 ? "_left" : "_right";
            rings[k] = named.apply("horn_bands" + side);
            for (int i = 0; i < 4; i++) {
                rings[2 + k * 8 + i] = named.apply("horn_band_" + kinds[i] + side);
                rings[6 + k * 8 + i] = named.apply("horn_gold_" + kinds[i] + side);
            }
            buds[k] = named.apply("bud" + side);
        }
        for (String m : new String[] {"struck", "thrown", "pricked", "tiferet", "netzach", "wheel", "shot"}) instead.put(m, named.apply("mark_" + m));
        for (String h : new String[] {"horns_buds", "horns_grown", "horns_old"}) instead.put(h, named.apply(h));
        for (Grown p : grown) p.part.visible = false;
        for (ModelPart p : shapes) p.visible = false;
        for (ModelPart p : rings) p.visible = false;
    }

    /**
     * Gives her horns of her own, instead of buds or whatever else is on her head. Call it last, each time, after the marks are shown or hidden.
     *
     * @param shape  0 prongs, 1 spires, 2 sabres, 3 curls, 4 corkscrews; less than 0 for none, which puts them away and touches nothing else
     * @param length 1 to 4
     * @param mark   the horn mark she wears, as it's saved ("struck"), or null
     * @param bands  a bit for each kind she can be sure of: 1 up, 2 long, 4 drop, 8 twist
     * @param gold   the same for each that she is sure of
     */
    public void growHorns(int shape, int length, String mark, int bands, int gold) {
        for (int i = 0; i < shapes.length; i++) shapes[i].visible = i == shape;
        for (int k = 0; k < 2; k++) rings[k].visible = shape >= 0 && (bands | gold) != 0;
        if (shape < 0) return;
        for (Grown g : grown) if (g.shape < 0 || g.shape == shape) g.part.visible = (g.only == 0 || g.only == length) && (g.mark == null || g.mark.equals(mark));
        for (int n = 2; n <= 4; n++) for (int k = 0; k < 2; k++) next[shape * 6 + (n - 2) * 2 + k].visible = n <= length;
        instead.forEach((name, p) -> p.visible = name.equals(mark) && (name.equals("wheel") || name.equals("shot")));
        if ("wheel".equals(mark)) {
            float[] at = WHEEL[shape];
            instead.get("wheel").setPos(at[length * 3 - 3], at[length * 3 - 2], at[length * 3 - 1]);
        }
        if ("shot".equals(mark)) instead.get("shot").setPos(ARROW[shape][0], ARROW[shape][1], ARROW[shape][2]);
        for (int k = 0; k < 2; k++) {
            ModelPart all = rings[k], foot = feet[shape * 2 + k], from = shapes[shape];
            all.setPos(from.x + foot.x, from.y + foot.y, from.z + foot.z);
            all.setRotation(foot.xRot, foot.yRot, foot.zRot);
            all.xScale = all.zScale = "thrown".equals(mark) ? shape == 1 ? 1.02F : 1.56F : shape == 1 ? 0.86F : 1;
            for (int i = 0; i < 4; i++) {
                rings[6 + k * 8 + i].visible = (gold >> i & 1) != 0;
                rings[2 + k * 8 + i].visible = (bands >> i & 1) != 0 && (gold >> i & 1) == 0;
            }
        }
    }

    /** Leans her buds towards the shape she's heading for. much: 0 not at all, 1 as far as they go. */
    public void leanBuds(int shape, float much) {
        if (shape < 0) return;
        float[] to = LEANS[shape];
        for (int k = 0; k < 2; k++) {
            int s = k == 0 ? 1 : -1;
            buds[k].xRot += to[0] * much;
            buds[k].yRot += to[1] * much * s;
            buds[k].zRot += to[2] * much * s;
            buds[k].yScale *= 1 + (to[3] - 1) * much;
        }
    }

"""
# From the crown, for the right one: how far the middle of the wheel is from the tip it hangs on, and where the arrow goes.
HANGS = {'prongs': (-2.4, 0.6, 0), 'spires': (-3.6, 2, 0), 'sabres': (-2, -2.6, 0), 'corkscrews': (0, 4.6, 0)}
ARROW = {'prongs': (-0.4, -8, -5.2), 'spires': (0, -9.4, -2.4), 'sabres': (0.4, -8.2, 1.6), 'curls': (1, -7.2, -2.6), 'corkscrews': (0.4, -7.6, -2.2)}


def handy(g):
    """The Java that puts her horns on, with its numbers filled in."""
    wheel = []
    for shape, (at, *rows) in GROWS.items():
        ends, high, row = [], at, []
        for n in rows:
            high = min([high, *n], key=lambda p: p[1])
            # On curls the tip is by her mouth, so there it sits on top of the bend.
            x, y, z = high if shape == 'curls' else n[-1]
            a, b, c = HANGS.get(shape, (0, -3.4, 0))
            row += [a - x, y + b - 5, z + c - 2.4]
        wheel.append(row)
    nums = lambda v: '{' + ', '.join(f'{round(a, 3):g}F' for a in v) + '}'
    lots = {m: ' '.join(n[len(f'dress_{m}_'):] for n in g.parts if n.startswith(f'dress_{m}_')) for m in ('struck', 'thrown', 'pricked', 'netzach')}
    said = ',\n            '.join('{"%s", %s}' % (m, '\n                    + '.join(f'"{t}"' for t in re.findall(r'.{1,150}(?: |$)', v))) for m, v in lots.items())
    return (f'    private static final String[][] DRESSINGS = {{\n            {said}}};\n'
            + HANDY % dict(shapes=', '.join(f'"{n}"' for n in SHAPES), wheel=', '.join(map(nums, wheel)), arrow=', '.join(nums(ARROW[n]) for n in SHAPES),
                           leans=', '.join(nums([*(math.radians(a) for a in LEANS[n][0]), LEANS[n][1]]) for n in SHAPES), kinds=', '.join(f'"{k}"' for k in KINDS)))


ELDER = hexes('9a9ea2 bec2c2 dadcd8 f0f0ea fcfbf4')


def elder(g):
    """What the bell brings with it, on any goat: a long pale beard, a grizzled muzzle, and a bell too big for her on a strap in three bands.
    The bands are white, for the renderer to tint."""
    wisp = lambda p: None if p.face == 'bottom' or p.face != 'top' and p.y >= p.h - (p.round * 2 + p.box['n']) % 3 else pick(ELDER, 2.9 + (0.8 if p.round % 2 else -0.5) + p.r.uniform(-0.4, 0.4))
    full = lambda p: pick(ELDER, 2.9 + (0.8 if p.round % 2 else -0.6) + p.r.uniform(-0.4, 0.4))
    g.part('elder_beard', 'jaw', (0, 0.6, -1.2), (-2, 0, -1.2, 4, 3, 3, full, {'grow': 0.1}), (-1.5, 2.8, -0.9, 3, 2, 2, wisp, {'grow': 0.1}), rot=(-10, 0, 0))
    g.part('elder_beard_end', 'elder_beard', (0, 4.2, 0), (-0.5, -0.2, -0.4, 1, 3, 1, wisp, {'grow': 0.2}), rot=(16, 0, 0))
    # Hairs off either side of her nose, long enough to show past it.
    g.part('elder_grizzle', 'head', (0, 0.2, -6.4), (-2, -1.35, -0.95, 4, 1, 2, full, {'grow': -0.2}))
    for side, k in (('left', 1), ('right', -1)):
        g.part(f'elder_whisker_{side}', 'elder_grizzle', (1.8 * k, 0.2, -0.2), (0 if k > 0 else -3, -0.6, -0.5, 3, 1, 1, full, {'grow': 0.15}), (2.8 if k > 0 else -3.8, 0.2, -0.5, 1, 2, 1, wisp, {'grow': 0.1}), rot=(0, -14 * k, 32 * k))
    weave = lambda p: pick(WOOL, 3.4 + (0.6 if (p.x + p.y) % 2 else -0.3) + 0.3 * p.light)
    shine = metal(GOLD, base=2.2)
    g.part('elder_bell', 'trunk', (0, -2.2, -7), rot=(-42, 0, 0))
    for i in range(3):
        z = i - 1.5
        g.part(f'elder_strap_{i + 1}', 'elder_bell', (0, 0, 0), *[(x, -4.5, z, 1, 9, 1, weave, {'share': 'strap'}) for x in (3.7, -4.7)], *[(-3.7, y, z, 7.4, 1, 1, weave, {'grow': 0.2, 'share': 'across'}) for y in (-4.6, 3.7)])
    g.part('elder_bell_swings', 'elder_bell', (2.3, 4.3, -1), (-0.5, -0.4, -0.5, 1, 1, 1, shine, {'grow': 0.2}), (-1.5, 0.4, -1.5, 3, 1, 3, shine), (-2.5, 1.2, -2.5, 5, 2, 5, shine), (-3, 3, -3, 6, 1, 6, shine), (-0.5, 3.8, -0.5, 1, 1, 1, flat((58, 40, 20)), {'grow': 0.2}), rot=(42, 0, 0))


def quilt(g):
    """One patch for each goat before her, over her rump and down behind from the back edge of the blanket. Each hangs from the last, and each is
    white, for the renderer to tint. The stitching round it is gold already."""
    sewn = lambda p: pick(WOOL, 3.7 + (0.35 if (p.x + p.y) % 2 else -0.35))
    gold = flat((255, 204, 74), 6)
    g.part('quilt', 'blanket', (0, -5.8, 3.1))
    up, at = 'quilt', (0, 0, 0)
    for n, turn in enumerate((-4, -52, -34, 0, 4, 10, 14), 1):
        # Whoever sewed them on had a goat to hold, too.
        g.part(f'patch_{n}', up, at, (-2.5, -1, 0, 5, 1, 2, sewn, {'grow': 0.02 * (n % 2)}), rot=(turn, 0, 0))
        g.part(f'patch_{n}_stitch', f'patch_{n}', (0, 0, 0), *[(-2.5, -1.45, z, 5, 1, 1, gold, {'grow': -0.28}) for z in (-0.2, 1.2)], *[(x, -1.45, 0, 1, 1, 2, gold, {'grow': -0.28}) for x in (-2.7, 1.7)])
        up, at = f'patch_{n}', ((0.6, -1.0, 0.9, -0.8, 0.7, -0.8, 0)[n - 1], 0, 2)


def ripening(g):
    """What a mark does at its second stage: it spills on to the next part of her. Four pieces, each in two colours (_1 and _2), white for the
    renderer to tint. And Blasted, more so, twice."""
    down = lambda p: pick(WHITE, 3.2 + 0.7 * p.light + (0.5 if p.round % 2 else -0.4) + p.r.uniform(-0.3, 0.3))
    ends = lambda p: None if p.face == 'bottom' or p.face != 'top' and p.y == p.h - 1 and p.round % 2 else down(p)
    # Off the ends of her ears, as a lynx has them.
    for side, k in (('left', 1), ('right', -1)):
        x = lambda a, w: a if k > 0 else -a - w
        g.part(f'ripe_ear_tufts_1_{side}', f'ear_tip_{side}', (3.6 * k, 1.5, 0), (x(-0.4, 2), -1.6, -1, 2, 3, 2, down), (x(1.2, 2), -1.2, -0.5, 2, 1, 1, down), (x(1, 2), 0.4, -0.5, 2, 1, 1, down))
        g.part(f'ripe_ear_tufts_2_{side}', f'ear_tip_{side}', (3.6 * k, 1.5, 0), (x(2.8, 2), -1.8, -0.5, 2, 1, 1, down), (x(1.4, 2), -0.4, -0.5, 2, 1, 1, down, {'grow': 0.1}), (x(2.6, 2), 0.9, -0.5, 2, 1, 1, down))
    # Up off her tail and over, twice the size of it.
    g.part('ripe_tail_plume_1', 'tail', (0, -1.6, 0.6), (-1.5, -4, -1.5, 3, 5, 3, down), (-2, -5.6, -1, 4, 3, 3, down), (-2.4, -3, -0.8, 5, 2, 2, down))
    g.part('ripe_tail_plume_2', 'tail', (0, -1.6, 0.6), (-1.5, -7.2, -0.4, 3, 2, 3, down), (-1, -7.6, 2, 2, 2, 2, down), (-0.5, -6, 3, 1, 2, 1, down), (-2.8, -5.8, 0, 1, 2, 1, down), (1.8, -5.8, 0, 1, 2, 1, down))
    # Down both sides and across her chest, long and short.
    rows = [[], []]
    for i in range(8):
        for k in (1, -1): rows[i % 2].append((3.4 if k > 0 else -4.4, 0.6, -8 + i * 1.1, 1, 3 if i % 2 == 0 else 2, 1, ends, {'share': f'hang{i % 2}', 'grow': 0.12}))
    for i in range(3): rows[(i + 1) % 2].append((-2.4 + 2 * i, 0.4, -9, 1, 3 if i == 1 else 2, 1, ends, {'share': f'hang{(i + 1) % 2}', 'grow': 0.12}))
    for n in (1, 2): g.part(f'ripe_belly_fringe_{n}', 'trunk', (0, 0, 0), *rows[n - 1])
    # Out from under her eyes, as whiskers on a lord.
    for n, bs in ((1, ((3.6, -1.4, -3.4, 2, 3, 2), (5.2, -0.8, -2.8, 2, 2, 1), (3.6, 1, -3, 2, 2, 1))), (2, ((7, -1.4, -2.8, 1, 1, 1), (6.6, 0.4, -2.8, 2, 1, 1), (4.8, 1.6, -2.9, 2, 2, 1)))):
        g.part(f'ripe_cheek_tufts_{n}', 'head', (0, 0, 0), *[(x if k > 0 else -x - w, y, z, w, h, d, down) for x, y, z, w, h, d in bs for k in (1, -1)])

    def soot(p):
        """Paler towards the end of every tuft."""
        t = 2.9 + 0.8 * p.light + p.r.uniform(-1.2, 1.2) + (0.8 if max(p.box['size']) < 4 else 0)
        return None if p.edge and p.r.random() < 0.12 else pick(SOOT, t)
    tuft = lambda *bs: [(*b, soot) for b in bs]
    # A ruff before and a bustle behind, all of it standing out, and her blanket pulled in between.
    g.part('ripe_blasted_2', 'trunk', (0, 0, 0), *tuft((-6.6, -6.6, -10.4, 13, 7, 2), (-3, -8.4, -9.4, 6, 2, 3), (-7.4, -4, -9, 15, 3, 2), (-3.4, 1.6, -9.4, 7, 2, 3), (-6.6, -6.4, 1.4, 13, 7, 2), (-3, -8.6, 0, 6, 2, 4), (-7.4, -4, 0.6, 15, 3, 2), (-4, -5, 3.6, 8, 6, 2), (-2, -3.6, 5, 4, 3, 2)))
    g.part('ripe_blasted_2_head', 'head', (0, -5, 0), *tuft((-3.4, -5.6, 0, 3, 3, 2), (0.6, -6.4, 0.2, 3, 4, 2), (-6.4, -2.4, 0, 13, 2, 2), (-1.4, -5, 2, 3, 6, 2)))
    g.part('ripe_blasted_2_tail', 'tail', (0, -2, 0.6), *tuft((-2.5, -4, -1.5, 5, 5, 3), (-1, -5.4, -0.5, 2, 2, 2)))
    # And then as if it had only just happened, and she had been at the mirror since.
    g.part('ripe_blasted_3', 'trunk', (0, 0, 0), *tuft((-8, -8, -8.4, 3, 3, 2), (5, -8.6, -8.4, 3, 4, 2), (-9, -2.4, -9.4, 3, 3, 2), (6.4, -2, -9.4, 3, 2, 2), (-2, -10, -8.8, 3, 3, 2), (-4.6, 1.8, -10, 2, 3, 2), (2.8, 1.8, -10, 2, 2, 2),
           (-8.4, -8, 1, 3, 3, 2), (5.4, -8.4, 1, 3, 3, 2), (-9, -2, 1.4, 3, 2, 2), (6.4, -2.8, 1.4, 3, 3, 2), (-1.4, -10.4, 1.2, 3, 3, 2), (-5, -1, 4.4, 3, 3, 3), (2, -5.6, 4.6, 3, 3, 3)))
    g.part('ripe_blasted_3_head', 'head', (0, -5, 0), *tuft((-1.6, -9, 0.6, 3, 5, 2), (-5.6, -6.4, 0.4, 2, 4, 2), (3.8, -6.8, 0.4, 2, 4, 2), (-7.6, -3.6, 0.6, 2, 3, 2), (5.8, -3.8, 0.6, 2, 3, 2)))
    g.part('ripe_blasted_3_tail', 'tail', (0, -2, 0.6), *tuft((-3.4, -5.4, -1, 2, 4, 2), (1.4, -5.8, -1, 2, 4, 2), (-1.5, -7.4, -0.8, 3, 3, 3)))


FAMILIAR = """    private static final String[] FAMILY = {%s};

    /** The elder's things, the patches and the ripened marks, out of sight until they're asked for. */
    private void findFamily() {
        for (String n : FAMILY) named.apply(n).visible = false;
    }

    /**
     * What her line has given her. Call it each time, after the marks are shown or hidden. The patches hang from the blanket and go when it does.
     *
     * @param elder    whether she has taken the bell: beard, grizzled muzzle, strap and bell. Hiding the blanket is for whoever calls this
     * @param patches  how many, up to seven
     * @param stitched a bit for each patch with gold round it: 1 for the first, 2 for the second, 4 for the third
     * @param puffed   whether she wears Blasted, which the patches have to get over
     */
    public void wearFamily(boolean elder, int patches, int stitched, boolean puffed) {
        for (String n : new String[] {"elder_beard", "elder_grizzle", "elder_bell"}) named.apply(n).visible = elder;
        for (int n = 1; n <= 7; n++) {
            named.apply("patch_" + n).visible = n <= patches;
            named.apply("patch_" + n + "_stitch").visible = (stitched >> n - 1 & 1) != 0;
        }
        if (puffed) {
            ModelPart quilt = named.apply("quilt");
            quilt.zScale *= PUFF;
            quilt.y -= 1.4F;
        }
    }

    private static final float PUFF = 2.3F;

    /** How ripe each of her four marks is as she wears it: 0 for none, then 1 to 3. The second stage adds a piece, and the third keeps it. */
    public void ripen(int horns, int fleece, int legs, int eyes, boolean blasted) {
        for (int c = 1; c <= 2; c++) {
            named.apply("ripe_ear_tufts_" + c + "_left").visible = named.apply("ripe_ear_tufts_" + c + "_right").visible = horns > 1;
            named.apply("ripe_tail_plume_" + c).visible = fleece > 1 && !blasted;
            named.apply("ripe_belly_fringe_" + c).visible = legs > 1;
            named.apply("ripe_cheek_tufts_" + c).visible = eyes > 1;
        }
        for (int n = 2; n <= 3; n++) for (String at : new String[] {"", "_head", "_tail"}) named.apply("ripe_blasted_" + n + at).visible = blasted && fleece >= n;
    }

"""


# What comes off her at the third stage. White, for the particle to tint. Each fades as its pictures go by.
MOTE = (('...#....', '..+#+...', '.+###+..', '#######.', '.+###+..', '..+#+...', '...#....', '........'), ('........', '...+....', '...#....', '.+###+..', '...#....', '...+....', '........', '........'), ('........', '........', '...+....', '..+#+...', '...+....', '........', '........', '........'))
STREAK = (('......##', '.....###', '....###.', '...###..', '..+##...', '.++#....', '.++.....', '+.......'), ('........', '......#.', '.....#+.', '....#+..', '...+#...', '..++....', '.+......', '........'), ('........', '........', '.....+..', '....+...', '...+....', '..+.....', '........', '........'))
PRINT = (('........', '.##..##.', '.##..##.', '###..###', '###..###', '###..###', '.##..##.', '........'), ('........', '.+#..#+.', '.##..##.', '#+#..##+', '###..#+#', '+##..##+', '.+#..#+.', '........'), ('........', '.+....+.', '..+..+..', '+.+..+.+', '.+....+.', '+.+..+..', '..+..+..', '........'))


def trails():
    """garden_goat_mote, _streak, _print and _puff, three pictures of each."""
    at = ART.parent / 'particle'
    for name, many in (('mote', MOTE), ('streak', STREAK), ('print', PRINT)):
        for i, rows in enumerate(many):
            im = Image.new('RGBA', (8, 8))
            for y, row in enumerate(rows):
                for x, ch in enumerate(row):
                    if ch != '.': im.putpixel((x, y), (255, 255, 255, 255) if ch == '#' else (214, 214, 214, 170))
            im.save(at / f'garden_goat_{name}_{i}.png')
    for i, (big, holes) in enumerate(((3.6, 0), (6, 0.12), (7, 0.55))):
        im, noise = Image.new('RGBA', (16, 16)), random.Random(7 + i)
        lumps = [(8 + 0.52 * big * math.cos(a * 1.257 + i), 8 + 0.52 * big * math.sin(a * 1.257 + i), big * 0.62) for a in range(5)] + [(8, 8, big * 0.7)]
        for y in range(16):
            for x in range(16):
                near = min(math.hypot(x + 0.5 - a, y + 0.5 - b) / c for a, b, c in lumps)
                if near < 1 and noise.random() >= holes:
                    v = 255 if y + x < 14 else 226 if y < 11 else 204
                    im.putpixel((x, y), (v, v, v, (255, 235, 180)[i]))
        im.save(at / f'garden_goat_puff_{i}.png')


def old_age(g):
    """The other goat. Nobody's, and it has seen better blankets than yours."""
    h = horn(AGED_HORN, ring=2, base=2)
    g.part('horns_old', 'head', (0, -5, -2.2))
    for side, k in (('left', 1), ('right', -1)):
        up = 'horns_old'
        for i, (w, long, turn) in enumerate(((3, 4, -28), (3, 4, -18), (2, 4, -20), (2, 4, -20), (1, 4, -16))):
            # The right one lost its end, some time ago, and it doesn't talk about it.
            if i == 4 and k < 0: break
            n = f'old_horn_{side}' if i == 0 else f'old_horn_{i}_{side}'
            g.part(n, up, (1.7 * k, 0.6, 0) if i == 0 else (0, 0.4 - 4, 0), (-w / 2, -long, -w / 2, w, long, w, h), rot=(turn, 0, (14 if i == 0 else 5) * k))
            up = n
    strap = flat((92, 62, 40), 8)
    brass = metal(BRASS, base=1.6)
    g.part('bell', 'trunk', (0, -2.4, -8.6), (-3.5, -0.5, -0.6, 7, 1, 3, strap, {'grow': 0.1}))
    g.part('bell_swings', 'bell', (0, 0.4, -0.5), (-0.5, 0, -0.4, 1, 1, 1, brass), (-1.5, 0.8, -1.4, 3, 2, 3, brass), (-2, 2.6, -1.9, 4, 1, 4, brass), (-0.5, 3.4, -0.4, 1, 1, 1, flat((40, 34, 30))))
    wisp = lambda p: None if p.face == 'bottom' or p.face != 'top' and p.y >= p.h - (p.round * 2 + p.box['n']) % 3 else pick(AGED_FACE, 5.4 + p.r.uniform(-0.9, 0.7))
    g.part('beard_old', 'jaw', (0, 0.8, -1.2), (-1.5, 0, -1, 3, 4, 2, wisp), (-1, 3, -0.6, 2, 4, 1, wisp), rot=(-8, 0, 0))
    g.part('brows_old', 'head', (0, -4, -5.4), *[b for k in (1, -1) for b in ((1 if k > 0 else -4.6, -0.6, -0.8, 3.6, 1, 2, wisp), (3.6 if k > 0 else -4.6, -0.1, -0.6, 1, 2, 2, wisp))])
    # Its eyes are never all the way open.
    g.aged = [d for d in g.decals if not d[0].startswith('eye_')]
    for side, rows in (('left', ('hhhh', 'yddy', 'yddy', 'yyoo')), ('right', ('hhhh', 'yddy', 'yddy', 'ooyy'))):
        g.aged.append((f'eye_{side}', 0, 'front', 0, 0, rows, {'h': AGED_FACE[5], 'l': AGED_FACE[3], 'd': (18, 14, 20), 'y': (222, 190, 96), 'o': (170, 128, 54)}, 'yo'))
        g.aged.append((f'eye_{side}', 0, side, 0, 0, ('hh', 'yy', 'yy', 'oo'), {'h': AGED_FACE[5], 'l': AGED_FACE[3], 'd': (18, 14, 20), 'y': (222, 190, 96), 'o': (170, 128, 54)}, 'yo'))
        g.aged.append((f'eye_{side}', 0, 'top', 0, 0, ('hhhh', 'hhhh'), {'h': AGED_FACE[5]}, ''))


# ---- Movements ----

def ears(up, right=None, tip=None, fwd=0):
    """How far up each ear is, and its tip; fwd turns them to the front."""
    right = up if right is None else right
    a, b = (up * 0.6, right * 0.6) if tip is None else (tip, tip)
    return {'ear_left': (0, fwd, -up), 'ear_right': (0, -fwd, right), 'ear_tip_left': (0, 0, -a), 'ear_tip_right': (0, 0, b)}


def look(how, but=None):
    """Its eyes: open, shut, half (smug), wide. but: the side this leaves alone. These go straight from one to the next, with no overshoot."""
    size, out = {'open': ((1, 1, 1), None), 'shut': ((1, 0.1, 1), (1.3, 0, -1.25)), 'half': ((1, 1, 1), (1.3, 2.4, -1.25)), 'wide': ((1.32, 1.32, 1.15), None)}[how]
    pose = {}
    for side, k in (('left', 1), ('right', -1)):
        if side == but: continue
        x, y, z = out or (0, 0, 0)
        pose[f'eye_{side}'] = {'s': (*size, 1)}
        pose[f'lid_{side}'] = {'p': (x * k, y, z, 1)}
    return pose


def legs(front, back=None, out=0):
    back = front if back is None else back
    return {'leg_front_left': (front, 0, -out), 'leg_front_right': (front, 0, out), 'leg_back_left': (back, 0, -out), 'leg_back_right': (back, 0, out)}


def legs_back(rx):
    return {'leg_back_left': (rx, 0, 0), 'leg_back_right': (rx, 0, 0)}


def body(p=None, s=None, r=None):
    return {'body': {k: v for k, v in (('p', p), ('s', s), ('r', r)) if v}}


def eyes(*at, start='open'):
    """[(time, how), ...], each held until just before the next."""
    ks, was = [(0, look(start))], start
    for t, how in at:
        ks += [(t - 0.05, look(was)), (t, look(how))]
        was = how
    return ks


def wag(a, b, reach=34, beat=0.16, up=0):
    """The tail, from a to b."""
    n = max(2, round((b - a) / (beat / 2)))
    return [(a + (b - a) * i / n, {'tail': (up, 0, 0 if i in (0, n) else reach * (1 if i % 2 else -1))}) for i in range(n + 1)]


def pronk(long, rise=0.0, a=0.0):
    """One hop, begun at a: down, up with all four legs stiff, over, and flat on landing. Its feet are off the ground from 0.16 to 0.84 of it."""
    ks = [(0, {**body((0, 0, 0), (1, 1, 1), (0, 0, 0)), **legs(0), 'head': (0, 0, 0), **ears(0), 'tail': (0, 0, 0), 'thread_end': (0, 0, 0)}),
          (0.10, {**body((0, 0, 0), (1.12, 0.76, 1.1), (2, 0, 0)), 'head': (14, 0, 0), **ears(-22), 'tail': (34, 0, 0)}),
          (0.17, {**body((0, 0, 0), (0.94, 1.12, 0.95), (-13, 0, 0)), **legs(6, 6, 0), 'head': (-10, 0, 0)}),
          (0.26, {**body((0, rise * 0.62, 0), (0.92, 1.16, 0.94), (-13, 0, 0)), **legs(8, 8, 0), **ears(-34), 'thread_end': (0, 0, 20)}),
          (0.50, {**body((0, rise, 0), (1, 1.02, 1), (0, 0, 0)), **legs(0, 0, 1), 'head': (-8, 0, 0), **ears(26, tip=40), 'tail': (-30, 0, 0), 'thread_end': (0, 0, -60)}),
          (0.76, {**body((0, rise * 0.55, 0), (0.95, 1.1, 0.96), (9, 0, 0)), **legs(-8, -8, 0), 'head': (-12, 0, 0), **ears(66, tip=62), 'thread_end': (0, 0, -120)}),
          (0.84, {**body((0, 0, 0), (0.98, 1.04, 0.98), (3, 0, 0)), **legs(-3, -3, 0)}),
          (0.90, {**body((0, 0, 0), (1.17, 0.7, 1.14), (0, 0, 0)), **legs(0, 0, 0), 'head': (16, 0, 0), **ears(30, tip=10), 'tail': (30, 0, 0)}),
          (0.96, {**body((0, 0, 0), (0.98, 1.05, 0.98), (0, 0, 0)), 'head': (-3, 0, 0), **ears(-32, tip=-24), 'thread_end': (0, 0, 14)}),
          (1.0, {**body((0, 0, 0), (1, 1, 1), (0, 0, 0)), 'head': (0, 0, 0), **ears(0), 'tail': (0, 0, 0), 'thread_end': (0, 0, 0)})]
    return [(a + t * long, p) for t, p in ks]


def shake(a, b, turn, part='body', beat=0.05, slide=0.0, grow=False):
    """Trembling: to and fro about its length, harder and harder if it's to grow."""
    n = round((b - a) / beat)
    out = []
    for i in range(n + 1):
        k = (0 if i in (0, n) else 1 if i % 2 else -1) * ((0.3 + 0.7 * i / n) if grow else 1)
        out.append((a + (b - a) * i / n, {part: {'r': (0, 0, turn * k), **({'p': (slide * k, 0, 0)} if slide else {})}}))
    return out


def moves(g):
    rest = {**legs(0), 'trunk': (0, 0, 0), 'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **ears(0), 'tail': (0, 0, 0)}

    # Never quite still: it breathes, one ear goes and then the other, and something catches its interest.
    breath = [(1.5 * i / 2, {'trunk': {'s': (1.035, 1.03, 1) if i % 2 else (1, 1, 1)}}) for i in range(9)]
    g.move('IDLE', 6, breath + wag(0.4, 1.4) + wag(3.2, 4.9, 40, 0.14) + eyes((0.9, 'shut'), (1.02, 'open'), (4.3, 'shut'), (4.42, 'open'), (4.6, 'shut'), (4.72, 'open')) + [
        (0, {'head': (0, 0, 0), **ears(0), 'thread_end': (0, 0, 0)}), (0.9, {'head': (3, -8, 0)}),
        (1.5, ears(0)), (1.6, ears(0, 34)), (1.7, ears(0, -14)), (1.8, ears(0, 22)), (1.95, ears(0)),
        (2.4, {'head': (3, -10, 0)}), (2.75, {'head': (-6, 8, 20), **ears(12, 20), 'thread_end': (0, 0, -20)}), (3.0, {'thread_end': (0, 0, 8)}), (3.9, {'head': (-6, 8, 18), **ears(10, 18)}), (4.2, {'head': (2, 0, -3), **ears(-10), 'thread_end': (0, 0, 0)}),
        (5.0, ears(0)), (5.1, ears(34, 0)), (5.2, ears(-14, 0)), (5.35, ears(0)), (6, {'head': (0, 0, 0), **ears(0), 'thread_end': (0, 0, 0)})], loop=True)

    # Feet leave the ground at 0.16 and are down at 0.84. The entity does the travelling, so this has no height of its own.
    g.move('PRONK', 1, pronk(1))
    g.move('PRONK_SPOT', 0.6, pronk(0.6, 5.5))

    # Up on its back legs with its neck out. Two long laps, and then it thinks about the taste.
    up = {'trunk': (-44, 0, 0), 'leg_front_left': (62, 0, -6), 'leg_front_right': (50, 0, 6), 'leg_back_left': (6, 0, 0), 'leg_back_right': (6, 0, 0), 'tail': (-20, 0, 0)}
    g.move('LICK', 2.3, wag(0.5, 1.7, 36, 0.15, -20) + eyes((0.75, 'half'), (1.55, 'shut'), (1.95, 'open')) + [
        (0.15, {'trunk': (5, 0, 0), 'head': {'r': (12, 0, 0), 'p': (0, 0, 0)}, **body((0, 0, 0), (1.08, 0.86, 1.06)), **ears(-16)}),
        (0.42, {**up, 'trunk': (-50, 0, 0), 'head': {'r': (20, 0, 0), 'p': (0, 0.4, -0.9)}, **body((0, 0, 0), (0.96, 1.1, 0.98)), **ears(24)}),
        (0.5, {'tongue': {'p': (0, 0, 0), 'r': (0, 0, 0)}, 'jaw': (0, 0, 0)}),
        (0.62, {'trunk': (-44, 0, 0), 'head': {'r': (36, 0, 0), 'p': (0, 0, -1.4)}, 'tongue': {'p': (0, 0, -2.6), 'r': (24, 0, 0)}, 'jaw': (22, 0, 0), **ears(6)}),
        (0.86, {'trunk': (-48, 0, 0), 'head': {'r': (4, 0, 6), 'p': (0, 0.7, -0.9)}, 'tongue': {'p': (0, 0, -2.6), 'r': (-34, 0, 0)}, **ears(-12)}),
        (0.98, {'tongue': {'p': (0, 0, -0.6), 'r': (0, 0, 0)}, 'jaw': (6, 0, 0)}),
        (1.1, {'trunk': (-44, 0, 0), 'head': {'r': (36, 0, 0), 'p': (0, 0, -1.4)}, 'tongue': {'p': (0, 0, -2.6), 'r': (24, 0, 0)}, 'jaw': (22, 0, 0), **ears(6)}),
        (1.36, {'trunk': (-50, 0, 0), 'head': {'r': (0, 0, -6), 'p': (0, 0.8, -0.9)}, 'tongue': {'p': (0, 0, -2.6), 'r': (-38, 0, 0)}, **ears(-14), **body((0, 0, 0), (0.96, 1.1, 0.98))}),
        (1.5, {**up, 'trunk': (-40, 0, 0), 'head': {'r': (14, 0, 0), 'p': (0, 0.4, -0.5)}, 'tongue': {'p': (0, 0, 0), 'r': (0, 0, 0)}, 'jaw': (0, 0, 0)}),
        (1.7, {'trunk': (0, 0, 0), **legs(0), **body((0, 0, 0), (1.12, 0.8, 1.1)), 'head': {'r': (12, 0, 0), 'p': (0, 0, 0)}, **ears(34), 'tail': (0, 0, 0)}),
        (1.85, {**body((0, 0, 0), (1, 1.03, 1)), 'head': (-4, 0, 9), **ears(-14), 'jaw': (14, 0, 0)}), (1.95, {'jaw': (0, 0, 0)}), (2.05, {'jaw': (12, 0, 0)}), (2.3, rest | {'jaw': (0, 0, 0)} | body((0, 0, 0), (1, 1, 1)))])

    # It winds itself up for a second and then goes off. The mark should appear at 1.0.
    g.move('SHIVER_POP', 1.7, shake(0, 1.0, 5.5, slide=0.45, grow=True) + eyes((0.15, 'shut'), (1.02, 'wide'), (1.5, 'open')) + [
        (0.2, {'trunk': (4, 0, 0), 'head': (20, 0, 0), **ears(-34), 'tail': (50, 0, 0), 'body': {'s': (1.05, 0.93, 1.05)}, **legs(0, 0, 6)}),
        (0.95, {'trunk': (6, 0, 0), 'head': (28, 0, 0), **ears(-44), 'tail': (60, 0, 0), 'body': {'s': (1.16, 0.78, 1.14)}, **legs(0, 0, 12)}),
        (1.05, {'trunk': (-6, 0, 0), 'head': (-24, 0, 0), **ears(52, tip=58), 'tail': (-40, 0, 0), 'body': {'p': (0, 3.6, 0), 's': (0.84, 1.28, 0.86)}, **legs(0, 0, 24)}),
        (1.16, {'body': {'p': (0, 2.8, 0), 's': (1, 1.05, 1)}, **ears(38, tip=50)}),
        (1.26, {'trunk': (0, 0, 0), 'head': (10, 0, 0), 'body': {'p': (0, 0, 0), 's': (1.15, 0.8, 1.12)}, **legs(0, 0, 8), 'tail': (10, 0, 0)}),
        (1.36, {'head': (-6, 0, 0), **ears(-20), 'body': {'p': (0, 0, 0), 's': (0.98, 1.05, 0.98)}, **legs(0)}), (1.5, {'head': (0, 0, 0), **ears(8)}), (1.7, rest)])

    # Three hops to its left after a head that has got too heavy, a teeter, and one hop back to where it was.
    ks = [(0, body((0, 0, 0), (1, 1, 1), (0, 0, 0)))]
    for i, (x, lean) in enumerate(((2.2, 7), (4.6, 10), (7, 15))):
        t = 0.2 + 0.3 * i
        ks += [(t + 0.12, body((x - 1.2, 1.5, 0), (0.97, 1.06, 0.97), (0, 0, lean * 0.4))), (t + 0.22, body((x, 0, 0), (1.09, 0.86, 1.06), (0, 0, lean))), (t + 0.28, body((x, 0, 0), (1, 1, 1), (0, 0, lean * 0.6)))]
    g.move('STAGGER', 2.0, ks + wag(0.1, 1.95, 40, 0.24) + eyes((0.1, 'wide'), (1.65, 'open')) + [
        (0.18, {'head': (8, 0, 34), **ears(24, -20)}), (0.42, {'head': (4, 6, 22), **ears(-24, 30)}), (0.6, {'head': (10, 0, 38), **ears(24, -20)}), (0.74, {'head': (4, 6, 26), **ears(-24, 34)}), (0.92, {'head': (12, 0, 38), **ears(24, -20)}),
        (1.2, body((7, 0, 0), None, (0, 0, 17))), (1.2, {'head': (12, 0, 38), **ears(-10, 34), 'leg_back_right': (0, 0, 22), 'leg_front_right': (0, 0, 22)}),
        (1.36, body((7, 0, 0), (1.1, 0.84, 1.06), (0, 0, 4))), (1.42, {'head': (0, 0, 4), 'leg_back_right': (0, 0, 0), 'leg_front_right': (0, 0, 0)}),
        (1.52, body((3.6, 3, 0), (0.96, 1.08, 0.97), (0, 0, -6))), (1.52, {'head': (-10, 0, -14), **ears(40)}),
        (1.68, body((0, 0, 0), (1.12, 0.8, 1.1), (0, 0, 0))), (1.68, {'head': (12, 0, 0), **ears(10)}), (1.8, body((0, 0, 0), (0.99, 1.03, 0.99))), (1.8, {'head': (-4, 0, 0), **ears(-18)}), (2.0, {**body((0, 0, 0), (1, 1, 1), (0, 0, 0)), 'head': (0, 0, 0), **ears(0)})])

    # Look at it. Look at IT.
    fl = lambda s, r=0: {'leg_front_left': {'s': (1, s, 1), 'r': (r, 0, -7)}, 'leg_front_right': {'s': (1, s, 1), 'r': (r, 0, 7)}}
    high = {'trunk': {'r': (-13, 0, 0), 's': (1.08, 1.05, 1)}, **fl(1.36, 13), 'leg_back_left': (0, 0, -7), 'leg_back_right': (0, 0, 7)}
    g.move('PROUD', 2.6, eyes((0.38, 'half'), (2.3, 'open')) + wag(0.8, 2.1, 30, 0.2, -26) + [
        (0.16, {'trunk': {'r': (6, 0, 0), 's': (1, 1, 1)}, 'head': {'r': (20, 0, 0), 'p': (0, 0, 0)}, **ears(-20), 'body': {'s': (1.08, 0.86, 1.06)}, **fl(1)}),
        (0.36, {**high, 'trunk': {'r': (-17, 0, 0), 's': (1.1, 1.08, 1)}, 'head': {'r': (-16, 0, 0), 'p': (0, 1.2, 0)}, **ears(34), 'body': {'s': (0.98, 1.06, 0.98)}, 'tail': (-26, 0, 0)}),
        (0.55, {**high, 'head': {'r': (-6, 0, 0), 'p': (0, 1, 0)}, **ears(12), 'body': {'s': (1, 1, 1)}}),
        (1.1, {'head': {'r': (-9, 20, 5), 'p': (0, 1, 0)}, 'trunk': {'r': (-13, 0, 0), 's': (1.11, 1.07, 1)}}), (1.35, {'head': {'r': (-9, 20, 5), 'p': (0, 1, 0)}}),
        (1.8, {'head': {'r': (-9, -20, -5), 'p': (0, 1, 0)}, 'trunk': {'r': (-13, 0, 0), 's': (1.08, 1.05, 1)}, **ears(14)}), (2.15, {**high, 'head': {'r': (-9, -18, -5), 'p': (0, 1, 0)}}),
        (2.4, {'head': {'r': (6, 0, 0), 'p': (0, 0, 0)}, **ears(-10), 'body': {'s': (1.03, 0.95, 1.02)}}), (2.6, {**rest, 'trunk': {'r': (0, 0, 0), 's': (1, 1, 1)}, 'tail': (0, 0, 0), **fl(1), 'leg_front_left': {'s': (1, 1, 1), 'r': (0, 0, 0)}, 'leg_front_right': {'s': (1, 1, 1), 'r': (0, 0, 0)}, 'body': {'s': (1, 1, 1)}})])

    # You. Stamp, stamp. This way.
    ks = []
    for t in (0.3, 0.68):
        ks += [(t, {'leg_front_right': (-58, 0, 0), 'trunk': (-5, 0, -4), 'head': (-4, 0, 0), **ears(20)}), (t + 0.12, {'leg_front_right': (0, 0, 0), 'trunk': (3, 0, 0), 'head': (12, 0, 0), **ears(36)}), (t + 0.2, {'trunk': (0, 0, 0), 'head': (0, 0, 0), **ears(8)})]
    g.move('INVITE', 2.8, ks + eyes((1.55, 'shut'), (1.67, 'open')) + wag(1.3, 2.3, 42, 0.13) + [
        (0.12, {'head': (6, 0, 0), 'body': {'s': (1.04, 0.94, 1.03)}}), (0.3, {'body': {'s': (1, 1, 1)}}), (0.8, {'body': {'s': (1.05, 0.92, 1.04)}}), (0.95, {'body': {'s': (1, 1, 1)}}),
        (1.0, {'head': {'r': (2, -10, 0), 'p': (0, 0, 0)}}), (1.3, {'head': {'r': (-14, 82, 6), 'p': (-1.4, 0.8, -0.8)}, 'trunk': (0, 9, 0), **ears(26, 10)}), (1.42, {'head': {'r': (-8, 74, 0), 'p': (-1.4, 0.6, -0.8)}, **ears(6)}),
        (1.9, {'head': {'r': (-10, 74, 14), 'p': (-1.4, 0.6, -0.8)}, 'trunk': (0, 9, 0), **ears(16, 24)}), (2.3, {'head': {'r': (-8, 72, 0), 'p': (-1.4, 0.6, -0.8)}, 'trunk': (0, 8, 0), **ears(4)}),
        (2.6, {'head': {'r': (4, -6, 0), 'p': (0, 0, 0)}, 'trunk': (0, 0, 0), **ears(-12)}), (2.8, {'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **ears(0)})])

    # Its tongue out at you, and its eyes half shut.
    ks = []
    for i in range(5):
        t = 0.36 + 0.26 * i
        ks += [(t, {'head': (-20, 0, 12), 'trunk': (-3, 0, 0), **ears(-10), 'body': {'s': (0.99, 1.03, 0.99)}}), (t + 0.13, {'head': (-4, 0, 9), 'trunk': (2, 0, 0), **ears(24), 'body': {'s': (1.05, 0.94, 1.04)}})]
    out = {'tongue': {'p': (0, 0, -2.7), 'r': (28, 0, 0)}, 'jaw': (24, 0, 0)}
    g.move('LAUGH', 2.0, ks + eyes((0.28, 'half'), (1.8, 'open')) + wag(0.4, 1.7, 36, 0.18) + [
        (0.16, {'head': (12, 0, 0), 'tongue': {'p': (0, 0, 0), 'r': (0, 0, 0)}, 'jaw': (0, 0, 0)}), (0.3, out), (0.75, {'tongue': {'p': (0, 0, -2.7), 'r': (20, 14, 0)}}), (1.2, {'tongue': {'p': (0, 0, -2.7), 'r': (28, -14, 0)}}), (1.66, out),
        (1.8, {'tongue': {'p': (0, 0, 0), 'r': (0, 0, 0)}, 'jaw': (0, 0, 0), 'head': (4, 0, 0)}), (2.0, {**rest, 'body': {'s': (1, 1, 1)}})])

    # It can't wait. Four quick hops to a round, each facing another way.
    ks = []
    for i, turn in enumerate((26, -18, 14, -26)):
        t, was = 0.28 * i, (-26, 26, -18, 14)[i]
        ks += [(t, {**body((0, 0, 0), (1.1, 0.84, 1.08), (0, was, 0)), **ears(18, tip=0), 'head': (10, 0, 0)}), (t + 0.08, {**legs(0), **ears(-26)}),
               (t + 0.14, {**body((0, 2.4, 0), (0.95, 1.1, 0.96), (0, (turn + was) / 2, 0)), 'head': (-10, 0, 5 if i % 2 else -5)}), (t + 0.18, {**legs(0, 0, 8), **ears(30, tip=40)})]
    g.move('EAGER', 1.12, ks + wag(0, 1.12, 46, 0.112) + [(1.12, {**body((0, 0, 0), (1.1, 0.84, 1.08), (0, -26, 0)), **ears(18, tip=0), 'head': (10, 0, 0), **legs(0)})], loop=True)

    # Every hair on end at once, a shiver from nose to tail, and down again looking pleased.
    fizz = [(0.2 + 0.05 * i, {'bristles': {'s': (1.82 + 0.1 * (-1) ** i,) * 3}, 'body': {'r': (0, 0, 2.4 * (-1) ** i * (1 - i / 20))}}) for i in range(19)]
    g.move('BRISTLE', 1.5, fizz + wag(0.2, 1.45, 30, 0.1, -36) + eyes((0.08, 'wide'), (0.95, 'half'), (1.4, 'open')) + [
        (0, rest | {'bristles': {'s': (1, 1, 1)}, 'body': {'r': (0, 0, 0), 's': (1, 1, 1), 'p': (0, 0, 0)}}), (0.12, {'bristles': {'s': (1.95, 1.95, 1.95)}, 'body': {'s': (0.95, 1.12, 0.96), 'p': (0, 1.2, 0)}, 'head': (-12, 0, 0), **ears(64, tip=20), **legs(0, 0, 9)}),
        (0.24, {'body': {'s': (1.03, 0.98, 1.02), 'p': (0, 0, 0)}, **ears(52, tip=16)}), (0.95, {'head': (-8, 0, 0), **ears(48, tip=12)}), (1.15, {'bristles': {'s': (1.8, 1.8, 1.8)}, 'head': (4, 0, 12), **ears(4), 'body': {'r': (0, 0, 0)}}), (1.3, {'bristles': {'s': (1, 1, 1)}, 'body': {'s': (1.05, 0.93, 1.04)}, **legs(0)}), (1.5, rest | {'bristles': {'s': (1, 1, 1)}, 'body': {'r': (0, 0, 0), 's': (1, 1, 1), 'p': (0, 0, 0)}})])
    # Flat on its front with a leg to each corner, wherever it happens to be going.
    flat_out = {'body': {'p': (0, -3.4, 0), 's': (1.06, 0.94, 1.05)}, 'leg_front_left': (-84, -34, 0), 'leg_front_right': (-84, 34, 0), 'leg_back_left': (84, 34, 0), 'leg_back_right': (84, -34, 0)}
    g.move('SLIDE', 1.2, wag(0, 1.2, 40, 0.15, -20) + [(0, {**flat_out, 'body': {**flat_out['body'], 'r': (0, 0, 0)}, **look('wide'), 'trunk': (0, 0, 0), 'head': (-12, 0, -5), **ears(28, tip=30)}), (0.3, {'head': (-14, 5, 0), **ears(40, tip=44), 'body': {'r': (0, 0, 2)}}), (0.6, {'head': (-12, 0, 5), **ears(28, tip=30), 'body': {'r': (0, 0, 0)}}), (0.9, {'head': (-14, -5, 0), **ears(40, tip=44), 'body': {'r': (0, 0, -2)}}),
        (1.2, {**flat_out, 'body': {**flat_out['body'], 'r': (0, 0, 0)}, **look('wide'), 'trunk': (0, 0, 0), 'head': (-12, 0, -5), **ears(28, tip=30)})], loop=True)

    # What was that?
    g.move('TILT', 0.8, wag(0.1, 0.75, 20, 0.2) + [(0, {'head': (0, 0, 0), **ears(0)}), (0.16, {'head': (-5, -4, 25), **ears(34, -10)}), (0.26, {'head': (-4, -4, 21), **ears(26, -6)}), (0.56, {'head': (-4, -4, 22), **ears(30, -8)}), (0.7, {'head': (2, 0, -3), **ears(-10)}), (0.8, {'head': (0, 0, 0), **ears(0)})])
    # Her head itches, and itches, and then: horns. At 1.3 what's on her head should change; until then they're too small to see.
    ks = []
    for i in range(1, 13):
        k = (1 if i % 2 else -1) * (0.35 + 0.65 * i / 12)
        ks.append((0.2 + 0.075 * i, {'head': (16 + 4 * i / 12, 0, 24 * k), 'ear_left': (0, 0, -34 * k), 'ear_right': (0, 0, -34 * k), 'trunk': (3, 0, 6 * k), 'bud_left': {'r': (0, 0, 7 * k), 's': (1 + 0.02 * i, 1 + 0.045 * i, 1 + 0.02 * i)}, 'bud_right': {'r': (0, 0, 7 * k), 's': (1 + 0.02 * i, 1 + 0.045 * i, 1 + 0.02 * i)}}))
    small, whole = (0.08, 0.08, 0.08), (1, 1, 1)
    grows = [(0, {f'horns_{n}': {'s': (*small, 1)} for n in SHAPES}), (1.3, {f'horns_{n}': {'s': (*small, 1)} for n in SHAPES}), (1.42, {f'horns_{n}': {'s': (0.6, 0.62, 0.6)} for n in SHAPES}), (1.52, {f'horns_{n}': {'s': (0.58, 0.55, 0.58)} for n in SHAPES}),
             (1.72, {f'horns_{n}': {'s': (1.14, 1.16, 1.14)} for n in SHAPES}), (1.86, {f'horns_{n}': {'s': (0.96, 0.95, 0.96)} for n in SHAPES}), (2.0, {f'horns_{n}': {'s': whole} for n in SHAPES}), (3.0, {f'horns_{n}': {'s': whole} for n in SHAPES})]
    g.move('HORNS_COME_IN', 3.0, ks + grows + wag(0.1, 1.1, 20, 0.2) + wag(1.75, 2.9, 46, 0.13, -20) + eyes((0.2, 'half'), (0.9, 'shut'), (1.42, 'wide'), (2.05, 'half'), (2.75, 'open')) + [
        (0, rest | {'body': {'s': whole, 'p': (0, 0, 0)}, 'bud_left': {'r': (0, 0, 0), 's': whole}, 'bud_right': {'r': (0, 0, 0), 's': whole}}),
        (1.22, {'head': (34, 0, 0), 'trunk': (8, 0, 0), **ears(-30), 'body': {'s': (1.08, 0.86, 1.06), 'p': (0, 0, 0)}, 'bud_left': {'r': (0, 0, 0), 's': (1.3, 1.6, 1.3)}, 'bud_right': {'r': (0, 0, 0), 's': (1.3, 1.6, 1.3)}}),
        (1.42, {'head': (-6, 0, 0), 'trunk': (0, 0, 0), **ears(46), 'body': {'s': (0.94, 1.1, 0.96), 'p': (0, 1.6, 0)}}), (1.6, {'head': (6, 0, 0), **ears(20), 'body': {'s': (1.05, 0.93, 1.04), 'p': (0, 0, 0)}}), (1.8, {'head': (-4, 0, 0), 'body': {'s': whole}}),
        # And a toss, so that everybody sees.
        (2.0, {'head': (10, 18, 0), 'trunk': (3, 0, 0), **ears(-14)}), (2.24, {'head': (17, -18, -15), 'trunk': (-10, 0, 0), 'leg_front_left': (10, 0, 0), 'leg_front_right': (10, 0, 0), **ears(32)}), (2.42, {'head': (11, -20, -8), 'trunk': (-9, 0, 0), **ears(12)}), (2.72, {'head': (11, -20, -8), 'trunk': (-9, 0, 0), 'leg_front_left': (9, 0, 0), 'leg_front_right': (9, 0, 0)}),
        (3.0, rest | {'body': {'s': whole, 'p': (0, 0, 0)}, 'bud_left': {'r': (0, 0, 0), 's': whole}, 'bud_right': {'r': (0, 0, 0), 's': whole}})])

    # The bell. A good sniff at it, her head through the strap, off with the blanket, and then she's an elder, and nods to say so.
    # The blanket is off her at 2.6, and that's when it should go. Her beard, strap and bell are there from the start: it's all in where they are.
    was, away = {'r': (0, 0, 0), 'p': (0, 0, 0), 's': (1, 1, 1)}, (0.04, 0.04, 0.04)
    ks = [(2.02 + 0.09 * i, {'trunk': (4, 0, (1 if i % 2 else -1) * (15 - i)), 'head': (4, 0, (-1 if i % 2 else 1) * 14), 'tail': (0, 0, (1 if i % 2 else -1) * 30)}) for i in range(6)]
    g.move('BELL_TAKEN', 4.0, ks + wag(0.2, 1.1, 26, 0.18) + wag(2.7, 3.9, 24, 0.3, -20) + eyes((0.55, 'shut'), (0.67, 'open'), (1.1, 'shut'), (1.75, 'open'), (2.62, 'half'), (3.1, 'shut'), (3.55, 'half'), (3.9, 'open')) + [
        (0, rest | {'body': {'s': (1, 1, 1), 'p': (0, 0, 0)}, 'blanket': was, 'elder_beard': {'s': away}, 'elder_grizzle': {'s': away}, 'elder_bell': {'r': (42, 0, 0), 'p': (0, 0.2, -13), 's': (1, 1, 1)}}),
        (0.3, {'head': {'r': (16, 0, 0), 'p': (0, 0, 0)}, 'trunk': (4, 0, 0), **ears(20, tip=26)}), (0.5, {'head': {'r': (26, 0, 6), 'p': (0, -0.4, -1.2)}}), (0.62, {'head': {'r': (18, 0, 6), 'p': (0, 0, -0.6)}}), (0.76, {'head': {'r': (27, 0, -4), 'p': (0, -0.4, -1.2)}}), (0.95, {'head': {'r': (4, 0, -9), 'p': (0, 0.2, 0)}, **ears(-8)}),
        (1.05, {'elder_bell': {'r': (42, 0, 0), 'p': (0, 0.2, -13), 's': (1, 1, 1)}}),
        (1.35, {'head': {'r': (46, 0, 0), 'p': (0, -1, 0)}, 'trunk': (6, 0, 0), **ears(-46, tip=-20), 'body': {'s': (1.05, 0.92, 1.03)}, 'elder_bell': {'r': (34, 0, 0), 'p': (0, 4, -8), 's': (1.35, 1.3, 1)}}),
        (1.6, {'head': {'r': (34, 0, 0), 'p': (0, -0.6, 0)}, 'elder_bell': {'r': (12, 0, 0), 'p': (0, 3.6, -3), 's': (1.3, 1.25, 1)}}), (1.8, {'head': {'r': (-12, 0, 0), 'p': (0, 0.4, 0)}, 'trunk': (-4, 0, 0), **ears(34), 'body': {'s': (0.98, 1.05, 0.99)}, 'elder_bell': {'r': (0, 0, 0), 'p': (0, 0, 0), 's': (1, 1, 1)}}),
        (1.95, {**ears(0), 'body': {'s': (1, 1, 1)}, 'blanket': was, 'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (2.25, {'blanket': {'r': (-6, 0, 8), 'p': (0, 0.8, 2.4), 's': (1, 1, 1)}}), (2.42, {'blanket': {'r': (-34, 0, -8), 'p': (0, 0.4, 7), 's': (1, 0.9, 1)}}), (2.6, {'blanket': {'r': (-78, 0, 10), 'p': (0, -5.4, 11), 's': (1, 0.6, 1)}, 'trunk': (0, 0, 0), 'head': (-4, 0, 0)}),
        (3.6, {'blanket': {'r': (-78, 0, 10), 'p': (0, -5.4, 11), 's': (1, 0.6, 1)}}), (4.0, {'blanket': was}),
        (2.5, {'elder_beard': {'s': away}, 'elder_grizzle': {'s': away}}), (2.66, {'elder_beard': {'s': (1.1, 1.3, 1.1)}, 'elder_grizzle': {'s': (1.25, 1.25, 1.1)}, 'head': (-12, 0, 0), **ears(26)}), (2.8, {'elder_beard': {'s': (1, 0.92, 1)}, 'elder_grizzle': {'s': (0.95, 0.95, 1)}}), (2.92, {'elder_beard': {'s': (1, 1, 1)}, 'elder_grizzle': {'s': (1, 1, 1)}, 'head': (-13, 0, 0), 'trunk': (-9, 0, 0), **ears(10)}),
        (3.32, {'head': (27, 0, 0), 'trunk': (5, 0, 0), **ears(-16)}), (3.42, {'head': (27, 0, 0)}), (3.72, {'head': (-7, 0, 0), 'trunk': (-3, 0, 0), **ears(8)}), (4.0, rest | {'body': {'s': (1, 1, 1), 'p': (0, 0, 0)}, 'elder_beard': {'s': (1, 1, 1)}, 'elder_grizzle': {'s': (1, 1, 1)}, 'elder_bell': {'r': (0, 0, 0), 'p': (0, 0, 0), 's': (1, 1, 1)}})])
    # ---- And the rest ----

    # There's something under here. Three scrapes with one foot, a good sniff, and it's delighted whatever it was.
    scrape = lambda t: [(t, {'leg_front_left': {'r': (-14, 0, 0), 'p': (0, 1.6, 0)}, 'trunk': (4, 0, 0)}), (t + 0.1, {'leg_front_left': {'r': (-46, 0, 0), 'p': (0, 1.2, -0.4)}}), (t + 0.17, {'leg_front_left': {'r': (-34, 0, 0), 'p': (0, 0, 0)}, 'trunk': (9, 0, 0), 'body': {'p': (0, 0, -0.3)}}),
                        (t + 0.31, {'leg_front_left': {'r': (32, 0, 0), 'p': (0, 0, 0)}, 'trunk': (6, 0, 0), 'body': {'p': (0, 0, 0.3)}})]
    g.move('PAW', 2.1, wag(1.35, 2.05, 42, 0.14, -14) + eyes((1.62, 'shut'), (1.74, 'open')) + scrape(0.2) + scrape(0.56) + scrape(0.92) + [
        (0, rest | {'leg_front_left': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'body': {'p': (0, 0, 0)}}), (0.18, {'head': {'r': (32, 0, 0), 'p': (0, 0, 0)}, **ears(-12)}), (0.5, {'head': {'r': (36, 4, 0)}}), (0.86, {'head': {'r': (32, -4, 0)}}), (1.2, {'head': {'r': (34, 0, 0), 'p': (0, 0, 0)}, **ears(6)}),
        (1.3, {'leg_front_left': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'trunk': (13, 0, 0), 'body': {'p': (0, 0, 0)}, 'head': {'r': (46, 0, 0), 'p': (0, 0, -0.8)}}), (1.38, {'head': {'r': (39, 0, 0), 'p': (0, 0.2, -0.4)}}), (1.46, {'head': {'r': (47, 0, 0), 'p': (0, 0, -0.9)}}), (1.54, {'head': {'r': (39, 0, 0), 'p': (0, 0.2, -0.4)}}),
        (1.62, {'trunk': (12, 0, 0), 'head': {'r': (46, 0, 0), 'p': (0, 0, -0.8)}}), (1.82, {'trunk': (-3, 0, 0), 'head': {'r': (-8, 0, 9), 'p': (0, 0, 0)}, **ears(26)}), (2.1, rest)])

    # Back, back, and then all of it at once behind its forehead. It meets what it's after at 0.5.
    g.move('BUTT', 1.1, eyes((0.44, 'shut'), (0.7, 'open')) + [
        (0.3, {**body((0, 0, 2.6), (1.08, 0.86, 0.96), (0, 0, 0)), 'trunk': (8, 0, 0), 'head': (44, 0, 0), **ears(-20), 'tail': (-20, 0, 0)}), (0.38, body((0, 0, 3), (1.1, 0.84, 0.94))),
        (0.5, {**body((0, 0.8, -6), (0.94, 1, 1.14), (4, 0, 0)), 'trunk': (4, 0, 0), 'head': (56, 0, 0), **ears(-46), **legs(24, 24)}), (0.6, {**body((0, 0, -4.5), (1.08, 0.94, 0.9), (0, 0, 0)), 'head': (30, 0, 0), **ears(40), **legs(-10)}),
        (0.8, {**body((0, 0, -1.4), (1, 1.02, 1)), 'head': (-10, 0, 8), 'trunk': (0, 0, 0), **ears(-16), **legs(0)}), (1.1, {**rest, **body((0, 0, 0), (1, 1, 1))})])
    # Folded up with its nose along its side, and its side going up and down.
    curl = {'body': {'p': (0, -3.8, 0)}, **legs(-86, -80, 0), 'head': {'r': (14, 74, 0), 'p': (-1.6, -2.6, -0.4)}, 'tail': (40, 0, 20), **ears(-34, -20)}
    g.move('NAP', 5, [(0, {**curl, **look('shut'), 'trunk': {'s': (1, 1, 1)}}), (1.2, {'trunk': {'s': (1.08, 1.09, 1)}}), (1.5, {'trunk': {'s': (1.08, 1.09, 1)}}), (2.5, {'trunk': {'s': (1, 1, 1)}}), (3.7, {'trunk': {'s': (1.08, 1.09, 1)}}), (4, {'trunk': {'s': (1.08, 1.09, 1)}}),
                      (3.0, ears(-34, -20)), (3.08, ears(-4, -20)), (3.16, ears(-44, -20)), (3.24, ears(-14, -20)), (3.4, ears(-34, -20)), (0.6, {'tail': (40, 0, 20)}), (0.75, {'tail': (20, 0, 46)}), (1.0, {'tail': (40, 0, 8)}), (1.2, {'tail': (40, 0, 20)}), (5, {**curl, **look('shut'), 'trunk': {'s': (1, 1, 1)}})], loop=True)
    # Round and round, as a goat chews.
    ks = [(0.2 * i, {'jaw': {'r': (0 if i % 2 else 16, 0, 0), 'p': ((0, 0.6, 0, -0.6)[i % 4], 0, 0)}, 'head': (6 if i % 2 else 2, 0, (0, 3, 0, -3)[i % 4]), **ears(-4 if i % 2 else 8)}) for i in range(9)]
    g.move('MUNCH', 1.6, ks + wag(0, 1.6, 20, 0.4) + [(0, look('half')), (1.6, look('half'))], loop=True)
    ks = [(0.4 + 0.12 * i, {'leg_front_left': (30 if i % 2 else -40, 0, -6), 'leg_front_right': (-40 if i % 2 else 30, 0, 6)}) for i in range(7)]
    g.move('GREET', 1.7, ks + wag(0.3, 1.6, 44, 0.13, -10) + [
        (0.16, {'trunk': (6, 0, 0), 'head': (14, 0, 0), **body((0, 0, 0), (1.1, 0.82, 1.08)), **ears(-20)}), (0.4, {'trunk': (-56, 0, 0), 'head': (38, 0, 0), **body((0, 0, 0), (0.95, 1.1, 0.97)), **ears(36)}),
        (0.75, {'trunk': (-48, 0, 5), 'head': (34, 0, 8), **ears(-6)}), (1.12, {'trunk': (-54, 0, -5), 'head': (38, 0, -8), **ears(16), **body((0, 0, 0), (0.97, 1.06, 0.98))}),
        (1.36, {'trunk': (0, 0, 0), **legs(0), **body((0, 0, 0), (1.14, 0.78, 1.1)), 'head': (14, 0, 0), **ears(40)}), (1.5, {**body((0, 0, 0), (0.99, 1.03, 0.99)), 'head': (-4, 0, 0), **ears(-16)}), (1.7, {**rest, **body((0, 0, 0), (1, 1, 1))})])
    # In, in, in, and out, at 0.72, with all four feet off the ground.
    def sneeze(a):
        return [(a, {**body((0, 0, 0), None, (0, 0, 0)), 'jaw': (0, 0, 0)}), (a + 0.06, {'head': (28, 0, 0), 'trunk': (6, 0, 0), **ears(-46, tip=-10), 'jaw': (26, 0, 0), **body((0, 2, 2.4), (1.12, 0.84, 1.1)), **legs(0, 0, 20)}),
                (a + 0.2, {**body((0, 0, 2), (1.08, 0.88, 1.06)), **legs(0, 0, 10), 'jaw': (0, 0, 0), **ears(34)}), (a + 0.34, {'head': (6, 0, 16), 'trunk': (0, 0, 0), **ears(-20), **body((0, 0, 1), (1, 1.02, 1))}), (a + 0.44, {'head': (4, 0, -12), **ears(14), **legs(0)})]
    g.move('SNEEZE', 1.4, sneeze(0.72) + wag(0, 0.66, 26, 0.2) + [(0.78, {'tail': (44, 0, 0)})] + wag(0.92, 1.38, 46, 0.12) + eyes((0.4, 'half'), (0.62, 'shut'), (0.98, 'open')) + [
        (0.2, {'head': (-10, 0, 0), 'body': {'s': (1, 1.02, 1)}}), (0.3, {'head': (-6, 0, 0)}), (0.4, {'head': (-20, 0, 0), 'body': {'s': (1.02, 1.05, 1)}, **ears(12)}), (0.5, {'head': (-16, 0, 0)}), (0.64, {'head': (-34, 0, 0), 'trunk': (-6, 0, 0), 'body': {'s': (1.04, 1.1, 1)}, **ears(26)}), (1.4, {**rest, **body((0, 0, 0), (1, 1, 1))})])
    # As a creeper does, at the wrong end of which nobody would laugh. Then it sneezes, at 1.7.
    g.move('SWELL', 2.4, [(t, {'body': {'r': p['body']['r']}}) for t, p in shake(0.3, 1.64, 4, beat=0.0558, grow=True)] + sneeze(1.7) + eyes((0.3, 'wide'), (1.6, 'shut'), (1.98, 'open')) + [
        (0.2, {'body': {'s': (1.06, 0.94, 1.06)}, 'trunk': {'s': (1, 1, 1)}, 'head': (6, 0, 0)}), (1.0, {'body': {'s': (1.08, 1.06, 1.06)}, 'trunk': {'s': (1.18, 1.16, 1.06)}, **ears(20), **legs(0, 0, 8), 'head': (-6, 0, 0)}),
        (1.6, {'body': {'s': (1.14, 1.14, 1.1)}, 'trunk': {'s': (1.32, 1.28, 1.1)}, **ears(48), **legs(0, 0, 14), 'head': (-16, 0, 0), 'tail': (-40, 0, 0)}), (1.78, {'trunk': {'s': (0.92, 0.92, 0.96)}, 'tail': (30, 0, 0)}), (2.0, {'trunk': {'s': (1, 1, 1)}}), (2.4, {**rest, **body((0, 0, 0), (1, 1, 1))})])
    ks = []
    for i in range(1, 15):
        k = (1 if i % 2 else -1) * math.sin(math.pi * i / 15)
        ks.append((0.2 + 0.07 * i, {'trunk': (0, 0, 20 * k), 'head': (10, 0, -34 * k), 'ear_left': (0, 0, -60 * k), 'ear_right': (0, 0, -60 * k), 'ear_tip_left': (0, 0, 50 * k), 'ear_tip_right': (0, 0, 50 * k), 'tail': (0, 0, 50 * k), 'thread_end': (0, 0, 60 * k)}))
    g.move('SHAKE_DRY', 1.6, ks + eyes((0.18, 'shut'), (1.3, 'open')) + [(0.2, {**legs(0, 0, 14), 'trunk': (0, 0, 0), 'head': (12, 0, 0), 'body': {'s': (1.05, 0.93, 1.03)}}), (1.25, {**legs(0, 0, 14), 'body': {'s': (1.03, 0.97, 1.02)}}), (1.42, {'head': (-4, 0, 0), 'body': {'s': (1, 1.03, 1)}}), (1.6, {**rest, 'body': {'s': (1, 1, 1)}})])
    # Dead as anything, for nearly two seconds.
    dead = {'body': {'r': (0, 0, -90), 'p': (7, 0, 0)}, **legs(-12, 12, 0), 'head': (-14, 0, -10), **ears(10, 84)}
    # Its tail can't help it: once, once more, and all the time as it gets up.
    flick = lambda t: [(t, {'tail': (0, 0, 0)}), (t + 0.12, {'tail': (-12, 0, 44)}), (t + 0.34, {'tail': (0, 0, -16)}), (t + 0.5, {'tail': (0, 0, 0)})]
    g.move('PLAY_DEAD', 3.4, [(0, {'tail': (0, 0, 0)})] + flick(1.0) + flick(2.05) + wag(2.7, 3.35, 42, 0.13) + [(t, p) for t, p in eyes((0.4, 'shut'), (3.0, 'open')) if t < 1 or t > 2.9] + [
        (0.16, {'body': {'r': (0, 0, 5), 'p': (0, 0, 0)}, 'head': (-26, 0, 10), **ears(20), **legs(0)}), (0.42, dead), (0.52, {'body': {'r': (0, 0, -82), 'p': (7, 0, 0)}}), (0.62, dead),
        # Has everyone gone?
        (1.7, {'eye_left': {'s': (1, 0.1, 1, 1)}, 'lid_left': {'p': (1.3, 0, -1.25, 1)}}), (1.8, {'eye_left': {'s': (1.15, 1.15, 1, 1)}, 'lid_left': {'p': (0, 0, 0, 1)}}), (2.3, dead), (2.5, {'head': (-14, 26, -10)}), (2.75, {**dead, 'eye_left': {'s': (1.15, 1.15, 1, 1)}}),
        (2.95, {'body': {'r': (0, 0, -30), 'p': (3, 5, 0)}, **ears(-30), 'head': (0, 0, 0)}), (3.1, {'body': {'r': (0, 0, 0), 'p': (0, 0, 0), 's': (1.12, 0.8, 1.1)}, **legs(0), **ears(30)}), (3.4, {**rest, 'body': {'r': (0, 0, 0), 'p': (0, 0, 0), 's': (1, 1, 1)}})])
    # Short of the edge in front of it: hooves over, back legs going like anything, and down the side of it on to its tail. It doesn't mind.
    still = {**body((0, 0, 0), (1, 1, 1), (0, 0, 0)), 'trunk': (0, 0, 0), 'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **ears(0), 'tail': (0, 0, 0), **legs(0)}
    sat = {'trunk': (-26, 0, 0), 'leg_front_left': (24, 0, -8), 'leg_front_right': (24, 0, 8), 'leg_back_left': (-78, -16, 0), 'leg_back_right': (-78, 16, 0)}
    ks = []
    for i in range(9):
        k = 1 if i % 2 else -1
        ks.append((0.16 + 0.09 * i, {'leg_back_left': (-10 + 52 * k, 0, 0), 'leg_back_right': (-10 - 52 * k, 0, 0), **ears(18 + 14 * k)}))
    g.move('FLUB_SCRABBLE', 2.7, ks + wag(0.1, 2.6, 34, 0.17) + eyes((0.1, 'wide'), (1.24, 'shut'), (1.4, 'open'), (1.55, 'shut'), (2.1, 'open')) + [
        (0.12, {**body((0, 6.5, 0), (0.95, 1.1, 1), (0, 0, 0)), 'trunk': (-58, 0, 0), 'leg_front_left': (-30, 0, -10), 'leg_front_right': (-30, 0, 10), 'head': {'r': (34, 0, 0), 'p': (0, 0, 0)}}),
        (0.4, {**body((0, 7, 0), (1, 1, 1), (0, 0, 4)), 'trunk': (-54, 0, 0)}), (0.66, body((0, 7, 0), (1, 1, 1), (0, 0, -4))),
        (0.9, {**body((0, 6, 0), (0.98, 1.05, 1), (0, 0, 0)), 'trunk': (-60, 0, 0), 'head': {'r': (16, 0, 0), 'p': (0, 0, 0)}, 'leg_front_left': (-24, 0, -10), 'leg_front_right': (-24, 0, 10), **legs_back(0), **ears(-10)}),
        (1.16, {**body((0, 0.5, 1), (0.92, 1.14, 0.96)), 'trunk': (-52, 0, 0), 'leg_front_left': (-70, 0, -10), 'leg_front_right': (-70, 0, 10), 'head': {'r': (-10, 0, 0), 'p': (0, 0, 0)}, **ears(62, tip=56), 'leg_back_left': (-40, -8, 0), 'leg_back_right': (-40, 8, 0)}),
        (1.28, {**sat, **body((0, -4.2, 2), (1.18, 0.74, 1.14)), 'head': {'r': (26, 0, 0), 'p': (0, 0, 0)}, **ears(-20)}), (1.4, {**sat, **body((0, -4.2, 2), (0.98, 1.05, 0.98)), 'head': {'r': (4, 0, 0), 'p': (0, 0, 0)}, **ears(14)}),
        (1.5, {**sat, **body((0, -4.2, 2), (1, 1, 1))}),
        *[(1.6 + 0.09 * i, {'head': (8, 26 * k, -10 * k), 'ear_left': (0, 0, -44 * k), 'ear_right': (0, 0, -44 * k), 'ear_tip_left': (0, 0, 36 * k), 'ear_tip_right': (0, 0, 36 * k)}) for i, k in enumerate((1, -1, 1, -1, 0.5, 0))],
        (2.2, {**sat, **body((0, -4.2, 2), (1.1, 0.88, 1.08)), **ears(-10)}), (2.36, {**still, **body((0, 3, 0.8), (0.94, 1.12, 0.95)), **legs(0, 0, 8), 'trunk': (-6, 0, 0), 'head': (-8, 0, 0), **ears(-26)}),
        (2.5, {**body((0, 0, 0), (1.13, 0.8, 1.1)), **legs(0), 'trunk': (0, 0, 0), 'head': (12, 0, 0), **ears(34)}), (2.7, still)])
    # Down on it, but not for long: ears going round like oars, and then down hard on its tail. And up again as if it had meant to.
    ks = []
    for i in range(9):
        t, a = 0.18 + 0.08 * i, math.pi / 2 * i
        ks.append((t, {'ear_left': (0, 40 * math.cos(a), -55 * math.sin(a)), 'ear_right': (0, 40 * math.cos(a), -55 * math.sin(a)), 'ear_tip_left': (0, 0, -20), 'ear_tip_right': (0, 0, 20)}))
    g.move('FLUB_SIT', 2.5, ks + wag(0.1, 2.3, 34, 0.17) + eyes((0.14, 'wide'), (1.0, 'shut'), (1.14, 'open'), (1.62, 'half'), (2.3, 'open')) + [
        (0.08, {**body((0, 0, 0), (1.15, 0.76, 1.12), (0, 0, 0)), 'head': (14, 0, 0), 'trunk': (0, 0, 0)}), (0.2, {**body((0, 0, 0), (1, 1.04, 1), (0, 0, 10)), 'head': (-10, 0, -14), **legs(0, 0, 4)}),
        (0.38, {**body((0, 0, 0), (1, 1, 1), (-9, 0, -13)), 'head': (6, 0, 18)}), (0.56, {**body((0, 0, 0), (1, 1, 1), (8, 0, 14)), 'head': (-14, 0, -18)}), (0.74, {**body((0, 0, 0), (1, 1, 1), (-13, 0, -7)), 'trunk': (-8, 0, 0), 'head': (12, 0, 12)}),
        (0.88, {**body((0, 0.4, 1), (0.96, 1.08, 0.97), (-10, 0, 0)), 'trunk': (-20, 0, 0), 'head': (-10, 0, 0), **ears(50), 'leg_back_left': (-30, 0, 0), 'leg_back_right': (-30, 0, 0)}),
        (1.0, {**sat, **body((0, -4.2, 1.6), (1.2, 0.7, 1.16), (0, 0, 0)), 'head': (28, 0, 0), **ears(56, tip=50)}), (1.1, {**sat, **body((0, -4.2, 1.6), (0.97, 1.06, 0.98), (0, 0, 0)), 'head': (0, 0, 0), **ears(-30)}), (1.28, {**sat, **body((0, -4.2, 1.6), (1, 1, 1)), 'head': (2, 0, 14), **ears(0)}),
        (1.4, {**sat, **body((0, -4.2, 1.6), (1.1, 0.86, 1.08)), 'head': (14, 0, 0)}), (1.54, {**still, **body((0, 4, 0.6), (0.92, 1.14, 0.94)), **legs(0, 0, 10), 'head': (-10, 0, 0), **ears(-30)}),
        (1.68, {**body((0, 0, 0), (1.12, 0.82, 1.1)), **legs(0), 'head': (8, 0, 0), **ears(36)}), (1.84, {**body((0, 0, 0), (1, 1, 1)), 'trunk': {'r': (-12, 0, 0), 's': (1.08, 1.05, 1)}, 'head': {'r': (-10, 0, 0), 'p': (0, 1, 0)}, 'leg_front_left': {'r': (12, 0, -7), 's': (1, 1.33, 1)}, 'leg_front_right': {'r': (12, 0, 7), 's': (1, 1.33, 1)}, **ears(16)}),
        (1.68, {'leg_front_left': {'s': (1, 1, 1)}, 'leg_front_right': {'s': (1, 1, 1)}, 'trunk': {'r': (0, 0, 0), 's': (1, 1, 1)}}),
        (2.2, {'trunk': {'r': (-12, 0, 0), 's': (1.08, 1.05, 1)}, 'head': {'r': (-10, 12, 5), 'p': (0, 1, 0)}, 'leg_front_left': {'r': (12, 0, -7), 's': (1, 1.33, 1)}, 'leg_front_right': {'r': (12, 0, 7), 's': (1, 1.33, 1)}, **ears(12)}),
        (2.5, {**still, 'trunk': {'r': (0, 0, 0), 's': (1, 1, 1)}, 'leg_front_left': {'r': (0, 0, 0), 's': (1, 1, 1)}, 'leg_front_right': {'r': (0, 0, 0), 's': (1, 1, 1)}})])
    # All its weight against its own thread, which goes off in front of it. Are you coming? Are you? Hop, hop.
    pull = lambda n: {**body((0, 0, 1 + n), (0.98, 0.97, 1.04 + 0.03 * n), (-10 - 4 * n, 0, 0)), 'head': {'r': (24, 0, 0), 'p': (0, 0, -0.8 * n)}, **ears(-26), 'thread_end': {'r': (-86, 0, 14), 's': (1, 1.5 + 0.35 * n, 1)}, **legs(-14, -14, 4)}
    slack = {'thread_end': {'r': (0, 0, 0), 's': (1, 1, 1)}}
    g.move('TUG', 2.8, eyes((0.28, 'shut'), (0.52, 'open'), (0.7, 'shut'), (1.0, 'open'), (1.5, 'shut'), (1.62, 'open')) + wag(1.0, 2.7, 44, 0.13) + [
        (0.0, slack), (0.12, {**body((0, 0, 0), (1.05, 0.92, 1.04), (4, 0, 0)), 'head': (10, 0, 0), **slack}), (0.3, pull(1)), (0.52, pull(0)), (0.74, pull(2)), (0.96, pull(1.6)),
        (1.12, {**still, **body((0, 0, 0), (1.06, 0.9, 1.04), (0, 0, 0)), **slack, **ears(30)}), (1.32, {**body((0, 0, 0), (1, 1, 1)), 'head': {'r': (-12, 80, 6), 'p': (-1.4, 0.7, -0.8)}, 'trunk': (0, 8, 0), **ears(14, 28)}),
        (1.8, {'head': {'r': (-8, 76, 14), 'p': (-1.4, 0.6, -0.8)}, 'trunk': (0, 8, 0), **ears(24, 10), **body((0, 0, 0), (1, 1, 1))}),
        (1.98, {**still, **body((0, 0, 0), (1.1, 0.84, 1.08)), 'head': {'r': (10, 0, 0), 'p': (0, 0, 0)}}), (2.1, {**body((0, 3, 0), (0.94, 1.1, 0.95)), **legs(0, 0, 6), 'head': (-10, 0, 6), **ears(-24)}), (2.24, {**body((0, 0, 0), (1.12, 0.82, 1.1)), **legs(0), 'head': (12, 0, 0), **ears(38)}),
        (2.38, {**body((0, 3.4, 0), (0.94, 1.1, 0.95)), **legs(0, 0, 6), 'head': (-10, 0, -6), **ears(-24)}), (2.54, {**body((0, 0, 0), (1.12, 0.82, 1.1)), **legs(0), 'head': (10, 0, 0), **ears(34)}), (2.8, {**still, **slack})])
    # Chin nearly on the ground, tail end up, and not a movement of yours missed.
    low = {**body(None, (1.05, 0.9, 1.03)), 'trunk': (13, 0, 0), 'head': {'r': (-16, 0, 0), 'p': (0, -2.2, -0.8)}, 'leg_front_left': (-30, 0, -6), 'leg_front_right': (-30, 0, 6)}
    g.move('WATCH', 2.4, eyes((1.5, 'shut'), (1.6, 'open')) + [(0, {**low, **ears(16, tip=26, fwd=26), 'tail': (-8, 0, 34)}),
        (0.5, {'tail': (-8, 0, 34)}), (0.6, {'tail': (-8, 0, -34)}), (1.1, {'tail': (-8, 0, -34)}), (1.2, {'tail': (-8, 0, 34)}), (1.7, {'tail': (-8, 0, 34)}), (1.8, {'tail': (-8, 0, -34)}), (2.3, {'tail': (-8, 0, -34)}),
        (0.7, {'head': {'r': (-16, 9, 4), 'p': (0, -2.2, -0.8)}, 'trunk': (13, 0, 0), **ears(16, 24, tip=26, fwd=26)}), (1.4, {'head': {'r': (-16, -9, -4), 'p': (0, -2.2, -0.8)}, 'trunk': (13, 0, 0), **ears(24, 16, tip=26, fwd=26)}),
        (1.9, {'trunk': (13, 5, 3)}), (2.0, {'trunk': (13, -5, -3)}), (2.1, {'trunk': (13, 5, 3)}), (2.2, {'trunk': (13, -5, -3)}), (2.4, {**low, **ears(16, tip=26, fwd=26), 'tail': (-8, 0, 34)})], loop=True)
    # What's that on you? Three sniffs, and all the way round its mouth.
    ks = []
    for i in range(3):
        t = 0.24 + 0.2 * i
        ks += [(t, {'head': {'r': (-14, 0, 0), 'p': (0, 0.4, -1 - 0.4 * i)}, **ears(20)}), (t + 0.1, {'head': {'r': (-4, 0, 0), 'p': (0, 0, -1.4 - 0.4 * i)}, **ears(8)})]
    tongue = lambda x, y, tilt, rx=0: {'tongue': {'p': (x, y, -2.0), 'r': (rx, 0, tilt)}}
    g.move('LIP_LICK', 2.1, ks + wag(0.2, 2.0, 34, 0.16) + eyes((0.9, 'half'), (1.55, 'shut'), (1.85, 'open')) + [
        (0.14, {'trunk': (4, 0, 0)}), (0.8, {'trunk': (4, 0, 0), 'tongue': {'p': (0, 0, 0), 'r': (0, 0, 0)}, 'jaw': (0, 0, 0)}),
        (0.94, {**tongue(1.4, 0, -20), 'jaw': (18, 0, 0), 'head': {'r': (-4, 0, 6), 'p': (0, 0, -1)}}), (1.06, tongue(1.7, 1.4, -70, -20)), (1.18, {**tongue(0, 2.2, 0, -40), 'head': {'r': (-10, 0, 0), 'p': (0, 0, -1)}}), (1.3, tongue(-1.7, 1.4, 70, -20)), (1.42, {**tongue(-1.4, 0, 20), 'jaw': (18, 0, 0), 'head': {'r': (-4, 0, -6), 'p': (0, 0, -1)}}),
        (1.55, {'tongue': {'p': (0, 0, 0), 'r': (0, 0, 0)}, 'jaw': (0, 0, 0)}), (1.66, {'jaw': (12, 0, 0), 'head': {'r': (6, 0, 0), 'p': (0, 0, 0)}, 'trunk': (0, 0, 0), **ears(-12)}), (1.78, {'jaw': (0, 0, 0)}), (2.1, still | {'trunk': (0, 0, 0)})])
    # The mark it wears comes up bright, at 0.35 to 1.2, and it can feel it.
    ks = []
    for i in range(1, 12):
        k = (1 if i % 2 else -1) * (1 - 0.05 * i)
        ks.append((0.3 + 0.08 * i, {'body': {'r': (0, 15 * k, 5 * k)}, 'head': (-12, -10 * k, 6 * k), 'ear_left': (0, 0, -34 - 16 * k), 'ear_right': (0, 0, 34 - 16 * k)}))
    tall = {'trunk': (-9, 0, 0), 'leg_front_left': {'r': (9, 0, -5), 's': (1, 1.26, 1)}, 'leg_front_right': {'r': (9, 0, 5), 's': (1, 1.26, 1)}}
    level = {'trunk': (0, 0, 0), 'leg_front_left': {'r': (0, 0, 0), 's': (1, 1, 1)}, 'leg_front_right': {'r': (0, 0, 0), 's': (1, 1, 1)}}
    g.move('FLARE', 1.7, ks + wag(0.25, 1.5, 46, 0.12, -20) + eyes((0.3, 'wide'), (0.55, 'half'), (1.45, 'open')) + [
        (0.14, {'body': {'s': (1.1, 0.82, 1.08), 'r': (0, 0, 0)}, 'head': (14, 0, 0), **ears(-20), **level}), (0.32, {'body': {'s': (0.93, 1.16, 0.95), 'r': (0, 0, 0)}, 'head': (-14, 0, 0), **ears(40), **tall}),
        (1.24, {'body': {'s': (0.97, 1.08, 0.98)}, **tall, 'ear_tip_left': (0, 0, -20), 'ear_tip_right': (0, 0, 20)}), (1.42, {'body': {'s': (1.08, 0.9, 1.06), 'r': (0, 0, 0)}, 'head': (8, 0, 0), **ears(16), **level}), (1.7, {**still, **level})])
    # ---- Flourishes. TUCK and HELD_POSE run as PRONK does, by how far through the hop it is, and the turning over is the entity's. ----
    off, down = pronk(1)[:3], pronk(1)[-4:]
    ball = {**body((0, 0, 0), (1.06, 0.95, 0.9), (0, 0, 0)), 'trunk': (0, 0, 0), 'leg_front_left': (82, 0, 0), 'leg_front_right': (82, 0, 0), 'leg_back_left': (-82, 0, 0), 'leg_back_right': (-82, 0, 0),
            'head': {'r': (52, 0, 0), 'p': (0, -1.6, 0.8)}, **ears(-40, tip=-30), 'tail': (70, 0, 0)}
    open_ = {'head': {'r': (-12, 0, 0), 'p': (0, 0, 0)}}
    level_head = lambda ks: [(t, {**p, 'head': {'r': p['head'], 'p': (0, 0, 0)}} if 'head' in p else p) for t, p in ks]
    g.move('TUCK', 1, level_head(off) + [(0.32, ball), (0.64, ball), (0.77, {**body((0, 0, 0), (0.95, 1.12, 0.96), (6, 0, 0)), **legs(-6, -6, 0), **open_, **ears(60, tip=56), 'tail': (-20, 0, 0)})] + level_head(down) + eyes((0.24, 'shut'), (0.72, 'open')))
    statue = {**body((0, 0, 0), (0.98, 1.05, 1), (0, 0, 0)), 'trunk': {'r': (-7, 0, 0), 's': (1.07, 1.03, 1)}, **legs(7, 0, 0), 'head': {'r': (-9, 0, 0), 'p': (0, 1.4, -0.3)}, **ears(20, tip=16), 'tail': (-26, 0, 0), 'thread_end': (0, 0, 0)}
    g.move('HELD_POSE', 1, level_head(off) + [(0.3, statue), (0.5, statue), (0.72, statue), (0.16, {'trunk': {'r': (0, 0, 0), 's': (1, 1, 1)}}), (0.82, {'trunk': {'r': (0, 0, 0), 's': (1, 1, 1)}})] + level_head(down) + eyes((0.28, 'half'), (0.8, 'open')))
    # Down, and that's that. Starts as its feet touch.
    braced = {**legs(-12, 12, 9), 'trunk': (0, 0, 0)}
    g.move('STAMP_LAND', 0.9, eyes((0.05, 'half'), (0.68, 'open')) + [
        (0, {**braced, **body((0, 0, 0), (0.97, 1.06, 0.97)), 'head': (-10, 0, 0), **ears(46, tip=46), 'tail': (-20, 0, 0)}), (0.05, {**braced, **body((0, 0, 0), (1.13, 0.76, 1.1)), 'head': (24, 0, 0), **ears(24, tip=-20, fwd=48), 'tail': (30, 0, 0)}),
        (0.11, {**braced, **body((0, 0.5, 0), (0.99, 1.03, 0.99)), 'head': (4, 0, 0), **ears(34, tip=30, fwd=30), 'tail': (-26, 0, 0)}), (0.17, {**braced, **body((0, 0, 0), (1.02, 0.97, 1.02)), 'head': (8, 0, 0), **ears(28, tip=16, fwd=38)}), (0.24, {**braced, **body((0, 0, 0), (1, 1, 1))}),
        (0.6, {**braced, **body((0, 0, 0), (1, 1, 1)), 'head': (6, 0, 0), **ears(28, tip=16, fwd=38), 'tail': (-26, 0, 0)}), (0.9, {**still})])

    # ---- The old goat's own. Nothing about it is in a hurry. ----
    chew = [(1.0 + 0.32 * i, {'jaw': {'r': (13 if i % 2 else 0, 0, 0), 'p': ((0, 0.7, 0, 0.7)[i % 4], 0, 0)}}) for i in range(13)]
    g.move('IDLE_OLD', 9, chew + [(2.25 * i, {'trunk': {'s': (1.04, 1.035, 1) if i % 2 else (1, 1, 1)}}) for i in range(5)] + eyes((3.3, 'half'), (5.3, 'shut'), (6.0, 'half'), (6.7, 'open')) + [
        (0, {'head': (4, 0, 0), **ears(-8), 'tail': (10, 0, 0)}), (1.4, {'head': (6, 9, 0)}), (3.0, {'head': (5, 12, 3)}), (4.6, {'head': (8, -4, 0)}), (5.6, {'head': (16, -8, -4)}), (6.6, {'head': (4, -16, 0)}), (7.8, {'head': (3, -13, 0)}), (9, {'head': (4, 0, 0), **ears(-8)}),
        (2.2, ears(-8)), (2.34, ears(-8, 16)), (2.5, ears(-8, -20)), (2.75, ears(-8)), (7.0, ears(-8)), (7.14, ears(18, -8)), (7.3, ears(-20, -8)), (7.55, ears(-8)),
        (6.6, {'tail': (10, 0, 0)}), (6.8, {'tail': (6, 0, 38)}), (7.0, {'tail': (6, 0, -34)}), (7.25, {'tail': (10, 0, 0)}), (9, {'tail': (10, 0, 0)}), (0, {'jaw': {'r': (0, 0, 0), 'p': (0, 0, 0)}})], loop=True)
    # One stamp. It ought to be enough.
    g.move('INVITE_OLD', 3.2, wag(1.2, 2.9, 22, 0.42) + eyes((0.9, 'half'), (2.7, 'open')) + [
        (0.3, {'head': (-6, 0, 0), 'trunk': (0, 0, 0)}), (0.7, {'leg_front_right': (-50, 0, 0), 'trunk': (-5, 0, -3), 'head': (-10, 0, 0), **ears(12)}), (0.86, {'leg_front_right': (0, 0, 0), 'trunk': (4, 0, 0), 'head': (16, 0, 0), **body((0, 0, 0), (1.04, 0.93, 1.03)), **ears(26)}), (1.05, {'trunk': (0, 0, 0), 'head': (4, 0, 0), **body((0, 0, 0), (1, 1, 1)), **ears(-6)}),
        (1.5, {'head': (2, 0, 0)}), (2.0, {'head': (-14, 48, 10), 'trunk': (0, 5, 0), **ears(8)}), (2.5, {'head': (-12, 50, 8), 'trunk': (0, 5, 0)}), (3.2, still)])
    # It only laughs once, and mostly through its nose.
    g.move('LAUGH_OLD', 2.6, wag(0.4, 2.4, 26, 0.36) + eyes((0.4, 'half'), (0.95, 'shut'), (1.7, 'half'), (2.4, 'open')) + [
        (0.5, {'head': (-6, 0, 7), 'jaw': (0, 0, 0), 'trunk': (0, 0, 0)}), (0.9, {'head': (-20, 0, 10), 'jaw': (4, 0, 0), 'trunk': (-3, 0, 0), **ears(10)}), (1.05, {'head': (-8, 0, 8), 'jaw': (20, 0, 0), 'trunk': (2, 0, 0), **ears(-14)}), (1.2, {'head': (-17, 0, 10), 'jaw': (8, 0, 0), 'trunk': (-2, 0, 0)}),
        (1.35, {'head': (-6, 0, 8), 'jaw': (18, 0, 0), 'trunk': (2, 0, 0), **ears(12)}), (1.55, {'head': (-12, 0, 9), 'jaw': (0, 0, 0), 'trunk': (0, 0, 0), **ears(-4)}), (2.1, {'head': (-8, 0, 8)}), (2.6, still)])
    # A slow nod, to an equal. Then round, in two stiff hops, and it ends with its back to you: turn the entity half about as this stops.
    about = lambda t, a, b: [(t, body((0, 0, 0), (1.05, 0.9, 1.04), (0, a, 0))), (t + 0.18, body((0, 2.6, 0), (0.96, 1.07, 0.97), (0, (a + b) / 2, 0))), (t + 0.36, body((0, 0, 0), (1.09, 0.84, 1.07), (0, b, 0))), (t + 0.52, body((0, 0, 0), (1, 1, 1), (0, b, 0)))]
    g.move('LEAVE_OLD', 4.4, wag(0.2, 2.2, 18, 0.5) + wag(2.8, 4.3, 26, 0.34) + eyes((0.75, 'shut'), (1.5, 'half'), (2.2, 'open')) + about(2.7, 0, 90) + about(3.5, 90, 180) + [
        (0, {'head': (0, 0, 0), 'trunk': (0, 0, 0), **body((0, 0, 0), (1, 1, 1), (0, 0, 0))}), (0.35, {'head': (-8, 0, 0), **ears(6)}), (0.95, {'head': (34, 0, 0), 'trunk': (5, 0, 0), **ears(-18)}), (1.4, {'head': (34, 0, 0), 'trunk': (5, 0, 0)}), (2.0, {'head': (-4, 0, 0), 'trunk': (0, 0, 0), **ears(0)}),
        (2.5, {'head': (0, -44, 0), **body((0, 0, 0), (1, 1, 1), (0, 0, 0))}), (3.2, {'head': (0, -30, 0), **ears(0)}), (4.0, {'head': (2, 0, 0)}), (4.4, {'head': (0, 0, 0), **ears(0)})], ends=True)

    limp = tuple(n for n in g.parts if n in HIDDEN or n.startswith(('ear', 'laden', 'bead', 'fell', 'thread', 'horn', 'dress', 'bud', 'bristles', 'elder', 'quilt', 'patch', 'ripe', 'struck', 'web', 'salt', 'cloud', 'hod', 'netzach', 'lid', 'eye')))
    g.settle(leave=limp, but=('PRONK', 'TUCK', 'HELD_POSE'))
    hangs(g)


RISES = {'PRONK': 14, 'TUCK': 14, 'HELD_POSE': 14}  # what the entity adds to these of its own, so that what's loose on it knows


def hangs(g):
    """What nobody holds up: the ends of its ears swing after the rest of them, its thread, bell and beard hang down whichever way up it is,
    and paper lifts as it falls."""
    own = lambda ks, t: g._at(ks, t)
    done = []
    for name, seconds, loop, tracks in g.moves:
        at = lambda part, what, t: own(tracks[(part, what)], t) if (part, what) in tracks else (1, 1, 1) if what == 's' else (0, 0, 0)
        n = round(seconds * 60)
        ts = [i / 60 for i in range(n + 1)]
        turn = [[sum(at(p, 'r', t)[k] for p in ('body', 'trunk', 'head')) for t in ts] for k in (0, 2)]
        sits = [[sum(at(p, 'r', t)[k] for p in ('body', 'trunk')) for t in ts] for k in (0, 2)]
        high = []
        for t in ts:
            u = max(0, min(1, (t / seconds - 0.16) / 0.68))
            high.append(at('body', 'p', t)[1] + 3 * at('body', 's', t)[1] + 9 * math.sin(math.radians(-at('trunk', 'r', t)[0])) + RISES.get(name, 0) * 4 * u * (1 - u))
        side = [at('body', 'p', t)[0] for t in ts]

        def around_(v, i):
            return v[i % n] if loop else v[max(0, min(n, i))]
        pull = lambda v, i: (around_(v, i + 2) - 2 * around_(v, i) + around_(v, i - 2)) * 900
        fall = lambda i: (around_(high, i - 1) - around_(high, i + 1)) * 30

        def spring(target, push, beat, slow):
            """How it swings, less where it would be if it were stiff."""
            w, x, v, out = 2 * math.pi * beat, target[0], 0.0, []
            for i in range(n * (3 if loop else 1) + 1):
                goal = around_(target, i)
                for _ in range(4):
                    v += (w * w * (goal - x) - 2 * slow * w * v + push(i)) / 240
                    x += v / 240
                out.append(x - goal)
            out = out[-(n + 1):]
            # And still by the end, or it would jump.
            return out if loop else [d * min(1, (n - i) / 9) for i, d in enumerate(out)]

        def put_(part, what, v, near=1.0):
            """Every third of these, and of those only what's needed."""
            ks = [(ts[i], *v[i]) for i in sorted({*range(0, n, 3), n})]
            was, g.thin = g.thin, near
            tracks[(part, what)] = g.fewer(ks)
            g.thin = was
        cap = lambda v, most: max(-most, min(most, v))
        tracks = dict(tracks)
        base = dict(tracks)
        now = lambda part, t: own(base[(part, 'r')], t) if (part, 'r') in base else (0, 0, 0)
        still_ = 0.35 if name == 'HELD_POSE' else 1
        for q, k in (('left', 1), ('right', -1)):
            # Up is less than nothing on its left, and more on its right.
            whole = [-k * (now(f'ear_{q}', t)[2] + now(f'ear_tip_{q}', t)[2] + turn[1][i]) for i, t in enumerate(ts)]
            d = spring(whole, lambda i: -26 * cap(pull(high, i), 260), 2.7, 0.24)
            put_(f'ear_tip_{q}', 'r', [(0, 0, now(f'ear_tip_{q}', t)[2] - k * still_ * cap(0.85 * d[i], 62)) for i, t in enumerate(ts)])
            # It's joined along its top edge, so folding up it would hang on by a corner: it slides across to its bottom one.
            bent = [max(0, -(38 + k * own(tracks[(f'ear_tip_{q}', 'r')], t)[2])) for t in ts]
            if any(bent): put_(f'ear_tip_{q}', 'p', [(-k * 2.6 * math.sin(math.radians(b)), -2.6 * (1 - math.cos(math.radians(b))), 0) for b in bent])
        if name != 'TUG':
            hang = [(-0.8 * cap(turn[0][i], 100), 0, -0.8 * cap(turn[1][i], 100)) for i in range(n + 1)]
            swing = [spring([h[k] for h in hang], (lambda i: -9 * cap(pull(side, i), 200)) if k else (lambda i: 0), 1.9, 0.2) for k in (0, 2)]
            up = [cap(0.55 * fall(i), 70) if fall(i) > 0 else 0 for i in range(n + 1)]
            put_('thread_end', 'r', [(hang[i][0] + cap(swing[0][i], 50), 0, hang[i][2] + cap(swing[1][i], 50) - (up[i] if loop or i < n else 0)) for i in range(n + 1)], 1.5)
            low = [spring([h[k] + w[i] for i, h in enumerate(hang)], lambda i: 0, 1.6, 0.2) for k, w in ((0, swing[0]), (2, swing[1]))]
            put_('thread_low', 'r', [(cap(low[0][i], 40), 0, cap(low[1][i], 40) - 0.5 * (up[i] if loop or i < n else 0)) for i in range(n + 1)], 1.5)
        hang = [[-0.85 * cap(v, 80) for v in sits[k]] for k in (0, 1)]
        ring = [spring(hang[0], lambda i: 5 * cap(pull(high, i), 200), 2.2, 0.16), spring(hang[1], lambda i: -9 * cap(pull(side, i), 200), 2.0, 0.16)]
        swung = [(cap(hang[0][i], 70) + cap(ring[0][i], 30), 0, cap(hang[1][i], 70) + cap(ring[1][i], 30)) for i in range(n + 1)]
        put_('bell_swings', 'r', swung, 1.5)
        put_('elder_bell_swings', 'r', [(x - at('elder_bell', 'r', t)[0], 0, z) for (x, _, z), t in zip(swung, ts)], 1.5)
        # Her patches hang straight down from her rump, fly up behind her as she falls, and lie out along the ground when she's down on it.
        lie = [max(0, -at('body', 'p', t)[1] - 1) for t in ts]
        put_('patch_3', 'r', [(max(0, cap(0.7 * hang[0][i] + 0.6 * ring[0][i], 60)) + 0.7 * cap(0.5 * max(0, fall(i)), 60) * (loop or 0 < i < n), 0, 0) for i in range(n + 1)], 1.5)
        put_('patch_5', 'r', [(cap(12 * lie[i], 62) + 0.5 * cap(0.5 * max(0, fall(i)), 60) * (loop or 0 < i < n), 0, 0) for i in range(n + 1)], 1.5)
        for i in range(12):
            f = lambda j, t: (4 if i < 8 else 11) * math.sin(2 * math.pi * (max(1, round(seconds * (0.7 + 0.12 * (i % 3)))) * t / seconds + i * 0.37)) - cap(0.9 * max(0, fall(j)), 66)
            first = 0 if loop else f(0, 0)
            put_(f'hod_tag_{i + 1}', 'r', [(f(j, t) if loop else (f(j, t) if 0 < j < n else 0), 0, 0) for j, t in enumerate(ts)], 2.0)
        # A beard goes where there's room for it.
        boxes = {p: v['boxes'] for p, v in g.parts.items()}
        for beard in ('beard_old', 'elder_beard'):
            for p in g.parts: g.parts[p]['boxes'] = boxes[p] if p.startswith(beard) else []
            lies = []
            for t in ts[::3] + ([ts[-1]] if n % 3 else []):
                for a in range(0, -121, -8):
                    if g.lowest({**tracks, (beard, 'r'): [(0.0, a, 0, 0)]}, t) > 0.05: break
                lies.append((t, a, 0, 0))
            if any(k[1] for k in lies): tracks[(beard, 'r')] = lies
        for p in g.parts: g.parts[p]['boxes'] = boxes[p]
        done.append((name, seconds, loop, tracks))
    g.moves = done


MADE = [make()]
trails()
