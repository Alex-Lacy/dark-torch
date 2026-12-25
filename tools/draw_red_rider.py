"""Draw the Red Rider atlas. Matching pieces share their material and UVs."""
from pathlib import Path
from random import Random

from PIL import Image

# Material, width, height, depth, atlas origin
PIECES = [
    ('hide', 14, 13, 28, 0, 0),
    ('hide', 12, 10, 5, 60, 61),
    ('hide', 12, 11, 6, 126, 41),
    ('cloth', 15, 15, 17, 100, 0),
    ('belt', 16, 14, 3, 162, 41),
    ('iron', 12, 3, 10, 212, 61),
    ('trim', 13, 4, 2, 84, 101),
    ('mane', 4, 11, 5, 200, 41),
    ('mane', 5, 13, 5, 96, 41),
    ('hair', 3, 4, 3, 52, 101),
    ('hide', 8, 17, 10, 164, 0),
    ('mane', 4, 19, 4, 200, 0),
    ('hair', 2, 15, 3, 116, 41),
    ('plate', 9, 3, 9, 100, 77),
    ('hide', 8, 10, 10, 0, 41),
    ('hide', 6, 7, 8, 94, 61),
    ('nose', 7, 7, 4, 232, 77),
    ('iron', 9, 4, 10, 142, 61),
    ('trim', 3, 3, 7, 98, 90),
    ('belt', 8, 9, 2, 0, 90),
    ('hair', 2, 6, 2, 228, 90),
    ('eye', 2, 2, 4, 114, 101),
    ('trim', 2, 4, 2, 126, 101),
    ('hide', 5, 13, 7, 36, 41),
    ('plate', 5, 5, 5, 118, 90),
    ('hide', 3, 10, 3, 0, 77),
    ('trim', 4, 2, 4, 134, 101),
    ('hoof', 5, 3, 6, 198, 90),
    ('belt', 11, 5, 8, 12, 77),
    ('cloth', 5, 10, 5, 122, 61),
    ('iron', 4, 10, 4, 180, 61),
    ('plate', 5, 4, 4, 236, 90),
    ('belt', 5, 3, 7, 138, 90),
    ('iron', 10, 14, 7, 216, 0),
    ('plate', 11, 3, 8, 20, 90),
    ('trim', 2, 10, 2, 136, 77),
    ('mane', 12, 4, 9, 50, 77),
    ('cloth', 12, 14, 2, 218, 41),
    ('cloth', 12, 10, 2, 144, 77),
    ('cloth', 4, 4, 2, 150, 101),
    ('iron', 9, 10, 9, 60, 41),
    ('visor', 10, 6, 6, 172, 77),
    ('trim', 11, 2, 9, 58, 90),
    ('iron', 2, 7, 2, 220, 90),
    ('hair', 3, 6, 10, 0, 61),
    ('mane', 2, 4, 6, 162, 90),
    ('belt', 4, 10, 4, 196, 61),
    ('plate', 7, 5, 7, 204, 77),
    ('trim', 6, 2, 6, 0, 101),
    ('trim', 5, 2, 5, 64, 101),
    ('belt', 5, 5, 5, 178, 90),
    ('belt', 2, 11, 2, 92, 77),
    ('trim', 3, 3, 3, 162, 101),
    ('iron', 3, 2, 14, 26, 61),
    ('trim', 4, 4, 4, 24, 101),
    ('blade', 2, 34, 6, 84, 0),
    ('edge', 2, 4, 4, 40, 101),
    ('edge', 2, 2, 2, 174, 101),
]

RUST = "411719 60201b 852b1e a43c23 c5532c dd7238"
STEEL = "140f11 241c1c 382c29 50413a 746052 a48b70"
BRASS = "3d1b12 642b18 904724 bf7035 e2994d fbc379"
PALE = "302323 53403a 766458 a99880 d7bf97 ffe3ae"
RED = "250f13 411116 641618 8e1e18 b32e1c e24d1b"
PALETTES = dict(hide=RUST, mane=RED, hair=RUST, plate=RUST, cloth=RED,
                iron=STEEL, trim=BRASS, belt=STEEL, hoof=STEEL, nose=STEEL,
                visor=STEEL, eye=RED, blade=PALE, edge=PALE)
rng = Random(64)
base = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", base.size)


def paint(kind, u, v, w, h, face):
    palette = PALETTES[kind].split()
    for x in range(w):
        streak = rng.choice([-1, 0, 0, 1])
        for y in range(h):
            light = None
            rim = min(x, w-1-x)
            band = min(y, h-1-y)
            tone = 3 - 2*y//h + rng.choice([-1, 0, 0, 0, 1])
            if kind in ("mane", "hair", "cloth"):
                tone += streak
                if kind == "cloth" and y == h-2:
                    tone = 4
            elif kind in ("trim", "iron", "plate", "belt", "hoof"):
                if band == 0:
                    tone = 4 if y == 0 else 1
                if rim == 1 and band == 1 and w >= 5:
                    tone = 5
                if kind == "plate" and y == h-1:
                    palette_color = BRASS.split()[3 + x%2]
                    base.putpixel((u+x, v+y), tuple(bytes.fromhex(palette_color))+(255,))
                    continue
            elif kind == "visor":
                if y == 1 or (y >= 3 and x%2):
                    tone = 0
            elif kind == "eye" and y == 0:
                light = "ffef96" if rim else "ff510d"
            elif kind in ("blade", "edge"):
                tone = 5 if rim == 0 else 2 + ((x+y)//6)%2
                if kind == "blade" and w == 6 and rim == 2 and h > 6:
                    tone = 0
                    if y < 31 and (x == 2 or y%6 in (1, 2)):
                        light = "ffb32e" if y%6 == 2 else "ff480b"
            if face == "top":
                tone += 1
            if face == "bottom":
                tone -= 1
            color = light or palette[max(0, min(5, tone))]
            pixel = tuple(bytes.fromhex(color)) + (255,)
            base.putpixel((u+x, v+y), pixel)
            if light:
                glow.putpixel((u+x, v+y), pixel)


for material, width, height, depth, left, top in PIECES:
    paint(material, left+depth, top, width, depth, "top")
    paint(material, left+depth+width, top, width, depth, "bottom")
    for span in (depth, width, depth, width):
        paint(material, left, top+depth, span, height, "side")
        left += span

folder = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
folder.mkdir(parents=True, exist_ok=True)
base.save(folder / "red_rider.png")
glow.save(folder / "red_rider_glow.png")
