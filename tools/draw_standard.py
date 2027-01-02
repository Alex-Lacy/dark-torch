"""Draw the standard, fleece and their inventory sprites from the repository root."""
from pathlib import Path
from PIL import Image, ImageDraw

base = Path("src/main/resources/assets/darktorch/textures")


def save(image, name):
    path = base / (name + ".png")
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)


def palette(s):
    return ["#" + c for c in s.split()]


gold = palette("482b20 814620 b6752d e8aa42 ffda72 fff2ad")
wood = palette("291f20 48302a 664335 895b3f b48050 dca862")
iron = palette("221f24 343239 544e50 766b63 a39378 dcc599")
linen = palette("515153 777779 999999 b9b9b9 d3d3d3 ececec")
skin = Image.new("RGBA", (128, 128))
save(skin, "entity/relic/standard_glow")
pen = ImageDraw.Draw(skin)


def metal(u, v, w, h, colors):
    for y in range(h):
        for x in range(w):
            value = [3, 4, 2, 1, 3, 2][x % 6]
            if y == h - 1:
                value = 0
            elif y in (1, 3):
                value += 1
            pen.point((u+x, v+y), colors[value])


for y in range(60):
    for x in range(8):
        pen.point((x, y), wood[1 + x % 2 + (x+y//7) % 3])
metal(10, 0, 12, 10, iron)
metal(10, 12, 12, 14, wood)
for y in range(15, 26):
    for x in range(12):
        pen.point((10+x, y), wood[[1, 4, 3, 2][(y+x//2) % 4]])
for rect in [(24, 0, 16, 7), (24, 9, 12, 5), (42, 0, 18, 9),
             (62, 0, 12, 6), (76, 0, 8, 4), (86, 0, 8, 4),
             (98, 0, 10, 8), (110, 0, 4, 3)]:
    metal(*rect, gold)
for x in (64, 68):
    pen.point((x, 4), gold[0])
for x in (98, 103):
    for j, row in enumerate(["3442", "5021", "3134", "1221"]):
        for i, c in enumerate(row):
            pen.point((x+i, 4+j), gold[int(c)])

# A single broad band crosses the field. The split runs back from both tips.
cloth = Image.new("RGBA", (64, 18))
ink = ImageDraw.Draw(cloth)
for y in range(18):
    for x in range(64):
        edge = min(y, 17-y)
        depth = 63-x - int(edge*3.75)
        if depth < 0:
            continue
        tone = [4, 4, 5, 4, 4, 4, 3, 3, 4, 4, 4][(x+y//7) % 11]
        if 11 <= x < 19:
            tone -= 2
        if edge == 0 or x == 0 or depth == 0:
            tone = 2
        ink.point((x, y), linen[tone])
for x, y, w, h in [(4, 11, 4, 5), (22, 2, 6, 4), (29, 12, 4, 5),
                   (37, 3, 4, 3), (46, 15, 5, 2)]:
    ink.rectangle((x, y, x+w-1, y+h-1), linen[3], linen[2])
    for j in range(0, h, 2):
        ink.line((x-1, y+j, x, y+j), linen[5])
        ink.point((x+w-1, y+j), linen[1])
for i in range(8):
    u, v = 20*(i % 4), 64+30*(i//4)
    piece = cloth.crop((8*i, 0, 8*i+8, 18))
    skin.paste(piece, (u, v+8))
    skin.paste(piece.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (u+9, v+8))
    # Only one end face at each hinge.
    skin.paste(piece.crop((7, 0, 8, 18)), (u+8, v+8))
    pen.rectangle((u+8, v, u+9, v+7), linen[2])
save(skin, "entity/relic/standard")


def sprite(name, rows, colors):
    image = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        for x, c in enumerate(row):
            if c != ".":
                image.putpixel((x, y), tuple(bytes.fromhex(colors[int(c, 16)][1:])) + (255,))
    save(image, "item/" + name)


sprite("standard", """
..00.0
.054530
.032300000
..040a77aa900000
..030a77aaa9980
..060977aa900
..060a77990
..060a77aa900
..0209779aa9980
..03000008800000
..060....00
..060
..020
..030
..060
..00
""", [wood[0], *gold[1:], wood[3], *linen[1:5]])
sprite("gideons_fleece", """
............00
.000.......0120
.0650000000520
..05656565650
...0454654550
..05656556540
...0456556540
..05654565650
...0565654540
..056544465b50
.0655000004bc0
.0400......0d0
..0.........0
...........0d0
...........0b0
............0
""", palette("30252a 503831 84604a b58c60 c9bda7 eee5cf fffdf2") + linen[:4] +
       palette("367582 63b6be b6f3e3"))

# Curl highlights turn around a small pocket of shadow.
fleece = Image.new("RGBA", (32, 32))
wool = palette("786f64 a19683 c5baa4 ded6c3 f2ecd9 fffdf1")
wet = palette("394848 455557 546a69 738a84 8b9f94 b1bdb0")
water = palette("244c56 346575 509698 74c7bf a4e7d7 efffea")
pattern = ["45543444", "54254555", "54543425", "34425454",
           "45543443", "52454554", "54435425", "34345443"]
for tile, ramp in enumerate([wool, wool, wood, water, wool, wool, wet, wet,
                             wool, wool, wet, wet, wool, wool]):
    for y in range(8):
        for x in range(8):
            if ramp in (wool, wet):
                k = int(pattern[(y+tile*3) % 8][(x+tile) % 8])
                if tile in (4, 5):
                    k -= min(2, y)
                if tile == 6 and x < 2:
                    ramp_here = wool
                else:
                    ramp_here = ramp
            else:
                ramp_here = ramp
                k = max(0, [2, 4, 3, 2, 1, 3, 4, 3][x] + (y == 0) - y//4)
            fleece.putpixel((8*(tile % 4)+x, 8*(tile//4)+y),
                            tuple(bytes.fromhex(ramp_here[k][1:])) + (255,))
save(fleece, "block/gideons_fleece")
