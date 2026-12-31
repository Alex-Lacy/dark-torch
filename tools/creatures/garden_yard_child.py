"""The Yard Child: a small plain field-stone child, not finished yet, who turns up one morning sitting in her own uncut block.

What the code does with her:
- Hidden to begin with: seat, and every mark in MARKS. `eyes` has her smile with it, and `mouth` is empty.
- In her block, after any movement: put both legs back to their rest (resetPose) and apply BOXED on top, which puts her toes in the notches
  and lifts her arms a little, off the walls. Then keep
  the block out of the ground, whichever way she tips: body.y = min(body.y, 24 - 6 * (|sin body.xRot| + |sin body.zRot|)).
- With the boat, put both arms back and apply CARRY; with anything in RAISED, put the right arm back and apply RAISE, or RAISE_WIDE with a hat in WIDE. Not in TICKLE, nor RING.
- With anything in LOW, put both arms back and apply LUG, and leave the arms where they are for every build. Not in POUR or PEER, which hold it themselves.
- Build: scale only chest_bulk, hips_bulk and the legs, which nothing hangs from, and move the arms, legs, neck and head by what BUILDS says.
- What rides on top of a hat (snail, boat) goes up by what HATS says."""
import math

from sculpt import *

STONE = hexes('59544e 6b655e 7a746b 898379 999388 aaa498 bdb7a9')
CUT = hexes('544f49 655f58 756f67 837e76 948e84 a8a297')
HAIR = hexes('423e3a 534e47 635d54 756e63 888174')
DARK_HORN = hexes('2c2523 3b302c 4c3e38 604f46')
EMBER = hexes('633b2d 86513b a66847 c28b60')
IRON = hexes('292c2c 363b3c 4b5253 626b6c 7d8583 999e98')
LEAF = hexes('384032 46513b 596446 707953 888c61 a2a378')
GOLD = hexes('584327 745931 8c703e a1864e b49c62 c6b17a')
WHITE = hexes('797a77 91928d adada3 c6c4b5')
SMOCK = hexes('b9b8b4 cbcac5 dcdbd6 eae9e4 f6f5f0')
RUST = hexes('573b2d 744d39 905f46 a77959')
POT = hexes('593c32 704b3e 855946 986850 ad795e bb9275')
WOOL = hexes('27232b 332e39 423a48 53485b 63566a')
PUMPKIN = hexes('663c24 80502f 995f36 ae7344 c18a55')
BARK = hexes('362a21 4d3929 634933 795d41 907354')
PALE_WOOD = hexes('947a53 a88e66 bba47b')
RED = hexes('552e2a 743e36 914f41 ac6752')
BRASS = hexes('574024 74572e 92723e aa8b50 c1a468 d1b881')
SHELL = hexes('4c3428 704a35 926345 aa7c55 c29a6c')
SNAIL = hexes('615d45 817c5c a19b74 bfb58d')

POOL = hexes('3f5f74 4f7288 62869b 7b9cae a3bcc7')

MARKS = ('horns', 'bucket', 'leaf_hat', 'pot', 'scarf', 'mask', 'hoop_held', 'boat', 'bell', 'feather', 'snail', 'band', 'eyes', 'mouth', 'hair',
         'ash_cap', 'broken_toy', 'star_wreath', 'glimmer_beetle', 'skipping_stone', 'raven', 'grey_apple', 'small_serpent', 'rain_hat', 'frog', 'tongs', 'gilt_circlet', 'hand_mirror', 'skipping_vine', 'bee',
         'paper_hat', 'paper_bird', 'shell_hat', 'moon_ball', 'miners_candle', 'clod',
         'bucket_full', 'hoop_home', 'boat_home')
# Carried low before her in both mittens, with LUG. The build moves neither arm then.
LOW = ('bucket_full', 'hoop_home', 'boat_home')
RIDERS = ('snail', 'glimmer_beetle', 'raven', 'small_serpent', 'frog', 'bee')
RAISED = ('bell', 'feather', 'broken_toy', 'skipping_stone', 'grey_apple', 'tongs', 'hand_mirror', 'paper_bird', 'clod')
# How far each hat lifts what's on top of her head.
HATS = {'bucket': 5, 'pot': 5, 'leaf_hat': 1.2, 'horns': 2.6, 'mask': 0, 'ash_cap': 5, 'star_wreath': 0, 'rain_hat': 6, 'gilt_circlet': 6, 'paper_hat': 5, 'shell_hat': 7, 'miners_candle': 1.5}
# What stands up out of these two is hidden under anything riding on them: pot_flower and bucket_handle.
# With any of these on, what RAISE holds is held further out, with RAISE_WIDE instead, or the two would meet.
WIDE = ('bucket', 'leaf_hat', 'pot', 'ash_cap', 'star_wreath', 'rain_hat', 'gilt_circlet', 'paper_hat', 'shell_hat', 'miners_candle', 'horns')
# And how far each thing she holds over her head lifts a rider: onto the masthead, or the top of the ball.
HELD = {'boat': 10, 'moon_ball': 12}


def build(k):
    """From -3, light, to 3, heavy, as the renderer has it: how much wider and deeper each bulk is, how far each thing moves (in units, out from
    her middle or up), how far her arms are held out (degrees) and how tall the whole of her is."""
    i = 3 - k
    chest, deep = (11, 9.2, 7.5, 6, 5.3, 4.6, 3.8)[i], (1.45, 1.3, 1.15, 1, 0.95, 0.9, 0.85)[i]
    hips = max(0.72, (chest + 0.4) / 6)
    leg = 1 + (hips - 1) * 0.6
    return {'chest_bulk': (chest / 5, 1, deep), 'hips_bulk': (hips, 1, deep), 'leg': (leg, 1, 1 + (deep - 1) * 0.5), 'arms_out': (chest - 5) / 2, 'arms_turn': k * (5.7 if k > 0 else 2.9),
            'legs_out': 1.5 * (leg - 1), 'head_up': (0, 0, 0, 0.4, 1.3, 2.2, 3)[i], 'tall': (0.85, 0.9, 0.95, 1, 1.03, 1.06, 1.09)[i]}


BUILDS = {k: build(k) for k in range(-3, 4)}

# What a dressed child wears over her smock, and what a carved child has from her carver, which is one small thing. All hidden to begin with. Show
# every part whose name starts with it. First draft by Opus, needs Astra review: outlines only, in flat grey, not coloured yet.
SMOCKS = ('smock_flyer', 'smock_pond', 'smock_player', 'smock_minder', 'smock_traveller')
TRIMS = ('trim_cuffs', 'trim_ripple', 'trim_sash', 'trim_pocket', 'trim_bedroll')
# How they follow her build. What's inside chest_bulk or hips_bulk is scaled with it already, as band is. These aren't scaled, only moved out to each side:
WITH_HIPS = ('smock_flyer_side', 'smock_pond_side', 'smock_minder_side', 'smock_minder_bow', 'trim_ripple_side', 'trim_pocket')  # as far as the side of her hips goes
WITH_CHEST = ('smock_player_tails', 'smock_traveller_side', 'smock_traveller_end', 'trim_sash_tail')  # as far as the side of her chest goes, which is what her arms do
WITH_LEGS = ('smock_player_thigh',)  # and these are scaled and moved just as her legs are


def ring(g, name, parent, at, radius, bits, wide, thick, of, rot=(0, 0, 0)):
    """A hoop facing the front, in straight bits. The first few are of the paler wood it was mended with."""
    g.part(name, parent, at, rot=rot)
    long = math.ceil(2 * radius * math.tan(math.pi / bits))
    for i in range(bits):
        g.part(f'{name}_bit{i}', name, (0, 0, 0), (-long / 2, -radius, -wide / 2, long, thick, wide, of(i), {'grow': -0.02 * (i % 2)}), rot=(0, 0, 360 * i / bits))


