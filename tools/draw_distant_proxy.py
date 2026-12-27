"""Draw the Distant Proxy's five stages with Pillow."""
from pathlib import Path

from PIL import Image, ImageColor

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")

# Unfolded right, front, left, back. Each number is the first stage
# without that plate. A few anchors survive even the last fracture.
HEAD = """
22222222 22224444 44444443 33333333
22222222 22224444 44444433 33333322
22222211 22223444 44443333 33332222
22221111 22222224 44433333 33222222
22111111 22222222 44333333 22222222
11111111 12222222 23333333 22222211
11111111 11222223 33333333 22221111
11111111 11122333 33333332 22111111
"""
BODY = """
1111 11111133 3333 33311111
1111 11111333 3333 33111111
1111 11111333 3333 31111111
1111 11111133 3333 31111111
1111 11111113 3333 31111111
1111 11111111 1333 11111111
1111 11111112 2221 21111111
2111 11111122 2222 22111111
2222 11112222 4422 22221111
2221 11222222 4444 22222211
2222 22222222 4444 22222222
2222 22222222 4444 22222222
"""
RIGHT_ARM = """
1111 1111 1111 1111
1111 1111 1111 1111
1111 1111 1111 1111
1111 1111 1111 1111
1111 1111 1111 1111
1111 1111 1111 1111
1111 1111 1111 1111
1111 1112 2221 1111
2111 1122 2222 2111
4222 2222 2442 2222
4442 2224 4444 2224
4444 2244 4444 4244
"""
LEFT_ARM = """
3333 3333 3333 3333
3333 3333 3333 3333
3333 3333 3333 3333
3333 3334 4433 3333
2333 3344 4443 3332
2233 3444 4444 3322
2223 4444 4444 4222
2224 4444 4444 4422
2444 4444 4444 4442
4444 4445 5444 4444
4444 4455 5544 4444
4444 4555 5554 4444
"""
RIGHT_LEG = """
2222 2222 2222 2222
2222 2222 2222 2222
2222 2222 2222 2222
2222 2222 2222 2222
2222 2222 2222 2222
2222 3222 3322 3333
2222 3333 3333 3333
2222 3333 3333 3333
3333 3333 3333 3333
4333 3334 4433 3334
4443 3344 4444 3344
4444 4444 4444 4444
"""
LEFT_LEG = """
3344 4444 4444 4444
3334 4444 4444 4443
3333 4444 4444 4433
3333 3444 4444 4333
3333 3344 4444 3333
3333 3334 4443 3333
3333 3333 4433 3333
4333 3333 3333 3344
4443 3333 3333 3444
4444 4333 3334 4444
4444 4433 3344 4444
4444 4444 4444 4444
"""

# Base and outer UV origins, width, depth and fracture pattern.
BOXES = [
    ((0, 0), (32, 0), 8, 8, HEAD),
    ((16, 16), (16, 32), 8, 4, BODY),
    ((40, 16), (40, 32), 4, 4, RIGHT_ARM),
    ((32, 48), (48, 48), 4, 4, LEFT_ARM),
    ((0, 16), (0, 32), 4, 4, RIGHT_LEG),
    ((16, 48), (0, 48), 4, 4, LEFT_LEG),
]

# The light falls into a small dark disc, visible through both sides.
FACE = """
11221111
22211222
23322332
39988993
80099008
89977998
78255287
67222276
"""
CHEST = """
45688654
56788765
56777765
67800876
78900987
67888876
56788765
56777655
45667554
45566554
34555543
23344543
"""


def palette(hexes):
    return [ImageColor.getrgb("#" + h) + (255,) for h in hexes.split()]


ICE = palette("030f1b 0b293f 135176 197fa5 22acc9 45d8e3 7bf3f1 bbfef6 e2fff9 fffff0")
STONE = palette("291f20 593c30 906045 b8895e d7af79 ead19c ffeab3 fff9df")


def matter(part, side, x, y, w):
    edge = min(x, w - x - 1)
    if part == HEAD:
        if side == 1:
            return int(FACE.split()[y][x])
        if side == 3:
            return 1 + int(y >= 3) + int(y >= 6) + int(y == 7 and edge < 2) * 4
        temple = x if side == 2 else 7 - x
        if y < 3 or temple >= 3 and y < 7:
            return 1 + int(y >= 2) + int(y >= 5)
        return 8 - min(temple, 2) + int(y == 4)
    if part == BODY:
        if side == 1:
            return int(CHEST.split()[y][x])
        if side == 3:
            return int(CHEST.split()[y][x]) if 3 <= y <= 5 else 4 + edge - int(y > 8)
        return 4 + int(y in (3, 4, 5)) - int(y > 9)
    if part in (RIGHT_ARM, LEFT_ARM):
        if y < 4:
            return (6, 5, 5, 4)[y] + edge
        return (7, 8, 8, 7, 7, 8, 8, 6)[y-4] + edge
    if y == 0 and part == LEFT_LEG and side == 1 and x < 2:
        return 4
    return (2, 3, 3, 4, 4, 3, 4, 4, 3, 3, 1, 2)[y] + edge


def enamel(grid, x, y):
    """Dark fracture on one lip, hot metal on the opposite lip."""
    plate = grid[y][x]
    if (y and grid[y-1][x] != plate) or grid[y][x-1] != plate:
        return 0
    if (y+1 < len(grid) and grid[y+1][x] != plate) or grid[y][(x+1) % len(grid[y])] != plate:
        return 7
    if y == 0:
        return 6
    if y == len(grid)-1:
        return 2
    # Broad facets catch the light along a diagonal.
    facet = (x + y // 2 + plate) % 8
    tone = (4, 3, 5, 4, 2)[plate-1]
    return tone + int(facet < 2) - int(facet >= 6) - int(y >= len(grid)-3)


def draw(stage):
    skin, glow = (Image.new("RGBA", (64, 64)) for _ in range(2))

    def paint(u, v, light, plate, shade):
        p = base[0] + u, base[1] + v
        q = outer[0] + u, outer[1] + v
        skin.putpixel(p, ICE[light])
        if stage < plate:
            skin.putpixel(q, STONE[shade])
            if shade == 7:
                glow.putpixel(q, STONE[shade])
        elif light >= 2:
            glow.putpixel(p, ICE[light])

    for base, outer, w, d, part in BOXES:
        grid = [list(map(int, row.replace(" ", ""))) for row in part.strip().splitlines()]
        for y, row in enumerate(grid):
            for i, plate in enumerate(row):
                side = (i >= d) + (i >= d+w) + (i >= 2*d+w)
                x = i - (0, d, d+w, 2*d+w)[side]
                light = matter(part, side, x, y, d if side % 2 == 0 else w)
                paint(i, d+y, light, plate, enamel(grid, i, y))

        # Carry the perimeter plates across the crown, shoulders and soles.
        for bottom, rim in enumerate((grid[0], grid[-1])):
            cap = []
            for z in range(d):
                line = []
                for x in range(w):
                    nearest = min((x, d-1-z), (d-1-z, d+x),
                                  (w-1-x, d+w+z), (z, len(rim)-1-x))
                    line.append(rim[nearest[1]])
                cap.append(line)
            for z, row in enumerate(cap):
                for x, plate in enumerate(row):
                    light = (7 if bottom else 1) if part == HEAD else (2 if bottom else 5)
                    paint(d+bottom*w+x, z, light, plate, enamel(cap, x, z))

    name = "distant_proxy" + (f"_{stage}" if stage else "")
    skin.save(OUT / f"{name}.png")
    glow.save(OUT / f"{name}_glow.png")


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for stage in range(5):
        draw(stage)
