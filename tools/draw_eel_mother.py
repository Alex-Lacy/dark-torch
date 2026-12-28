"""Paint the Eel-mother's shared skin bands, face, sails and brood."""
from pathlib import Path
from random import Random
from math import sin, hypot
from PIL import Image, ImageDraw

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/yesod"
out.mkdir(parents=True, exist_ok=True)
rng = Random(921)
atlas = Image.new("RGBA", (256, 256))
ink = ImageDraw.Draw(atlas)
colors = "080f16 101b24 182931 243944 34505a 49676e 638287 88a1a1 a8bcb6 cbd6c9 e6eee0 f5fff9".split()
P = ["#" + c for c in colors]


def wash(x, y, w, h, tone):
    for j in range(h):
        for i in range(0, w, 2):
            k = tone(i, j) if callable(tone) else tone
            k += rng.choice([-1, 0, 0, 0, 0, 1])
            ink.line((x+i, y+j, x+min(w-1, i+1), y+j), P[max(0, min(k, 11))])


def net(x, y, w, h, d, top, bottom, flank):
    wash(x+d, y, w, d, top)
    wash(x+d+w, y, w, d, bottom)
    wash(x, y+d, 2*(w+d), h, flank)


# A broken lateral line, with silver commas like the young in their shells.
for v in (0, 82):
    def skin(i, j):
        tide = j + round(1.4*sin(i*.33) + sin(i*.81))
        if tide > 21:
            return min(9, 4 + (tide-22)//2)
        if tide > 17:
            return 3
        return 2 if j < 9 else 1

    net(0, v, 32, 36, 46, 2, 8, skin)
    for x in (0, 78):
        panel = atlas.crop((x, v+46, x+46, v+82))
        pen = ImageDraw.Draw(panel)
        for i in range(50):
            a, b = rng.randrange(46), rng.randrange(3, 26)
            pen.rectangle((a, b, a+rng.randrange(3), b+rng.randrange(2)), rng.choice(P[2:6]))
        for a, b, r in ([(11, 14, 6), (32, 16, 4)] if v else [(23, 13, 7)]):
            pen.ellipse((a-r, b-r, a+r, b+r), P[1], P[4])
            pen.arc((a-r+1, b-r+1, a+r-1, b+r-1), 75, 351, P[7], 2)
            pen.arc((a-r+1, b-r+1, a+r-1, b+r-1), 205, 300, P[10])
            pen.line((a+r-2, b, a+1, b+2, a-1, b+1), P[6], 2)
            pen.point((a+r-2, b-1), P[11])
        for a in range(1, 46, 6):
            pen.line((a, 20, a+2, 20), P[7])
            b = rng.randrange(5, 9)
            pen.line((a, b, a+rng.randrange(4), b), rng.choice(P[5:11]))
        atlas.paste(panel if x == 0 else panel.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (x, v+46))
    for i in range(28):
        x, y = rng.randrange(48, 72), v+rng.randrange(44)
        ink.line((x, y, x+2, y), rng.choice(P[3:6]))


# Ribbed membrane with a nicked trailing edge and a deeper old tear.
for v in (0, 59, 118):
    for i in range(44):
        edge = round(2 + 1.6*sin(i*.15) + .6*sin(i*.57))
        if v == 59:
            edge += max(0, 10-abs(i-24)*2) + max(0, 5-abs(i-31)*2)
        if v == 118:
            edge += max(0, 10-(43-i)//2)
        for j in range(max(edge, 0), 15):
            rib = (i+j//3) % 6
            k = 2 + (14-j)//5 + (2 if rib == 0 else 0)
            if j == edge:
                k = 9
            for x in (158+i, 246-i):
                ink.point((x, v+44+j), P[k])
    for x in (202, 247):
        start = 56 if v == 118 and x == 202 else 47
        ink.line((x, v+start, x, v+58), P[4])

    wash(203, v, 1, 44, 2)

net(182, 207, 1, 30, 19, 8, 7, lambda i, j: 8 if j in (0, 29) else 3 + (i+j//3) % 5//3*2)
net(222, 210, 1, 25, 10, 7, 7, lambda i, j: 7 if j in (0, 24) else 3 + (i+j//3) % 5//3*2)

# Round the free edge of the caudal fin.
for i in range(10):
    cut = max(0, i-4)
    for j in range(25):
        if min(j, 24-j) < cut:
            for x in (222+i, 242-i):
                ink.point((x, 220+j), (0, 0, 0, 0))
        elif min(j, 24-j) == cut:
            for x in (222+i, 242-i):
                ink.point((x, 220+j), P[8])
ink.rectangle((243, 220, 243, 244), (0, 0, 0, 0))

# Skull, ivory lower lip and loose throat folds.
net(0, 164, 30, 13, 38, 2, 1, lambda i, j: [4, 3, 3, 2, 2, 1, 1, 2, 3, 4, 5, 7, 4][j])
net(0, 215, 26, 9, 31, 2, 7, lambda i, j: [4, 7, 9, 8, 8, 7, 7, 6, 5][j])
net(115, 224, 16, 8, 14, 2, 1, lambda i, j: [4, 3, 3, 2, 2, 3, 5, 1][j])
net(136, 179, 16, 26, 18, 2, 6, lambda i, j: min(8, 2+max(0, j-12)//2))
for x in (136, 170):
    for i in (3, 8, 13):
        for j in range(7, 25):
            a = x+i+round(2*sin(j*.26))
            ink.point((a, 197+j), P[2 if j < 17 else 5])
            ink.point((a+1, 197+j), P[5 if j < 17 else 9])
for i in range(5, 100, 4):
    ink.point((i, 211), P[1])
    ink.point((i, 212), P[9])
    ink.point((i, 249), P[4])
for x in (7, 10, 15):
    for j in range(11):
        a = x+j//2
        ink.point((a, 201+j), P[8])
        ink.point((a+1, 201+j), P[5])
for i in range(8):
    ink.line((120+i*4, 239, 122+i*4, 239), P[7])

# Recessed moon-white irises under dark lids.
net(112, 82, 4, 8, 9, 1, 3, 1)
for x in (112, 125):
    eye = Image.new("RGBA", (9, 8))
    for j, row in enumerate(["111111111", "000000011", "08aa98001", "0b9009700",
                             "088007601", "105776011", "210000124", "432112343"]):
        for i, c in enumerate(row):
            eye.putpixel((i, j), tuple(bytes.fromhex(colors[int(c, 16)]))+(255,))
    atlas.paste(eye if x == 112 else eye.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (x, 91))
net(138, 82, 4, 6, 5, 3, 1, 2)
ink.rectangle((144, 88, 145, 91), P[0])

# Cutout glass needles. Offset lower and upper tips interlock.
for x, y, h, lower in [(0, 22, 7, False), (112, 22, 6, True), (0, 117, 7, False), (23, 117, 7, True)]:
    w = 10 if y == 117 else 22
    for i in range(0, w-1, 3 if w == 22 else 2):
        size = rng.randint(h-3, h)
        for j in range(size):
            a = x+i+int(j > size//2)
            b = y+(h-1-j if lower else j)
            ink.point((a, b), P[min(11, 6+j*2)])
            if j < size//2:
                ink.point((a+1, b), P[9])
    if w == 22:
        atlas.paste(atlas.crop((x, y, x+w, y+h)).transpose(Image.Transpose.FLIP_LEFT_RIGHT), (x+w, y))
    else:
        atlas.paste(atlas.crop((x, y, x+w, y+h)), (x+11, y))
net(112, 101, 16, 10, 2, 1, 1, 1)
for x, source in ((112, 1), (128, 24)):
    needles = atlas.crop((source, 117, source+7, 124))
    atlas.paste(needles, (x, 121))
    atlas.paste(needles.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (x+7, 121))
net(0, 82, 12, 3, 14, 7, 5, lambda i, j: 9-j)
wash(46, 96, 6, 3, 2)
net(0, 100, 8, 3, 12, 8, 6, 9)

# Nacre and the single curled fry visible through it.
net(206, 179, 12, 16, 12, 11, 6, lambda i, j: int(11-hypot(i % 12-5, j-5)*.48))
for x in (206, 230):
    ink.arc((x+2, 194, x+10, 202), 40, 349, P[5], 2)
    ink.rectangle((x+7, 196, x+10, 199), P[4])
    ink.point((x+9, 197), P[11])
    ink.line((x+9, 201, x+6, 199), P[6])
    ink.line((x+1, 195, x+4, 192), P[11], 2)

atlas.save(out / "eel_mother.png")
Image.new("RGBA", atlas.size).save(out / "eel_mother_glow.png")
