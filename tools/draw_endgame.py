"""
Draws the endgame tier's textures: the three biome essences and universal essence, the angel core, the
blades, halos, divine wings, brightwater, blasphemous soil and the essence condenser. Some are drawn from
scratch, the rest recoloured from vanilla's.
Run: python3 tools/draw_endgame.py <dir with vanilla textures> (see tools/dump-assets.sh)
"""
import math, os, random, sys
from PIL import Image

SRC = sys.argv[1]
OUT = 'src/main/resources/assets/darktorch/textures/'


def load(name):
    return Image.open(os.path.join(SRC, name + '.png')).convert('RGBA')


def save(img, path):
    full = OUT + path
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)


def lum(c):
    return (0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]) / 255


def ramp(stops, t):
    """Colour at t (0..1) along a list of RGB stops."""
    t = max(0.0, min(1.0, t))
    i = min(len(stops) - 2, int(t * (len(stops) - 1)))
    f = t * (len(stops) - 1) - i
    a, b = stops[i], stops[i + 1]
    return tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))


def recolour(img, stops, gamma=1.0):
    img = img.copy()
    px = img.load()
    for y in range(img.size[1]):
        for x in range(img.size[0]):
            c = px[x, y]
            if c[3]:
                px[x, y] = ramp(stops, lum(c) ** gamma) + (c[3],)
    return img


def gem(palette, seed, facets=5, sparkle=(255, 255, 255)):
    """A faceted essence crystal: a hexagonal gem shaded by facet, with flecks of each colour in the palette."""
    rnd = random.Random(seed)
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            # Hexagon: |dx| <= 6, |dx|/2 + |dy| <= 7
            if abs(dx) > 5.6 or abs(dx) * 0.55 + abs(dy) > 7.0:
                continue
            a = math.atan2(dy, dx)
            facet = int((a + math.pi) / (2 * math.pi) * facets)
            shade = 0.55 + 0.45 * math.cos(a + 2.3) * 0.5 + 0.25 * (facet % 2)
            edge = abs(dx) > 4.8 or abs(dx) * 0.55 + abs(dy) > 6.2
            base = palette[facet % len(palette)]
            col = tuple(int(min(255, ch * shade)) for ch in base)
            if edge:
                col = tuple(int(ch * 0.45) for ch in base)
            if rnd.random() < 0.10 and not edge:
                col = palette[rnd.randrange(len(palette))]
            px[x, y] = col + (255,)
    px[6, 5] = sparkle + (255,)
    px[5, 6] = sparkle + (255,)
    return img


def angel_core():
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 8.0
            r = math.hypot(dx, dy)
            # A white-gold core inside a ring, two small wings either side.
            if r < 3.2:
                px[x, y] = ramp([(255, 255, 255), (255, 236, 160), (230, 180, 60)], r / 3.2) + (255,)
            elif 4.2 < math.hypot(dx, dy * 2.2 + 7) < 5.4 and dy < -2:
                px[x, y] = (255, 214, 90, 255)
            elif abs(dy) < 2.5 - abs(dx) * 0.12 and 3.6 < abs(dx) < 7.6 and (int(abs(dx)) + y) % 2 == 0:
                px[x, y] = (240, 240, 255, 255)
            elif abs(dy) < 1.8 - abs(dx) * 0.1 and 3.6 < abs(dx) < 7.2:
                px[x, y] = (200, 205, 235, 255)
    return img


def halo(colours, glow):
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = (x - 7.5), (y - 7.5) * 2.2
            r = math.hypot(dx, dy)
            if 4.6 < r < 7.4:
                t = (math.atan2(dy, dx) + math.pi) / (2 * math.pi)
                px[x, y] = colours[int(t * 12) % len(colours)] + (255,)
            elif 3.8 < r <= 4.6 or 7.4 <= r < 8.0:
                px[x, y] = glow + (150,)
    return img


def humanoid_halo(colours):
    """Armour-layer texture (64x32): a ring round the top of the head, standing just above the hair."""
    img = Image.new('RGBA', (64, 32))
    px = img.load()
    # Head top face is u 8..16, v 0..8; draw its border, and a band along the top row of every side face.
    for i in range(8):
        for (x, y) in ((8 + i, 0), (8 + i, 7), (8, i), (15, i)):
            px[x, y] = colours[(x + y) % len(colours)] + (255,)
    for x in range(0, 32):
        px[x, 8] = colours[x % len(colours)] + (255,)
    return img


