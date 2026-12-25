"""Paint the HedgeMimic cube nets at one pixel per model unit."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/netzach"
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)


def pixel(x, y, color, lit=False):
    rgb = ImageColor.getrgb("#" + color)
    skin.putpixel((x, y), rgb)
    if lit:
        glow.putpixel((x, y), rgb)


rng = Random(711)
leaves = "243023 2a3426 32402b 3c4a33 45543a 506141 5b6b46".split()
bark = "201f1c 352e25 463c2d 594e38 6b6047 887654".split()
flesh = "260f14 45181b 642522 843326 aa4630 cb5836".split()
bone = "785432 a47a43 c09d60 dcc181 ead79b fff0be".split()


def patch(u, v, w, h, palette, grain=2):
    for x in range(w):
        shade = rng.randrange(1, 5)
        for y in range(h):
            if not y % grain and rng.random() < .7:
                shade = rng.randrange(1, 5)
            k = shade + rng.choice((-1, 0, 0, 1))
            pixel(u+x, v+y, palette[k])


def foliage(u, v, w, h):
    patch(u, v, w, h, leaves)
    # Branches below overlapping serrated leaves.
    for _ in range(w*h//48):
        x, y = rng.randrange(w), rng.randrange(h)
        for j in range(12):
            pixel(u+x, v+y, rng.choice(bark[:3]))
            x = (x + rng.choice((-1, 0, 1))) % w
            y = (y + 1) % h
    for _ in range(w*h//5):
        x, y = rng.randrange(w), rng.randrange(h)
        k = rng.randrange(2, 6)
        dx = rng.choice((-1, 1))
        for i, j, tone in ((0, 1, k-2), (1, 1, k-1), (0, 0, k), (1, 0, k), (2, -1, k+1)):
            pixel(u+(x+i*dx) % w, v+(y+j) % h, leaves[tone])


foliage(0, 32, 128, 32)
foliage(32, 0, 64, 32)
for v in (66, 94):
    patch(0, v, 80, 25, bark)
    foliage(0, v+20, 80, 5)
    outside, inside = (20, 40) if v == 66 else (40, 20)
    foliage(outside, v, 20, 20)
    patch(inside, v, 20, 20, flesh)
    for x in range(20):
        for y in range(20):
            r = max(abs(x-9.5), abs(y-10))
            if r > 7:
                pixel(inside+x, v+y, rng.choice(flesh[3:]))
            elif r < 4:
                pixel(inside+x, v+y, rng.choice(flesh[:2]))

for rect in ((128, 0, 52, 24), (128, 40, 58, 22), (106, 66, 12, 14),
             (120, 66, 8, 7), (0, 124, 40, 8), (40, 124, 12, 9),
             (56, 124, 12, 16), (70, 124, 8, 9)):
    patch(*rect, bark, grain=6)
foliage(0, 124, 40, 6)
foliage(40, 124, 12, 5)
patch(140, 12, 14, 12, flesh)
for y in range(6):
    for x in range(6-abs(y-3)):
        pixel(144+x+abs(y-3)//2, 15+y, "fb7024" if y in (2, 3) else "bb3416", True)

for v, h in ((66, 6), (76, 4)):
    patch(90, v, 8, h+2, bone, grain=5)
    for x in range(8):
        pixel(90+x, v+2, rng.choice(bone[:3]))

foliage(140, 66, 20, 9)
patch(180, 80, 14, 3, leaves)
for u, v, width in ((145, 72, 5), (181, 81, 6)):
    for x in range(width):
        for y in range(2):
            color = "341c12" if x == width//2 else ("ffe782" if y else "e98921")
            pixel(u+x, v+y, color, x != width//2)

# A flush two-piece eyelid fills a cutout in the front face.
skin.paste(skin.crop((49, 44, 55, 46)), (197, 81))
skin.paste((0, 0, 0, 0), (49, 44, 55, 46))

skin.save(out / "hedge_mimic.png")
glow.save(out / "hedge_mimic_glow.png")

# The one that passes for a lump of moonstone in Yesod: the same animal, all of it but the mouth in the stone's own colours.
stone = Image.open(out.parents[1] / "block/abyss/moonstone.png").convert("RGB")
ramp = sorted({stone.getpixel((x, y)) for x in range(stone.width) for y in range(16)}, key=sum)
moon = skin.copy()
inside = [(144, 12, 154, 24), (40, 66, 60, 86), (20, 94, 40, 114), (90, 66, 98, 82)]
for y in range(moon.height):
    for x in range(moon.width):
        r, g, b, a = moon.getpixel((x, y))
        if not a or r > 200 or any(l <= x < right and t <= y < low for l, t, right, low in inside):
            continue
        bark = r > g
        k = min(1, (r * 3 + g * 6 + b) / 10 / 110)
        c = ramp[round(k * (len(ramp) - 1))]
        moon.putpixel((x, y), tuple(round(v * (0.62 if bark else 0.98)) for v in c) + (a,))
moon.save(out / "hedge_mimic_moonstone.png")
