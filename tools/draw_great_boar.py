"""Draw Calydon's hide and emissive details from the model's box UVs."""
from pathlib import Path
from random import Random
import re

from PIL import Image, ImageDraw

SRC = Path(__file__).resolve().parents[1] / "src/main"
OUT = SRC / "resources/assets/darktorch/textures/entity/netzach"
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(413)
# Advance to the start of the original head pattern, independent of body UVs.
for _ in range(13820):
    rng.getrandbits(32)


def ramp(colors):
    return ["#" + c for c in colors.split()]


coat = ramp("151819 202525 303432 414940 545f50 6a765f 929973 c4bf89")
hide = ramp("221e20 342928 493531 61453b 805d4b a37b60 d5ab80")
clay, crack = "#c9aa7c", "#806342"
bristle = ramp("211614 45281c a5592c")
straw = ramp("b8874d e2b868 ffe6a0")
clear = (0, 0, 0, 0)
bone = ramp("64412b 986638 be9259 dbba7d f2daa0 fff2c6")
rose = ramp("441d1e 78272a a9362b d95234 ff8951 ffd478")
wood = ramp("211d1a 38271b 5b3b24 98602e c99146 f8cb78")


def paint(name, face, u, v, w, h):
    part = name.removeprefix("left").removeprefix("right")
    tile = Image.new("RGBA", (w, h), coat[2])
    pen = ImageDraw.Draw(tile)
    side = face in "LR"
    front = face == "F"
    top = face == "T"

    def fill(c):
        pen.rectangle((0, 0, w-1, h-1), c)

    def line(c, *points):
        pen.line(points, c)

    def stamp(rows, colors):
        for y, row in enumerate(rows):
            for x, char in enumerate(row):
                pen.point((x, y), colors[int(char)])

    def scar(x, y, length):
        for i in range(length):
            a, b = x + i//2, y + i
            line(hide[2], a-1, b, a, b)
            pen.point((a+1, b), hide[6 if 0 < i < length-1 else 4])

    # Tapering locks along the grain. The two flanks run in opposite UV directions.
    def strands(palette=bristle):
        # Long locks continue to the edge even on faces shorter than eight.
        # Offset the resting pitch of the underlying bones.
        slope = {"Haunch": .62, "Lock": -.12, "Skirt": -.42, "rump": .12,
                 "withers": 0, "loin": 0, "crest": 0}.get(part, .2)
        fill(palette[0])
        for x in range(w):
            for y in range(h):
                phase = (y - round(x*slope) if side else x) % 5
                if phase < 2:
                    pen.point((x, y), palette[1])
                if (side and x >= w-2 and phase < 2) or (not side and not top and y == 0):
                    pen.point((x, y), palette[2])

    def hair(tone):
        fill(coat[tone])
        for y in range(-2, h, 2):
            for x in range(-5, w, 4):
                a = x + rng.randrange(4)
                b = y + rng.randrange(2)
                length = rng.randrange(3, 8)
                shade = tone + rng.choice([-1, 0, 0, 1])
                for i in range(length):
                    if side:
                        px, py = a+i, b+i//4
                    elif top:
                        px, py = b+i//6, a+i
                    else:
                        px, py = a+(1 if a>w//2 else -1)*(i//3), b+i
                    pen.point((px, py), coat[shade])
                    if i < length//2:
                        pen.point((px, py+1) if side else (px+1, py), coat[shade+1])

    if part == "Socket":
        fill("#130f0d")
        if front or side:
            line("#a53816", 0, 1, 2, 1)
            if front or (face == "L") == name.startswith("left"):
                glow.putpixel((u+1, v+1), (255, 196, 49, 255))
                pen.point((1, 1), "#ffe079")
    elif part == "nose":
        fill(hide[1])
        if front:
            stamp(["234545432", "341232143", "410020014", "310030013",
                   "231343132", "123222321"],
                  ramp("0e0b0c 26181a 47292a 704039 99564a e6a481"))
        elif top:
            line(hide[4], 1, 0, 7, 0)
    elif part in ("Ear", "Torn"):
        hair(2)
        if front and part == "Ear":
            stamp(["11221", "12331", "23441", "24431", "23321", "13211",
                   "12111", "11111"], hide)
    elif part in ("Fang", "Point", "edge", "Grinder", "Hook", "Root", "chip"):
        tone = dict(Fang=3, Point=4, edge=5, Grinder=2, Hook=4, Root=1, chip=3)[part]
        fill(bone[tone])
        if not top:
            line(bone[max(0, tone-1)], 0, 0, 0, h)
            if w > 1:
                line(bone[min(5, tone+1)], w-1, 0, w-1, h//2)
            if part == "Fang":
                line(bone[1], 0, h-3, w-1, h-1)
            if name == "rightPoint":
                line(bone[1], 0, 1, 1, 0)
        if name == "rightPoint" and top:
            fill(bone[2])
    elif part in ("Lip", "jaw", "muzzle"):
        fill(hide[3])
        if not top:
            y = 0 if part == "jaw" else h-1
            line("#180f11", 0, y, w, y)
            line(hide[5], 1, y+1 if y == 0 else y-1, w//2, y+1 if y == 0 else y-1)
    elif part in ("head", "bridge"):
        hair(3 if part == "bridge" else 2)
        if part == "bridge" and side:
            scar(2, 1, 5)
    elif part == "Mantle":
        fill(clear)
        if side:
            for x, length in enumerate([2, 2, 4, 4, 3, 2, 2, 3, 4, 6, 6]):
                line(bristle[(x//2) % 2], x, 0, x, length-1)
                pen.point((x, length-1), bristle[2])
        elif top:
            fill(bristle[1])
    elif part == "Shield":
        strands()
        if side:
            fill(hide[4])
            pen.polygon([(11, 0), (11, 11), (6, 11), (10, 8), (8, 8),
                         (11, 5), (9, 5)], bristle[0])
            line(bristle[1], 11, 7, 9, 10)
            for x, start in [(3, 3), (6, 2), (9, 3)]:
                for y in range(start, 11):
                    px = x - (y-start)//3
                    pen.point((px+1, y), hide[1])
                    pen.point((px, y), "#f1be89")
            for x, depth in enumerate([4, 2, 1, 1, 0, 0, 0, 1, 1, 2, 3, 5]):
                if depth:
                    line(bristle[0], x, h-depth, x, h)
        elif face == "D":
            fill(bristle[0])
    elif part in ("keel", "body", "rump", "Haunch", "Fore", "Hind"):
        strands()
        if part == "keel" or (part in ("body", "rump") and face == "D"):
            fill(hide[3])
            if face == "D":
                pen.rectangle((2, 1, w-3, h-2), hide[4])
                scar(3, 2, 8)
                scar(6, 3, 4)
                line(hide[2], w-3, 4, w-5, 8, w-5, 11)
        if part in ("Fore", "Hind") and face not in "TD":
            wave = (3, 4, 4, 3, 2, 2, 3, 3)
            for x in range(w):
                line(clay, x, h-wave[x], x, h)
            line(crack, 1, h-1, 2, h-2, 2, h-3)
            line(crack, 2, h-2, 4, h-2)
        if part == "rump" and face == "B":
            scar(1, 2, 6)
            scar(3, 3, 4)
    elif part.endswith("Shin"):
        fill(clay)
        if face not in "TD":
            line(crack, 1, 0, 2, 2, 1, 3, 2, 5)
            line(crack, 0, 4, 1, 3)
            line(crack, 2, 2, 3, 1)
    elif part.endswith("Hoof"):
        fill("#211e1a")
        if front:
            stamp(["23032", "34043", "12021"], ramp("100e0e 211e1a 393129 544b3b 75684e"))
        elif side:
            line("#574c3e", 0, 0, 3, 1)
    elif part in ("lance", "shard", "splinter"):
        fill(wood[3 if front else 2])
        line(wood[4], 0, 0, 0, h//3)
        pen.point((0, 0), wood[5])
    elif part in ("vine", "briar", "thorn", "twig", "fork"):
        fill(wood[1])
        line(wood[3], 0, 0, w, 0)
        for x in range(2, w, 4):
            line(wood[0], x, 0, x+1, 1)
    elif part in ("lanceBand", "shardBand"):
        fill("#a77539")
        pen.point((0, 0), "#f0c168")
    elif part == "banner":
        fill(clear)
        if side:
            folds = ("#632a22", "#913f30", "#52221f", "#753127", "#632a22")
            for x, length in enumerate([6, 8, 5, 7, 4]):
                line(folds[x], x, 0 if x < 3 else 1, x, length-1)
    elif part.endswith("Knot"):
        fill(hide[2])
        line(hide[5], 0, 0, 2, 1)
        pen.point((1, 0), rose[1])
    elif part == "stem":
        fill("#475432")
        line("#93a355", 0, 0, w, 0)
    elif part == "pistil":
        fill("#392017" if side else "#6a5123")
        if face == "R":
            pen.point((0, 0), "#ac6622")
    elif part.startswith("petal"):
        fill("#ff823f")
        if face not in "TD":
            line("#ffd178", 0, 0, w, 0)
            line("#ec4424", 0, 2, w, 2)
        elif top:
            fill("#ff9460")
    elif part in ("Brow", "Cheek", "crown"):
        hair(3)
        if part == "Brow":
            line(coat[1], 0, h-1, w, h-1)
    elif part.startswith("ridge") or part in ("Quill", "crest", "hackles"):
        strands(straw)
        if side or front:
            line(straw[2], 0, 0, w, 0)
        if top:
            for x in range(0, w, 4):
                line(straw[2], x, 0, x, h)
    else:
        strands()
    if face == "R":
        tile = tile.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    skin.paste(tile, (u, v))


model = (SRC / "java/darktorch/client/GreatBoarModel.java").read_text()
boxes = re.findall(r'addOrReplaceChild\("(\w+)",\s*CubeListBuilder.create\(\)'
                   r'\.texOffs\((\d+), (\d+)\).addBox\(([^)]+)\)', model)
assert len(boxes) == model.count(".addBox(") > 0
for name, u, v, args in boxes:
    u, v = int(u), int(v)
    w, h, d = (int(float(n.rstrip("F"))) for n in args.split(", ")[3:])
    paint(name, "T", u+d, v, w, d)
    paint(name, "D", u+d+w, v, w, d)
    for face, width in zip("RFLB", (d, w, d, w)):
        paint(name, face, u, v+d, width, h)
        u += width

skin.save(OUT / "great_boar.png")
glow.save(OUT / "great_boar_glow.png")
