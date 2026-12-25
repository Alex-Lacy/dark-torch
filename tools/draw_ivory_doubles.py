"""The ivory gate's copies of the moon hare and the Selenite: the same bodies cut from one piece of old ivory.
The strokes that made fur and crystal are still there as carving, shallower; over them go the grain of the tusk, the yellow
that gathers where hands and damp have been, and hairline cracks. The eyes are cut as closed lids: nothing in there is looking."""
import math
import random
from pathlib import Path
from PIL import Image

T = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/entity/yesod'
RAMP = [(92, 70, 44), (134, 106, 70), (172, 146, 104), (204, 183, 142), (226, 210, 174), (240, 229, 200), (250, 244, 224)]


def at(t):
    t = max(0, min(len(RAMP) - 1.001, t))
    a, b, f = RAMP[int(t)], RAMP[int(t) + 1], t - int(t)
    return [a[k] + (b[k] - a[k]) * f for k in range(3)]


for name, eye in (('moon_hare', 'ivory_hare'), ('selenite', 'ivory_selenite')):
    im, r = Image.open(T / f'{name}.png').convert('RGBA'), random.Random(name)
    w, h = im.size
    px = im.load()
    glow = Image.open(T / f'{name}_glow.png').convert('RGBA').load()
    lum = {(x, y): sum(c * k for c, k in zip(px[x, y], (0.3, 0.59, 0.11))) for x in range(w) for y in range(h) if px[x, y][3]}
    order = sorted(lum.values())
    low, mid, high = (order[int(len(order) * q)] for q in (0.04, 0.5, 0.96))
    out = Image.new('RGBA', im.size)
    for (x, y), v in lum.items():
        # The old light and dark, half as deep: 2.6 to 5.4 of 6.
        t = (v - mid) / max(1, (high - mid) if v > mid else (mid - low))
        t = 4.3 + max(-1.6, min(1.1, t * 1.25))
        # Grain runs the length of the tusk and wanders.
        t += 0.35 * math.sin(y * 1.9 + 1.4 * math.sin(x * 0.33) + x * 0.12)
        # Damp yellow in patches.
        if math.sin(x * 0.21 + 2) * math.sin(y * 0.17 + 1) > 0.55:
            t -= 0.55
        c = at(t)
        if glow[x, y][3]:
            c = at(1.2 if (x + y) % 2 else 1.8)
        out.putpixel((x, y), (*map(round, c), px[x, y][3]))
    # Hairlines: they start anywhere, run with the grain and never cross off the piece they're in.
    for _ in range(len(lum) // 190):
        x, y = r.choice(list(lum))
        for _ in range(r.randint(3, 8)):
            if (x, y) in lum and not glow[x, y][3]:
                c = out.getpixel((x, y))
                out.putpixel((x, y), (*[round(v * 0.66) for v in c[:3]], c[3]))
            y += 1
            x += r.choice((0, 0, 0, 1, -1))
    out.save(T / f'{eye}.png')
    # Nothing shines.
    Image.new('RGBA', im.size).save(T / f'{eye}_glow.png')
