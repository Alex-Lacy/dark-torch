"""
Draws the cut stone and the boards of the Abyss's floors: slabs, bricks, columns and the sign each people carved.
Run after draw_abyss_blocks.py and before draw_gevurah_traps.py. NAMES says which of a floor's pictures the mod uses.
"""
from math import hypot, sin, tau
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/block/abyss"
NAMES = {
    "keter": {"polished": "polished_crownstone", "bricks": "crownstone_bricks", "carved": "chiseled_crownstone",
              "pillar": "crownstone_pillar", "pillar_top": "crownstone_pillar_top", "planks": "crownwood_planks"},
    "chokmah": {"polished": "polished_sagestone", "carved": "chiseled_sagestone", "pillar": "sagestone_pillar",
                "pillar_top": "sagestone_pillar_top", "planks": "starwood_planks"},
    "binah": {"polished": "polished_nightstone", "bricks": "nightstone_bricks", "carved": "chiseled_nightstone",
              "pillar": "nightstone_pillar", "pillar_top": "nightstone_pillar_top", "planks": "ebonwood_planks"},
    "chesed": {"polished": "polished_mercystone", "bricks": "mercystone_bricks", "carved": "chiseled_mercystone",
               "pillar": "mercystone_pillar", "pillar_top": "mercystone_pillar_top", "planks": "mercywood_planks"},
    "gevurah": {"polished": "polished_wrathstone", "carved": "chiseled_wrathstone", "pillar": "wrathstone_pillar",
                "pillar_top": "wrathstone_pillar_top"},
    "tiferet": {"polished": "polished_bethel_stone", "bricks": "bethel_bricks", "pillar": "bethel_pillar",
                "pillar_top": "bethel_pillar_top", "planks": "heartwood_planks"},
    "netzach": {"polished": "polished_travertine", "bricks": "travertine_bricks", "pillar": "travertine_pillar",
                "pillar_top": "travertine_pillar_top", "planks": "laurelwood_planks"},
    "yesod": {},
}
FLOORS = {
    "keter": ("948e7e a8a292 bcb7a8 c8c3b5", "a39a85 cfc7b4 ece7db"),
    "chokmah": ("3d4549 535b60 697276 79827f", "6f7477 9a9fa0 c0c3c2"),
    "binah": ("1b1f26 373c47 4e5765 6c7889", "131318 2b2b33 535362"),
    "chesed": ("394552 586775 758694 9db0bf", "4e6272 90a5b2 d3e0e5"),
    "gevurah": ("3f1311 63211c 81322a 9c4a3e", "171212 6f2d23 a8543f"),
    "tiferet": ("ad9463 ceb88a e2d0a8 efe2c1", "4d2f16 c79346 e9c37a"),
    "netzach": ("6a7262 868e7b 9ca490 b2b8a4", "3a3f35 8a917b b1b69f"),
    "yesod": ("3f3560 4f4372 615385 6f6195", ""),
}

# Incisions, read left to right in ten-pixel squares.
SIGNS = {
    "keter": """
....##....
....##....
#...##...#
##.####.##
.###..###.
.##....##.
.########.
..........
..######..
..........""",
    "chokmah": """
....##....
..######..
.##.##.##.
.#..##..#.
####..####
####..####
.#..##..#.
.##.##.##.
..######..
....##....""",
    "binah": """
....##....
...####...
..##..##..
..#....#..
..#.##.#..
..#.##.#..
..#....#..
.########.
..........
###.##.###""",
    "chesed": """
....##....
...#..#...
...#..#...
#..#..#..#
###.##.###
#..####..#
.#..##..#.
..######..
..........
.###..###.""",
    "gevurah": """
....##....
...###....
...###....
...###....
...###....
#..###..#.
#########.
....#.....
....#.....
...###....""",
    "tiferet": """
....##....
.#..##..#.
..#....#..
....##....
##.####.##
##.####.##
....##....
..#....#..
.#..##..#.
....##....""",
    "netzach": """
....###...
...##.#...
...###..##
##..#..###
###.#.##..
..###.#...
#...###...
###.#...##
..#####...
....#.....""",
    "yesod": """
...####...
..###.....
.###....#.
###....###
###.....#.
###.......
.###.....#
..###...##
...######.
.....##...""",
}


