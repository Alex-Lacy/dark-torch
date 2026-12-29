"""Draw Abyss materials and fittings with Pillow. Run from the project root."""
from pathlib import Path
from random import Random
from statistics import mean

from PIL import Image, ImageDraw

ROOT = Path("src/main/resources/assets/darktorch/textures/block/abyss")


def field(seed, nx=4, ny=4, gain=2.5):
    """Sample two scales of periodic pigment, merging isolated grains."""
    rng = Random(seed)
    values = [0.] * 256
    for w, h, strength in [(nx, ny, gain), (9, 9, gain * .54)]:
        grid = Image.new("F", (w, h))
        grid.putdata([rng.uniform(-1, 1) for _ in range(w*h)])
        sheet = Image.new("F", (3*w, 3*h))
        for i in range(3):
            for j in range(3):
                sheet.paste(grid, (i*w, j*h))
        layer = sheet.resize((48, 48), Image.Resampling.BICUBIC)
        values = [v + strength*layer.getpixel((16+k%16, 16+k//16))
                  for k, v in enumerate(values)]
    center = mean(values)
    tile = Image.new("L", (16, 16))
    tile.putdata([min(4, max(0, round(2+v-center))) for v in values])
    for y in range(16):
        for x in range(16):
            around = [tile.getpixel(((x+i)%16, (y+j)%16))
                      for i, j in ((1,0), (-1,0), (0,1), (0,-1))]
            if tile.getpixel((x,y)) not in around:
                tile.putpixel((x,y), sorted(around)[1])
    return tile


def stamp(tile, x, y, rows):
    for j, row in enumerate(rows.split()):
        for i, ink in enumerate(row):
            if ink != ".":
                tile.putpixel(((x+i) % tile.width, (y+j) % tile.height), int(ink))


def save(name, tile, colors, glow=None, target=None):
    palette = [bytes.fromhex(c) for c in colors.split()]
    rgb = Image.new("RGB", tile.size)
    rgb.putdata([tuple(palette[i]) for i in tile.getdata()])
    if target:  # preserve the area-weighted colour of expansive terrain
        offsets = [t-round(mean(c.getdata())) for t,c in zip(bytes.fromhex(target), rgb.split())]
        rgb = Image.merge("RGB", [c.point(lambda v: v+shift)
                                  for c, shift in zip(rgb.split(), offsets)])
    rgb.save(ROOT / (name+".png"))
    if glow is not None:
        mask = tile.point(lambda v: 255 if v >= glow else 0)
        lit = Image.new("RGBA", tile.size)
        lit.paste(rgb, mask=mask)
        lit.save(ROOT / (name+"_glow.png"))


def minerals():
    rock = field(3032, 4, 4, 1.8)
    stamp(rock, 1, 1, "..3444. .443311 333211. ..210.. .10....")
    stamp(rock, 9, 8, "..33344 .33222. .1221.. ..11...")
    stamp(rock, 14, 11, "33.. 233. 1222 .011")
    stamp(rock, 10, 14, ".13. 1133 0.22")
    stone = "776038 8e7844 a48e50 b9a45f d3bf78"
    save("citrine_rock", rock, stone)
    turf(rock, stone)

    node = field(52, 5, 4)
    for x, y, face in [
        (1, 0, "...44.. ..4554. .443334 5333221 4322221 4322210 .32110. ..10..."),
        (8, 6, "..444. .43334 432224 332221 .32110 .3111."),
        (12, 13, "344.. 5333. 33221 32211 3211. .11.."),
        (2, 10, "..44. .5334 43221 32210 .110."),
        (8, 1, ".44. 5334 4211 310.")]:
        stamp(node, x, y, face)
    save("chashmal_node", node, "6e371d 99501d c07a23 e59f32 f8c456 ffe9a0", glow=4)

    burn = field(3189, 5, 5)
    stamp(burn, 13, 1, "...1110 110001. .01.... ..0....")
    stamp(burn, 7, 8, "..10... 110001. .110011 ..1..00")
    stamp(burn, 2, 11, "011. 1001 ..01")
    save("scorched_sagestone", burn, "30282a 413839 514745 615654 746762")

    slag = field(2254, 5, 6)
    for x,y,shape in [(1,2,".344. 31113 20001 .1012 ..22."),
                      (10,10,".433 3001 1012 .22."), (6,6,"43. 102 .22"),
                      (14,7,".33 301 112"), (8,0,"33. 101")]:
        stamp(slag, x, y, shape)
    save("slag", slag, "0e0b0e 171417 211b1b 302629 503931")

    hollow = field(4, 4, 4, 1.5).point(lambda v: v//2+3)
    stamp(hollow, 1, 1, """
        .....33333.... ...33222223... ..3221111123.. .321100001123.
        .211000000012. 32100000000123 32100000000123 32100000001123
        .2100000001234 .3210000012345 ..32111112345. ...322223455..
        ....344455.... ......55......""")
    save("hollow", hollow, "13151f 343845 686f78 979fa5 bec5c7 e3e7e6")


def turf(rock, stone):
    grass = field(2911, 6, 6)
    for x,y,tuft in [(1,1,"4.3. 3434 .221 .10."), (8,6,".4.4 3323 .211 ..0."),
                     (13,10,"3.44 343. .11."), (6,13,"4.3 331 .10"),
                     (12,1,".34 431 21."), (2,8,"43. 334 121")]:
        stamp(grass, x, y, tuft)
    straw = "968336 a69240 b9a648 cab65a dac86e"
    save("citrine_turf", grass, straw, target="baa750")
    side = rock.point(lambda v: v+5)
    for x, depth in enumerate([5,6,6,8,7,5,4,4,6,5,7,8,6,6,5,5]):
        for y in range(depth):
            side.putpixel((x,y), grass.getpixel((x,y)) if y<depth-1 else 0)
        side.putpixel((x,depth), 5)
    save("citrine_turf_side", side, straw+" "+stone)


def deposits():
    dust = field(1732, 4, 5, 2)
    save("pale_ash", dust, "c3c2c0 cfcecb d7d5d0 dedcd7 e5e2dd", target="d7d5d0")
    prints = dust.copy()
    for x,y,shape in [(1,1,"..111. .10001 100001 100014 .1014. .244.."),
                      (1,8,".111 1001 1001 .144"),
                      (9,10,"1111. 10001 10001 .1001 .2144"),
                      (10,1,".111. .1001 .1001 ..44.")]:
        stamp(prints, x, y, shape)
    save("trodden_ash", prints, "adaaa7 c1bfbd d2d0cb dbd9d3 e4e2db", target="d0ceca")
    save("trodden_ash_faint", prints, "c1bfbc c9c7c3 d2d0cb dbd9d3 e4e2db", target="d2d0cb")
    silt = field(835, 4, 7, 1.8)
    stamp(silt, 14, 2, "..33444. 33222223 21111...")
    stamp(silt, 6, 9, "...3344. 33322223 2111100.")
    stamp(silt, 8, 14, "443. 2223 ..11")
    stamp(silt, 2, 8, ".43 421 11.")
    save("seabed", silt, "1b202b 242a34 2d323b 373e47 47505a", target="2d323b")


def wood():
    bark = field(6, 8, 2, 1.6)
    stamp(bark, 1, 2, "55.. .5.. .55. .5.5 .5..")
    stamp(bark, 7, 1, ".5. 555 5.. 55. ..5 .55")
    stamp(bark, 11, 3, "5.5 555 ..5 ..5")
    stamp(bark, 3, 9, "555. .5.. .55. .5.. 55..")
    stamp(bark, 9, 9, "5..5 5555 5..5 ...5 ..55")
    save("hallwood_bark_written", bark, "412719 563620 704929 875c35 976f42 d3a66a")
    wood = field(3605, 9, 2, 1.8)
    stamp(wood, 3, 2, "..13. .1233 12023 12013 .1213 .123. ..13.")
    stamp(wood, 11, 10, ".134 123. 103. 103. 123. .13.")
    sea = "555d74 757e98 99a3b9 b3bcd0 ced2df"
    save("tidewood_lined", wood, sea)
    stamp(wood, 1, 4, ".4554. 450054 400013 310013 .3122. .0110.")
    stamp(wood, 6, 8, ".54. 5014 4012 .210")
    stamp(wood, 11, 12, ".454. 45004 40112 .312. .01..")
    stamp(wood, 10, 2, "54. 402 21.")
    save("tidewood_barnacled", wood, sea+" e3e2df")


def fittings():
    gold = field(3988, 5, 4, 1.7)
    for x,y,shape in [(1,2,".455. 43221 .211."), (9,10,".5444 43221 .2111"),
                      (6,13,".44 431 21."), (12,1,"43. 321 .11"),
                      (3,8,"44. 321 11."), (7,5,"43 21")]:
        stamp(gold, x, y, shape)
    save("tithe_gold", gold, "a87235 c08a41 d9a953 e9bc63 f2d47d fff1b2")
    save("tithe_gold_lit", gold, "ae6e26 dc9934 f5c262 ffe18c fff1b4 fffff0")

    lamp = Image.new("L", (16,16))
    stamp(lamp, 0, 0, """
        3333333333333332 3222222332222221 3200000110000021 3200011111100021
        3200133333310021 3201344444321021 3201344444321021 3201354445321021
        3200135453210021 3200013442100021 3200002442000021 3200012222100021
        3200001111000021 3200000000000021 3222222222222221 1111111111111111""")
    save("dead_street_lamp", lamp, "261e1a 473323 76512a a6793c 635544 30231e")
    stamp(lamp, 7, 8, "55 55 55")
    stamp(lamp, 5, 4, "444444")
    save("street_lamp", lamp, "a26a29 be822f df9e3e f3c45f ffe897 fffbd1", glow=4)

    fuse = Image.new("L", (16,16), 0)
    # The live model takes the tip at (0,0) and the wick at (0,6).
    stamp(fuse, 0, 0, """
        554... 544... 4431.. .1321. .1231. 2311..
        321... 231... 1231.. .13221 ..12332... ...1123321
        .....11233211 .......11233211 .........1123321 ...........11233""")
    save("petard_match", fuse, "493425 735537 a78151 d9b576 e97425 ffde78")

    blade = field(10, 3, 3, 1.2).point(lambda v: v//2)
    stamp(blade, 2, 0, """
        ..........5 ........554 .......5543 ......55443 .....554433 ....5544333
        ....5444332 ...55443332 ...54443322 ..554433322 ..544433222 .5544333222
        .5444333222 55443332222 54443332222 44333322222""")
    save("quartz_blade", blade, "31353f 404550 696771 9b9697 d6d0cb fff4e6")

    # Six four-pixel blade strips. The last eight columns map to fittings.
    swords = Image.new("L", (32,32))
    for i, tip in enumerate([0,4,2,1,5,0]):
        for y in range(tip,32):
            depth = y-tip
            row = ("0500" if depth<3 else "0540" if depth<6 else
                   "0542" if depth<10 else "5431" if depth<20 else "4321")
            stamp(swords, i*4, y, row)
    for x,y in [(5,12),(10,17),(15,8),(18,20)]:
        stamp(swords,x,y,".7 77 76 76 .6 .6")
    for y in (0,8):
        stamp(swords,24,y,"55555554 54444443 43111132 43144132 43133132 43111132 43333332 22222221")
    for y in range(16,32,4):
        stamp(swords,24,y,"33213321 22132213 11321132 13211321")
    save("swordgrass", swords, "23242c 41424c 626773 8994a2 b4c3ce e2eded 651d1e 98332a")


def veins():
    marble = field(3415, 3, 3, 1.6).point(lambda v: 1+v)
    for x,y,shape in [(14,1,"..11... 11..112 .....41"), (5,4,"1.... 4111. ...01 ....1"),
                      (8,7,".1.. 1... 1... .111 ...4"), (12,10,"111. ...0 ...1"),
                      (8,5,".111.. 1...11"), (3,12,"...11 .11.. 1....")]:
        stamp(marble,x,y,shape)
    save("clear_marble", marble, "5585b6 719fce 74a5d9 85b4e2 99c3e9 b5d9f2")
    storm = field(42, 4, 3, 1.8)
    pen = ImageDraw.Draw(storm)
    forks = [[(9,1),(6,6),(9,6),(6,11),(5,14)],
             [(8,7),(12,7),(11,9),(14,11)]]
    for width, tone in [(5,3),(3,4),(1,5)]:
        for fork in forks:
            pen.line(fork, tone, width if fork == forks[0] else max(1, width-1))
    pen.line([(9,2),(7,6),(9,6),(7,10)],5)
    pen.line([(6,6),(9,6),(8,8)],5)
    save("stormlight", storm, "729dd3 85b0e3 99c5f1 b5deff c7efff f9ffff")


def masonry():
    green = field(3663, 5, 5, 2)
    stamp(green, 12, 3, "443. 3221 .11.")
    stamp(green, 5, 11, ".33 321 21.")
    save("marahstone", green, "153634 214640 2b524b 375f56 497367")

    red = field(3116, 4, 5, 1.7)
    pen = ImageDraw.Draw(red)
    for path in [[(1,4),(4,4),(6,6),(9,5),(9,2),(11,1)],
                 [(6,6),(5,8),(6,10),(3,13)],
                 [(9,5),(11,7),(14,7),(15,9)]]:
        pen.line(path, 0)
    stamp(red, 5, 6, "00. 03. 03.")
    stamp(red, 9, 4, "03. 00. .03")
    save("cracked_wrathstone", red, "361214 521b19 692620 7b3026 903f2e")

    chalk = field(1747, 5, 4, 2)
    stamp(chalk, 3, 8, "111. 0012 .34.")
    stamp(chalk, 11, 1, "01 34")
    save("ash_cast", chalk, "9e9d9b b1b0ae c0bebb cbcac6 d9d7d0")

    gilt = field(789, 3, 4, 1.6)
    stamp(gilt, 2, 4, "11..... .4011.. ...4401 ......4")
    stamp(gilt, 12, 13, "..11. 11.44 44...")
    save("gilt_marble_plain", gilt, "c4b59e d8cebc e6e0d4 eeeae0 f8f5ea")

    flags = field(105, 5, 5, 1.7)
    for x,y,w,h in [(0,0,10,7),(10,0,6,7),(0,7,5,9),(5,7,11,9)]:
        pen = ImageDraw.Draw(flags)
        pen.line([(x,y+h-1),(x,y),(x+w-1,y)], 0)
        pen.line([(x+1,y+h-2),(x+1,y+1),(x+w-2,y+1)], 3)
        pen.line([(x+2,y+h-1),(x+w-1,y+h-1)], 1)
    save("hall_flagstone", flags, "602b1f 71321f 87412a 9e5132 af6342")

    russet = field(3532, 4, 7, 2.2)
    stamp(russet, 2, 3, "..33444 3322221 2111...")
    stamp(russet, 9, 11, "44333.. 2222333 ..11112")
    save("russet_rock", russet, "653125 753925 82462e 925237 a66344")


def growth():
    dirt = field(3807, 7, 6)
    for x,y in [(1,4),(9,11),(6,0)]:
        stamp(dirt,x,y,".33 421 11.")
    save("withered_soil", dirt, "26251e 302e24 3a382c 444234 524e40")

    for name, seed, palette in [
        ("sun_moss",5316,"716025 82722c 918034 a18e40 b6a552"),
        ("garden_turf",1756,"387234 498838 599b40 6eae49 87be59")]:
        mat = field(seed, 7, 7, 2.3)
        stamp(mat, 2, seed%8, ".44. 4333 211.")
        stamp(mat, seed%13, 12, "34. 233 .12")
        save(name, mat, palette)
        if name == "garden_turf":
            side = Image.open(ROOT/"garden_loam.png").convert("RGB")
            for x,h in enumerate([5,4,5,7,6,5,4,6,8,6,6,4,5,6,6,5]):
                for y in range(h):
                    tone = mat.getpixel((x,y)) if y<h-1 else 0
                    side.putpixel((x,y), tuple(bytes.fromhex(palette.split()[tone])))
            side.save(ROOT/"garden_turf_side.png")

    light = field(1894, 5, 5, 2)
    save("garden_light",light,"ffdf9d ffebba fff3d5 fff8e2 fffef0")



def spike():
    blade = Image.new("L", (16,16))
    for y, row in enumerate(["3333444554332211","3333444554332211","2223334554322111",
                             "2222334554321111","1222334554321110","1122234554311100",
                             "1112234554311000","0111234554310000"]):
        stamp(blade,0,y,row)
        stamp(blade,0,15-y,row)
    stamp(blade,0,0,"6666666666666666 7777766777777666 8787777776677776 .78..77.76..77.6 .76..76.6...76.. ..6..6......6... .....6..........")
    save("blood_spike",blade,"222731 343943 494e58 616a78 8893a1 c5cdd3 481216 731a1b 9e312a")


def bowl():
    # The model samples rows 2..5 on the lip and 9..13 on the stem.
    cast = Image.new("L", (16,16))
    stamp(cast, 0, 0, """
        4445555444333344 3223444322221123 4455555443443344 3344443332332233
        2223332221221122 1112221110110011 2334443332221122 2233332221110011
        1122221110000001 1222234311110011 1222234311110011 1222234211110011
        1222234211110011 1111123100000011 3334445543332233 1111222211110011""")
    save("brazen_bowl",cast,"452512 663813 90551e b57a2d d8a049 f7d47b")
    embers = field(75,5,5)
    for x,y in [(2,4),(7,2),(10,7),(5,10),(12,12),(0,14),(4,7)]:
        stamp(embers,x,y,".333. 32113 21112 .1124 .44..")
    save("brazen_bowl_coals",embers,"120f14 21191c 362425 59403d 75453a")
    save("brazen_bowl_fire",embers,"71251c 9b311b d96223 ffa440 ffdf79")


if __name__ == "__main__":
    minerals()
    deposits()
    wood()
    fittings()
    veins()
    masonry()
    growth()
    spike()
    bowl()
