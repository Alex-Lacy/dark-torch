"""Paint the Heron cube nets at one pixel per model unit."""
from pathlib import Path

from PIL import Image, ImageColor

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
SKIN = Image.new("RGBA", (128, 128))
GLOW = Image.new("RGBA", SKIN.size)

# Shadow to highlight
PALETTE = {
    'back': '30455a 506781 708ba2 97b1c3 bbd2dc',
    'white': '658897 9bb6bb c9dbda e4efea fffff8',
    'bib': '415e74 7896a4 acc5cb d9e5df fffff4',
    'tail': '172c41 28435d 45647e 62839e 90afbd',
    'mask': '101e31 23374a adc4ce e0eaea fff6d5',
    'crown': '4d7183 96b6c8 c9dadd f1f7ea fffffa',
    'bill': '874922 c17229 e69a32 f4be4b ffe095',
    'point': '613821 a95426 d08429 f9b843 ffd06d',
    'ink': '0b1a2a 13283c 1b364f 33526b 59758e',
    'reed': '583f30 845a32 ae803f ceaa60 ebce84',
    'feet': '593e2a 79532d a57537 c7994a e4be69',
    'cover': '2b4b62 466780 65869d 89a9b9 b6cfd4',
    'flight': '132637 1a344c 304e69 43657c 6d91ab',
}

# Material, u, v, width, height, depth. Matching pieces reuse a net.
NETS = [
    ('back', 0, 0, 6, 6, 11),
    ('white', 34, 0, 5, 6, 6),
    ('tail', 56, 0, 4, 3, 5),
    ('bib', 74, 0, 3, 8, 3),
    ('white', 86, 0, 2, 9, 2),
    ('mask', 94, 0, 4, 4, 6),
    ('crown', 0, 17, 3, 1, 5),
    ('bill', 16, 17, 2, 2, 6),
    ('point', 32, 17, 1, 1, 4),
    ('ink', 42, 17, 2, 1, 5),
    ('ink', 56, 17, 1, 1, 3),
    ('back', 64, 17, 2, 5, 2),
    ('reed', 72, 17, 1, 3, 1),
    ('reed', 76, 17, 1, 6, 1),
    ('feet', 80, 17, 2, 1, 4),
    ('cover', 92, 17, 8, 2, 6),
    ('tail', 0, 25, 6, 1, 1),
    ('flight', 14, 25, 5, 1, 5),
    ('ink', 34, 25, 2, 1, 2),
    ('ink', 42, 25, 1, 1, 2),
]


def paint(kind, face, x, y, w, h):
    seed = (x * 73 + y * 39 + x * y * 17) % 13
    tone = 2 + (face == 'top') - (face == 'bottom')
    tone += (seed == 1) - (seed == 4)
    glow = False
    if kind == 'mask':
        tone = 3
        if face in ('left', 'right'):
            column = x if face == 'left' else w-1-x
            if y == 1:
                if column == 1:
                    return '#ffb927', False
                tone = 0 if column > 0 else 2
            if y == 0 and column > 2:
                tone = 1
        elif face == 'front' and y == 1:
            tone = 1 if x in (0, 3) else 3
        elif face == 'back' and y < 2:
            tone = 1
    elif kind == 'bib':
        if face == 'front':
            tone = 1 if x == 1 and y % 3 else 3
        elif face in ('left', 'right'):
            tone = 1 + (x == 1) + (seed < 3)
    elif kind in ('cover', 'flight') and face in ('top', 'bottom'):
        tone = 3 - y//2 + (x % 3 == 1 and y > 1)
        if y == h-1:
            tone = x % 2
    elif kind == 'bill':
        tone = 3 if y == 0 or face == 'top' else 1
    elif kind == 'reed':
        tone = 1 if y == 0 else 2 + (seed < 2)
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
    SKIN.save(OUT / 'heron.png')
    GLOW.save(OUT / 'heron_glow.png')
