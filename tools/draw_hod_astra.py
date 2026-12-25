"""Draw the Halls of Hod. Run from any directory with Pillow installed."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "art/blocks/hod"
OUT.mkdir(parents=True, exist_ok=True)

# Walnut, honey brass, vellum
WOOD = "21151a 301c1c 422422 552e25 693928 81482d 995d38 b87949"
GOLD = "70402a 98592c b97a39 d99b49 f2c369 ffe196"
PAPER = "aa7247 ca945d e4b877 f4d292 ffe6ae"


def start(colors=WOOD, base=0):
    global im, palette
    palette = ["#" + c for c in colors.split()]
    im = Image.new("RGBA", (16, 16), palette[base] if base is not None else 0)


def save(name):
    im.save(OUT / (name + ".png"))


def box(x, y, w, h, c):
    im.paste(palette[c], (x, y, x + w, y + h))


def stamp(x, y, rows):
    for j, row in enumerate(rows.split()):
        for i, c in enumerate(row):
            if c != ".":
                box(x+i, y+j, 1, 1, int(c, 16))


def rim(x, y, w, h, light, dark):
    box(x, y, w, 1, light)
    box(x, y, 1, h, light)
    box(x+1, y+h-1, w-1, 1, dark)
    box(x+w-1, y+1, 1, h-1, dark)


def flecks(seed, count, shades, length=3, vertical=False):
    rng = Random(seed)
    for _ in range(count):
        x, y = rng.randrange(16), rng.randrange(16)
        c = rng.choice(shades)
        for i in range(rng.randint(1, length)):
            box((x+i*(not vertical)) % 16, (y+i*vertical) % 16, 1, 1, c)


start("c08c60 ca9869 d4a573 daae7c dfb582 e5bd8c ebc595", 4)
flecks(21, 45, [3, 3, 5, 5, 6], 4)
stamp(2, 4, "332. .122 ..35")
stamp(10, 12, ".32 235")
save("hall_plaster")

start(WOOD+" "+GOLD, 3)
flecks(12, 50, [2, 4], 5, True)
rim(1, 5, 14, 10, 1, 6)
rim(2, 6, 12, 8, 2, 5)
rim(3, 7, 10, 6, 5, 2)
for y, c in enumerate([2, 7, 5, 1, 4]):
    box(0, y, 16, 1, c)
box(0, 15, 16, 1, 1)
save("hall_wainscot")

start(base=4)
flecks(5, 64, [3, 5, 5, 6], 6)
for j, joint in enumerate([3, 12, 7, 0]):
    y = 4*j
    box(0, y+3, 16, 1, 2)
    box(joint, y, 1, 3, 2)
    box(joint+1, y, 3, 1, 6)
save("hallwood_planks")

start(base=3)
flecks(17, 59, [2, 4, 5], 7, True)
for x, c in enumerate("1524633343352141"):
    if c != "3":
        box(x, 0, 1, 16, int(c))
flecks(15, 12, [3, 4], 3, True)
save("hallwood_post")

start(base=4)
for i in range(0, 8, 2):
    rim(i, i, 16-i*2, 16-i*2, 3, 2)
flecks(15, 32, [3, 4, 5], 3)
stamp(0, 1, "12 .12 ..12 ...1")
save("hallwood_post_top")

start("47241e 6f3c28 78412a 884e30 985b37 ac6c40 bf824d")
rng = Random(2)
for x in (0, 8):
    for y in (0, 8):
        for j in range(8):
            tone = rng.choice([3, 4, 4])
            for i in range(8):
                c = rng.choice([1, 2]) if j in (3, 7) or i == 7 else tone+rng.choice([-1, 0, 0, 0, 1])
                u, v = (i, j) if x == y else (j, i)
                box(x+u, y+v, 1, 1, c)
save("hall_parquet")

start("60332a 753a2b 894431 974d35 a55638 b36140 be704b cc8056", 4)
flecks(3, 75, [3, 3, 5, 5, 6])
for y, joint in [(0, 2), (8, 10)]:
    box(0, y, 16, 1, 1)
    box(joint, y, 1, 8, 1)
    box(0, y+1, 16, 1, 6)
    box(joint, y+1, 1, 1, 2)
    box(joint+1, y+1, 1, 5, 5)
    stamp(joint-1, y+6, "312 210")
flecks(9, 14, [3, 4], 2)
save("hall_flagstone")

start(WOOD+" "+GOLD, 2)
flecks(4, 28, [3, 1])
for i, (a, b) in enumerate([(5, 2), (4, 3), (7, 4), (1, 6), (0, 4)]):
    rim(i, i, 16-2*i, 16-2*i, a, b)
stamp(6, 6, ".44. 4ba4 4984 .44.")
save("hall_ceiling")

# Each binding specifies its own width, headroom and tooling.
BOOKS = WOOD + " 742f24 a4482e 495046 69705a 9a6239 cd9353 aa7952 513038"


def recesses():
    for y in (0, 8):
        box(0, y+5, 16, 1, 1)
        box(0, y+6, 16, 1, 5)
        box(0, y+7, 16, 1, 2)
        box(2+y, y+6, 4, 1, 6)


def shelves(name, rows, colors=BOOKS):
    start(colors)
    recesses()
    for y, row in zip((0, 8), rows):
        stamp(0, y, row)
    if name == "charred_shelf":
        stamp(4, 5, "1..45.. 2010234 .1100..")
        stamp(11, 13, "442.1 55301 ..110")
        stamp(1, 11, ".45. 3345 2..3")
    save(name)


shelves("archive_shelf", [
    """..a...38.....f..
       98ba5.499.c3.584
       d8da4f489cd35d94
       98ba45489cd36994
       98aa45488c635884
       584a334584534583""",
    """...8d.....a..39.
       4ac8c.53.5ba.498
       5bc8c984.5da6498
       5acd8984f5ba64d8
       4bc889d455aa5498
       4a58585334a43485"""])
shelves("archive_shelf_worn", [
    """..3...a....8....
       .54...b3.5.94..a
       .653.5a4.5.856.b
       4854.5a4.4.d54.a
       4854.c9454.854.a
       3843.58443.834.a""",
    """8...45.......a..
       9.a.45..3.85.b..
       9.b.c5.45.954ac.
       8.a.4954..854a5.
       84a.4954.5854a5.
       54a.3843.484345."""])
shelves("archive_shelf_empty", [
    """................
       ..111111111111..
       .11121111121111.
       .11221111121111.
       .11221111221111.
       2223322222222332""",
    """................
       .11111111111111.
       111112111111211.
       111112111112211.
       111112111112211.
       2222233322222222"""])

start(WOOD+" "+PAPER)
for y, row in enumerate(["03", "21", "42"]):
    for x, kind in enumerate(row):
        stamp(x*8, y*5, [
            ".......4 .......4 ..988..4 .8aba9.4 55655556",
            ".......4 .......4 .......4 .......4 65555656",
            ".......4 .88....4 .a9988.4 .8baaa.4 55655656",
            ".......4 .....8.4 ..8.89.4 .9a8aa.4 56555556",
            ".......4 ..888..4 .9baa9.4 .89888.4 55565556"
        ][int(kind)])
box(0, 15, 16, 1, 2)
save("pigeonholes")

start(WOOD+" "+GOLD, 4)
flecks(2, 60, [3, 5])
for x in (0, 8):
    for y in (0, 8):
        rim(x, y, 8, 8, 6, 1)
        stamp(x+1, y+1, "388883 8dccb8 388883 .2112. .abb9. .3223.")
save("card_drawers")

start(WOOD+" "+PAPER)
for y in (0, 8):
    for x in (0, 8):
        stamp(x, y, "43212343 31...123 2.....13 1.....13 1.....13 1.....13 65555665 32222332")
        if x == y:
            stamp(x+1, y+1, "..aa.. .b18a. ..88.. .a..9. b08a18 .8..8.")
        else:
            stamp(x+1, y+2, "....a. .ab.89 b09a18 .88.8.")
save("scroll_niches")

start("4a261e 68341e 834320 9a5426 b26c2e c38136 d09340 e4ac51 f3c969 ffdf8d")
for y, c in enumerate("0235679865432210"):
    box(0, y, 16, 1, int(c))
for x, c in [(2, "1356789976543321"), (3, "0234568754321100"), (4, "0123457643211100")]:
    for y, v in enumerate(c):
        box(x, y, 1, 1, int(v))
save("hall_brass")

start(WOOD+" "+GOLD+" fff2b4 fffddd", 15)
for i, pair in enumerate([(2, 1), (11, 8), (9, 3), (12, 11), (13, 13), (14, 14)]):
    rim(i, i, 16-2*i, 16-2*i, *pair)
for x in (2, 12):
    for y in (2, 12):
        stamp(x, y, "ba 93")
stamp(6, 2, "8998 .aa. .cc.")
stamp(6, 11, ".cc. .aa. 8998")
save("hall_lamp")

LEAD = "1e1c23 29272e 35333a 413e43 4a484c 565257 615d60 716d6e 88817b"
start(LEAD, 4)
flecks(39, 70, [3, 5, 5], 5, True)
rim(0, 0, 16, 16, 6, 2)
for x in (1, 13):
    for y in (1, 13):
        stamp(x, y, "74 32")
save("lead_sheet")

start(LEAD, 3)
flecks(7, 35, [2, 4], 6, True)
for x in (0, 7, 14):
    box(x, 0, 1, 16, 1)
    box(x+1, 0, 1, 16, 5)
for y in (1, 11):
    box(0, y, 16, 4, 1)
    box(0, y, 16, 1, 6)
    box(0, y+1, 16, 2, 4)
    for x in (2, 12):
        stamp(x, y+1, "84 32")
stamp(5, 4, "156661 165541 165001 165001 165041 165541 122221")
save("lead_door_leaf")

start("141116 201b20 2b2426 382c2b 473630 5b4236", 2)
flecks(16, 70, [1, 1, 3, 4], 6, True)
stamp(3, 0, "0..4 10.3 .010 ..0. ..0. .01. 00.. 0...")
stamp(10, 7, "...0 ..01 ..0. .01. 00.. 10.. .0.. .01. ..0.")
save("charred_hallwood")

shelves("charred_shelf", [
    """.....2..........
       .2...3...1..21..
       .3..13..12..32..
       12.124..32.1321.
       12.123.134.12321
       1231223322111221""",
    """...1.......1....
       ...21.....12....
       .1.32..1..23..1.
       12.23.12..32..2.
       23.24.233.231.31
       12.223232.122321"""],
    "110e12 20191c 302629 423433 736057 382b29 443531")

start(WOOD+" "+GOLD, None)
stamp(1, 4, ".222222222222. 2bcccccccccb82 2a888888888892 293cc3c33cc382 2933c3cc3c3382 293cc3333cc382 28999999999982 .111111111111.")
save("shelfmark")

start(PAPER+" 80402a", None)
stamp(1, 2, """....1111......
              ....23331111..
              .11123333332..
              .23231001132..
              .23233333332..
              .23231110132..
              .23233333332..
              122231001132..
              232233333532..
              232111233332..
              232222111111..
              11111111......""")
save("loose_paper")