def palette(spec):
    stops = [bytes.fromhex(h) for h in spec.split()]
    result = []
    for i in range(16):
        j, f = divmod(i * (len(stops) - 1), 15)
        result.append(tuple(round(a + (b-a)*f/15)
                            for a, b in zip(stops[j], stops[min(j+1, len(stops)-1)])))
    return result


def field(rng, w, h):
    # Interpolate on a torus so the outside pixels have real neighbours.
    values = [[rng.uniform(-1, 1) for _ in range(w)] for _ in range(h)]

    def sample(x, y):
        i, u = divmod(x*w, 16)
        j, v = divmod(y*h, 16)
        return sum(values[int(j+b) % h][int(i+a) % w] * p*q/256
                   for a, p in enumerate((16-u, u)) for b, q in enumerate((16-v, v)))
    return sample


def draw(name, index):
    stone, timber = FLOORS[name]
    rng = Random(name)

    def save(block, pixel, spec=stone):
        colors = palette(spec)
        im = Image.new("RGB", (16, 16))
        im.putdata([colors[max(0, min(15, round(pixel(x, y))))]
                    for y in range(16) for x in range(16)])
        if block in NAMES[name]:
            im.save(OUT / (NAMES[name][block] + ".png"))

    coarse = field(rng, *[(4, 6), (4, 8), (5, 4), (4, 7), (7, 4), (3, 7), (6, 6), (5, 5)][index])
    fine = field(rng, 10, 10)
    # Small clusters of mineral chips. Mix horizontal and vertical
    # neighbours without carrying a vein across the entire tile.
    chips = Random("chips-" + name)
    dust = [[chips.uniform(-1, 1) for _ in range(16)] for _ in range(16)]
    bias = [.7, .65, .45, .55, .35, .78, .5, .5][index]

    def rock(x, y):
        across = dust[y][x-1] + dust[y][(x+1) % 16]
        down = dust[y-1][x] + dust[(y+1) % 16][x]
        shade = dust[y][x] + bias*across + (1-bias)*down
        strength = [1.85, 1.7, 1.22, 1.27, 1.55, 1.6, 1.75, 1.9][index]
        local = sum(dust[(y+j) % 16][(x+i) % 16]
                    for j in range(-2, 3) for i in range(-2, 3)) / 25
        return 8 + (shade - 1.55*local)*strength*.84 + coarse(x, y)*.5

    save("rock", rock)

    # Courses are (height, horizontal offset, widths). The last stone
    # wraps to meet the first across the block boundary.
    courses = [
        [(8, 0, [16]), (8, 8, [16])],
        [(6, 0, [10, 6]), (4, 5, [16]), (6, 8, [10, 6])],
        [(13, 0, [8, 8]), (3, 4, [16])],
        [(8, 0, [16]), (8, 8, [16])],
        [(5, 0, [8, 8]), (5, 4, [8, 8]), (6, 1, [11, 5])],
        [(10, 0, [16]), (3, 5, [16]), (3, 11, [16])],
        [(6, 0, [6, 10]), (5, 3, [9, 7]), (5, 8, [5, 6, 5])],
        [(8, 0, [16]), (8, 8, [16])],
    ][index]

    def mason(x, y):
        if name == "chesed":
            y -= [0, 1, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3, 2, 2, 1, 0][x % 16]
        if name == "yesod":
            y += [0, 0, 2, 2, 4, 4, 6, 6, 6, 6, 4, 4, 2, 2, 0, 0][x % 16]
        if name == "netzach":
            # Dry-laid garden wall, with two tall stones bridging courses.
            for i, (left, top, w, h) in enumerate((
                (0, 0, 10, 6), (10, 0, 6, 10), (0, 6, 5, 10),
                (5, 6, 5, 4), (5, 10, 11, 6)
            )):
                if left <= x < left+w and top <= y < top+h:
                    return i, 0, x-left, y-top, w, h
        y %= 16
        for row, (h, offset, widths) in enumerate(courses):
            if y < h:
                u = (x-offset) % 16
                for col, w in enumerate(widths):
                    if u < w:
                        return row, col, u, y, w, h
                    u -= w
            y -= h

    def fleck(x, y):
        return fine(x, y)*1.6 + rng.uniform(-.7, .7)

    def bricks(x, y):
        row, col, u, v, w, h = mason(x, y)
        tone = 8 + ((row*2+col*3+index) % 5-2)*.75
        if name == "yesod" and v == 1 and x in (2, 4, 6, 9, 11, 13):
            tone = 2
        elif u == 0 or v == 0:
            tone = 1
        elif name == "chokmah" and h == 6 and u in (2, w-2) and v == 3:
            tone = 2
        elif name == "binah" and h == 13:
            # Pointed arch above each recessed funerary slab.
            arch = v - abs(u-4)
            if arch < 1:
                tone = 4
            elif arch == 1 or u == 1:
                tone = 12
            elif arch == 2 or u == 6 or v == 11:
                tone = 5
            elif v == 12:
                tone = 10
        elif name == "netzach" and min(u, w-u) == min(v, h-v) == 1:
            tone = 5
        elif v == 1 or u == 1:
            tone += 3
        elif v == h-1 or u == w-1:
            tone -= 2
        return tone + fleck(x, y)

    save("bricks", bricks)
    def distance(x):
        return min(x, 15-x)

    def polished(x, y):
        a, b = sorted((distance(x), distance(y)))
        bevel = 1 if min(x, y) == a else -1
        tone = 9 + round(coarse(x+y, y)*1.4)
        if a == 0:
            tone += bevel*2
        if name in ("chokmah", "tiferet") and a+b <= 3:
            tone = [5, 8, 12, 6][a+b]
        elif name in ("binah", "yesod") and a == 1:
            tone -= 1.5
        elif name == "chesed" and a+b == 4:
            tone += 2
        return tone + fleck(x, y)*.55

    save("polished", polished)
    sign = SIGNS[name].strip().splitlines()

    def cut(x, y):
        return 3 <= x <= 12 and 3 <= y <= 12 and sign[y-3][x-3] == "#"

    def carved(x, y):
        edge = min(distance(x), distance(y))
        if edge < 2:
            tone = 4 if edge == 0 else 13
        elif cut(x, y):
            tone = 0 if not cut(x, y-1) else 3
        elif cut(x, y-1) or cut(x-1, y):
            tone = 15
        else:
            tone = 9
        return tone + fleck(x, y)*.65

    save("carved", carved)
    # Half-profiles from the edge of the shaft to its centre.
    profile = [
        [4, 11, 13, 6, 9, 12, 6, 9],
        [3, 12, 8, 4, 11, 10, 8, 8],
        [3, 6, 10, 12, 4, 5, 7, 8],
        [4, 8, 13, 10, 6, 11, 13, 6],
        [2, 12, 5, 9, 10, 11, 12, 5],
        [5, 13, 8, 12, 5, 9, 13, 7],
        [4, 9, 11, 10, 7, 8, 11, 10],
        [4, 6, 12, 9, 4, 12, 9, 6],
    ][index]

    def shaft(x, y):
        d = distance(x)
        if name == "netzach" and (x + y//2) % 8 in (0, 1):
            return 5 + fleck(x, y)
        tone = profile[d] + (1 if x < 8 else -1)
        if name == "chokmah" and y in (0, 1, 2):
            tone = (3, 13, 7)[y] if d != 2 else 4
        if name == "yesod" and 5 <= y <= 10 and d >= 5:
            tone = (4, 14, 6, 3, 11, 7)[y-5]
        return tone + fleck(x, y)

    def capital(x, y):
        a, b = distance(x), distance(y)
        d = min(a, b)
        if name in ("chesed", "binah", "tiferet"):
            d = max(0, min(d, (a+b-2)//2))
        elif name == "yesod":
            d = (a+b)//2
        return profile[d] + fleck(x, y)

    save("pillar", shaft)
    save("pillar_top", capital)
    if not timber:
        return

    # Draw staggered bark scales, then break up their edges with grain.
    bark = Image.new("L", (16, 16), 5)
    pen = ImageDraw.Draw(bark)
    width = [4, 2, 4, 4, 4, 4, 4][index]
    for x in range(0, 16, width):
        y = rng.randrange(16)
        for length in (6, 4, 6):
            shade = rng.randint(4, 9)
            for j in range(length):
                u = x + (j == 0) - (j == length-1)
                v = (y+j) % 16
                for k in range(width):
                    pen.point(((u+k) % 16, v), [2, shade+2, shade, shade][k])
            y += length

    def log(x, y):
        if name in ("keter", "chokmah"):
            if fine(x, y) < -.61 and coarse(x, y) < .1:
                return 4
            return 11 + coarse(x, y)*2 + fleck(x, y)
        shift = round(sin(y*tau/16)) if name in ("netzach", "chesed") else 0
        scale = bark.getpixel(((x+shift) % 16, y))
        return 5 + (scale-5)*.7 + fleck(x, y)

    save("log", log, timber)
    grain = field(rng, 12, 3)

    def stripped(x, y):
        u = x + .8*sin(y*tau/16 + index)
        return 10 + round(grain(u, y)*3) + fleck(x, y)*.55

    save("stripped", stripped, timber)

    def end(x, y, peeled):
        a, b = abs(x-7.5), abs(y-7.5)
        if not peeled and (max(a, b) > 6 or a+b >= 12):
            return bark.getpixel((x, y))/2 + (5 if index < 2 else 0)
        a, b = abs(x-7-index%3), abs(y-7-index%2)
        r = max(a, b)*.7 + hypot(a, b)*.3 if index % 2 else hypot(a, b)
        band = round(r + coarse(x, y)*.48)
        return (6, 12, 10)[band % 3] + fleck(x, y)*.7

    save("log_top", lambda x, y: end(x, y, False), timber)
    save("stripped_top", lambda x, y: end(x, y, True), timber)
    heights = [(5, 6, 5), (4,)*4, (8, 8), (6, 4, 6), (4,)*4, (5, 5, 6), (6, 5, 5)][index]

    def planks(x, y):
        v = y
        for row, h in enumerate(heights):
            if v < h:
                break
            v -= h
        u = (x + row*7 + index*3) % 16
        tone = 9 + (row % 3-1)*.8 + grain(y, x)*3
        if not v or (not u and row % 2 == 0):
            tone = 3
        elif v == 1:
            tone += 2
        elif v == h-1:
            tone -= 1
        return tone + fleck(x, y)*.65

    save("planks", planks, timber)


MARAH = "112423 254843 3c7166 63a897"


def recoloured(source, colours, name):
    """The same stones in another rock."""
    with Image.open(OUT / (source + ".png")) as im:
        im = im.convert("RGB")
    turn = dict(zip(palette(FLOORS["binah"][0]), palette(colours)))
    im.putdata([turn[p] for p in im.getdata()])
    im.save(OUT / (name + ".png"))


def worn(source, name, marks):
    """marks: a colour, and the pixels it goes on."""
    with Image.open(OUT / (source + ".png")) as im:
        im = im.convert("RGB")
    for colour, spots in marks:
        for x, y in spots:
            im.putpixel((x, y), tuple(bytes.fromhex(colour)))
    im.save(OUT / (name + ".png"))


def variants():
    recoloured("nightstone_bricks", MARAH, "marahstone_bricks")
    recoloured("polished_nightstone", "0c1a1a 1a3230 274b46 39655d", "dark_marahstone")
    worn("nightstone_bricks", "cracked_nightstone_bricks", [
        ("14171d", [(2, 3), (3, 4), (3, 5), (4, 6), (4, 7), (5, 8), (12, 12), (11, 11), (11, 10), (10, 9), (11, 8), (12, 7), (9, 9), (13, 6)]),
        ("6c7889", [(3, 3), (4, 5), (5, 7), (12, 11), (12, 10), (11, 9)])])
    worn("mercystone_bricks", "mossy_mercystone_bricks", [
        ("20524f", [(0, 8), (1, 8), (2, 9), (5, 7), (6, 7), (7, 8), (11, 15), (12, 15), (13, 0), (14, 1), (3, 15), (4, 0), (9, 14), (15, 7)]),
        ("2c6b63", [(1, 9), (2, 10), (6, 8), (7, 9), (12, 0), (13, 1), (13, 2), (4, 1), (0, 9), (15, 8), (10, 15), (3, 0)]),
        ("3f877a", [(1, 10), (6, 9), (13, 3), (0, 10), (12, 1), (4, 2)]),
        ("c9f2e8", [(6, 10), (1, 11), (13, 4)])])


if __name__ == "__main__":
    for number, floor in enumerate(FLOORS):
        draw(floor, number)
    variants()
