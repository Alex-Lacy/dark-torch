"""Draw the relic inventory textures. Run with Python and Pillow."""

from pathlib import Path

from PIL import Image, ImageColor

OUTPUT = Path("src/main/resources/assets/darktorch/textures/item/relic")


def sprite(name, palette, grid):
    # Dots are clear. Short rows omit trailing clear pixels.
    colors = [ImageColor.getrgb("#" + code) for code in palette.split()]
    image = Image.new("RGBA", (16, 16))
    for y, row in enumerate(grid.strip().splitlines()):
        for x, key in enumerate(row):
            if key != ".":
                image.putpixel((x, y), colors[int(key, 24)])
    image.save(OUTPUT / (name + ".png"))


OUTPUT.mkdir(parents=True, exist_ok=True)

sprite("hollow_crown", "423933 655746 87775c ac9c7b c9bb98 ded5b8", """
.
.
.
....00000000
..004433332200
.04321111111220
0421000000001120
0530........0120
044300....002320
.03454000034320
.01233455433210
..001222322100
....00000000
""")

sprite("blind_eye", "321f20 603630 90524a b77c69 c59a86 d8c6aa ece0c6 343e41 57686c 899e9d b5c6bd d6dfcd", """
.
.........0
.....0..01..0
.0...10011010
..10011222100.0
..0122200002100
.01200788870010
0125679ab9754200
0056679ab975430
.0456789a87530
..03567887520
...024555420
....01233210
......0000
""")

sprite("page_of_raziel", "614533 906947 b79162 d6b67e e6cf9b f5e3b5 fff2cc 802f20 b34a29 d27c37", """
.
..00000000000
.0656666666550
..045555855540
.0655558985540
.0655589598540
..045558985540
.0655555855540
.0655555555440
..045111511540
.0655555555440
.0655111155440
..045555544200
.05444444320
.0000000000
""")

sprite("star_chart", "192638 283b52 36516a 486986 6287a1 94b8c6 cc9447 ffd779 fff6c9", """
.
.....00
...005300....00
.00543112000530
.05433122204320
.04373121203210
.03787321703210
.03373167263210
.03332611207210
.03336122203210
.02372112203210
.02221011203210
.02100.00102110
.000.....00000
""")

sprite("grey_owls_pinion", "303337 494b4d 656666 898b87 b1b2aa d7d5c7 f5edda", """
...........0000
.........0054430
.......005546320
......0532262110
......0211611130
.....0544654430
....06546544330
....0326511120
...021611120
....0655430
...0654300
..064000
..050
.050
040
00
""")

sprite("caught_star", "512619 863c1a b65b22 df8733 f4b954 ffdf88 ff6817 ffaa16 ffe53a ffffc0 ffffff", """
......0000
.....05..20
.....040010
....00544300
..005316612300
.05410688601230
.040.679976.020
.030689aa986010
.030689aa986010
.030.679976.010
.020.068860.010
.04210677601230
..003321123300
....00433200
......0110
""")

sprite("mazzaroth_astrolabe", "462615 794218 b06a24 de9536 fac755 ffe699 12343a 20565b 389690 7ff5d7 edffdf", """
......0000
.....05..30
.....040020
...0054443200
..043666666230
.05666444669620
.04664666798620
0536466059866620
04234665a0666320
0326468906466610
.03668966466620
.02697644666610
..023663366210
...0023333200
.....011110
......0000
""")

sprite("graeaes_eye", "342525 683931 985245 c7826b e3b294 f8dcc0 fff4dd 10373a 18675c 3da78b 98ebbd ffffff", """
.
.
.
.....000000
...00455554300
..0466777776430
.05667bb9a875420
056567b70a875430
.04557900987530
..045789998730
...0348777330
....02233320
.....000000
""")

sprite("empedocles_sandal", "422015 742f16 a15020 cf772e e69e49 ffca7a 992713 ed5820", """
.
.
...........0000
..........054430
.........040..20
....00...030..20
...0540.040...20
..040030.30...20
..030.20.40...20
.002002003000030
0543242144444320
0433322222222210
.01116761111110
..000000000000
""")

sprite("ariadnes_thread", "4f1419 861a22 b52327 df3731 f56043 ff9a69 57331e 90542e c48547 f8c880", """
.
.........66
........6996
.......06886
......0453776
.....045324876
....0453245386
...04532453206
..6053245320
.69902453210
..689043210.000
...6870110032030
....67600.030.20
.....6.....0220
............00
""")

