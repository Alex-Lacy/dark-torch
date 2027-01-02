"""The Carp's Tail on land: koi scales down the thighs, thinning to nothing at the shin. Writes the leggings layer."""
import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch'
KOI = [tuple(bytes.fromhex(c)) for c in '691e17 a62e18 d94b20 f68936 ffc767'.split()]
PEARL = [tuple(bytes.fromhex(c)) for c in '904633 bd7551 e8ac79 ffdda7 fff4df'.split()]
SCALE = ((1, 3, 2, 1), (3, 4, 2, 1), (2, 1, 0, 2))
ENDS = (9, 8, 10, 7, 9, 10, 8, 6, 9, 7, 10, 8, 9, 6, 8, 10)


def scale(x, y, lit):
    row, k = divmod(y, 3)
    ramp = PEARL if (x // 2 + row * 3) % 7 == 0 else KOI
    return ramp[max(0, min(4, SCALE[k][(x + row * 2) % 4] + lit))]


def draw():
    img = Image.new('RGBA', (64, 32))
    p = img.load()
    for x in range(16):
        # Its four sides: outer, front, inner, back.
        lit = (0, 0, -1, 0)[x // 4]
        for y in range(ENDS[x] + 1):
            if y > ENDS[x] - 2 and (x + y) % 2: continue
            p[x, 20 + y] = (*scale(x, y, lit - (y > ENDS[x] - 2)), 255)
    for x in range(24):
        for y in range(8, 12): p[16 + x, 20 + y] = (*scale(x, y, 0), 255)
    return img


if __name__ == '__main__':
    at = ROOT / 'textures/entity/equipment/humanoid_leggings/carps_tail.png'
    at.parent.mkdir(parents=True, exist_ok=True)
    draw().save(at, optimize=True)
    (ROOT / 'equipment/carps_tail.json').write_text(json.dumps({'layers': {'humanoid_leggings': [{'texture': 'darktorch:carps_tail'}]}}, indent=1) + '\n')
