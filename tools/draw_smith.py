"""Paint the Smith's box nets from their material tags in SmithModel."""
from pathlib import Path
import random
import re

from PIL import Image

root = Path(__file__).resolve().parents[1] / "src/main"
out = root / "resources/assets/darktorch/textures/entity/gevurah"
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (512, 512))
glow = Image.new("RGBA", skin.size)
rng = random.Random(422)

colors = {
    "iron": "24252a 343439 49494b 626262 95918a",
    "rim": "302b2b 494240 665e58 867d70 b7ad97",
    "brass": "542920 854426 b86932 e59949 ffc872",
    "hide": "401e1c 692c21 933f29 b55730 d57943",
    "char": "21191b 342322 492c27 663932 9c5240",
    "belt": "291919 452321 653328 844731 b16e48",
    "bib": "30191a 52231c 803523 a14a2b ce7641",
    "fire": "a3250d e4440d ff7919 ffb62d fff3a2",
}
palette = {k: [bytes.fromhex(c) for c in v.split()] for k, v in colors.items()}


def face(u, v, w, h, material):
    blocks = {}
    for y in range(h):
        for x in range(w):
            border = min(x, y, w-1-x, h-1-y)
            noise = blocks.setdefault((x//3, y//3), rng.choice([-1, 0, 0, 0, 1]))
            shade = 2 + noise + rng.choice([-1, 0, 0, 0, 0, 1])
            tone = material
            if material in ("iron", "rim", "brass", "belt", "haft", "mask"):
                if material == "haft":
                    tone = "belt"
                    shade = 1 + ((x+y//2) % 4 > 0) + (x % 5 == 0)
                elif material == "mask":
                    tone = "iron"
                    if 1 < y < h-1 and x % 3 == 1:
                        tone, shade = "char", 0
                elif border == 0:
                    shade = 3 + noise if y == 0 or x == 0 else 1
                elif min(x, w-1-x) == min(y, h-1-y) == 1:
                    tone, shade = "brass", 4
            elif material in ("skirt", "bib"):
                tone = "bib"
                shade -= (x//3 % 3 == 1) + (y+rng.randrange(5) > h-4)
                if min(x, w-1-x) == 1 and y % 3:
                    tone, shade = "brass", 2
                if w >= 16 and abs(abs(x-w//2)+abs(y-7)-5) == 0:
                    tone, shade = "brass", 3
            elif material in ("edge", "weld"):
                tone = "iron"
                dist = min(y, h-1-y)
                shade += (dist == 2) - (dist >= 4)
                if dist == 0 or (dist == 1 and noise == 1):
                    tone, shade = "fire", 3-dist + noise
                if material == "weld" and (x+y//3) % w == 2:
                    tone, shade = "fire", 2 + noise
            elif material in ("vent", "coal", "eyes", "bar"):
                tone = "fire"
                if material == "eyes":
                    shade = 4 if y in (1, 2) else 2
                elif material == "vent" and border == 0:
                    tone, shade = "iron", 0
                elif material == "bar":
                    shade += 1
            else:
                shade += (y < 2) - (y > h-4)
                if (x+y//2) % 11 == 2 and noise < 0:
                    shade = 0
            pixel = (*palette[tone][max(0, min(4, shade))], 255)
            skin.putpixel((u+x, v+y), pixel)
            if tone == "fire":
                glow.putpixel((u+x, v+y), pixel)


model = (root / "java/darktorch/client/SmithModel.java").read_text()
for u, v, dims, mat in re.findall(r"texOffs\((\d+), (\d+)\).addBox\((.*?)\) /\* (\w+) \*/", model):
    u, v = int(u), int(v)
    w, h, d = [int(n.strip("F")) for n in dims.split(", ")[3:]]
    for offset in (d, d+w):
        face(u+offset, v, w, d, mat)
    for width in (d, w, d, w):
        face(u, v+d, width, h, mat)
        u += width

skin.save(out / "smith.png")
glow.save(out / "smith_glow.png")
