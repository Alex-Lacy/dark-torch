"""Paint the Concordancer cube nets. Matching materials and dimensions reuse UVs."""
from pathlib import Path
from random import Random
from PIL import Image

# Material, width, height, depth, u, v
NETS = [
    ('pleat', 12, 10, 9, 42, 0),
    ('pleat', 14, 7, 11, 0, 34),
    ('hem', 16, 4, 13, 60, 34),
    ('band', 4, 17, 1, 50, 34),
    ('boot', 4, 3, 9, 84, 52),
    ('band', 4, 16, 1, 118, 34),
    ('coat', 10, 17, 9, 4, 0),
    ('pleat', 14, 7, 12, 84, 0),
    ('mantle', 16, 5, 14, 136, 0),
    ('ink', 12, 3, 11, 180, 34),
    ('gold', 3, 3, 1, 230, 65),
    ('band', 4, 13, 1, 226, 34),
    ('gold', 2, 2, 1, 0, 75),
    ('leather', 6, 8, 3, 110, 52),
    ('blank', 5, 7, 1, 130, 65),
    ('folio', 4, 6, 1, 142, 65),
    ('leather', 6, 8, 1, 78, 65),
    ('pleat', 8, 6, 7, 0, 52),
    ('mantle', 10, 4, 7, 128, 52),
    ('face', 8, 9, 8, 128, 34),
    ('hair', 9, 3, 7, 204, 52),
    ('hair', 9, 8, 2, 0, 65),
    ('skin', 2, 4, 2, 174, 65),
    ('skin', 1, 2, 2, 238, 65),
    ('hair', 2, 9, 4, 30, 52),
    ('skin', 1, 3, 2, 224, 65),
    ('hair', 4, 1, 2, 6, 75),
    ('hair', 3, 5, 2, 152, 65),
    ('slip', 2, 5, 1, 182, 65),
    ('hair', 6, 6, 3, 92, 65),
    ('slip', 4, 7, 2, 110, 65),
    ('slip', 3, 9, 1, 22, 65),
    ('coat', 5, 11, 5, 160, 34),
    ('mantle', 6, 5, 6, 162, 52),
    ('pleat', 4, 9, 4, 42, 52),
    ('mantle', 6, 4, 6, 30, 65),
    ('ink', 4, 2, 4, 188, 65),
    ('skin', 3, 4, 3, 162, 65),
    ('gold', 1, 9, 1, 54, 65),
    ('gold', 2, 2, 2, 244, 65),
    ('rim', 11, 11, 2, 58, 52),
    ('dial', 9, 9, 1, 58, 65),
    ('eye', 5, 5, 1, 204, 65),
    ('shaft', 1, 33, 1, 0, 0),
    ('gold', 2, 4, 2, 216, 65),
    ('nib', 1, 6, 3, 122, 65),
    ('ink', 1, 2, 1, 18, 75),
    ('feather', 1, 13, 6, 196, 0),
    ('folio', 8, 10, 1, 186, 52),
]

skin = Image.new("RGBA", (256, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(72)
ink = "171e27"
gold = "bd9051"
shine = "efd291"
paper = "e5ddbe"
blue = "516677"
bases = dict(pleat="677885", coat="404d5a", mantle="a5b0ad", hem="495864",
             band="293745", boot="322c2a", ink=ink, gold=gold, leather="773f29",
             blank=paper, folio=paper, face="ac9982", skin="b29c80", hair="d6d7c9",
             slip=paper, rim=gold, dial="102e40", eye="38dcff", shaft="98703f",
             nib=shine, feather="b2c8cc")


def color(m, x, y, w, h, front):
    edge = min(x, w - x - 1)
    c = bases[m]
    if m in ("pleat", "coat", "hem", "hair"):
        if x % 4 == 0:
            c = "9fa9a6" if m == "hair" else "344451"
        elif x % 4 == 1:
            c = "ecedd9" if m == "hair" else "81909a"
    if m in ("mantle", "hem"):
        if y == h - 1:
            c = ink
        elif y == h - 2:
            c = shine if x % 5 == 1 else gold
        elif y == h - 3:
            c = blue if x % 5 else ink
    if m == "band":
        c = gold if not edge else (shine if y % 5 == 1 else ink)
    if m in ("leather", "boot", "ink") and y in (0, h - 1):
        c = "986737" if m != "boot" else ink
    if m == "gold":
        c = shine if y == 0 or (x + y) % 5 == 1 else gold
    if m == "face" and front:
        if y == 4 or ((y == 3 and x % 2 == 0) or (y == 5 and x % 2 == 1)):
            c = ink
        elif y == 6 and edge == 1:
            c = "706354"
        elif y >= 7:
            c = "bbb9a5"
    if m in ("slip", "folio"):
        if y == h - 1:
            c = "b77442"
        elif y % 2 and x < w - (y % 3 == 0) and rng.random() < .78:
            c = blue
    if m == "rim" and w == 2 and min(y, 10 - y) < 3:
        return None
    if m == "rim" and h == 2 and edge < 3:
        return None
    if m == "rim" and w == 11:
        if edge + min(y, 10 - y) < 3:
            return None
        if x in (0, 10) or y in (0, 10):
            c = shine if (x + y) % 3 else "845731"
        elif edge > 1 and 1 < y < 9:
            c = ink
    if m == "dial":
        if edge + min(y, 8 - y) < 2:
            return None
        if abs(y - 4) <= (edge + 1) // 2:
            c = "b4f7ff"
        elif y == 1 or y == 7:
            c = blue
    if m == "eye":
        if edge == 0 and y in (0, 4):
            return None
        if x == 2 and 0 < y < 4:
            c = "051827"
        elif (x, y) in [(1, 1), (2, 1)]:
            c = "ffffff"
        elif edge == 0 or y in (0, 4):
            c = "0784be"
    if m == "nib" and w == 3:
        if y < 2 and x != 1:
            return None
        if x == 1 and y in (1, 2, 3):
            c = ink
    if m == "feather" and w == 6:
        if x == 3:
            return gold
        if abs(x - 3) > min(3, 1 + y // 2, (13 - y) // 2):
            return None
        if (y - abs(x - 3)) % 4 == 0:
            return None if edge < 2 else blue
        if x < 3:
            c = "78939f"
    return c


for material, width, height, depth, u, v in NETS:
    for i, (ox, oy, w, h) in enumerate([
        (depth, 0, width, depth), (depth + width, 0, width, depth),
        (0, depth, depth, height), (depth, depth, width, height),
        (depth + width, depth, depth, height), (2 * depth + width, depth, width, height)
    ]):
        for y in range(h):
            for x in range(w):
                hexcode = color(material, x, y, w, h, i == 3)
                if not hexcode:
                    continue
                shade = rng.choice([-12, -6, 0, 0, 7, 12]) + (10, -30, -10, 0, -10, -5)[i]
                rgb = tuple(max(0, min(255, k + shade)) for k in bytes.fromhex(hexcode))
                point = (u + ox + x, v + oy + y)
                skin.putpixel(point, rgb)
                if material == "eye" or (material == "dial" and hexcode == "b4f7ff"):
                    glow.putpixel(point, rgb)

folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/chokmah"
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "concordancer.png")
glow.save(folder / "concordancer_glow.png")
