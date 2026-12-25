"""Draws some of Malkuth's blocks in indexed pixels, over what draw_malkuth_blocks.py drew. Run it after that one, from anywhere: python3 tools/draw_malkuth_astra.py"""
from pathlib import Path
from random import Random
from PIL import Image, ImageDraw, ImageOps

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/block/abyss"
# The rest are drawn here too, but the ones in draw_malkuth_blocks.py were the better of the two.
CHOSEN = {"black_earth", "pitch", "burning_pitch", "fen_mud", "fire_temple_brick", "fire_temple_plaster", "fire_temple_plaster_sooty", "olive_leaves", "edom_thorn", "russet_sand"}
rng = Random(34)
pick = rng.choice
roll = rng.randrange


def tile(base=3, size=(16, 16)):
    return Image.new("L", size, base)


def save(name, im, colors):
    if name not in CHOSEN:
        return
    palette = [bytes.fromhex(c) for c in colors.split()]
    result = Image.new("RGBA", im.size)
    result.putdata([tuple(palette[i]) + (255,) if i else (0, 0, 0, 0)
                    for i in im.getdata()])
    result.save(OUT / (name + ".png"))


def line(im, c, *points):
    ImageDraw.Draw(im).line(points, c)


def box(im, c, *bounds):
    ImageDraw.Draw(im).rectangle(bounds, c)


def stamp(im, x, y, rows):
    for j, row in enumerate(rows.split()):
        for i, v in enumerate(row):
            if v != ".":
                im.putpixel(((x+i) % 16, (y+j) % 16), int(v, 16))


def grain(im, count, colors, lengths=(1, 1, 2), dy=0):
    for _ in range(count):
        x, y, c = roll(16), roll(16), pick(colors)
        for i in range(pick(lengths)):
            im.putpixel(((x+i) % 16, (y+i*dy) % 16), c)
    return im


def rock():
    im = tile(4)
    # Scatter small facets evenly over the tile, including the seams.
    for y in range(0, 16, 2):
        for x in range(0, 16, 4):
            stamp(im, x+roll(3), y+roll(2),
                  pick(["55. .43", ".33 45.", "34. .55", "533 .4.", "45 33"]))
    return grain(im, 48, [3, 3, 4, 5, 5, 6])


stone = "000000 30282b 45393a 514444 5c4e4b 675954 75655c 897567 a9937d"
bed = rock()
save("kingdomstone", bed, stone)
for ore, colors in [
    ("iron", "764738 ab6b4b d89973 f6c399"),
    ("gold", "8c4f1d d28a27 f9ca46 fff3a0"),
    ("diamond", "206469 31a8ac 69e9dc e1fff1"),
]:
    im = bed.copy()
    for x, y, shape in [(1, 2, ".cb cba a91 .1."), (6, 0, "cb a91"),
                        (10, 4, ".cb cbba a991 .11"), (5, 7, "cb ba1 11"),
                        (1, 11, "bc aab 191"), (8, 12, ".cb baa 91."),
                        (14, 9, "b a 1")]:
        stamp(im, x, y, shape)
    save("kingdomstone_"+ore+"_ore", im, stone+" "+colors)

earth = grain(tile(4), 148, [2, 3, 3, 4, 5, 5, 6])
for x, y, shape in [(14, 2, "1.. ..11 ....1 ....21 ...1.."),
                    (6, 0, "..1 ..1 ..21 .1.. 12.."),
                    (10, 6, "...1 111. .21. ..1. ...1"),
                    (1, 10, "....1 ...1. .11.. 1.2.. ...1."),
                    (8, 13, "..12 .1.. 1...")]:
    stamp(earth, x, y, shape)
save("black_earth", earth, "000000 1d1714 251d19 2e2420 372c26 42352d 4f4036")
save("russet_sand", grain(tile(4), 145, [2, 3, 3, 4, 5, 5, 6]),
     "000000 70321e 984326 aa512b b65d32 c26938 d17b47")
rust = rock()
for x, y in enumerate([1, 1, 1, 0, 0, 0, 1, 1, 1, 2, 2, 2, 2, 1, 1, 1]):
    for d, c in [(1, 6), (2, 5), (6, 2), (7, 3), (11, 5)]:
        rust.putpixel((x, y+d), pick([c, c, c-1]))
save("russet_rock", grain(rust, 50, [3, 4, 5]),
     "000000 733426 803926 90432b 9e4e32 b15c38 c77648")
