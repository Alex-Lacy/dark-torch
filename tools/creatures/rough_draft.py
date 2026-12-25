"""The Rough Draft: a golem still being written, clay over lath and paper. What its brow says is what its body is, so there are four of them."""
from sculpt import *

CLAY = hexes('2f231d 45332a 5d463a 77594a 91705d aa8872 c1a28a')
LATH = hexes('3a2a1a 5a4329 7c5f3c 9d7d53')
PAPER = hexes('8a7f68 b3a78a d0c5a6 e4dbc0')
INK = hexes('0c0b10 1a1820 2b2833')
TILE = hexes('6f6350 a39576 cbbd99 e8ddbd')
FIRE = [(96, 26, 8), (196, 72, 14), (246, 150, 36), (255, 222, 120)]
HOLE = Noise(4)

wet = clay(CLAY, rough=1.2)
burnt = ember(clay(hexes('120d0b 1f1613 30221b 46322a 5d463a'), base=2.2), FIRE, much=0.42, size=5)


def draft(over):
    """Where the clay hasn't been laid yet you see the laths, and where the laths have gone, the paper with writing on it."""
    def at(p):
        n = HOLE(p.X + 7, p.Y * 0.8, p.Z, 7)
        if n < 0.2: return over(p)
        if n < 0.27: return CLAY[1]
        row = int(p.Y) % 4
        if n < 0.42 or p.face in ('top', 'bottom'): return LATH[0] if row == 3 else pick(LATH, 1.6 + 0.9 * p.noise(p.X, p.Y * 3, p.Z, 3) + p.light * 0.4)
        if row in (1,) and (int(p.X * 1.0) * 7 + int(p.Y) * 5 + p.x) % 5: return INK[2]
        return pick(PAPER, 2 + p.light * 0.6 + 0.6 * p.noise(p.X, p.Y, p.Z, 5))
    return at


# The letters, drawn as type. They're for someone who reads Hebrew to pass before they're seen.
GLYPHS = {
    'aleph': ['#....#', '##...#', '.##.#.', '#.##..', '#..##.', '#...##'],
    'bet': ['#####.', '....#.', '....#.', '....#.', '....#.', '######'],
    'shin': ['#..#.#', '#..#.#', '#.##.#', '##...#', '#...#.', '####..'],
    'chet': ['######', '.#...#', '.#...#', '.#...#', '.#...#', '.#...#'],
    'mem': ['#.###.', '.##..#', '.#...#', '#....#', '#....#', '#..###'],
    'nun': ['..##..', '...#..', '...#..', '...#..', '...#..', '...#..'],
    'tav': ['#####.', '.#...#', '.#...#', '.#...#', '.#...#', '##...#'],
}
SLOT = {'aleph': 0, 'bet': 1, 'shin': 1, 'chet': 1, 'mem': 1, 'nun': 2, 'tav': 2}


