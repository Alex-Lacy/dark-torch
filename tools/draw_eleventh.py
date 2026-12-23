#!/usr/bin/env python3
"""Draws everything the Eleventh wears: five skins, its thought bubbles, its halo and the two relic icons.
The skin layout matches EleventhModel. Needs numpy and Pillow."""
import pathlib
import numpy as np
from PIL import Image

OUT = pathlib.Path(__file__).parent.parent / "src/main/resources/assets/darktorch_companion/textures"
NATURES = {"kind": ("3FA9FF", "E4F4FF"), "fierce": ("D01838", "FFDCD8"), "stubborn": ("58E0A0", "E6FFF2"),
           "showoff": ("FFA014", "FFF1CC"), "dreamy": ("9A4DF5", "F0E2FF")}


def rgb(h):
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)


CLAY, SHADE, DARK, GOLD, INK, GLINT, TEAR = (rgb(h) for h in ("C9B79C", "8E7A63", "5A4A3C", "FFD24A", "1A1020", "FFFFFF", "BFEFFF"))
# The viewer's left eye, four rows of three; the other one is its mirror.
EYES = ["...|.o#|.##|.##", "###|#o#|###|###", "...|.#.|#.#|...", "...|###|.##|...", "...|...|###|...", "#..|###|.##|...", "..#|.##|##.|T..", "###|#o#|#.#|###"]
SHARDS = {"kind": rgb("D3C3AA"), "fierce": rgb("B99F88"), "stubborn": rgb("BDB49C"), "showoff": rgb("D8BF92"), "dreamy": rgb("BBAEB0")}


class Skin:
    def __init__(self, seed):
        self.px = np.zeros((64, 128, 4), np.uint8)
        self.rng = np.random.default_rng(seed)

    def put(self, x, y, c, a=255):
        self.px[y, x] = (*np.clip(c, 0, 255).astype(int), a)

    def faces(self, u, v, w, h, d):
        """The six faces of a box as the game unwraps it: name, left, top, width, height."""
        return [("top", u + d, v, w, d), ("bottom", u + d + w, v, w, d), ("right", u, v + d, d, h), ("front", u + d, v + d, w, h),
                ("left", u + d + w, v + d, d, h), ("back", u + 2 * d + w, v + d, w, h)]

    def light(self, box, main, pale):
        for name, x0, y0, w, h in self.faces(*box):
            for y in range(h):
                for x in range(w):
                    # Palest in the middle of each face; its own colour, a little deeper, at the edges.
                    dx, dy = abs(x - (w - 1) / 2) / max(1, w / 2), abs(y - (h - 1) / 2) / max(1, h / 2)
                    edge = max(dx, dy)
                    k = 0.62 if edge < 0.4 else 0.3 if edge < 0.65 else 0.0
                    c = main + (pale - main) * k
                    if edge > 0.8:
                        c = main * (0.9 if name != "bottom" else 0.8)
                    if name == "top":
                        c = c + (pale - c) * 0.2
                    self.put(x0 + x, y0 + y, c)

    def clay(self, box, base=CLAY, jag=None):
        for name, x0, y0, w, h in self.faces(*box):
            for y in range(h):
                for x in range(w):
                    c = base + self.rng.normal(0, 5)
                    if name in ("bottom",) or (name not in ("top",) and y == h - 1 and h > 1):
                        c = c * 0.82
                    if self.rng.random() < 0.07:
                        c = SHADE + self.rng.normal(0, 4)
                    a = 255
                    if name not in ("top", "bottom") and jag:
                        side, pattern = jag
                        broken = pattern[(x + (3 if name in ("left", "right") else 0)) % len(pattern)] == "."
                        if y == (0 if side == "top" else h - 1) and broken:
                            a = 0
                        elif (y == (0 if side == "top" else h - 1)) or (broken and y == (1 if side == "top" else h - 2)):
                            c = c * 1.12  # the fresh broken edge is paler
                    if jag and name == ("top" if jag[0] == "top" else "bottom") and jag[1][x % len(jag[1])] == ".":
                        a = 0
                    self.put(x0 + x, y0 + y, c, a)

    def crack(self, points):
        for x, y in points:
            if self.px[y, x, 3]:
                self.put(x, y, DARK)


def skin(name, main, pale, seed):
    s = Skin(seed)
    clay = SHARDS[name]
    s.light((0, 0, 8, 6, 8), main, pale)
    s.light((0, 14, 6, 1, 6), main, pale)
    s.clay((32, 0, 8, 1, 8))
    s.clay((32, 9, 10, 2, 1), jag=("top", "##.###.##."))
    s.clay((54, 9, 1, 2, 8), jag=("top", "#.###.##"))
    s.clay((64, 0, 8, 1, 8), clay)
    s.clay((72, 9, 10, 3, 1), clay, ("bottom", "##.####.#."))
    s.clay((94, 9, 1, 3, 4), clay, ("bottom", "#.##"))
    s.clay((24, 14, 6, 1, 6), clay * 1.05)
    s.clay((0, 22, 10, 2, 10), clay)
    s.clay((40, 22, 2, 4, 2), clay * 0.94)
    s.clay((48, 22, 2, 5, 6), clay * 1.04)
    s.crack([(73 + i, 10 + (i % 2)) for i in range(1, 4)] + [(74 + 1 + i, 2 + i) for i in range(4)] + [(13 + i, 24 + i // 2) for i in range(5)])
    s.clay((64, 22, 2, 2, 2), SHADE)
    for box, c in (((72, 22, 2, 2, 2), GOLD), ((80, 22, 2, 2, 2), (main + pale) / 2)):
        for face, x0, y0, w, h in s.faces(*box):
            for y in range(h):
                for x in range(w):
                    s.put(x0 + x, y0 + y, c * (1.0 if y == 0 or face == "top" else 0.86) + (40 if (x, y) == (0, 0) else 0))
    s.light((88, 22, 2, 3, 2), main, pale)
    s.light((96, 22, 2, 5, 4), main, pale)
    for i, eye in enumerate(EYES):
        rows = eye.split("|")
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == ".":
                    continue
                c = {"#": INK, "o": GLINT, "T": TEAR}[ch]
                for at in (x, 7 - x):
                    # Both glints fall on the same side, as from one light.
                    s.put(i * 16 + at, 36 + y, c)
                    s.put(i * 16 + 8 + at, 36 + y, c, 0)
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
SHELL = ["................", "......ooo.......", "....oollloo.....", "...olllccsso....", "..ollcccccsso...", "..oc.ccco.cso...", "................", "g..............g",
         "b..............b", "................", "..oc.cco.ccso...", ".g.occccccsso.g.", ".b.osccccsso..b.", "....oossssoo....", ".g....oooo....g.", ".b....g..g....b."]
LIGHT = ["................", "................", "................", "................", "................", "....m...m.......", "...wwwwwwwwm....", "...wwwwwwwwm....",
         "...wwwwwwwmm....", "...mwwwwwmmd....", "....m..m........", "................", "................", "................", "................", "................"]
FACE = ["................"] * 7 + [".....k...k......", ".....k...k......"] + ["................"] * 7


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
    save(icon(SHELL, PALETTE), "item/the_eleventh_shell.png")
    save(icon(LIGHT, PALETTE), "item/the_eleventh_light.png")
    save(icon(FACE, PALETTE), "item/the_eleventh_face.png")


if __name__ == "__main__":
    main()
