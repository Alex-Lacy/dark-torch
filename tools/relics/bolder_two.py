"""Alternative fittings for ten more relics. All anchors and centres in player pixels."""
from math import asin, atan2, cos, degrees, radians, sin

from sculpt import hexes, pick
from worn import Worn


def finish(colours, shine=0):
    ramp = hexes(colours)

    def paint(s):
        # A rolled lip, shaded underside and a broad reflection across polished faces.
        band = (s.x + s.y // 3) % 8
        t = 2 + s.light + (s.y == 0) - (s.y == s.h-1 and s.h > 1)
        t += (s.x == 0) - (s.x == s.w-1) + shine * (band in (2, 3))
        return pick(ramp, t)
    return paint


steel = finish('222b3b 48566c 8092a8 b6c8d5 f1f7fb', 1)
gold = finish('633009 a75b13 d9992c f8c953 fff0a1', 1)
white = finish('786a5e ae9d89 ddcfba f6edda fffef1')
hide = finish('321713 59281b 914123 c06c36 eda266')
strap = finish('241719 44251d 69412b 9d653b ce9155')
iron = finish('131721 28313d 4a5869 8595a4 c5d2d9', 1)
cord = finish('352016 664425 977044 cca361 f1d497')
F = (0, 0, -1)


def box(x, y, z, a, b, c, mat, grow=0):
    return (round(2*x-a/2, 4), round(2*y-b/2, 4), round(2*z-c/2, 4), a, b, c, mat, {'grow': grow})


def band(w, part, y, height, mat, depth=2.23, drop=0):
    # Return the ends inside the corners so the band stays closed over armour.
    waist = part == 'body'
    r = 4 if waist else 2
    shift = .55 if part.endswith('leg') else 1
    x = 1 if part.endswith('arm') else 0
    mount = w.pair if part == 'arm' else w.on
    for k in (-1, 1):
        mount(part, (x, y, k*(depth-.5)), box(0, 0, 0, 4*r+2, height, 3, mat),
              over=(0, drop, k*shift))
        mount(part, (x+k*r, y, 0),
              box(-k*.46, 0, 0, 4, height, 9, mat, .22),
              over=(k*shift, drop, 0))


# The belt passes through a dark steel frame and doubles back through a gilt keeper.
w = Worn('belt_of_truth_bold')
band(w, 'body', 10.5, 4, white)
w.on('body', (0, 10.5, -2.65), box(0, 0, 0, 7, 4, 1, iron, .22),
     *[box(0, k*1.28, -.22, 8, 1, 2, steel) for k in (-1, 1)],
     *[box(k*1.68, 0, -.34, 1, 5, 2, steel) for k in (-1, 1)],
     box(-.85, 0, -.48, 8, 2, 1, white),
     box(2.85, 0, .1, 2, 5, 2, gold), box(-2.67, 0, -.72, 3, 1, 2, gold),
     over=F)
w.on('body', (0, 10.5, -3.54), box(0, 0, 0, 3, 3, 1, gold),
     box(0, 0, -.28, 1, 1, 1, steel), rot=(0, 0, 45), over=F)


def punched(s):
    if s.face in ('front', 'back') and s.x == 1 and s.y in (2, 5):
        return (63, 49, 39)
    return white(s)


w.on('body', (-2.65, 10.48, -3.15), box(0, 1.85, 0, 3, 8, 1, punched),
     box(0, 3.85, 0, 3, 1, 1, gold, .24), rot=(-8, 0, 10), over=F, sway=5)
w.on('body', (0, 10.5, 2.5), *[box(x, 0, 0, 1, 5, 2, steel) for x in (-2.7, 2.7)],
     box(0, 0, .1, 3, 3, 1, gold), over=(0, 0, 1))

# Rawhide wound in overlapping courses, tied off on the outside of each wrist.
w = Worn('cestus_of_eryx_bold')
lead = finish('1b191e 302d32 494449 686166 918982')
pewter = finish('29252a 4d4649 726b68 9f9486 c6bba9')


def thongs(s):
    if s.face in ('top', 'bottom'):
        return strap(s)
    row = (s.y + s.x//4) % 4
    return (hide if row in (0, 1) else strap)(s)


band(w, 'arm', 6.86, 13, thongs, drop=.86)
for k in (-1, 1):
    w.pair('arm', (1, 5.92, k*2.63), box(0, 0, 0, 10, 2, 1, hide),
           rot=(0, 0, k*27), over=(0, .86, k))
    w.pair('arm', (1, 6.28, k*2.95), box(0, 0, 0, 10, 2, 1, strap),
           rot=(0, 0, -k*25), over=(0, .86, k))
# A single cast weight. Short square tips step down from the two spike roots.
w.pair('arm', (1, 8.84, -2.83), box(0, 0, 0, 10, 4, 2, lead, .22),
       *[box(x, 0, -.79, 2, 2, 2, pewter) for x in (-1.28, 1.28)],
       *[box(x, 0, -1.43, 1, 1, 1, lead) for x in (-1.28, 1.28)],
       over=(0, .86, -1))
w.pair('arm', (3.49, 6.34, -.42), box(0, 0, 0, 2, 2, 4, hide),
       box(.36, 2.56, -.48, 1, 11, 2, hide), rot=(-13, 0, -10), sway=9, over=(1, .86, 0))

# Windowed broad links threaded with narrow, proud connecting links.
w = Worn('golden_chain_bold')


def link(s):
    if s.face in ('front', 'back', 'left', 'right') and s.w > 2:
        if not s.edge or (s.x in (0, s.w-1) and s.y in (0, s.h-1)):
            return None
    return gold(s)


for k in (-1, 1):
    w.on('body', (0, 10.24, k*2.54),
         *[box(x, 0, 0, 6, 4, 2, link) for x in (-3.32, 0, 3.32)],
         *[box(x, 0, k*.39, 4, 1, 2, gold) for x in (-1.66, 1.66)], over=(0, 0, k))
    w.on('body', (k*4.36, 10.24, 0), box(0, 0, 0, 2, 4, 6, link),
         *[box(-k*.08, .12, z, 3, 1, 5, gold) for z in (-2, 2)], over=(k, 0, 0))
# Three pitches from the front left link, via the corner and side, to the rear connector.
# Both runs swing from the same axis along the hip. The low link bridges their ends.
for x, z, spread, lean in ((3.42, -2.65, -18, 8), (4.36, 2.04, -10, -7)):
    w.on('body', (x, 10.34, z),
         box(0, .7, -.18, 1, 4, 2, gold), box(0, 2.15, 0, 4, 5, 2, link),
         box(0, 3.54, -.16, 1, 4, 2, gold), box(0, 5, 0, 4, 5, 2, link),
         box(0, 6.46, -.16, 1, 4, 2, gold),
         rot=(lean, 0, spread), over=(.8, 0, 0), sway=5)
w.on('body', (5.58, 10.34, -.26), box(0, 7.34, 0, 2, 4, 7, link),
     over=(.8, 0, 0), sway=5)

# The blue spare hand climbs back up the left sleeve.
w = Worn('second_hand_bold')
wool = finish('25232f 403d4b 676575 908f9d bfbfcb')
grey = finish('3c3c4a 666777 999da9 c5c8d2 e4e6ef')
ice = finish('30435f 526e91 88acce c1e4f3 f1ffff', 1)
band(w, 'arm', 8.17, 8, wool, drop=.92)
w.pair('arm', (1, 8.4, -2.7),
       *[box((i-1.5)*1.07, .62, 0, 2, h, 2, grey, -.1) for i, h in enumerate((4, 6, 5, 3))],
       box(0, -1, .13, 9, 1, 1, grey), over=(0, .92, -1))
w.on('left_arm', (2.52, 6.86, -2.93), box(0, -.62, 0, 6, 5, 2, ice),
     *[box((i-1)*1.05, -1.62-h/4, -.05, 2, h, 2, ice, -.13)
       for i, h in enumerate((4, 6, 3))],
     box(-1.82, -.46, -.15, 2, 2, 2, ice), box(-2.15, -1.24, -.44, 2, 3, 1, ice),
     rot=(0, -12, 19), over=(.6, .92, -1))
w.on('left_arm', (3.35, 6.7, -.18), box(0, 0, 0, 2, 4, 9, ice),
     box(0, -.95, 1.86, 2, 5, 2, ice, -.12), over=(1, .92, 0))

# Paired lobes either side of the marrow. The two long bones cross at the ends.
w = Worn('dry_bones_bold')
bone = finish('644b39 a48b6e cdbb9c e9dfc6 fff8e5')
band(w, 'body', 10.3, 2, cord)
for i, (x, tilt, length, drop) in enumerate(((-3.7, 16, 4, 1), (-2.1, -21, 7, 2),
                                             (.55, 13, 6, 3), (2.5, -17, 4, 1))):
    w.on('body', (x, 10.18, -2.66-i*.12),
         box(0, drop/4, .12, 1, drop+1, 2, strap),
         box(0, drop/2+length/4, 0, 2, length, 2, bone, -.23),
         *[box(k*.43, y+k*.12, -.05*k, 2, 2, 2, bone, -.08)
           for y in (drop/2, (drop+length)/2) for k in (-1, 1)],
         rot=(-6-i*4, 0, tilt), over=F, sway=5+i*2)
w.on('body', (-2.6, 10.28, 2.52), box(0, 0, 0, 3, 3, 2, strap),
     box(0, 1.14, .2, 1, 4, 1, cord), rot=(12, 0, -19), over=(0, 0, 1), sway=7)

# Two octagons in a plane tipped up at the front. Alternate the joint heights
# slightly so neighbouring rail ends can overlap without sharing a face.
w = Worn('iron_road_bold')
copper = finish('602c16 9c4723 c67637 f2a65f ffd69a', 1)
hub = (0, 14.38, 0)
lift = (0, 1, 0)
pitch = radians(9)


def sleeper(s):
    return copper(s) if s.x in (0, s.w-1) and s.w > 3 else hide(s)


# Convert the tilted turn around the waist to the model's Z, Y, X rotation order.
for i in range(8):
    a = radians(i*45)
    yaw = asin(cos(pitch)*sin(a))
    roll = atan2(sin(pitch)*sin(a), cos(a))
    bank = atan2(sin(pitch), cos(pitch)*cos(a))
    h = .12*(i % 2)
    ties = [] if i in (2, 6) else [box(0, .45, -6.44, 2, 1, 7, hide)]
    w.on('body', hub, box(0, h, -5.67, 10, 1, 1, steel),
         box(0, h, -7.22, 13, 1, 1, steel), *ties,
         rot=(degrees(bank), degrees(yaw), degrees(roll)), over=lift)

# The two long sleepers anchor the track to the hips. The first also supplies
# the tilted local Z axis that spin needs for the trolley's orbit.
axle = w.on('body', hub, box(5.64, 0, -.45, 10, 2, 1, sleeper),
            box(-5.64, 0, -.45, 10, 2, 1, sleeper), rot=(99, 0, 0), over=lift)

for k in (-1, 1):
    w.on('body', (k*4.04, 13, 0), box(0, 0, 0, 2, 8, 3, strap),
         rot=(0, 0, -k*9), over=(k*.63, 1, 0))


def hopper(s):
    if s.face == 'back' and not s.edge:
        return lead(s)
    return copper(s)


# The axles span both rails. A copper lip surrounds the dark load.
w.on('body', (0, 0, 0),
     *[box(x, -6.59, .47, 2, 5, 2, iron, -.18) for x in (-.94, .94)],
     box(0, -6.59, 1, 5, 3, 1, iron),
     box(0, -6.59, 1.43, 6, 4, 1, hopper, -.1), under=axle, spin=2, over=lift)

# A hinged splint. The outer pivot sits on a diamond saddle.
w = Worn('vulcans_brace_bold')
leg = 'left_leg'
for y in (2.7, 9.24):
    band(w, leg, y, 3, hide)
for k in (-1, 1):
    w.on(leg, (0, 6, k*2.56), box(0, 0, 0, 2, 16, 1, strap),
         rot=(0, 0, 27), over=(0, 0, k*.55))
    w.on(leg, (0, 6, k*2.88), box(0, 0, 0, 2, 16, 1, hide),
         rot=(0, 0, -27), over=(0, 0, k*.55))
    w.on(leg, (k*1.74, 6, -3.03), box(0, 0, 0, 2, 19, 2, iron),
         box(0, 0, -.45, 3, 3, 2, steel), box(0, 0, -.94, 1, 1, 1, iron),
         rot=(0, -k*16, 0), over=(k*.55, 0, -.55))
w.on(leg, (2.54, 6, 0), box(0, 0, 0, 2, 17, 2, iron),
     box(.04, 0, -1.58, 2, 2, 6, steel, -.14), box(.04, 0, 1.26, 2, 2, 5, iron, .1),
     box(.47, 0, 0, 2, 4, 4, steel), box(.96, 0, 0, 1, 2, 2, copper, -.22),
     over=(.55, 0, 0))
w.on(leg, (2.86, 6, 0), box(0, 0, 0, 1, 5, 5, iron),
     rot=(45, 0, 0), over=(.55, 0, 0))

# A two-cord sling. The loaded cradle swings a few degrees between the cords.
w = Worn('pearl_sling_bold')
arm = 'left_arm'
band(w, arm, 6.3, 3, strap)
jade = finish('143339 245453 44877b 8dceaf d4ffe3', 1)


shell = hexes('143339 245453 44877b 8dceaf d4ffe3')


def nacre(s):
    if s.face in ('front', 'back'):
        row = ('44332', '43322', '33221', '22110', '11000')[s.y]
        return shell[int(row[s.x])]
    return jade(s)


w.on(arm, (1.74, 6.25, -2.69), box(0, 0, 0, 9, 1, 2, hide),
     *[box(k*1.92, 0, 0, 2, 2, 3, cord) for k in (-1, 1)], over=(.38, 0, -1))
for k in (-1, 1):
    w.on(arm, (1.74+k*1.92, 6.33, -2.89), box(0, 1.22, 0, 1, 6, 1, cord),
         rot=(-17, 0, -k*9), over=(.38, 0, -1))
    w.on(arm, (1.74+k*2.3, 8.84, -3.66), box(0, 1.26, 0, 1, 6, 1, cord),
         rot=(-4, 0, k*22), over=(.38, 0, -1))
p = w.on(arm, (1.74, 6.27, -2.9), box(0, 3.72, -.81, 7, 5, 5, jade),
         box(0, 3.72, -.81, 5, 7, 6, jade), box(0, 3.72, -2.31, 5, 5, 1, nacre, -.22),
         box(0, 5.48, -.85, 6, 1, 6, strap), box(0, 5.84, -.85, 4, 1, 5, hide),
         *[box(k*1.52, 4.93, -.85, 1, 2, 7, strap) for k in (-1, 1)],
         over=(.38, 0, -1), sway=3)
w.paint(p, 2, 'front', 0, 0, ['hh...', 'h....', '.p.p.', '.v.v.', '.....'],
        dict(zip('hpv', hexes('e3fff0 f4acff 9847c8'))), 'pv')

# Low white quarters, swept toe caps and gold crossed ties.
w = Worn('shoes_of_peace_bold')
for k, foot in ((1, 'left_leg'), (-1, 'right_leg')):
    y = 11.78 + k*.07
    w.on(foot, (k*.32, y, k*.07), box(0, 0, -.48, 9, 1, 13, strap),
         box(0, -.57, -.15, 9, 2, 11, white, -.1),
         box(0, -.85, -2.68, 8, 2, 4, white),
         box(0, -.27, -3.48, 7, 1, 2, gold, -.22), over=(k*.35, .53, -.55))
    w.on(foot, (k*.32, 10.83, -3.24), box(0, 0, 0, 7, 2, 3, white),
         rot=(-18, 0, 0), over=(k*.35, .53, -.55))
    w.on(foot, (k*.23, 10, 2.29), box(0, 0, 0, 9, 6, 1, white),
         box(0, -.22, .29, 2, 6, 1, gold),
         box(0, 1.65, -.58, 8, 1, 4, strap), over=(k*.35, .4, .55))
    w.on(foot, (k*2.24, 10.02, 0), box(0, 0, 0, 1, 6, 11, white),
         box(k*.28, -.32, .43, 1, 2, 8, gold), rot=(12, 0, 0), over=(k*.55, .4, 0))
    for j in (-1, 1):
        w.on(foot, (k*.29, 9.01, -2.54-j*.17), box(0, 0, 0, 9, 2, 1, gold if j == 1 else strap),
             rot=(0, 0, k*j*36), over=(k*.35, .4, -.55))
    w.on(foot, (k*.21, 8.12, .03), box(0, 0, 0, 9, 1, 11, strap, .14),
         box(k*1.81, 0, -2.55, 2, 2, 2, steel), over=(k*.35, .4, 0))

# Four brass index tabs. One folded, hot bookmark and a sealing-wax diamond.
w = Worn('clerks_crown_bold')
brass = finish('472113 783816 b3692a e69c42 ffda80', 1)
wax = finish('441912 732310 a83912 d76022 f6974b')
for k in (-1, 1):
    for y, h, mat, dist in ((-6.3, 4, brass, 4.34), (-5.29, 1, strap, 4.48)):
        w.on('head', (0, y, k*(dist-.5)), box(0, 0, 0, 21, h, 3, mat, -.22 if h == 1 else .02), over=(0, 0, k))
        w.on('head', (k*(dist-.6), y, 0), box(0, 0, 0, 4, h, 19, mat, -.23 if h == 1 else .22), over=(k, 0, 0))
    w.on('head', (k*4.79, -6.24, .35), box(0, 0, 0, 1, 2, 16, gold),
         box(k*.26, 0, 0, 1, 3, 3, brass), over=(k, 0, 0))


def lit(s):
    if s.face == 'front' and s.x in (1, 2) and s.y < s.h-1:
        return ((255, 246, 160), True)
    return gold(s)


for i, h in enumerate((7, 10, 8, 6)):
    x = (i-1.5)*2.38
    w.on('head', (x, -6.43, -4.47), box(0, -h/4, 0, 4, h, 2, lit if i == 1 else brass),
         box(0, -h/2, .16, 4, 1, 3, gold, .22), rot=(0, 0, (i-1.5)*6), over=F)
w.on('head', (-1.36, -11.5, -4.77), box(0, 1.68, 0, 4, 7, 1, lit),
     box(0, 3.42, 0, 4, 1, 1, gold, .18), rot=(-12, 0, 3), over=F, sway=3)
w.on('head', (0, -6.21, -5.04), box(0, 0, 0, 4, 4, 1, wax),
     box(0, 0, -.32, 2, 2, 1, brass), rot=(0, 0, 45), over=F)
