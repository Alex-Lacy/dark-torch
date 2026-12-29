"""Paint the six head boxes, reserving the emissive layer for the eyes."""
from pathlib import Path

from PIL import Image

SKIN = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/daat/tree_serpent.png"


def grey(value):
    return (value, value, value, 255)


def draw():
    glow_path = SKIN.with_stem("tree_serpent_glow")
    skin = Image.open(SKIN).convert("RGBA")
    glow = Image.open(glow_path).convert("RGBA")

    def box(x, width, depth, height, top, side, bottom):
        # Fractional heights in the model still sample a full texel row.
        y = 32 + depth
        skin.paste(grey(top), (x + depth, 32, x + depth + width, y))
        skin.paste(grey(bottom), (x + depth + width, 32, x + depth + 2 * width, y))
        skin.paste(grey(side), (x, y, x + 2 * (width + depth), y + height))

    box(0, 6, 5, 2, 80, 49, 34)
    box(22, 4, 3, 2, 100, 68, 34)
    for x, width, depth in [(36, 6, 5), (58, 4, 3)]:
        box(x, width, depth, 1, 16, 16, 16)
        box(x + 36, width, depth, 1, 88, 147, 118)

    # A single dull wedge, tapering towards the nose. A lozenge this small reads as a cross.
    for y, span in enumerate([4, 4, 2, 2, 0], 32):
        if span:
            skin.paste(grey(138), (8 - span // 2, y, 8 + span // 2, y + 1))

    # Each eye is lit on the side of the head and only catches a little light round the corner, so it doesn't stare.
    for x in (4, 5, 10, 11):
        lit = x in (4, 11)
        skin.putpixel((x, 37), grey(235 if lit else 128))
        glow.putpixel((x, 37), grey(235) if lit else (0, 0, 0, 0))
        skin.putpixel((x, 38), grey(26))
    for x in (25, 28):
        skin.putpixel((x, 35), grey(32))

    for x in (120, 121):
        for y in range(24, 28):
            skin.putpixel((x, y), grey(96))
    skin.save(SKIN)
    glow.save(glow_path)


if __name__ == "__main__":
    draw()
