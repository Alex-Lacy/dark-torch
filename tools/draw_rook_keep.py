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


# Six occupied levels under a continuous roof walk.
def clear(x, y, z):
    blocks.pop((x, y, z), None)


def door(x, floor, z):
    for h, half in enumerate(('lower', 'upper'), 1):
        put(x, floor+h, z, f'dark_oak_door[facing=north,half={half},hinge=left,open=false]')


moss = 'mossy_stone_bricks'
red = 'red_wool'
for x in range(21):
    for z in range(21):
        a, b = sorted((min(x, 20-x), min(z, 20-z)))
        put(x, 0, z, dark if a < 2 else brick)
        for y in range(1, 25):
            inset = (0 if y <= 3 else 1 if y <= 5 else 2 if y <= 7 else
                     3 if y <= 19 else 2 if y <= 21 else 1 if y <= 23 else 0)
            if b <= 5:
                inset = max(0, inset-1)
            if inset <= a <= 3:
                kind = (dark if y in (1, 2, 20, 21) else
                        trim if y in (4, 8, 19, 23, 24) else brick)
                if a == inset and y <= 5 and rng.random() < .26:
                    kind = moss
                put(x, y, z, kind)
            if a >= 4 and y % 4 == 0:
                if y == 8 and 9 <= x <= 14 and 9 <= z <= 14:
                    continue
                put(x, y, z, trim if y == 24 else brick if y == 4 or z <= 7 else wood)
        if b <= 6:
            for y in range(25, 29):
                if y == 28 or 1 <= a <= b <= 3:
                    put(x, y, z, trim if y >= 27 else brick)
            if (a == 0 or b == 6) and not (a == 3 and b == 6):
                put(x, 29, z)
                if (a in (0, 1, 5, 6) and b in (0, 1, 5, 6)) or (a == 0 and b == 3):
                    put(x, 30, z, trim)
                    put(x, 31, z, cap)
        elif a == 0:
            put(x, 25, z)
            if b in (7, 9, 10):
                put(x, 26, z, trim)
                put(x, 27, z, cap)

# Stepped buttresses, corbels and forked wool hangings.
for x in (4, 6, 14, 16):
    for y in range(3, 20):
        depth = 0 if y <= 7 else 1 if x in (4, 16) else 2
        sides(x, y, depth, cap if y in (7, 19) else trim if y % 4 == 0 else brick)
for x in (3, 5, 7, 10, 13, 15, 17):
    for y, z in [(20, 1), (21, 1), (22, 0), (23, 0)]:
        sides(x, y, z, cap if y == 23 else dark)
for x in (9, 10, 11):
    sides(x, 18, 2, post)
    for y in range(12 if x == 10 else 11, 18):
        sides(x, y, 2, red)

# Deep, one-block-wide embrasures. Recess the firing positions into the wall.
for floor in range(0, 24, 4):
    for x in (7, 13):
        for z in range(4):
            for h in (2, 3):
                clear(x, floor+h, z)
        # A low lintel stops a jumper entering through a firing slit.
        depth = {0: 0, 4: 2, 8: 3, 12: 3, 16: 3, 20: 1}[floor]
        put(x, floor+3, depth, 'stone_brick_slab[type=top]')
        if floor == 20:
            for z in range(3):
                if z < 2:
                    clear(x, 20, z)
                clear(x, 21, z)
        if floor <= 4:
            for z in (2, 3):
                put(x, floor, z, trim)
                clear(x, floor+1, z)
    for z in (6, 10, 14):
        for x in (3, 17):
            if x == 3 and z == 14:
                continue
            for h in (2, 3):
                put(x, floor+h, z, 'glass')

# The cellar carries the entry stair. A right-angle passage hides the postern.
for x in range(9, 12):
    for z in range(5):
        for y in range(1, 8):
            clear(x, y, z)
        if z:
            for y in range(1, z):
                put(x, y, z)
            step(x, z, z, 'south')
        put(x, 8, z, trim)
        if z == 1:
            for y in range(5, 8):
                put(x, y, z, bars)
            if x != 10:
                put(x, 4, z, 'iron_bars')
for x in (8, 12):
    for z in range(8):
        for y in range(1, 9):
            if z < 5 or y >= 5:
                put(x, y, z, trim if z == 0 else brick)
        if z in (4, 6):
            clear(x, 6, z)
    put(x, 5, 0, lamp)
for x in range(8, 13):
    for z in range(4):
        put(x, 8, z, dark)
    put(x, 8, 0, cap)
for x in range(9, 12):
    for y in (5, 6, 7):
        put(x, y, 7)
door(10, 4, 7)
holes = [(9, 8, 4), (11, 8, 4), (10, 8, 6)]
for p in holes:
    clear(*p)
