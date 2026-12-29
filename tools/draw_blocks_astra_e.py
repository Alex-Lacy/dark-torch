"""Render 16px Abyss materials. Stamp coordinates wrap over tile boundaries."""
from pathlib import Path
from random import Random

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/block/abyss"


def tile(rows="2"):
    if len(rows) == 1:
        rows = (rows * 16 + " ") * 16
    grid = list(map(list, rows.split()))
    assert len(grid) == 16 and all(len(r) == 16 for r in grid)
    return grid


def stamp(grid, x, y, rows):
    for j, row in enumerate(rows.split()):
        for i, c in enumerate(row):
            if c != ".":
                grid[(y+j) % 16][(x+i) % 16] = c


def copy(grid):
    return [row[:] for row in grid]


# Drawn here too, but the game keeps its older pictures of these.
KEPT = set("""moonstone moonstone_diamond_ore moonstone_lapis_ore moonstone_coming moonstone_gone
    moonstone_going moonstone_going_glow horn horn_top bellmetal banded_bellmetal violet_silt
    garden_loam gold_sand russet_sand wrath_grit packed_ash trodden_ash_faint dry_moss spring_eye""".split())


def save(name, palette, grid):
    if name in KEPT:
        return
    colors = [(*bytes.fromhex(c), 255) for c in palette.split()]
    im = Image.new("RGBA", (16, 16))
    im.putdata([(0, 0, 0, 0) if c == "-" else colors[int(c)] for row in grid for c in row])
    im.save(ROOT / (name + ".png"))


def scatter(seed, groups):
    rng = Random(seed)
    grid = tile()
    for count, shapes in groups:
        for _ in range(count):
            stamp(grid, rng.randrange(16), rng.randrange(16), rng.choice(shapes))
    return grid


# Shallow scoops with a raised lip, followed by narrower blade marks.
plaster = scatter(92, [(9, ["..33333 333333 3333 333 33", "11111 .111111 ...111"]),
                       (6, ["....3333 ..33 33", "1111 ...11111", "3333333 .22222", "44 33"])])
stamp(plaster, 10, 8, "44 33")
save("hall_plaster", "caa575 d4b383 dcbd8f e3c79c ebd4aa", plaster)

wash = scatter(44, [(9, ["33.3 3333 3333 3333 33.3 3", "111 1111 1111 11 11"]),
                    (7, ["3 33 33 3", "11 1 1", "44 43 3 3"])])
save("whitewash", "d5d3dd dedde5 eae9ee f1f0f5 f8f7fa", wash)

dust = ["111 .111", "3333 ..33", ".33 333", "11 11", "33", "11"]
ash = scatter(63, [(16, dust)])
stamp(ash, 4, 1, ".1111 100001 100001 100001 110011 .1001 .1111 .2222 .1001 10001 10001 .1111")
save("trodden_ash_faint", "c2c0bc cbc9c4 d5d3cf dedcd8", ash)

packed = scatter(81, [(15, ["..111 111111 111", "3333 33333 .333", "1111 111 11"]),
                      (20, dust), (6, ["00 11", "44", "11 .11"])])
save("packed_ash", "95938d a5a39d afada7 b8b6b0 c1bfb9", packed)

for name, seed, ramp in [
    ("russet_sand", 67, "9c4325 a84e29 b35b31 bf6939 cb7743"),
    ("gold_sand", 74, "cca854 d7b663 e2c474 ecd389 f4de98"),
]:
    sand = scatter(seed, [(11, dust), (12, ["33", "11", "33 .11", "11 33"]),
                          (6, ["44 31", "00", "43 .11"])])
    save(name, ramp, sand)

# Six deep cubbies. Folded corners and a wax seal break the shelf shadow.
mail = tile("""
4443444444443444
3333333233333332
2000000020000000
3100011131000001
3176665131111111
4222222342222223
3333333233333332
2000000020000000
3100000131065551
3111111131568761
4444434444344443
3333333233333332
2000000020000000
3105550131000001
3166765131166651
4222222342222223
""")
save("pigeonholes", "130b08 29170e 482919 70462a 9a6943 a27750 d9bb85 f4deb4 a03620", mail)