def make(name, file, seed, torso, head, legs, arms, over, hunch=0, lean=0):
    """torso: (w, h, d). head: how far its middle is off, and how deep it sits in the shoulders. legs and arms: (left, right) as (length, thickness)."""
    s = Sculpt(name, f'hod/{file}', seed=seed, note='A golem still being written.')
    m = draft(over)
    w, h, d = torso
    high = max(legs[0][0], legs[1][0])
    s.part('body', None, (0, 24, 0))
    s.part('hips', 'body', (0, -high, 0), (-w * 0.4, -5, -d * 0.4, w * 0.8, 7, d * 0.8, m), rot=(0, 0, lean))
    s.part('torso', 'hips', (0, -4, 0), (-w / 2, -h, -d / 2, w, h * 0.62, d, m), (-w * 0.42, -h * 0.4, -d * 0.45, w * 0.84, h * 0.42, d * 0.9, m), (-w * 0.3, -h * 0.8, -d / 2 - 1.5, w * 0.36, h * 0.36, 2, over), rot=(hunch, 0, 0))
    # Pegs of the frame where the clay stops.
    s.part('lath', 'torso', (0, -h, 0), (-w * 0.34, -3, -1, 2, 6, 2, wood(LATH)), (w * 0.2, -5, 1, 2, 8, 2, wood(LATH)), rot=(0, 0, 4))
    s.part('head', 'torso', (head[0], -h + head[1], -d * 0.12), (-7, -13, -7, 14, 13, 13, m), (-8, -6, -8, 16, 6, 5, over), rot=(-hunch, 0, -lean))
    # A rack across the brow. The first place is on the reader's right.
    s.part('rack', 'head', (0, -11.5, -7.5), (-10.5, 3.8, -2, 21, 1, 2, wood(LATH, along='x')), (-10.5, -4.8, -1.5, 21, 1, 1.5, wood(LATH, along='x')), (-10, -4, -0.2, 20, 8, 0.5, wood(LATH, along='x', base=0.6)), (-3.75, -4, -1.5, 0.5, 8, 1, wood(LATH)), (2.75, -4, -1.5, 0.5, 8, 1, wood(LATH)))
    for g, slot in SLOT.items():
        # Only the aleph is out at first. The game brings the others forward from where they're put away.
        s.part(f'tile_{g}', 'rack', (6.5 - 6.5 * slot, 0, 0 if g == 'aleph' else 4), (-3, -4, -1.2, 6, 8, 1, stone(TILE, rough=0.4)))
        s.paint(f'tile_{g}', 0, 'front', 0, 1, GLYPHS[g], {'#': INK[0]})
    s.paint('head', 1, 'front', 2, 1, ['.oo......oo.', 'o##o....o##o', '.oo......oo.', '............', '...######...'], {'o': CLAY[0], '#': (10, 8, 8)})
    for (side, k), (ll, lt), (al, at) in zip((('left', 1), ('right', -1)), legs, arms):
        s.part(f'leg_{side}', 'body', (k * w * 0.24, -ll, 0), (-lt / 2, -1, -lt / 2, lt, ll * 0.52 + 1, lt, m))
        s.part(f'shin_{side}', f'leg_{side}', (0, ll * 0.5, 0), (-lt / 2 + 0.5, 0, -lt / 2 + 0.5, lt - 1, ll * 0.5, lt - 1, m), (-lt / 2 - 0.5, ll * 0.5 - 3, -lt / 2 - 2.5, lt + 1, 3, lt + 3, over))
        s.part(f'arm_{side}', 'torso', (k * (w / 2 + at * 0.35), -h + at * 0.5, 0), (-at / 2, -at / 2, -at / 2, at, al * 0.5 + at / 2, at, m), (-at / 2 - 1, -at / 2 - 1, -at / 2 - 1, at + 2, at, at + 2, over), rot=(-hunch, 0, -4 * k))
        s.part(f'fore_{side}', f'arm_{side}', (0, al * 0.5, 0), (-at / 2 + 0.5, 0, -at / 2 + 0.5, at - 1, al * 0.42, at - 1, m), (-at / 2 - 0.5, al * 0.42 - 2, -at / 2 - 0.5, at + 1, 5, at + 1, over), (-at / 2, al * 0.42 + 3, -at / 2, 2, 4, 2, over), (at / 2 - 2, al * 0.42 + 3, -at / 2, 2, 4, 2, over), (-1, al * 0.42 + 3, -at / 2 - 0.5, 2, 5, 2, over))
    # What it holds up when it rewrites itself.
    s.part('held', 'fore_right', (0, arms[1][0] * 0.42 + 9, 0), (-3.5, -3.8, -0.8, 7, 7.5, 1.6, stone(TILE, rough=0.4)))
    return s


def step(a, b=0):
    return {'leg_left': (a, 0, 0), 'leg_right': (-a, 0, 0), 'shin_left': (max(0, -a) * 1.2 + b, 0, 0), 'shin_right': (max(0, a) * 1.2 + b, 0, 0)}


