"""Draws the Darkness Matter item texture (16x16) and a preview. Run: python3 tools/draw_darkness_matter.py
Some of these textures were redrawn in the visual pass: run tools/draw_visual_pass.py after this script.
"""
import math, sys
from PIL import Image

OUT = 'src/main/resources/assets/darktorch/textures/item/darkness_matter.png'
# Palette: void black to violet glow.
VOID = (6, 2, 12, 255)
DEEP = (20, 8, 38, 255)
PURPLE = (52, 20, 92, 255)
VIOLET = (110, 52, 186, 255)
GLOW = (176, 120, 255, 255)
STAR = (230, 214, 255, 255)

def draw():
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    cx, cy, R = 7.5, 7.5, 5.6
    for y in range(16):
        for x in range(16):
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            if r > R + 0.5:
                continue
            a = math.atan2(dy, dx)
            if r > R - 0.5:
                px[x, y] = PURPLE  # outline
                continue
            # Spiral arms of deep purple winding into the black core.
            arm = math.sin(2 * a + r * 1.15)
            col = VOID
            if r > 1.6 and arm > 0.55:
                col = DEEP
            # Inner rim lit from the top left, as if the orb drinks the light falling on it.
            if r > R - 1.5:
                lit = math.cos(a - math.radians(-135))
                col = VIOLET if lit > 0.55 else (PURPLE if lit > -0.2 else DEEP)
            px[x, y] = col
    # Highlight glints on the lit rim.
    px[4, 4] = GLOW
    px[5, 3] = GLOW
    px[3, 5] = VIOLET
    # Motes being pulled in.
    for (sx, sy, col) in [(14, 2, VIOLET), (13, 3, PURPLE), (1, 13, VIOLET), (2, 12, PURPLE), (14, 13, PURPLE)]:
        px[sx, sy] = col
    # A faint star deep in the void.
    px[9, 9] = STAR
    return img

if __name__ == '__main__':
    img = draw()
    img.save(OUT)
    if len(sys.argv) > 1:
        bg = Image.new('RGBA', (16, 16), (139, 139, 139, 255))
        bg.alpha_composite(img)
        bg.resize((256, 256), Image.NEAREST).save(sys.argv[1])
