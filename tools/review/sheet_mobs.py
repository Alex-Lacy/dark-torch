"""Mobs beside their vanilla base. Run: python3 tools/review/sheet_mobs.py <out dir>"""
import sys
from common import *
from ents import *

BLACK = (0x1D, 0x1D, 0x21)   # DyeColor.BLACK's texture colour
WHITE = (0xF9, 0xFF, 0xFE)
E = "entity/"


def view(build, bg, size=(210, 190), az=150, c=(0, 0.75, 0), ppb=92, light=1.0):
    sc = Scene(); build(sc)
    im = shot(sc, c, ppb, size, az=az, pitch=14, bg=bg)
    if light < 1:
        a = np.asarray(im).astype(float)
        mask = (np.abs(a - np.array(bg)).sum(2) > 0)[:, :, None]
        im = Image.fromarray(np.where(mask, a * light, a).astype(np.uint8))
    return im


def main(out):
    wool = texture(E + "sheep/sheep_wool")
    rows = []
    for label, bg, light in (("day", (150, 170, 190), 1.0), ("in their own darkness (light 0)", (10, 10, 14), 0.28)):
        cells = []
        for name, tex in (("creeper", E + "creeper/creeper"), ("dark creeper", "darktorch:" + E + "dark/creeper/creeper"), ("abyssal creeper", "darktorch:" + E + "abyssal/creeper/creeper")):
            t = texture(tex)
            cells.append((name, view(lambda sc: creeper(sc, t), bg, c=(0, 0.85, 0), ppb=100, light=light)))
        for name, tex, tint in (("black sheep (vanilla)", E + "sheep/sheep", BLACK), ("dark sheep", "darktorch:" + E + "dark/sheep/sheep", BLACK), ("abyssal sheep", "darktorch:" + E + "abyssal/sheep/sheep", BLACK)):
            t = texture(tex)
            cells.append((name, view(lambda sc: sheep(sc, t, wool, tint), bg, c=(0, 0.7, 0), ppb=105, light=light)))
        for name, tex in (("sheep, shorn (vanilla)", E + "sheep/sheep"), ("dark sheep, shorn", "darktorch:" + E + "dark/sheep/sheep"), ("abyssal sheep, shorn", "darktorch:" + E + "abyssal/sheep/sheep")):
            t = texture(tex)
            cells.append((name, view(lambda sc: sheep(sc, t), bg, c=(0, 0.7, 0), ppb=105, light=light)))
        rows.append((label, cells))
    for i, (label, cells) in enumerate(rows):
        print(grid_sheet(cells, 3, (220, 194), "Mobs, " + label, os.path.join(out, "04-mobs-%s.png" % ("day" if i == 0 else "dark")), 26))


if __name__ == "__main__":
    main(sys.argv[1])
