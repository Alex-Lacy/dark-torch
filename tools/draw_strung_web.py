"""The webs strung between Netzach's islands: a few threads to a block, hardly there from far off, and the same threads as they burn."""
import math
from pathlib import Path
from random import Random
from PIL import Image

OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/block/abyss'
N = 32
# Where threads cross into the next block. The same on every side and from both ends, give or take a pixel, so any tile fits any other, turned any way.
STAY, FINE = (6, 25), (15,)
SILK, PALE, DEW = (196, 203, 198), (224, 230, 224), (246, 250, 246)
EMBER = ((255, 246, 205), (255, 205, 106), (247, 138, 42), (196, 66, 22), (92, 36, 26))


def crossings(at):
    return [(p, 0) for p in at] + [(N - 1, p) for p in at] + [(p, N - 1) for p in at] + [(0, p) for p in at]


def line(a, b, sag=(0, 0)):
    """The pixels from one point to another, one thick, hanging a little to one side."""
    n = max(abs(b[0] - a[0]), abs(b[1] - a[1]), 1) * 3
    seen = []
    for i in range(n + 1):
        t = i / n
        belly = 4 * t * (1 - t)
        q = (round(a[0] + (b[0] - a[0]) * t + sag[0] * belly), round(a[1] + (b[1] - a[1]) * t + sag[1] * belly))
        if (not seen or q != seen[-1]) and 0 <= q[0] < N and 0 <= q[1] < N:
            seen.append(q)
    # No stairs two pixels thick: that reads as rope.
    slim = seen[:1]
    for k in range(1, len(seen) - 1):
        x, y = slim[-1]
        after = seen[k + 1]
        if abs(after[0] - x) <= 1 and abs(after[1] - y) <= 1:
            continue
        slim.append(seen[k])
    return slim + seen[-1:]


def web(seed):
    """Threads as (pixels, whether it holds the rest up). Every knot is somewhere threads meet."""
    r = Random(seed)
    knots = []
    while len(knots) < 5:
        q = (r.randint(6, 25), r.randint(6, 25))
        if all(math.dist(q, k) > 8 for k in knots):
            knots.append(q)
    near = lambda q, but=(): min((k for k in knots if k not in but), key=lambda k: math.dist(q, k))
    sag = lambda: (r.uniform(-1.6, 1.6), r.uniform(-1.6, 1.6))
    # What holds is pulled tight. Only the fine threads hang.
    threads = [(line(c, near(c)), True) for c in crossings(STAY)]
    threads += [(line(c, near(c), sag()), False) for c in crossings(FINE)]
    joined = {knots[0]}
    while len(joined) < len(knots):
        a, b = min(((a, b) for a in joined for b in knots if b not in joined), key=lambda p: math.dist(*p))
        threads.append((line(a, b), True))
        joined.add(b)
    # Fine threads laid across from one stay to the next, as a sheet web has.
    stays = [t for t, holds in threads if holds and len(t) > 7]
    for _ in range(6):
        a, b = r.sample(stays, 2)
        a, b = r.choice(a[2:-2]), r.choice(b[2:-2])
        if 4 < math.dist(a, b) < 15:
            threads.append((line(a, b, sag()), False))
    return knots, threads, r


def wheel(seed):
    """One with a middle to it: threads out to every crossing, and rings laid across them."""
    r = Random(seed)
    hub = (14, 17)
    ends = sorted(crossings(STAY) + crossings(FINE), key=lambda c: math.atan2(c[1] - hub[1], c[0] - hub[0]))
    threads = [(line(hub, c), c[0] not in FINE and c[1] not in FINE) for c in ends]
    for ring in (0.24, 0.42, 0.6, 0.79):
        at = [(round(hub[0] + (x - hub[0]) * ring * r.uniform(0.93, 1.05)), round(hub[1] + (y - hub[1]) * ring * r.uniform(0.93, 1.05))) for x, y in ends]
        for a, b in zip(at, at[1:] + at[:1]):
            # Between two threads each ring gives a little, towards the middle. Here and there one has gone.
            if r.random() < 0.88:
                sag = [(hub[k] - (a[k] + b[k]) / 2) * 0.12 for k in (0, 1)]
                threads.append((line(a, b, sag), False))
    return [hub], threads, r


def draw(name, seed, kind):
    knots, threads, r = kind(seed)
    silk, fire = Image.new('RGBA', (N, N)), Image.new('RGBA', (N, N))
    for pixels, holds in sorted(threads, key=lambda t: t[1]):
        beat = r.randint(0, 6)
        for i, q in enumerate(pixels):
            thin = (i + beat) % 7 == 3
            if holds:
                silk.putpixel(q, (*(PALE if (i + beat) % 5 else DEW), 92 if thin else 132))
            else:
                silk.putpixel(q, (*SILK, 54 if thin else 80))
        # Burning, it parts in the middle and draws back to both ends, hottest where it parted, with a bead there.
        middle, wide = r.uniform(0.35, 0.65) * len(pixels), r.uniform(0.12, 0.22) * len(pixels)
        for i, (x, y) in enumerate(pixels):
            off = abs(i - middle) - wide
            if len(pixels) > 6 and off < 0:
                continue
            heat = min(3, int(off / 2.5)) + (0 if holds else 1)
            fire.putpixel((x, y), (*EMBER[heat], (255, 235, 200, 160, 105)[heat]))
            if holds and len(pixels) > 6 and off < 1:
                fire.putpixel((min(N - 1, x + 1), y), (*EMBER[1], 220))
    # Dew, on a few knots only: the one thing that gives it away from above.
    for x, y in r.sample(knots, min(2, len(knots))):
        silk.putpixel((x, y), (*DEW, 225))
    for x, y in knots:
        fire.putpixel((x, y), (*EMBER[2], 235))
    silk.save(OUT / f'strung_web{name}.png')
    fire.save(OUT / f'strung_web_burning{name}.png')


for name, seed, kind in (('', 7, web), ('_1', 12, wheel), ('_2', 23, web)):
    draw(name, seed, kind)
