"""Paint the furnace_ghast skin and its emissive layer from the model's box nets."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
# u, v, width, height, depth, finish. Paired parts share their net.
BOXES = [
    (0, 0, 16, 9, 14, "hide"),
    (0, 23, 12, 2, 10, "red"),
    (60, 0, 14, 2, 12, "iron"),
    (0, 35, 10, 2, 8, "coal"),
    (36, 35, 8, 4, 6, "fire"),
    (44, 23, 12, 2, 10, "iron"),
    (82, 35, 8, 1, 6, "pool"),
    (0, 45, 10, 4, 2, "throat"),
    (98, 45, 12, 1, 2, "iron"),
    (50, 45, 2, 3, 2, "iron"),
    (24, 45, 4, 2, 4, "gold"),
    (0, 51, 2, 1, 2, "fire"),
    (88, 23, 3, 7, 4, "iron"),
    (110, 35, 4, 2, 5, "gold"),
    (58, 45, 2, 2, 3, "coal"),
    (64, 35, 2, 6, 2, "iron"),
    (90, 45, 2, 2, 2, "coal"),
    (68, 45, 2, 3, 2, "red"),
    (16, 51, 1, 1, 1, "fire"),
    (72, 35, 2, 5, 3, "red"),
    (76, 45, 3, 1, 4, "gold"),
    (40, 45, 2, 3, 3, "iron"),
    (8, 51, 2, 1, 2, "coal"),
]
IRON = ["130f16", "241b20", "382629", "533637", "805049"]
RED = ["340f18", "56141b", "801d20", "ad2c22", "db4b29"]
HEAT = ["ac2416", "ea3912", "ff741d", "ffb536", "fff29a"]
rng = Random(451)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)


def pixel(kind, face, x, y, w, h):
    side = min(x, w - 1 - x)
    rim = min(side, y, h - 1 - y)
    grain = rng.choice([-1, 0, 0, 0, 1])
    value = 2 + grain + (y == 0) - (y == h - 1)
    palette = IRON
    if kind in ("red", "hide"):
        palette = RED
        if kind == "hide":
            # Soot-black ribs with a thin line of hot rivets.
            if side in (0, 1) or y == h - 1:
                palette = IRON
                if side == 1 and y in (1, 6):
                    return HEAT[2], True
            elif face == "front" and y < 4:
                if y == 2 and 3 <= side <= 5:
                    return HEAT[4], True
                if y == 3 and side == 3:
                    return HEAT[1], True
                return IRON[1 if y else 3], False
            elif side in (3, 4) and y > 4:
                value -= 1
    elif kind == "mask":
        if face == "front":
            if y == 3 and side in (1, 2):
                return HEAT[4], True
            if y in (2, 3, 4) and side != 0:
                return IRON[0], False
            if side == 3 and y > 4:
                return HEAT[1], True
        if y < 2 or side == 0:
            palette = RED
    elif kind == "edge":
        if face in ("front", "back") and side:
            return (RED[2] if side == 1 else IRON[1]), False
        return HEAT[3 + (grain > 0)], True
    elif kind == "throat":
        if face == "front":
            if side == 0:
                return IRON[0], False
            return HEAT[min(4, 2 * rim + side - 1)], True
        return RED[2], False
    elif kind in ("fire", "coal", "gold", "gem", "pool"):
        if kind == "gold" and side == 0 and w > 2:
            return RED[3], False
        if kind == "pool":
            value = 1 + rim
        elif kind == "fire":
            value = 3 + grain
        elif kind == "gem":
            value = 4 if rim else 1
        elif kind == "coal":
            value = 1 + grain
        return HEAT[max(0, min(4, value))], True
    return palette[max(0, min(4, value))], False


for u, v, width, height, depth, finish in BOXES:
    for face, ax, ay, fw, fh in [
        ("top", depth, 0, width, depth),
        ("bottom", depth + width, 0, width, depth),
        ("right", 0, depth, depth, height),
        ("front", depth, depth, width, height),
        ("left", depth + width, depth, depth, height),
        ("back", 2 * depth + width, depth, width, height),
    ]:
        for j in range(fh):
            for i in range(fw):
                color, lit = pixel(finish, face, i, j, fw, fh)
                point = (u + ax + i, v + ay + j)
                rgba = tuple(bytes.fromhex(color)) + (255,)
                skin.putpixel(point, rgba)
                if lit:
                    glow.putpixel(point, rgba)

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "furnace_ghast.png")
glow.save(OUT / "furnace_ghast_glow.png")
