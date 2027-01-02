"""Argus' fillet and the splinter of the bell."""
from sculpt import hexes
from worn import Worn

INK = dict(zip('kabcdfgtwsp', hexes(
    '201622 62362b a75c2d db9546 ffdf83 153949 21877e 65e4c3 fff9da c28569 10111b')))


def inlay(face, rows, reverse=False):
    """Pierced work. Only the outer face carries the cut-out design."""
    lines = rows.split()
    assert all(len(row) == len(lines[0]) for row in lines)

    def paint(s):
        if s.face == face:
            return INK.get(lines[s.y][-1-s.x if reverse else s.x])
    return paint


def bronze(s):
    if s.face == 'top':
        return INK['c']
    if s.face == 'bottom':
        return INK['a']
    return INK[('ddccbbccddccbbccccc' if s.y == 0 else 'bbbbaabbbcbbaaabbba')[s.x]]


def circlet(shut):
    w = Worn('hind_sight/shut' if shut else 'hind_sight')
    for sign in (-1, 1):
        w.on('head', (0, -5.6, sign*4.45),
             (-9.5, -1, -.5, 19, 2, 1, bronze), over=(0, 0, sign))
        face = 'left' if sign > 0 else 'right'
        w.on('head', (sign*4.45, -5.6, 0),
             (-.5, -1, -9.5, 1, 2, 19, bronze),
             (sign*.82-.5, -4, -8, 1, 8, 13, inlay(face, """
                 ....d..c...b.
                 ..d.ct.g.bcg.
                 ..ctgggfgtt..
                 .dtfkkftgf..g
                 .cgkptkfgttg.
                 .bgfkkfgff...
                 ..bgtgfb.....
                 ...aca.......
             """, sign < 0)), over=(sign, 0, 0))
        # Cast corner beads bridge the rails as they shift over a helmet.
        for z in (-1, 1):
            w.on('head', (sign*4.36, -5.6, z*4.36),
                 (-1, -1.5, -1, 2, 3, 2, bronze), over=(sign*.8, 0, z*.8))

    w.on('head', (0, -5.6, -4.45),
         (-5, -3, -1.35, 10, 6, 1, inlay('front', """
             ....dc....
             .d.dttc.c.
             .cctgggbb.
             ..bfggfa..
             ...bcba...
             ....aa....
         """)), over=(0, 0, -1))

    eye = """
        ...fgggggf...
        .fggttgggggf.
        ppgtgggggggpp
        gfpppppppppfg
        .ggffpppffgg.
        ..ffgggggff..
        ....fffff....
    """ if shut else """
        ...kkkkkkk...
        .kssfffffssk.
        kswtwwppggwsk
        kwwgtpppfgwwk
        .kswggpggwsk.
        ..akstttska..
        ....bkkkb....
    """
    w.on('head', (0, -4.65, 4.45),
         (-8.5, -6, .2, 17, 12, 1, inlay('back', """
             ....c...d...c....
             .c..gc.dt.cd...b.
             .gc.tfggtggft.cg.
             ..gtfgcdddcgftg..
             c.gtcdbaaabcdtg.c
             .gtcbafffffabctg.
             .fgbaafffffaabgf.
             tfggcafffffacggft
             ..fftcbbaaabctff.
             .fg..fgcccgg..gf.
             ....gf.ftf.fg....
             .......fgf.......
         """)),
         (-6.5, -3.3, .95, 13, 7, 1, inlay('back', eye)), over=(0, 0, 1))


def shard(dull):
    w = Worn('the_ringing_shard/dull' if dull else 'the_ringing_shard')
    gold = hexes('30282c 51484a 716a67 928d86 bcb7aa' if dull else
                 '64331e a4501d db8823 ffc342 fff1a0')

    def leather(s):
        return INK['a' if s.face in ('bottom', 'back') else 'b']

    def loop(s):
        if s.face == 'front':
            d = min(s.x, 13-s.x)
            if d == 0 and s.y <= 2:
                return INK["b"]
            d += 2
            if s.y == d:
                return INK['s' if s.x < 7 else 'b']
            if s.y == d+1:
                return INK['a']

    # Two short lengths over the shoulders, tied at the nape.
    for sign in (-1, 1):
        w.on('body', (sign*3.25, -.2, 0),
             (-.5, -.5, -5, 1, 1, 10, leather), over=(0, -1, 0))
        for end in (-1, 1):
            w.on('body', (sign*3.25, -.35, end*2.3),
                 (-.65, -.5, -1.5, 1, 1, 3, leather), over=(0, -1, end*.6))
    w.on('body', (0, 0, 2.35), (-7, -.5, -.5, 14, 1, 1, leather), over=(0, -1, 1))
    w.on('body', (0, -1.25, -2.35), (-7, 0, -.5, 14, 10, 1, loop), over=(0, 0, -1))

    # The middle of the bell wall bows forward. Each outer strip
    # steps back towards the wearer, ending in the unbroken lower lip.
    def wall(*rows):
        def paint(s):
            if s.face in ('front', 'back'):
                key = rows[s.y][s.x if s.face == 'front' else -1-s.x]
                if key != '.':
                    return gold[int(key)], key == '4' and not dull and s.face == 'front'
            elif s.face == 'bottom':
                return gold[1]
            elif s.face == 'top':
                if rows[0][s.x] != '.':
                    return gold[3]
            elif rows[s.y][0 if s.face == 'right' else -1] != '.':
                return gold[2 if s.face == 'right' else 0]
        return paint

    # Pivot at the drilling. The leather passes through the missing
    # texel and loops over the broken edge to meet the neck cord.
    w.on('body', (0, 3.2, -2.85),
         (-1.5, -1.5, -.85, 3, 9, 1, wall(
             '432', '4.2', '432', '432', '322', '332', '332', '332', '443')),
         (-2.4, -.3, -.48, 1, 8, 1, wall(
             '.', '4', '4', '.', '.', '4', '4', '3')),
         (1.35, -1.75, -.48, 1, 9, 1, wall(
             '2', '1', '.', '.', '.', '1', '.', '1', '2')),
         (-.5, -.5, -1.15, 1, 1, 2, leather),
         (-.5, -1.8, -1.38, 1, 2, 1, leather),
         rot=(0, 0, 6), over=(0, 0, -1), sway=7)


for sleeping in (False, True):
    circlet(sleeping)
    shard(sleeping)