# A perched raven carved from jet.
sprite("ravens_token", "111721 202c40 374d67 53718b 8da5b3 452f20 81532d b08247 d2a85f e6c581 f5c455", """
.......5555
......58..75
......57..65
.....55577555
....5899998875
...589000008875
..5890433210875
..58030a01110765
..00210001110765
0043211122110765
0320000111220765
0.5880211121075
...57011111065
....577000765
.....5566655
.......555
""")

sprite("charons_obol", "252b31 434854 626c75 88949c adb9bd d1d8d3 f2ebd5", """
.
.....000000
...0066555400
..062222222430
.06234555212430
.05235666521230
0522355454112310
0523555552112310
0422355542112310
0422255411122210
.03245555412210
.03211111123110
..033333332110
...0011111100
.....000000
""")

sprite("mourners_veil", "121924 222e40 35485d 506880 738d9b 9bb2b8 473423 997649 cfad72", """
.......6666666
......688887776
......603232106
.....0432132210
.....031.21.210
....042.23.2120
....031.31.2010
...042.23.21.10
...031.31.20.20
..042.23.21.020
.0431.31.20.210
0322233.21.0210
.0123312201210
...0012321220
......001220
.........00
""")

sprite("saturns_hourglass", "1c2432 364257 54657b 8494a3 b8c4c7 eef3e8 183e50 367083 75b8c4 db7731 f7b643 ffe5a1", """
..000000000000
.05554444333210
..011222221110
...0687666670
...0858666670
...078baaaa70
....07baa970
.....069960
.....06a760
....086a6670
...0856a66670
...0786ba6670
...06abaa9970
..034444333210
.05433222222110
..000000000000
""")

sprite("mothers_tear", "102e43 104865 116d8c 169bb2 43cbd2 96f7ed edfffb", """
........0
.......040
.......050
......05420
......05420
.....0544320
....056433210
....064332210
...06443222110
..056432222110
..065432122110
..054321123410
..043221134310
...0322345410
....01233210
.....000000
""")

sprite("heart_scarab", "112e30 0b514b 147661 209777 4bc494 a0f3bd 60401e a56428 d19635 f1c454 ffe495", """
......6666
.....69..86
.....600006
..6.00433200.6
.69045544332086
.68034433221076
..609988887706
.60045408132006
690454208123206
680443208123106
.60233208122106
..602210712106
.68601107110686
.67.6007006.76
.....67776
""")


sprite("balm_of_gilead", "492519 793c1b 99592f bd7a47 dfa967 f5d593 203f37 37674b 61944e 99bb61 893512 bf5110 e88617 ffbf38 ffe184", """
.
..6666....000
..699860005430
...68765444430
....060000000
....054444430
...00111111200
..05443dee43210
.05433cebdc33210
.04333dbabda3210
.04333baaaea3210
.033222222c22110
..0322111111110
...04333333220
....00000000
""")


sprite("wedjat", "47200e 8d4213 cb7517 ffae19 ffda44 fff7a2 0c242c 065360 008c99 13cfc3 98ffeb ffffff", """
...0000000
.005554444000
0543000000333000
0306666666002220
066a998789966000
06ab9864689aa660
.06a976367996430
..0668767866430
....0666660300
....0540.0430
....0430..04300
...0540....04320
...0430.00..0320
...030.05400320
...00...034320
.........0000
""")

sprite("the_week", "48200e 8b4216 b96a1e e79c29 fbd052 fff3aa 764019 e6ac61 ba2b14 ff6848 13787c 76e3d6 455585 b8d8ff bc5262 ffada7 496370 e1ffff 99471e ffa953", """
......0000
...0000550000
..05hh4554dd40
..04hg4334dc30
.00343000034000
05ff30....039940
04fe0......09830
.0230......0320
.0430......0320
05bb0......07730
04ba30....037620
.03343000034320
..04445jj43320
...0344ji4320
....01233210
......0000
""")

# The seven planetary seals share the same shank.
def ring(planet, metal, seal):
    sprite("ring_of_" + planet, metal, seal.rstrip() + """
..054321112320
.04310000001210
.0410......0210
.0320......0320
.0230.....04310
..024000004320
...0344443320
....01222210
.....000000
""")


ring("saturn", "1b202e 30394d 46516b 606e89 8293ae aabbd0", """
......0000...00
.....0544300040
....0544000430
...0040033300
..0400332210
.0430001210
..00...000
""")

