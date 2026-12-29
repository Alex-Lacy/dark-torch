"""Repaint the Felt Dark from the box UVs in its two Java models."""
from pathlib import Path
import re
from PIL import Image

MAIN = Path(__file__).resolve().parents[1] / "src/main"
OUT = MAIN / "resources/assets/darktorch/textures/entity/binah"
INK = ["#060505", "#0d0b0b", "#151211", "#1e1917"]
FLAME = ["#5ca0d6", "#bee2f6", "#ffffff"]


def paint(model, name, materials):
    skin = Image.new("RGBA", (256, 256))
    glow = skin.copy()
    source = (MAIN / f"java/darktorch/client/{model}Model.java").read_text()
    # Matching cuts of cloth deliberately share a pattern.
    for u, v, args in re.findall(r"texOffs\((\d+), (\d+)\).addBox\(([^)]+)", source):
        u, v = int(u), int(v)
        w, h, d = [int(float(n.strip("F"))) for n in args.split(", ")[3:]]
        kind = materials.get((u, v), "cloth")
        # Break the long outer selvedges into staggered runs of frayed cloth.
        frayed = v >= 140 or (model == "FeltDark" and (u, v) in {(26, 0), (146, 0)})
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
                    if frayed and face >= 2:
                        seam = (y + u + face) // 4 % 3
                        if x == 0 and seam:
                            level = 0
                        if x == seam and y % 5:
                            level = 2
                        if height - y <= 1 + (x + u) % 3:
                            level = 0
                    color = INK[0 if kind == "void" else level]
                    light = False
                    if kind == "fire":
                        heat = 2 if y == 1 and face >= 2 else int(y > 0 or face == 0)
                        color, light = FLAME[heat], True
                    elif kind == "lip":
                        heat = int((y == 0 or face == 0) and 1 <= x < width-1)
                        color, light = FLAME[heat], True
                    elif kind == "bone" and face == 0:
                        color, light = FLAME[0], True
                    skin.paste(color, (*pos, pos[0]+1, pos[1]+1))
                    if light:
                        glow.paste(color, (*pos, pos[0]+1, pos[1]+1))
    skin.save(OUT / f"{name}.png")
    glow.save(OUT / f"{name}_glow.png")


if __name__ == "__main__":
    paint("FeltDark", "felt_dark", {(0, 81): "void"})
    paint("FeltDarkLit", "felt_dark_lit", {
        (48, 84): "void", (22, 89): "fire", (102, 96): "fire",
        (28, 107): "lip",
        (0, 99): "bone", (0, 106): "bone",
    })
