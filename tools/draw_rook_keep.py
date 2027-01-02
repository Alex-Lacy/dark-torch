"""Build the Rook and its inventory art. Run from the repository root."""
from collections import deque
from pathlib import Path
import json
import random

from PIL import Image, ImageDraw, ImageFont

result = Path('../result')
assets = Path('src/main/resources/assets/darktorch')
brick = 'stone_bricks'
trim = 'polished_andesite'
cap = 'chiseled_stone_bricks'
dark = 'deepslate_tiles'
lamp = 'ochre_froglight'
wood = 'dark_oak_planks'
post = 'stripped_spruce_log'
bars = 'iron_bars[east=true,west=true]'
blocks = {}
rng = random.Random(249)


def put(x, y, z, kind=brick):
    if kind == brick:
        n = rng.randrange(32)
        if n < 2:
            kind = 'cracked_stone_bricks'
        elif n == 2 and y < 9:
            kind = 'mossy_stone_bricks'
        elif n < 6:
            kind = 'andesite'
    blocks[x, y, z] = kind


def sides(x, y, z, kind):
    for _ in range(4):
        put(x, y, z, kind)
        x, z = 20-z, x


def step(x, y, z, face):
    put(x, y, z, f'stone_brick_stairs[facing={face},half=bottom]')


# Battered plinth, recessed shaft and projecting galleries.
for x in range(21):
    for z in range(21):
        a, b = sorted((min(x, 20-x), min(z, 20-z)))
        put(x, 0, z, dark if a < 2 else trim if x in (9, 11) else brick)
        for y in range(1, 22):
            inset = (0 if y < 3 else 1 if y < 5 else 2 if y < 7 else
                     3 if y < 17 else 2 if y < 19 else 1 if y < 21 else 0)
            if b <= 5:
                inset = max(0, inset-1)
            if inset <= a <= (6 if y == 21 else 3):
                kind = {1: dark, 3: trim, 6: trim, 7: dark, 16: trim,
                        17: dark, 19: trim, 21: trim}.get(y, brick)
                if a == inset and b in (2, 5) and 7 < y < 16:
                    kind = trim
                put(x, y, z, kind)
        if b <= 6:
            for y in range(22, 26):
                if y == 25 or (1 <= a and b <= 3):
                    put(x, y, z, trim if y in (24, 25) else brick)
            if a == 0 or b == 6:
                if not (a == 3 and b == 6):
                    put(x, 26, z)
                    if (a in (0, 1, 5, 6) and b in (0, 1, 5, 6)) or (a == 0 and b == 3):
                        put(x, 27, z, trim)
                        put(x, 28, z, cap)
        elif a == 0:
            put(x, 22, z)
            if b in (7, 9, 10):
                put(x, 23, z, trim)
                put(x, 24, z, cap)

for x in (4, 16, 8, 12, 10):
    depth = 2 if x in (4, 16) else 3
    for y in range(9, 15):
        sides(x, y, depth, cap if y in (9, 14) else lamp if y == 11 and x in (4, 16, 10) else dark)
    for y in (9, 14):
        sides(x, y, depth-1, trim)
for x in (3, 5, 7, 10, 13, 15, 17):
    for y, z in [(17, 1), (18, 1), (19, 0), (20, 0)]:
        sides(x, y, z, cap if y == 20 else brick)

# Twin square gate piers and a raised grille in the throat.
for x in range(6, 15):
    for y in range(1, 10):
        for z in range(4):
            if 8 <= x <= 12 and y < 6:
                blocks.pop((x, y, z), None)
            elif x in (6, 7, 13, 14) or y < 8 or z >= 2:
                put(x, y, z, dark if y in (1, 7) else trim if x in (7, 13) else brick)
    if 8 <= x <= 12:
        put(x, 5, 1, bars)
        if x % 2 == 0:
            put(x, 4, 1, 'iron_bars')
        if x in (8, 12):
            put(x, 5, 0, trim)
    else:
        put(x, 9, 0, cap)
        put(x, 10, 0, trim)
        put(x, 4, 0, lamp if x in (7, 13) else cap)
put(10, 6, 0, cap)

# Great hall, twin unassigned chambers, collar beams and gabled roof.
for x in range(6, 15):
    for z in range(10, 18):
        put(x, 0, z, wood)
        height = 5+min(x-6, 14-x)
        put(x, height, z, dark)
        if x in (6, 14) or z in (10, 17):
            for y in range(1, height):
                if z == 10 and x in (9, 10, 11) and y <= 3:
                    continue
                kind = post if x in (6, 8, 12, 14) else brick
                if y in (2, 3) and (x in (7, 13) or z in (12, 14)):
                    kind = 'glass'
                put(x, y, z, kind)
        if z == 14 and x not in (6, 14):
            for level in range(1, 5):
                if x not in (8, 12) or level > 2:
                    put(x, level, z, wood)
        if z in (10, 13, 17):
            put(x, 4, z, 'stripped_spruce_log[axis=x]')