ring("jupiter", "333731 5b5f55 818779 a7ad9f c8cebe e5ebdc", """
......00000
.....05540
.....0540
....0444440
....000430
......030
......00
""")

ring("mars", "332423 593732 795047 976d5e b5937e d7b9a3", """
.........00000
.........05440
......00003430
.....054344020
.....043330.00
.....032210
......0000
""")

ring("the_sun", "583109 945011 c9820c eead13 ffd43d ffeb88", """
.......00
...00..50..00
....40444040
..00045554000
..04345554340
....40333040
...00..00..00
""")

ring("venus", "50241e 803828 b65331 d77747 ef9764 ffb88d", """
....00....00
...0550..0440
..055440443320
..044433333220
...0433332220
....00322100
......0000
""")

ring("mercury", "162e36 24505b 357883 60afb6 98dce0 dcf7f5", """
..00........00
..050..00..040
..044005400330
...0340430320
....02032020
.....003200
.......00
""")

ring("the_moon", "2c344e 535f84 8695b6 b3c0db d5e0f3 f3f6fc", """
......0000
.....05540
....05400
....0430...0
....04330040
.....033330
......0000
""")

# A red glass eye set in a gold hoop, on a cord.
sprite("talion", "2a0a10 6e101c a81c28 d8343a ff7a66 ffe3d4 120608 5a3a12 b0782a f0c050 4a3326 7a5a40", """
......aaaa
....ab....ba
....a......a
.....a9999a
....99900888
...9903333088
..990343332088
..903546692207
..903496688207
..903996688107
..903996688107
..803286681107
..880222111077
...8802111077
....88700777
......7777
""")


# A silver cloud on a chain, with three drops falling from it.
sprite("quality_of_mercy", "2c3450 5f6b96 94a2cc c9d4f0 ffffff 2a6f9c 6cc0e6 d2f4ff 7a7f92 d5dbe8", """
..9..........9
..8..........8
...9........9
....8......8
.....900009
....00344300
...0344333320
..034433333210
.03343333222110
.01222222111110
..000000000000
....6...0...6
...576..6..576
...566.576.566
....5..566..5
........5
""")

# A clay measure heaped with manna.
sprite("omer", "3e2216 6e3f26 9c5f3a c68350 e6ad78 8d8468 d4ccae f6f1da ffffff", """
.
......5665
....56787665
...5787678765
..567876787675
.00000000000000
.04433333332210
.00000000000000
..034333322210
..034333322210
..024142412110
..033333322210
...0333222110
...0222221110
....00000000
""")

# A copper band with three studs on its face, one lit for every spark it holds.
for sparks in range(4):
    lit = [("3b4f6e", "22304a"), ("e8faff", "58c4ff")]
    studs = " ".join(" ".join(lit[n < sparks]) for n in range(3))
    sprite("thunder_band" if sparks == 3 else f"thunder_band_{sparks}", "2e1410 6b3020 a4532e d67f46 f6b27a 3e6f64 " + studs, """
.
....00000000
..003444433300
.03443333322220
0344300000022210
0343.......02210
0343........0210
0344........0210
0344300000022210
0444433332222110
0346733893ab2210
0336633882aa1110
.03322222222110
..001122221100
....00000000
""")

# Plain gold, and a sea-green stone with a seal cut in it.
sprite("ring_of_polycrates", "4a2a08 8a5a14 d39a2c f7cd5c fff0b0 0f3d34 1f7a5e 4fc095 bff2d4", """
.....000000
....05677650
...0567877650
...0578776650
....05666650
..000055550000
.03430000003420
0344300000023210
0342........0210
0332........0210
0332........0210
0133200000022110
.01332233222110
..001222221100
....00000000
""")


