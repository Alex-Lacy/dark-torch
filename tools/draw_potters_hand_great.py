"""Draw the Potter's Hand skins and inventory sprite. Run from the repository root."""
from math import atan2, hypot, sin
from pathlib import Path

from PIL import Image, ImageDraw

BASE = Path("src/main/resources/assets/darktorch/textures")
RELIC = BASE / "entity/relic"
ITEM = BASE / "item"
CLAY = ["#" + c for c in "282727 494644 656461 898983 b1b3a9 e5ede2".split()]
# Part, atlas corner and dimensions in model pixels
BOXES = [
    ('palm', 0, 0, 48, 12, 34),
    ('wrist', 164, 0, 34, 12, 12),
    ('tear0', 164, 24, 7, 9, 5),
    ('tear1', 188, 24, 5, 6, 11),
    ('tear2', 220, 24, 8, 10, 4),
    ('tear3', 220, 38, 10, 12, 8),
    ('tear4', 164, 38, 4, 8, 3),
    ('tear5', 178, 42, 3, 4, 7),
    ('little', 0, 46, 10, 10, 12),
    ('littleFold', 44, 46, 8, 8, 9),
    ('littleTip', 78, 46, 6, 6, 8),
    ('ring', 106, 46, 10, 10, 16),
    ('ringFold', 158, 54, 8, 8, 12),
    ('ringTip', 198, 58, 6, 6, 10),
    ('middle', 44, 64, 10, 10, 17),
    ('middleFold', 0, 68, 8, 8, 13),
    ('middleTip', 98, 72, 6, 6, 11),
    ('index', 132, 74, 10, 10, 15),
    ('indexFold', 182, 74, 8, 8, 12),
    ('indexTip', 222, 74, 6, 6, 10),
    ('thumb', 0, 92, 12, 10, 12),
    ('thumbFold', 48, 92, 10, 8, 10),
    ('thumbTip', 88, 92, 8, 6, 10),
]


def slip(w, h, seed, top=False, print_mark=False):
    """Long tool strokes, rolled edges and a whorl pushed into the slip."""
    tile = Image.new("RGBA", (w, h))
    for y in range(h):
        for x in range(w):
            u = x + 1.4 * sin(y * .26 + seed)
            level = 3 if top or y < h * .52 else 2
            if sin(u * .8 + seed) + sin(y * .6 + seed) > 1.2:
                level += 1
            if sin(u * .66 + seed) < -.69:
                level -= 1
            edge = min(x, w - 1 - x, y, h - 1 - y)
            if not edge:
                level = 3 if y == 0 or x == 0 else 1
            elif y == 1 or (x == 1 and y < h * .6):
                level = 5 if x < w * .45 and y < h * .35 else 4
            elif y == h - 2 or x == w - 2:
                level = 2
            # Let the clay flow across the wrist and the knuckles.
            if top and (w >= 30 or seed in range(2, 8)) and (y < 2 or y >= h-2):
                level = 3 + int(sin(.62 * x) > .43) - int(sin(.44 * x) < -.52)
            if top and seed >= 8 and y >= h-2:
                level = 2 + int(1 < x < w-2)
            if top and seed >= 8 and 2 < y < h-2 and x == 2 and sin(y * .6 + seed) > .2:
                level = 5
            if print_mark:
                a, b = x - w * .47 + .15 * y, (y - h * .52) * .81
                radius = hypot(a, b)
                if radius < h * .34:
                    phase = (radius / (h * .085) - atan2(b, a) / 6.283) % 1
                    level = 1 if phase < .31 else 4 if phase < .65 else 3
            tile.putpixel((x, y), tuple(bytes.fromhex(CLAY[level][1:])) + (255,))
    return tile


def split(tile, path):
    draw = ImageDraw.Draw(tile)
    draw.line([(x + 1, y) for x, y in path], CLAY[4])
    draw.line(path, CLAY[0])


def great():
    skin = Image.new("RGBA", (256, 256))
    RELIC.mkdir(exist_ok=True, parents=True)
    skin.save(RELIC / "potters_hand_great_glow.png")
    # Local wrist cross sections. Remove adjoining faces, including shared sides.
    tears = [(-17,-6,7,9), (-10,-6,5,6), (-5,-4,8,10), (3,-6,10,12),
             (13,-3,4,8), (-10,2,3,4)]
    clear = (0, 0, 0, 0)
    for i, (name, u, v, w, h, d) in enumerate(BOXES):
        for face, x, y, a, b in [
            ("top", d, 0, w, d), ("pad", d+w, 0, w, d),
            ("west", 0, d, d, h), ("front", d, d, w, h),
            ("east", d+w, d, d, h), ("back", d+w+d, d, w, h)
        ]:
            if face == "front" and name == "wrist":
                continue
            # Proximal caps would show through the translucent shell.
            if face == "back" and i >= 8:
                continue
            tile = slip(a, b, i, face == "top", name == "palm" and face in ("top", "pad"))
            if name == "wrist" and face == "top":
                split(tile, [(7,0),(8,4),(5,6),(6,9),(3,11)])
            if name == "palm":
                if face == "top":
                    split(tile, [(47,25),(41,23),(40,20),(34,18),(35,15),(29,12)])
                    split(tile, [(40,20),(39,15),(43,12)])
                    split(tile, [(10,0),(11,5),(9,9),(13,12)])
                    draw = ImageDraw.Draw(tile)
                    for x in (5, 17, 29, 41):
                        draw.line([(x-3,32),(x-3,29),(x-1,27),(x+2,27)], CLAY[4])
                        draw.line([(x-2,30),(x-1,29),(x+1,29)], CLAY[5])
                        draw.line([(x+3,29),(x+3,31),(x+2,32)], CLAY[2])
                if face == "back":
                    tile.paste(clear, (7,0,41,12))
                if face == "front":
                    for j in range(1,48,12):
                        tile.paste(clear, (j,1,j+10,11))
                if face == "east":
                    tile.paste(clear, (15,1,27,11))
            elif name == "wrist" and face == "back":
                for tx, ty, tw, th in tears:
                    tile.paste(clear, (17-tx-tw,6+ty,17-tx,6+ty+th))
            elif name.startswith("tear"):
                if face == "front":
                    continue
                tx, ty, _, _ = tears[i-2]
                if face in ("west", "east"):
                    for j, (ox, oy, ow, oh) in enumerate(tears):
                        if (ox+ow == tx if face == "west" else ox == tx+w):
                            start, stop = max(ty,oy)-ty, min(ty+h,oy+oh)-ty
                            depth = min(d, BOXES[2+j][-1])
                            left = d-depth if face == "west" else 0
                            if stop > start:
                                tile.paste(clear, (left,start,left+depth,stop))
            elif face == "front" and not name.endswith("Tip"):
                tile.paste(clear, (1,1,a-1,b-1))
            skin.paste(tile, (u+x, v+y))
    skin.save(RELIC / "potters_hand_great.png")