save("fen_mud", grain(rock(), 62, [3, 4, 5, 5, 6], (1, 2, 2)),
     "000000 332e26 413a2f 504a35 595139 625a40 6c6448")
moss = grain(tile(4), 160, [2, 3, 4, 5, 5, 6])
for x, y in [(0, 2), (5, 5), (10, 0), (12, 8), (3, 11), (9, 13)]:
    stamp(moss, x, y, ".5. 643 .3.")
save("fen_moss", moss, "000000 353820 525927 5c652d 666e33 717937 808a42")
cliff = rock()
lime = "000000 635038 886f44 967e4b a08952 aa935a b7a16b"
save("citrine_rock", cliff, lime)
grass = "000000 776129 ac9136 bca03d cab344 d7be50 e4cf66"
turf = grain(tile(4), 86, [3, 4, 5])
for y in range(0, 16, 2):
    offset = roll(4)
    for x in range(0, 16, 4):
        stamp(turf, x+offset+roll(2), y,
              pick(["..55 43..", "..6 .54 3..", ".45 33.", "..5 34.", ".56 34."]))
save("citrine_turf", turf, grass)
side = cliff.copy()
for x in range(16):
    h = roll(3, 6)
    for y in range(h):
        side.putpixel((x, y), 6+turf.getpixel((x, y)))
    side.putpixel((x, h), 1)
save("citrine_turf_side", side, lime+grass[6:])


