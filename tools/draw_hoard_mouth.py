"""The hoarder's nine extra places: a face lying on its side against the inventory, holding them in its mouth."""
import math
from PIL import Image

W, H = 54, 170
GREY = [(55, 55, 55), (85, 85, 85), (112, 112, 112), (139, 139, 139), (168, 168, 168), (198, 198, 198), (222, 222, 222), (255, 255, 255)]
MAW = [(26, 12, 16), (44, 18, 24), (66, 28, 34)]
TOOTH = [(150, 138, 112), (204, 194, 166), (236, 230, 208)]
EYE = [(20, 14, 12), (196, 150, 52), (246, 214, 120)]
img = Image.new('RGBA', (W, H))


def edge(y):
    """How far the face comes out at this height: full at the eyes, less at the crown and the chin of it."""
    t = abs(y - (H - 1) / 2) / ((H - 1) / 2)
    return 33 + 20 * math.sqrt(max(0, 1 - max(0, (t - 0.42) / 0.58) ** 2.2))


def bump(x, y, cx, cy, rx, ry):
    return max(0, 1 - ((x - cx) / rx) ** 2 - ((y - cy) / ry) ** 2)


def height(x, y):
    """The face as a thing with a front to it, to be lit from the upper left as the game's own panels are."""
    mid = (H - 1) / 2
    h = 3 * bump(x, y, 24, mid, 34, 110) + 2.4 * bump(x, y, 36, mid, 9, 15) + 1.6 * bump(x, y, 40, mid, 8, 9)
    for e in (mid - 40, mid + 40):
        h += 1.8 * bump(x, y, 49, e, 5, 24) - 2.2 * bump(x, y, 42, e, 7, 17)
    h += 2.0 * bump(x, y, 29, mid, 4, 90) + 2.0 * bump(x, y, 4, mid, 5, 90)
    return h


for y in range(H):
    r = edge(y)
    for x in range(W):
        if x > r or (x < 2 and (y < 2 or y >= H - 2) and x + min(y, H - 1 - y) < 2): continue
        if x == 0 or y == 0 or y == H - 1 or x > r - 1 or edge(min(H - 1, y + 1)) < x or edge(max(0, y - 1)) < x: img.putpixel((x, y), (0, 0, 0, 255)); continue
        light = (height(x + 1, y) - height(x - 1, y)) * 1.1 + (height(x, y + 1) - height(x, y - 1)) * 2.2
        i = 5 + light * 1.5
        if x == 1 or y == 1: i = max(i, 7)
        if x > r - 3 or y >= H - 3: i = min(i, 1.6)
        img.putpixel((x, y), GREY[max(1, min(7, round(i)))] + (255,))
# The mouth, open from top to bottom, and its teeth from either side between one place and the next.
for y in range(2, H - 2):
    for x in range(4, 29):
        t = min(y - 2, H - 3 - y)
        if t < 4 and (x < 4 + 5 - t or x > 28 - 5 + t): continue
        img.putpixel((x, y), MAW[2 if x in (4, 28) or t == 0 else 1 if x in (5, 27) or t == 1 else 0] + (255,))
for k in range(9):
    for j, (at, long) in enumerate(((5, 2), (11, 3))):
        y0 = 4 + 18 * k + at - 2
        for side in (0, 1):
            n = long + (1 if (k * 7 + j * 3 + side * 5) % 4 == 0 else 0)
            if (k, j, side) in ((2, 1, 1), (6, 0, 0)): continue  # it's lost a couple
            for y in range(y0, y0 + 5):
                for d in range(n):
                    if d == n - 1 and y in (y0, y0 + 4): continue
                    img.putpixel((4 + d if side == 0 else 28 - d, y), TOOTH[2 if y == y0 + 1 else 0 if y == y0 + 4 else 1] + (255,))
# Its eyes are open. That's how you know that it's looking.
for e in (H // 2 - 40, H // 2 + 39):
    for dy in range(-9, 10):
        w = 3.4 * math.sqrt(max(0, 1 - (dy / 9.4) ** 2))
        for x in range(38, 47):
            d = x - 42
            if abs(d) > w + 1: continue
            c = GREY[0] if abs(d) > w else EYE[0]
            if abs(d) <= w and math.hypot(d, dy) < 3.1: c = EYE[1]
            if d in (-1, 0) and abs(dy) < 1: c = EYE[0]
            if abs(d) <= w and (d, dy) == (-1, -2): c = EYE[2]
            img.putpixel((x, e + dy), c + (255,))
img.save('src/main/resources/assets/darktorch/textures/gui/hoard_mouth.png')
