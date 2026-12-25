"""Paint the Seraph's box nets, emissive inlay and cold ash variant."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
# UV origin and box dimensions. Paired feathers reverse their markings.
NETS = {
    "shell": (0, 0, 16, 16, 13),
    "band": (58, 0, 14, 4, 11),
    "neck": (108, 0, 10, 5, 9),
    "crown": (146, 0, 12, 3, 10),
    "spire": (190, 0, 3, 5, 4),
    "spine": (204, 0, 4, 16, 3),
    "eye": (218, 0, 14, 14, 2),
    "coil": (0, 29, 8, 6, 7),
    "link": (30, 29, 6, 4, 5),
    "thorn": (52, 29, 3, 5, 3),
    "horn": (64, 29, 3, 7, 3),
    "tip": (76, 29, 1, 4, 1),
    "arm": (80, 29, 15, 5, 5),
    "mantle": (120, 29, 10, 7, 4),
    "barb": (148, 29, 4, 8, 2),
    "barb2": (160, 29, 4, 7, 2),
    "crest": (172, 29, 9, 3, 3),
    "wrist": (196, 29, 9, 5, 4),
    "hook": (222, 29, 3, 4, 2),
    "quill0": (0, 42, 18, 4, 2),
    "quill1": (40, 42, 15, 4, 2),
    "quill2": (74, 42, 12, 4, 2),
    "quill3": (102, 42, 9, 4, 2),
    "quill4": (124, 42, 6, 4, 2),
    "lance": (140, 42, 5, 2, 1),
    "veil0": (152, 42, 8, 10, 3),
    "veil1": (174, 42, 4, 8, 2),
    "brow": (186, 42, 5, 4, 3),
    "veil2": (202, 42, 3, 11, 2),
    "veil3": (212, 42, 3, 9, 2),
    "veil4": (222, 42, 3, 7, 2),
    "veil5": (232, 42, 2, 5, 2),
    "skirt0": (0, 55, 7, 9, 3),
    "skirt1": (20, 55, 4, 7, 2),
    "spur": (32, 55, 5, 6, 5),
    "skirt2": (52, 55, 3, 11, 2),
    "skirt3": (62, 55, 3, 9, 2),
    "skirt4": (72, 55, 3, 7, 2),
    "quill0R": (82, 55, 18, 4, 2),
    "quill1R": (122, 55, 15, 4, 2),
    "quill2R": (156, 55, 12, 4, 2),
    "quill3R": (184, 55, 9, 4, 2),
    "quill4R": (206, 55, 6, 4, 2),
    "veil0R": (222, 55, 8, 10, 3),
    "veil1R": (244, 55, 4, 8, 2),
    "veil2R": (0, 68, 3, 11, 2),
    "veil3R": (10, 68, 3, 9, 2),
    "veil4R": (20, 68, 3, 7, 2),
    "veil5R": (30, 68, 2, 5, 2),
    "skirt0R": (38, 68, 7, 9, 3),
    "skirt1R": (58, 68, 4, 7, 2),
    "skirt2R": (70, 68, 3, 11, 2),
    "skirt3R": (80, 68, 3, 9, 2),
    "skirt4R": (90, 68, 3, 7, 2),
    "handle": (100, 68, 2, 10, 2),
    "pivot": (108, 68, 4, 3, 4),
    "grip": (124, 68, 8, 2, 3),
    "tooth": (146, 68, 2, 7, 2),
    "coal": (154, 68, 12, 12, 12),
    "ember": (202, 68, 10, 14, 10),
}
FIRE = "140f13 26171a 422024 692222 962820 c63a1b ef591c ff922c ffd364 fff2ad fffff0".split()
ASH = "100f10 191819 262324 322e2d 403a36 504945 605850 70675d 82796a 948a7b b0a696".split()
rng = Random(613)
skin, glow, ash = [Image.new("RGBA", (256, 256)) for _ in range(3)]


def shade(name, face, x, y, w, h):
    noise = rng.choice([-1, 0, 0, 0, 0, 1])
    edge = min(x, w-1-x, y, h-1-y)
    if name == "eye" and face == 2:
        a, b = abs(x-6.5), abs(y-6.5)
        if a < 1 and b < 5:
            return 0
        if a < 2 and b < 4:
            return 6
        radius = max(a, b, (a+b)*0.72)
        return 10 if radius < 4 else 8 if radius < 5 else 4 if radius < 6 else 0
    if name in ("coal", "ember"):
        return min(10, 7 + noise + (x+y*2) % 3) if edge or noise else 5
    if name.endswith("R"):
        x = w-1-x
        name = name[:-1]
    if name.startswith(("quill", "veil", "skirt")):
        if name.startswith("quill"):
            x, y, w, h = y, x, h, w
        if face == 3:
            x = w-1-x
        if face < 2 or face >= 4:
            return (6 if face in (1, 5) else 3) + noise
        if name in ("veil0", "skirt0"):
            r = abs(x-3) + abs(y-4)
            if r <= 3:
                return [9, 1, 4, 8][r]
        if y == h-1 or y == h-2 and x == w//2:
            return 9
        if x == 0:
            return 1
        if x == w-1:
            return 6 if y > h//2 else 4
        if y == h-4 + abs(x-w//2):
            return 7
        return 2 + y*3//h + noise
    if name in ("shell", "neck", "coil", "link", "mantle"):
        a = abs(2*x-w+1)//2
        if (y-a//2) % 5 == 0 and edge:
            return 7 if a % 3 else 5
        return 2 + noise + (y-a//2) % 5//3
    if name in ("arm", "wrist", "spur", "barb", "barb2", "handle", "grip", "tooth"):
        return 7 if y == h//2 and w > h else 2 + noise + int(edge > 0)
    return min(9, (7 if edge or y == 0 else 5) + noise)


for part, (u, v, width, height, depth) in NETS.items():
    for side, (du, dv, w, h) in enumerate([
        (depth, 0, width, depth), (depth+width, 0, width, depth),
        (depth, depth, width, height), (2*depth+width, depth, width, height),
        (0, depth, depth, height), (depth+width, depth, depth, height)
    ]):
        for j in range(h):
            for i in range(w):
                p = u+du+i, v+dv+j
                value = shade(part, side, i, j, w, h)
                skin.putpixel(p, (*bytes.fromhex(FIRE[value]), 255))
                ash.putpixel(p, (*bytes.fromhex(ASH[value]), 255))
                if value >= 5:
                    glow.putpixel(p, skin.getpixel(p))

for image, suffix in [(skin, ""), (glow, "_glow"), (ash, "_ash")]:
    image.save(OUT / f"seraph{suffix}.png")
