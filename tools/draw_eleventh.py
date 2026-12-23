#!/usr/bin/env python3
"""Draws everything the Eleventh wears: five skins, its thought bubbles, its halo and the two relic icons.
The skin layout matches EleventhModel. Needs numpy and Pillow."""
import pathlib
import numpy as np
from PIL import Image

OUT = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/darktorch_companion/textures"
NATURES = {"kind": ("3FA9FF", "E4F4FF"), "fierce": ("D01838", "FF6022"), "stubborn": ("58E0A0", "E6FFF2"),
           "showoff": ("FFA014", "FFF1CC"), "dreamy": ("9A4DF5", "F0E2FF")}


def rgb(h):
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)


CLAY, SHADE, DARK, GOLD, INK, GLINT, TEAR = (rgb(h) for h in ("C9B79C", "8E7A63", "5A4A3C", "FFD24A", "1A1020", "FFFFFF", "BFEFFF"))
# Left half, mirrored about the gap between the eyes.
EYES = [
    "...|.o#|.##|.##", "###|#o#|###|###", ".#.|###|#.#|...",
    "...|###|.##|...", "...|...|###|...", "#..|##.|.##|.##",
    "..#|.##|##.|T..", ".##|#o#|#.#|##.",
]
SHARDS = {"kind": "D3BDA3", "fierce": "DFCCB2", "stubborn": "B9AC92",
          "showoff": "E1CFAD", "dreamy": "C7A9AC"}


class Skin:
    def __init__(self, seed):
        self.px = np.zeros((64, 128, 4), np.uint8)
        self.rng = np.random.default_rng(seed)

    def put(self, x, y, c):
        self.px[y, x] = (*np.clip(c, 0, 255).astype(int), 255)

    def faces(self, u, v, w, h, d):
        """The six faces of a box as the game unwraps it."""
        return [("top", u + d, v, w, d), ("bottom", u + d + w, v, w, d),
                ("right", u, v + d, d, h), ("front", u + d, v + d, w, h),
                ("left", u + d + w, v + d, d, h), ("back", u + 2 * d + w, v + d, w, h)]

    def paint(self, box, palette, pattern=None):
        for face, x0, y0, w, h in self.faces(*box):
            for y in range(h):
                for x in range(w):
                    if face == "top":
                        k = 4 if x == 0 or y == 0 else 3
                    elif face == "bottom":
                        k = 0
                    elif pattern and w == len(pattern[0]):
                        k = int(pattern[y][x])
                    else:
                        k = 1 if h > 1 and y == h - 1 else 3 if x == 0 else 2
                    self.put(x0 + x, y0 + y, palette[k])


