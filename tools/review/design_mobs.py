"""Design sheet for the mobs: own wool layers and emissive eyes. Run: python3 tools/review/design_mobs.py <out png>"""
import sys, random
from common import *
from ents import *

E = "entity/"
VOID, DEEP, PURPLE, VIOLET, GLOW, STAR = (6, 2, 12), (20, 8, 38), (52, 20, 92), (110, 52, 186), (176, 120, 255), (230, 214, 255)


def ramp(stops, t):
    t = max(0.0, min(1.0, t)) * (len(stops) - 1); i = min(int(t), len(stops) - 2); f = t - i
    return [a + (b - a) * f for a, b in zip(stops[i], stops[i + 1])]


def wool_layer(abyssal):
    """Vanilla's wool layer in dark wool's violet with flecks, or abyssal wool's starry void."""
    t = texture(E + "sheep/sheep_wool").copy(); rnd = random.Random(7 if abyssal else 3)
    lum = (t[:, :, :3] @ np.array([0.299, 0.587, 0.114])) / 255
    for y in range(t.shape[0]):
        for x in range(t.shape[1]):
            if t[y, x, 3] < 25: continue
            l = (lum[y, x] - 0.6) / 0.4
            t[y, x, :3] = ramp([(3, 1, 6), VOID, (12, 5, 22), DEEP], l) if abyssal else ramp([DEEP, (34, 14, 62), PURPLE, (78, 34, 132)], l)
            r = rnd.random()
            if abyssal and r < 0.035: t[y, x, :3] = GLOW if r < 0.02 else STAR
            if not abyssal and r < 0.05: t[y, x, :3] = VIOLET
    return t


def eyes(skin, colour, creeper=False):
    """Returns (skin with the eyes painted, mask of emissive texels)."""
    t = skin.copy(); mask = np.zeros(t.shape[:2], bool)
    if creeper:      # the face on the head front (u 8..16, v 8..16): its dark pixels
        for y in range(8, 16):
            for x in range(8, 16):
                if skin[y, x, :3].sum() > 0 and tuple(skin[y, x, :3].astype(int)) in ((96, 44, 160), (176, 120, 255)):
                    t[y, x, :3] = colour; mask[y, x] = True
    else:            # sheep eyes: the darkest two pixels each side of the face (head front is u 8..14, v 8..14)
        for x, y in ((8, 10), (13, 10)):
            t[y, x, :3] = colour; mask[y, x] = True
    return t, mask


def view(build, bg, light, size=(210, 190), c=(0, 0.75, 0), ppb=100):
    sc = Scene(); build(sc)
    im = shot(sc, c, ppb, size, az=150, pitch=14, bg=bg)
    if light < 1:
        a = np.asarray(im).astype(float)
        fg = np.abs(a - np.array(bg)).sum(2) > 0
        glow = (a[:, :, 2] > 150) & (a[:, :, 2] > a[:, :, 1] * 1.5)      # the emissive violet stays at full brightness
        a = np.where((fg & ~glow)[:, :, None], a * light, a)
        im = Image.fromarray(a.astype(np.uint8))
    return im


def main(out):
    cells = []
    plain = texture(E + "sheep/sheep_wool"); BLACK = (0x1D, 0x1D, 0x21)
    for label, bg, light in (("day", (150, 170, 190), 1.0), ("light 0", (10, 10, 14), 0.28)):
        ds, as_ = texture("darktorch:" + E + "dark/sheep/sheep"), texture("darktorch:" + E + "abyssal/sheep/sheep")
        dc, ac = texture("darktorch:" + E + "dark/creeper/creeper"), texture("darktorch:" + E + "abyssal/creeper/creeper")
        cells.append(("dark sheep now, " + label, view(lambda sc: sheep(sc, ds, plain, BLACK), bg, light, c=(0, 0.7, 0))))
        cells.append(("dark sheep proposed", view(lambda sc: sheep(sc, eyes(ds, VIOLET)[0], wool_layer(False)), bg, light, c=(0, 0.7, 0))))
        cells.append(("abyssal sheep now", view(lambda sc: sheep(sc, as_, plain, BLACK), bg, light, c=(0, 0.7, 0))))
        cells.append(("abyssal sheep proposed", view(lambda sc: sheep(sc, eyes(as_, GLOW)[0], wool_layer(True)), bg, light, c=(0, 0.7, 0))))
        cells.append(("dark creeper now, " + label, view(lambda sc: creeper(sc, dc), bg, light, c=(0, 0.85, 0))))
        cells.append(("dark creeper proposed", view(lambda sc: creeper(sc, eyes(dc, (150, 84, 230), True)[0]), bg, light, c=(0, 0.85, 0))))
        cells.append(("abyssal creeper now", view(lambda sc: creeper(sc, ac), bg, light, c=(0, 0.85, 0))))
        cells.append(("abyssal creeper proposed", view(lambda sc: creeper(sc, eyes(ac, (196, 140, 255), True)[0]), bg, light, c=(0, 0.85, 0))))
    print(grid_sheet(cells, 4, (220, 194), "Design: mobs with their own wool and glowing eyes", out, 26,
                     sub="Wool: dark wool's violet with flecks, abyssal wool's starry void. Eyes and creeper faces glow at full brightness in any light"))


if __name__ == "__main__":
    main(sys.argv[1])
