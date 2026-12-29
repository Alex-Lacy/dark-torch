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


def ramp(colors):
    return ["#" + c for c in colors.split()]


coat = ramp("151819 202525 303432 414940 545f50 6a765f 929973 c4bf89")
hide = ramp("221e20 342928 493531 61453b 805d4b a37b60 d5ab80")
clay = ramp("2e2722 514335 756049 988061 b99f79")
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
    elif part in ("Tuft", "switchHair"):
        hair(4)
        line(coat[6], 0, h-2, w-1, h-1)
    elif part == "Skirt":
        hair(4)
        if face == "B":
            line(coat[6], 1, 0, 1, 3)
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
    elif part in ("Shield", "keel", "body", "rump", "Haunch", "Fore", "Hind", "bridge", "head"):
        hair(3 if part in ("bridge", "Shield", "Haunch") else 2)
        if part == "Shield" and side:
            pen.polygon([(0, 3), (4, 1), (8, 2), (11, 6), (10, 10), (3, 12), (0, 9)], hide[3])
            pen.polygon([(1, 4), (5, 2), (8, 3), (9, 7), (6, 10), (1, 8)], hide[4])
            scar(3, 2, 8)
            scar(6, 3, 5)
        if part == "keel" or (part in ("body", "rump") and face == "D"):
            fill(hide[3])
            if face == "D":
                pen.rectangle((2, 1, w-3, h-2), hide[4])
                scar(3, 2, 8)
                scar(6, 3, 4)
                line(hide[2], w-3, 4, w-5, 8, w-5, 11)
        if part in ("Fore", "Hind") and face not in "TD":
            for x in range(w):
                y = h-rng.choice([1, 2, 2, 3, 5])
                line(clay[2], x, y, x, h)
                pen.point((x, y), clay[3])
        if part == "bridge" and side:
            scar(2, 1, 5)
        if part == "rump" and face == "B":
            scar(1, 2, 6)
            scar(3, 3, 4)
    elif part.endswith("Shin"):
        fill(clay[3])
        if face not in "TD":
            stamp(rng.choice([
                ["2332", "3213", "4121", "1323", "3243", "2232"],
                ["1323", "3123", "3314", "4321", "1123", "2322"],
                ["3322", "2343", "1234", "3132", "3411", "2223"],
            ]), clay)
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
    elif part in ("rag", "fray"):
        fill(rose[1])
        line(rose[3], 0, 0, w, 0)
        line(rose[2], 1, 1, w-2, 1)
    elif part.endswith("Knot"):
        fill(hide[2])
        line(hide[5], 0, 0, 2, 1)
        pen.point((1, 0), rose[1])
    elif part in ("stem", "leaf"):
        fill("#475432")
        line("#93a355", 0, 0, w, 0)
    elif part in ("petals", "bud", "calyx", "sepal"):
        fill(rose[2])
        line(rose[4], 0, 0, w, 0)
        pen.point((1, 1), rose[3])
        if part == "petals" and top:
            glow.putpixel((u+1, v+1), (255, 176, 54, 255))
    else:
        mane = part.startswith("ridge") or part in ("Quill", "crest", "hackles")
        hair(5 if mane else 3)
        if mane and not top:
            for x in range(w):
                line(coat[7], x, 0, x, rng.randrange(2))
        if part == "Brow":
            line(coat[1], 0, h-1, w, h-1)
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