def horn():
    """The Alicorn, corner to corner: a wrapped grip, a gold collar and the spiral to its point."""
    pearl, dark, hide, gold = ("ffffff", "ece4ea", "b8adbd"), "5a4a66", ("2a1a18", "65483b", "46302a"), ("c98f35", "f2c65c")
    rgb = ImageColor.getrgb
    image = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            along, off = ((x + 0.5) + (15.5 - y + 0.5)) / 2, (x + 0.5) - (15.5 - y + 0.5)
            if along < 0.6 or along > 15.4:
                continue
            if along < 4:
                wide, c = 1.3, hide[int(along * 1.6) % 3]
            elif along < 5.2:
                wide, c = 2.7, gold[off < 0]
            else:
                wide = 2.3 * (1 - (along - 5.2) / 10.4) + 0.35
                turn = (along * 1.0 + off * 0.32) % 2
                c = pearl[2] if turn < 0.7 else pearl[0] if off < 0.4 else pearl[1]
            if abs(off) <= wide:
                image.putpixel((x, y), rgb("#" + c))
            elif abs(off) <= wide + 1.05:
                image.putpixel((x, y), rgb("#" + (dark if along >= 5.2 else "2a1410")))
    image.save(OUTPUT / "alicorn.png")


horn()

# The bronze serpent on its pole.
sprite("nehushtan", "2b160c 6b4220 9a6530 c98c46 efbf74 4a3226 6a4a36 ffb03c", """
......00000
.....0344430
....077403430
....0333.0340
.....00..0340
.00000000330000
0566666330666650
.00000343000000
......03430
....0034630
...0344560
...0330563300
....0005603430
......05600330
......056.000
....000560000
""")

# The Keraunos: a grip, a bud of golden tongues at either end, and the bolt running out of both. One end is the other turned round.
def keraunos():
    im = Image.new('RGBA', (16, 16))
    gold, bolt = ('fff0a8', 'f8cc50', 'f8cc50', 'e09c2c', 'e09c2c', 'c07a20'), ('ffffff', 'b4e4ff')
    tongue = [(11, 1), (10, 1), (9, 2), (8, 3), (8, 4), (8, 5)]
    shape = {p: gold[i] for i, p in enumerate(tongue)} | {(15 - y, 15 - x): gold[min(5, i + 1)] for i, (x, y) in enumerate(tongue)}
    shape |= {p: bolt[i % 2] for i, p in enumerate([(15, 0), (14, 1), (13, 2), (13, 3), (12, 3), (11, 4), (10, 4), (10, 5), (10, 6), (9, 6)])}
    shape |= {(8, 7): '8a78a0', (7, 7): '5c4a66', (8, 8): '5c4a66'}
    whole = {(15 - x, 15 - y): c for (x, y), c in shape.items()} | shape
    for (x, y), c in whole.items():
        for at in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if at not in whole and 0 <= at[0] < 16 and 0 <= at[1] < 16 and im.getpixel(at)[3] == 0:
                im.putpixel(at, (*bytes.fromhex('2c62b8' if c in bolt else '4a2408'), 255))
    for at, c in whole.items():
        im.putpixel(at, (*bytes.fromhex(c), 255))
    im.save(OUTPUT / 'keraunos.png')


keraunos()


def outlined(name, cells, dark):
    """A picture from a dictionary of pixels, with an outline round it wherever there's room. {@code dark} gives the outline's colour from its neighbour's."""
    im = Image.new('RGBA', (16, 16))
    for (x, y), c in cells.items():
        for at in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if at not in cells and 0 <= at[0] < 16 and 0 <= at[1] < 16 and im.getpixel(at)[3] == 0:
                im.putpixel(at, (*bytes.fromhex(dark(c)), 255))
    for at, c in cells.items():
        im.putpixel(at, (*bytes.fromhex(c), 255))
    im.save(OUTPUT / (name + '.png'))


# Clarent: a sword of ceremony, gilt at the guard. Asleep the blade is dull; stirring, a line runs down it; awake, the line burns.
def clarent():
    gold, grip = ('ffe28c', 'e0a93a', 'a86f1f'), ('8a2430', '5c1420')
    for name, light, shade, line, far in (('clarent', 'c9c8c4', '94959c', 'b0b0b2', 'b0b0b2'), ('clarent_stirring', 'e2dfd6', 'a4a3a8', 'b8404a', 'c4bdba'), ('clarent_awake', 'fffaf0', 'd8c8c4', 'ff3a3a', 'ffb0a0')):
        cells = {}
        for i in range(10):
            x, y = 5 + i, 10 - i
            cells[x, y] = line if i < 6 else far if i < 8 else light
            if i < 9:
                cells[x, y - 1], cells[x + 1, y] = light, shade
        cells |= {(2, 7): gold[0], (3, 8): gold[0], (4, 9): gold[1], (4, 10): gold[0], (5, 11): gold[1], (6, 11): gold[1], (7, 12): gold[1], (8, 13): gold[2], (2, 6): gold[1], (9, 13): gold[2]}
        cells |= {(3, 12): grip[0], (4, 11): grip[0], (3, 11): grip[1], (4, 12): grip[1], (1, 14): gold[1], (2, 13): gold[0], (1, 13): gold[0], (2, 14): gold[2]}
        outlined(name, cells, lambda c: '4a2408' if c in gold else '2e0a12' if c in grip else '6e1a26' if name == 'clarent_awake' else '3a3c4c')


