"""Repaint Peacock from the model's box nets."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

rng = Random(42)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
palette = {
    "blue": "0968ae",
    "crown": "14b5c1",
    "chest": "084288",
    "back": "147466",
    "wing": "c38751",
    "pinion": "24354a",
    "bill": "debb81",
    "foot": "90775b",
    "plume": "087163",
}


def paint(u, v, w, h, d, material):
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for side, (dx, dy, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                point = u + dx + x, v + dy + y
                color = palette[material]
                shade = rng.choice([-9, -4, 0, 0, 4, 8])
                if side == 0:
                    shade += 12
                elif side == 1:
                    shade -= 18
                else:
                    shade += round(10 - 21*y/height)
                front = x if side == 4 else width-1-x

                if material == "blue" and side in (2, 4) and w == 4:
                    if (y == 0 and front < 3) or (y == 2 and front in (1, 2)):
                        color = "e7ffff"
                    if y == 1 and front <= 2:
                        color = "081425" if front != 2 else "123963"
                if material == "blue" and w == 4 and side == 3 and x in (0, 3):
                    if y < 2:
                        color = "e7ffff" if y == 0 else "081425"
                if material == "blue" and w == 3:
                    color = ["13acc2", "108bc3", "0761ae", "1051a2"][min(3, y//2)]
                    if side == 3 and x == 1:
                        shade += 23
                if material == "wing" and side >= 2:
                    color = ("ebbc79", "513c36", "a0522d")[(y+x//2) % 3]
                if material == "back" and (x//2+y) % 3 == 0:
                    color = "64ac55"
                if material == "plume" and side < 2:
                    r = abs(x - w//2)
                    color = "aac262" if not r else ("126958", "169576", "084849")[(y+r) % 3]
                    if y < 8:
                        row = ["..ggg..", ".gaaaag", "gatttag", "gtnnntg",
                               "gtnnntg", ".attta.", "..aaa..", "...g..."][y]
                        key = row[min(x, w-1-x)]
                        color = {".": "14554b", "g": "95b74c", "a": "e9ad49",
                                 "t": "16c6ce", "n": "061f52"}[key]
                        if key == "a" and y in (1, 6) and r <= 1:
                            glow.load()[point] = (209, 148, 49, 255)
                    if y == 0 and r >= 2 or y == 1 and r == 3:
                        continue
                if material == "plume" and side >= 2:
                    if side == 5 and abs(x - w//2) >= 2:
                        continue
                    if side in (2, 4) and front >= d-2:
                        continue

                rgb = ImageColor.getrgb("#" + color)
                skin.load()[point] = tuple(max(0, min(255, c + shade)) for c in rgb)


# body
paint(0, 133, 7, 7, 12, "back")
# breast
paint(92, 170, 6, 8, 6, "chest")
# neck
paint(116, 170, 3, 9, 4, "blue")
# head
paint(206, 170, 4, 4, 5, "blue")
# beak
paint(18, 187, 2, 1, 3, "bill")
# jaw
paint(40, 187, 2, 1, 2, "foot")
# leftCrest
paint(28, 187, 1, 3, 1, "pinion")
paint(48, 187, 1, 2, 1, "crown")
# leftWing
paint(130, 170, 2, 5, 8, "wing")
paint(170, 170, 2, 3, 7, "pinion")
# leftLeg
paint(232, 170, 2, 3, 2, "chest")
# leftShank
paint(224, 170, 1, 5, 1, "foot")
paint(240, 170, 1, 1, 4, "bill")
# rightCrest
paint(32, 187, 1, 3, 1, "pinion")
paint(52, 187, 1, 2, 1, "crown")
# rightWing
paint(150, 170, 2, 5, 8, "wing")
paint(188, 170, 2, 3, 7, "pinion")
# rightLeg
paint(0, 187, 2, 3, 2, "chest")
# rightShank
paint(228, 170, 1, 5, 1, "foot")
paint(8, 187, 1, 1, 4, "bill")
# middleCrest
paint(36, 187, 1, 3, 1, "pinion")
paint(56, 187, 1, 2, 1, "crown")
# eye0
paint(124, 108, 7, 1, 23, "plume")
# eye1
paint(128, 82, 7, 1, 24, "plume")
# eye2
paint(190, 82, 7, 1, 24, "plume")
# eye3
paint(66, 55, 7, 1, 25, "plume")
# eye4
paint(130, 55, 7, 1, 25, "plume")
# eye5
paint(0, 28, 7, 1, 26, "plume")
# eye6
paint(66, 28, 7, 1, 26, "plume")
# eye7
paint(0, 0, 7, 1, 27, "plume")
# eye8
paint(68, 0, 7, 1, 27, "plume")
# eye9
paint(136, 0, 7, 1, 27, "plume")
# eye10
paint(132, 28, 7, 1, 26, "plume")
# eye11
paint(0, 55, 7, 1, 26, "plume")
# eye12
paint(0, 82, 7, 1, 25, "plume")
# eye13
paint(64, 82, 7, 1, 25, "plume")
# eye14
paint(0, 108, 7, 1, 24, "plume")
# eye15
paint(62, 108, 7, 1, 24, "plume")
# eye16
paint(184, 108, 7, 1, 23, "plume")
# cover0
paint(144, 152, 7, 1, 16, "plume")
# cover1
paint(190, 152, 7, 1, 16, "plume")
# cover2
paint(188, 133, 7, 1, 17, "plume")
# cover3
paint(0, 152, 7, 1, 17, "plume")
# cover4
paint(38, 133, 7, 1, 18, "plume")
# cover5
paint(88, 133, 7, 1, 18, "plume")
# cover6
paint(138, 133, 7, 1, 18, "plume")
# cover7
paint(48, 152, 7, 1, 17, "plume")
# cover8
paint(96, 152, 7, 1, 17, "plume")
# cover9
paint(0, 170, 7, 1, 16, "plume")
# cover10
paint(46, 170, 7, 1, 16, "plume")

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/tiferet"
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "peacock.png")
glow.save(out / "peacock_glow.png")
