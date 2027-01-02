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

# Draw the whole textile first, then wrap each five-pixel section.
cloth = Image.new("RGBA", (30, 18))
ink = ImageDraw.Draw(cloth)
for y in range(18):
    for x in range(30):
        edge = min(y, 17-y)
        depth = 29-x - int(edge*1.2)
        if depth < 0:
            continue
        tone = [3, 4, 4, 5, 4, 4, 3, 3, 4][(x+y//6) % 9]
        if edge == 0 or x == 0 or depth == 0:
            tone = 1
        elif edge == 2 or x == 2 or depth == 2:
            tone = 2 if (x+y) % 4 else 5
        ink.point((x, y), linen[tone])
for j, row in enumerate([" ###   ### ", "##  ###  ##", "# # ### # #", "###1###1###",
                         "    ###    ", "    # #    ", "    ###    ", "     #     ", "     #     "]):
    for i, c in enumerate(row):
        if c != " ":
            ink.point((7+i, 4+j), linen[0 if c == "1" else 1])
for x, y, w, h in [(4, 11, 4, 5), (18, 3, 4, 3), (15, 13, 3, 4)]:
    ink.rectangle((x, y, x+w-1, y+h-1), linen[3], linen[2])
    for j in range(0, h, 2):
        ink.line((x-1, y+j, x, y+j), linen[5])
        ink.point((x+w-1, y+j), linen[1])
for i in range(6):
    u = 14*i
    piece = cloth.crop((5*i, 0, 5*i+5, 18))
    skin.paste(piece, (u, 71))
    skin.paste(piece.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (u+6, 71))
    skin.paste(piece.crop((4, 0, 5, 18)), (u+5, 71))
    skin.paste(piece.crop((0, 0, 1, 18)), (u+11, 71))
    pen.rectangle((u+5, 66, u+6, 70), linen[2])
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
..0408aaa800000
..030997899aa80
..060a77799880
..06098080970
..060998789880
..0208879978880
..03000008800000
..060....00
..060
..020
..030
..060
..00
""", [wood[0], *gold[1:], wood[3], *linen[1:5]])
sprite("gideons_fleece", """
...........00
..........0120
.....000..0210
...0056500430
..05665656540
.0455445665540
.05654655445650
045445654455540
035556545554330
.0344455533400
..003333340d0
....00000.0c0
.......0...0
......0d0
......0b0
.......0
""", palette("30252a 503831 84604a b58c60 dbb77e f4dba3 fff5d5") + linen[:4] +
       palette("367582 63b6be b6f3e3"))

# Four wool tiles and smaller swatches for keratin, water and gloved hands.
fleece = Image.new("RGBA", (32, 32))
wool = palette("8f643e b68c58 cda873 e5c38a f2d9a6 fff1cc")
water = palette("244c56 346575 509698 74c7bf a4e7d7 efffea")
for tile, ramp in enumerate([wool, wool, wood, water, wool, wool, iron, gold]):
    for y in range(8):
        for x in range(8):
            if ramp == wool:
                pattern = ["34433443", "45544554", "45434543", "33243223",
                           "24555434", "34544345", "43223454", "34344332"]
                k = int(pattern[(y+tile*3) % 8][(x+tile) % 8])
                if tile in (4, 5):
                    k -= y//4
            else:
                k = max(0, [2, 4, 3, 2, 1, 3, 4, 3][x] + (y == 0) - y//4)
            fleece.putpixel((8*(tile % 4)+x, 8*(tile//4)+y),
                            tuple(bytes.fromhex(ramp[k][1:])) + (255,))
# Extend the wool field for the broad underside.
fleece.paste(fleece.crop((0, 0, 16, 16)), (0, 16))
save(fleece, "block/gideons_fleece")
