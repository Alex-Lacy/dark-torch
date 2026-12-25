"""Draw the PaleFish skin. Box coordinates follow the model's UV layout."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(41)
colors = {
    'pearl': '86adae b2cfca dce8db f6f3dc ffffea',
    'silk': '67969e 89babb b2d6d1 d6eee0 ffffe7',
    'gill': '9a7770 c49581 ebbaa0 f3dac1 fff1da',
}
boxes = [
    ('pearl', 0, 0, 4, 5, 7),  # body
    ('pearl', 22, 0, 3, 4, 3),  # body
    ('gill', 34, 0, 2, 1, 1),  # body
    ('silk', 40, 0, 1, 2, 7),  # body
    ('silk', 0, 12, 1, 2, 5),  # body
    ('pearl', 12, 12, 3, 3, 4),  # stem
    ('silk', 26, 12, 1, 6, 6),  # veil
    ('silk', 40, 12, 1, 2, 6),  # rightFin
    ('silk', 0, 24, 1, 2, 6),  # leftFin
]


def shade(mat, face, x, y, w, h):
    tone = (1 if face == 'top' else -1 if face == 'base' else 0)
    if y == 0:
        tone += 1
    elif y == h - 1:
        tone -= 1
    tone += rng.choice([-1, 0, 0, 0, 1])
    if mat == 'silk' and face not in ('left', 'right'):
        return None
    if mat == 'silk' and face in ('left', 'right'):
        z = x if face == 'left' else w - x - 1
        edge = min(y, h - y - 1)
        if h == 6:
            if z < 2 - edge or z > 5 - min(1, edge):
                return None
        elif z > w - 2 + y or (w == 7 and y == 0 and z < 2):
            return None
        tone += (1 if edge == 0 else -1) - z // 4
    if mat == 'pearl' and face in ('left', 'right'):
        z = x if face == 'left' else w - x - 1
        if h == 5 and z == (y // 3) and 0 < y < 4:
            mat = 'gill'
        elif y == 1 and h == 5:
            tone -= 1
        elif (z + y) % 3 == 0:
            tone += 1
    return colors[mat].split()[max(0, min(4, 2 + tone))]


for material, u, v, width, height, depth in boxes:
    for side, left, top, wide, high in [
        ('top', depth, 0, width, depth),
        ('base', depth + width, 0, width, depth),
        ('right', 0, depth, depth, height),
        ('front', depth, depth, width, height),
        ('left', depth + width, depth, depth, height),
        ('back', 2 * depth + width, depth, width, height),
    ]:
        for row in range(high):
            for col in range(wide):
                color = shade(material, side, col, row, wide, high)
                if color:
                    point = (u + left + col, v + top + row)
                    skin.putpixel(point, ImageColor.getrgb('#' + color.lstrip('!')))
                    if color.startswith('!'):
                        glow.putpixel(point, skin.getpixel(point))

skin.save(OUT / 'pale_fish.png')
glow.save(OUT / 'pale_fish_glow.png')