def common(s, reach, legs_up=1):
    """What every draft of it does: rewrites itself, stands over its word, holds out a hand for the tile, and is finished."""
    away = {'held': {'s': (0.01, 0.01, 0.01)}}
    s.move('REVISE', 2.6, [(0, away), (0.4, {'arm_right': (-60, 0, 0), 'fore_right': (-40, 0, 0), 'head': (18, -12, 0)}), (0.55, {'held': {'s': (1, 1, 1)}}), (1.1, {'arm_right': (-168, 0, -8), 'fore_right': (-8, 0, 0), 'head': (-34, -6, 0), 'torso': (-7, 0, 0), 'arm_left': (-20, 0, -16)}), (1.6, {'arm_right': (-172, 0, -4), 'head': (-38, 2, 3), 'torso': (-9, 0, 0)}), (2.0, {'arm_right': (-170, 0, -8), 'fore_right': (-14, 0, 0), 'head': (-34, -4, 0)}),
                           (2.12, {'arm_right': (-116, 0, 18), 'fore_right': (-92, 0, 0), 'head': (8, 0, 0), 'torso': (6, 0, 0), 'held': {'s': (1, 1, 1)}}), (2.2, away), (2.35, {'head': (-6, 0, 0), 'torso': (-3, 0, 0)}), (2.6, away)])
    s.move('SHOVE', 1.3, [(0, away), (0.35, {'torso': (-10, 0, 0), 'arm_left': (-50, 0, 0), 'fore_left': (-85, 0, 0), 'arm_right': (-50, 0, 0), 'fore_right': (-85, 0, 0), 'hips': {'p': (0, 0, 4)}}), (0.66, {'torso': (-14, 0, 0), 'arm_left': (-42, 0, 0), 'fore_left': (-100, 0, 0), 'arm_right': (-42, 0, 0), 'fore_right': (-100, 0, 0), 'hips': {'p': (0, 0, 5)}}),
                          (0.75, {'torso': (20, 0, 0), 'arm_left': (-104, 0, 0), 'fore_left': (-6, 0, 0), 'arm_right': (-104, 0, 0), 'fore_right': (-6, 0, 0), 'hips': {'p': (0, -1, -6)}, 'head': (-12, 0, 0)}), (0.95, {'torso': (16, 0, 0), 'arm_left': (-92, 0, 0), 'arm_right': (-92, 0, 0), 'hips': {'p': (0, 0, -4)}})])
    s.move('REACH', 2.0, [(0, away), (0.4, {'torso': (6, 14, 0), 'arm_right': (-46, 0, 0), 'fore_right': (-24, 0, 0), 'head': (6, 0, 0)}), (0.95, {'torso': (15, 24, 0), 'arm_right': (-84, 0, 0), 'fore_right': (-10, 0, 0), 'arm_left': (22, 0, -8), 'head': (2, -14, 8), 'hips': {'p': (0, -1, -3)}}), (1.05, {'torso': (24, 32, 0), 'arm_right': (-106, 0, 0), 'fore_right': (0, 0, 0), 'hips': {'p': (0, -2, -7)}}),
                          (1.3, {'torso': (20, 26, 0), 'arm_right': (-98, 0, 0), 'fore_right': (-30, 0, 0)}), (1.6, {'torso': (8, 0, 0), 'arm_right': (-48, 0, 26), 'fore_right': (-104, 0, 0), 'head': (22, 0, 0), 'hips': {'p': (0, 0, 0)}})])
    # A tile where there was a hole in its chest.
    s.move('PRESSED', 3, [(0, {**away, 'torso': (8, 0, 0), 'arm_right': (-48, 0, 26), 'fore_right': (-104, 0, 0), 'arm_left': (-46, 0, -26), 'fore_left': (-104, 0, 0), 'head': (24, 0, 0)}), (0.8, {'torso': (10, 4, 2), 'head': (26, 0, 6)}), (1.6, {'torso': (9, -4, -2), 'head': (26, 0, -6)}), (2.4, {'torso': (10, 3, 1), 'head': (24, 0, 4)}),
                          (3, {**away, 'torso': (8, 0, 0), 'arm_right': (-48, 0, 26), 'fore_right': (-104, 0, 0), 'arm_left': (-46, 0, -26), 'fore_left': (-104, 0, 0), 'head': (24, 0, 0)})], loop=True)
    s.move('CRACK', 1.5, [(0, away), (0.12, {'torso': (-22, 0, 6), 'head': (-24, 0, 0), 'arm_left': (30, 0, -40), 'arm_right': (30, 0, 40)}), (0.4, {'torso': (24, 0, -4), 'head': (20, 0, 0), 'arm_left': (-40, 0, 20), 'arm_right': (-40, 0, -20), 'fore_left': (-90, 0, 0), 'fore_right': (-90, 0, 0)}), (0.9, {'torso': (28, 0, 4), 'head': (30, 0, 0)}), (1.2, {'torso': (16, 0, 0)})])
    far = 96 if s.name.endswith('Crooked') else 54
    # It lays its brow down, and dries that way.
    s.move('DEATH', 3, [(0, away), (0.5, {'torso': (8, 0, 6), 'head': (10, 0, 0), 'arm_left': (4, 0, 0), 'arm_right': (4, 0, 0)}), (1.1, {'body': {'p': (0, 0, 0)}, 'leg_left': (-70, 0, 0), 'leg_right': (-70, 0, 0), 'shin_left': (130, 0, 0), 'shin_right': (130, 0, 0), 'hips': {'r': (0, 0, 0), 'p': (0, -reach * 0.55, 0)}, 'torso': (4, 0, 0), 'arm_left': (-10, 0, -10), 'arm_right': (-10, 0, 10)}),
                        (1.7, {'torso': (30, 0, 0), 'head': (-8, 0, 0)}), (2.3, {'torso': (52, 0, 0), 'head': (26, 0, 0), 'arm_left': (-52, 0, -14), 'arm_right': (-far, 0, 14), 'fore_left': (-10, 0, 0), 'fore_right': (-10, 0, 0)}), (3, {**away, 'torso': (54, 0, 0), 'head': (30, 0, 0), 'body': {'p': (0, 0, 0)}, 'leg_left': (-70, 0, 0), 'leg_right': (-70, 0, 0), 'shin_left': (130, 0, 0), 'shin_right': (130, 0, 0), 'hips': {'r': (0, 0, 0), 'p': (0, -reach * 0.55, 0)}, 'arm_left': (-54, 0, -14), 'arm_right': (-far, 0, 14), 'fore_left': (-10, 0, 0), 'fore_right': (-10, 0, 0)})], ends=True)
    for *_, tracks in (m for m in s.moves if m[0] != 'REVISE'): tracks[('held', 's')] = [(0.0, 0.01, 0.01, 0.01)]
    s.settle(stick=('MOVE', 'DEATH'), leave=() if s.name[-4:] != 'oked' else ('arm_right',))
    return s


