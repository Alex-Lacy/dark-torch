"""
Draws Herald's Brass, plain and chased: what Keter's trumpet is made of. It is bright, so that the trumpet is seen for what it is from the air.
Run from the repository: python3 tools/draw_herald_brass.py
Also writes its block states, models, loot and names, from Bellmetal's.
"""
import json, math, random
import draw_abyss_blocks as d
from draw_bellmetal import RES

BRASS = d.ramp('6b4a1c', '8f6828', 'b08738', 'cda54a', 'e2c26a', 'f6e3a0')
SHEET = d.ramp('bd9543', 'cda54a', 'd9b65b')
GREEN = d.ramp('7f8a58', '93a070')


def plain(seed=171):
    # Beaten sheet: each blow of the hammer a shallow round, lit from above, and hardly any green.
    im = d.runs(SHEET, seed, (0, 1, 0), (16,), thick=16)
    rng = random.Random(seed)
    for k in range(9):
        cx, cy = (k % 3) * 5.33 + rng.uniform(-1, 1) + 2, (k // 3) * 5.33 + rng.uniform(-1, 1) + 2
        for y in range(16):
            for x in range(16):
                dx, dy = (x - cx + 8) % 16 - 8, (y - cy + 8) % 16 - 8
                if 1.6 < math.hypot(dx, dy) < 2.7: d.put(im, x, y, SHEET[2 if dy > 0.8 else 0 if dy < -0.8 else 1])
    for x, y in d.scatter(seed + 1, 3, 5):
        for dx, t in ((0, 5), (1, 4)): d.put(im, x + dx, y, BRASS[t])
    for x, y in d.scatter(seed + 3, 1, 6):
        for dx, dy, t in ((0, 0, 1), (1, 0, 0), (0, 1, 0)): d.put(im, x + dx, y + dy, GREEN[t])
    return im


def chased():
    im = plain(175)
    for y, t in ((1, 5), (2, 4), (3, 0), (12, 0), (13, 5), (14, 3)):
        for x in range(16): d.put(im, x, y, BRASS[t if (x * 5 + y) % 7 else max(0, t - 1)])
    # Feathers, laid one over the next.
    for x0 in range(0, 16, 4):
        for x, y, t in ((1, 4, 5), (0, 5, 5), (1, 5, 4), (2, 5, 5), (0, 6, 4), (1, 6, 1), (2, 6, 4), (0, 7, 4), (1, 7, 1), (2, 7, 4), (0, 8, 3), (1, 8, 1), (2, 8, 3), (0, 9, 3), (1, 9, 1), (2, 9, 3), (1, 10, 2), (0, 10, 1), (2, 10, 1), (3, 4, 1), (3, 5, 1), (3, 6, 0), (3, 7, 0), (3, 8, 0), (3, 9, 0), (3, 10, 1), (1, 11, 1)):
            d.put(im, x0 + x, y, BRASS[t])
    return im


if __name__ == '__main__':
    plain().save(d.OUT / 'heralds_brass.png')
    chased().save(d.OUT / 'chased_heralds_brass.png')
    for old, new in (('bellmetal', 'heralds_brass'), ('banded_bellmetal', 'chased_heralds_brass')):
        for f in RES.rglob(f'{old}.json'): (f.parent / f'{new}.json').write_text(f.read_text().replace(old, new))
    p = RES / 'data/darktorch/tags/block/abyss/mineable_pickaxe.json'
    p.write_text(json.dumps({'values': sorted(set(json.loads(p.read_text())['values']) | {'darktorch:heralds_brass', 'darktorch:chased_heralds_brass'})}, indent=1) + '\n')
    lang = RES / 'assets/darktorch_abyss/lang/en_us.json'
    text = lang.read_text()
    new = {'heralds_brass': "Herald's Brass", 'chased_heralds_brass': "Chased Herald's Brass"}
    text = text.replace('{\n', '{\n' + ''.join(f' "block.darktorch.{k}": "{v}",\n' for k, v in new.items() if f'"block.darktorch.{k}"' not in text), 1)
    json.loads(text)
    lang.write_text(text)
