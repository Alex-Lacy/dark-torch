"""Repaint the Felt Dark from the box UVs in its two Java models."""
from pathlib import Path
import re
from PIL import Image

MAIN = Path(__file__).resolve().parents[1] / "src/main"
OUT = MAIN / "resources/assets/darktorch/textures/entity/binah"
INK = ["#060505", "#0d0b0b", "#151211", "#1e1917"]
EMBER = ["#29160e", "#58301a", "#ae5421", "#f19236", "#ffce63", "#fff7c6"]


def paint(model, name, materials):
    skin = Image.new("RGBA", (256, 256))
    glow = skin.copy()
    source = (MAIN / f"java/darktorch/client/{model}Model.java").read_text()
    # Matching cuts of cloth deliberately share a pattern.
    for u, v, args in re.findall(r"texOffs\((\d+), (\d+)\).addBox\(([^)]+)", source):
        u, v = int(u), int(v)
        w, h, d = [int(float(n.strip("F"))) for n in args.split(", ")[3:]]
        kind = materials.get((u, v), "cloth")
        faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
                 (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
        for face, (dx, dy, width, height) in enumerate(faces):
            for y in range(height):
                for x in range(width):
                    pos = u+dx+x, v+dy+y
                    # Stagger the ends of the long woven highlights.
                    k = (x + u + face + (y + v) // 7) % 9
                    level = [0, 1, 2, 2, 1, 0, 1, 1, 2][k]
                    if x == 0 or y == 0:
                        level = 3 if (x+y+u) % 7 < 4 else 2
                    if y > height * .68 and (x+v) % 3:
                        level = max(0, level-1)
                    color = INK[0 if kind == "void" else level]
                    light = False
                    if kind == "fire":
                        edge = min(x, width-1-x)
                        heat = 3 + min(2, edge + int(y >= height//2))
                        color, light = EMBER[heat], True
                    elif kind == "tip":
                        color, light = EMBER[2 + min(2, y)], True
                    elif kind == "lip":
                        heat = (3 if 1 <= x < width-1 else 2) if y == 0 or face == 0 else 1
                        color, light = EMBER[heat], True
                    elif kind == "bone" and (face == 0 or y == 0):
                        color, light = EMBER[int(x % 5 < 3)], True
                    skin.paste(color, (*pos, pos[0]+1, pos[1]+1))
                    if light:
                        glow.paste(color, (*pos, pos[0]+1, pos[1]+1))
    skin.save(OUT / f"{name}.png")
    glow.save(OUT / f"{name}_glow.png")


if __name__ == "__main__":
    paint("FeltDark", "felt_dark", {(0, 81): "void"})
    paint("FeltDarkLit", "felt_dark_lit", {
        (48, 84): "void", (22, 89): "fire", (102, 96): "fire",
        (248, 89): "tip", (248, 95): "tip", (28, 107): "lip",
        (0, 99): "bone", (0, 106): "bone",
    })