AWAY = {'held': {'s': (0.01, 0.01, 0.01)}}
# ---- Crooked: whatever it says that isn't a word it knows ----
c = make('RoughDraftCrooked', 'rough_draft_crooked', 31, (20, 25, 13), (-4, 2), ((21, 8), (17, 9)), ((21, 6), (41, 9)), wet, hunch=12, lean=-9)
c.move('IDLE', 4, [(0, AWAY), (1, {'torso': (2, 0, 2), 'arm_right': (0, 0, 4), 'head': (0, 0, -6)}), (2, {'torso': (0, 0, -2), 'head': (4, 14, 0)}), (3, {'torso': (3, 0, -1), 'arm_right': (0, 0, -2), 'head': (0, -10, 5)}), (4, AWAY)], loop=True)
c.move('MOVE', 1.5, [(0, {**AWAY, **step(24), 'hips': (0, 0, -7), 'arm_right': (-20, 0, 0), 'arm_left': (20, 0, 0)}), (0.4, {**step(0, 8), 'hips': (0, 0, 2)}), (0.75, {**step(-22), 'hips': (0, 0, 10), 'arm_right': (24, 0, 0), 'arm_left': (-20, 0, 0), 'head': (0, 0, -8)}), (1.15, {**step(0, 8), 'hips': (0, 0, 3)}), (1.5, {**AWAY, **step(24), 'hips': (0, 0, -7), 'arm_right': (-20, 0, 0), 'arm_left': (20, 0, 0)})], loop=True)
c.move('LONG_ARM', 1.9, [(0, AWAY), (0.4, {'hips': (0, -40, -10), 'torso': (0, -26, -8), 'arm_right': (30, 0, 54), 'fore_right': (-10, 0, 0), 'head': (0, 40, 0)}), (0.85, {'hips': (0, -52, -12), 'torso': (0, -34, -8), 'arm_right': (34, 0, 70), 'fore_right': (-22, 0, 0), 'head': (0, 56, 0)}), (0.96, {'hips': (0, 4, 4), 'torso': (14, 6, 0), 'arm_right': (-50, 0, 72), 'fore_right': (0, 0, 0), 'head': (0, 0, 0)}),
                         (1.06, {'hips': (0, 50, 8), 'torso': (16, 34, 4), 'arm_right': (-66, 0, 26), 'fore_right': (-20, 0, 0), 'head': (0, -30, 0)}), (1.3, {'hips': (0, 62, 10), 'torso': (14, 42, 6), 'arm_right': (-52, 0, 0), 'fore_right': (-34, 0, 0)}), (1.6, {'hips': (0, 24, 4), 'torso': (6, 14, 0)})])
