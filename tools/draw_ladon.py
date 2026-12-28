"""Draw Ladon's silver scales, bark, fruit and emissive irises."""
from pathlib import Path
from random import Random
from PIL import Image

rng = Random(73)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
silver = "121c20 253236 364346 4e605f 667978 849592 a3afa7 bbc4b6 d8d9bc eee6ca".split()
gold = "34251a 59401e 795324 996b28 b28a36 c6a149 dbba60 f0d888".split()
wood = "100e0d 1b1613 251d18 32261e 443125 56412e 71583b".split()


def paint(p, tone, palette=silver):
    color = palette[max(0, min(len(palette) - 1, int(tone)))]
    skin.putpixel(p, tuple(bytes.fromhex(color)))


def box(u, v, w, h, d, kind):
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for f, (sx, sy, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                p = u+sx+x, v+sy+y
                dx, dy = abs(x-(width-1)/2), abs(y-(height-1)/2)
                noise = rng.choice([-1, 0, 0, 0, 0, 1])
                # Staggered rows of scales with a lip of reflected light.
                a = (x + 2*(y//3)) % 4
                b = y % 3
                lip = (1 if b == 0 and a in (1, 2) else
                       -1 if b == 2 or (b == 1 and a == 0) else 0)
                tone = 5 + lip + noise
                if f == 1:
                    tone = 7 - (y % 3 == 0)*2 + noise
                if kind in ("back", "neck") and f == 0:
                    diamond = dx/(width*.47) + dy/(height*.49)
                    if diamond < 1:
                        tone = (1 if diamond > .72 else 2 + lip) + noise
                    if diamond < .27:
                        tone = 6 + noise
                    if 1 <= diamond < 1.22:
                        tone = 8 + noise
                    if dx > width*.5-1.1:
                        tone -= 2
                if kind in ("flank", "neck") and f >= 2:
                    edge = y + max(0, 4 - abs(x % 10 - 5))
                    if edge < 5:
                        tone -= 3
                    if edge > height*.72:
                        tone = 7 + noise - (x % 4 == 0) - (y == height-1)
                    if 5 <= edge <= 6:
                        tone += 1
                if kind == "back" and f >= 2:
                    tone = (6 if y > h/2 else 4) + noise - (x % 4 == 0)
                if kind == "skull":
                    if f == 0:
                        stripe = abs(dx - y*.42)
                        tone = (2 if stripe < 2 else 7 if stripe < 3 else 5) + lip + noise
                    elif f >= 2:
                        tone = (7 if y < 2 else 1 if y < 7 else 6) + noise
                        if y == h-1:
                            tone = 2
                if kind == "nose":
                    if f == 0:
                        tone = (2 if dx < y*.36 else 6) + lip + noise
                    if f == 3 and 3 < dx < 5 and y in (1, 2):
                        tone = 0
                    if f >= 2 and y >= 4:
                        tone = 1 if y == 5 else 8
                if kind == "jaw":
                    tone = (1 if f == 0 or (f >= 2 and y == 0) else 7) + noise
                    if f >= 2 and x % 4 == 0:
                        tone -= 1
                if kind in ("lid", "eye"):
                    tone = 1
                    if width == 8 and f >= 2:
                        if kind == "lid":
                            seam = 2 if dx > 2 else 3
                            tone = (0 if y == seam else 7 if y == seam-1 else 4 + noise)
                        elif dx + dy*1.45 < 4.4:
                            if dx < 1 and dy < 2:
                                tone = 0
                            else:
                                color = "fff4ae" if y == 1 else "ffb126" if dy < 2 else "e36a0e"
                                for image in (skin, glow):
                                    image.putpixel(p, tuple(bytes.fromhex(color)))
                                continue
                if kind == "fruit":
                    level = 6 - int(dx*.6) - y//3 + noise
                    if f < 2:
                        level = 4 + noise - 3*(dx+dy < 2.5)
                    elif y == (3 if dx > 2 else 4):
                        level = 1
                    elif x == 2 and y in (1, 2):
                        level = 7
                    elif dx+dy >= 7:
                        level = 2
                    paint(p, level, gold)
                    continue
                paint(p, tone)


for v, w, length in [(0, 20, 25), (46, 18, 22), (88, 13, 17)]:
    box(0, v, w, w-6, length, "flank")
    box(96, v, w-6, w, length-1, "back")
box(0, 122, 12, 13, 19, "neck")
box(64, 122, 10, 11, 19, "neck")
box(128, 122, 8, 8, 8, "fruit")
box(128, 144, 2, 5, 8, "eye")
box(152, 144, 2, 5, 8, "lid")
box(0, 158, 16, 9, 14, "skull")
box(64, 158, 12, 6, 9, "nose")
box(0, 184, 13, 4, 18, "jaw")

# All branches sample the same field of interrupted vertical grain.
for u, v, w, h in [(184, 0, 64, 48), (162, 122, 8, 6)]:
    for x in range(w):
        grain = rng.randrange(1, 5)
        for y in range(h):
            if rng.randrange(8) == 0:
                grain = rng.randrange(0, 6)
            paint((u+x, v+y), grain + rng.choice([0, 0, 0, 1, -1]), wood)

folder = Path("src/main/resources/assets/darktorch/textures/entity/netzach")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "ladon.png")
glow.save(folder / "ladon_glow.png")
