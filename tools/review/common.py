"""Shared bits for the review sheets: fonts, upscaling, grids."""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from r3d import *

BG = (38, 40, 46); INK = (225, 228, 232); DIM = (150, 155, 165); SLOT = (139, 139, 139)
GOOD = (120, 200, 130); WEAK = (235, 190, 90); BAD = (235, 110, 100)


def font(size):
    for p in ("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf"):
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


def img(arr):
    return Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA")


def up(sprite, k, bg=None):
    im = sprite if isinstance(sprite, Image.Image) else img(sprite)
    im = im.resize((im.width * k, im.height * k), Image.NEAREST)
    if bg is None:
        return im
    base = Image.new("RGBA", im.size, bg + (255,)); base.alpha_composite(im); return base.convert("RGB")


def frame0(t):
    """The first frame of an animated strip."""
    return t[:t.shape[1]] if t.shape[0] > t.shape[1] else t


def grid_sheet(cells, cols, cell, title, path, label_h=30, sub=None, fs=14):
    """cells: list of (label, image)."""
    rows = (len(cells) + cols - 1) // cols
    top = 50 + (22 if sub else 0)
    W, H = cols * cell[0] + 20, rows * (cell[1] + label_h) + top + 10
    out = Image.new("RGB", (W, H), BG); d = ImageDraw.Draw(out)
    d.text((14, 12), title, font=font(22), fill=INK)
    if sub:
        d.text((14, 42), sub, font=font(14), fill=DIM)
    for i, (label, im) in enumerate(cells):
        x, y = 10 + (i % cols) * cell[0], top + (i // cols) * (cell[1] + label_h)
        out.paste(im, (x + (cell[0] - im.width) // 2, y))
        for j, line in enumerate(label.split("\n")):
            d.text((x + 6, y + cell[1] + 3 + j * (fs + 2)), line, font=font(fs), fill=INK)
    out.save(path); return path


def shot(sc, centre, ppb, size, az=145, pitch=28, bg=(58, 62, 70)):
    return render(sc, ortho(az, pitch, centre, ppb, size), size, bg=bg, two_sided_light=False)