for x in (8, 12):
    put(x, 4, 13, lamp)
put(10, 5, 10, lamp)
# Split the rear bay into two rooms.
for y in range(1, 5):
    for z in (15, 16):
        put(10, y, z, wood)

for x in range(10, 13):
    for z in range(6, 9):
        put(x, 1, z, 'water[level=0]' if (x, z) == (11, 7) else trim)
for x in (10, 12):
    for y in (2, 3):
        put(x, y, 7, 'spruce_fence')
    put(x, 4, 7, post)
put(11, 4, 7, lamp)

# Three flights. Cut the stairwell through the gallery on the last turn.
flight = ([(5, 15-z, z, 'north') for z in range(14, 5, -1)]
          + [(5, 9, 5, None)]
          + [(x, x+4, 5, 'east') for x in range(6, 15)]
          + [(15, 18, 5, None)]
          + [(15, z+13, z, 'south') for z in range(6, 9)])
for x, y, z, face in flight:
    for dy in range(1, 4):
        blocks.pop((x, y+dy, z), None)
    put(x, y-1, z)
    if face:
        step(x, y, z, face)
    else:
        put(x, y, z, trim)
    if y >= 6 and y % 3 == 0:
        put(x-1 if x == 5 else x+1 if x == 15 else x, y-1,
            z if x in (5, 15) else z-1, trim)
for z in (3, 17):
    for i in range(4):
        for x, direction in ((9-i, 'west'), (11+i, 'east')):
            for y in range(22, 22+i):
                put(x, y, z)
            step(x, 22+i, z, direction)

palette = sorted(set(blocks.values()))
data = dict(palette=['minecraft:'+k for k in palette],
            blocks=[[*p, palette.index(blocks[p])] for p in sorted(blocks, key=lambda p: p[1])])
path = result/'keep.json'
path.write_text(json.dumps(data, separators=(',', ':')))
data = json.loads(path.read_text())
world = {(x, y, z): data['palette'][idx][10:] for x, y, z, idx in data['blocks']}
assert len(world) == len(data['blocks'])
assert all(0 <= x <= 20 and 0 <= z <= 20 and 0 <= y <= 30 for x, y, z in world)


def walk():
    """Flood from the threshold. Each rise must climb the high side of a stair."""
    moves = {(1, 0): 'east', (-1, 0): 'west', (0, 1): 'south', (0, -1): 'north'}
    start = (10, 0, 0)
    seen = {start}
    queue = deque(seen)
    while queue:
        x, y, z = queue.popleft()
        for (dx, dz), direction in moves.items():
            for rise in (-1, 0, 1):
                a, b, c = nxt = x+dx, y+rise, z+dz
                k = world.get(nxt, '')
                if not k or nxt in seen or k.startswith(('water', 'iron', 'spruce_fence')):
                    continue
                if any((a, b+h, c) in world for h in (1, 2)):
                    continue
                if rise == 1 and (direction not in k or (x, y+3, z) in world):
                    continue
                if rise == -1 and (moves[-dx, -dz] not in world[x, y, z] or (a, b+3, c) in world):
                    continue
                seen.add(nxt)
                queue.append(nxt)
    goals = [(11, 0, 9), (10, 0, 12), (8, 0, 15), (12, 0, 15), (5, 0, 15)]
    goals += [(x, y, z) for x, y, z, _ in flight]
    goals += [(x, 21, z) for x, z in [(10, 3), (10, 17), (3, 10), (17, 10)]]
    goals += [(x, 25, z) for x in (3, 17) for z in (3, 17)]
    # A continuous circuit on the gallery, including around the open stair.
    for i in range(4, 17):
        for a, c in ((i, 4), (i, 16), (4, i), (16, i)):
            assert (a, 21, c) in seen
    assert not set(goals)-seen, set(goals)-seen
    print(len(world), 'blocks,', len(seen), 'reachable floor cells, all waypoints reached')


walk()

# A separate flat inventory painting and an atlas for the held carving.
icon = Image.new('RGBA', (16, 16))
inks = ['302c30', '68605b', '979184', 'c9bfaa', 'eee4c8', 'fff7dc', 'ec8c26', 'ffdf65']
for y, line in enumerate([
        '................', '..000..00..000..', '..050.0550.040..', '..054004400430..',
        '..054444433320..', '..034333332210..', '...0122222110...', '....04300320....',
        '....04367320....', '....04367320....', '....04311320....', '...0544333320...',
        '..032222222110..', '.05444443333210.', '.02333322221110.', '..000000000000..']):
    for x, c in enumerate(line):
        if c != '.':
            icon.putpixel((x, y), tuple(bytes.fromhex(inks[int(c)])))
icon.save(assets/'textures/item/rook.png')
atlas = Image.new('RGB', (16, 16))
for x in range(16):
    for y in range(16):
        n = rng.choice([-9, -4, 0, 0, 5])
        base = (224, 215, 193) if y < 8 else (157, 146, 126)
        atlas.putpixel((x, y), tuple(c+n for c in base))
