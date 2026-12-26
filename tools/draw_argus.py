"""Paint Argus. Identical materials of the same dimensions share a UV island."""
from pathlib import Path
from random import Random
from PIL import Image

atlas = [
    ("cloth", 0, 73, 10, 17, 10),
    ("hide", 82, 100, 8, 14, 8),
    ("wrap", 138, 123, 9, 5, 9),
    ("boot", 194, 100, 10, 5, 13),
    ("coat", 12, 0, 24, 28, 14),
    ("belt", 114, 100, 25, 5, 15),
    ("brass", 240, 140, 6, 5, 2),
    ("hide", 52, 140, 6, 8, 3),
    ("hem", 40, 73, 26, 10, 16),
    ("cloth", 0, 123, 11, 15, 2),
    ("mantle", 88, 0, 30, 14, 19),
    ("wool", 0, 100, 24, 6, 17),
    ("tuft", 174, 123, 8, 8, 6),
    ("tuft", 58, 123, 10, 10, 6),
    ("brass", 164, 140, 6, 6, 3),
    ("skin", 186, 0, 16, 16, 16),
    ("skin", 90, 123, 12, 4, 12),
    ("skin", 0, 140, 12, 6, 6),
    ("lid", 0, 152, 10, 6, 1),
    ("lid", 218, 152, 7, 5, 1),
    ("lid", 52, 159, 8, 4, 1),
    ("ox", 22, 152, 10, 6, 1),
    ("bar", 234, 152, 7, 5, 1),
    ("orb", 0, 159, 7, 5, 1),
    ("bar", 70, 159, 8, 4, 1),
    ("lid", 44, 152, 11, 6, 1),
    ("lid", 68, 152, 9, 6, 1),
    ("ox", 88, 152, 11, 6, 1),
    ("bar", 112, 152, 9, 6, 1),
    ("orb", 132, 152, 10, 6, 1),
    ("lid", 16, 159, 8, 5, 1),
    ("lid", 182, 140, 6, 8, 1),
    ("lid", 88, 159, 7, 3, 1),
    ("bar", 34, 159, 8, 5, 1),
    ("ox", 196, 140, 6, 8, 1),
    ("bar", 104, 159, 7, 3, 1),
    ("lid", 70, 140, 7, 9, 1),
    ("ox", 86, 140, 7, 9, 1),
    ("lid", 102, 140, 11, 9, 1),
    ("orb", 126, 140, 11, 9, 1),
    ("wool", 124, 73, 12, 11, 14),
    ("skin", 208, 73, 9, 13, 10),
    ("tuft", 202, 123, 10, 7, 6),
    ("skin", 176, 73, 8, 17, 8),
    ("hand", 26, 123, 8, 9, 8),
    ("skin", 150, 140, 3, 6, 4),
    ("wood", 0, 0, 3, 70, 3),
    ("brass", 210, 140, 4, 5, 4),
    ("wrap", 240, 100, 4, 8, 4),
    ("wood", 226, 140, 4, 5, 3),
    ("wood", 154, 152, 10, 4, 3),
    ("wood", 234, 123, 4, 9, 3),
    ("brass", 180, 152, 5, 3, 4),
    ("cord", 250, 0, 1, 10, 1),
    ("wood", 36, 140, 4, 8, 4),
    ("brass", 198, 152, 5, 2, 5),
]

colors = {
    "cloth": "263539", "coat": "344648", "hem": "273b3e", "belt": "45322b",
    "hide": "583e30", "boot": "352d28", "cord": "bd9559", "wood": "885733",
    "brass": "b98744", "wrap": "967859", "skin": "846456", "hand": "735145",
    "mantle": "a79b80", "wool": "c2b598", "tuft": "92856f", "lid": "745046",
}
rng = Random(731)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)


def shade(color, value):
    return tuple(max(0, min(255, int(c + value))) for c in bytes.fromhex(color))


def paint(mat, u, v, w, h, front):
    wool = mat in ("wool", "tuft", "mantle")
    grain = [rng.randrange(-13, 14) for _ in range(w)]
    for y in range(h):
        for x in range(w):
            pos = u + x, v + y
            dx, dy = abs(2*x+1-w)/w, abs(2*y+1-h)/h
            r = dx*dx + dy*dy
            tone = rng.randint(-7, 7) + 7 - 16*y/h
            color = colors.get(mat, "462d26")
            if mat in ("bar", "ox", "orb", "lid") and front:
                if mat == "lid":
                    tone += -42 if y == h//2 + int(dx < .55) else 14 if dy < .5 else -6
                elif r > .97:
                    continue
                elif r > .70:
                    color = "351f1a"
                else:
                    color = "fff0bb" if mat != "ox" else "dfad66"
                    if mat == "ox" and dx < .54 or mat == "orb" and dx < .31 or mat == "bar" and y == h//2:
                        color = "1b1713"
                    if x == w//2-1 and y == max(1, h//2-1):
                        color = "ffffe9"
                    if color != "1b1713":
                        glow.putpixel(pos, shade(color, -12))
            elif wool:
                # Staggered locks with a shadow under each curl.
                row = (y + (x//4 % 2)*2) % 5
                tone += [12, 6, 1, -9, -24][(row - int(x % 4 in (1, 2))) % 5]
                tone += grain[x//3] - 16*y/h
            elif mat in ("wrap", "belt", "brass", "boot"):
                if y in (0, h-1):
                    tone -= 28
                elif y == 1:
                    tone += 26
                elif mat == "wrap" and (y+x//4) % 3 == 0:
                    tone -= 24
                elif mat == "belt" and x % 5 == 2 and y == 2:
                    color = "bc9153"
                elif mat == "boot" and y >= h-2:
                    tone -= 18
            else:
                tone += grain[x] * (1.5 if mat in ("wood", "hand") else .65)
                if mat in ("hem", "cloth", "coat") and h >= 8:
                    tone += 8 if x % 5 < 2 else -5
                    if y == h-3 or y == h-5 and x % 4 < 2:
                        color = "92764d"
                if mat == "hand" and y % 2 == 0:
                    tone -= 23
            skin.putpixel(pos, shade(color, tone))


for material, x, y, width, height, depth in atlas:
    paint(material, x+depth, y, width, depth, False)
    paint(material, x+depth+width, y, width, depth, False)
    for i, size in enumerate((depth, width, depth, width)):
        paint(material, x, y+depth, size, height, i == 1)
        x += size

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "argus.png")
glow.save(out / "argus_glow.png")