# The Spear That Stirred the Sea: a sea-green shaft wound with pearl, a leaf of pearl for its point, and the drop that never stops falling.
def spear():
    sea, pearl = ('8fe0c8', '3f9f8c', '236a66'), ('ffffff', 'dff2ee', 'a8c8d0')
    cells = {}
    for i in range(10):
        x, y = 1 + i, 14 - i
        cells[x, y] = pearl[1] if i in (2, 5, 8) else sea[0] if i % 3 == 1 else sea[1]
    cells |= {(8, 6): 'f2c65c', (9, 7): 'c98f35', (10, 5): 'e85a6a', (9, 6): 'f2c65c'}
    for x, y, c in ((11, 4, 1), (12, 3, 0), (13, 2, 0), (14, 1, 0), (10, 4, 0), (11, 3, 0), (12, 2, 0), (11, 5, 2), (12, 4, 2), (13, 3, 2), (10, 3, 1), (12, 5, 2)):
        cells[x, y] = pearl[c]
    outlined('spear_that_stirred_the_sea', cells, lambda c: '4a2408' if c in ('f2c65c', 'c98f35') else '3d5c74' if c in pearl else '103a40')
    im = Image.open(OUTPUT / 'spear_that_stirred_the_sea.png')
    for at, c in {(14, 6): '6cd0f0', (14, 7): '2f8fc0', (13, 7): 'c8f4ff', (13, 8): '2f8fc0', (14, 8): '1f5f94'}.items():
        im.putpixel(at, (*bytes.fromhex(c), 255))
    im.save(OUTPUT / 'spear_that_stirred_the_sea.png')


clarent()
spear()

sprite("gauntlet_thrown", "1a1c26 3a4152 5d6880 8b98ae bcc8d6 eef4f8 14100e 4a1c10 c2481c ffae3c 8a5a1c e0a93a", """
....000.00
...0430430.0
..00420430430
.0430420420420
.0420430430430
.0430410410410
.0420333333320
..034336667310
000332678876210
0430326799862100
0342326788762100
.0332332667321
..0033322222100
...0babababab0
...03444333210
....000000000
""")


# The Soot Jar: clay, black to the shoulder with old soot, a stopper, and a thread of soot always rising from it.
def soot_jar():
    clay, soot, cells = ('5e2a18', '8a4426', 'b0623a', 'd68c5e'), ('0d0b0e', '1c191f', '302b34', '4a434e'), {}
    rows = {6: (5, 11), 7: (4, 12), 8: (3, 13), 9: (2, 14), 10: (2, 14), 11: (2, 14), 12: (3, 13), 13: (3, 13), 14: (5, 11)}
    low = [10, 10, 11, 11, 10, 10, 11, 12, 12, 11, 10, 10, 11, 11, 10, 10]
    for y, (a, b) in rows.items():
        for x in range(a, b):
            k = 3 if x - a in (1, 2) and y < 12 else 2 if x < 7 else 1 if x < b - 2 else 0
            cells[x, y] = (soot if y < low[x] else clay)[k]
    cells |= {(x, 5): c for x, c in zip(range(6, 10), ('4a434e', '302b34', '1c191f', '0d0b0e'))}
    cells |= {(x, y): c for y in (3, 4) for x, c in zip(range(6, 10), ('b08a58', 'a07a4a', '7a5a38', '5c4228'))}
    outlined('soot_jar', cells, lambda c: '2c1208' if c in clay else '060508')
    im = Image.open(OUTPUT / 'soot_jar.png')
    for x, y in ((8, 1), (9, 0), (9, 1), (10, 0)):
        im.putpixel((x, y), (*bytes.fromhex('1c191f' if x < 10 else '302b34'), 255))
    im.save(OUTPUT / 'soot_jar.png')


soot_jar()