# A knee gives, it goes over the way it swung, and it has to climb back up its own arm.
c.move('LURCH', 5, [(0, AWAY), (0.4, {'shin_left': (50, 0, 0), 'leg_left': (-26, 0, 0), 'hips': (6, 0, 14), 'arm_right': (-30, 0, 30), 'torso': (8, 0, 0)}), (0.85, {'shin_left': (70, 0, 0), 'leg_left': (-34, 0, 0), 'hips': (16, 0, 20), 'arm_right': (-120, 0, 40), 'arm_left': (-60, 0, -40), 'torso': (10, 0, 4), 'head': (-20, 0, 0)}), (1.18, {'body': {'r': (88, 0, 0), 'p': (0, 6, -14)}, 'hips': (0, 0, 4), 'leg_left': (6, 0, 0), 'shin_left': (4, 0, 0), 'arm_right': (-165, 0, 16), 'arm_left': (-140, 0, -30), 'torso': (0, 0, 0), 'head': (-10, 0, 0)}),
                      (1.3, {'body': {'r': (82, 0, 0), 'p': (0, 9, -14)}}), (1.42, {'body': {'r': (89, 0, 0), 'p': (0, 6, -14)}}), (2.4, {'head': (-30, 14, 0), 'torso': (-6, 0, 0)}), (3.6, {'body': {'r': (86, 0, 0), 'p': (0, 6, -14)}, 'arm_right': (-150, 0, 30), 'torso': (-16, 0, 0)}), (4.2, {'body': {'r': (40, 0, 0), 'p': (0, 2, -8)}, 'arm_right': (-80, 0, 10), 'leg_left': (-60, 0, 0), 'shin_left': (50, 0, 0)}), (4.7, {'body': (6, 0, 0), 'arm_right': (-10, 0, 0), 'head': (0, 0, 0)})])
common(c, 21)

# ---- Stone: square, and no neck ----
q = make('RoughDraftStone', 'rough_draft_stone', 32, (34, 34, 25), (0, 3), ((17, 13), (17, 13)), ((30, 12), (30, 12)), stone(hexes('231f1d 342e2a 48403a 5e544c 756a60 8d8176 a59a8d'), rough=1.1, cracks=0.4))
q.move('IDLE', 5, [(0, AWAY), (2.5, {'torso': (1.5, 0, 0), 'arm_left': (0, 0, -2), 'arm_right': (0, 0, 2), 'head': (3, 0, 0)}), (5, AWAY)], loop=True)
# Corner by corner, as you'd walk a cupboard across a room.
q.move('MOVE', 2, [(0, {**AWAY, 'body': (0, 14, 0)}), (0.25, {'body': (0, 10, 8)}), (0.7, {'body': (0, -12, 9)}), (1, {'body': (0, -14, 0)}), (1.25, {'body': (0, -10, -8)}), (1.7, {'body': (0, 12, -9)}), (2, {**AWAY, 'body': (0, 14, 0)})], loop=True)
q.move('SLAB', 4.6, [(0, AWAY), (0.5, {'body': (-10, 0, 0), 'arm_left': (-14, 0, 0), 'arm_right': (-14, 0, 0)}), (0.95, {'body': (-14, 0, 0), 'arm_left': (-168, 0, 6), 'arm_right': (-168, 0, -6)}), (1.2, {'body': (4, 0, 0)}), (1.4, {'body': (88, 0, 0), 'arm_left': (-176, 0, 4), 'arm_right': (-176, 0, -4)}), (1.5, {'body': (84, 0, 0)}), (1.58, {'body': (88, 0, 0)}), (3.0, {'body': (88, 0, 0)}), (3.4, {'body': (70, 0, 0), 'arm_left': (-110, 0, 4), 'arm_right': (-110, 0, -4)}), (4.1, {'body': (22, 0, 0), 'arm_left': (-40, 0, 0), 'arm_right': (-40, 0, 0)}), (4.4, {'body': (-4, 0, 0)})])
q.move('CORNER', 2, [(0, AWAY), (0.5, {'body': (-6, 0, 20), 'arm_left': (0, 0, -30), 'arm_right': (0, 0, 10)}), (0.92, {'body': (-8, 0, 27), 'arm_left': (0, 0, -40)}), (1.02, {'body': (2, 0, -3), 'arm_left': (0, 0, -8)}), (1.12, {'body': (0, 0, 2)}), (1.25, {'body': (0, 0, 0)})])
common(q, 17)

