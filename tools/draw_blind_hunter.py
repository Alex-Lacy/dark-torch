"""Repaint the Blind Hunter from the named box UVs in its model."""
import math
import random
import re
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main"
DEST = ROOT / "resources/assets/darktorch/textures/entity/yesod"
MODEL = ROOT / "java/darktorch/client/BlindHunterModel.java"
skin = Image.new("RGBA", (1024, 1024))
light = Image.new("RGBA", skin.size)
rng = random.Random(719)

# Indigo depths, oily blue reflections, silver countershading.
sea = ["111e30", "16283b", "1d3549", "26465a", "345c70", "497686",
       "68969e", "8cb5b4", "b0cebf", "d7e3cc"]
bone = ["3a3840", "736259", "ad9273", "d4ba92", "f4e0b5", "fff4d4"]
mouth = ["1d1825", "35212e", "58313c", "814653", "ac6667", "dc9980"]
pearl = ["182637", "294054", "476576", "718e95", "a3b5ae", "ced6bc"]
crest = [13, 30, 35, 40, 41, 37, 34, 30, 26, 22, 18, 14, 11, 8, 7]
sin = math.sin


def pigment(palette, level):
    return "#" + palette[max(0, min(len(palette)-1, int(level)))]


def paint(tag, face, x, y, w, h, d):
    # x runs front to back on a flank, right to left on the nose.
    side = face in ("east", "west")
    cap = face in ("top", "bottom")
    if face == "west":
        x = d-1-x
    if face == "back":
        x = w-1-x
    # Extra sail texels must not shift the seeded mottling on the rest of the eel.
    extra = tag.startswith("sail") and (side and not 10 <= x < d-10 or cap and y >= 42)
    noise = 0 if extra else rng.choice([0, 0, 0, 0, -1, 1])
    t = y / max(1, h-1)
    if tag.startswith("hide"):
        i, half, layer = map(int, tag[4:].split("x"))
        z = i*40 + half*20 + (x if side else y if cap else 0 if face == "front" else d-1) - (d-20)//2
        depth = (2*t-1)*[.49, .83, 1][layer]
        if cap:
            depth = [-.49, -.83, -1][layer] * (1 if face == "top" else -1)
        ripple = sin(z*.18+depth*5) + sin(z*.42-depth*7)
        level = 2 + int(5*max(0, depth+.13)+.36*ripple)
        if depth < -.85:
            level = 2 + (sin(.25*z+x*.55)+sin(.1*z) > .9)
        if abs(depth+.23+.045*ripple) < .055:
            level = 4 + (z % 11 < 5)
        if depth > .52 and (z + int(depth*6)) % 7 == 0:
            level -= 1
        # Cinch scars wind across the shoulders, flanks and belly.
        for start, skew in [(47, 8), (136, -10), (153, -7), (278, 11), (394, -5), (480, 4)]:
            gap = z - start - round(skew*depth + sin(depth*6+start))
            if gap in (-2, -1, 0, 1, 2):
                level = [3, 6, 8, 5, 2][gap+2] + (depth > .5)
        return pigment(sea, level+noise), False

    if tag.startswith("sail"):
        if not side:
            return None, False
        i = int(tag[4:])
        # At 25 degrees, each end covers height * tan(12.5 degrees).
        # Narrow the overlap at the root and stop at the head and tail.
        along = x - 11
        z = i*40 + along
        overhang = max(-along, along-39, 0)
        height = h+2-y
        if not -1 <= z <= 560 or overhang > 2 + height*.25:
            return None, False
        a = max(0, min(1, along/40))
        limit = crest[i]*(1-a)+crest[i+1]*a + 1.3*sin(z*.13) + .7*sin(z*.41)
        limit -= max(0, overhang-8)*.65
        for cut in [63, 68, 172, 230, 234, 324, 390, 458]:
            limit -= max(0, 8-abs(z-cut+.32*(height-20))*2)
        if height > round(limit):
            return None, False
        rib = (z+int(height*.57)) % 13
        rim = round(limit)-height
        level = 2 + (rib < 3)*2 + (rib == 3) + (rim < 3)*2 + (rim == 0)*2
        return pigment(sea, level+noise), rim == 0 and rib == 0

    if tag.startswith("web") or tag == "fluke":
        tail = tag == "fluke"
        if (tail and not side) or (not tail and (side or cap)):
            return None, False
        if tag == "webright":
            x = w-1-x
        rise = abs(y+.5-h/2)
        r = math.hypot(x, rise)
        angle = math.atan2(rise, x+.1)
        fold = angle * (13 if tail else 17)
        edge = (24 if tail else 26) - 3*sin(fold)**2 + (2 if rise > 12 else 0)
        if r > edge or rise > x*(1.6 if tail else .93)+2 or (tail and rise < x*.24):
            return None, False
        ray = abs(sin(fold))*r < 3
        return pigment(sea, 3+3*ray+(r > edge-2)+noise), ray and (r > 16 if tail else r >= edge-2)

    if tag.startswith(("filament", "ray")):
        tip = (face == "east" if tag.endswith("left") else face == "west")
        return pigment(sea, 6+noise), tip
    if tag == "spine":
        return pigment(sea, 6+noise), x % 9 < 2
    if tag in ("ivory", "lower"):
        tip = t if tag == "ivory" else 1-t
        return pigment(bone, 2+round(3*tip)+noise), False
    if tag in ("gum", "tongue", "throat") or (face == "bottom" and tag in ("bridge", "lip", "snout")):
        if tag == "throat":
            ring = max(abs(x-w/2)*.42, abs(y-3))
            return pigment(mouth, 0 if ring < 2 else 2+int(ring)%2), False
        if tag == "tongue" and face == "top":
            return pigment(mouth, 1+(abs(x-10) > 8)*3+(y % 4 == 0)), False
        return pigment(mouth, (3 if tag != "tongue" else 2)+noise), False
    if tag == "seal":
        if not side:
            return "#203547", False
        # A continuous, unbroken depression shaded beneath the brow.
        radius = math.hypot((x-6.5)/7, (y-4)/4.5)
        return pigment(sea, 3*radius**2 + .12*(y-4)), False
    if tag in ("brow", "fold", "ridge", "keel", "mandible"):
        return pigment(pearl, 3+(y == 0)+(x % 6 < 2)-int(t*2)+noise), False
    if tag == "lip" and t > .56:
        return pigment(mouth, 3+noise), False
    if tag == "snout" and face == "front" and min(x,w-1-x) in (3, 4) and y in (1, 2):
        return "#101a28", False
    level = {"chin": 6, "tip": 5, "cheek": 3, "crest": 3, "lip": 4}.get(tag, 2)
    if tag == "cheek" and side:
        level += [0, 2, 1, -2, -1][(x+y//3) % 5]
    elif cap:
        level += 1
    else:
        level += (y == 0) + (sin(x*.6+y*.4) > .65)
    return pigment(sea, level+noise), False


def draw_box(u, v, tag, w, h, d):
    for face, left, top, width, height in [
        ("top", d, 0, w, d), ("bottom", d+w, 0, w, d),
        ("west", 0, d, d, h), ("front", d, d, w, h),
        ("east", d+w, d, d, h), ("back", 2*d+w, d, w, h)
    ]:
        for y in range(height):
            for x in range(width):
                color, glow = paint(tag, face, x, y, w, h, d)
                if color:
                    pos = (u+left+x, v+top+y)
                    skin.putpixel(pos, (*bytes.fromhex(color[1:]), 255))
                    if glow:
                        tail = tag in ("fluke", "spine")
                        light.putpixel(pos, (114, 202, 203, 255) if tail else (29, 51, 54, 255))


pattern = r"texOffs\((\d+), (\d+)\) /\* (\w+) \*/\.addBox\(([^)]+)\)"
boxes = re.findall(pattern, MODEL.read_text())
assert len(boxes) == 145
for u, v, tag, values in boxes:
    if tag in ("filament", "ray"):
        tag += "right" if values.startswith("-") else "left"
    draw_box(int(u), int(v), tag, *(int(float(n)) for n in values.replace("F", "").split(",")[3:]))
skin.save(DEST / "blind_hunter.png")
light.save(DEST / "blind_hunter_glow.png")
