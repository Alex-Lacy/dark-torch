"""The Backstabber's skin and the order it fades in. A first draft of look A, for Astra to finish. Run from the repository root."""
import random
from PIL import Image

OUT = "src/main/resources/assets/darktorch/textures/entity/chokmah/backstabber"
random.seed(11)
skin, fade = Image.new("RGBA", (64, 64)), Image.new("RGBA", (64, 64))
s, f = skin.load(), fade.load()
CLOTH, FACE, UNDER = [(97, 103, 118), (88, 94, 109), (106, 112, 127)], [(110, 116, 130), (104, 110, 124), (114, 120, 134)], [(33, 36, 47), (38, 41, 53), (29, 31, 41)]
INK, STEEL, EDGE, GRIP = (16, 17, 24), (168, 184, 192), (226, 236, 240), (52, 42, 40)


def dot(x, y, c):
    s[x, y] = (*c, 255)


def box(u, v, w, h, d, top, paint):
    """One box of a model. Its feet end goes first and its head last."""
    def put(x, y, high, c):
        if c is None:
            return
        dot(x, y, c)
        at = 0.2 + 0.72 * (top + high) / 32 + random.uniform(-0.08, 0.08)
        f[x, y] = (255, 255, 255, round(255 * min(0.98, at)))
    for x in range(w):
        for z in range(d):
            put(u + d + x, v + z, 0, paint("top", x, z))
            put(u + d + w + x, v + z, h, paint("under", x, z))
    at = u
    for side, wide in (("right", d), ("front", w), ("left", d), ("back", w)):
        for x in range(wide):
            for y in range(h):
                put(at + x, v + d + y, y, paint(side, x, y))
        at += wide


def head(side, x, y):
    if side == "front":
        if y == 4 and x in (2, 5) or y == 5 and x in (3, 4):
            return INK
        return UNDER[1] if y < 2 or x in (0, 7) else random.choice(FACE)
    return random.choice(UNDER if side == "under" else CLOTH)


def hood(side, x, y):
    if side == "under":
        return None
    if side == "front" and y >= (1 if 2 <= x <= 5 else 2) and 0 < x < 7:
        return None
    c = random.choice(CLOTH)
    return tuple(q + 9 for q in c) if side == "top" or y == 0 else c


def ragged(deep):
    """Torn cloth down from the shoulder, over the dark."""
    def paint(side, x, y):
        torn = deep[(x + {"right": 0, "front": 3, "left": 5, "back": 1}.get(side, 0)) % len(deep)]
        if side == "top" or side != "under" and y < torn:
            return random.choice(CLOTH) if side == "top" or y < torn - 1 else tuple(q - 16 for q in random.choice(CLOTH))
        return random.choice(UNDER)
    return paint


def body(side, x, y):
    if side == "front" and 3 <= x <= 4:
        return random.choice(UNDER)
    return ragged([5, 3, 6, 4, 5, 3])(side, x, y)


box(0, 0, 8, 8, 8, 0, head)
box(32, 0, 8, 8, 8, 0, hood)
box(16, 16, 8, 12, 4, 8, body)
box(40, 16, 4, 12, 4, 8, ragged([4, 5, 3, 4, 3]))
box(0, 16, 4, 12, 4, 20, lambda side, x, y: random.choice(UNDER))


def knife(x0, y0, w, h, c, edge=()):
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            dot(x, y, EDGE if y in edge else c)
            f[x, y] = (255, 255, 255, round(255 * random.uniform(0.04, 0.16)))


# Of its own, last to go and first to come.
knife(0, 32, 10, 5, GRIP)
knife(0, 38, 6, 4, (70, 76, 90))
knife(12, 32, 18, 10, STEEL, (40,))
# Its point, and the notches down its back. Each side of a blade is 8 along by 2 high.
for a, tip in ((12, 0), (21, 7)):
    for i in (tip, *range(2 if tip else 1, 7, 2)):
        s[a + i, 40] = (*((0, 0, 0) if i == tip else (120, 134, 146)), 0 if i == tip else 255)
skin.save(OUT + ".png")
fade.save(OUT + "_fade.png")
