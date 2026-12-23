"""Paint the ferry's box UVs. Material names follow each addBox in the model."""
import random
import re
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main"
MODEL = ROOT / "java/darktorch/client/FerrymanModel.java"
OUT = ROOT / "resources/assets/darktorch/textures/entity/binah"
PALETTE = {
    "deck": "453f36", "rail": "565348", "hull": "282d2c", "rib": "524d40",
    "post": "514c3b", "strake": "454940", "shaft": "70654b",
    "binding": "887758", "brass": "ba9150", "metal": "453f31", "glass": "fffbd1",
    "robe": "202b2b", "mantle": "394847", "hood": "293637", "shadow": "191d1c",
    "wrap": "8e907b", "strip": "656d5f", "skin": "858b7b", "blind": "c4bfa3",
    "veil": "454f48", "coin": "f8ce68",
}
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = random.Random(91)


def paint(material, u, v, w, h, face):
    base = bytes.fromhex(PALETTE[material])
    for y in range(h):
        for x in range(w):
            value = rng.choice([-5, -2, 0, 0, 3, 6])
            if material in ("deck", "rail", "hull", "strake", "rib", "post", "shaft"):
                across, along = (x, y) if h > w else (y, x)
                grain = (across * 13 + along // 7 * 3) % 11
                value += grain - 6
                if material == "deck" and face == "top":
                    value += 22 - y * 0.8
                    if x % 6 == 0 or (y + (x // 6) * 8) % 27 == 0:
                        value -= 29
                    elif x % 6 == 1:
                        value += 12
                    if x % 6 in (2, 5) and y in (2, h - 3):
                        value = 57
                elif material == "hull":
                    value += 12 if y == 0 else -14 if y % 4 == 3 else -y
                elif x == 0 or y == 0:
                    value += 18
            elif material in ("robe", "mantle", "hood", "strip", "veil"):
                fold = (x + (y // 5 if x % 4 == 2 else 0)) % 5
                value += [-12, -5, 9, 4, 1][fold] + 8 - 19 * y / h
                if x in (0, w - 1):
                    value += 9
                if material == "mantle" and y == h - 2:
                    value += 28 if x % 3 else -11
                if material == "strip":
                    value += 22 if x == 0 else -24 if y % 4 == 0 else 0
                # Uneven tide marks and dark seams in saturated linen.
                if y + (x * 7 % 4) >= h - 2:
                    value -= 18
                if material == "veil":
                    value -= 32 if x % 3 == 1 or y == 1 else 5
                if material == "hood" and y == h - 1:
                    value += 23 if x % 3 else -12
            elif material in ("wrap", "binding", "blind"):
                value += (-39, 12, -5)[(y + x // 3) % 3]
                if (x * 7 + y * 5) % 11 < 3:
                    value -= 25
                if x == 0:
                    value -= 20
            elif material in ("brass", "metal"):
                value += 40 if y == 0 or x == 0 else -38 if y == h - 1 else -11
            elif material == "coin":
                value += 24 if x == y else -45
            elif material == "skin":
                value += 11 if x % 2 else -24
                if y == h - 1:
                    value -= 24
            elif material == "glass":
                value = -22 * abs(x - 2) - 13 * abs(y - 3)
            if face == "top":
                value += 10
            elif face == "front":
                value += 6
            rgb = tuple(max(0, min(255, round(c + value))) for c in base)
            skin.putpixel((u + x, v + y), rgb)
            if material == "glass":
                glow.putpixel((u + x, v + y), rgb)


def draw():
    pattern = r"texOffs\((\d+), (\d+)\).addBox\(([^)]+)\),? // (\w+)"
    seen = set()
    for a, b, args, material in re.findall(pattern, MODEL.read_text()):
        u, v = int(a), int(b)
        if (u, v) in seen:
            continue
        seen.add((u, v))
        w, h, d = [int(n.strip().rstrip("F")) for n in args.split(",")[3:]]
        paint(material, u + d, v, w, d, "top")
        paint(material, u + d + w, v, w, d, "bottom")
        for face, width in zip(("side", "front", "side", "back"), (d, w, d, w)):
            paint(material, u, v + d, width, h, face)
            u += width
    OUT.mkdir(parents=True, exist_ok=True)
    skin.save(OUT / "ferryman.png")
    glow.save(OUT / "ferryman_glow.png")


if __name__ == "__main__":
    draw()
