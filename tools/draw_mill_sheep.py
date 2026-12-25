"""Paint the mill_sheep atlas in Minecraft box UV order."""
from pathlib import Path
from random import Random

from PIL import Image

out = Path("src/main/resources/assets/darktorch/textures/entity/yesod")
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(79)
colors = {
    "curl": "e3e5db", "face": "635354", "ear": "806263", "lip": "987373",
    "hoof": "403841", "sock": "a29180", "tin": "86949c", "rim": "bcced1",
    "wood": "916142", "rag": "b34732", "straw": "dfb86a",
}


def box(material, u, v, w, h, d):
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for face, (dx, dy, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                p = u+dx+x, v+dy+y
                front = face == 3
                edge = min(x, width-1-x)
                ink = colors[material]
                shine = False
                tone = [12, -23, -6, 0, -6, -9][face] + rng.randrange(-7, 8)
                if face >= 2:
                    tone -= int(19*y/height)
                if material == "curl":
                    # Offset scallops along the locks of wool.
                    a = (x+2*(y//3)) % 4
                    tone += (12 if y % 3 == (1 if a in (0, 3) else 2) else -3)
                    if y == height-1:
                        tone -= 21
                elif material == "face" and front:
                    if y == 1 and edge in (0, 1):
                        ink = "af886e"
                    if y in (2, 3) and edge < 2:
                        ink = "111725" if edge == 1 else "ffedcc"
                    if y >= 4 and edge == 0:
                        ink = "ab786e"
                elif material == "lip" and front:
                    ink = "382633" if edge == 0 and y == 0 else "ca8c80"
                elif material in ("rim", "tin"):
                    tone += 42 if (x+y) % 7 in (1, 2) else -9
                    if front and y == 0 and x == 2 and material == "rim":
                        shine = True
                elif material == "wood":
                    tone += 13 if x % 2 else -11
                    if y in (2, 3, height-3):
                        ink = "edce88"
                elif material == "rag" and face in (3, 5):
                    if y == 0 or (height > 4 and abs(x-width//2)+abs(y-3) == 2):
                        ink = "ffce7c"
                    tone += 10 if x % 4 < 2 else -9
                rgb = bytes.fromhex(ink)
                skin.putpixel(p, tuple(max(0, min(255, c+tone)) for c in rgb)+(255,))
                if shine:
                    glow.putpixel(p, (231, 253, 255, 255))


box("curl", 0, 0, 12, 12, 16)  # body
box("curl", 56, 0, 10, 10, 3)  # body
box("curl", 82, 0, 10, 10, 3)  # body
box("curl", 0, 28, 7, 8, 6)  # neck
box("face", 26, 28, 6, 6, 6)  # head
box("lip", 50, 28, 4, 2, 2)  # head
box("face", 62, 28, 4, 1, 3)  # jaw
box("ear", 76, 28, 3, 2, 2)  # earRight
box("ear", 86, 28, 3, 2, 2)  # earLeft
box("rim", 0, 42, 10, 1, 8)  # basin
box("tin", 36, 42, 8, 3, 6)  # basin
box("rim", 64, 42, 6, 1, 4)  # basin
box("curl", 84, 42, 3, 5, 3)  # tail
box("sock", 96, 42, 3, 7, 3)  # foreRight
box("hoof", 108, 42, 3, 2, 3)  # foreRight
box("curl", 0, 52, 4, 4, 4)  # foreRight
box("sock", 16, 52, 3, 7, 3)  # hindRight
box("hoof", 28, 52, 3, 2, 3)  # hindRight
box("curl", 40, 52, 4, 4, 4)  # hindRight
box("sock", 56, 52, 3, 7, 3)  # foreLeft
box("hoof", 68, 52, 3, 2, 3)  # foreLeft
box("curl", 80, 52, 4, 4, 4)  # foreLeft
box("sock", 96, 52, 3, 7, 3)  # hindLeft
box("hoof", 108, 52, 3, 2, 3)  # hindLeft
box("curl", 0, 62, 4, 4, 4)  # hindLeft
box("wood", 16, 62, 2, 21, 1)  # lath
box("straw", 22, 62, 1, 3, 1)  # lath
box("wood", 26, 62, 1, 18, 1)  # standard
box("rag", 30, 62, 9, 6, 1)  # cloth
box("rag", 50, 62, 3, 2, 1)  # cloth
box("rag", 58, 62, 2, 2, 1)  # cloth
box("rag", 64, 62, 3, 2, 1)  # cloth
box("straw", 72, 62, 1, 11, 1)  # reed

skin.save(out / "mill_sheep.png")
glow.save(out / "mill_sheep_glow.png")