def skin(name, main, pale, seed):
    s = Skin(seed)
    glow = [main * .68 + rgb("19072A"), main * .91, main,
            main * .83 + pale * .17, main * .40 + pale * .60, pale]
    if name == "fierce":
        glow = [rgb(h) for h in ("840D29", "AD102C", "D01832", "EB2524", "FF3C1B", "FF6022")]
    s.paint((0, 0, 8, 5, 5), glow, ["11222211", "22233222", "22344322", "22233222", "12222221"])
    s.paint((26, 0, 6, 5, 2), glow, ["122221", "233332", "234432", "123321", "011110"])
    s.paint((42, 0, 4, 4, 1), glow, ["1222", "2342", "2232", "1221"])
    s.paint((52, 0, 6, 1, 5), glow, ["012210"])
    s.paint((74, 0, 6, 2, 5), glow, ["122221", "223322"])
    # Rising flecks in the side light.
    for x0 in (0, 13):
        for y, row in enumerate(["11221", "22332", "23423", "34332", "12111"]):
            for x, k in enumerate(row):
                s.put(x0 + x, 5 + y, glow[int(k)])
    for box in [(0, 12, 3, 4, 2), (10, 12, 2, 1, 2), (18, 12, 1, 1, 1),
                (104, 0, 3, 3, 2), (30, 12, 1, 2, 1), (34, 12, 7, 3, 1),
                (50, 12, 1, 3, 2), (56, 12, 3, 7, 2), (96, 0, 2, 1, 2), (66, 12, 2, 3, 2),
                (104, 12, 5, 4, 2), (118, 12, 3, 1, 2)]:
        u, v, w, h, d = box
        tip = h == 1
        s.paint(box, glow, ["".join(str((4 if tip else 2) + int(x == w // 2 and y < 2))
                                    for x in range(w)) for y in range(h)])

    # Fired slip, dark exposed core, and a pale fresh break.
    base = rgb(SHARDS[name])
    clay = [rgb("523C40"), base * .64, base * .86, base, base * 1.12]
    for box in [(0, 24, 8, 1, 8), (32, 24, 6, 2, 1), (48, 24, 1, 2, 6),
                (64, 24, 1, 2, 1), (70, 24, 2, 1, 1), (78, 24, 1, 2, 2),
                (86, 24, 6, 1, 1), (102, 24, 1, 1, 6), (76, 34, 9, 1, 6),
                (28, 34, 10, 2, 1), (50, 34, 2, 1, 1), (56, 34, 3, 1, 1),
                (64, 34, 1, 3, 4), (0, 44, 6, 1, 4), (20, 44, 2, 1, 2), (48, 54, 5, 1, 3),
                (28, 44, 3, 1, 3), (40, 44, 3, 2, 3), (52, 44, 2, 1, 2),
                (60, 44, 12, 3, 7), (32, 50, 2, 4, 5), (14, 52, 3, 1, 4)]:
        s.paint(box, clay)
        for face, x0, y0, w, h in s.faces(*box):
            if face != "bottom":
                for _ in range(w * h // 6):
                    s.put(x0 + s.rng.integers(w), y0 + s.rng.integers(h), clay[s.rng.choice([1, 2, 3])])
    for x0, y0, row in [(29, 35, "4330323334"), (29, 36, "3214034322"), (51, 35, "23"),
                        (57, 35, "302"), (33, 25, "343204"), (33, 26, "212031"),
                        (64, 38, "4233"), (64, 39, "3202"), (64, 40, "2103"),
                        (69, 38, "3324"), (69, 39, "3032"), (69, 40, "3012")]:
        for x, k in enumerate(row):
            s.put(x0 + x, y0, clay[int(k)])
    for x, y in [(84, 34), (85, 35), (85, 36), (86, 37), (87, 37), (5, 46), (6, 47),
                 (69, 48), (69, 49), (70, 50), (70, 51), (71, 52), (72, 52), (72, 53)]:
        s.put(x, y, clay[0])

    s.paint((80, 12, 2, 2, 2), clay, ["42", "10"])
    s.paint((88, 12, 2, 2, 2), [rgb(h) for h in ("B85816", "E98D19", "FFBE22", "FFDD51", "FFF9AE")], ["43", "21"])
    s.paint((96, 12, 2, 2, 2), glow, ["54", "32"])
    for i, eye in enumerate(EYES):
        for y, row in enumerate(eye.split("|")):
            for x, ch in enumerate(row):
                if ch != ".":
                    for at in (x, 7 - x):
                        s.put(i * 16 + at, 60 + y, {"#": INK, "o": GLINT, "T": TEAR}[ch])
    return s.px


ICONS = {
    "HEART": ("R", [".##..##.", "########", "########", "########", ".######.", "..####..", "...##..."]),
    "BANG": ("K", ["..##..", "..##..", "..##..", "..##..", "......", "..##.."]),
    "WHAT": ("K", [".####.", "##..##", "...##.", "..##..", "......", "..##.."]),
    "NO": ("R", ["##..##", ".####.", "..##..", ".####.", "##..##"]),
    "SLEEP": ("V", ["####....", "..#.....", ".#......", "####.###", ".......#", "......#.", ".....###"]),
    "TEAR": ("B", ["..##..", "..##..", ".####.", "######", "######", ".####."]),
    "NOTE": ("K", ["..####", "..#..#", "..#..#", "..#..#", "###.##", "###.##"]),
    "ANGER": ("R", ["##.##.", ".#.#..", "......", "##.##.", ".#.#.."]),
    "BARRED": ("R", [".#####.", "##...##", "#.##..#", "#..##.#", "##...##", ".#####."]),
}
INKS = {"R": rgb("D8324A"), "K": rgb("3A2E48"), "V": rgb("7A5CC8"), "B": rgb("4AA8E8"), "G": rgb("E0A020")}
ORDER = ["NONE", "HEART", "BANG", "WHAT", "NO", "SLEEP", "TEAR", "NOTE", "ANGER", "BARRED", "ONE", "TWO", "THREE", "ITEM", "ITEM_WHAT", "ITEM_NO"]


def bubbles():
    """Sixteen cells of sixteen pixels; a paper-white cloud with a tail, and one drawing in each."""
    px = np.zeros((64, 64, 4), np.uint8)
    paper, rim = rgb("FBF8F0"), rgb("4A3E58")
    for i, name in enumerate(ORDER[1:], 1):
        ox, oy = i % 4 * 16, i // 4 * 16
        inside = np.zeros((16, 16), bool)
        inside[1:13, 1:15] = True
        for y, x in ((1, 1), (1, 14), (12, 1), (12, 14)):
            inside[y, x] = False
        inside[13, 6:9] = True
        inside[14, 6:7] = True
        pad = np.pad(inside, 1)
        edge = inside & ~(pad[:-2, 1:-1] & pad[2:, 1:-1] & pad[1:-1, :-2] & pad[1:-1, 2:])
        cell = px[oy:oy + 16, ox:ox + 16]
        cell[inside] = (*paper, 255)
        cell[edge] = (*rim, 255)
        if name == "ITEM_WHAT":
            draw(cell, ["###", "..#", ".#.", "...", ".#."], INKS["K"], 10, 4)
        elif name == "ITEM_NO":
            draw(cell, ["#.#", ".#.", "#.#"], INKS["R"], 10, 5)
        elif name in ICONS:
            ink, rows = ICONS[name]
            draw(cell, rows, INKS[ink], 8 - (len(rows[0]) + 1) // 2, 7 - len(rows) // 2)
        elif name in ("ONE", "TWO", "THREE"):
            # How many times it has watched, out of three.
            for k in range(3):
                draw(cell, ["###"] * 3, INKS["G"] if k <= ("ONE", "TWO", "THREE").index(name) else rgb("D9D2C4"), 2 + 4 * k + (k > 0), 5)
    return px


def draw(cell, rows, ink, x0, y0):
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == "#":
                cell[y0 + y, x0 + x] = (*ink, 255)


def halo():
    y, x = np.mgrid[0:64, 0:64]
    r = np.hypot(x - 31.5, y - 31.5) / 31.5
    a = np.clip(1 - r, 0, 1) ** 2.2
    px = np.full((64, 64, 4), 255, np.uint8)
    px[..., 3] = (a * 255).astype(np.uint8)
    return px


def icon(rows, ink):
    px = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[y, x] = (*np.clip(ink[ch], 0, 255), 255)
    return px


PALETTE = {"o": DARK, "c": CLAY, "s": SHADE, "l": CLAY * 1.14, "k": INK, "g": GOLD, "b": GOLD * 0.75, "w": GLINT, "m": rgb("CFCFCF"), "d": rgb("9A9A9A")}
SEALED = ["................", "......ooo.......", ".....olllo......", "....ooooooo.....", "...ollcccsso....", "..olllcccccso...", ".ollccckcccsso..", ".olcccckkccsso..",
          ".olccccckkcsso..", ".olcccccckcsso..", ".oscccccccsso...", ".osccccccccso...", "..osscccccso....", "...oosssssoo....", ".....ooooo......", "................"]
# One lid for each nature, over the same bowl and beads.
LIDS = {
    "kind": [".......oo.......", "......ollo......", ".....ollcso.....", "...olllcccsso..."],
    "fierce": ["..ooo......ooo..", "..olo......olo..", "..olo......oso..", "..ollloooocsso.."],
    "stubborn": ["................", ".oooooooooooooo.", ".ollllccckcccso.", "..oosscckcssoo.."],
    "showoff": ["......oooo......", ".......lo.......", ".......lo.......", "...ollllccsso..."],
    "dreamy": ["....oo..........", "...olloooo......", "..olllccclooo...", "..osscccccccso.."],
}
BOWL = ["..olc.cccc.cso..", "..oc........so..", "................", "g..............g", "b.o..........o.b", "..oo........so..", "..olcc.ccccsso..", "...olckccssso...", "g..ooossssooo..g",
        "b....oooooo....b", "...g........g...", "...b...gg...b..."]
LIGHT = ["................"] * 4 + [".....m....m.....", "....wwwwwwww....", "...wwwwwwwwwm...", "...wwwwwwwwwm...", "...wwwwwwwwmm...", "....wwwwwwmm....", "......m........."] + ["................"] * 5
FACE = ["................"] * 6 + ["....gk....gk....", "....kk....kk....", "....kk....kk...."] + ["................"] * 7


def vessel():
    """The sealed pot as it stands in the world, 32 pixels to the block: clay above, and the light in its cracks below."""
    rng = np.random.default_rng(5)
    px = np.zeros((32, 32, 4), np.uint8)
    for y in range(24):
        for x in range(32):
            c = CLAY + rng.normal(0, 5)
            if x < 16 and y < 16:
                c = c * (1.1 - 0.025 * y)
                if y in (4, 5):
                    c = SHADE * (1 if (x // 2 + y) % 2 else 1.25)
            if rng.random() < 0.05:
                c = SHADE + rng.normal(0, 4)
            px[y, x] = (*np.clip(c, 0, 255).astype(int), 255)
    glow, hot = rgb("FFD76A"), rgb("FFF6D8")
    cracks = ["........", "...#....", "...##...", "....#...", "..###...", "..#.##..", ".##......"[:8], "........"]
    for at, rows in ((0, cracks), (8, [r[::-1] for r in cracks[1:]] + ["........"])):
        for y, row in enumerate(rows[:6]):
            for x, ch in enumerate(row):
                if ch == "#":
                    px[24 + y, at + x] = (*(hot if (x + y) % 2 else glow).astype(int), 255)
    px[24:, 16:] = 0
    px[30:32, 0:14] = (*glow.astype(int), 255)
    return px


def save(px, path):
    path = OUT / path
    path.parent.mkdir(parents=True, exist_ok=True)
    Image.fromarray(px.astype(np.uint8), "RGBA").save(path, optimize=True)


def main():
    for i, (name, (main_, pale)) in enumerate(NATURES.items()):
        save(skin(name, rgb(main_), rgb(pale), 11 + i), f"entity/eleventh_{name}.png")
    save(bubbles(), "entity/bubbles.png")
    save(halo(), "entity/halo.png")
    save(icon(SEALED, PALETTE), "item/the_eleventh_sealed.png")
    save(vessel(), "block/the_eleventh_vessel.png")
    for name, lid in LIDS.items():
        save(icon(lid + BOWL, PALETTE), f"item/the_eleventh_{name}.png")
    save(icon(LIGHT, PALETTE), "item/the_eleventh_light.png")
    save(icon(FACE, {**PALETTE, "g": GLINT}), "item/the_eleventh_face.png")


if __name__ == "__main__":
    main()