# Rounded, overlapping lobes in the same casting before and after tarnishing.
heart = scatter(60, [(9, ["1111 111 11", "33333 .33333 ..333"]),
                     (8, [".44 433 33", "3443 333 22", "11 111"])])
stamp(heart, 11, 7, ".333 3443 3322 2221")
stamp(heart, 8, 1, "3322 3222 2222")
stamp(heart, 0, 5, "33 322 22")
stamp(heart, 6, 11, "333 2233 2244 2222")
save("heart_gold", "b87724 dfa032 f3ba44 f8cc64 ffdf88", heart)
save("dead_heart_gold", "120e0d 1a1513 261e19 37291d 543b25", heart)

salt = tile("""
3322211133332213
2222111133322212
2244444322222112
2243334121111322
1143324121333322
3344444121333222
3322222111322211
3322111333222113
2211333332244433
2211333322243413
2111333221144412
4443222211122212
3441122113322114
4441123333322114
1111233333221111
3322233322111333
""")
save("moon_salt", "bfc0d4 cbcadb e1e0ec eeeef6 fbfaff", salt)

tiles = tile("1")
for y, offset in [(0, 0), (8, 4)]:
    for x in (offset, offset+8):
        stamp(tiles, x, y, "44444332 42233321 32344321 33443321 34432221 33322211 32221111 11111110")
save("gilded_tiles", "633b17 88541c ac7026 d39941 f4c86c", tiles)

# Hammered planes and short, broken specular edges.
iron = scatter(75, [(13, ["33333 3331 .111", "111 11111", "333 33"]),
                    (8, ["44 31", "33 11", "11 00"])])
save("tribunal_iron", "242730 303440 3b414d 4c5361 636b77", iron)

door = "402513 714115 92571d b6792e ce9542 e5b455 fbd879 332322 695038 c38e43"
lower = tile("""
1542222222222431
1541111111111431
1541544335431431
1541534335431431
1541534335431431
1541434335431431
1541434335431431
1541434335431431
1541434335431431
1541434335431431
1541434335431431
1541434335431431
1541333333331431
1545555555555431
1433333333333331
1222222222222221
""")
stamp(lower, 10, 0, ".887 89687 87387 87387 .887 .77")
stamp(lower, 0, 10, "88887 797777")
upper = tile("""
1555555555555551
1433333333333331
1431111111111431
1541544554451431
1541445665441431
154145-66-541431
1541566336651431
1541566336651431
154145-66-541431
1541445665441431
1541444554441431
1541333333331431
1545555555555431
1433333333333331
1542222222222431
1545555555555431
""")
stamp(upper, 0, 2, "88887 797777")
save("heartwood_door_bottom", door, lower)
save("heartwood_door_top", door, upper)

bark = tile("""
3213443212344322
3213443212344322
3213443221344322
3213433221344322
3213433221344322
3221332221344322
3221332231344322
3321322331244322
3321223341243322
3321223442133322
3321233442133222
3211233442132233
3212333442132233
3212333342133233
3213343322134322
3213443221344322
""")
ivory = "928871 b1a58d cbc2ae dcd5c5 eae5da"
save("veilbark", ivory, bark)
for kind, x, y, motif in [
    ("thread", 11, 4, ".6 .6 .7 ..7 ..8 ..8 ..7 ..7 .7 .6 .6 6"),
    ("glint", 5, 3, "..6 .7 .7 888 .7 .6"),
    ("vein", 1, 0, ".6 .6 ..7 ..7 ..8 ..8 ..7 .7 .7 .6 6 7 8 8 7 .6"),
]:
    skin = copy(bark)
    glow = tile("-")
    for dx in (-1, 1):
        stamp(skin, x+dx, y, "".join("5" if c.isdigit() else c for c in motif))
    stamp(skin, x, y, motif)
    stamp(glow, x, y, motif)
    name = "veilbark_" + kind
    ramp = ivory + " 797183 909bcd c1ceff f5faff"
    save(name, ramp, skin)
    save(name+"_glow", ramp, glow)