def masonry(height, width):
    im = tile(1)
    for y in range(0, 16, height):
        for x in range(-(y//height % 2)*width//2, 16, width):
            c = pick([4, 5])
            for i in range(width-1):
                for j in range(height-1):
                    v = 7 if j == 0 else 6 if i == 0 else 3 if j == height-2 else c
                    im.putpixel(((x+i) % 16, y+j), v-pick([0, 0, 0, 0, 1]))
            stamp(im, x, y, pick(["3", "35 4.", "6", "2"]))
    return im


im = masonry(8, 16)
save("kingdomstone_bricks", im, stone)
stamp(im, 6, 0, "...1 ..17 ..1 .1 .21 ..17 .1 .1")
stamp(im, 10, 8, "..1 .17 1 .1 ..17 .1 1")
save("cracked_kingdomstone_bricks", im, stone)
polished = masonry(16, 16)
save("polished_kingdomstone", polished, stone)
im = polished.copy()
box(im, 2, 2, 2, 13, 13)
box(im, 3, 3, 3, 13, 13)
stamp(im, 3, 4, """....88....
7...76...8
68.8667.76
5666666665
.55566555.
.46666665.
.22222222.
.77777776.
.22222222.""")
save("chiseled_kingdomstone", im, stone)

# Wakes wrap through the frame boundary. Flames pulse on the moving surface.
tar = "000000 131118 1b1820 25202a 342e39 554a53 776974 a68f82"
fire = " 661920 98201b cb301b f25321 ff9535 ffce67"
for burning in (False, True):
    strip = tile(1, (16, 256))
    for t in range(16):
        im = tile(2)
        for x, y, shape in [
            (1, 0, "1 1 1 3 3 4 3 1"), (14, 6, "4 3 3 1 1 1"),
            (3, 1, "....6 ...575 ...545 ..54.36 .45..135 .3..11.4 4..111.3 3......3"),
            (8, 10, "..6 .545 43.34 3...3"), (0, 9, "..5 .434 3...3"),
            (6, 9, "3 4 3 1 1"), (12, 0, "4 3 1")]:
            stamp(im, x, y-t, shape)
        if burning:
            for x, y, phase in [(0, 5, 0), (5, 14, 6), (12, 9, 11)]:
                shape = ["..9 .a. .b9 9cb abd9 .98", ".a. .b. 9b9 acb bdc9 898",
                         "... ..a .b. .cb adc9 898", "... ... .a. 9bb acd9 .98"]
                stamp(im, x, y-t-4, shape[((t+phase)//2) % 4])
        strip.paste(im, (0, t*16))
    save("burning_pitch" if burning else "pitch", strip, tar+fire)

wood = "000000 392c24 53402e 6b5134 85663d 9b7a48 b19256 c9ae70 dec687"
bark = tile(3)
for x in (0, 4, 7, 12):
    for y, d in enumerate([0, 0, 1, 1, 2, 2, 2, 1, 0, -1, -1, -2, -2, -1, -1, 0]):
        stamp(bark, x+d, y, pick(["154", "143", "254", "134"]))
stamp(bark, 5, 4, "..12 .1541 15241 14125 .112")
save("olive_log", grain(bark, 22, [2, 4]), wood)
end = tile(2)
for i, c in enumerate([4, 7, 5, 6, 4, 6, 5, 3]):
    ImageDraw.Draw(end).rounded_rectangle((i, i, 15-i, 15-i), max(0, 5-i), c)
line(end, 2, 0, 4, 4, 5, 5, 7)
save("olive_log_top", end, wood)
boards = masonry(4, 16)
grain(boards, 28, [4, 5, 6], (2, 3, 4))
save("olive_planks", boards, wood)

leaf = "000000 36381e 484d26 5e6733 7b8345 9c9e61 c3b97b 655133 968053"
im = tile(0)
for _ in range(52):
    stamp(im, roll(16), roll(16), pick(["..5 .43 32", "3 24 .13", "..4 332", ".54 32"]))
for y in range(0, 16, 4):
    for x in range(0, 16, 4):
        if sum(im.getpixel((x+i, y+j)) > 0 for i in range(4) for j in range(4)) < 9:
            stamp(im, x, y, "..43 .32. 42.3 ..32")
save("olive_leaves", im, leaf)
thorn = tile(0)
for path in [(7, 15, 6, 11, 9, 6, 8, 1), (6, 12, 2, 9, 2, 5),
             (8, 9, 13, 7, 14, 3), (9, 5, 5, 3, 4, 1), (8, 15, 12, 12, 13, 10)]:
    line(thorn, 3, *path)
    line(thorn, 5, *(v+1-i%2 for i, v in enumerate(path)))
for x, y in [(0, 6), (7, 3), (11, 5), (5, 9), (10, 11)]:
    stamp(thorn, x, y, "7.7 .6")
save("edom_thorn", thorn, wood)
nettle = tile(0)
for x, y in [(4, 6), (11, 4), (7, 1)]:
    line(nettle, 8, x, y, x, 15)
    stamp(nettle, x-3, y, "...6 ..54 ...5 45.3.54 .34.43 .2.3.2 34.3.43 .23.32")
save("edom_nettle", nettle, leaf)
for name, palette in [("fen_reeds", leaf), ("citrine_grass", grass),
                      ("russet_bone_grass", "000000 664127 94613a b88752 d4a76a e9c68c fce0ac")]:
    im = tile(0)
    for x in range(2, 14):
        h = roll(6, 13)
        if name == "fen_reeds":
            line(im, pick([3, 4, 5]), x, 15, x+pick([-2, 0, 1]), 17-h)
        elif name == "citrine_grass":
            line(im, pick([2, 3, 4, 5, 6]), x-1, 15, x, 18-h//2, x+4, 16-h)
    if name == "russet_bone_grass":
        for path in [(5, 15, 4, 10, 1, 7), (6, 15, 7, 6, 5, 3),
                     (8, 15, 10, 10, 14, 7), (11, 15, 14, 12),
                     (3, 15, 1, 12), (7, 10, 10, 6)]:
            line(im, 4, *path)
            line(im, 6, *path[-4:])
        stamp(im, 4, 2, "65 .6")
        stamp(im, 10, 5, ".6 65")
        stamp(im, 12, 7, "556")
    if name == "fen_reeds":
        for x, y in [(3, 2), (8, 0), (12, 4)]:
            line(im, 5, x, y, x, 15)
            stamp(im, x-1, y, "8 87 87 77")
    save(name, im, palette)
torch = tile(0)
stamp(torch, 7, 6, "32 12 21 54 53 42 53 42 42 32")
save("spent_torch", torch, wood)

clay = "000000 7c4934 92553b a96848 ba7951 cb8858 dc9e69 e5ae7b"
save("fire_temple_brick", masonry(4, 8), clay)
plaster = grain(tile(5), 77, [3, 4, 5, 5, 6])
save("fire_temple_plaster", plaster, "000000 795745 966847 b68760 c6976e d0a279 dcb289")
save("fire_temple_plaster_sooty", plaster, "000000 382e29 49362f 543f37 634c41 6e5648 826552")
bowl = tile(2)
for y, w, c in [(0, 16, 7), (1, 16, 5), (3, 14, 6), (4, 14, 4),
                (5, 12, 4), (6, 10, 3), (8, 6, 5), (12, 10, 6), (14, 14, 5)]:
    box(bowl, c, 8-w//2, y, 7+w//2, y+1)
save("fire_bowl", bowl, stone)
coals = tile(3)
draw = ImageDraw.Draw(coals)
draw.ellipse((0, 0, 15, 15), 7)
draw.ellipse((2, 2, 13, 13), 1)
for y in range(3, 13):
    for x in range(3, 13):
        if (x-7.5)**2+(y-7.5)**2 < 26:
            coals.putpixel((x, y), pick([1, 9, 10, 11, 12, 13, 14]))
save("fire_bowl_top", coals, stone+fire)
altar = grain(tile(5), 38, [4, 6], (1, 2, 3))
line(altar, 7, 0, 0, 15, 0)
line(altar, 2, 0, 14, 15, 14)
save("offering_stone", altar, stone)
top = grain(tile(5), 48, [4, 6])
for y, c in [(5, 7), (4, 2)]:
    ImageDraw.Draw(top).rounded_rectangle((4, y, 11, y+7), 2, c)
box(top, 1, 6, 5, 9, 8)
save("offering_stone_top", top, stone)
ivory = "000000 a18b69 c6b492 dcd5be ece7d7 f9f5e8 fffff9"
marble = grain(tile(5), 22, [4, 6], (1, 2, 3), -1)
save("clean_marble", marble, ivory)
for y, c in enumerate([6, 4, 3, 1, 2, 6, 5, 4, 4, 3, 1, 2, 6, 4, 3, 2]):
    line(marble, c, 0, y, 15, y)
save("clean_marble_trim", marble, ivory)

# The two leaves of the gate share one tree and one eclipsed sun.
gate = "000000 17181e 212329 273438 304044 394e4c 526058 78512e a27239 c99949 e4b95e ffdf89 fff0bd 712725 a63424 d54c26 f88032 ffb843"
frame = masonry(16, 16)
for i, c in [(2, 2), (3, 6), (4, 4)]:
    box(frame, c, i, i, 15-i, 15-i)
line(frame, 8, 7, 5, 10, 8, 8, 10, 5, 7, 7, 5)
save("shut_door_frame", frame, gate)
door = tile(2, (48, 96))
d = ImageDraw.Draw(door)
for i, c in enumerate([1, 8, 10, 7, 1, 5, 4]):
    box(door, c, i, i, 47-i, 95-i)
for i, c in enumerate([1, 9, 7, 2, 3]):
    d.polygon([(6+i, 86-i), (6+i, 22), (11+i, 13+i),
               (23, 5+i), (40, 22), (40, 86)], c)
for y in range(10, 90, 8):
    line(door, 10, 2, y-1, 3, y, 2, y+1)
for y in range(28, 82, 7):
    line(door, 5, 11, y, 11, y+3)
for radius, c in [(12, 8), (11, 2), (9, 16), (8, 15), (6, 14), (4, 13)]:
    d.ellipse((24-radius, 29-radius, 23+radius, 28+radius), c)
# Stepped roots, spreading boughs and a flame-shaped finial.
for path in [(23, 70, 20, 74, 14, 76, 12, 80), (23, 73, 19, 79, 17, 80),
             (23, 67, 17, 62, 15, 57), (23, 58, 15, 51, 13, 44),
             (23, 53, 20, 48, 20, 43, 16, 38, 16, 34),
             (23, 44, 21, 40, 21, 36, 19, 33)]:
    d.line(path, 8, 3)
    d.line(path, 11)
d.polygon([(23, 24), (21, 30), (23, 39), (22, 56), (21, 70),
           (17, 75), (22, 74), (23, 80), (25, 80), (25, 24)], 10)
line(door, 12, 22, 57, 22, 69, 19, 73)
for x, y, direction in [(15, 37, -1), (16, 39, 1), (13, 46, 1),
                         (19, 48, -1), (16, 53, -1), (15, 60, -1),
                         (18, 62, 1), (20, 68, -1), (20, 36, -1)]:
    for i, w in enumerate([1, 2, 3, 2, 1]):
        line(door, 9, x, y-i, x+direction*(w-1), y-i)
        door.putpixel((x, y-i), 11)
    door.putpixel((x+direction, y-4), 10)
for x, y in [(13, 40), (17, 48), (14, 55), (19, 59), (14, 67)]:
    d.ellipse((x-1, y-1, x+1, y+2), 15)
    door.putpixel((x, y-1), 17)
    door.putpixel((x, y+2), 13)
line(door, 1, 23, 0, 23, 95)
door.paste(ImageOps.mirror(door.crop((0, 0, 24, 96))), (24, 0))
save("shut_door", door, gate)

