"""Paint a windfall, its torn lining and the folded beetle."""
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/netzach"
folder.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
draw = ImageDraw.Draw(skin)
rng = Random(77)


def faces(u, v, w, h, d):
    yield u + d, v, w, d
    yield u + d + w, v, w, d
    for width in (d, w, d, w):
        yield u, v + d, width, h
        u += width


def paint(u, v, size, colors):
    for i, (a, b, width, height) in enumerate(faces(u, v, *size)):
        for y in range(height):
            for x in range(width):
                index = (2 if i == 0 or y == 0 else 1) + rng.choice([-1, 0, 0, 0, 1])
                draw.point((a + x, b + y), fill=colors[index])


paint(0, 0, (2, 4, 2), ["#31261a", "#47371d", "#584825", "#766031"])
rind = ["#766421", "#91812e", "#a59a37", "#bdb343", "#d1c54a", "#e4d259", "#f8df68", "#fff4aa"]
# One UV island per tier, mirrored at the seam. Keep the inside faces
# clear so the beetle shows through a single layer of translucent skin.
tiers = [(8, 2, 3), (16, 3, 3), (26, 5, 3), (40, 6, 6), (60, 4, 3)]
for u in (0, 40):
    for tier, (v, w, h) in enumerate(tiers):
        for face, (a, b, width, height) in enumerate(faces(u, v, w, h, 2 * w)):
            if face == 2 and not u:
                continue
            for y in range(height):
                for x in range(width):
                    uv = a + x, b + y
                    edge = x in (0, width - 1)
                    level = [1, 2, 3, 3, 4][tier] + rng.choice([-1, 0, 0, 0, 1])
                    if face < 2:
                        level += 1
                    elif edge or (x + y // 3) % 6 == 3:
                        level += 1
                    if face == 3 and tier == 2 and (x, y) in [(2, 0), (2, 1), (3, 0)]:
                        level = 7
                    if u:
                        level -= 1
                        if face == 2:
                            level = 5 + rng.randrange(3) if edge or y == height - 1 else 1
                        if tier == 4 and face >= 2 and y > (x * 3 + x // 2) % 4:
                            continue
                    draw.point(uv, fill=rind[max(0, min(level, 7))])
                    if level >= 6 and (u or tier == 4):
                        glow.putpixel(uv, (193, 149, 48, 255))

shell = ["#141313", "#211f1c", "#322f29", "#474339"]
bone = ["#967039", "#ccaa6b", "#e8d290", "#fff1ba"]
for v, size in [(0, (6, 4, 5)), (10, (5, 3, 2)), (16, (4, 2, 2)), (28, (2, 1, 1))]:
    paint(80, v, size, shell)
paint(88, 28, (1, 1, 2), shell)
paint(80, 22, (1, 1, 2), bone)
paint(88, 22, (1, 1, 1), bone)
draw.line((87, 0, 87, 4), fill="#171514")
draw.line((89, 1, 89, 2), fill="#8c8269")
draw.point((90, 1), fill="#dccfac")
skin.save(folder / "windfall.png")
glow.save(folder / "windfall_glow.png")