wheel = tile("""
2222223333222222
2222344554432222
2224533003353222
2245300770035322
2453077777703532
2430777777770342
2430777777770342
4307777777777032
4307777777777032
2330777777770331
2330777777770331
2232077777702311
2122200770022111
2112222002221112
2211122222111122
2222111111112222
""")
steel = "0c0d10 1c1f23 2b3036 464e56 737b7e c3a465 805728 18181b e6bd67 fff1be"
for x, y, shape in [(7, 0, "55 44 33"), (7, 13, "33 66 66"),
                    (0, 7, "543 543"), (13, 7, "366 366"),
                    (2, 2, "55 .55"), (11, 2, ".66 66"),
                    (2, 12, ".66 66"), (11, 12, "66 .66")]:
    stamp(wheel, x, y, shape)
opened = copy(wheel)
stamp(opened, 2, 4, ".....66 ...688886 ..68900886 .6988008886 568880088865 .6888008886 ..66800866 ....6666")
save("wheel_eye_open", steel, opened)
stamp(wheel, 3, 4, "....44 ..444444 .33333333 3333333333 1111111111 .22222222 ..222222 ....22")
save("wheel_eye_shut", steel, wheel)

moon = scatter(33, [(12, ["33333 3333 333", "1111 .111", "333 33333"])])
for x, y in [(1, 2), (10, 9), (13, 15)]:
    stamp(moon, x, y, ".111 10221 12223 .334")
stamp(moon, 6, 12, "11 23")
lunar = "b4bfd6 c7d0e4 dce2f0 e5eaf4 f2f5fb"
save("moonstone", lunar, moon)
for mineral, colors in [("diamond", "14838c 2cc0c4 78ecec dcffff"),
                        ("lapis", "1a2c86 2c4cc0 5078ec 9cb8ff")]:
    ore = copy(moon)
    for x, y in [(10, 2), (2, 3), (5, 9), (12, 11)]:
        stamp(ore, x, y, ".8 776 655")
    save("moonstone_"+mineral+"_ore", lunar+" "+colors, ore)
for state, positions in [
    ("coming", "00 40 a0 81 d1 b2 23 f3 a4 85 37 77 c8 59 79 0a 2a ca 6b 0c 2c cc 8d ae de 8f"),
    ("gone", "b2 96 d6 9b 1c"),
]:
    partial = tile("-")
    for pair in positions.split():
        x, y = (int(c, 16) for c in pair)
        partial[y][x] = moon[y][x]
    save("moonstone_"+state, lunar, partial)

# Pools of phosphorescence eat away the rims first.
going = copy(moon)
light = tile("-")
for x, y, shape in [(1, 2, ".555 56665 5666 .55"), (10, 9, ".555 56665 56665 .555"),
                    (13, 15, ".55 5665 566 .55"), (6, 12, "55 65"),
                    (8, 5, "55 665 55"), (1, 10, "55 65")]:
    stamp(going, x, y, shape)
    stamp(light, x, y, shape)
save("moonstone_going", lunar+" a4b5e1 c5d5ff", going)
save("moonstone_going_glow", lunar+" a4b5e1 c5d5ff", light)

bronze = "302e29 423f37 565246 706958 938869 b2a583"
bell = tile("""
2222333222111122
3222333322211123
3222234432211123
3322223433222223
4332222333222223
3433222233322222
2343322222222112
2233322112222112
2223321111222112
1222221111222222
1122221122333222
1123322223443221
2223433222333221
2223333222222222
2222333222111222
2222332222111122
""")
save("bellmetal", bronze, bell)
stamp(bell, 0, 3, """
3334454433222233
1111111111111111
2223344322221122
2343222344322233
3414323414432341
2313322313322231
1122111122111112
4445544333333444
1111111111111111
""")
save("banded_bellmetal", bronze, bell)

