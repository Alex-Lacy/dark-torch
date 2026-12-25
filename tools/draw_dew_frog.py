"""Paint the DewFrog cube nets at one pixel per model unit."""
from pathlib import Path

from PIL import Image, ImageColor

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
SKIN = Image.new("RGBA", (64, 64))
GLOW = Image.new("RGBA", SKIN.size)

# Shadow to highlight
PALETTE = {
    'pool': '103753 115779 168bb0 50c6d2 b0ffff',
    'milk': '398699 69bdc6 9ee6db fff2aa ffffe5',
    'lip': '163451 285373 58b5c1 9febea efffff',
    'toe': '185774 218a98 50c9c4 9ef2db dcfff6',
    'eye': '10233b 273f50 df9038 ffd568 ffffff',
}

# Material, u, v, width, height, depth. Matching pieces reuse a net.
NETS = [
    ('pool', 0, 0, 5, 4, 6),
    ('milk', 22, 0, 4, 3, 5),
    ('pool', 40, 0, 6, 3, 4),
    ('lip', 0, 10, 5, 1, 2),
    ('milk', 14, 10, 3, 2, 2),
    ('eye', 24, 10, 2, 2, 2),
    ('pool', 32, 10, 2, 3, 4),
    ('toe', 44, 10, 2, 1, 3),
    ('pool', 54, 10, 1, 2, 1),
    ('toe', 0, 17, 2, 1, 2),
]


def paint(kind, face, x, y, w, h):
    seed = (x * 73 + y * 39 + x * y * 17) % 13
    tone = 2 + (face == 'top') - (face == 'bottom')
    tone += (seed == 1) - (seed == 4)
    glow = False
    if kind == 'eye':
        if face in ('front', 'right', 'left'):
            # A dark bar over gold, the same all the way round, so it's an eye from every side.
            tone = (0, 3)[y]
        else:
            kind = 'pool'
    elif kind == 'lip':
        tone = 0 if face == 'front' and x in (1, 2, 3) else 2
    elif kind == 'milk':
        if h == 2 and face == 'front':
            tone = 2 + (y == 0) + (x == 0 and y == 0)
        if h == 2:
            glow = True             # its throat, where you can see it shine from in front
            tone = max(tone, 3 - y)
        if h == 3 and face in ('front', 'left', 'right', 'back'):
            glow = y == 1 or (y == 2 and 0 < x < w-1)
            tone = 3 + (x == 1) if glow else 2
        if face == 'bottom' and w == 4:
            glow = 0 < x < 3 and y < 4
            tone = 4 if glow else 2
    elif kind == 'pool':
        if y == 0 and face != 'bottom':
            tone = 3 + (x == 1)
        elif y == h-1:
            tone = 1
    elif kind == 'toe' and face == 'front':
        tone = 3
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
    SKIN.save(OUT / 'dew_frog.png')
    GLOW.save(OUT / 'dew_frog_glow.png')
