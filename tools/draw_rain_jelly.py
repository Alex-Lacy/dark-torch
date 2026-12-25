"""Paint the RainJelly cube nets at one pixel per model unit."""
from pathlib import Path

from PIL import Image, ImageColor

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
SKIN = Image.new("RGBA", (128, 128))
GLOW = Image.new("RGBA", SKIN.size)

# Shadow to highlight
PALETTE = {
    'glass': '13518c 187cb4 38a9d2 75dced c8ffff',
    'rim': '103964 125887 247cb7 59bfe9 bbfefa',
    'star': '0d77ed 0d9cff 27d4ff 83f6ff efffff',
    'drop': '1760b1 197fec 30b8ef 51e8ff c0fffe',
    'silk': '144373 22699b 329cbe 5cc9de a7ffff',
    'stem': '126aa1 1483ae 38b4d6 82e2f4 ccffff',
    'frill': '133f79 175694 2678b3 369ee2 94e7ff',
}

# Material, u, v, width, height, depth. Matching pieces reuse a net.
NETS = [
    ('glass', 0, 0, 6, 2, 6),
    ('glass', 24, 0, 10, 3, 10),
    ('rim', 64, 0, 13, 3, 13),
    ('star', 0, 16, 4, 6, 4),
    ('star', 16, 16, 3, 2, 3),
    ('stem', 28, 16, 1, 5, 1),
    ('star', 32, 16, 2, 2, 2),
    ('silk', 40, 16, 2, 8, 2),
    ('stem', 48, 16, 1, 8, 1),
    ('drop', 52, 16, 2, 2, 2),
    ('silk', 60, 16, 2, 6, 2),
    ('stem', 68, 16, 1, 6, 1),
    ('frill', 72, 16, 3, 3, 3),
]


def paint(kind, face, x, y, w, h):
    seed = (x * 73 + y * 39 + x * y * 17) % 13
    tone = 2 + (face == 'top') - (face == 'bottom')
    tone += (seed == 1) - (seed == 4)
    glow = False
    if kind in ('glass', 'rim'):
        edge = min(x, w-1-x)
        if face in ('top', 'bottom'):
            ring = min(edge, y, h-1-y)
            tone = 4 if ring == 0 else 2 + (seed < 4)
        elif kind == 'glass':
            tone = 3 - y + (edge == 0 or edge == 3)
            if x == 1 and y == 0:
                tone = 4
        else:
            # Scalloped border with pearl markings.
            tone = (2, 1, 0)[y] + (edge % 3 == 0)
            if (edge + y) % 4 == 2:
                tone = 4
    elif kind == 'star':
        glow = True
        tone = 4 if 0 < x < w-1 and y in (1, 2, 3) else 1 + y % 3
    elif kind == 'drop':
        tone = 1 + 2*y
        glow = y == 1
    elif kind == 'silk':
        tone = 3 - x - (y > h//2)
    elif kind == 'frill':
        tone = 1 + y + (x == 1)
    color = '#' + PALETTE[kind].split()[max(0, min(4, tone))]
    return color, glow


def draw(kind, u, v, w, h, d):
    for face, a, b, width, height in (
        ('top', d, 0, w, d), ('bottom', d+w, 0, w, d),
        ('right', 0, d, d, h), ('front', d, d, w, h),
        ('left', d+w, d, d, h), ('back', 2*d+w, d, w, h),
    ):
        for y in range(height):
            for x in range(width):
                color, glow = paint(kind, face, x, y, width, height)
                point = u+a+x, v+b+y
                SKIN.putpixel(point, ImageColor.getrgb(color))
                if glow:
                    GLOW.putpixel(point, SKIN.getpixel(point))


if __name__ == '__main__':
    OUT.mkdir(parents=True, exist_ok=True)
    for net in NETS:
        draw(*net)
    SKIN.save(OUT / 'rain_jelly.png')
    GLOW.save(OUT / 'rain_jelly_glow.png')