stone = "38312d 544d46 726a60 8d857a a69d91 bdb5a9"
bowl = tile("""
4444555544444444
3333444333333223
2222333322222222
0000000000000000
1100000011100011
2211000112210112
3221101223321223
3322101233322233
3332212233333333
2333222333333322
2233333333333222
1222222222222221
1111111111111111
3444444444444433
2333333333333322
1222222222222211
""")
save("fire_bowl", stone, bowl)
rim = tile("""
4555555555444443
5433333333333322
5311111111111122
5310000000000122
5310000000000122
5310000000000122
5310000000000122
4310000000000122
4310000000000122
4310000000000122
4310000000000122
4310000000000122
4310000000000122
4311111111111122
4322222222222222
3222222222222222
""")
stamp(rim, 3, 3, "1100666100 1666000661 0687016076 0671066086 6100676066 6601760610 0666600676 1700660786 6860176601 1660660111")
save("fire_bowl_top", stone+" 251916 9f3718 f58533", rim)

marker = tile("""
3344444444444433
3443333333333322
4433333333333322
4333333113333322
4333331001333322
4333310330133322
4333310330133322
4333331001433322
4333333114333322
4333333443333322
4333111111133322
4333444444433322
4333311113333322
2333344443333321
2222222222222211
1111111111111111
""")
save("headstone", "171b23 252b34 323946 434b59 576272", marker)
altar = scatter(8, [(10, dust)])
stamp(altar, 0, 0, "4555554444444444 3333333333333333 2222222222222222 1111111111111111")
stamp(altar, 0, 13, "1111111111111111 4444444444444444 3333333333333333")
stamp(altar, 5, 5, "1....1 41..14 .1111 ..11 ..14 ..14 .1111 .4444")
save("offering_stone", stone, altar)
stamp(rim, 2, 2, """
333333333333
333333333333
333311113333
333122221333
331222222133
331222222133
331222222133
331222222133
333422224333
333344443333
333333333333
333333333333
""")
save("offering_stone_top", stone, rim)

spring = tile("""
2222222233333222
2222222223332222
2222222222222222
2222222222222222
2222111122222222
2211122222222222
2112222222222222
1122222222222222
1122222222222222
2222222222222222
2222222222223222
2222222222333222
2222233333332222
2222233333222222
2222222222222222
2222222222222222
""")
stamp(spring, 2, 5, "00")
save("spring_eye", "dbebff e1efff ebf4ff f5faff", spring)

horn = tile("""
2111223333222111
3211122223332211
3211112222333222
3321111222233322
2332111112222333
2233211111222222
2223322111112222
1222333221111111
1122234322211111
1112223443222111
1111222334433322
2211122223334443
3322111222222333
2333221111222222
2223322211111111
2112233322221111
""")
amber = "32190f 4c2712 693b18 966026 c38d46"
save("horn", amber, horn)
tip = tile("1")
for y, left in enumerate([5, 3, 2, 1, 1, 0, 0, 0, 0, 0, 0, 1, 1, 2, 3, 5]):
    width = 16-2*left
    stamp(tip, left, y, ("3" if y < 7 else "2") * width)
stamp(tip, 1, 1, """
....44444
..4333333322
.432222222221
.322211111221
32211111111221
32111000011121
32110000001121
22110000001121
22111000011121
22111111111221
.221111111221
.122222222221
..1122222211
....111111
""")
save("horn_top", amber, tip)

book = tile("""
1111111111111111
2555555345555552
2555555345555552
2566655345000052
2555555345555552
2500005345000552
2555555345555552
2500055345050052
2555555345555552
2500555345000052
2555555345555552
2500055345555552
2445555345555442
2334444334444332
1111111111111111
2222222222222222
""")
save("your_book_pages", "563c28 4e2117 733722 ae9065 d2be94 ebdfbf 973d24", book)

crumbs = ["333 .33", "11 111", "11", "33", "11 .11", "33 33"]
loam = scatter(37, [(34, crumbs), (9, ["00 11", "44 33", "344 11"])])
save("garden_loam", "402b1d 4d3521 5a3f28 65482f 765637", loam)
grit = scatter(63, [(33, crumbs), (12, ["43 11", "00", "44", "31 31"])])
save("wrath_grit", "42221e 512b23 60362c 703f34 865144", grit)
silt = scatter(1, [(16, ["33333 333", "111 .1111", "11 111", "3333"]),
                    (9, ["11", "33", "1111"])])
