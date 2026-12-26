"""Paint the calf's two gold finishes using the UV nets in the model."""
from pathlib import Path
from random import Random
import re

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
MODEL = ROOT / 'src/main/java/darktorch/client/MoltenCalfModel.java'
OUT = ROOT / 'src/main/resources/assets/darktorch/textures/entity/hod'
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new('RGBA', (512, 512))
heat = Image.new('RGBA', skin.size)
cold = '241713 372417 4c301b 644323 80592c 987039 b58c49 d5ad61 f4d686 fff1b7'.split()
hot = '932f0c b3460e ce5a10 e97913 f9971b ffaf2a ffc948 ffe276 fff6b3 fffff1'.split()
rng = Random(324)


def paint(u, v, w, h, side, name, index):
    # Broad broken reflections, with a narrow lip along the chilled edges.
    detail = name.startswith(('rings', 'runner', 'flash', 'bangle', 'leftBud', 'rightBud'))
    mottling = {}
    flow = rng.randrange(3, 9)
    for y in range(h):
        for x in range(w):
            edge = min(x, w-1-x, y, h-1-y)
            band = ((y + x//5) * 12 // h) % 12
            tone = (4, 5, 6, 5, 4, 3, 3, 4, 4, 3, 2, 2)[band]
            if side == 0:
                tone = 6
            if side == 1 or name.startswith('hoof'):
                tone -= 2
            tone += mottling.setdefault((x//3, y//2), rng.choice([-1, 0, 0, 0, 1]))
            tone += rng.choice([-1, 0, 0, 0, 0, 0, 1])
            seam = h > 14 and w > 11 and y == flow + x//4 + (x//3)%2
            if edge == 0:
                tone = (7 if y == 0 or x == 0 else 3) + rng.randint(-1, 1)
            if detail or seam:
                tone += 2
            if name == 'poll' and index == 3 and side == 3:
                if (x in (3, 4, 5, 18, 19, 20) and y in (3, 4, 5)):
                    tone = -1
            if name == 'imprint' and index == 0 and side == 4:
                if y == 3 and x in (1, 2, 4, 5) or y == 7 and x in (2, 3, 4):
                    tone = 1
            if name == 'leftEar' or name == 'rightEar':
                if side == 3 and edge >= 2:
                    tone -= 3
            fire = min(6, tone)
            if edge == 0 and (tone >= 6 or (x//4 + y//3 + flow) % 4 == 0):
                fire = 8
            if seam or detail and edge == 0:
                fire = 9
            skin.putpixel((u+x, v+y), tuple(bytes.fromhex(cold[max(0, min(9, tone))])))
            heat.putpixel((u+x, v+y), tuple(bytes.fromhex(hot[max(0, min(9, fire))])))


for line in MODEL.read_text().splitlines():
    if 'addOrReplaceChild' in line:
        part = line.split('"')[1]
        number = 0
    if '.texOffs' in line:
        a, b, _, _, _, width, height, depth = map(
            lambda t: int(float(t)), re.findall(r'-?\d+(?:\.\d+)?', line))
        for face, rect in enumerate([
                (a+depth, b, width, depth), (a+depth+width, b, width, depth),
                (a, b+depth, depth, height), (a+depth, b+depth, width, height),
                (a+depth+width, b+depth, depth, height),
                (a+2*depth+width, b+depth, width, height)]):
            paint(*rect, face, part, number)
        number += 1

skin.save(OUT / 'molten_calf.png')
heat.save(OUT / 'molten_calf_glow.png')
