"""Draw the Sister's 128px box UVs, one texel per model unit."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/chesed"
cloth = "101e2b 192f40 213e52 30536a 446e85 6796a8 93c7d1".split()
linen = "547689 7392a1 95b4bf b6ced2 d4e3df e9f1e7 fffcf0".split()
skin = "452a27 6b3d33 915644 b97758 d69770 ebb68a ffd6a6".split()
metal = "361e17 63321d 935025 c57b36 eba64d ffd77e fff3b4".split()
water = "1f617d 3385ab 50b9d1 79e1ec b1faff e2fffe ffffff".split()
base = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", base.size)
rng = Random(17)


def paint(u, v, rows, palette):
    for y, row in enumerate(rows):
        for x, tone in enumerate(row):
            if tone == " ":
                continue
            color = bytes.fromhex(palette[int(tone)])
            pos = u+x, v+y
            assert not base.getpixel(pos)[3], pos
            base.putpixel(pos, (*color, 255))
            if palette is water and int(tone) >= 3:
                glow.putpixel(pos, (*color, 255))


def box(u, v, w, h, d, palette, folds, front=None, back=None, top=None):
    def panel(width, height, shade):
        rows = []
        for y in range(height):
            row = ""
            for x in range(width):
                tone = int(folds[x % len(folds)]) + shade
                if palette is cloth or palette is linen:
                    tone += rng.choice([-1, 0, 0, 0, 0, 0, 1])
                    if y == height-1:
                        tone -= 1
                row += str(max(0, min(6, tone)))
            rows.append(row)
        return rows

    paint(u+d, v, top or panel(w, d, 1), palette)
    paint(u+d+w, v, panel(w, d, -1), palette)
    for offset, width, pattern in ((0, d, None), (d, w, front),
                                   (d+w, d, None), (2*d+w, w, back)):
        rows = pattern or panel(width, h, 0)
        assert len(rows) == h and all(len(row) == width for row in rows)
        paint(u+offset, v+d, rows, palette)


# Folded brow band, shadow under the veil and a warm exposed nose.
box(0, 0, 10, 7, 10, linen, "4534543254", [
    "4555665554", "5545556654", "5444455553", "5344444434",
    "5466666645", "4355555534", "4212222124"])
box(40, 0, 8, 3, 8, skin, "12333321", ["11211211", "23422432", "12311321"])
box(72, 0, 2, 3, 2, skin, "32", ["32", "54", "32"])
for u in (80, 100):
    box(u, 0, 1, 3, 9, linen, "423543243")
box(40, 11, 8, 3, 1, linen, "45345432")
box(0, 18, 10, 9, 1, linen, "3424534253", back=[
    "3424534253", "4524543244", "4513543254", "3513442153", "3423432153",
    "3424432243", "2314321342", "3123321232", "4532112354"])
box(22, 18, 8, 2, 1, linen, "32122123", back=["45544454", "12344321"])
box(40, 18, 6, 2, 4, linen, "343343")
box(60, 18, 2, 4, 1, linen, "35", ["45", "35", "34", "23"])
box(66, 18, 2, 4, 1, linen, "53", ["54", "53", "43", "32"])
paint(121, 0, ["52"], water)
paint(120, 1, ["4544", "1212"], water)
box(124, 0, 1, 1, 1, water, "3")

# White bib over the scapular, with a small bronze clasp.
box(0, 30, 8, 13, 6, cloth, "13221321", [
    "        ", "        ", "2      2", "12    21", "012  210",
    "210  012", "32122123", "23133132", "13123131", "23133132",
    "12122121", "01011010", "12122121"])
paint(6, 36, ["56655665", "45566554", " 455554 ", "  4554  ", "   44   "], linen)
paint(9, 41, ["23"], metal)

# Narrow broken reflections follow the creases down to a saturated hem.
box(28, 30, 10, 9, 8, cloth, "25132134", [
    "2312332132", "2513433143", "2412432152", "2312332142",
    "3612322142", "2411221132", "1311221121", "2433443342", "0100110010"],
    back=["2312332132", "2513423152", "2413522142", "2413322142",
          "2312321152", "1411221162", "1311121131", "2433443342", "0100110010"])
box(64, 30, 4, 2, 5, cloth, "1211", ["2322", "0000"])
for u, height in ((0, 6), (46, 5)):
    box(u, 78, 4, 12, 5, cloth, "24312", [
        "4654", "3542", "2431", "2521", "1321", "1421",
        "2311", "2132", "1321", "1211", "1110", "0100"])
    box(u+18, 50, 4, height, 4, cloth, "2531", ["3653", "1421", "2211", "3433", "1110", "0100"][:height])
    box(u+34, 50, 3, 3, 3, skin, "332", ["454", "343", "222"])

# Hammered bowl, dark mouth, turned foot, loop handle and rising lip.
box(0, 66, 6, 5, 5, metal, "23421", ["345443", "465322", "352212", "242123", "123321"])
box(22, 66, 4, 1, 4, metal, "3542")
box(38, 66, 3, 3, 3, metal, "241", ["131", "251", "342"])
box(50, 66, 4, 1, 4, metal, "4653", top=["3443", "3002", "4003", "5654"])
box(66, 66, 4, 1, 4, metal, "3542")
box(82, 66, 4, 1, 1, metal, "4532")
box(92, 66, 1, 2, 1, metal, "3")
box(96, 66, 2, 1, 1, metal, "32")
box(102, 66, 2, 4, 2, metal, "32", ["54", "43", "23", "12"])
box(110, 66, 2, 2, 2, metal, "43")
box(118, 66, 3, 1, 2, metal, "354")
OUT.mkdir(parents=True, exist_ok=True)
base.save(OUT / "sister_of_mercy.png")
glow.save(OUT / "sister_of_mercy_glow.png")