# ---- Fire: up on its toes, its arms trailing ----
f = make('RoughDraftFire', 'rough_draft_fire', 33, (17, 26, 11), (0, 0), ((25, 6), (25, 6)), ((30, 5), (30, 5)), burnt, hunch=22)
f.move('IDLE', 1.6, [(0, {**AWAY, 'arm_left': (44, 0, -8), 'arm_right': (44, 0, 8), 'body': {'p': (0, 1, 0)}}), (0.4, {'torso': (4, 0, 3), 'body': {'p': (0, 3, 0)}, 'head': (0, 8, 4)}), (0.8, {'torso': (-2, 0, -3), 'arm_left': (54, 0, -14), 'arm_right': (50, 0, 14), 'body': {'p': (0, 1, 0)}}), (1.2, {'torso': (5, 0, -1), 'body': {'p': (0, 3, 0)}, 'head': (0, -8, -4)}), (1.6, {**AWAY, 'arm_left': (44, 0, -8), 'arm_right': (44, 0, 8), 'body': {'p': (0, 1, 0)}})], loop=True)
f.move('MOVE', 0.7, [(0, {**AWAY, **step(36), 'arm_left': (62, 0, -12), 'arm_right': (62, 0, 12), 'torso': (10, 0, 0), 'head': (-8, 0, 0)}), (0.18, {**step(0, 20), 'body': {'p': (0, 4, 0)}}), (0.35, {**step(-36), 'arm_left': (70, 0, -18), 'arm_right': (70, 0, 18), 'body': {'p': (0, 0, 0)}}), (0.53, {**step(0, 20), 'body': {'p': (0, 4, 0)}}), (0.7, {**AWAY, **step(36), 'arm_left': (62, 0, -12), 'arm_right': (62, 0, 12), 'torso': (10, 0, 0), 'head': (-8, 0, 0)})], loop=True)
f.move('RUSH', 2, [(0, AWAY), (0.4, {'body': {'r': (-16, 0, 0), 'p': (0, 2, 5)}, 'arm_left': (-30, 0, -30), 'arm_right': (-30, 0, 30), 'head': (-10, 0, 0)}), (0.92, {'body': {'r': (-24, 0, 0), 'p': (0, 4, 8)}, 'arm_left': (-50, 0, -46), 'arm_right': (-50, 0, 46), 'torso': (-10, 0, 0)}), (1.02, {'body': {'r': (34, 0, 0), 'p': (0, 1, -10)}, 'arm_left': (96, 0, -10), 'arm_right': (96, 0, 10), 'torso': (10, 0, 0), 'leg_left': (-34, 0, 0), 'leg_right': (40, 0, 0), 'shin_right': (30, 0, 0), 'head': (-30, 0, 0)}),
                   (1.2, {'body': {'r': (38, 0, 0), 'p': (0, 1, -10)}, 'leg_left': (40, 0, 0), 'shin_left': (30, 0, 0), 'leg_right': (-34, 0, 0), 'shin_right': (0, 0, 0)}), (1.4, {'leg_left': (-34, 0, 0), 'shin_left': (0, 0, 0), 'leg_right': (40, 0, 0), 'shin_right': (30, 0, 0), 'body': {'r': (32, 0, 0), 'p': (0, 1, -8)}}), (1.7, {'body': {'r': (-10, 0, 0), 'p': (0, 1, 0)}, 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0), 'shin_right': (0, 0, 0)})])
