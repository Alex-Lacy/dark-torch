"""Paint the beetle's cube nets. Material names follow addBox in the model."""
from pathlib import Path
import math
import random
import re

from PIL import Image

root = Path(__file__).resolve().parents[1] / "src/main"
model = root / "java/darktorch/client/GreatBeetleModel.java"
folder = root / "resources/assets/darktorch/textures/entity/chokmah"
folder.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = random.Random(714)


def palette(hexes):
    return [tuple(bytes.fromhex(c)) for c in hexes.split()]


night = palette("060d18 0a1424 112036 162e48 204361 326281 508ca4 84bdc6 c9e9e5")
fire = palette("24131a 411e20 672d1e 994220 cb5e21 f68b32 ffb757 ffda88 fff0bd")


def face(tag, u, v, w, h, normal):
    top = normal == 0
    warm = tag in ("gold", "egg", "amber")
    for y in range(h):
        for x in range(w):
            edge = min(x, w-1-x, y, h-1-y)
            fleck = rng.choice([-1, 0, 0, 0, 0, 0, 1])
            tone = 3 + top - (normal == 1) - (y >= h*.7 and not top)
            if tag.startswith("shell"):
                # Sample one reflection across the four arches of each case.
                arch, panel = map(int, tag[5:7])
                across = x if tag.endswith("l") else w-1-x
                distance = (0, 9, 18)[panel] + across
                along = (0, 13, 26, 38)[arch] + y
                if arch == 1:
                    along -= panel * 2
                shine = math.exp(-((distance-7)**2 / 32 + (along-18)**2 / 146))
                if not top:
                    shine = 0
                if top and distance == 0:
                    color = (4, 9, 16)
                else:
                    base = 13 + fleck + (3 if top else 0) - panel*2
                    color = (base-5+int(17*shine), base+5+int(49*shine), base+17+int(74*shine))
                skin.putpixel((u+x, v+y), color)
                continue
            if tag in ("shield", "pauldron") and top:
                tone = 3 + (y < 3) - (y > h-3)
                fleck = 0
            elif warm:
                tone = 3 + (y == 0)*2 + (x == 1) + top
            elif tag in ("lace", "tip"):
                vein = x in (0, w-1) or (y + 2*x) % 10 == 0
                tone = 3 if vein else 6
            elif tag == "belly":
                tone = 1 + (y < h//2)
            elif tag in ("ivory", "edge", "claw", "edge2", "blade"):
                tone += 1
                if tag in ("blade", "ivory", "edge"):
                    tone = 7 if normal == 3 or (top and y < 3) else 5
                    if top and tag == "ivory":
                        tone = 8 - y//2
                    if normal == 1:
                        tone = 4
            elif edge == 0:
                tone += 2 if y == 0 else -1
            color = (fire if warm else night)[max(0, min(8, tone + fleck))]
            if tag == "star":
                color = (249, 255, 255)
                glow.putpixel((u+x, v+y), color)
            skin.putpixel((u+x, v+y), color)


seen = set()
for match in re.finditer(r"texOffs\((\d+), (\d+)\).addBox\((.*?)\) // (\w+)", model.read_text()):
    u, v = map(int, match.group(1, 2))
    if (u, v) in seen:
        continue
    seen.add((u, v))
    w, h, d = [int(float(n.strip(" F"))) for n in match[3].split(",")[3:]]
    face(match[4], u+d, v, w, d, 0)
    face(match[4], u+d+w, v, w, d, 1)
    for i, width in enumerate((d, w, d, w)):
        face(match[4], u, v+d, width, h, i+2)
        u += width

skin.save(folder / "great_beetle.png")
glow.save(folder / "great_beetle_glow.png")
