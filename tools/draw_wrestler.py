"""Paint the Wrestler's ceramic fragments, gold repairs and woven mantle."""
from pathlib import Path
from random import Random

from PIL import Image

# Atlas entries in model order, with the upper-left UV and box dimensions.
BOXES = [
    (0, 0, 10, 5, 6, 'wrap'),
    (32, 0, 9, 9, 6, 'belly'),
    (62, 0, 12, 8, 7, 'chest'),
    (100, 0, 7, 5, 5, 'neck'),
    (124, 0, 11, 3, 7, 'sash'),
    (160, 0, 6, 3, 6, 'marble'),
    (184, 0, 6, 3, 6, 'marble'),
    (208, 0, 8, 8, 8, 'face'),
    (240, 0, 1, 2, 1, 'nose'),
    (0, 16, 6, 3, 4, 'chin'),
    (20, 16, 10, 2, 11, 'crown'),
    (62, 16, 10, 10, 2, 'cloth'),
    (86, 16, 2, 10, 10, 'rim'),
    (110, 16, 2, 10, 10, 'rim'),
    (134, 16, 10, 2, 2, 'hem'),
    (158, 16, 6, 5, 6, 'cap'),
    (182, 16, 5, 8, 5, 'upper'),
    (202, 16, 5, 6, 5, 'arm'),
    (222, 16, 4, 4, 4, 'wrist'),
    (238, 16, 3, 3, 4, 'palm'),
    (0, 36, 3, 2, 4, 'digits'),
    (14, 36, 2, 2, 2, 'thumb'),
    (22, 36, 2, 2, 3, 'light'),
    (32, 36, 2, 4, 4, 'relic'),
    (44, 36, 2, 3, 3, 'break'),
    (54, 36, 4, 1, 2, 'fingers'),
    (66, 36, 4, 1, 2, 'fingers'),
    (78, 36, 3, 1, 2, 'fingers'),
    (88, 36, 2, 1, 2, 'fingers'),
    (96, 36, 2, 2, 2, 'relic'),
    (104, 36, 5, 8, 7, 'skirt'),
    (128, 36, 5, 4, 5, 'knee'),
    (148, 36, 4, 9, 4, 'shin'),
    (164, 36, 4, 2, 4, 'ankle'),
    (180, 36, 4, 3, 7, 'foot'),
    (202, 36, 6, 5, 6, 'cap'),
    (226, 36, 5, 8, 5, 'upper'),
    (0, 51, 5, 6, 5, 'arm'),
    (20, 51, 4, 4, 4, 'wrist'),
    (36, 51, 3, 3, 4, 'palm'),
    (50, 51, 3, 2, 4, 'digits'),
    (64, 51, 2, 2, 2, 'thumb'),
    (72, 51, 2, 4, 4, 'relic'),
    (84, 51, 2, 3, 3, 'break'),
    (94, 51, 4, 1, 2, 'fingers'),
    (106, 51, 4, 1, 2, 'fingers'),
    (118, 51, 3, 1, 2, 'fingers'),
    (128, 51, 2, 1, 2, 'fingers'),
    (136, 51, 2, 2, 2, 'relic'),
    (144, 51, 5, 8, 7, 'skirt'),
    (168, 51, 5, 4, 5, 'knee'),
    (188, 51, 4, 9, 4, 'shin'),
    (204, 51, 4, 2, 4, 'ankle'),
    (220, 51, 4, 3, 7, 'foot'),
    (0, 66, 4, 2, 5, 'relic'),
    (18, 66, 3, 2, 3, 'break'),
    (30, 66, 1, 4, 2, 'grip'),
    (36, 66, 1, 5, 2, 'grip'),
    (42, 66, 1, 5, 2, 'grip'),
    (48, 66, 1, 4, 2, 'grip'),
    (54, 66, 2, 2, 3, 'relic'),
    (64, 66, 4, 8, 2, 'fold'),
    (76, 66, 2, 1, 4, 'digits'),
    (88, 66, 4, 5, 3, 'marble'),
    (102, 66, 4, 8, 2, 'fold'),
    (114, 66, 2, 1, 4, 'digits'),
    (126, 66, 4, 5, 3, 'marble'),
    (140, 66, 4, 3, 2, 'sash'),
]
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(32)
ivory = "706354 998975 b8ac94 d3cab4 e5dfcd f5f1df fffbe9".split()
teal = "0c1720 11252c 193539 23494a 30605d 457771 659389".split()
gold = "593716 8d531d b47726 d79932 f4bf4b ffdf80 fff6ba".split()


