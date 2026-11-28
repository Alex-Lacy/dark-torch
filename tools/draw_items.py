"""
Draws Dark Torch's hand-made textures (16x16): darkness cores, the singularity core, the strikers, the
Darkness Singularity orb and its corrupted twin, and dark/abyssal wool. Run: python3 tools/draw_items.py [preview.png]
"""
import math, random, sys
from PIL import Image

ITEM = 'src/main/resources/assets/darktorch/textures/item/'
BLOCK = 'src/main/resources/assets/darktorch/textures/block/'
VOID = (6, 2, 12, 255)
DEEP = (20, 8, 38, 255)
PURPLE = (52, 20, 92, 255)
VIOLET = (110, 52, 186, 255)
GLOW = (176, 120, 255, 255)
STAR = (230, 214, 255, 255)
STEEL_D, STEEL, STEEL_L = (62, 62, 70, 255), (110, 110, 120, 255), (168, 168, 178, 255)


def orb(R, rim, inner, arms=2, star=True, size=16, c=7.5):
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    px = img.load()
    for y in range(size):
        for x in range(size):
            dx, dy = x - c, y - c
            r = math.hypot(dx, dy)
            if r > R + 0.5:
                continue
            a = math.atan2(dy, dx)
            if r > R - 0.5:
                px[x, y] = rim
                continue
            col = VOID
            if r > 1.2 and math.sin(arms * a + r * 1.3) > 0.5:
                col = inner
            if r > R - 1.5:
                lit = math.cos(a + math.radians(135))
                col = VIOLET if lit > 0.55 else (PURPLE if lit > -0.2 else DEEP)
            px[x, y] = col
    if star:
        px[int(c) + 1, int(c) + 1] = STAR
    return img


def dark_core():
    img = orb(4.3, PURPLE, DEEP)
    px = img.load()
    px[5, 5] = GLOW
    return img


def abyssal_core():
    img = orb(5.4, VIOLET, PURPLE, arms=3)
    px = img.load()
    # A faceted violet cage round the core.
    for (x, y) in [(7, 1), (8, 1), (1, 7), (1, 8), (14, 7), (14, 8), (7, 14), (8, 14)]:
        px[x, y] = GLOW
    px[4, 4] = STAR
    return img


def singularity_core():
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    # An accretion ring round a pure black disc.
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, (y - 7.5) * 1.9
            r = math.hypot(dx, dy)
            if 5.2 < r < 7.4:
                px[x, y] = GLOW if (x + y) % 3 else VIOLET
    hole = orb(4.0, (0, 0, 0, 255), (0, 0, 0, 255), star=False)
    img.alpha_composite(hole)
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, (y - 7.5) * 1.9
            r = math.hypot(dx, dy)
            if 5.2 < r < 7.4 and y > 8:
                px[x, y] = STAR if (x * 7 + y) % 5 == 0 else GLOW
    return img


def striker(core_rim, core_in):
    # Like flint and steel: a steel C-ring top left, the core where the flint would be, bottom right.
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 5.0, y - 5.0
            r = math.hypot(dx, dy)
            if 2.6 < r < 4.4 and not (dx > 1 and dy > 1):
                px[x, y] = STEEL_L if dx + dy < -2 else (STEEL if dx + dy < 2 else STEEL_D)
    core = orb(3.3, core_rim, core_in, star=False, size=16, c=10.5)
    img.alpha_composite(core)
    px[9, 9] = GLOW
    return img


def singularity_block(corrupt=False):
    rnd = random.Random(7 if corrupt else 3)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if corrupt:
                # Static: violet, blood red and white shards breaking through the black.
                v = rnd.random()
                col = (0, 0, 0, 255)
                if v < 0.06:
                    col = (220, 30, 60, 255)
                elif v < 0.12:
                    col = (180, 110, 255, 255)
                elif v < 0.14:
                    col = (255, 255, 255, 255)
                if edge == 0:
                    col = (200, 20, 50, 255) if (x + y) % 2 else (150, 70, 230, 255)
                if y in (5, 11) and rnd.random() < 0.7:   # torn scanlines
                    col = (90, 10, 30, 255)
            else:
                col = (0, 0, 0, 255)
                if edge == 0:
                    col = GLOW if (x + y) % 4 else STAR
                elif edge == 1 and (x * 3 + y) % 5 == 0:
                    col = VIOLET
            px[x, y] = col
    return img


