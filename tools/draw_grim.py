"""Paint the Grim's box nets. Matching limbs reuse the same fur."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
skin = Image.new("RGBA", (256, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(173)
nets = [
    (0, 0, 10, 10, 16, "back"),
    (52, 0, 9, 9, 7, "back"),
    (84, 0, 12, 12, 8, "mane"),
    (124, 0, 8, 9, 4, "bib"),
    (148, 0, 3, 1, 4, "conk"),
    (162, 0, 2, 1, 2, "conk"),
    (170, 0, 11, 11, 9, "mane"),
    (210, 0, 9, 4, 5, "bib"),
    (0, 26, 12, 12, 2, "cord"),
    (28, 26, 3, 3, 3, "knot"),
    (40, 26, 2, 4, 2, "knot"),
    (48, 26, 10, 9, 8, "face"),
    (84, 26, 6, 3, 7, "grey"),
    (110, 26, 4, 2, 2, "nose"),
    (122, 26, 5, 2, 7, "chin"),
    (146, 26, 4, 1, 5, "teeth"),
    (164, 26, 4, 3, 5, "ear"),
    (182, 26, 3, 9, 5, "ear"),
    (198, 26, 3, 6, 5, "mane"),
    (214, 26, 4, 1, 2, "brow"),
    (226, 26, 5, 8, 5, "leg"),
    (0, 43, 4, 5, 4, "leg"),
    (16, 43, 3, 9, 3, "shin"),
    (28, 43, 4, 3, 5, "paw"),
    (46, 43, 5, 9, 7, "leg"),
    (70, 43, 4, 4, 9, "back"),
    (96, 43, 5, 5, 8, "mane"),
    (122, 43, 4, 4, 6, "tip"),
]

# Blue-black undercoat, cool guard hairs, ash at the muzzle.
fur = ["090c11", "10141b", "171c24", "202631", "2a323e", "35404b",
       "424e57", "56616a", "747f80", "93998e"]
hemp = ["49382a", "70543a", "906f4a", "ac9166", "c3ac81"]
shelf = ["433d35", "655948", "81735c", "b6a785", "d1c4a3"]


def paint(u, v, width, height, kind, face):
    top = face == "top"
    for x in range(width):
        streak = rng.choice([-1, 0, 0, 1])
        for y in range(height):
            if rng.random() < .35:
                streak = rng.choice([-1, 0, 0, 1])
            value = 4 if top else 3 + int(x % 4 == 1) - int(2 * y / height)
            if face == "bottom":
                value = 1
            value += streak + rng.choice([-1, 0, 0, 0, 0, 1])
            if kind in ("ear", "shin", "nose"):
                value -= 1
            if kind in ("grey", "chin", "brow", "tip"):
                value += 2
            if kind == "bib" and face == "front":
                value += max(0, 4 - int(abs(x - width / 2 + .5) + y * .27))
            if kind in ("mane", "bib", "ear", "tip") and face not in ("top", "bottom"):
                if y == height - 1 and x % 3 == 1:
                    continue
            if kind == "paw" and face == "front" and y == 2:
                value = [4, 6, 6, 4][x]
            color = fur[max(0, min(value, 9))]
            if kind == "face" and face == "front":
                i = min(x, width - x - 1)
                if y in (3, 4) and i in (1, 2, 3):
                    color = fur[0]
                if y == 4 and i == 1:
                    color = "dfa957"
                    glow.putpixel((u + x, v + y), (212, 156, 78, 255))
                if y in (5, 6) and i == 2:
                    color = fur[5]
            if kind in ("cord", "knot"):
                color = hemp[(x + 2 * y) % 5]
            if kind == "conk":
                color = shelf[1 + (x + y) % 2 if top else 3]
            if kind == "teeth":
                color = "cbbb98" if x % 3 == 0 else "48292a"
            if kind == "chin" and top:
                color = "703738" if 0 < x < width - 1 else "26181b"
            if kind == "nose":
                color = fur[3 if top else 0]
            skin.putpixel((u + x, v + y), tuple(bytes.fromhex(color)) + (255,))


for u, v, w, h, d, kind in nets:
    paint(u + d, v, w, d, kind, "top")
    paint(u + d + w, v, w, d, kind, "bottom")
    for size, face in [(d, "side"), (w, "front"), (d, "side"), (w, "back")]:
        paint(u, v + d, size, h, kind, face)
        u += size

skin.save(OUT / "grim.png")
glow.save(OUT / "grim_glow.png")
