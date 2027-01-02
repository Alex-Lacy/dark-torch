"""Draw the relics and write their block and held models."""
import json
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch"
rng = Random(228)


def save(im, name):
    path = ROOT / "textures" / (name + ".png")
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)


def ink(im, x, y, rows, palette):
    d = ImageDraw.Draw(im)
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch != ".":
                d.point((x+i, y+j), "#" + palette[int(ch, 16)])


clay = "282523 514941 736a5e 918779 b4aa98 dcd2be fff6da".split()
skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
for k in range(4):
    for x, w, h in [(0, 16, 9), (18, 22, 8), (42, 8, 3)]:
        for j in range(h):
            for i in range(w):
                tone = 2 if j == h-1 else 4 if j == h-2 or x == 42 else 3
                ink(skin, x+i, k*9+j, [str(tone+rng.choice([0, 0, 0, -1, 1]))], clay)
    # Impressed whorls, turned a little differently on each ankle.
    for u in (0, 4, 8, 12):
        ink(skin, u, k*9+5, ["3223", "2134", "3443"][::1 if (u//4+k)%2 else -1], clay)
    ink(skin, 24, k*9+6, ["54544", "32221"], clay)
    ink(skin, 43, k*9+1, ["323", "454"], clay)
for x, w, h in [(0, 20, 9), (24, 14, 2)]:
    for y in range(h):
        ink(skin, x, 36+y, ["".join(rng.choice("223334") for _ in range(w))], clay)
letter = ["6..66.",
          ".66.6.",
          "..66..",
          ".6.66.",
          ".66..6"]
ink(skin, 2, 38, ["45555554", "41111113", "31111112", "31111112",
                  "31111112", "31111112", "23444432"], clay)
for im in (skin, glow):
    ink(im, 3, 39, letter, clay[:6]+["ffffff"])
save(skin, "entity/hod/woken_legs")
save(glow, "entity/hod/woken_legs_glow")

basalt = "11151e 1c2933 304450 4c6569 70847e 9fac96 d1cfac ffc76c fffada".split()
for name, rows, colors in [
    ("aleph", [
        "......0000......",
        ".....08aa80.....",
        "....09....90....",
        "...0a8....890...",
        "..0080....0a000.",
        ".054400..005540.",
        ".035540.0533440.",
        "..025540.012430.",
        "..001454002420..",
        "..05403544420...",
        "..0342014540....",
        "..0440.013540...",
        ".05430..013540..",
        ".034440..013440.",
        ".011110...01110.",
        "..0000.....000.."], clay + "39251d 72442a ac6d38 e1aa60".split()),
    ("makom", [
        "................",
        "....0000000.....",
        "..005666555000..",
        ".05655455555440.",
        ".05545444334530.",
        ".04554311123430.",
        "045542080013440.",
        "045432000704430.",
        "0344530800245430",
        ".045543235554320",
        ".054455554443320",
        ".03455444345320.",
        ".02334455443320.",
        "..011223332110..",
        "....000000000...",
        "................"], basalt)
]:
    sprite = Image.new("RGBA", (16, 16))
    ink(sprite, 0, 0, rows, colors)
    save(sprite, "item/relic/"+name)

# Project the whole 32-pixel run before splitting into block coordinates.
wood = "150f10 28191a 392422 50312a 644032 784f39 9b7050 c79e69 e6c98d f6e4b2".split()
atlas = Image.new("RGB", (64, 64), "#32211d")
for z in range(32):
    for x in range(16):
        grain = rng.choice([0, 0, 0, -1, 1])
        tone = [2, 3, 4, 4, 3, 4, 5, 5, 5, 5, 4, 3, 4, 4, 3, 2][x]
        ink(atlas, x, z, [str(tone+grain)], wood)
        # Old canvas with a rolled headrest and a double line of stitching.
        tone = 7 + (x+z//6) % 3 // 2
        if x in (2, 13) or z in (1, 30, 6):
            tone = 5
        elif x in (3, 12) and z % 3:
            tone = 6
        elif z in (3, 4, 19, 26):
            tone = 9
        ink(atlas, 16+x, z, [str(min(9, tone+(grain if z%7 == 0 else 0)))], wood)
    for y in range(12):
        tone = [5, 3, 7, 2, 4, 4, 3, 7, 2, 4, 3, 2][y]
        if z in (3, 4, 24, 25):
            tone = 7 if z in (3, 25) and y in (1, 5, 10) else 1
        ink(atlas, 32+z, y, [str(tone+rng.choice([0, 0, 0, -1, 1]))], wood)
    for x in range(16):
        ink(atlas, x, 32+z, [rng.choice("233344")], wood)
        ink(atlas, 16+x, 32+z, ["8675"[(x+z*2)%4]], wood)

# Paired hooks around an empty lozenge, cut black with a light bevel.
half = [
    "........", "...00...", "..088000", "..080088", "..00.080",
    ".00.080.", ".08080.0", ".0800.08", ".080.080", ".08080.0",
    ".00.080.", "..00.080", ".0800.08", ".0080000", "..008888",
    "....0000", "..000..0", "..088008", "...00808", "..0.0008",
    "..080.08", "..008008", "...00808", "....0000", ".....088",
    ".....000", "........", "........", "........", "........",
    "........", "........"]
ink(atlas, 0, 0, [r+r[::-1] for r in half], wood)
ink(atlas, 19, 55, [
    "..687878..",
    ".86455578.",
    "8747878478",
    "7657456457",
    "8548548478",
    "7656786476",
    ".87444478.",
    "..678787.."], wood)
save(atlas, "block/relic/coffin")


def model(path, texture, elements, display=None):
    data = {"textures": {"all": "darktorch:"+texture, "particle": "#all"},
            "elements": elements}
    if display:
        data["display"] = display
    dest = ROOT / "models" / (path+".json")
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(json.dumps(data, indent=2)+"\n", encoding="utf8")


def box(elements, bounds, offset=0, material="wood"):
    x, y, z, a, b, c = bounds
    faces = {}
    for face in ("up", "down", "west", "east", "north", "south"):
        if (face == "north" and z == 16) or (face == "south" and c == 16 and material != "stone"):
            continue
        if face in ("up", "down"):
            u, v, w, h = x, z, a, c
            if face == "down" or material == "wood":
                v, h = z+32, c+32
            if material in ("cloth", "rope"):
                u, w = x+16, a+16
        else:
            u, w = (z, c) if face in ("west", "east") else (x, a)
            v, h = 12-b, 12-y
            if material == "rope":
                u, w, v, h = x+16, a+16, 32, 32+b-y
                if face in ("west", "east"):
                    u, w = 16, 16+c-z
            elif material == "cloth":
                u, w, v, h = 16, 16+w-u, 5, 5+b-y
            elif material != "stone":
                u, w = 32+u, 32+w
        if material == "rope" and face == "up":
            v, h = z+32, c+32
        if material == "stone":
            if face == "down":
                v, h = z, c
            elif face != "up":
                v, h = 23-b, 23-y
        scale = 1 if material == "stone" else 4
        faces[face] = {"uv": [i/scale for i in (u, v, w, h)], "texture": "#all"}
    elements.append({"from": [x, y, z-offset], "to": [a, b, c-offset], "faces": faces})


for name, start, runs in [
    ("head", 0, [(0, 2, 2), (2, 4, 1), (4, 13, 0), (13, 16, 1)]),
    ("foot", 16, [(16, 23, 1), (23, 32, 2)])
]:
    hull, lid = [], []
    for z, end, x in runs:
        a = 16-x
        box(hull, (x, 0, z, a, 2, end), start)
        for side in (x, a-1):
            box(hull, (side, 2, z, side+1, 9, end), start)
        box(hull, (x+1, 2, max(1, z), a-1, 3, min(31, end)), start, "cloth")
        box(lid, (x, 9, z, a, 12, end), start, "lid")
    if start == 0:
        box(hull, (3, 2, 0, 13, 9, 1))
        box(hull, (3, 3, 2, 13, 4, 6), 0, "cloth")
    else:
        box(hull, (3, 2, 31, 13, 9, 32), start)
        for x, z, a, c in [(5, 23, 11, 24), (4, 24, 12, 25), (11, 25, 13, 29),
                           (4, 29, 12, 30), (5, 30, 11, 31), (3, 25, 5, 29),
                           (6, 25, 10, 26), (6, 26, 7, 28), (6, 28, 10, 29),
                           (9, 27, 10, 28), (8, 27, 9, 28)]:
            box(lid, (x, 12, z, a, 13, c), start, "rope")
        box(lid, (4, 13, 26, 7, 14, 27), start, "rope")
    model("block/relic/coffin_"+name, "block/relic/coffin", hull)
    model("block/relic/coffin_lid_"+name, "block/relic/coffin", lid)


rock = Image.new("RGB", (16, 16))
for z in range(16):
    for x in range(16):
        tone = 4 if z < 12 else 15-z
        if 5 <= x < 11 and 5 <= z < 10:
            tone = 2
        if 6 <= x < 10 and 6 <= z < 9:
            tone = 1
        ink(rock, x, z, [str(max(0, tone+rng.choice([-1, 0, 0, 0, 1])))], basalt)
ink(rock, 6, 6, ["8..1", "..7.", ".8.1"], basalt)
save(rock, "item/relic/makom_held")
stone = []
for bounds in [
    (3, 7, 5, 13, 8, 10), (5, 7, 4, 12, 8, 5), (5, 7, 10, 11, 8, 11),
    (5, 8, 3, 12, 10, 5), (4, 8, 10, 11, 10, 12),
    (2, 8, 5, 5, 10, 10), (11, 8, 5, 14, 10, 9), (11, 8, 9, 13, 10, 11),
    (5, 8, 5, 11, 9, 6), (5, 8, 9, 11, 9, 10),
    (5, 8, 6, 6, 9, 9), (10, 8, 6, 11, 9, 9)
]:
    box(stone, bounds, material="stone")
model("item/relic/makom_held", "item/relic/makom_held", stone, {
    view+"_"+hand+"hand": {"rotation": [25, 0, 0], "translation": [0, 3, 1],
                            "scale": [s, s, s]}
    for view, s in (("firstperson", 0.55), ("thirdperson", 0.42))
    for hand in ("left", "right")
})