def soil_top(farmland):
    img = recolour(farmland, [(14, 4, 8), (60, 8, 20), (110, 20, 40)], 0.9)
    px = img.load()
    rnd = random.Random(66)
    for _ in range(6):   # faint violet sigils scratched into the furrows
        x, y = rnd.randrange(1, 15), rnd.randrange(1, 15)
        px[x, y] = (150, 60, 220, 255)
    return img


GOLD = [(70, 40, 0), (200, 140, 30), (255, 220, 110), (255, 255, 235)]
VOID = [(4, 0, 10), (40, 12, 70), (110, 50, 190), (200, 160, 255)]
FLAME = [(255, 90, 0), (255, 160, 20), (255, 220, 80), (255, 250, 200)]

save(gem([(60, 60, 60), (216, 216, 216), (230, 120, 80), (250, 220, 60), (220, 20, 20), (40, 70, 200), (90, 230, 230), (40, 200, 90)], 1, 6),
     'item/world_essence.png')
save(gem([(110, 80, 40), (70, 50, 30), (200, 160, 100), (160, 100, 60), (230, 150, 170), (80, 140, 60), (40, 110, 40)], 2, 6),
     'item/grove_essence.png')
save(gem([(220, 200, 140), (190, 90, 40), (150, 80, 60), (240, 250, 255), (80, 60, 50), (90, 130, 50), (150, 190, 240)], 3, 6),
     'item/terra_essence.png')
save(gem([(255, 80, 80), (255, 180, 60), (250, 250, 90), (90, 240, 120), (80, 200, 255), (130, 100, 255), (240, 110, 240)], 4, 7),
     'item/universal_essence.png')
save(angel_core(), 'item/angel_core.png')
save(recolour(load('netherite_sword_v'), GOLD, 0.8), 'item/solar_blade.png')
save(recolour(load('netherite_sword_v'), VOID, 1.2), 'item/abyssal_blade.png')
save(halo(FLAME, (255, 200, 80)), 'item/halo_of_flame.png')
save(halo([(40, 12, 70), (110, 50, 190), (20, 6, 40), (176, 120, 255)], (90, 40, 160)), 'item/abyssal_halo.png')
save(recolour(load('elytra_item'), [(150, 120, 60), (235, 225, 200), (255, 255, 255)], 0.7), 'item/divine_wings.png')
save(recolour(load('elytra_wings'), [(170, 140, 70), (240, 232, 210), (255, 255, 255)], 0.6), 'entity/equipment/wings/divine_wings.png')
save(humanoid_halo(FLAME), 'entity/equipment/humanoid/halo_of_flame.png')
save(humanoid_halo([(110, 50, 190), (40, 12, 70), (176, 120, 255)]), 'entity/equipment/humanoid/abyssal_halo.png')
save(soil_top(load('farmland_moist')), 'block/blasphemous_soil_top.png')
save(recolour(load('dirt'), [(10, 2, 6), (50, 8, 16), (90, 18, 30)]), 'block/blasphemous_soil_side.png')
save(recolour(load('lodestone_top'), [(20, 8, 36), (90, 50, 150), (255, 220, 120)], 1.1), 'block/essence_condenser_top.png')
save(recolour(load('lodestone_side'), [(14, 6, 26), (70, 36, 120), (220, 180, 90)], 1.1), 'block/essence_condenser_side.png')

# Brightwater: water's frames, gold-white and glowing.
import shutil
for part in ('still', 'flow'):
    w = load('water_' + part)
    b = recolour(w, [(200, 160, 60), (255, 230, 140), (255, 255, 230)], 0.8)
    px = b.load()
    for y in range(b.size[1]):
        for x in range(b.size[0]):
            c = px[x, y]
            px[x, y] = c[:3] + (200,)
    save(b, 'block/brightwater_%s.png' % part)
    meta = os.path.join(SRC, 'water_%s.png.mcmeta' % part)
    if os.path.exists(meta):
        shutil.copy(meta, OUT + 'block/brightwater_%s.png.mcmeta' % part)
bucket = load('water_bucket')
px = bucket.load()
for y in range(16):
    for x in range(16):
        c = px[x, y]
        if c[3] and (max(c[:3]) - min(c[:3])) > 40:
            px[x, y] = (255, 236, 150, c[3])
save(bucket, 'item/brightwater_bucket.png')

# Abaddon: the wither in black and gold; gathering itself, it burns white-gold.
save(recolour(load('wither'), [(4, 0, 10), (30, 10, 50), (140, 90, 30), (255, 210, 90), (255, 250, 220)], 0.8), 'entity/abaddon/wither/wither.png')
save(recolour(load('wither_invulnerable'), [(40, 20, 0), (200, 140, 40), (255, 230, 140), (255, 255, 255)], 0.7), 'entity/abaddon/wither/wither_invulnerable.png')