f.move('SHED', 1.8, [(0, AWAY), (0.45, {'torso': (18, -30, 0), 'arm_left': (-20, 0, 40), 'arm_right': (-20, 0, -40), 'fore_left': (-60, 0, 0), 'fore_right': (-60, 0, 0), 'head': (16, 0, 0)}), (0.92, {'torso': (24, -42, 0), 'arm_left': (-14, 0, 50), 'arm_right': (-14, 0, -50)}), (1.02, {'torso': (-20, 30, 0), 'arm_left': (-110, 0, -70), 'arm_right': (-110, 0, 70), 'fore_left': (0, 0, 0), 'fore_right': (0, 0, 0), 'head': (-26, 0, 0), 'body': {'p': (0, 5, 0)}}), (1.3, {'torso': (-14, 14, 0), 'arm_left': (-60, 0, -80), 'arm_right': (-60, 0, 80), 'body': {'p': (0, 0, 0)}})])
common(f, 25)

# ---- Brother: upright and even ----
b = make('RoughDraftBrother', 'rough_draft_brother', 34, (22, 26, 13), (0, 0), ((23, 8), (23, 8)), ((36, 7), (36, 7)), clay(CLAY, base=3.8))
b.move('IDLE', 4, [(0, AWAY), (1, {'torso': (1.5, 0, 0)}), (2, {'head': (0, 12, 0), 'torso': (0, 0, 0)}), (3, {'torso': (1.5, 0, 0)}), (4, AWAY)], loop=True)
b.move('MOVE', 1.1, [(0, {**AWAY, **step(28), 'arm_left': (-24, 0, 0), 'arm_right': (24, 0, 0)}), (0.27, step(0, 8)), (0.55, {**step(-28), 'arm_left': (24, 0, 0), 'arm_right': (-24, 0, 0)}), (0.82, step(0, 8)), (1.1, {**AWAY, **step(28), 'arm_left': (-24, 0, 0), 'arm_right': (24, 0, 0)})], loop=True)
b.move('LONG_ARM', 1.8, [(0, AWAY), (0.4, {'torso': (0, -44, 0), 'arm_right': (20, 0, 60), 'arm_left': (-20, 0, -30), 'head': (0, 34, 0)}), (0.86, {'torso': (0, -62, 0), 'arm_right': (26, 0, 82), 'fore_right': (-24, 0, 0), 'head': (0, 50, 0)}), (0.96, {'torso': (6, 4, 0), 'arm_right': (-60, 0, 74), 'fore_right': (0, 0, 0), 'head': (0, 0, 0), 'hips': {'p': (0, -1, -4)}}), (1.06, {'torso': (8, 54, 0), 'arm_right': (-78, 0, 20), 'arm_left': (30, 0, -20), 'head': (0, -34, 0)}), (1.3, {'torso': (6, 64, 0), 'arm_right': (-60, 0, 0), 'fore_right': (-24, 0, 0)}), (1.55, {'torso': (2, 20, 0)})])
# It steps aside, and shows you who's next.
b.move('HAND_OVER', 1.6, [(0, AWAY), (0.35, {'body': {'r': (0, 0, 4), 'p': (0, 0, 0)}, 'leg_left': (0, 0, -20), 'torso': (0, 20, 0)}), (0.7, {'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'leg_left': (0, 0, 0), 'torso': (14, 34, 0), 'arm_left': (-50, 0, -56), 'fore_left': (-14, 0, 0), 'head': (12, 10, 0)}), (1.2, {'torso': (16, 36, 0), 'arm_left': (-56, 0, -64), 'head': (14, 12, 0)})])
common(b, 23)
MADE = [c, q, f, b]
