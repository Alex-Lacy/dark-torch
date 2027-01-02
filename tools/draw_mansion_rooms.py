"""Build Many Mansions assets and export the rooms to ../result/rooms.

Requires Pillow. Coordinates increase east, up and south. Adjacent rooms
share a wall at a stride of 16. Clear the two matching seals on connection.
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/darktorch'
ROOMS = ROOT.parent / 'result/rooms'
NAMES = 'hall store forge library garden rain upside_down'.split()
SEAL = 'smooth_stone'
DIRECTIONS = ['south', 'west', 'north', 'east']


def turn(x, z, quarter):
    for _ in range(quarter):
        x, z = 16 - z, x
    return x, z


def room(name):
    blocks = {}
    rng = random.Random(name)

    def put(x, y, z, state, q=0):
        x, z = turn(x, z, q)
        blocks[x, y, z] = state

    def column(x, z, lo, hi, state, q=0):
        for y in range(lo, hi+1):
            put(x, y, z, state, q)

    def pendant(x, z, bottom, roof):
        column(x, z, bottom+1, roof-1, 'iron_chain[axis=y]')
        put(x, bottom, z, 'lantern[hanging=true]')

    # Unbroken outer shell. Keep the border identical on every rotation.
    floor = dict(hall='oak_planks', store='mud_bricks', forge='blackstone',
                 library='dark_oak_planks', garden='moss_block', rain='prismarine',
                 upside_down='moss_block')[name]
    for x in range(17):
        for z in range(17):
            d = min(x, z, 16-x, 16-z)
            if d == 0:
                column(x, z, 0, 10, 'stone_bricks')
                if x in (3, 6, 10, 13) or z in (3, 6, 10, 13):
                    column(x, z, 1, 8, 'stripped_dark_oak_log')
                for y in (5, 9):
                    put(x, y, z, 'spruce_planks')
                continue
            tile = floor
            if name == 'forge':
                tile = 'polished_blackstone' if x % 4 == 0 or z % 4 == 0 else floor
            if name == 'garden' and (abs(x-8)<2 or abs(z-8)<2):
                tile = rng.choice(['packed_mud', 'mud_bricks'])
            if name == 'hall' and x in (5, 11):
                tile = 'dark_oak_planks'
            if name == 'store' and (x == 8 or z == 8):
                tile = 'packed_mud'
            if d == 1:
                tile = 'polished_andesite'
            put(x, 0, z, tile)
            put(x, 10, z, 'spruce_planks')
            if name == 'garden':
                put(x, 10, z, 'sea_lantern')
                put(x, 9, z, 'light_blue_stained_glass')
            elif name == 'hall':
                h = min(10, 7 + d)
                column(x, z, h, 10, 'oak_planks')
                if x in (5, 11) or z in (5, 11):
                    put(x, h-1, z, 'dark_oak_planks')
            elif name == 'store':
                # A shallow barrel vault, reinforced with transverse arches.
                h = min(7, 4 + min(x, 16-x))
                column(x, z, h, 10, 'dripstone_block')
                if z in (5, 11):
                    put(x, h-1, z, 'polished_granite')
            elif name == 'forge':
                column(x, z, 9, 10, 'polished_blackstone_bricks')
                if x in (4, 12) or z in (4, 12):
                    put(x, 8, z, 'polished_basalt[axis=x]')
            elif name == 'library':
                put(x, 9, z, 'spruce_planks')
                put(x, 8, z, 'dark_oak_planks' if x in (4, 12) else 'spruce_planks')
                if z in (4, 12):
                    put(x, 7, z, 'stripped_spruce_log[axis=x]')

    for q, facing in enumerate(DIRECTIONS):
        for x in range(7, 10):
            column(x, 0, 1, 4, SEAL, q)
            put(x, 5, 0, 'chiseled_stone_bricks' if x == 8 else 'polished_tuff', q)
        for x, side in [(6, 1), (10, -1)]:
            column(x, 1, 1, 3, 'tuff_bricks', q)
            put(x, 4, 1, 'chiseled_tuff_bricks', q)
            put(x+side, 5, 1, f'tuff_brick_stairs[half=top,facing={DIRECTIONS[(q+side)%4]}]', q)
            put(x, 5, 1, 'polished_tuff', q)
            put(x, 2, 2, f'wall_torch[facing={facing}]', q)
        put(8, 6, 1, 'chiseled_tuff', q)
        # Lining stops at the jambs. Neighbours still share the same shell.
        if name in ('hall', 'forge', 'store'):
            for x in range(1, 16):
                for y in range(1, 9):
                    if 6 <= x <= 10 and y <= 6:
                        if y < 6 or x == 8:
                            continue
                    if name == 'hall':
                        material = 'stripped_oak_log' if x % 3 else 'dark_oak_log'
                        if y in (1, 4, 7):
                            material = 'stripped_dark_oak_log[axis=x]'
                    elif name == 'forge':
                        material = 'polished_basalt' if x % 4 == 1 else 'blackstone'
                        if y == 4:
                            material = 'polished_blackstone_bricks'
                    else:
                        material = rng.choice(['granite', 'dripstone_block', 'dripstone_block'])
                    put(x, y, 1, material, q)
        if name in ('forge', 'library', 'garden'):
            pendant(*turn(4, 4, q), 5, 9 if name == 'garden' else 7)

    if name == 'hall':
        for x in range(1, 6):
            column(x, 1, 1, 5, 'bricks')
            put(x, 0, 3, 'bricks')
            put(x, 3, 2, 'bricks')
            put(x, 4, 2, 'polished_andesite')
            if x in (1, 5):
                column(x, 2, 1, 2, 'bricks')
            else:
                put(x, 1, 2, 'campfire[lit=true]')
        put(3, 5, 2, 'lantern')
        # East gallery, with a break in the rail for the ladder.
        for z in range(3, 14):
            for x in (13, 14):
                put(x, 5, z, 'dark_oak_planks')
                if z in (3, 13) or (x == 13 and z != 11):
                    links = []
                    if x == 13 and z not in (3, 12):
                        links.append('north=true')
                    if x == 13 and z not in (10, 13):
                        links.append('south=true')
                    if z in (3, 13):
                        links.append('east=true' if x == 13 else 'west=true')
                    put(x, 6, z, 'oak_fence[' + ','.join(links) + ']')
            if z in (4, 12):
                column(13, z, 1, 4, 'dark_oak_log')
                put(13, 7, z, 'lantern')
        column(13, 11, 1, 4, 'stripped_oak_log')
        column(12, 11, 1, 5, 'ladder[facing=west]')
        for x in (5, 11):
            for z in (5, 11):
                pendant(x, z, 5, 9)
        for x in range(6, 11):
            for z in range(4, 13):
                border = x in (6, 10) or z in (4, 12)
                put(x, 1, z, 'orange_carpet' if border else 'red_carpet')
        # Return door in the south wall's inner lining, beside its expansion bay.
        for x in range(2, 5):
            column(x, 15, 1, 3, 'spruce_planks')
        for y, half in enumerate(('lower', 'upper'), 1):
            put(3, y, 15, f'spruce_door[half={half},facing=south]')
        put(3, 4, 15, 'lantern')
        for z in range(5, 8):
            put(3, 1, z, 'spruce_stairs[facing=east]')
        put(12, 1, 3, 'barrel[facing=up]')
        put(12, 2, 3, 'lantern')
    elif name == 'store':
        for q in range(4):
            pendant(*turn(5, 5, q), 4, 6)
            # Cured joints on the rafters, with pale bone tips.
            for x in ((2, 3) if q % 2 else (2,)):
                put(x, 6, 4, 'iron_chain', q)
                put(x, 5, 4, 'red_nether_brick_wall', q)
                put(x, 4, 4, 'red_terracotta', q)
                put(x, 3, 4, 'end_rod[facing=down]', q)
            for x in range(1, 6):
                height = rng.randrange(2, 5)
                column(x, 1, 1, height, f'barrel[facing={DIRECTIONS[q]}]', q)
                put(x, height+1, 1, 'spruce_slab', q)
            for z in range(2, 5):
                column(1, z, 1, 2, 'hay_block', q)
            column(2, 2, 1, 2, 'barrel[facing=up]', q)
            put(2, 1, 3, 'composter[level=3]', q)
            put(3, 1, 2, 'crafting_table', q)
    elif name == 'forge':
        # Copper lip, stepped smoke hood and a basalt flue.
        for x in range(1, 6):
            for z in (2, 3):
                put(x, 3, z, 'cut_copper')
                put(x, 4, z, 'polished_blackstone_bricks')
            if x in (1, 5):
                column(x, 2, 1, 2, 'polished_basalt')
            else:
                put(x, 1, 2, 'polished_blackstone_bricks')
                put(x, 2, 2, 'blast_furnace[facing=south,lit=true]')
                put(x, 5, 2, 'blackstone')
        column(3, 2, 6, 8, 'polished_basalt')
        for x in range(10, 14):
            for z in range(6, 10):
                put(x, 0, z, 'shroomlight' if (x+z) % 3 == 0 else 'magma_block')
                put(x, 1, z, 'copper_grate')
        for q in range(4):
            put(4, 1, 4, 'anvil', q)
            put(2, 1, 5, 'water_cauldron[level=3]', q)
            put(5, 1, 4, 'smithing_table', q)
    elif name == 'library':
        for q in range(4):
            for x in range(1, 6):
                for a, b in [(x, 1), (1, x), (x, 5)]:
                    column(a, b, 1, 5 if b != 5 else 3, 'bookshelf', q)
                    put(a, 6 if b != 5 else 4, b, 'dark_oak_slab', q)
            put(4, 1, 3, 'lectern', q)
            put(2, 1, 2, 'ochre_froglight', q)
            for x in range(6, 11):
                put(x, 1, 6, 'green_carpet', q)
    elif name == 'garden':
        for q, crop in enumerate(('wheat', 'carrots', 'potatoes', 'beetroots')):
            for x in range(2, 6):
                for z in range(2, 6):
                    if (x, z) == (3, 3):
                        put(x, 0, z, 'oak_slab[waterlogged=true]', q)
                    else:
                        put(x, 0, z, 'farmland[moisture=7]', q)
                        put(x, 1, z, crop + ('[age=3]' if q == 3 else '[age=7]'), q)
            for x in range(1, 6):
                put(1, 1, x, 'flowering_azalea_leaves[persistent=true]', q)
                put(x, 1, 1, 'flowering_azalea_leaves[persistent=true]', q)
    elif name == 'rain':
        for x in range(4, 13):
            for z in range(4, 13):
                if x in (4, 12) or z in (4, 12):
                    put(x, 1, z, 'dark_prismarine')
                    put(x, 8, z, 'oxidized_copper')
                else:
                    put(x, 1, z, 'water')
                    # Water over grating, with solid crossbars for natural drips.
                    bar = x % 2 and z % 2
                    put(x, 8, z, 'prismarine_bricks' if bar else 'oxidized_copper_grate')
                    put(x, 9, z, 'water' if bar else 'sea_lantern')
                    if bar:
                        put(x, 7, z, 'pointed_dripstone[vertical_direction=down,thickness=tip]')
        for q in range(4):
            pendant(*turn(3, 3, q), 4, 10)
    else:
        # A cross of garden paths beneath the reflected parlour.
        for x in range(1, 16):
            for z in range(1, 16):
                if abs(x-8) <= 1 or abs(z-8) <= 1:
                    put(x, 0, z, rng.choice(['andesite', 'packed_mud', 'mud_bricks']))
                column(x, z, 9, 10, 'spruce_planks')
                if 4 <= x <= 12 and 4 <= z <= 12:
                    edge = min(x, z, 16-x, 16-z)
                    put(x, 9, z, ['red_wool', 'yellow_wool', 'red_wool'][min(2, edge-4)])
                if x in (2, 14) and 4 <= z <= 12:
                    put(x, 9, z, 'green_wool')
        for q in range(4):
            for x in range(2, 6):
                column(1, x, 6, 8, 'bookshelf', q)
                put(x, 1, 1, 'flowering_azalea_leaves[persistent=true]', q)
            put(6, 1, 3, 'dark_oak_fence', q)
            put(6, 2, 3, 'lantern', q)
            # Four upright chandeliers with branching arms.
            column(5, 5, 1, 4, 'iron_chain', q)
            put(5, 3, 5, 'gold_block', q)
            put(5, 5, 5, 'lantern', q)
            for x, z in ((4, 5), (6, 5), (5, 4), (5, 6)):
                toward = {(4, 5): 3, (6, 5): 1, (5, 4): 0, (5, 6): 2}
                side = DIRECTIONS[(toward[x, z] + q) % 4]
                put(x, 3, z, f'dark_oak_fence[{side}=true]', q)
                put(x, 4, z, 'lantern', q)
        # The mantel faces down. A bank of coals stays in the firebox.
        for x in range(1, 6):
            column(x, 1, 5, 8, 'bricks')
            put(x, 5, 2, 'dark_oak_planks')
            if x in (1, 5):
                column(x, 2, 6, 8, 'bricks')
            else:
                put(x, 8, 2, 'shroomlight')
                put(x, 7, 2, 'magma_block')
        for x in range(6, 11):
            for z in range(6, 9):
                put(x, 6, z, 'oak_slab[type=top]')
                if x in (6, 10) and z in (6, 8):
                    column(x, z, 7, 8, 'dark_oak_fence')
        put(8, 6, 7, 'oak_planks')
        put(8, 5, 7, 'lantern[hanging=true]')
        for x in range(6, 11):
            put(x, 8, 10, 'spruce_stairs[half=top,facing=south]')
            put(x, 7, 11, 'red_wool')
            put(x, 8, 11, 'red_wool')
        for x in (5, 11):
            column(x, 10, 7, 8, 'spruce_planks')

    # Light boxes stay inside the shared wall. Each pair has its own sky.
    skies = dict(hall=('orange', 'cyan'), store=('yellow', 'lime'),
                 forge=('red', 'blue'), garden=('pink', 'yellow'),
                 library=('purple', 'orange'), rain=('cyan', 'magenta'),
                 upside_down=('lime', 'pink'))
    low = 4 if name == 'store' else 6
    starts = (5, 10) if name == 'upside_down' else (4, 11)
    for start, color in zip(starts, skies[name]):
        for x in (start, start+1):
            for y in (low, low+1):
                put(x, y, 1, 'sea_lantern')
                put(x, y, 2, color+'_stained_glass')

    palette = sorted(set(blocks.values()))
    return dict(palette=['minecraft:'+s for s in palette],
                blocks=[[*pos, palette.index(s)] for pos, s in sorted(blocks.items())])


def door():
    # One atlas. Paint long grain across the split, then slice by block.
    atlas = Image.new('RGB', (64, 64), '#281e20')
    rng = random.Random(81)
    ramps = {
        'oak': '291e20 47302a 674432 83573b a77950 c89b68',
        'paint': '182126 233436 305151 436969 688980 98a58c',
        'iron': '15151b 27242a 393337 514643 76614e 977750',
        'brass': '3e2721 724328 a76c33 ce9143 edbd65 ffdf8e',
        'light': 'ee812b ff9e32 ffbc46 ffdf71 fff4b3 fffade',
    }
    patches = {}
    for i, (material, ramp) in enumerate(ramps.items()):
        colors = ['#'+c for c in ramp.split()]
        left = i*12
        patches[material] = left
        for x in range(12):
            shade = 3
            for y in range(32):
                if y == 0 or rng.random() < .19:
                    shade = rng.choice([2, 3, 3, 4])
                v = shade
                if material in ('oak', 'paint'):
                    v += [1, 0, 0, -2][x % 4]
                    if y > 26:
                        v -= 1
                elif material == 'light':
                    v = 5 - abs(x-2) - y//2
                else:
                    v += 1 if y == 0 else -1
                atlas.putpixel((left+x, y), tuple(bytes.fromhex(colors[max(0, min(v, 5))][1:])))
    for x, y, length in ((2, 17, 3), (5, 7, 2), (9, 23, 4), (6, 30, 2), (1, 28, 3)):
        for j in range(length):
            atlas.putpixel((12+x, y+j), atlas.getpixel((x, y+j)))

    for opened in (False, True):
        halves = [[], []]

        def box(a, b, material, leaf=False):
            x, y, z = a
            X, Y, Z = b
            for half, bottom in enumerate((0, 16)):
                lo, hi = max(bottom, y), min(bottom+16, Y)
                if hi <= lo:
                    continue
                faces = {}
                sides = ['south', 'west', 'north', 'east', 'up', 'down']
                for i, side in enumerate(sides):
                    if (side == 'up' and hi < Y) or (side == 'down' and lo > y):
                        continue
                    u = patches[material]
                    v = 32-hi if material in ('paint', 'oak') else Y-hi
                    w = Z-z if i in (1, 3) else X-x
                    h = Z-z if i >= 4 else hi-lo
                    if w > 12:
                        w = 12
                    if leaf and opened and i < 4:
                        side = sides[(i+1) % 4]
                    faces[side] = dict(texture='#all', uv=[t/4 for t in (u, v, u+w, v+h)])
                start, end = [x, lo-bottom, z], [X, hi-bottom, Z]
                if leaf and opened:
                    start, end = [7-Z, lo-bottom, x+1], [7-z, hi-bottom, X+1]
                element = {'from': start, 'to': end, 'faces': faces}
                if material == 'light':
                    element.update(light_emission=15, shade=False)
                halves[half].append(element)

        for x in (0, 14):
            box((x, 3, 2), (x+2, 29, 6), 'oak')
            box((x, 0, 1.5), (x+2, 3, 6.5), 'iron')
        box((0, 29, 2), (16, 31, 6), 'oak')
        box((0, 31, 1), (16, 32, 7), 'iron')
        box((7, 30, 6), (9, 31, 10), 'iron')
        box((5, 29, 6), (11, 30, 11), 'iron')
        box((6, 25, 6.5), (10, 29, 10.5), 'light')
        box((5.5, 24, 6), (10.5, 25, 11), 'brass')
        for x in (6, 9.5):
            box((x, 25, 10.5), (x+.5, 29, 11), 'iron')
        box((2, 0, 3), (14, 29, 5), 'paint', True)
        for y in (4, 23):
            box((5, y, 5), (11, y+2, 5.5), 'iron', True)
            for x in (6, 9):
                box((x, y+.5, 5.5), (x+1, y+1.5, 5.8), 'brass', True)
        box((11, 11, 5), (13, 15, 5.5), 'iron', True)
        box((11, 12.5, 5.5), (13, 14.5, 7), 'brass', True)
        for label, elements in zip(('lower', 'upper'), halves):
            stem = 'many_mansions_'+label+('_open' if opened else '')
            model = dict(textures=dict(all='darktorch:block/many_mansions', particle='#all'),
                         elements=elements)
            (ASSETS/'models/block'/f'{stem}.json').write_text(json.dumps(model, indent=1)+'\n')
    atlas.save(ASSETS/'textures/block/many_mansions.png')

    icon = Image.new('RGBA', (16, 16))
    ink = dict(zip('#wWbBtgGsLFa', '211a20 694631 b48352 3d2b29 946031 243337 406260 729283 4e4141 fff9bd ffc34a e28732'.split()))
    for y, row in enumerate([
        '......####......',
        '..#####BB#####..',
        '..#WWBaFFaBww#..',
        '..#Wb#FLLF#bw#..',
        '..#W#taFFag#w#..',
        '..#W#stgggt#w#..',
        '..#w###stgt#w#..',
        '..#W#GtgGgt#w#..',
        '..#w#gtggtB#w#..',
        '..#w#gtggFL#w#..',
        '..#w#gttgtB#b#..',
        '..#w###stgt#w#..',
        '..#w#gtggtt#b#..',
        '..#s#tttttt#s#..',
        '..###aFFFFa###..',
        '.....######.....',
    ]):
        for x, c in enumerate(row):
            if c != '.':
                icon.putpixel((x, y), (*bytes.fromhex(ink[c]), 255))
    icon.save(ASSETS/'textures/item/many_mansions.png')


if __name__ == '__main__':
    ROOMS.mkdir(parents=True, exist_ok=True)
    for name in NAMES:
        (ROOMS/f'{name}.json').write_text(json.dumps(room(name), separators=(',', ':'))+'\n')
    door()