draw = ImageDraw.Draw(atlas)
draw.rectangle((11, 1, 14, 5), fill='#504337')
draw.rectangle((12, 2, 13, 4), fill='#f18d26')
draw.line((12, 2, 12, 4), fill='#ffed94')
atlas.save(assets/'textures/item/rook_stone.png')
parts = []


def box(x, y, z, w, h, d, shade=False, window=False):
    faces = {}
    for side in ('north', 'south', 'west', 'east', 'up', 'down'):
        uv = [0, 9, 8, 15] if shade or side == 'down' else [0, 0, 8, 7]
        if window and side in ('north', 'south'):
            uv = [9, 0, 16, 7]
        faces[side] = dict(uv=uv, texture='#stone')
    parts.append({'from': [x, y, z], 'to': [x+w, y+h, z+d], 'faces': faces})


for side, y, h, shade in [(12, 0, 2, False), (11, 2, 1, True), (10, 3, 1, False),
                          (7, 4, 6, False), (9, 10, 1, True), (11, 11, 2, False)]:
    box(8-side/2, y, 8-side/2, side, h, side, shade, y == 4)
for x in (2.5, 6.5, 10.5):
    for z in (2.5, 6.5, 10.5):
        if x != 6.5 or z != 6.5:
            box(x, 13, z, 3, 3, 3)
model = dict(parent='minecraft:block/block', textures=dict(stone='darktorch:item/rook_stone',
             particle='#stone'), elements=parts)
(assets/'models/item/rook.json').write_text(json.dumps(model, indent=2)+'\n')

# Orthographic sections and oblique masonry elevations, from the serialized map.
colors = {trim: 'c4c1b3', brick: 'a9a8a0', cap: 'dad2b8', dark: '434957',
          'andesite': '969791', 'cracked_stone_bricks': '898887',
          'mossy_stone_bricks': '808863', lamp: 'ffce59', post: '77523b',
          wood: '92643e', 'glass': '81b6be', 'water': '418cbd',
          'iron_bars': '30353c', 'spruce_fence': '593929', 'stone_brick_stairs': 'dbab63'}
sheet = Image.new('RGB', (1800, 1400), '#192330')
pen = ImageDraw.Draw(sheet)


def title(x, y, s, size=23):
    pen.text((x, y), s, font=ImageFont.load_default(size=size), fill='#f4dfad')


def view(ox, oy, name, mode, unit):
    title(ox, oy, name)
    cells = {}
    for (x, y, z), kind in world.items():
        if mode == 'back':
            x, z = 20-x, 20-z
        elif mode == 'top':
            x, y, z = x, 20-z, 29-y
        elif mode == 'gate':
            if x != 10:
                continue
            x, z = z, 0
        elif mode == 'stair':
            if z != 5:
                continue
            z = 0
        cells[x, y, z] = kind.split('[')[0]
    skew = mode in ('front', 'back')
    dx, dy = (.29*unit, -.21*unit) if skew else (0, 0)
    base = oy+46+unit*(21 if mode == 'top' else 29)+(-20*dy)
    for (x, y, z), k in sorted(cells.items(), key=lambda a: (-a[0][2], a[0][1], a[0][0])):
        l, t = ox+x*unit+dx*z, base-(y+1)*unit+dy*z
        r, b = l+unit, t+unit
        rgb = bytes.fromhex(colors[k])
        light = 1 if k == lamp else 1-.016*z if skew else 1

        def fill(points, shade):
            pen.polygon(points, tuple(int(c*light*shade) for c in rgb), '#464749')
        if skew:
            fill([(l, t), (r, t), (r+dx, t+dy), (l+dx, t+dy)], 1.12)
            fill([(r, t), (r, b), (r+dx, b+dy), (r+dx, t+dy)], .66)
        fill([(l, t), (r, t), (r, b), (l, b)], 1)
        if k == cap:
            pen.rectangle((l+4, t+4, r-4, b-4), outline='#857764')
        if k == brick and mode != 'top':
            pen.line((l, t+unit/2, r, t+unit/2), '#797977')
    if mode == 'front':
        x = ox+22*unit
        pen.rectangle((x, base-1.8*unit, x+.6*unit, base-1.3*unit), '#ffde96')
        pen.rectangle((x, base-1.3*unit, x+.6*unit, base), '#48abac')
        title(x+20, base-27, '1.8 m', 16)


title(45, 22, 'THE ROOK     /     21 x 21 x 29', 34)
view(45, 95, '01   Gate', 'front', 18)
view(640, 95, '02   Rear', 'back', 18)
view(1240, 95, '03   Crown', 'top', 23)
view(45, 800, '04   Gate to hall   /   x = 10', 'gate', 18)
view(640, 800, '05   Stair gallery   /   z = 5', 'stair', 18)
title(1240, 800, '06   The token')
sheet.paste(icon.resize((320, 320), 0), (1260, 890), icon.resize((320, 320), 0))
sheet.save(result/'keep.png')