# Pareidolia: a smooth grey stone. Two pits and a crack, and it could be nothing at all.
def pareidolia():
    grey, cells = ('54565c', '6f7277', '8b8e92', 'a7a9aa', 'c2c3bf'), {}
    for y in range(16):
        for x in range(16):
            u, v = (x - 7.6 + (y - 8) * 0.12) / 6.3, (y - 8.2) / 5.4
            r = u * u + v * v
            if r < 1:
                cells[x, y] = grey[max(0, min(4, round(2.4 - 1.5 * u - 1.7 * v - 0.9 * r)))]
    for at in ((4, 6), (4, 7), (5, 7), (10, 6), (10, 7), (9, 6)):
        cells[at] = '26272c'
    for at in ((5, 6), (9, 7)):
        cells[at] = '46484e'
    for at in ((5, 11), (6, 10), (7, 10), (8, 11), (9, 10), (10, 10)):
        cells[at] = '35373c'
    outlined('pareidolia', cells, lambda c: '2c2e33')


# The Kept Heart: a fist of red in a cage of black iron on four short legs.
def kept_heart():
    heart = """
.67..56.
68765665
67766655
67666554
.6665554
..66554.
...554..
....4...
""".strip().splitlines()
    red, iron = {'4': '4a0810', '5': '7c101e', '6': 'b81e2c', '7': 'e8444a', '8': 'ffa08c'}, ('16151c', '34323e', '5a5866', '8c8a9a')
    im = Image.new('RGBA', (16, 16))
    def put(x, y, c):
        im.putpixel((x, y), (*bytes.fromhex(c), 255))
    for x in range(1, 15):
        for y, c in ((1, 0), (2, 3 if x < 8 else 2), (3, 1), (12, 2), (13, 1), (14, 0)):
            if 1 < x < 14 or y in (2, 3, 12, 13):
                put(x, y, iron[0] if x in (1, 14) else iron[c])
    for x in (2, 3, 12, 13):
        put(x, 14, iron[1 if x in (2, 12) else 0]), put(x, 15, iron[0])
    for x in range(4, 12):
        im.putpixel((x, 14), (0, 0, 0, 0))
    for y, row in enumerate(heart):
        for x, k in enumerate(row):
            if k != '.':
                put(4 + x, 4 + y, red[k])
    for y in range(4, 12):
        for x, c in ((1, 0), (2, 3), (3, 0), (12, 0), (13, 2), (14, 0)):
            put(x, y, iron[c])
    # The chains it hangs by.
    for x, y in ((4, 4), (5, 5), (11, 4), (10, 5), (4, 11), (5, 10), (11, 11), (10, 10)):
        if im.getpixel((x, y))[3] == 0:
            put(x, y, iron[2])
    # The bars are wet.
    for x, y in ((2, 9), (2, 10), (13, 7), (13, 8), (10, 12), (10, 13)):
        put(x, y, red['5' if y % 2 else '6'])
    im.save(OUTPUT / 'kept_heart.png')


pareidolia()
kept_heart()


# The Breastplate of Judgment: the priest's ephod, blue with shoulders of purple and scarlet, and the twelve stones of Exodus on it in four rows.
def breastplate(name='breastplate_of_judgment', dull=False):
    stones = 'd42a30 f2bc34 26b060 1f8c8c 2f5ae0 e4f0ff f07c28 c08c78 9c4cd8 58d8d0 4a4668 78b83c'.split()
    look = {'0': '5e3016', '1': '9a5c1c', '2': 'd0902e', '3': 'f2c45a', '4': 'fff2b4', 'a': '182050', 'b': '243278', 'c': '3c52a8', 'd': '2c1640', 's': 'a8202c', 'p': '643488', 'o': '4a4668'}
    picture = ['..o4o....o3o', '.4sp4....3ps3', '.spsp4..3psps', '.bcs3ssss2pcba'] + ['.bc3dddddddd2a'] * 7 + ['.ac322222221aa', '..23232323232', '..bcsbcbsbab', '..abspabasba']
    cells = {(x, y + 1): look[c] for y, row in enumerate(picture) for x, c in enumerate(row) if c != '.'}
    for i, stone in enumerate(stones):
        x, y = 4 + i % 3 * 3, 5 + i // 3 * 2
        r, g, b = bytes.fromhex(stone)
        if dull:
            # Out, a stone is nearly black, with only a breath of its colour.
            r, g, b = (int(20 + (r + g + b) / 30 + c * 0.1) for c in (r, g, b))
        cells[x, y] = '%02x%02x%02x' % tuple(int(c + (255 - c) * (0.12 if dull else 0.4)) for c in (r, g, b))
        cells[x + 1, y] = '%02x%02x%02x' % tuple(int(c * 0.85) for c in (r, g, b))
    outlined(name, cells, lambda c: '1a0e14')