def make():
    g = Sculpt('YardChild', 'garden_yard/child', seed=31, note='A plain stone child, not finished yet. Which parts of her show is up to her yard.')
    face, plain = stone(STONE, base=4.5, rough=0.74), stone(STONE, base=3.9, rough=1.0, cracks=0.55)
    smooth = stone(STONE, base=3.3, rough=1.1, cracks=0.8)

    def rough(p):
        """Never dressed: slanting chisel strokes, paler along the top."""
        stroke = (p.round + 2 * p.y + round(2 * p.noise(p.X, p.Y, p.Z, 5))) % 6 if p.face not in ('top', 'bottom') else (p.x + p.y) % 5
        t = 2.1 + 0.7 * p.light + 1.0 * p.noise(p.X, p.Y, p.Z, 3) + (-1.4 if stroke == 0 else 0.8 if stroke == 1 else 0) + p.r.uniform(-0.3, 0.3)
        return pick(CUT, t + (0.8 if p.Y <= -8 and p.face != 'bottom' else 0))

    def hollow(p): return pick(CUT, 0) if p.r.random() < 0.8 else (67, 63, 58)

    def worn(p):
        """Where she sat: smooth, and palest in the middle."""
        if p.face != 'top': return hollow(p)
        return pick(CUT, 5.2 - 0.35 * max(abs(p.X + 0.5), abs(p.Z + 0.5)) + p.r.uniform(-0.2, 0.2))

    smock = stone(SMOCK, base=2.8, rough=0.18)

    # ---- Herself ----
    g.part('body', None, (0, 24, 0))
    g.part('hips', 'body', (0, -3, 0))
    g.part('hips_bulk', 'hips', (0, 0, 0), (-3, -3, -2, 6, 3, 4, smock, {'grow': 0.15}))
    g.part('chest', 'hips', (0, -3, 0))
    g.part('chest_bulk', 'chest', (0, 0, 0), (-2.5, -4, -2, 5, 4, 4, smock, {'grow': -0.1}))
    # Down inside her chest, until she's slim enough for it to show.
    g.part('neck', 'chest', (0, -4, 0), (-1.5, 0.3, -1.5, 3, 3, 3, plain))
    # Her smock: grey, for the code to tint.
    g.part('band', 'chest_bulk', (0, 0, 0), (-2.5, -4, -2, 5, 4, 4, lambda p: pick(SMOCK, 2.4 + 0.6 * p.light + (-1 if p.round % 3 == 0 else 0.4) - (1.2 if p.y == p.h - 1 else 0)) if p.face not in ('top', 'bottom') else None, {'grow': 0.12}))
    g.part('head', 'chest', (0, -4, 0), (-4, -7, -3.5, 8, 7, 7, face), (-4, -7, -3.5, 8, 2, 7, lambda p: None if p.face == 'bottom' else smooth(p), {'grow': 0.28}), (-3, -8, -2.5, 6, 1, 5, smooth, {'grow': 0.15}))
    # Two dents, as from a thumb: dark above, where they go in, and lit below.
    g.paint('head', 0, 'front', 1, 3, ['ab..ba', 'bc..cb'], {'a': STONE[1], 'b': STONE[2], 'c': STONE[5]})
    g.both('arm', 'chest', (2.6, -3.6, 0), (-0.2, -0.4, -1, 2, 3, 2, plain), (-0.6, 2.1, -1.5, 3, 3, 3, face, {'grow': -0.05}), (-0.9, 2.3, -2.2, 1, 2, 2, face), rot=(0, 0, -10))
    # Pale under her feet, which is what shows of them in her block.
    sole = lambda p: STONE[6] if p.face in ('bottom', 'front') else plain(p)
    g.both('leg', 'hips', (1.5, 0, 0), (-1.5, 0, -1.5, 3, 3, 3, lambda p: STONE[5] if p.face == 'bottom' else plain(p), {'grow': -0.12}), (-1.5, 1.8, -2.3, 3, 1, 1, sole, {'grow': -0.14}))
    # Low and wide. Four walls and a dark inside, with a notch in the front for the toes of each foot.
    front = lambda: [(-6, -1, -6, 12, 1, 2, rough), (-6, -8, -6, 12, 3, 2, rough), (-6, -5, -6, 2, 4, 2, rough), (-1, -5, -6, 2, 4, 2, rough), (4, -5, -6, 2, 4, 2, rough)]
    lumps = lambda: [(-6.4, -8.6, -5, 3, 2, 3, rough), (3.1, -8.8, 3.1, 3, 2, 3, rough), (-6.5, -4, 1, 1, 3, 4, rough), (5.5, -5.5, -3, 1, 4, 3, rough), (-3, -5, 5.6, 5, 4, 1, rough)]
    g.part('block', 'body', (0, 0, 0), *front(), (-6, -8, 4, 12, 8, 2, rough), (-6, -8, -4, 2, 8, 8, rough), (4, -8, -4, 2, 8, 8, rough), (-4, -6, -3.6, 8, 5, 8, hollow, {'grow': -0.05}), (-4, -1, -4, 8, 1, 8, rough, {'grow': -0.02}), *lumps())
    # The same block when nobody's in it, a hair smaller, so that the two never fight for a place.
    g.part('seat', 'body', (0, 0, 0), *[(*b, {'grow': -0.03}) for b in front()], (-6, -8, -4, 12, 8, 10, rough, {'grow': -0.03}), (-4.5, -8, -4.5, 9, 1, 9, worn, {'grow': 0.05}), (-4, -5, -4.1, 8, 4, 1, hollow), *[(*b, {'grow': -0.03}) for b in lumps()])

    # ---- Her face, as it comes in ----
    show = lambda p: None
    g.part('eyes', 'head', (0, 0, 0), (-4, -7, -3.54, 8, 7, 1, show), (-2, -2, -3.9, 4, 2, 1, show, {'grow': -0.34}))
    g.paint('eyes', 0, 'front', 1, 3, ['wk..wk', 'kk..kk'], {'k': (53, 46, 40), 'w': SMOCK[1]})
    g.paint('eyes', 1, 'front', 0, 0, ['m..m', '.mm.'], {'m': (101, 77, 64)})
    g.part('mouth', 'head', (0, 0, 0))

    def bob(p):
        if p.face == 'bottom': return None
        if p.face == 'front' and p.y >= (2 if p.x in (1, 2, 3, 6) else 3) and p.x not in (0, 7): return None
        if p.face == 'front' and p.y == 3: return pick(HAIR, 1)
        lock = (p.round + p.y // 4) % 3 if p.face != 'top' else (p.x + 1) % 3
        return pick(HAIR, 2.3 + 0.9 * p.light + (-1.2 if lock == 0 else 0.4) + p.r.uniform(-0.25, 0.25))
    g.part('hair', 'head', (0, 0, 0), (-4, -7, -3.5, 8, 7, 7, bob, {'grow': 0.5}), (-3, -8, -2.5, 6, 1, 5, bob, {'grow': 0.3}), (-4, -2, 3.3, 8, 3, 1, bob, {'grow': 0.2}))

    # ---- Marks on her head ----
    horned = horn(DARK_HORN, 'y', 2)
    glowing = lambda p: pick(EMBER, 0.5 + (p.h - 1 - p.y) * 0.8 + 0.4 * p.light + p.r.uniform(-0.4, 0.4)) if p.face != 'bottom' else EMBER[0]
    g.part('horns', 'head', (0, -5.2, -0.5))
    # Out, up, and the tip curled in over itself.
    g.both('horn', 'horns', (3.4, 0, 0), (-1.5, -3.6, -1.5, 3, 4, 3, horned), rot=(-6, 0, 82))
    g.both('horn_bend', 'horn_{}', (0, -2.8, 0), (-1.5, -3.4, -1.5, 3, 4, 3, horned, {'grow': -0.25}), rot=(0, 0, -58))
    g.both('horn_tip', 'horn_bend_{}', (0, -2.7, 0), (-1, -2.6, -1, 2, 3, 2, glowing), (-0.5, -3.7, -0.5, 1, 2, 1, glowing, {'grow': 0.1}), rot=(0, 0, -52))

    # A rolled lip, tapering down to a narrow base. The bail spans opposite corners.
    steel = lambda p: pick(IRON, 2.0 + 0.9 * p.light + (1.6 if p.round % 9 in (2, 3) else -0.8 if p.round % 9 == 7 else 0) + p.r.uniform(-0.25, 0.25))
    band = lambda p: pick(IRON, 3.9 + 0.7 * p.light)
    rusty = lambda p: pick(RUST, 1.6 + 0.6 * p.light + p.r.uniform(-0.9, 0.9))
    g.part('bucket', 'head', (0, -6, 0), (-4.5, -2, -4.5, 9, 3, 9, steel),
           (-5, -4, -5, 10, 2, 10, steel), (-5.5, -6, -5.5, 11, 2, 11, steel),
           (-6, -7, -6, 12, 1, 12, band), (-5.5, -5, -5.5, 11, 1, 11, rusty, {'grow': 0.08}), rot=(0, 0, 4))
    g.paint('bucket', 3, 'top', 1, 1, ['d' * 10] * 10, {'d': IRON[0]})
    wire = flat(IRON[1], 5)
    g.part('bucket_handle', 'bucket', (0, -6, 0), *[
        box for x in (-1, 1) for box in (
            (8*x-0.5, -4, -0.5, 1, 5, 1, wire),
            (7*x-0.5, -5, -0.5, 1, 2, 1, wire, {'grow': 0.03}),
            (6*x-0.5, -6, -0.5, 1, 2, 1, wire))],
        (-5.5, -6, -0.5, 11, 1, 1, wire), (-2.5, -6.5, -1, 5, 2, 2, rusty), rot=(0, 45, 0))

    g.part('leaf_hat', 'head', (0, -8.1, 0), (-0.5, -4, 4.4, 1, 4, 1, flat(GOLD[5])), (-0.5, -4.6, 2.6, 1, 1, 2, flat(GOLD[5]), {'grow': -0.03}), rot=(6, 0, 0))

    def blade(p):
        """Pale down the middle, with veins slanting off it."""
        if p.face in ('front', 'back', 'left', 'right'): return pick(GOLD, 1.2)
        out, along = abs(math.floor(p.X) + 0.5), math.floor(p.Z)
        if out < 1: return GOLD[5]
        return pick(GOLD, (4.2 if (along + out) % 4 < 1 else 2.7) + 0.4 * p.light + p.r.uniform(-0.4, 0.4) - (0.9 if out > 6 else 0))
    strips = [(-10, 2), (-8, 4), (-6, 6), (-4, 7), (-2, 6), (0, 7), (2, 7), (4, 5), (6, 3)]
    for side, k in (('left', 1), ('right', -1)):
        g.part(f'leaf_{side}', 'leaf_hat', (0, -0.6, 0.015 * k), *[(0 if k > 0 else -w, -0.5 + (0.6 if z == -10 else 0.25 if z == -8 else 0), z, w, 1, 2, blade) for z, w in strips], rot=(0, 0, 13 * k))

    clay_ = clay(POT, rough=0.45, base=3.0)
    lip = clay(POT, rough=0.3, base=4.0)
    g.part('pot', 'head', (0, -5.3, 0), (-5.5, -2, -5.5, 11, 3, 11, lip), (-4.5, -7, -4.5, 9, 5, 9, clay_), (-3.5, -7.6, -3.5, 7, 1, 7, clay_), rot=(-3, 0, -4))
    petal, heart = flat(GOLD[5], 8), flat(PUMPKIN[2])
    g.part('pot_flower', 'pot', (0, -7.4, 0), (-0.5, -4, -0.5, 1, 4, 1, flat(LEAF[3], 8), {'grow': -0.06}), (0.3, -2.4, -0.5, 2, 1, 1, flat(LEAF[4], 8), {'grow': -0.1}), (-2.5, -6.5, -0.5, 5, 2, 1, petal), (-1, -8, -0.4, 2, 5, 1, petal, {'grow': 0.02}), (-1, -6.5, -1, 2, 2, 2, heart, {'grow': 0.06}), rot=(0, 0, 6))

    knit = lambda p: pick(WOOL, 1.8 + 0.7 * p.light + (0.9 if (p.round + p.y) % 2 == 0 else -0.3) + p.r.uniform(-0.3, 0.3))
    g.part('scarf', 'chest', (0, -3.6, 0), (-5, -1.2, -4, 10, 3, 8, knit, {'grow': 0.1}), (-4, 1, -3.4, 8, 1, 6, knit, {'grow': 0.15}))
    def tail(p):
        if p.y == 9 and p.face in ('front', 'back') and p.x == 1: return None
        return pick(STONE, 5.4 + 0.5 * p.light) if p.y >= 7 and p.face != 'top' else knit(p)
    # One blown out to each side, the left behind her and the right before.
    g.part('scarf_end', 'scarf', (4, 0.4, 2.6), (-1.5, 0, -0.5, 3, 10, 1, tail), rot=(22, 0, -54))
    g.part('scarf_tail', 'scarf', (-4, 0.4, -2.8), (-1.5, 0, -0.5, 3, 10, 1, tail), rot=(-26, 0, 50))

    def rind(p):
        """Ribbed, and darker in the grooves."""
        i = p.x if p.face in ('front', 'back', 'top', 'bottom') else p.y + 1
        return pick(PUMPKIN, 2.7 + 0.6 * p.light + (-1.4 if i % 3 == 0 else 0.4) + p.r.uniform(-0.3, 0.3))
    strap = lambda p: pick(BARK, 1) if p.face not in ('top', 'bottom', 'front') else None
    g.part('mask', 'head', (0, -3.5, -3.5), (-5.5, -4.5, -1.7, 11, 9, 1, rind), (-4.5, -5.5, -1.5, 9, 11, 1, rind, {'grow': -0.1}), (-6, -3.5, -1.3, 1, 7, 2, rind), (5, -3.5, -1.3, 1, 7, 2, rind),
           (-1, -7.4, -1.2, 2, 2, 1, flat(LEAF[1], 8)), (0.4, -8, -1.2, 2, 1, 1, flat(LEAF[1], 8), {'grow': 0.04}), (-4, -1.6, 0, 8, 1, 7, strap, {'grow': 0.75}))
    g.paint('mask', 0, 'front', 0, 0, ['...........', '..k.....k..', '.kkk...kkk.', '.kkk...kkk.', '.....k.....', '.k.......k.', '.kk.kkk.kk.', '..kkk.kkk..', '...........'], {'k': (43, 20, 10)})

    # ---- In her hands ----
    bark, splice = wood(BARK, 'x', base=2.8), wood(PALE_WOOD, 'x')
    ring(g, 'hoop_held', 'arm_right', (-6.6, 3.2, -0.6), 6, 12, 2, 1, lambda i: splice if i in (1, 2) else bark, rot=(0, 28, -10))
    hull = wood(BARK, 'x', base=3.0, planks=0)
    canvas = lambda p: pick(RED, 1.9 + 0.5 * p.light + (0.7 if p.y % 3 == 0 else 0) + p.r.uniform(-0.3, 0.3))
    # Over her head, resting on it, with both mittens to it.
    g.part('boat', 'head', (-1.5, -8.12, -1.5), (-5, -2, -2, 10, 2, 4, hull), (-7, -3.2, -1.5, 3, 2, 3, hull), (4, -3.2, -1.5, 3, 2, 3, hull), (-4.5, -2.4, -1.5, 9, 1, 3, flat(BARK[0], 4), {'grow': -0.05}), (-0.5, -11, -0.5, 1, 9, 1, flat(PALE_WOOD[0], 6)),
           (0.5, -5, -0.4, 5, 2, 1, canvas), (0.5, -7, -0.4, 4, 2, 1, canvas, {'grow': -0.02}), (0.5, -9, -0.4, 3, 2, 1, canvas), (0.6, -10.6, -0.4, 1, 2, 1, canvas, {'grow': -0.05}), (-3.5, -5, -0.4, 3, 2, 1, canvas), (-2.5, -8, -0.4, 2, 3, 1, canvas, {'grow': -0.03}), rot=(0, 45, 0))
    def brass(p):
        if p.face == 'bottom': return BRASS[0]
        return pick(BRASS, 2.5 + 0.7 * p.light + (1.9 if p.x == 1 and p.face != 'top' else -0.9 if p.x == p.w - 1 else 0))
    grip = flat(BARK[1], 6)
    # Keep the lip nearly level as the raised arm lifts it above her crown.
    g.part('bell', 'arm_right', (-1.2, 3.8, -0.8),
           (-0.5, -6, -0.5, 1, 8, 1, grip), (-1, -5.5, -1, 2, 2, 2, grip),
           (-4, -6.5, -4, 8, 1, 8, brass), (-3, -7.5, -3, 6, 1, 6, brass),
           (-2.5, -10.5, -2.5, 5, 3, 5, brass), (-1.5, -11.5, -1.5, 3, 1, 3, brass),
           (-1, -13, -1, 2, 2, 2, grip), rot=(0, 0, -122))

    def vane(p):
        """A white feather: grey up the middle, and the barbs slanting off it."""
        return pick(WHITE, 2.7 + 0.4 * p.light - (1.3 if (p.y + abs(2 * p.x - p.w + 1) // 2) % 3 == 0 and p.face in ('front', 'back') else 0) + p.r.uniform(-0.2, 0.2))
    quill = flat(WHITE[0], 5)
    g.part('feather', 'arm_right', (-0.9, 4, 0), (-0.5, -2, -0.5, 1, 5, 1, quill, {'grow': 0.05}), (-2, 2.4, -0.5, 4, 5, 1, vane), (-0.5, 2, -0.7, 1, 6, 1, quill, {'grow': -0.22}), rot=(0, 0, 46))
    g.part('feather_top', 'feather', (0, 7.2, 0), (-1.5, -0.2, -0.5, 4, 3, 1, vane, {'grow': -0.03}), (-0.5, 2.6, -0.5, 3, 2, 1, vane, {'grow': -0.04}), (0.65, 4.4, -0.5, 1, 1, 1, vane, {'grow': -0.07}), rot=(0, 0, -16))

    # ---- On top of her head, going nowhere in particular ----
    foot = stone(SNAIL, base=1.8, rough=0.4)
    whorl = stone(SHELL, base=2.4, rough=0.3)
    # Parallel to the boat, on the rear half of the crown. Leave air between shell and stalks.
    g.part('snail', 'head', (1.2, -8.12, 1.2),
           (-8, -1, -1.5, 16, 1, 3, foot), (-6, -2, -1, 14, 1, 2, foot),
           (6, -4, -2, 3, 3, 4, foot, {'grow': -0.04}),
           *[box for z in (-2.1, 1.1) for box in (
               (7.5, -6.35, z, 1, 5, 1, foot, {'grow': -0.21}), (7.5, -7, z, 1, 1, 1, flat(SNAIL[0])))],
           (-5, -7, -1.5, 6, 5, 3, whorl), (-4, -8, -1, 4, 7, 2, whorl, {'grow': -0.04}), rot=(0, 45, 0))
    for side in ('front', 'back'):
        g.paint('snail', 7, side, 0, 0, ['.dddd.', 'd....d', 'd.dd.d', 'd..d.d', '.ddd..'], {'d': SHELL[0]})
    # ---- For the jobs she gives herself. First draft by Opus, needs Astra review. ----
    # Turns about its rim, where her mittens are. bucket_water is the top of the water: hide it, and it's empty.
    g.part('bucket_full', 'chest', (0, -1.4, -5.8), (-4, -0.6, -4, 8, 1, 8, band), (-4, 0.2, -4, 8, 2, 8, steel, {'grow': -0.14}), (-3.5, 1.8, -3.5, 7, 3, 7, steel, {'grow': -0.02}), (-4, 1.4, -4, 8, 1, 8, rusty, {'grow': -0.04}))
    g.paint('bucket_full', 0, 'top', 1, 1, ['d' * 6] * 6, {'d': IRON[0]})
    g.part('bucket_bail', 'bucket_full', (0, -0.2, -4), (-4.1, 0, -0.6, 1, 3, 1, wire), (3.1, 0, -0.6, 1, 3, 1, wire), (-4, 2.6, -0.6, 8, 1, 1, wire, {'grow': 0.03}), (-1.5, 2.2, -1.1, 3, 2, 2, rusty), rot=(-8, 0, 0))
    g.part('bucket_water', 'bucket_full', (0, -0.6, 0), (-3, -0.7, -3, 6, 1, 6, lambda p: pick(POOL, (2.2 if p.face == 'top' else 1.2) + (1.5 if p.face == 'top' and (p.x + 2 * p.y) % 7 == 0 else 0) + p.r.uniform(-0.2, 0.2))))
    ring(g, 'hoop_home', 'chest', (0, 0, -5), 6, 12, 2, 1, lambda i: splice if i in (1, 2) else bark, rot=(-8, 0, 0))
    g.part('boat_home', 'chest', (-1.6, 1.6, -5), (-5, -2, -2, 10, 2, 4, hull), (-7, -3.2, -1.5, 3, 2, 3, hull), (4, -3.2, -1.5, 3, 2, 3, hull), (-4.5, -2.4, -1.5, 9, 1, 3, flat(BARK[0], 4), {'grow': -0.05}), (-0.5, -11, -0.5, 1, 9, 1, flat(PALE_WOOD[0], 6)),
           (0.5, -5, -0.4, 5, 2, 1, canvas), (0.5, -7, -0.4, 4, 2, 1, canvas, {'grow': -0.02}), (0.5, -9, -0.4, 3, 2, 1, canvas), (0.6, -10.6, -0.4, 1, 2, 1, canvas, {'grow': -0.05}), (-3.5, -5, -0.4, 3, 2, 1, canvas), (-2.5, -8, -0.4, 2, 3, 1, canvas, {'grow': -0.03}), rot=(16, 0, 36))

    floor_marks(g)
    dressed(g)
    moves(g)
    return g


# ---- What the floors give her ----

ASH = hexes('797771 8d8b85 a19f99 b3b1ac c4c1b9 d2cfc5')
NIGHT = hexes('343b48 424b5a 515b6a 616c7b 727c8c')
STAR = hexes('b3ae92 cfcaac e3dfc4 f2efdc')
BEETLE = hexes('1f2734 2b3749 394a61 4a5d77 647993 8ba0b6')
SLATE = hexes('33383c 41474c 525a5f 666f74 7d858a 949b9f')
RAVEN = hexes('1b1c22 25272e 31343d 40444f 555a67')
OCHRE = hexes('6c5d38 8a7748 a8935e')
APPLE = hexes('5b5e60 6f7274 848788 989b9b adb0af c4c6c4')
SERPENT = hexes('3c493a 4d5c49 61715b 778770 919f88 aab59f')
REED = hexes('49522f 5b653b 6e794a 838d5b 989f70 aeb287')
RAIN = hexes('56707c 6c8791 88a0a8')
FROG = hexes('2f4a4a 3d5e5c 4e7471 648a85 7fa09a a0b8b1')
CREAM = hexes('a59d87 bbb39b cfc8b1 dfd9c5')
GILT = hexes('564628 705c36 8b7446 a58c59 bea674 d3bf93')
GLASS = hexes('66777f 7f929a 9cadb3 bccacd dbe3e3')
VINE = hexes('3f4a31 505d3d 65724c 7b875f 959d78')
BEE = hexes('6b5123 876a30 a38342 b99a57 cdb277')
DUSK = hexes('2a2422 3a312c 4a4038')
PAPER = hexes('9d998c b5b1a4 ccc8bb dcd9cd e9e7dd f3f1ea')
MAUVE = hexes('4a4159 5d526c 73677f 8c8096 a89cae c3b9c6')
MOON = hexes('757888 8b8e9d a4a7b3 bbbdc7 cfd1d8 e1e2e6')
LEATHER = hexes('33281f 45372b 584738 6d5a48 84705b')
EARTH = hexes('2f241c 3e3127 4f3f32 62503f 776350 8c7965')
FLAME = hexes('c98a45 dfac62 efd192 f8ecc8')


def floor_marks(g):
    """Two from each floor. Each changes her outline, and each has one muted colour of its own."""
    def grain(ramp, base, much=0.8): return stone(ramp, base=base, rough=much)
    def pair(x, y, z, w, h, d, mat, **k): return [(x, y, z, w, h, d, mat, k), (-x - w, y, z, w, h, d, mat, k)]
    up = {'rot': (0, 0, -122)}  # Upright in a mitten held up by RAISE.
    hand = (-1.2, 3.8, -0.8)

    # Keter
    # One continuous fold, tipped forward as well as to her left.
    felt = grain(ASH, 2.9, 0.25)
    cuff = grain(ASH, 4, 0.2)
    g.part('ash_cap', 'head', (0, -6.3, 0), (-5.5, -1.8, -5.5, 11, 3, 11, cuff), (-4.5, -4.6, -4.5, 9, 3, 9, felt), rot=(-3, 0, 3))
    g.part('ash_cap_fold', 'ash_cap', (0.3, -4.2, 0), (-3.5, -2.6, -3.5, 7, 4, 7, felt),
           (-2.4, -4.2, -3.1, 6, 2, 6, felt), rot=(6, 0, 9))
    g.part('ash_cap_bend', 'ash_cap_fold', (0.6, -3.2, 0), (-2.5, -4.8, -2.5, 5, 6, 5, felt), rot=(38, 0, 66))
    g.part('ash_cap_tip', 'ash_cap_bend', (0.2, -3.6, 0), (-1.5, -4.5, -1.5, 3, 6, 3, felt),
           (-1, -7.5, -1, 2, 4, 2, felt, {'grow': 0.12}), (-1.5, -10, -1.5, 3, 3, 3, cuff), rot=(18, 0, 47))

    pine, old = wood(PALE_WOOD, 'x', base=1.4), wood(BARK, 'x', base=2.6)
    rug = lambda p: pick(RED, 1.4 + 0.5 * p.light + (0.7 if p.x % 3 == 0 else 0) + p.r.uniform(-0.2, 0.2))
    wheel = wood(BARK, 'y', base=1.4)
    g.part('broken_toy', 'arm_right', hand, (-8, -3, -2, 9, 1, 4, old), (-7.7, -2.6, -2.5, 3, 3, 1, wheel), (-7.7, -2.6, 1.5, 3, 3, 1, wheel), **up)
    g.part('toy_horse', 'broken_toy', (0, -3, 0), *[(x, -3, z, 1, 3, 1, pine) for x in (-6, -1) for z in (-1.5, 0.5)], (-6.5, -5.6, -2, 7, 3, 4, pine), (-4.6, -6, -2, 3, 3, 4, rug, {'grow': 0.12}),
           (-7.6, -9, -1, 3, 4, 2, pine), (-9.8, -10.4, -1.5, 5, 3, 3, pine), (-6.4, -11.8, -0.9, 1, 2, 2, old), (-4.8, -9.4, -0.5, 1, 4, 1, old), (0.2, -5.4, -0.5, 2, 1, 1, old), (1.2, -5.2, -0.5, 1, 4, 1, old, {'grow': -0.03}))
    g.paint('toy_horse', 7, 'front', 2, 1, ['k'], {'k': DUSK[0]})

    # Chokmah
    twig = lambda i: grain(NIGHT, 2.2)
    ring(g, 'star_wreath', 'head', (0, -3.6, 5.6), 8.6, 12, 2, 2, twig)
    for i in range(8):
        g.part(f'star_{i}', 'star_wreath', (0, 0, 0), (-0.5, -14, -0.9, 1, 6, 1, lit(flat(STAR[2], 5)), {'grow': 0.06}), (-2.5, -11.5, -0.9, 5, 1, 1, lit(flat(STAR[1], 5)), {'grow': 0.03}), (-1, -12, -1, 2, 2, 1, lit(flat(STAR[3], 5)), {'grow': 0.1}), rot=(0, 0, 22.5 + 45 * i))

    def wing(p):
        if p.face == 'front' and abs(p.X) < 1: return BEETLE[0]
        return pick(BEETLE, 2.6 + 0.9 * p.light + (1.5 if (p.X + p.Y) % 7 < 1.4 else 0) + p.r.uniform(-0.2, 0.2))
    dark = grain(BEETLE, 0.7, 0.4)
    g.part('glimmer_beetle', 'head', (0, -8.1, 0.6), (-4, -8.6, -2, 8, 7, 4, wing), (-3, -9.4, -1.2, 6, 9, 3, wing, {'grow': -0.04}), (-3, -7.6, -3, 6, 5, 2, wing, {'grow': -0.02}), (-3, -7.5, 1, 6, 6, 3, wing, {'grow': -0.02}), (-2.5, -11.5, -2.6, 5, 3, 4, dark), rot=(-14, 42, 0))
    for y in (-7.9, -5.2, -2.4):
        g.both(f'beetle_leg{int(-y)}', 'glimmer_beetle', (3.5, y, 0.8), (0, -0.5, -0.5, 5, 1, 1, dark), (4, 0, -0.5, 1, 3 if y > -7 else 1, 1, dark, {'grow': -0.04}), rot=(0, -6, {-7.9: -34, -5.2: -4, -2.4: 14}[y]))
    g.both('beetle_feeler', 'glimmer_beetle', (1.4, -11.2, 0), (-0.5, -4, -0.5, 1, 4, 1, dark, {'grow': -0.05}), (-0.5, -4.5, -0.5, 3, 1, 1, dark, {'grow': -0.02}), rot=(26, 0, 28))
    for x in (0, 4): g.paint('glimmer_beetle', 2, 'front', x, 1, ['aa', 'ba'], {'a': GLASS[4], 'b': BEETLE[5]}, shines='ab')

    # Binah
    flint = lambda base: (lambda p: pick(SLATE, base + 1.0 * p.light + 0.9 * p.noise(p.X, p.Y * 3, p.Z, 5) + p.r.uniform(-0.3, 0.3)))
    # Narrow undersides give each stone its own shadow and leave daylight at the edges.
    def pebble(x, y, z, width, depth, shade):
        top = flint(shade)
        return [(x - width / 2, y, z - depth / 2 + 1, width, 2, depth - 2, top, {'grow': -0.16}),
                (x - width / 2 + 1, y, z - depth / 2, width - 2, 2, depth, top, {'grow': -0.19}),
                (x - 1.5, y + 1.25, z - 1.5, 3, 2, 3, flint(0.8))]
    g.part('skipping_stone', 'arm_right', hand, *pebble(-2.5, -4.4, 0, 10, 8, 1.7), **up)
    g.part('skipping_stone_2', 'skipping_stone', (-2.6, -4.6, 0), *pebble(0.4, -2.8, 0.3, 8, 7, 3.2), rot=(0, 8, -2))
    g.part('skipping_stone_3', 'skipping_stone_2', (0, -3.6, 0), *pebble(-0.3, -2, -0.3, 6, 5, 2.1), rot=(0, -16, 3))

    plume = feathers(RAVEN, base=1.8, w=2, h=3)
    beak = flat(OCHRE[1], 5)
    g.part('raven', 'head', (0.6, -8.1, 0.6), *[(x, -2, z, 1, 2, 1, flat(OCHRE[0])) for x in (-0.8, 0.8) for z in (-1.4, 0.8)], rot=(0, -12, 0))
    g.part('raven_body', 'raven', (0, -1.6, 0), (-4, -4.6, -2.5, 9, 5, 5, plume), (3.4, -3.4, -2, 5, 2, 4, plume), (7, -3, -1.5, 4, 1, 3, plume), (-2.5, -4.2, -3, 8, 3, 6, plume), rot=(0, 0, 24))
    g.part('raven_head', 'raven_body', (-3, -4, 0), (-3, -5, -2, 5, 5, 4, plume), (-6.4, -3.6, -1, 4, 2, 2, beak), (-8, -3, -0.5, 2, 2, 1, beak, {'grow': -0.04}), rot=(0, 0, -20))
    for f, x in (('front', 1), ('back', 3)): g.paint('raven_head', 0, f, x, 1, ['w'], {'w': CREAM[3]})

    # Da'at
    skin = lambda p: pick(APPLE, 2.4 + 1.0 * p.light + 0.8 * p.noise(p.X, p.Y, p.Z, 4) + p.r.uniform(-0.25, 0.25))
    flesh = lambda p: pick(CREAM, 2.4 + 0.5 * p.light)
    g.part('grey_apple', 'arm_right', hand, (-1, -2.6, -1, 2, 2, 2, skin), **up)
    g.part('apple_body', 'grey_apple', (-2.4, -1.6, 0), (-2, -8.5, -3.5, 5, 8, 7, skin),
           (2, -7.5, -2.5, 2, 6, 5, skin), (-1, -9.5, -2.5, 4, 2, 5, skin, {'grow': -0.03}),
           (-5, -3.8, -2.5, 4, 2, 5, skin, {'grow': -0.03}), (-4, -2, -2, 4, 2, 4, skin, {'grow': -0.05}),
           (-5.5, -8.6, -2.5, 4, 2, 5, skin, {'grow': -0.06}), (-4.5, -9.6, -2, 3, 2, 4, skin),
           (-2.7, -7, -2.5, 1, 4, 5, flesh, {'grow': -0.04}),
           (-0.6, -13.4, -0.5, 1, 5, 1, flat(BARK[1], 5)), (0.2, -13, -1, 4, 1, 2, grain(LEAF, 2.4), {'grow': 0.05}), (3.6, -12.4, -0.5, 2, 1, 1, grain(LEAF, 2.0)), rot=(0, 42, 0))

    def scale(p):
        if p.face == 'bottom': return SERPENT[5]
        return pick(SERPENT, 2.4 + 0.8 * p.light + (-1.5 if (p.round + p.y) % 5 == 0 else 0.3) + p.r.uniform(-0.2, 0.2))
    g.part('small_serpent', 'head', (0, -8.1, 0.4), (-5, -2, -4, 10, 2, 8, scale), (-4, -2, -5, 8, 2, 10, scale, {'grow': -0.04}), (-3.2, -4, -2.6, 7, 2, 5, scale), (4.6, -1.6, 1, 4, 1, 2, scale), (8, -2.2, 1.5, 2, 1, 1, scale))
    g.part('serpent_neck', 'small_serpent', (1.2, -3.4, 0), (-1, -4, -1, 2, 5, 2, scale), rot=(0, 0, 44))
    g.part('serpent_bend', 'serpent_neck', (0, -3.6, 0), (-1, -5, -1, 2, 5, 2, scale, {'grow': -0.03}), rot=(0, 0, -92))
    g.part('serpent_top', 'serpent_bend', (0, -4.4, 0), (-1, -2.6, -1, 2, 3, 2, scale, {'grow': -0.05}), rot=(0, 0, 62))
    g.part('serpent_head', 'serpent_top', (0, -2.4, 0), (-4, -2.4, -2, 6, 3, 4, scale), (-7, -0.6, -0.5, 3, 1, 1, flat(RED[2])), rot=(0, 0, -18))
    for f, x in (('front', 1), ('back', 4)): g.paint('serpent_head', 0, f, x, 0, ['k'], {'k': DUSK[0]})

    # Chesed
    def reed(p):
        lay = (p.round + (p.y // 2)) % 3 if p.face not in ('top', 'bottom') else round(max(abs(p.X), abs(p.Z)) * 1.2) % 3
        return pick(REED, 2.6 + 0.8 * p.light + (-1.2 if lay == 0 else 0.4) - (0.9 if p.y == p.h - 1 and p.face not in ('top', 'bottom') else 0) + p.r.uniform(-0.3, 0.3))
    drop = flat(RAIN[1], 6)
    g.part('rain_hat', 'head', (0, -6.6, 0), (-8.5, -0.6, -7.5, 17, 1, 15, reed), (-7.5, -0.6, -8.5, 15, 1, 17, reed, {'grow': -0.04}), (-6.5, -2.4, -6.5, 13, 2, 13, reed), (-5, -4.2, -5, 10, 2, 10, reed), (-3.5, -6, -3.5, 7, 2, 7, reed), (-2, -7.8, -2, 4, 2, 4, reed), (-0.5, -9.8, -0.5, 1, 3, 1, flat(REED[1], 6)),
           *[(x, 1 + 0.4 * (i % 2), z, 1, 1 + i % 2, 1, drop) for i, (x, z) in enumerate([(-8.4, -4), (-8.2, 3), (7.4, -5), (7.3, 1), (-4, -8.3), (3.4, -8.2), (-2, 7.3), (5, 7.2)])], rot=(3, 0, -4))

    def hide(p):
        if p.face == 'front' and p.y == 1: return FROG[0]
        if p.face == 'front' and p.y > 1: return pick(CREAM, 1.4 + 0.4 * p.light)
        if p.face == 'bottom': return CREAM[0]
        return pick(FROG, 2.6 + 0.8 * p.light + (-1.4 if p.noise(p.X, p.Y, p.Z, 2) > 0.45 else 0) + p.r.uniform(-0.2, 0.2))
    limb = grain(FROG, 2.2, 0.5)
    g.part('frog', 'head', (0, -8.1, 0), (-5, -6, -5, 10, 5, 6, hide), (-4, -4.4, 0, 8, 4, 5, limb), (-3, -2.6, 4, 6, 2, 3, limb), *pair(2.1, -8.4, -4, 3, 3, 3, limb), (-3.5, -1.8, -4.7, 7, 2, 5, flat(CREAM[1], 5)), rot=(0, 7, 0))
    g.both('frog_knee', 'frog', (4.6, -0.6, 3.4), (-0.5, -5.6, -2.5, 2, 6, 5, limb), (-1, -0.6, -4.5, 3, 1, 6, limb, {'grow': -0.02}), rot=(-10, -14, 10))
    g.both('frog_hand', 'frog', (3.4, -2, -4.4), (-0.5, 0, -0.5, 1, 2, 1, limb), (-1.5, 1, -2, 3, 1, 2, limb, {'grow': -0.05}))
    for box in (3, 4):
        g.paint('frog', box, 'front', 0, 0, ['yyy', 'yky', '...'], {'y': OCHRE[2], 'k': DUSK[0]})
    g.paint('frog', 3, 'left', 0, 0, ['yy', 'ky'], {'y': OCHRE[2], 'k': DUSK[0]})
    g.paint('frog', 4, 'right', 1, 0, ['yy', 'yk'], {'y': OCHRE[2], 'k': DUSK[0]})

    # Gevurah
    iron, hot = grain(IRON, 2.6, 0.6), lit(lambda p: pick(EMBER, 1.6 + p.light + p.r.uniform(-0.6, 0.6)))
    g.part('tongs', 'arm_right', hand, (-3, -5, -1, 2, 2, 2, flat(IRON[4])), **up)
    for n, k in (('in', 1), ('out', -1)):
        g.part(f'tongs_{n}', 'tongs', (-2, -4, 0.35 * k), (-0.5, 0, -0.5, 1, 8, 1, iron), (-0.5, -6, -0.5, 1, 6, 1, iron, {'grow': 0.12}), rot=(0, 0, 24 * k))
        g.part(f'tongs_jaw_{n}', f'tongs_{n}', (0, -5.6, 0), (-0.5, -5, -0.5, 1, 5, 1, iron, {'grow': 0.14}), (-1.5 if k > 0 else -0.5, -6, -0.5, 2, 1, 1, iron, {'grow': 0.16}), rot=(0, 0, -34 * k))
    g.part('tongs_ember', 'tongs', (-2, -14.4, 0), (-2, -1.5, -1.5, 4, 3, 3, hot), (-1, -2.5, -1, 2, 5, 2, hot, {'grow': -0.05}), rot=(0, 0, 12))

    # Tiferet
    def gilt(p):
        if p.face in ('top', 'bottom') and p.w > 3: return None
        return pick(GILT, 2.6 + 0.8 * p.light + (1.3 if p.y == 0 else -1.0 if p.y == p.h - 1 and p.w > 3 else 0) + (0.9 if (p.x - p.y) % 6 == 0 else 0))
    point = lambda p: pick(GILT, 3.4 + 0.7 * p.light - 0.3 * p.y)
    g.part('gilt_circlet', 'head', (0, -6.6, 0), (-5.5, -2, -5, 11, 3, 10, gilt, {'grow': 0.02}), rot=(-3, 0, 0))
    for i, (x, z, a) in enumerate(((0, -5, 0), (0, 5, 180), (5.5, 0, -90), (-5.5, 0, 90))):
        g.part(f'circlet_point{i}', 'gilt_circlet', (x, -1.6, z), (-2, -3, -0.5, 4, 3, 1, point), (-1, -5, -0.5, 2, 2, 1, point), (-0.5, -7, -0.5, 1, 2, 1, point), (-1, -2.6, -0.8, 2, 2, 1, flat(RED[2], 6)), rot=(0, a, 0))
    for i, (x, z) in enumerate(((-5, -4.5), (5, -4.5), (-5, 4.5), (5, 4.5))):
        g.part(f'circlet_low{i}', 'gilt_circlet', (x, -1.8, z), (-1, -3, -1, 2, 3, 2, point, {'grow': 0.03}), (-0.5, -4, -0.5, 1, 1, 1, point))

    rim = lambda p: pick(GILT, 2.8 + 0.8 * p.light + p.r.uniform(-0.4, 0.4))
    def glass(p): return pick(GLASS, 2.0 + (1.6 if (p.x + p.y) % 7 in (0, 1) else 0.6 if (p.x + p.y) % 7 == 3 else 0))
    g.part('hand_mirror', 'arm_right', hand, (-1.5, -3, -1, 2, 5, 2, rim), (-2, 1.5, -1.5, 3, 2, 3, rim), **up)
    g.part('mirror_glass', 'hand_mirror', (-0.6, -2.6, 0), (-1, -2.4, -0.7, 2, 3, 1, rim), (-4, -15, -0.5, 8, 13, 1, rim), (-5.5, -13.5, -0.5, 11, 10, 1, rim, {'grow': 0.05}), (-4.5, -12.5, -0.8, 9, 8, 1, glass), (-3, -14, -0.8, 6, 11, 1, glass, {'grow': -0.02}), (-0.5, -16, -0.5, 1, 1, 1, rim), rot=(-8, 40, 0))

    # Netzach
    leaf = grain(VINE, 3.4, 0.8)
    stem = lambda p: pick(VINE, 1.8 + 0.8 * p.light + (0.9 if (p.y + p.round) % 4 == 0 else 0))
    spots = [(6.6, 0), (8.8, -5), (8.2, -10.2), (5, -14.4), (0, -16)]
    g.part('skipping_vine', 'chest', (0, -3.4, 0), *[(x, -1.6, -1, 2, 4, 2, wood(PALE_WOOD, 'y'), {'grow': -0.07}) for x in (5.6, -7.6)])
    for i, ((x0, y0), (x1, y1)) in enumerate(zip(spots, spots[1:])):
        long, a = math.hypot(x1 - x0, y1 - y0), math.degrees(math.atan2(x1 - x0, -(y1 - y0)))
        g.both(f'vine_{i}', 'skipping_vine', (x0, y0, 0), (-0.5, -long - (0.1 if i == 3 else 0.3), -0.5, 1, round(long) + 1, 1, stem, {'grow': 0.12 + 0.03 * (i % 2)}), (0.4, -long * 0.7, -1, 3, 1, 2, leaf), *([(-2.8, -long * 0.3, -1, 3, 1, 2, leaf)] if i in (1, 3) else []), rot=(0 if i < 3 else 0.6, 0.6 if i == 3 else 0, a))

    def fur(p):
        if p.face in ('left', 'right'): return pick(BEE, 2.6 + 0.6 * p.light)
        return pick(DUSK, 1 + 0.6 * p.light) if p.x % 4 >= 2 else pick(BEE, 2.6 + 0.7 * p.light + p.r.uniform(-0.3, 0.3))
    pane = lambda p: pick(GLASS, 2.6 + (0.9 if (p.x + p.y) % 3 == 0 else 0) + p.r.uniform(-0.2, 0.2))
    g.part('bee', 'head', (0, -15.2, 0), (-4, -3, -3, 8, 6, 6, fur), (-5, -2.4, -2.4, 10, 5, 5, fur, {'grow': -0.1}), (-7, -2, -2, 3, 4, 4, flat(DUSK[1], 5)), (4.6, -0.5, -0.5, 2, 1, 1, flat(DUSK[0])), *[(x, 2.8, z, 1, 2, 1, flat(DUSK[0])) for x in (-3.1, -0.1, 2.9) for z in (-1.6, 0.6)], (-8.4, -2.8, -1.5, 2, 1, 1, flat(DUSK[0])), (-8.4, -2.8, 0.5, 2, 1, 1, flat(DUSK[0])), rot=(0, 18, 8))
    for n, k in (('left', 1), ('right', -1)):
        g.part(f'bee_wing_{n}', 'bee', (0, -2.8, 1.2 * k), (-1, -7, -0.5, 6, 6, 1, pane), (0, -1.2, -0.5, 2, 2, 1, pane, {'grow': -0.04}), rot=(-26 * k, 0, 14))

    # Hod
    def news(p):
        if p.face in ('front', 'back') and p.w > 4 and p.y % 3 == 1 and 1 < p.x < p.w - 2 and p.r.random() < 0.8: return pick(PAPER, 1.2)
        return pick(PAPER, 3.6 + 0.8 * p.light + p.r.uniform(-0.2, 0.2))
    blank = lambda p: pick(PAPER, 3.7 + 0.8 * p.light + p.r.uniform(-0.2, 0.2))
    g.part('paper_hat', 'head', (0, -6.4, 0), (-7, -2.4, -5.2, 14, 4, 1, news), (-7, -2.4, 4.2, 14, 4, 1, news), (-7, -2, -4.4, 1, 3, 9, blank, {'grow': -0.04}), (6, -2, -4.4, 1, 3, 9, blank, {'grow': -0.04}), rot=(4, 0, -5))
    for i, (z, tip) in enumerate(((-1.8, 9), (1.8, -9))):
        g.part(f'paper_peak{i}', 'paper_hat', (0, -2.2, z), (-5, -5, -0.5, 10, 10, 1, blank), rot=(0, 0, 45))
    g.part('paper_ridge', 'paper_hat', (0, -2.2, 0), (-4.5, -4.5, -1.5, 9, 9, 3, blank), rot=(0, 0, 45))

    # Turned a little, so that both wings show from the front.
    g.part('paper_bird', 'arm_right', hand, (-2.5, -2, -1, 2, 2, 2, blank), **up)
    g.part('paper_body', 'paper_bird', (-1.6, -1.6, 0), (-3, -3, -1.5, 6, 3, 3, blank), (-2, -0.4, -1, 4, 1, 2, blank, {'grow': -0.04}), rot=(0, 38, 0))
    for n, k in (('left', 1), ('right', -1)):
        g.part(f'paper_wing_{n}', 'paper_body', (0, -2.4, 0.9 * k), (-2.9, -4.6, -0.5, 6, 5, 1, blank), (-1.5, -8.2, -0.5, 4, 4, 1, blank, {'grow': -0.02}), (0.4, -11.6, -0.5, 2, 4, 1, blank, {'grow': -0.04}), rot=(-42 * k, 0, 0))
    g.part('paper_neck', 'paper_body', (-2.4, -1.6, 0), (-1, -7, -1, 2, 7, 2, blank), (-3.6, -7.6, -0.5, 4, 1, 1, blank), rot=(0, 0, -50))
    g.part('paper_tail', 'paper_body', (2.4, -1.8, 0), (-1, -5, -0.5, 2, 5, 1, blank), (-0.5, -8, -0.5, 1, 3, 1, blank, {'grow': -0.03}), rot=(0, 0, 58))

    # Yesod
    # The flared lip frames a recessed opening. Successive turns narrow towards the tip.
    whorl = grain(MAUVE, 3.1, 0.4)
    lip = grain(MAUVE, 4.6, 0.25)
    g.part('shell_hat', 'head', (0, -6.4, 0), (-5.5, -1.4, -5.5, 11, 3, 11, whorl),
           (4, -7, -4, 2, 8, 8, grain(MAUVE, 0.6), {'grow': -0.04}),
           (4, -8, -4, 4, 2, 8, lip), (4, 0, -4, 4, 2, 8, lip),
           (4, -6, -5, 4, 6, 2, lip, {'grow': 0.04}), (4, -6, 3, 4, 6, 2, lip, {'grow': 0.04}),
           (7, -9, -4, 2, 2, 8, lip, {'grow': 0.06}), (7, 1, -4, 2, 2, 8, lip, {'grow': 0.06}),
           (7, -7, -6, 2, 8, 2, lip, {'grow': 0.08}), (7, -7, 4, 2, 8, 2, lip, {'grow': 0.08}),
           (7, -8, -5, 2, 10, 1, lip, {'grow': 0.03}), (7, -8, 4, 2, 10, 1, lip, {'grow': 0.03}), rot=(0, 40, 3))
    under, at = 'shell_hat', (4.2, -3.2, 0)
    for i, (w, long) in enumerate(((10, 4), (8, 4), (6, 4), (4, 3), (2, 3), (1, 2))):
        g.part(f'shell_{i}', under, at, (-long, -w / 2, -w / 2, long, w, w, whorl),
               (-long + 0.4, -w / 2, -w / 2, 1, w, w, grain(MAUVE, 1.6), {'grow': 0.08}),
               rot=(0, 0, (0, 6, 12, 15, 16, 18)[i]))
        under, at = f'shell_{i}', (-long + 0.4, 0.2, 0)

    def moon(p):
        # Broad connected seas on the upper hemisphere and a smaller one below.
        x, y, z = p.X + 0.5, p.Y + 6.5, p.Z + 0.5
        u = x if abs(z) >= abs(x) else z
        sea = min((u + 2)**2 + (y + 2)**2 - 5, (u - 1)**2 + (y + 2.5)**2 - 2.5,
                  (u - 2.5)**2 + (y - 1)**2 - 3, (u + 1)**2 + (y - 3)**2 - 1)
        return pick(MOON, (2 if sea < 0 else 4.65) + 0.5 * p.light + 0.35 * p.noise(x, y, z, 2))

    # Three axes of stepped, concentric sections keep the poles as round as the equator.
    sphere = []
    for span, waist in ((12, 4), (11, 6), (10, 7), (9, 8)):
        sphere.extend(((span, waist, waist), (waist, span, waist), (waist, waist, span)))
    g.part('moon_ball', 'head', (0, -8.2, 0), *[
        (-w / 2, -6 - h / 2, -d / 2, w, h, d, moon, {'grow': -0.005 * i})
        for i, (w, h, d) in enumerate(sphere)])

    # Malkuth
    hidey = lambda p: pick(LEATHER, 2.2 + 0.8 * p.light + 0.6 * p.noise(p.X, p.Y, p.Z, 3) + (1.3 if p.y == p.h - 2 and p.round % 2 == 0 and p.h > 2 else 0) + p.r.uniform(-0.2, 0.2))
    wax = lambda p: pick(CREAM, 2.4 + 0.5 * p.light - (0.9 if (p.round * 3 + p.y) % 7 == 0 else 0))
    flare = lit(lambda p: pick(FLAME, 3.2 - 0.9 * (p.h - 1 - p.y) + p.r.uniform(-0.2, 0.2) if p.h > 1 else 0.6))
    g.part('miners_candle', 'head', (0, -6.4, 0), (-6, 0, -7.5, 12, 1, 13, hidey), (-5, -3, -4.8, 10, 3, 10, hidey), (-2, -2.4, -9.2, 4, 3, 5, grain(IRON, 2.6, 0.5), {'grow': 0.05}), rot=(-4, 0, 0))
    g.part('candle', 'miners_candle', (0, -2.4, -7.3), (-1.5, -7, -1.5, 3, 7, 3, wax), (-2.2, -4.4, -1, 1, 4, 1, wax), (1.2, -5.6, -0.6, 1, 3, 1, wax), (-0.5, -8, -0.5, 1, 1, 1, flat(DUSK[0])), rot=(4, 0, 0))
    g.part('candle_flame', 'candle', (0, -7.8, 0), (-1.5, -3.4, -1.5, 3, 3, 3, flare), (-1, -5, -1, 2, 2, 2, flare), (-0.5, -6.4, -0.5, 1, 2, 1, flare))

    mud = lambda p: pick(EARTH, 2.3 + 0.8 * p.light + 1.1 * p.noise(p.X, p.Y, p.Z, 2.5) + (1.6 if p.r.random() < 0.05 else 0) + p.r.uniform(-0.4, 0.4))
    root, shoot = flat(EARTH[4], 8), grain(VINE, 2.6, 0.6)
    g.part('clod', 'arm_right', hand, (-7, -8, -4, 10, 6, 8, mud), (-5.5, -10, -3, 7, 3, 6, mud), (-8.4, -6.5, -2.5, 3, 4, 5, mud), (-5, -3, -3, 6, 2, 6, mud), (1.6, -9, -2, 3, 3, 4, mud), (-6.6, -2.4, 1, 1, 4, 1, root), (-7.6, -3, -2, 1, 3, 1, root), (1.6, -2.4, 0.6, 1, 5, 1, root), (2.6, -6.4, -1, 1, 4, 1, root, {'grow': -0.03}), **up)
    g.part('clod_shoot', 'clod', (-3.4, -9.6, 0), (-0.5, -5, -0.5, 1, 5, 1, shoot), (-3.5, -6, -1, 3, 1, 2, shoot), (0.4, -7, -1, 3, 1, 2, shoot), rot=(0, 0, -10))
    g.part('clod_sprig', 'clod', (0, -9.6, 0.6), (-0.5, -3, -0.5, 1, 3, 1, shoot), (-0.5, -4, -1, 3, 1, 2, shoot), rot=(0, 0, 20))


# ---- Dressed ----
# First draft by Opus, needs Astra review. Grey on purpose: the outline has to do it alone.

GREY = hexes('6e6e6e 808080 929292 a4a4a4')


def dressed(g):
    """The bottom of her chest is 6 units off the ground and that of her hips 3. The band goes right round her chest, and nothing here may cover it."""
    cloth = lambda p: pick(GREY, 1.6 + 0.8 * p.light)
    edge = lambda p: pick(GREY, 0.4 + 0.6 * p.light)

    # A flyer: out and out to a hem that the wind has got under, longer behind.
    g.part('smock_flyer_core', 'hips_bulk', (0, 0, 0), (-3, -2.6, -2.5, 6, 2, 5, cloth, {'grow': 0.1}), (-3, -0.8, -3.1, 6, 2, 6, cloth))
    g.part('smock_flyer_back', 'hips_bulk', (0, -2, 2), (-2.8, 0, -0.7, 5, 5, 1, cloth, {'grow': 0.1}), (-2.8, 4.6, -0.9, 5, 1, 1, edge, {'grow': 0.26}), rot=(58, 0, 0))
    g.part('smock_flyer_fill', 'hips_bulk', (0, -1.4, 1.4), (-2.6, 0, -1.6, 5, 4, 3, cloth, {'grow': 0.04}), rot=(30, 0, 0))
    g.both('smock_flyer_side', 'hips', (2.4, -2.8, 0), (-0.6, 0, -2.5, 2, 5, 5, cloth), rot=(0, 0, -52))
    g.both('smock_flyer_gore', 'smock_flyer_side_{}', (-0.4, 0, 0), (-0.8, 0.3, -2.6, 2, 5, 5, cloth, {'grow': 0.05}), rot=(0, 0, 22))
    g.both('smock_flyer_inner', 'smock_flyer_side_{}', (-0.6, 0.2, 0), (-1, 0.4, -2.7, 2, 4, 5, cloth, {'grow': 0.1}), rot=(0, 0, 44))
    g.both('smock_flyer_tip', 'smock_flyer_side_{}', (0.5, 4.4, 0), (-1, -0.2, -2.9, 1, 3, 6, edge, {'grow': 0.08}), rot=(0, 0, -56))

    # A pond child: a round bell down to the ground, and a ring standing out where each ripple is.
    g.part('smock_pond_core', 'hips_bulk', (0, 0, 0), (-3, -2.8, -2.6, 6, 2, 5, cloth, {'grow': 0.1}), (-3, -1.1, -3.6, 6, 2, 7, cloth), (-3, 0.7, -4.2, 6, 2, 8, cloth, {'grow': 0.05}))
    g.both('smock_pond_side', 'hips', (3, 0, 0), (-0.5, -2.8, -2, 2, 2, 4, cloth), (-0.5, -1.4, -3, 3, 1, 6, edge, {'grow': 0.12}), (-0.5, -0.6, -2.4, 3, 1, 5, cloth), (-0.5, 0.4, -3.4, 4, 1, 7, edge, {'grow': 0.16}), (-0.5, 1.2, -2.8, 4, 1, 6, cloth), (-0.5, 1.9, -3.6, 4, 1, 7, edge, {'grow': 0.02}))

    # A player: cut off short at the waist, long bare legs apart, and the ends of a sash flying. hips_bulk itself isn't drawn, or it would be a skirt.
    g.part('smock_player_core', 'chest_bulk', (0, 0, 0), (-2.5, 0.5, -2, 5, 1, 4, edge, {'grow': 0.4}), (-2.5, 1.4, -2, 5, 1, 4, cloth, {'grow': 0.16}))
    g.both('smock_player_thigh', 'hips', (1.7, 0, 0), (-1.1, -2.6, -1.2, 2, 3, 2, edge, {'grow': 0.1}))
    g.part('smock_player_tails', 'chest', (2.5, 1, 0.4), (-0.4, -1.2, -1.4, 2, 2, 3, edge))
    g.part('smock_player_end_long', 'smock_player_tails', (0.8, 0, -0.4), (-1, 0, -0.5, 2, 7, 1, edge), rot=(28, 0, -66))
    g.part('smock_player_end_short', 'smock_player_tails', (0.8, 0.4, 0.5), (-1, 0, -0.5, 2, 5, 1, edge), rot=(44, 0, -30))

    # A minder: a pocket like a sack across the front of her, and the bow that ties it standing out behind.
    g.part('smock_minder_core', 'hips_bulk', (0, 0, 0), (-3, -3, -2, 6, 1, 4, edge, {'grow': 0.3}), (-3, -2, -4.8, 6, 3, 4, cloth), (-2.5, 0.4, -4.3, 5, 1, 3, cloth), (-3, -2.6, -5.2, 6, 1, 4, edge, {'grow': 0.06}))
    g.both('smock_minder_side', 'hips', (3, 0, 0), (-0.5, -1.7, -4.5, 3, 3, 5, cloth), (-0.4, 0.6, -4.2, 2, 1, 4, cloth, {'grow': 0.04}), (-0.5, -2.3, -4.8, 3, 1, 5, edge, {'grow': 0.14}), (2.1, -1, -4, 1, 2, 4, cloth, {'grow': 0.1}))
    g.both('smock_minder_bow', 'hips', (1, -2.2, 2.8), (0, -1.4, -0.5, 6, 3, 1, edge), (4.8, -1.9, -0.5, 1, 4, 1, edge, {'grow': 0.08}), rot=(0, -12, 26))

    # A traveller: a short cape, and a bedroll across her back that's wider than her shoulders.
    g.part('smock_traveller_core', 'chest_bulk', (0, -3.8, 1.9), (-2.5, 0, 0, 5, 7, 1, cloth), rot=(16, 0, 0))
    g.both('smock_traveller_side', 'chest', (2.2, -3.6, 2.2), (-0.6, 0, 0, 3, 7, 1, cloth, {'grow': 0.05}), rot=(16, 0, -26))
    g.part('smock_traveller_roll', 'chest', (0, -3, 5.6), (-6, -2, -1.5, 12, 4, 3, edge), (-6, -1.5, -2, 12, 3, 4, edge, {'grow': -0.02}))
    g.both('smock_traveller_end', 'chest', (5, -3, 5.6), (0, -2, -1.5, 4, 4, 3, cloth, {'grow': 0.12}), (0, -1.5, -2, 4, 3, 4, cloth, {'grow': 0.1}))

    # What a carved child has from her carver, on a plain smock.
    g.both('trim_cuffs', 'arm_{}', (1.6, 2.2, 0), (0, -0.6, -1.5, 4, 1, 3, edge), (0.4, 0.3, -1, 3, 1, 2, cloth, {'grow': 0.04}), rot=(0, -28, -34))
    g.part('trim_ripple_core', 'hips_bulk', (0, 0, 0), (-3, -0.9, -3, 6, 1, 6, edge, {'grow': 0.1}))
    g.both('trim_ripple_side', 'hips', (3, -0.4, 0), (-0.4, -0.5, -2.4, 3, 1, 5, edge, {'grow': 0.05}), (2, -1.3, -2, 1, 1, 4, edge, {'grow': 0.14}))
    g.part('trim_sash_core', 'chest_bulk', (0, 0, 0), (-2.5, 0.45, -2, 5, 1, 4, edge, {'grow': 0.38}))
    g.part('trim_sash_tail', 'chest', (2.7, 0.9, 0.3), (-0.8, 0, -0.5, 2, 6, 1, edge), (-0.6, -0.7, -1, 2, 2, 2, edge, {'grow': 0.05}), rot=(30, 0, -48))
    g.part('trim_pocket', 'hips', (-2.8, -0.4, -0.6), (-3.6, -0.8, -1.5, 4, 3, 3, cloth), (-3.8, -1.4, -1.5, 4, 1, 3, edge, {'grow': 0.14}))
    g.part('trim_bedroll', 'chest', (0, -2.2, 4.4), (-1, -7, -1.5, 2, 14, 3, edge), (-1.5, -7, -1, 3, 14, 2, edge, {'grow': -0.03}), (-1.5, -5, -1.5, 3, 1, 3, cloth, {'grow': 0.16}), (-1.5, 4, -1.5, 3, 1, 3, cloth, {'grow': 0.16}), rot=(0, 0, 52))


# ---- Movements ----

def arms(x, out, turn=0):
    """Both alike: x swings them (forward is less than nothing), out lifts them from her sides."""
    return {'arm_left': (x, turn, -out), 'arm_right': (x, -turn, out)}


def size(tall):
    """Squashed or stretched, and as much stone in her as before."""
    wide = 1 / math.sqrt(tall)
    return (wide, tall, wide)


def bow(hips, chest=0, head=0):
    """Bent forward at the hips, her feet staying where they are."""
    return {'hips': (hips, 0, 0), 'leg_left': (-hips, 0, 0), 'leg_right': (-hips, 0, 0), 'chest': (chest, 0, 0), 'head': (head, 0, 0)}


ZERO = (0, 0, 0)
BOXED = {'leg_left': {'r': (-88, 0, 0), 'p': (1, -0.6, 0), 's': (1, 2, 1)}, 'leg_right': {'r': (-88, 0, 0), 'p': (-1, -0.6, 0), 's': (1, 2, 1)}}
IN = {'arm_left': {'p': (-0.5, 1.1, 0)}, 'arm_right': {'p': (0.5, 1.1, 0)}}
DOWN = {'hips': {'r': ZERO, 'p': (0, -2.8, 0)}, 'leg_left': {'r': (-84, -13, 0), 'p': (0, 1.3, 0)}, 'leg_right': {'r': (-84, 13, 0), 'p': (0, 1.3, 0)}}
STAND = {'hips': {'r': ZERO, 'p': ZERO}, 'leg_left': {'r': ZERO, 'p': ZERO}, 'leg_right': {'r': ZERO, 'p': ZERO}}


def body(r=ZERO, p=ZERO, s=1.0): return {'body': {'r': r, 'p': p, 's': size(s)}}


def moves(g):
    # Small looks about, a rise and fall of the chest, and a glance at her own toes, which she tries.
    g.move('IDLE', 7, [(0, {'head': ZERO, 'chest': ZERO, **arms(0, 0), 'leg_right': ZERO, **body()}), (1.0, {'head': (-3, 18, 3), 'chest': (0, 5, 0)}), (2.1, {'head': (-3, 20, 5), 'chest': (0, 6, 0), **arms(0, 5)}), (2.6, {'head': (4, -4, 0), **body(s=0.97)}),
                       (3.2, {'head': (-6, -20, -4), 'chest': (0, -5, 0), **body()}), (4.1, {'head': (-6, -22, -6), 'chest': (0, -5, 0), 'leg_right': ZERO}), (4.6, {'head': (24, 6, 0), 'chest': (6, 0, 0), 'leg_right': (-22, 0, 0), **arms(-8, 10)}), (4.9, {'leg_right': (4, 0, 0)}), (5.2, {'head': (26, 6, 0), 'chest': (6, 0, 0), 'leg_right': (-22, 0, 0)}),
                       (5.6, {'leg_right': ZERO, 'head': (10, 0, 0), 'chest': ZERO}), (7, {'head': ZERO, 'chest': ZERO, **arms(0, 0), **body()})], loop=True)
    # She only changes shape: the code carries her through the air, and leaves the ground at about a fifth and comes down at about four. Her head is
    # still going when the rest of her has stopped, and comes up as this gives way to what's next.
    late = {'head': (13, 0, 0)}
    g.move('HOP', 0.5, [(0, {**body(), **late, **arms(0, 0), 'scarf_end': ZERO, 'scarf_tail': ZERO, 'chest': ZERO}), (0.1, {**body((-9, 0, 0), s=0.84), 'head': (4, 0, 0), 'chest': (-9, 0, 0), **arms(34, 14), 'leg_left': (9, 0, 0), 'leg_right': (9, 0, 0)}), (0.17, {**body((5, 0, 0), s=1.17), 'head': (-12, 0, 0), 'chest': (3, 0, 0), **arms(-24, 58), 'leg_left': (10, 0, 0), 'leg_right': (10, 0, 0), 'scarf_end': (-26, 0, 0), 'scarf_tail': (-20, 0, 0)}),
                        (0.29, {**body(s=1.05), 'head': (-10, 0, 0), 'chest': (2, 0, 0), **arms(-14, 82), 'leg_left': (-28, 0, 0), 'leg_right': (-28, 0, 0), 'scarf_end': (16, 0, -14), 'scarf_tail': (16, 0, 14)}), (0.39, {**body(s=1.04), 'head': (-6, 0, 0), **arms(-14, 74), 'leg_left': ZERO, 'leg_right': ZERO}), (0.44, {**body(s=0.76), 'head': (6, 0, 0), 'chest': (7, 0, 0), **arms(-12, 30), 'scarf_end': (-14, 0, 0), 'scarf_tail': (-10, 0, 0)}),
                        (0.5, {**body(), **late, **arms(0, 0), 'scarf_end': ZERO, 'scarf_tail': ZERO, 'chest': ZERO})], ends=True)
    whee = lambda k: {'chest': (-15, 0, 2 * k), 'head': (4, 0, 5 * k), 'arm_left': (-24, 0, -108 - 8 * k), 'arm_right': (-24, 0, 108 - 8 * k), 'scarf_end': (24 + 14 * k, 0, 0)}
    kick = lambda k: {'leg_left': {'r': (-90 - 7 * k, -14, 0), 'p': (0, 1.6, 0)}, 'leg_right': {'r': (-90 + 7 * k, 14, 0), 'p': (0, 1.6, 0)}}
    g.move('SLIDE', 0.6, [(0, {**DOWN, **whee(-1), **kick(-1)}), (0.3, {**whee(1), **kick(1)}), (0.6, {**DOWN, **whee(-1), **kick(-1)})], loop=True)
    # The same for the first time down, sitting as high as her block lets her.
    g.move('SLIDE_BLOCK', 0.6, [(0, {**whee(-1), 'block': (0, 0, -1)}), (0.3, {**whee(1), 'block': (0, 0, 1)}), (0.6, {**whee(-1), 'block': (0, 0, -1)})], loop=True)
    # Tipped out: her legs come straight from where they were in her block, and she's down at 0.4 on feet she has never stood on.
    g.move('FREE', 1.2, [(0, {**body((-6, 0, 0)), **BOXED, **arms(-24, 100), 'head': (-4, 0, 0), 'chest': (-12, 0, 0)}), (0.2, {**body((-3, 0, 0), s=1.05), 'leg_left': {'r': (-50, -4, 0), 'p': (0.3, 0, 0), 's': (1, 1.2, 1)}, 'leg_right': {'r': (-50, 4, 0), 'p': (-0.3, 0, 0), 's': (1, 1.2, 1)}, **arms(-14, 112), 'head': (6, 0, 0), 'chest': (0, 0, 0)}), (0.36, {**body(s=1.1), **{n: {'r': ZERO, 'p': ZERO, 's': (1, 1, 1)} for n in ('leg_left', 'leg_right')}, **arms(-10, 88), 'head': (12, 0, 0)}), (0.44, {**body(s=0.7), 'head': (16, 0, 0), 'chest': (10, 0, 0), **arms(-20, 45)}),
                         (0.54, {**body((0, 0, 9), s=0.94), 'chest': (0, 0, 7), 'head': (4, 0, -14), 'arm_left': (0, 0, -96), 'arm_right': (0, 0, 40)}), (0.65, {**body((0, 0, -8), s=0.98), 'chest': (0, 0, -6), 'head': (2, 0, 12), 'arm_left': (0, 0, -40), 'arm_right': (0, 0, 92)}), (0.77, {**body(s=1.07), 'chest': (-5, 0, 0), 'head': (-10, 0, 0), **arms(0, 20)}),
                         (0.9, {**body(), 'chest': (10, 0, 0), 'head': (36, 0, 0), **arms(16, 22), 'leg_left': {'r': ZERO}}), (0.97, {'leg_left': {'r': (-20, 0, 0)}}), (1.06, {'head': (36, 6, 0), 'chest': (10, 0, 0), 'leg_left': {'r': ZERO}}), (1.2, {'head': ZERO, 'chest': ZERO, **arms(0, 0), **body()})])
    g.move('BUTT', 0.6, [(0.16, {**body((-9, 0, 0), (0, 0, 2.2), 0.88), 'chest': (-6, 0, 0), 'head': (30, 0, 0), **arms(-20, 20)}), (0.26, {**body((22, 0, 0), (0, 0.4, -4.5), 1.06), 'chest': (18, 0, 0), 'head': (24, 0, 0), **arms(62, 22)}), (0.34, {**body((14, 0, 0), (0, 0, -3.4), 0.92), 'chest': (12, 0, 0), 'head': (12, 0, 0), **arms(36, 26)}), (0.46, {**body((-5, 0, 0), (0, 0, -0.6)), 'chest': (-3, 0, 0), 'head': (-8, 0, 0), **arms(0, 14)}), (0.6, {**body()})])
    # Up off the ground as she's hit, flat on her back, rocking there with her feet in the air, and up again with a bounce.
    flat_ = lambda a, k: {**body((-88 + a, 0, k)), 'head': (18 - a / 2, 0, -k), 'chest': (6, 0, 0)}
    g.move('TUMBLE', 1.6, [(0.08, {**body((-24, 0, 5), (0, 2.5, 0)), 'head': (18, 0, 0), **arms(-50, 50)}), (0.24, {**flat_(0, 6), **arms(-30, 95), 'leg_left': (-20, 0, 0), 'leg_right': (-35, 0, 0)}), (0.42, {**flat_(24, 8), **arms(-60, 60), 'leg_left': (-50, 0, 0), 'leg_right': (-30, 0, 0)}), (0.6, {**flat_(-9, -8), **arms(-20, 80), 'leg_left': (-24, 0, 0), 'leg_right': (-52, 0, 0)}),
                           (0.78, {**flat_(15, -5), **arms(-60, 60), 'leg_left': (-48, 0, 0), 'leg_right': (-26, 0, 0)}), (0.95, {**flat_(0, 0), **arms(20, 40), 'leg_left': (-60, 0, 0), 'leg_right': (-60, 0, 0)}), (1.16, {**body((8, 0, 0), (0, 1.8, 0), 1.05), 'head': (6, 0, 0), 'chest': (6, 0, 0), **arms(-40, 40), 'leg_left': ZERO, 'leg_right': ZERO}),
                           (1.26, {**body((0, 0, 0), s=0.84), 'head': (10, 0, 0)}), (1.36, {**body(s=1.02), 'head': (-2, 26, 0), **arms(0, 8)}), (1.46, {**body(), 'head': (-2, -26, 0)}), (1.6, {**body(), 'head': ZERO, 'chest': ZERO, **arms(0, 0)})])
    up = lambda k: {**arms(-14, 116), 'head': (-14, 0, 7 * k), 'chest': (-3, 0, 3 * k)}
    g.move('GLAD', 0.9, [(0.1, {**body(s=0.82), **arms(-20, 26), 'head': (10, 0, 0), 'chest': (6, 0, 0)}), (0.26, {**body(p=(0, 3.4, 0), s=1.12), **up(1), 'leg_left': (-18, 0, 0), 'leg_right': (14, 0, 0)}), (0.4, {**body(s=0.84), **arms(-12, 112), 'head': (2, 0, 0), 'leg_left': ZERO, 'leg_right': ZERO}), (0.55, {**body(p=(0, 2.6, 0), s=1.1), **up(-1), 'leg_left': (14, 0, 0), 'leg_right': (-18, 0, 0)}),
                         (0.69, {**body(s=0.86), **arms(-10, 70), 'head': (6, 0, 0), 'leg_left': ZERO, 'leg_right': ZERO}), (0.8, {**body(s=1.03), **arms(0, 10)}), (0.9, {**body()})])
    g.move('LOOK', 1.2, [(0.2, {'head': (10, 0, 22), 'chest': (9, 0, 0), **arms(8, 6)}), (0.5, {'head': (12, 0, 24), 'chest': (10, 0, 0)}), (0.68, {'head': (10, 0, -20), 'chest': (8, 0, 0)}), (0.95, {'head': (10, 0, -21), 'chest': (8, 0, 0), **arms(8, 6)}), (1.2, {'head': ZERO, 'chest': ZERO, **arms(0, 0)})])
    prop = {**DOWN, 'chest': (-6, 0, 0), 'arm_left': (24, 0, -16), 'arm_right': (24, 0, 16)}
    g.move('SIT', 6, [(0, {**prop, 'head': (4, 0, 0)}), (1.4, {'head': (0, 22, 4), 'chest': (-4, 0, 0)}), (2.4, {'head': (0, 22, 4), 'leg_left': (-84, -13, 0), 'leg_right': (-84, 13, 0)}), (2.8, {'leg_left': (-96, -13, 0), 'head': (12, 4, 0)}), (3.2, {'leg_left': (-84, -13, 0), 'leg_right': (-96, 13, 0)}), (3.6, {'leg_left': (-96, -13, 0), 'leg_right': (-84, 13, 0)}),
                      (4.0, {'leg_left': (-84, -13, 0), 'head': (12, 0, 0)}), (4.9, {'head': (-12, -16, -5), 'chest': (-8, 0, 0)}), (6, {**prop, 'head': (4, 0, 0)})], loop=True)

    # Up on one edge and over to the other, her mittens on the rim.
    def tip(a): return {'body': {'r': (0, 0, a), 'p': (0, 6 * math.sin(math.radians(abs(a))), 0)}, 'chest': (0, 0, -0.9 * a)}
    rim = {'arm_left': {'r': (-8, 0, -52), 'p': (0.8, 0, 0)}, 'arm_right': {'r': (-8, 0, 52), 'p': (-0.8, 0, 0)}}
    g.move('ROCK', 4.8, [(0, {**tip(0), **rim, 'head': ZERO}), (0.3, {**tip(9), 'head': (0, 6, -6)}), (0.6, tip(0)), (0.9, {**tip(-9), 'head': (0, -6, 6)}), (1.2, tip(0)), (1.5, {**tip(8), 'head': (0, 14, -4)}), (1.8, tip(0)), (2.1, {**tip(0), 'head': (-4, 32, 0), **rim}), (2.8, {**tip(0), 'head': (-6, 34, 5)}), (3.4, {**tip(0), 'head': (-4, -30, 0)}), (4.1, {**tip(0), 'head': (4, -32, -5), **rim}), (4.8, {**tip(0), **rim, 'head': ZERO})], loop=True)
    wriggle = lambda k: {'body': {'r': (0, 5 * k, 2 * k)}, 'chest': (0, 9 * k, 4 * k), 'head': (12, -6 * k, 9 * k), **arms(-26, 16)}
    g.move('PAT', 1, [(0.12, {**wriggle(0), 'body': {'r': ZERO}, 'head': (18, 0, 0)})] + [(0.12 + 0.15 * i, wriggle((-1) ** i)) for i in range(1, 5)] + [(0.84, {'head': (-12, 0, 0), 'chest': (-3, 0, 0), **arms(0, 20)}), (1, {n: ZERO for n in ('chest', 'head', 'arm_left', 'arm_right')})])
    reach = lambda k, h: {'arm_left': {'r': (-10, 0, -158 + 9 * k), 'p': (2.2, 1.5, 0), 's': (1, 1.42, 1)}, 'arm_right': {'r': (-10, 0, 158 + 9 * k), 'p': (-2.2, 1.5, 0), 's': (1, 1.42, 1)}, 'head': h}
    one = {'p': ZERO, 's': (1, 1, 1)}
    g.move('FEEL', 1.5, [(0, {'arm_left': {'r': ZERO, **one}, 'arm_right': {'r': ZERO, **one}, 'head': ZERO}), (0.25, reach(0, (12, 0, 0))), (0.45, reach(1, (14, 0, 5))), (0.62, reach(-1, (14, 0, -5))), (0.8, reach(1, (10, 8, 5))), (0.98, reach(-1, (-10, 0, 0))), (1.15, reach(0, (-14, 0, 0))), (1.5, {'arm_left': {'r': ZERO, **one}, 'arm_right': {'r': ZERO, **one}, 'head': ZERO})])
    g.move('ROLL', 0.7, [(0.2, {**bow(16, 12, -14), 'arm_right': (58, 0, 0), 'arm_left': (-26, 0, -12)}), (0.34, {**bow(26, 16, -26), 'arm_right': (-74, 0, 0), 'arm_left': (24, 0, -22)}), (0.46, {**bow(14, 6, -16), 'arm_right': (-112, 0, 0), 'arm_left': (16, 0, -16)}), (0.7, {**bow(0), **arms(0, 0)})])
    aim = lambda z: {**bow(10, 14, -16), 'arm_right': (-104, 0, z), 'arm_left': (30, 0, -16)}
    g.move('AIM', 1.2, [(0.22, {**aim(4), 'head': (-16, 0, 14)}), (0.45, {**aim(-7), 'head': (-14, 5, 16)}), (0.66, {**aim(3), 'head': (-14, -3, 16)}), (0.95, {**aim(-1), 'head': (-14, 0, 16), **{'body': {'s': size(0.96)}}}), (1.2, {**bow(0), **arms(0, 0), 'body': {'s': size(1)}})])
    draw = lambda x, z: {'arm_right': {'r': (-68 + x, 0, z), 's': (1, 1.25, 1)}}
    bent = {**bow(34, 36, -30), 'arm_left': (20, 0, -30)}
    g.move('DRAW', 2, [(0, {**bent, **draw(0, -10)}), (0.25, draw(-14, 12)), (0.5, draw(8, 10)), (0.75, draw(-6, -16)), (1.0, {**draw(-18, 4), 'head': (-28, 8, 8)}), (1.25, draw(8, -8)), (1.45, draw(-4, 12)), (1.65, {**draw(-4, 10), 'head': (-34, -6, -8)}), (2, {**bent, **draw(0, -10)})], loop=True)
    g.move('WAVE', 1.2, [(0.2, {'arm_right': (-14, 0, 112), 'head': (-4, 0, 9), 'chest': (0, 0, 4), 'body': {'s': size(1.03)}})] + [(0.2 + 0.16 * i, {'arm_right': (-14, 0, 112 + 20 * (-1) ** i)}) for i in range(1, 5)] + [(0.95, {'arm_right': (-14, 0, 108), 'head': (-4, 0, 9), 'chest': (0, 0, 4), 'body': {'s': size(1.03)}}), (1.2, {'arm_right': ZERO, 'head': ZERO, 'chest': ZERO, 'body': {'s': size(1)}})])
    apart, shut = arms(-74, 16, -8), arms(-74, -10, 24)
    g.move('CLAP', 1, [(0.14, {**apart, 'head': (-4, 0, 6)})] + [(0.14 + 0.1 * i, {**(shut if i % 2 else apart), 'body': {'p': (0, 0 if i % 2 else 0.9, 0)}}) for i in range(1, 7)] + [(0.82, {**apart, 'head': (-4, 0, -6)}), (1, {**arms(0, 0), 'head': ZERO, 'body': {'p': ZERO}})])
    # Up on her toes: feet tipped, and the whole of her that much higher.
    toes = {'leg_left': (16, 0, 0), 'leg_right': (16, 0, 0)}
    out = {**arms(-52, -8), 'head': (-14, 0, 0), 'chest': (4, 0, 0), **toes, 'hips': {'p': (0, 0.9, 0)}}
    g.move('HOLD', 3, [(0, out), (1.0, {**out, 'head': (-17, 5, 5), 'hips': {'p': (0, 1.3, 0)}}), (1.5, {**out, **arms(-57, -8), 'hips': {'p': (0, 0.7, 0)}}), (2.1, {**out, 'head': (-17, -5, -5), 'hips': {'p': (0, 1.3, 0)}}), (3, out)], loop=True)
    # These three only hold a pose, for the code to lay over any other movement.
    g.move('BOXED', 1, [(0, {**BOXED, **IN}), (1, {**BOXED, **IN})], loop=True)
    lift = {'arm_left': {'r': (-6, 0, -158), 'p': (2.7, 1.8, -0.5), 's': (1, 1.35, 1)}, 'arm_right': {'r': (-6, 0, 158), 'p': (-2.7, 1.8, -0.5), 's': (1, 1.35, 1)}}
    g.move('CARRY', 1, [(0, lift), (1, lift)], loop=True)
    lift = {'arm_right': {'r': (-8, 0, 114), 'p': (-2.2, 2, 0)}}
    g.move('RAISE', 1, [(0, lift), (1, lift)], loop=True)
    lift = {'arm_right': {'r': (-8, 0, 96), 'p': (-4.2, 1.6, 0)}}
    g.move('RAISE_WIDE', 1, [(0, lift), (1, lift)], loop=True)
    lift = {'arm_left': {'r': (0, 0, -62), 'p': ZERO}, 'arm_right': {'r': (0, 0, 62), 'p': ZERO}}
    g.move('SPREAD', 1, [(0, lift), (1, lift)], loop=True)
    back = {'hips': (16, 0, 0), 'chest': (12, 0, 0), 'leg_left': {'r': (-66, -34, 0), 'p': (0.6, 0.6, 0)}, 'leg_right': {'r': (-66, 34, 0), 'p': (-0.6, 0.6, 0)}, 'arm_left': (-112, 10, 0), 'arm_right': (-112, -10, 0)}
    g.move('RIDE', 5, [(0, {**back, 'head': (-20, 0, 0)}), (1.0, {'head': (-20, 26, 0), 'chest': (12, 4, 0)}), (1.9, {'head': (-26, 28, 6), 'chest': (12, 4, 0)}), (2.8, {'head': (-20, -24, 0), 'chest': (12, -4, 0)}), (3.7, {'head': (-8, -20, -12), 'chest': (14, -4, 0)}), (5, {**back, 'head': (-20, 0, 0)})], loop=True)
    mill = lambda a: {'arm_left': (a, 0, -62), 'arm_right': (a + 180, 0, 62)}
    g.move('WOBBLE', 1, [(0, {**mill(0), 'head': ZERO}), (0.14, {**mill(-120), **body((-10, 0, 0)), 'head': (10, 0, 0)}), (0.3, {**mill(-260), **body((12, 0, 5)), 'head': (-8, 0, -6)}), (0.46, {**mill(-400), **body((-13, 0, -5)), 'head': (12, 0, 6), **STAND}), (0.62, {**DOWN, **body(s=0.86), 'head': (14, 0, 0), 'arm_left': (-336, 0, -40), 'arm_right': (-156 - 180, 0, 40), 'chest': (6, 0, 0)}),
                         (0.74, {**DOWN, **body(s=1.03), 'head': (-4, 0, 0), 'chest': (-3, 0, 0)}), (1, {**DOWN, **body(), 'head': (6, 0, 8), 'chest': ZERO, 'arm_left': (-344, 0, -14), 'arm_right': (-344, 0, 14)})], ends=True)
    g.move('SPLASH', 0.8, [(0.12, {**body(s=0.8), **arms(24, 22), 'head': (10, 0, 0)}), (0.3, {**body(p=(0, 5, 0), s=1.12), **arms(-10, 122), 'head': (12, 0, 0), 'leg_left': (-52, -8, 0), 'leg_right': (-52, 8, 0)}), (0.42, {**body(s=0.72), **arms(-16, 60), 'head': (16, 0, 0), 'leg_left': (0, 0, -12), 'leg_right': (0, 0, 12)}), (0.54, {**body(p=(0, 0.8, 0), s=1.06), 'head': (-10, 0, 0), **arms(-8, 84)}), (0.66, {**body(s=0.96)}), (0.8, {**body(), 'leg_left': ZERO, 'leg_right': ZERO, 'head': ZERO, **arms(0, 0)})])
    lean = lambda a: {'body': {'r': (0, 0, a), 'p': (0, 0.6, 0)}, 'chest': (0, 0, a * 0.8), 'arm_left': (-40, 0, -30), 'arm_right': (-60, 0, 10)}
    g.move('PEEK', 2, [(0, {**lean(-4), 'head': (0, 0, 4)}), (0.45, {**lean(-20), 'head': (0, 8, 24)}), (0.8, {**lean(-21), 'head': (-4, 16, 26)}), (1.15, {**lean(-21), 'head': (2, -8, 22)}), (1.35, {**lean(-20), 'head': (0, 0, 24)}), (1.6, {**lean(-4), 'head': (8, 0, 4)}), (2, {**lean(-4), 'head': (0, 0, 4)})], loop=True)
    g.move('SHAKE', 0.8, [(0.1, {'head': (6, 26, 0), 'chest': (0, -4, 0)}), (0.24, {'head': (6, -30, 0), 'chest': (0, 5, 0)}), (0.38, {'head': (6, 28, 0), 'chest': (0, -4, 0)}), (0.52, {'head': (6, -22, 0), 'chest': (0, 3, 0)}), (0.66, {'head': (3, 10, 0), 'chest': ZERO}), (0.8, {'head': ZERO})])
    # Twice, and she means it: up a little first, and all of her goes with it.
    g.move('NOD', 1, [(0.12, {'head': (-14, 0, 0), 'chest': (-4, 0, 0), **arms(6, 8)}), (0.3, {'head': (26, 0, 0), 'chest': (8, 0, 0)}), (0.46, {'head': (-10, 0, 0), 'chest': (-2, 0, 0)}), (0.64, {'head': (24, 0, 0), 'chest': (7, 0, 0)}), (0.82, {'head': (-6, 0, 4), 'chest': ZERO}), (1, {'head': ZERO, 'chest': ZERO, **arms(0, 0)})])
    g.move('TEACH', 1.5, [(0.2, {'arm_right': (-92, 26, 0), 'head': (-2, 24, 0), 'chest': (0, 12, 0)}), (0.34, {'arm_right': (-84, 26, 0)}), (0.46, {'arm_right': (-96, 26, 0)}), (0.62, {'arm_right': (-90, 26, 0), 'head': (-2, 24, 0), 'chest': (0, 12, 0), 'arm_left': ZERO}), (0.82, {'arm_right': (0, 0, 6), 'arm_left': (-80, 0, -14), 'head': (-6, -6, -8), 'chest': (0, -6, 0)}),
                          (0.94, {'arm_left': (-134, 0, -14)}), (1.06, {'arm_left': (-80, 0, -14)}), (1.18, {'arm_left': (-134, 0, -14), 'head': (-10, -6, -10), 'chest': (0, -6, 0)}), (1.28, {'arm_left': (-84, 0, -14)}), (1.5, {n: ZERO for n in ('arm_left', 'arm_right', 'head', 'chest')})])
    # From right down in it, with only the top of her head out: up, a mitten to one eye, and a look round.
    rest = {n: {'r': ZERO, 'p': ZERO} for n in ('arm_left', 'arm_right', 'chest')}
    rub = lambda k: {'chest': {'r': (4, 0, 0), 'p': (0, 0.3, 0)}, 'arm_left': {'r': (-128 + 6 * k, -4 + 9 * k, 10), 'p': (0.4, 0.6, -0.6)}, 'arm_right': {'r': (-8, 0, 50), 'p': (-0.6, 0.9, 0)}, 'head': (12, 4 * k, -10)}
    g.move('WAKE', 1.5, [(0, {'chest': {'r': (6, 0, 0), 'p': (0, -5.6, 0)}, 'head': (6, 0, 0), 'arm_left': {'r': (-30, 0, 0), 'p': ZERO}, 'arm_right': {'r': (-30, 0, 0), 'p': ZERO}}), (0.18, {'chest': {'r': (6, 0, 0), 'p': (0, -5.2, 0)}, 'head': (6, 14, 0)}), (0.3, {'arm_left': {'r': (-44, 0, 0), 'p': (-0.6, 0, 0)}, 'arm_right': {'r': (-44, 0, 0), 'p': (0.6, 0, 0)}}), (0.42, {'chest': {'r': (-6, 0, 0), 'p': (0, 0.8, 0)}, 'head': (-10, 0, 0), **rim}), (0.58, rub(-1)), (0.68, rub(1)), (0.78, rub(-1)), (0.88, rub(1)),
                         (1.04, {**rest, **rim, 'head': (-4, 26, 0)}), (1.16, {'head': (-4, 28, 3)}), (1.34, {**rest, **rim, 'head': (-4, -22, 0)}), (1.5, {**rest, 'head': ZERO})])
    nap = lambda k: {'chest': {'r': (14 - k, 0, 0), 'p': (0, -2.6 + 0.35 * k, 0.6)}, 'head': (24 - 2 * k, 14, 13), 'arm_left': {'r': (-104 + k, 40, 0), 'p': (1, 1.2, -1.6)}, 'arm_right': {'r': (-104 + k, -40, 0), 'p': (-1, 1.2, -1.6)}}
    g.move('ASLEEP', 4, [(0, nap(0)), (1.7, nap(1)), (2.1, nap(1)), (4, nap(0))], loop=True)
    ask = lambda k: {**arms(-88 - 6 * k, 4), 'head': (-14, 0, 6 * k), 'chest': (10, 0, 0), 'hips': {'p': (0, 1.1, 0)}, **toes}
    g.move('REACH', 0.8, [(0.1, {**arms(-20, 10), 'head': (6, 0, 0), 'hips': {'p': (0, -0.2, 0)}}), (0.28, ask(0)), (0.4, ask(1)), (0.52, ask(-1)), (0.62, ask(0)), (0.8, {**arms(0, 0), 'head': ZERO, 'chest': ZERO, 'hips': {'p': ZERO}, 'leg_left': ZERO, 'leg_right': ZERO})])
    jab = lambda out, k: {'arm_right': {'r': (-92, 10 * k, 0), 'p': (0, 0, -1.6 * out)}, 'feather': (0, 0, -34), 'feather_top': (0, 0, 16 * k), 'chest': (6 + 10 * out, 8 * out, 0), 'head': (-6 - 6 * out, -6 * out, 7 * k), 'arm_left': (20 * out, 0, -14)}
    g.move('TICKLE', 1, [(0.12, jab(-0.3, 0)), (0.24, jab(1, 1)), (0.32, jab(0.7, -1)), (0.4, jab(1, 1)), (0.5, jab(-0.2, 0)), (0.62, jab(1, -1)), (0.7, jab(0.7, 1)), (0.78, jab(1, -1)), (1, {'arm_right': {'r': ZERO, 'p': ZERO}, 'feather': ZERO, 'feather_top': ZERO, 'chest': ZERO, 'head': ZERO, 'arm_left': ZERO})])
    shake = lambda k: {'chest': {'r': (-7 + 5 * k, 0, 0), 'p': (0, 0.25 * k, 0)}, 'head': (-16 + 5 * k, 0, 4), 'arm_left': (-50, 34, 0), 'arm_right': (-50, -34, 0)}
    up_ = lambda a, b: {'leg_left': {'r': (a, -13, 0), 'p': (0, 1.3, 0)}, 'leg_right': {'r': (b, 13, 0), 'p': (0, 1.3, 0)}}
    g.move('LAUGH', 1.2, [(0.1, shake(1)), (0.18, shake(-1)), (0.26, shake(1)), (0.34, shake(-1)), (0.42, {**shake(1), **STAND, 'body': {'s': size(1)}}), (0.58, {**shake(-1), **DOWN, 'head': (10, 0, 0), 'body': {'s': size(0.86)}}), (0.7, {**shake(1), **up_(-112, -84), 'body': {'s': size(1)}}), (0.8, {**shake(-1), **up_(-84, -112)}), (0.9, {**shake(1), **up_(-110, -84)}), (1.0, {**shake(-1), **up_(-84, -106)}), (1.2, {**DOWN, 'chest': {'r': ZERO, 'p': ZERO}, 'head': (4, 0, 0), **arms(0, 10)})], ends=True)
    # Hide and seek: one arm up on the post, her forehead on it, the other behind her back, and she can't keep her feet still.
    post = lambda up, k: {**bow(5, 9, 16), 'head': (16, 0, 5 * k), 'arm_right': {'r': (-168, 0, -22), 'p': (0.4, 0.2, -4.4)}, 'arm_left': (44, 20, 6 * k), 'body': {'p': (0, up, 0)}, 'leg_left': (5 + 7 * up, 0, 0), 'leg_right': (5 + 7 * up, 0, 0)}
    g.move('COUNT', 1.6, [(0, post(0, 1)), (0.2, post(1.5, 1)), (0.4, post(0, 1)), (0.6, post(1.5, 0)), (0.8, post(0, -1)), (1.0, post(1.5, -1)), (1.2, post(0, -1)), (1.4, post(1.5, 0)), (1.6, post(0, 1))], loop=True)
    pump = lambda k, up: {'arm_left': (-20, 0, -118 if k > 0 else -62), 'arm_right': (-20, 0, 118 if k < 0 else 62), 'chest': (0, 8 * k, -5 * k), 'head': (-10, 0, -6 * k), 'body': {'p': (0, up, 0), 's': size(1.08 if up else 0.88)}}
    g.move('CHEER', 0.8, [(0.08, pump(-1, 0)), (0.2, pump(1, 2)), (0.32, pump(1, 0)), (0.44, pump(-1, 2)), (0.56, pump(-1, 0)), (0.66, pump(1, 1)), (0.8, {**arms(0, 0), 'chest': ZERO, 'head': ZERO, 'body': {'p': ZERO, 's': size(1)}})])

    # ---- What they play at camps ----
    # First draft by Opus, needs Astra review.
    # Skipping. It's under her at 0.4, when she's off the ground, and shortened there, or it would go through the floor.
    skip = lambda a, k: {'r': (a, 0, 0), 's': (1, k, 1)}
    spread = lambda x, z=62: {'arm_left': (x, 0, -z), 'arm_right': (x, 0, z)}
    g.move('SKIP', 0.8, [(0, {**body(), 'skipping_vine': skip(0, 1), **spread(0), 'head': (-4, 0, 0), 'leg_left': ZERO, 'leg_right': ZERO}), (0.2, {**body(s=0.86), 'skipping_vine': {'r': (90, 0, 0, 1), 's': (1, 0.86, 1)}, **spread(-16), 'head': (8, 0, 0), 'leg_left': ZERO, 'leg_right': ZERO}), (0.32, {**body(p=(0, 3.4, 0), s=1.06), 'head': (4, 0, 0)}), (0.4, {**body(p=(0, 4.2, 0), s=1.05), 'skipping_vine': {'r': (180, 0, 0, 1), 's': (1, 0.72, 1)}, **spread(0, 54), 'leg_left': (24, 0, 0), 'leg_right': (24, 0, 0)}),
                         (0.5, {**body(p=(0, 2.6, 0)), 'leg_left': ZERO, 'leg_right': ZERO}), (0.6, {**body(s=0.84), 'skipping_vine': {'r': (270, 0, 0, 1), 's': (1, 0.86, 1)}, **spread(16), 'head': (4, 0, 0)}), (0.8, {**body(), 'skipping_vine': {'r': (360, 0, 0, 1), 's': (1, 1, 1)}, **spread(0), 'head': (-4, 0, 0)})], loop=True)
    # On your back: over your one shoulder, "there", and over your other, "and there".
    g.move('TRACK', 4, [(0, {**back, 'head': (0, 0, 0)}), (0.5, {'head': (6, 34, 8), 'chest': (20, 8, -6)}), (0.8, {'arm_left': (-74, 26, -30)}), (0.95, {'arm_left': (-60, 26, -30)}), (1.1, {'arm_left': (-76, 26, -30)}), (1.5, {'head': (8, 36, 10), 'chest': (20, 8, -6), 'arm_left': (-72, 26, -30)}), (1.9, {**back, 'head': (-6, 0, 0)}), (2.5, {'head': (6, -34, -8), 'chest': (20, -8, 6)}), (2.8, {'arm_right': (-74, -26, 30)}), (2.95, {'arm_right': (-60, -26, 30)}), (3.1, {'arm_right': (-76, -26, 30)}), (3.5, {'head': (8, -36, -10), 'chest': (20, -8, 6), 'arm_right': (-72, -26, 30)}), (4, {**back, 'head': (0, 0, 0)})], loop=True)
    # Up at it with both hands, shut on it at 0.36, and a look in between them.
    g.move('SNATCH', 0.9, [(0.14, {**body(s=0.78), **arms(24, 30), 'head': (-16, 0, 0)}), (0.28, {**body(p=(0, 3.6, 0), s=1.16), 'arm_left': (-20, 0, -130), 'arm_right': (-20, 0, 130), 'head': (-20, 0, 0), 'leg_left': (18, 0, 0), 'leg_right': (-14, 0, 0)}), (0.36, {**body(p=(0, 4.6, 0), s=1.08), **arms(-150, -14)}), (0.52, {**body(s=0.8), **arms(-96, -16), 'head': (6, 0, 0), 'leg_left': ZERO, 'leg_right': ZERO}), (0.64, {**body(), **arms(-66, -18), 'head': (26, 0, 8), 'chest': (6, 0, 0)}), (0.76, {**arms(-66, -18), 'head': (26, 0, -6), 'chest': (6, 0, 0)}), (0.9, {**arms(0, 0), 'head': ZERO, 'chest': ZERO, **body()})])
    # Low and round from the side, and she watches it go.
    g.move('SKIM', 0.9, [(0.24, {**bow(10, 8, -8), 'chest': (10, -42, -14), 'head': (-6, 38, 10), 'arm_right': (30, 0, 62), 'arm_left': (-30, 0, -26)}), (0.34, {'chest': (12, -20, -14), 'head': (-6, 20, 10), 'arm_right': (0, 0, 74)}), (0.42, {'chest': (12, 30, -8), 'head': (-8, -26, 6), 'arm_right': (-80, 0, 30)}), (0.54, {**bow(12, 8, -8), 'chest': (12, 44, -4), 'head': (-12, -40, 0), 'arm_right': (-92, 40, 0), 'arm_left': (34, 0, -34), 'leg_right': (8, 0, 0)}), (0.74, {'chest': (4, 20, 0), 'head': (-14, -20, 8), 'arm_right': (-30, 10, 10)}), (0.9, {**bow(0), **arms(0, 0)})])
    g.move('COPY', 0.8, [(0, {**back, 'head': (-20, 0, 0)}), (0.16, {**back, 'chest': {'r': (26, 0, 0), 'p': (0, -2.6, 0)}, 'head': (6, 0, 0)}), (0.4, {**back, 'chest': {'r': (26, 0, 0), 'p': (0, -2.6, 0)}, 'head': (4, 0, 8)}), (0.54, {**back, 'chest': {'r': (2, 0, 0), 'p': (0, 1, 0)}, 'head': (-30, 0, 0)}), (0.8, {**back, 'chest': {'r': (12, 0, 0), 'p': ZERO}, 'head': (-20, 0, 0)})])
    fists = lambda k: {'arm_left': {'r': (0, 0, -52), 's': (1, 0.9, 1)}, 'arm_right': {'r': (0, 0, 52), 's': (1, 0.9, 1)}, 'chest': (-12, 0, 0), 'head': (-8, 24 * k, 0)}
    g.move('KING', 2, [(0, {**fists(-1), **body(), 'leg_right': ZERO, 'leg_left': ZERO}), (0.5, fists(1)), (0.7, {**fists(1), 'leg_right': (-46, 0, 0), **body((0, 0, -4))}), (0.8, {**fists(1), 'leg_right': ZERO, **body(s=0.9)}), (0.92, {**fists(1), **body(s=1.05)}), (1.2, {**fists(1), **body()}), (2, {**fists(-1), **body(), 'leg_right': ZERO, 'leg_left': ZERO})], loop=True)
    # Still, then not quite.
    still = lambda k: {'body': {'r': (0, 0, 5 + 2 * k)}, 'leg_right': (-30, 0, 34), 'leg_left': (0, 0, -5 - 2 * k), 'arm_left': (-10, 0, -112 + 6 * k), 'arm_right': (-30, 0, 74 + 6 * k), 'chest': (0, 0, -3 * k), 'head': (-8, 14, -5 - 2 * k)}
    g.move('STATUE', 4, [(0, still(0)), (2.2, still(0)), (2.36, still(1.6)), (2.52, still(-2)), (2.68, still(2)), (2.84, still(-1.4)), (3.0, still(0.7)), (3.2, still(0)), (4, still(0))], loop=True)
    g.move('THROW', 0.9, [(0.22, {**body((-8, 0, 0)), 'leg_left': (8, 0, 0), 'leg_right': (8, 0, 0), 'chest': (-10, -26, 0), 'head': (-4, 22, 0), 'arm_right': (-196, 0, 22), 'arm_left': (-84, 0, -8)}), (0.3, {'arm_right': (-204, 0, 20), 'chest': (-12, -26, 0)}), (0.4, {**body((8, 0, 0), s=1.05), 'leg_left': (-8, 0, 0), 'leg_right': (-8, 0, 0), 'chest': (8, 16, 0), 'head': (-10, -14, 0), 'arm_right': (-104, 0, 8), 'arm_left': (10, 0, -20)}), (0.52, {'chest': (14, 24, 0), 'head': (-18, -20, 0), 'arm_right': (-40, 0, -6), 'arm_left': (30, 0, -24)}), (0.72, {**body(), 'leg_left': ZERO, 'leg_right': ZERO, 'head': (-18, -8, 0), 'chest': (2, 8, 0)}), (0.9, {**body(), 'chest': ZERO, 'head': ZERO, **arms(0, 0)})])
    walk = lambda k, up: {'body': {'r': (0, 0, 5 * k), 'p': (0, up, 0)}, 'leg_left': (-20 * k, 0, 0), 'leg_right': (20 * k, 0, 0), 'arm_left': (-88 + 5 * k, 0, 6), 'arm_right': (-88 - 5 * k, 0, -6), 'head': (18, 0, 15 - 4 * k), 'chest': (0, 4 * k, -4 * k)}
    g.move('SLEEPWALK', 1.6, [(0, walk(1, 0)), (0.4, walk(0, 0.8)), (0.8, walk(-1, 0)), (1.2, walk(0, 0.8)), (1.6, walk(1, 0))], loop=True)
    # Pat, pat, pat, and round it.
    dab = lambda l, r, h: {**DOWN, 'chest': (24, 0, 0), 'arm_left': (-58 - 26 * l, 10, 6), 'arm_right': (-58 - 26 * r, -10, -6), 'head': h}
    g.move('KNEAD', 1.6, [(0, dab(1, 0, (2, 0, 4))), (0.2, dab(0, 1, (4, 0, -4))), (0.4, dab(1, 0, (2, 0, 4))), (0.6, dab(0, 1, (4, 0, -4))), (0.8, dab(0.9, 0.9, (-4, 0, 0))), (0.95, dab(0, 0, (6, 0, 0))), (1.15, dab(0.2, 0.2, (4, 12, 8))), (1.35, dab(0.2, 0.2, (4, -12, -8))), (1.6, dab(1, 0, (2, 0, 4)))], loop=True)
    warm = lambda k: {**DOWN, 'chest': (8, 0, 0), 'arm_left': (-78 + 5 * k, 8 * k, -4), 'arm_right': (-78 - 5 * k, -8 * k, 4)}
    g.move('WARM', 4, [(0, {**warm(0), 'head': (0, 0, 0)}), (0.8, {**warm(0), 'head': (4, 0, 5)}), (1.2, warm(1)), (1.4, warm(-1)), (1.6, warm(1)), (1.8, {**warm(0), 'head': (4, 0, 5)}), (2.6, {**warm(0), 'head': (-6, 24, 0), 'chest': (6, 4, 0)}), (3.2, {**warm(0), 'head': (-6, 24, 0), 'chest': (6, 4, 0)}), (4, {**warm(0), 'head': (0, 0, 0)})], loop=True)

    # ---- The jobs she gives herself ----
    # First draft by Opus, needs Astra review.
    low = lambda x=0, up=0: {'arm_left': {'r': (-62 + x, 0, -8), 'p': (1.5, up, -0.6)}, 'arm_right': {'r': (-62 + x, 0, 8), 'p': (-1.5, up, -0.6)}}
    slop = lambda a, b: {'bucket_full': (a, 0, b), 'bucket_water': {'r': (-1.7 * a, 0, -1.7 * b), 'p': (0, 0.05 * abs(a + b), 0)}, 'hoop_home': (0.4 * a, 0, 0.6 * b), 'boat_home': (0.4 * a, 0, 0.4 * b)}
    # Held, laid over any other movement: whatever she has before her in both mittens. The water slops one way and then the other.
    g.move('LUG', 1, [(0, {**low(), **slop(4, 0)}), (0.25, {**low(3), **slop(-5, 6)}), (0.5, {**low(), **slop(4, 1)}), (0.75, {**low(3), **slop(-5, -7)}), (1, {**low(), **slop(4, 0)})], loop=True)
    # It runs from 0.45 to 0.85, then a shake for the last of it.
    g.move('POUR', 1.4, [(0, {**low(), 'bucket_full': ZERO, 'bucket_water': {'r': ZERO, 's': (1, 1, 1)}, 'chest': ZERO, 'head': ZERO}), (0.2, {**low(6, -0.4), 'bucket_full': (-10, 0, 0), 'chest': (-6, 0, 0), 'head': (4, 0, 0)}), (0.45, {**low(-22, 1.2), 'bucket_full': (74, 0, 0), 'bucket_water': {'r': (-34, 0, 0), 's': (1, 1, 1)}, 'chest': (12, 0, 0), 'head': (8, 0, 0)}), (0.85, {**low(-28, 1.6), 'bucket_full': (112, 0, 0), 'bucket_water': {'r': (-10, 0, 0), 's': (0, 0, 0)}, 'chest': (16, 0, 0), 'head': (10, 0, 5)}),
                         (0.95, {'bucket_full': (128, 0, 0)}), (1.03, {'bucket_full': (108, 0, 0)}), (1.11, {**low(-28, 1.6), 'bucket_full': (126, 0, 0), 'chest': (16, 0, 0), 'head': (10, 0, 5)}), (1.4, {**low(), 'bucket_full': ZERO, 'bucket_water': {'r': ZERO, 's': (0, 0, 0)}, 'chest': ZERO, 'head': ZERO})], ends=True)
    # Nothing in it. Up to her face, round, over, and a look at whoever's there.
    dry = {'bucket_water': {'s': (0, 0, 0)}}
    g.move('PEER', 2.4, [(0, {**low(), **dry, 'bucket_full': ZERO, 'head': ZERO, 'chest': ZERO}), (0.3, {**low(-14, 1), 'bucket_full': (-34, 0, 0), 'head': (24, 0, 0), 'chest': (10, 0, 0)}), (0.7, {**low(-14, 1), 'bucket_full': (-38, 0, 10), 'head': (28, 0, 12), 'chest': (10, 0, 0)}), (1.0, {**low(-18, 1.2), 'bucket_full': (60, 0, 0), 'head': (10, 0, 0), 'chest': (2, 0, 0)}), (1.15, {**low(-24, 1.4), 'bucket_full': (150, 0, 0)}), (1.27, {**low(-16, 1.2), 'bucket_full': (138, 0, 0)}), (1.39, {**low(-25, 1.4), 'bucket_full': (152, 0, 0)}), (1.5, {**low(-18, 1.2), 'bucket_full': (142, 0, 0), 'head': (16, 0, 0)}),
                         (1.8, {**low(), 'bucket_full': (0, 0, 0), 'head': (-10, 0, 14), 'chest': (-4, 0, 0)}), (2.1, {**low(), 'bucket_full': (0, 0, 0), 'head': (-12, 0, 16), 'chest': (-4, 0, 0)}), (2.4, {**low(), **dry, 'bucket_full': ZERO, 'head': ZERO, 'chest': ZERO})], ends=True)
    # Bonk, at 0.2, on the side of it she's facing.
    g.move('STRIKE', 0.6, [(0.1, {**bow(-4, -8, -4), 'arm_right': (-150, 0, 16), 'arm_left': (14, 0, -20), **body(s=1.05)}), (0.2, {**bow(16, 14, -8), 'arm_right': (-86, 0, -4), 'arm_left': (30, 0, -26), **body(p=(0, 0, -2.4), s=0.94)}), (0.3, {**bow(5, 2, -10), 'arm_right': (-104, 0, 8), **body(p=(0, 0, -1.2), s=1.03)}), (0.42, {**bow(0, 0, 6), 'arm_right': (-40, 0, 10), 'arm_left': (6, 0, -12), **body()}), (0.6, {**bow(0), **arms(0, 0), **body()})])
    # Both feet down at 0.3, and then what did that do? She's still looking at the end of it.
    def stamp(k):
        see = {'head': (-6, 58 * k, 5 * k), 'chest': (0, 12 * k, 0)}
        return [(0.1, {**body(s=0.76), **arms(34, 20), 'head': (12, 0, 0)}), (0.21, {**body(p=(0, 4.4, 0), s=1.16), **arms(-16, 96), 'head': (6, 0, 0), 'leg_left': (-34, 0, 0), 'leg_right': (-34, 0, 0)}), (0.3, {**body(s=0.64), **arms(-8, 46), 'head': (22, 0, 0), 'chest': (6, 0, 0), 'leg_left': (0, 0, -10), 'leg_right': (0, 0, 10)}), (0.42, {**body(s=1.08), **arms(-6, 24), 'head': (4, 0, 0), 'chest': ZERO, 'leg_left': ZERO, 'leg_right': ZERO}), (0.5, {**body(s=0.98)}), (0.58, {**body(), **arms(0, 8), 'head': (10, 0, 0)}), (0.72, {'head': (-4, 64 * k, 0), 'chest': (0, 14 * k, 0)}), (0.8, see), (1.4, {**see, **arms(0, 8)})]
    g.move('STAMP_LEFT', 1.4, stamp(-1), ends=True)
    g.move('STAMP_RIGHT', 1.4, stamp(1), ends=True)
    # From RAISE and back to it. Up and held till 1.1, then rung at 1.3, 1.55, 1.8 and 2.05, with all of her.
    held = {'arm_right': {'r': (-8, 0, 114), 'p': (-2.2, 2, 0)}, 'bell': ZERO, 'body': {'r': ZERO, 'p': ZERO, 's': (1, 1, 1)}, 'chest': ZERO, 'head': ZERO, 'arm_left': ZERO, 'leg_left': ZERO, 'leg_right': ZERO}
    high = {'arm_right': {'r': (-6, 0, 146), 'p': (-4.2, 3.4, 0)}, 'bell': (0, 0, -32), 'arm_left': (-10, 0, -34), 'head': (-16, 0, -6), 'chest': (-5, 0, 0), 'body': {'r': ZERO, 'p': (0, 0.4, 0), 's': size(1.07)}}
    swing = lambda k: {'arm_right': {'r': (-6, 0, 142 + 3 * k), 'p': (-4.4, 3.3, 0)}, 'bell': (0, 0, -28 + 16 * k), 'arm_left': (-10, 0, -48 + 24 * k), 'chest': (0, 0, 9 * k), 'head': (-6, 0, -7 * k), 'body': {'r': (0, 0, 9 * k), 'p': (0, 0.6, 0), 's': size(0.97)}, 'leg_left': (0, 0, -9 * k), 'leg_right': (0, 0, -9 * k)}
    g.move('RING', 2.5, [(0, held), (0.12, {'body': {'r': ZERO, 'p': ZERO, 's': size(0.88)}, 'head': (6, 0, 0)}), (0.34, high), (1.1, high), (1.18, swing(0.5))] + [(1.3 + 0.25 * i, swing((-1) ** (i + 1))) for i in range(4)] + [(2.25, swing(0)), (2.5, held)], ends=True)
    # The same wave with her other mitten, for when this one's full.
    g.move('WAVE_LEFT', 1.2, [(0.2, {'arm_left': (-14, 0, -112), 'head': (-4, 0, -9), 'chest': (0, 0, -4), 'body': {'s': size(1.03)}})] + [(0.2 + 0.16 * i, {'arm_left': (-14, 0, -112 - 20 * (-1) ** i)}) for i in range(1, 5)] + [(0.95, {'arm_left': (-14, 0, -108), 'head': (-4, 0, -9), 'chest': (0, 0, -4), 'body': {'s': size(1.03)}}), (1.2, {'arm_left': ZERO, 'head': ZERO, 'chest': ZERO, 'body': {'s': size(1)}})])
    # Pat, pat, pat, pat on the top of it, then smoothed down both sides, and a look.
    heap = lambda l, r, h, out=0: {**bow(22, 14), 'head': h, 'arm_left': (-62 - 30 * l, 0, 12 - out), 'arm_right': (-62 - 30 * r, 0, -12 + out)}
    g.move('PAT_SAND', 1.8, [(0, heap(1, 0, (-14, 0, 3)))] + [(0.18 * i, heap((i + 1) % 2, i % 2, (-14, 0, 3 * (-1) ** i))) for i in range(1, 5)] + [(0.95, heap(0.9, 0.9, (-18, 0, 0))), (1.05, heap(-0.1, -0.1, (-8, 0, 0))), (1.3, heap(-0.7, -0.7, (-10, 0, 12), 26)), (1.55, heap(0.3, 0.3, (-14, 0, -10), 10)), (1.8, heap(1, 0, (-14, 0, 3)))], loop=True)
    # Onto a castle, flat out: off the ground at 0, and down on her front at 0.6 with her middle where her feet would have been.
    star = lambda k=0: {**arms(0, 104 + k), 'leg_left': (6, 0, -34 - k), 'leg_right': (6, 0, 34 + k)}
    down = {**body((88, 0, 0), (0, 3.4, 8)), 'head': (-14, 0, 0), 'chest': ZERO, **star()}
    g.move('FLOP', 0.6, [(0, {**body(s=0.84), **arms(30, 16), 'head': (4, 0, 0), 'chest': (6, 0, 0), 'leg_left': ZERO, 'leg_right': ZERO}), (0.1, {**body((14, 0, 0), (0, 1, 1), 1.14), **arms(-120, 30), 'head': (-14, 0, 0), 'chest': (-4, 0, 0), 'leg_left': (12, 0, 0), 'leg_right': (12, 0, 0)}), (0.28, {**body((52, 0, 0), (0, 3, 5), 1.04), **star(14), 'head': (-30, 0, 0), 'chest': (-10, 0, 0)}), (0.46, {**body((80, 0, 0), (0, 3.6, 7.4)), **star(4), 'head': (-34, 0, 0), 'chest': (-8, 0, 0)}),
                         (0.55, {**down, 'head': (-20, 0, 0)}), (0.6, {**down, 'head': (0, 0, 0), 'body': {'r': (88, 0, 0), 'p': (0, 2.6, 8), 's': (1.12, 1.04, 0.74)}})], ends=True)
    # And from there: a bounce, a look up, a kick of both feet, and onto them.
    kicks = lambda a, b: {'leg_left': (a, 0, -16), 'leg_right': (b, 0, 16)}
    g.move('FLOPPED', 1.4, [(0.1, {**down, 'body': {'r': (86, 0, 0), 'p': (0, 4.8, 8), 's': (0.98, 1, 1.06)}, 'head': (-10, 0, 0)}), (0.2, {**down, 'body': {'r': (88, 0, 0), 'p': (0, 3.2, 8), 's': (1.03, 1, 0.94)}}), (0.36, {**down, 'head': (-52, 0, 0), 'chest': (-8, 0, 0), **arms(-20, 70)}), (0.48, {**kicks(50, 0), 'head': (-52, 0, 8)}), (0.6, {**kicks(0, 50), 'head': (-52, 0, -8)}), (0.72, {**kicks(50, 0), 'head': (-52, 0, 8)}), (0.84, {**down, **kicks(0, 20), 'head': (-46, 0, 0), 'chest': (-8, 0, 0), **arms(-70, 30)}),
                             (1.02, {**body((44, 0, 0), (0, 2.4, 4)), 'leg_left': (-44, 0, 0), 'leg_right': (-44, 0, 0), 'chest': (10, 0, 0), 'head': (-20, 0, 0), **arms(-60, 20)}), (1.16, {**body(s=0.82), 'leg_left': ZERO, 'leg_right': ZERO, 'chest': (6, 0, 0), 'head': (4, 0, 0), **arms(-10, 24)}), (1.28, {**body(s=1.04)}), (1.4, {**body(), 'chest': ZERO, 'head': ZERO, **arms(0, 0)})], begins='FLOP')
    g.settle(leave=('block', 'seat', *MARKS, *(n for n in g.parts if n.startswith(('smock_', 'trim_')))), but=('BOXED', 'WAKE', 'ASLEEP', 'LUG'))


MADE = [make()]