def paint(x, y, color, lit=False):
    skin.putpixel((x, y), tuple(bytes.fromhex(color)) + (255,))
    if lit:
        glow.putpixel((x, y), (255, 201, 80, 255))


def panel(x, y, w, h, kind, side):
    cloth = kind in ("skirt", "cloth", "rim", "fold", "hem", "crown", "wrap", "sash")
    old = kind in ("relic", "break", "fingers", "grip")
    front = side == 1
    for i in range(w):
        for j in range(h):
            shade = 4 + rng.choice([-1, 0, 0, 0, 0, 0, 1]) - (j == h-1) - (i == w-1)
            shade -= (side in (0, 2, 5)) + old
            if cloth:
                shade += (i % 4 == 1) - (i % 4 == 3) - 1
            if kind in ("grip", "digits", "foot") and j == h-1:
                shade -= i % 2
            if kind in ('grip', 'fingers'):
                shade += int(side == 1) - int(side in (2, 5))
            color = (teal if cloth else ivory)[max(0, min(6, shade))]
            if ((kind in ("fold", "skirt") and j == h-2)
                    or (kind == "rim" and (front or i == 0))
                    or (kind in ("sash", "hem") and j == 0)
                    or (kind == "fold" and i == 1 and j in (1, 3, 5))
                    or (kind == "break" and side in (0, 2, 4))
                    or kind == "light"):
                color = gold[max(1, min(6, shade+1))]
            paint(x+i, y+j, color, kind == "light")
    if cloth or kind in ("light", "nose", "digits", "thumb", "palm", "foot"):
        return

    def seam(points):
        for n, (i, j) in enumerate(points):
            if 0 <= i < w and 0 <= j < h:
                paint(x+i, y+j, gold[rng.randint(3, 5)], n % 3 == 1)

    if kind == "face" and front:
        for j, row in enumerate(["21111112", "32444323", "45444454", "10033001",
                                 "32244223", "54355345", "44555544", "34344343"]):
            for i, value in enumerate(row):
                paint(x+i, y+j, ivory[int(value)] if value != "0" else "392c21")
        seam([(2,0),(3,1),(3,2),(4,3),(5,4),(6,5),(7,5),(1,1),(0,2),(0,5),(1,6)])
    elif kind == "chin" and front:
        for i in range(1, 5):
            paint(x+i, y, ivory[1])
        seam([(4,1),(5,2)])
    elif kind == "chest" and front:
        seam(list(enumerate([1,2,2,3,3,4,4,3,2,2,1,1])))
        seam([(6,0),(5,1),(5,2),(6,3),(6,5),(5,6),(5,7),(8,4),(9,5),(10,5),(11,6)])
    elif kind in ('marble', 'knee', 'wrist', 'ankle') and side != 3:
        return
    elif side < 4 and kind not in ("grip", "fingers") and (not old or side == 0):
        seam([(i, h//2 + round((i-w//2)*0.45) + rng.choice([0, 0, -1])) for i in range(w)])
        if h >= 5 and (side == 3 or kind in ('face', 'arm', 'cap')):
            seam([(w//2 + (j//2)%2, j) for j in range(h//2, h)])


for u, v, width, height, depth, material in BOXES:
    cursor = u
    for side, span in enumerate((depth, width, depth, width)):
        panel(cursor, v+depth, span, height, material, side)
        cursor += span
    for side in (4, 5):
        panel(u+depth+(side-4)*width, v, width, depth, material, side)

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/tiferet"
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "wrestler.png")
glow.save(out / "wrestler_glow.png")