# The Red Death: the face of a stiffened corpse, and the brow besprinkled with scarlet.
def red_death():
    bone, cells = ('5c564c', '8a8272', 'b4ab96', 'd6cdb6', 'eee7d4'), {}
    wide = {1: 4, 2: 5, 3: 6, 4: 6, 5: 6, 6: 6, 7: 6, 8: 6, 9: 5, 10: 5, 11: 5, 12: 4, 13: 4, 14: 3}
    for y, w in wide.items():
        for x in range(8 - w, 8 + w):
            cells[x, y] = bone[max(0, min(4, round(3.9 - (x - 3) * 0.24 - y * 0.08 - (abs(x - 7.5) > w - 1.2) * 0.8)))]
    for x, y in ((3, 6), (4, 6), (5, 6), (3, 7), (4, 7), (5, 7), (4, 8), (10, 6), (11, 6), (12, 6), (10, 7), (11, 7), (12, 7), (11, 8), (7, 10), (8, 10), (6, 12), (7, 12), (8, 12), (9, 12), (7, 13), (8, 13)):
        cells[x, y] = '17100f'
    for x, y in ((3, 5), (4, 5), (12, 5), (11, 5), (4, 10), (4, 11), (11, 10), (11, 11), (6, 11), (9, 11)):
        cells[x, y] = bone[0 if x > 7 else 1]
    for x, y, c in ((5, 2, 1), (6, 2, 0), (7, 3, 1), (6, 3, 1), (9, 1, 1), (10, 2, 0), (10, 3, 0), (3, 4, 0), (8, 4, 1), (10, 4, 1), (5, 8, 0), (5, 9, 1), (5, 10, 0), (12, 8, 1), (12, 9, 0), (9, 13, 0), (6, 14, 0)):
        cells[x, y] = ('8c0f18', 'd4202a')[c]
    outlined('red_death', cells, lambda c: '2a0c0e')


# The Lamp: brass, dented, its lid on a chain. The flame is only there while someone is inside.
def lamp(name, lit):
    brass = ('4a2e12', '7a4f1c', 'a8752a', 'd2a044', 'f0ce78', 'fff0b8')
    rows = {2: (7, '4'), 3: (6, '343'), 4: (5, '34432'), 5: (4, '2333321'), 6: (2, '34333322221'), 7: (2, '455433332211'), 8: (2, '344333322211'), 9: (3, '3332222111'), 10: (4, '22221110'), 11: (6, '2210'), 12: (6, '3321'), 13: (5, '443211')}
    cells = {(x0 + i, y): brass[int(k)] for y, (x0, row) in rows.items() for i, k in enumerate(row)}
    # The spout to the right, the handle to the left.
    for (x, y), k in {(12, 6): 3, (13, 6): 2, (13, 5): 4, (14, 5): 2, (13, 4): 5, (14, 4): 3, (1, 6): 3, (0, 7): 3, (0, 8): 2, (0, 9): 2, (1, 10): 1, (2, 10): 1, (3, 10): 1, (0, 6): 4, (1, 5): 4, (2, 5): 3}.items():
        cells[x, y] = brass[k]
    for x, y in ((2, 9), (1, 7), (1, 8), (1, 9)):
        cells.pop((x, y), None)
    for x, y, k in ((5, 8, 1), (6, 8, 1), (6, 9, 4), (9, 7, 1), (10, 8, 3)):
        cells[x, y] = brass[k]          # Dents.
    for x, y, k in ((5, 2, 4), (4, 3, 2), (3, 4, 4)):
        cells[x, y] = brass[k]          # The chain.
    cells |= {(13, 1): 'ffe890', (13, 2): 'fffbe4', (14, 2): 'ffb43c', (13, 3): 'ffb43c', (12, 2): 'f07818', (14, 3): 'f07818'} if lit else {(13, 3): '2a1c14'}
    outlined(name, cells, lambda c: '7a2c08' if c in ('ffe890', 'ffb43c', 'f07818', 'fffbe4') else '241408')


lamp('lamp', False)
lamp('lamp_lit', True)
breastplate()
breastplate('breastplate_of_judgment_dull', True)
red_death()