def wool(abyssal):
    rnd = random.Random(11 if abyssal else 5)
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            n = rnd.random()
            # Curly fibres: a soft diagonal weave of near-black, with violet threads in the abyssal one.
            w = (math.sin((x + y * 0.6) * 1.7) + math.sin((x * 0.5 - y) * 1.3)) * 0.5
            base = 18 + int(10 * w + 8 * n)
            col = (base, int(base * 0.6), int(base * 1.5), 255)
            px[x, y] = col
    return abyssal_wool() if abyssal else img


def abyssal_wool():
    """Woven like wool: rows of short fibre runs, near-black violet, a few glowing violet threads running through."""
    rnd = random.Random(23)
    shades = [(13, 5, 24), (26, 11, 47), (42, 18, 77), (62, 28, 110)]
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        x = -rnd.randrange(3)
        while x < 16:
            run = rnd.choice((2, 3, 3, 4))
            # Neighbouring rows shade alike, so the fibres read as soft clumps rather than noise.
            level = max(0, min(3, int(1.6 + 1.2 * math.sin(y * 0.9 + x * 0.35) + rnd.uniform(-1.1, 1.1))))
            for i in range(run):
                if 0 <= x + i < 16:
                    # Each fibre run is brighter in the middle than at its ends.
                    l = level if 0 < i < run - 1 or run == 2 else max(0, level - 1)
                    px[x + i, y] = shades[l] + (255,)
            x += run
    # Glowing threads: short runs of violet along a few fibres.
    for _ in range(5):
        x, y = rnd.randrange(16), rnd.randrange(16)
        for i in range(rnd.choice((2, 3))):
            px[(x + i) % 16, y] = (112, 54, 196, 255) if i == 1 else (84, 38, 150, 255)
    return img


def micro_sun():
    rnd = random.Random(3)
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            # Seen through the 6x6 middle of the texture on the orb, so the hot core sits there.
            r = math.hypot(x - 7.5, y - 7.5) / 7.5
            t = min(1.0, r + rnd.random() * 0.18)
            # White-hot core, through gold, to orange flares at the rim.
            col = (255, int(255 - 120 * t), int(235 - 235 * min(1, t * 1.4)), 255)
            if rnd.random() < 0.08:
                col = (255, 255, 220, 255)
            px[x, y] = col
    return img


OUTPUTS = {
    ITEM + 'dark_core.png': dark_core,
    ITEM + 'abyssal_core.png': abyssal_core,
    ITEM + 'singularity_core.png': singularity_core,
    ITEM + 'dark_striker.png': lambda: striker(PURPLE, DEEP),
    ITEM + 'abyssal_striker.png': lambda: striker(GLOW, PURPLE),
    BLOCK + 'darkness_singularity.png': singularity_block,
    BLOCK + 'corrupted_singularity.png': lambda: singularity_block(True),
    BLOCK + 'micro_sun.png': micro_sun,
    BLOCK + 'dark_wool.png': lambda: wool(False),
    BLOCK + 'abyssal_wool.png': lambda: wool(True),
}

if __name__ == '__main__':
    imgs = []
    for path, fn in OUTPUTS.items():
        im = fn()
        im.save(path)
        imgs.append(im)
    if len(sys.argv) > 1:
        sheet = Image.new('RGBA', (len(imgs) * 136, 136), (139, 139, 139, 255))
        for i, im in enumerate(imgs):
            sheet.alpha_composite(im.resize((128, 128), Image.NEAREST), (i * 136 + 4, 4))
        sheet.save(sys.argv[1])