def icon():
    sprite = Image.new("RGBA", (16, 16))
    for y, row in enumerate([
        "........00......",
        ".....00.040.00..",
        "....050.040.040.",
        "..0.04304300320.",
        ".0400430430430..",
        ".0430433430320..",
        "..04344443220.00",
        "..03452234320040",
        "...0423423320430",
        "...032423033430.",
        "...03233220320..",
        "..04322233210...",
        "..0344432110....",
        ".0432222100.....",
        ".00210120.......",
        "...00.00........",
    ]):
        for x, c in enumerate(row):
            if c != ".":
                sprite.putpixel((x,y), tuple(bytes.fromhex(CLAY[int(c)][1:])) + (255,))
    sprite.save(ITEM / "potters_hand.png")


RIVER = ["#" + c for c in "604b40 755e51 876f60 988170 aa9582 bfa995".split()]


def river_tile(w, h, seed, part):
    # Low contrast swipes of slip. The last patches are the wet cuff and drops.
    tile = Image.new("RGBA", (w, h))
    draw = ImageDraw.Draw(tile)
    for y in range(h):
        for x in range(w):
            swipe = sin(x * .91 + sin(y * .65) + seed) + sin(y * .8 + seed)
            shade = 3 + int(swipe > 1) - int(swipe < -.6)
            if part < 0 and y >= h * .55:
                shade -= 1
            if seed >= 38 or part == 2:
                shade -= 1
            if x == 0 and y < h * .4 and swipe > .5:
                shade += 1
            draw.point((x, y), RIVER[shade])
    if part == 0:
        for y, row in enumerate([
            "33334443332",
            "34455544322",
            "34522224432",
            "34244432433",
            "43242242332",
            "43243443221",
            "33242222132",
            "32334443312",
            "22233332321",
            "23223222221",
        ]):
            for x, value in enumerate(row):
                draw.point((x, y), RIVER[int(value)])
    if (w, h) == (10, 11):
        draw.line([(1,0),(4,3),(3,5),(6,8)], RIVER[0])
        draw.line([(3,5),(1,6)], RIVER[1])
    return tile


def held():
    sheet = Image.new("RGBA", (128, 128))
    # Atlas entries in held model order. Side faces of equal size share clay.
    tiles = [
        (11, 10, 0),
        (11, 10, -1),
        (11, 11, -1),
        (10, 11, -1),
        (10, 5, 1),
        (10, 5, -1),
        (10, 10, -1),
        (5, 10, -1),
        (11, 3, 2),
        (11, 3, -1),
        (3, 11, -1),
        (2, 4, 3),
        (2, 4, -1),
        (2, 5, -1),
        (4, 5, -1),
        (2, 5, 4),
        (5, 4, -1),
        (2, 3, 5),
        (2, 3, -1),
        (3, 3, -1),
        (2, 4, 6),
        (2, 6, 7),
        (2, 6, -1),
        (6, 4, -1),
        (2, 3, 8),
        (2, 4, 9),
        (2, 6, 10),
        (2, 3, 11),
        (2, 4, 12),
        (2, 4, 13),
        (4, 4, -1),
        (2, 3, 14),
        (4, 6, 15),
        (4, 6, -1),
        (6, 5, -1),
        (3, 4, 16),
        (3, 4, -1),
        (2, 6, 17),
        (2, 2, -1),
        (6, 2, -1),
        (3, 4, 18),
        (3, 1, -1),
        (4, 1, -1),
        (1, 5, 19),
        (1, 5, -1),
        (1, 3, -1),
        (5, 3, -1),
        (1, 3, 20),
        (1, 2, -1),
        (3, 2, -1),
        (3, 2, 21),
        (2, 2, 22),
        (4, 4, 23),
        (2, 5, 24),
        (2, 3, 25),
        (1, 1, 26),
        (1, 1, -1),
    ]
    for i, (w, h, part) in enumerate(tiles):
        tile = river_tile(w, h, i, part)
        sheet.paste(tile, (i % 8 * 16, i // 8 * 16))
    sheet.save(ITEM / "potters_hand_held.png")


if __name__ == "__main__":
    great()
    held()
    icon()
