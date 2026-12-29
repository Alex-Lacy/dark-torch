"""Binah's: the Weeping Mother's stone children."""
from sculpt import *

VOID = hexes('020203 050507 09090c 0e0e13 15151c')
BONE = hexes('4f4b44 6f6a60 918b7e b2ab9b cec7b6 e4dece f4f0e4')

smoke = Noise(3)


# ---- The stone children, each caught in the middle of running from something above ----
marble = stone(BONE, base=3.8, rough=0.7, cracks=0.12)
dress = cloth(BONE, folds=1.3, base=3.8, down=1.2)


def broken(p):
    """Black cracks and nothing else, to lay over the stone."""
    n = abs(smoke(p.X * 1.3 + 9, p.Y, p.Z, 4.5))
    return BONE[0] if n < 0.05 else VOID[2] if n < 0.028 else None


def child(name, file, seed, girl, tall):
    k_ = tall / 24
    s = Sculpt(name, f'binah/{file}', seed=seed, note="One of the Weeping Mother's children.")
    s.part('body', None, (0, 24, 0))
    s.part('plinth', 'body', (0, 0, 0), (-5, -2, -5, 10, 2, 10, stone(BONE, base=3)))
    s.part('torso', 'body', (0, -11, 0), (-3, -7, -2, 6, 8, 4, dress), rot=(10, 0, 0))
    if girl: s.part('dress', 'torso', (0, 0, 0), (-4, 0, -3, 8, 5, 6, dress), (-5, 4, -4, 10, 4, 8, dress), rot=(-4, 0, 0))
    else: s.part('dress', 'torso', (0, 0, 0), (-3.5, 0, -2.5, 7, 4, 5, dress), rot=(-4, 0, 0))
    s.part('head', 'torso', (0, -7, 0), (-3, -6, -3, 6, 6, 6, marble), rot=(-24, 0, 0))
    s.paint('head', 0, 'front', 0, 2, ['.o..o.', '.o..o.', '......', '..oo..'], {'o': BONE[1]})
    if girl: s.part('veil', 'head', (0, -6, 0), (-3.5, -0.5, -3, 7, 2, 7, dress), (-3.5, 1, 1, 7, 10, 3, dress), (-3.5, 1, -2, 1, 7, 4, dress), (2.5, 1, -2, 1, 7, 4, dress))
    else: s.part('veil', 'head', (0, -6, 0), (-3.5, -1, -3.5, 7, 3, 7, stone(BONE, base=3)), (-3.5, 1, 1, 7, 3, 3, stone(BONE, base=3)))
    for side, k in (('left', 1), ('right', -1)):
        s.part(f'arm_{side}', 'torso', (3.6 * k, -6, 0), (-1, -1, -1, 2, 5, 2, marble))
        s.part(f'fore_{side}', f'arm_{side}', (0, 4, 0), (-1, 0, -1, 2, 5, 2, marble))
        s.part(f'leg_{side}', 'body', (1.6 * k, -11, 0), (-1.2, 0, -1.2, 3, 5, 3, marble))
        s.part(f'shin_{side}', f'leg_{side}', (0, 5, 0), (-1, 0, -1, 2, 5, 2, marble), (-1, 4, -2, 2, 1, 3, marble))
    s.part('cracks', 'torso', (0, 0, 0), (-3, -7, -2, 6, 8, 4, broken, {'grow': 0.06}))
    s.part('cracks_head', 'head', (0, 0, 0), (-3, -6, -3, 6, 6, 6, broken, {'grow': 0.06}))
    s.part('shaft', 'torso', (0.5, -5, 0), (-0.5, -22, -0.5, 1, 22, 1, lit(flat((240, 214, 140)) if not girl else flat((214, 226, 238)))), (-1.5, -24, 0, 3, 6, 0.4, lit(flat((255, 244, 210)))), (0, -24, -1.5, 0.4, 6, 3, lit(flat((255, 244, 210)))), rot=(-10, 0, 6))
    pose = {
        'RUN': {'arm_left': (-70, 0, -20), 'fore_left': (-60, 0, 0), 'arm_right': (50, 0, 20), 'fore_right': (-50, 0, 0), 'leg_left': (40, 0, 0), 'shin_left': (40, 0, 0), 'leg_right': (-36, 0, 0), 'shin_right': (14, 0, 0), 'torso': (10, 0, 0)},
        'SHIELD': {'arm_left': (-150, 0, 16), 'fore_left': (-50, 0, 20), 'arm_right': (-140, 0, -20), 'fore_right': (-60, 0, -20), 'leg_left': (-50, 0, 0), 'shin_left': (90, 0, 0), 'leg_right': (-20, 0, 0), 'shin_right': (60, 0, 0), 'torso': {'r': (16, 0, 10), 'p': (0, -2.4, 0)}, 'head': (-20, 0, 0)},
        'FALLEN': {'torso': {'r': (54, 0, 8), 'p': (0, -7, -2)}, 'arm_left': (-110, 0, -10), 'arm_right': (-96, 0, 20), 'leg_left': {'r': (70, 0, 0), 'p': (0, -7, 0)}, 'leg_right': {'r': (30, 0, 0), 'p': (0, -6, 0)}, 'shin_right': (50, 0, 0), 'head': (-60, 20, 0)},
        'CALL': {'arm_left': (-40, 0, -60), 'fore_left': (-10, 0, 0), 'arm_right': (-160, 0, 16), 'fore_right': (0, 0, 0), 'leg_left': (-24, 0, 0), 'leg_right': (30, 0, 0), 'shin_right': (20, 0, 0), 'head': (-20, 0, 0)},
        # Asleep on a shoulder.
        'CARRIED': {'plinth': {'s': (0.01, 0.01, 0.01)}, 'torso': (20, 0, 0), 'head': (50, 0, 20), 'arm_left': (-30, 0, 0), 'arm_right': (-30, 0, 0), 'leg_left': (-20, 0, 0), 'leg_right': (-30, 0, 0), 'shin_left': (30, 0, 0), 'shin_right': (40, 0, 0)}}
    for n, at in pose.items(): s.move(n, 1, [(0, at), (1, at)], loop=True)
    s.move('BREAKS', 1.2, [(0, pose['RUN']), (0.12, {**pose['RUN'], 'torso': (24, 0, 14), 'head': {'r': (-10, 0, 30), 'p': (1, 2, 0)}}), (0.4, {'torso': {'r': (60, 20, 30), 'p': (2, -9, -3)}, 'head': {'r': (20, 40, 60), 'p': (3, 3, -4)}, 'arm_left': {'r': (-90, 0, -60), 'p': (5, -2, 2)}, 'arm_right': {'r': (90, 0, 60), 'p': (-5, -2, -2)}}),
                              (1.2, {'torso': {'r': (86, 20, 30), 'p': (2, -10, -3)}, 'head': {'r': (20, 60, 90), 'p': (4, -1, -4)}, 'arm_left': {'r': (-90, 0, -80), 'p': (5, -1, 2)}, 'arm_right': {'r': (90, 0, 80), 'p': (-5, -1, -2)}, 'leg_left': {'r': (80, 0, 20), 'p': (3, -9, 0)}, 'leg_right': {'r': (-84, 0, -10), 'p': (-3, -9, 0)}})], ends=True)
    for name_, *_, tr in s.moves:
        if name_ != 'BREAKS': tr |= {(q, 's'): [(0.0, 0.01, 0.01, 0.01)] for q in ('cracks', 'cracks_head', 'shaft')}
    s.settle(but=('CARRIED',))
    return s


MADE = [child('StoneSon', 'stone_son', 104, False, 24), child('StoneDaughter', 'stone_daughter', 105, True, 24)]