for y in (1, 2):
    for x, z in [(14, 20), (14, 19), (14, 18), (13, 18), (12, 18), (12, 17)]:
        clear(x, y, z)
door(14, 0, 19)
for x in range(9, 12):
    for z in range(10, 13):
        put(x, 1, z, 'water[level=0]' if (x, z) == (10, 11) else trim)
for x in (9, 11):
    put(x, 2, 11, 'spruce_fence')
    put(x, 3, 11, post)
put(10, 3, 11, lamp)

# Double-height hall with a timber gallery, balustrade and four piers.
for x in range(8, 16):
    for z in range(8, 16):
        if x in (8, 15) or z in (8, 15):
            put(x, 8, z, post)
            put(x, 9, z, 'dark_oak_fence')
            if x in (8, 15) and z in (8, 15):
                for y in range(5, 12):
                    put(x, y, z, post)
                put(x, 11, z, lamp)
# Six chambers open onto a cross passage. Vary the partition on each storey.
rooms = []
for y, split in [(12, 9), (16, 10), (20, 8)]:
    for z, entry in [(split, 11), (split+2, 13)]:
        for x in range(9, 17):
            for h in (1, 2, 3):
                put(x, y+h, z, post if x in (entry-1, entry+1) else wood)
        door(entry, y, z)
    for z in range(4, 17):
        if z == split+1:
            continue
        for h in (1, 2, 3):
            put(8, y+h, z, wood)
    for start, stop in [(4, split), (split+3, 17)]:
        room = {(x, y, z) for x in range(9, 17) for z in range(start, stop)}
        rooms.append(room)
        put(12, y+4, (start+stop)//2, lamp)

# Return stair in the southwest turret. Each landing opens to the east.
flights = []
for i, floor in enumerate(range(0, 24, 4)):
    x, dz, start, face = (4, -1, 16, 'north') if i % 2 == 0 else (6, 1, 11, 'south')
    for z in range(12, 16):
        for h in range(1, 4):
            put(5, floor+h, z, lamp if z == 13 and h == 3 else brick)
            put(7, floor+h, z)
    if floor == 16:
        for h in (1, 2):
            clear(8, floor+h, 16)
    for j in range(1, 5):
        y, z = floor+j, start+dz*j
        for level in range(floor+1, floor+5):
            clear(x, level, z)
        for level in range(floor+1, y):
            put(x, level, z)
        step(x, y, z, face)
        flights.append((x, y, z))
for z in (3, 17):
    for i in range(4):
        for x, direction in ((9-i, 'west'), (11+i, 'east')):
            for y in range(25, 25+i):
                put(x, y, z)
            step(x, 25+i, z, direction)
            flights.append((x, 25+i, z))

palette = sorted(set(blocks.values()))
data = dict(palette=['minecraft:'+k for k in palette],
            blocks=[[*p, palette.index(blocks[p])] for p in sorted(blocks, key=lambda p: p[1])])
path = result/'keep.json'
path.write_text(json.dumps(data, separators=(',', ':')))
data = json.loads(path.read_text())
world = {(x, y, z): data['palette'][idx][10:] for x, y, z, idx in data['blocks']}
assert len(world) == len(data['blocks'])
assert all(0 <= x <= 20 and 0 <= z <= 20 and 0 <= y <= 31 for x, y, z in world)


def walk():
    """Flood with doors opened. Cross each stair along its uphill axis."""
    moves = {(1, 0): 'east', (-1, 0): 'west', (0, 1): 'south', (0, -1): 'north'}

    def free(point):
        return point not in world or world[point].startswith('dark_oak_door')

    def stand(x, y, z):
        k = world.get((x, y, z), '')
        return (k and not k.startswith(('water', 'iron', 'spruce_fence', 'dark_oak_door', 'dark_oak_fence'))
                and free((x, y+1, z)) and free((x, y+2, z)))

    start = (10, 0, 0)
    assert stand(*start)
    seen = {start}
    queue = deque(seen)
    while queue:
        x, y, z = queue.popleft()
        for (dx, dz), direction in moves.items():
            for rise in (-1, 0, 1):
                a, b, c = nxt = x+dx, y+rise, z+dz
                if nxt in seen or not stand(*nxt):
                    continue
                if rise == 1 and (direction not in world[nxt] or not free((x, y+3, z))):
                    continue
                if rise == -1 and (moves[-dx, -dz] not in world[x, y, z] or not free((a, b+3, c))):
                    continue
                if rise == 0 and any('stairs' in world[p] and d not in world[p]
                                     for p, d in [((x, y, z), direction), (nxt, moves[-dx, -dz])]):
                    continue
                seen.add(nxt)
                queue.append(nxt)
    goals = set(flights) | {(10, 0, 9), (14, 0, 20), (10, 4, 7), (11, 4, 11)}
    goals.update((x, 28, z) for x in (3, 17) for z in (3, 17))
    for i in range(4, 17):
        goals.update((x, 24, z) for x, z in [(i, 4), (i, 16), (4, i), (16, i)])
    for i in range(7, 17):
        goals.update((x, 8, z) for x, z in [(i, 7), (i, 16), (7, i), (16, i)]
                     if not (x == 7 and 12 <= z <= 15))
    assert not goals-seen, sorted(goals-seen)
    for room in rooms:
        assert room <= seen, sorted(room-seen)
    for x, y, z in holes:
        assert all((x, h, z) not in world for h in range(5, 9))
        assert (x, y, z+1) in seen
    # Sight along both flanks of the approach from standing eye height.
    for floor in range(0, 24, 4):
        for x in (7, 13):
            assert (x, floor, 4) in seen, (x, floor)
            distance = (12, 30, 20, 30, 39, 50)[floor//4]
            for i in range(441):
                z = 4.4-i/100
                y = floor+2.62-(floor+1.62)*(4.4-z)/(4.4+distance)
                assert (x, int(y), int(z)) not in world, (x, floor, y, z)
    print(len(world), 'blocks,', len(seen), 'reachable cells, room areas', list(map(len, rooms)))


walk()

# Keep the original carving's stone grain independent of the building's masonry.
rng = random.Random(249)
for _ in range(2349):
    rng.randrange(32)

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
colors = {'stone_brick_slab': 'a9a8a0', red: 'af2934', 'dark_oak_door': '713925', 'dark_oak_fence': '68412c', trim: 'c4c1b3', brick: 'a9a8a0', cap: 'dad2b8', dark: '434957',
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
            x, y, z = x, 20-z, 32-y
        elif mode == 'gate':
            if x != 10:
                continue
            x, z = z, 0
        elif mode == 'stair':
            if z != 13:
                continue
            z = 0
        cells[x, y, z] = kind.split('[')[0]
    skew = mode in ('front', 'back')
    dx, dy = (.29*unit, -.21*unit) if skew else (0, 0)
    base = oy+46+unit*(21 if mode == 'top' else 32)+(-20*dy)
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
        if k == 'stone_brick_slab' and mode != 'top':
            b = (t+b)/2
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


title(45, 22, 'THE ROOK     /     21 x 21 x 32', 34)
view(45, 95, '01   Gate', 'front', 16)
view(640, 95, '02   Rear', 'back', 16)
view(1240, 95, '03   Crown', 'top', 23)
view(45, 800, '04   Gate to hall   /   x = 10', 'gate', 16)
view(640, 800, '05   Turret and hall   /   z = 13', 'stair', 16)
title(1240, 800, '06   The token')
sheet.paste(icon.resize((320, 320), 0), (1260, 890), icon.resize((320, 320), 0))
sheet.save(result/'keep.png')


# Floor plans show the first two blocks above each deck and the steps below it.
sheet = Image.new('RGB', (1560, 1160), '#192330')
pen = ImageDraw.Draw(sheet)
title(44, 26, 'THE ROOK     /     Floor plans from the gate side', 32)
title(44, 79, 'Gold steps     /     Blue well     /     Black openings     /     Red doors     /     Gate at top', 20)
for i, name in enumerate(('Cellar and postern', 'Gate and great hall', 'Gallery and murder holes',
                          'West stair and chambers I', 'Chambers II', 'Chambers III')):
    level = i*4
    left, top = 44+510*(i % 3), 142+505*(i//3)
    title(left, top, f'+{level:02}    {name}')
    for x in range(21):
        for z in range(21):
            px, py = left+21*x, top+43+21*z
            tile = world.get((x, level, z), '')
            above = world.get((x, level+1, z), '')
            color = '#846b50' if tile == wood else '#72767a' if tile else '#0c121b'
            if above:
                color = '#c6c3b6'
                if above.startswith('dark_oak_door'):
                    color = '#cb4244'
                elif above.startswith('water'):
                    color = '#4db7eb'
                elif above.endswith('fence'):
                    color = '#483325'
                elif above == lamp:
                    color = '#ffe89f'
            steps = [world.get((x, level+h, z), '') for h in range(4, -4, -1)]
            stair = next((k for k in steps if 'stairs' in k), '')
            if stair and (x in (4, 6) or level <= 4):
                color = '#e7ab4b'
            pen.rectangle((px, py, px+20, py+20), color, '#3b414a')
            if color == '#e7ab4b':
                d = -1 if 'north' in stair else 1
                pen.line([(px+5, py+10-d*3), (px+10, py+10+d*3),
                          (px+15, py+10-d*3)], '#563b25', 2)
sheet.save(result/'floors.png')