stamp(silt, 5, 9, "00")
save("violet_silt", "4e4668 574f72 62597e 6d6389", silt)
moss = scatter(43, [(31, [".33 331 11", "11 111", "333 31", "11", "33"]),
                    (9, ["44 31", "00", "33 11"])])
save("dry_moss", "4b5239 585f43 646b4b 737b55 858d63", moss)
post = tile("""
1432133212221342
1432133212321342
1332132212331342
1332132212331332
1332132212331332
1232142212331232
1232142212332123
1232142212233212
1232142212223212
1332132212222123
1332132212231232
1332133212231332
1332133212231342
1332133212231342
1432133212221342
1432133212221342
""")
wood = "27140e 3a2014 593621 784e32 976640"
save("hallwood_post", wood, post)
end = tile("1")
for i, c in enumerate("13213223"):
    for j in range(i, 16-i):
        for x, y in [(i,j), (j,i), (15-i,j), (j,15-i)]:
            end[y][x] = c
stamp(end, 8, 0, "1 1 .1 .1 ..1")
stamp(end, 2, 1, "444")
save("hallwood_post_top", wood, end)

slot = tile("""
4444444444444443
4333333333333321
4322222222222221
4322222222222221
4323333333333221
4321111111111221
4310000000000121
4310000000000121
4325666655555221
4321111111111221
4322222222222221
4322222112222221
4322222112222221
4322222222222221
3222222222222221
1111111111111111
""")
save("vault_door_slot", "141519 36383e 54585e 70767c 868c92 956327 d9ac54", slot)

marah = scatter(56, [(18, dust), (4, ["44 33", "11 00"])])
stamp(marah, 0, 0, "3332233332333222")
stamp(marah, 0, 15, "1111112211111121")
for y in range(1, 15):
    marah[y][0] = "3" if y != 9 else "2"
    marah[y][15] = "1"
save("dark_marahstone", "1e3937 22413d 264944 2a504b 305751", marah)
red = scatter(10, [(17, dust), (5, ["44 33", "11 00"])])
redstone = "200e10 311617 3e1d1c 4b2422 5c2d29 13090b 81463b"
save("tribunal_stone", redstone, red)
for state, x, y, mark in [
    ("cracked", 1, 0, "....54 ....54 .....54 .....54 ......54 ......54 .....54 ....5.54 ..54...55 54.......54 .........54 ..........54 ..........54 ...........54 ...........54 ............5"),
    ("marked", 1, 1, "......56 .....5556 ..5555555556 ..56..56..56 .5656.56.5656 .5656.56.5656 55555656555556 .5556.56.5556 ......56 ......56 .....5556 ....555556"),
    ("worn", 3, 4, "44 .044 ..0.44 ....0044 ......104 .......10 ........1"),
]:
    face = copy(red)
    stamp(face, x, y, mark)
    save("tribunal_stone_"+state, redstone, face)


tide = scatter(10, [(15, ["11 11 11 11 1 1", "3 3 33 33 33 33", "33 3 3 3"]),
                    (5, ["4 4 4", "1 1 1 1"])])
cold = "6a6f86 878da4 9ba1b6 aeb4c7 c1c8d7 d2d7e4"
save("tidewood", cold, tide)
drift = copy(end)
stamp(drift, 0, 10, "1111 ...111 .....11")
stamp(drift, 10, 4, "44 4")
save("tidewood_top", cold, drift)
shells = copy(tide)
for x, y in [(1, 2), (9, 0), (13, 6), (6, 5), (2, 10), (8, 12)]:
    stamp(shells, x, y, ".55 506 56")
save("tidewood_barnacled", cold+" 464d67", shells)
for y in [3, 9, 13]:
    stamp(tide, 0, y, "10000....0010000 1555500005515555 .....5555")
save("tidewood_lined", cold, tide)
