"""Paint the beetle's cube nets. Material names follow addBox in the model."""
from pathlib import Path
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
    shell = tag in ("star", "blue", "crest", "rim", "shield", "pauldron")
    for y in range(h):
        for x in range(w):
            edge = min(x, w-1-x, y, h-1-y)
            fleck = rng.choice([-1, 0, 0, 0, 0, 0, 1])
            tone = 3 + top - (normal == 1) - (y >= h*.7 and not top)
            if shell and top:
                # Interrupted ribbons of reflected sky, broken by the fluting.
                ridge = (x % 4 == 1)
                tone = 3 + ridge + (tag != "rim")
                if abs(y - h*.32 - x*.28) < 1.4:
                    tone += 2
                if y > h*.75:
                    tone -= 1
                if x == 0 or x == w-1:
                    tone -= 2
            elif warm:
                tone = 3 + (y == 0)*2 + (x == 1) + top
            elif tag in ("lace", "tip"):
                vein = x in (0, w-1) or (y + 2*x) % 10 == 0
                tone = 3 if vein else 6
            elif tag == "belly":
                tone = 1 + (y % 4 == 1) + (x % 6 == 2)
            elif tag in ("ivory", "edge", "claw", "edge2", "blade"):
                tone += 2 if y == 0 else 1
            elif edge == 0:
                tone += 2 if y == 0 else -1
            color = (fire if warm else night)[max(0, min(8, tone + fleck))]
            if tag == "star" and top:
                radius = abs(x-4) + abs(y-8)
                if radius <= 3:
                    color = night[1]
                if radius <= 1:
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
