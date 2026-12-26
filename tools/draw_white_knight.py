"""Paint the nets marked with material comments in WhiteKnightModel."""
from pathlib import Path
import random
import re

from PIL import Image

root = Path(__file__).resolve().parents[1] / "src/main"
model = root / "java/darktorch/client/WhiteKnightModel.java"
out = root / "resources/assets/darktorch/textures/entity/yesod"
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = random.Random(947)
colors = dict(coat="dce5e4", mane="9dbac7", enamel="e9efee", steel="9eb2bf",
              knee="d6e3e6", helmet="edf4f1", gold="cda568", leather="493637",
              glove="635151", strap="34485a", cloth="245068", mail="485764",
              disc="163249", muzzle="b6c6c9", hoof="394857", ear="e4ebe5",
              eye="152534", face="bd795b", nose="d78b68", shaft="e2eef1",
              brow="33566a", gem="a8faff", collar="aabbc4")
gold, dark, white = "ecc47c", "253341", "f6ffff"


def paint(m, u, v, w, h, side):
    for y in range(h):
        for x in range(w):
            col = colors[m]
            light = False
            edge = min(x, w-1-x, y, h-1-y)
            shade = rng.choice([-8, -4, 0, 0, 0, 5, 7])
            if side == "top":
                shade += 12
            elif side == "bottom":
                shade -= 28
            else:
                shade -= 6 * (4*y//h)
                if m in ("steel", "enamel", "helmet", "knee", "collar", "glove"):
                    shade += [14, 0, 0, -7, -10, 10, 16, 0][(x+y//3) % 8]
                    if y == h-1:
                        col = "708999"
                    elif y == 0 or x == 1:
                        col = white
                    elif m == "knee" and (x+y == 6 or x+y == 8) and y > 2:
                        col = "677782"
                    elif m == "glove" and x % 2:
                        col = dark
                if m == "coat" and y > h//2 and rng.randrange(6) == 0:
                    shade -= 14
                if m == "mane":
                    shade += (x*13 % 5-2)*10
                if m == "mail":
                    shade += 14 if (x+y//2) % 2 == y % 2 else -14
                if m in ("strap", "brow", "cloth"):
                    if edge == 0:
                        col = gold
                    elif m == "cloth":
                        shade += (x%4)*6
                        if y == h-3-abs(x%6-3) or (x%6 == 3 and y == 5):
                            col = "90cdd6"
                if m == "shaft" and (x+y//2) % 6 in (0, 1):
                    col = "3a7388" if y % 12 else gold
                if m == "gold":
                    shade += 27 if y == 0 else -12
                if m == "ear" and side == "front" and y in range(1,5):
                    col = "b08c82"
                if m == "eye" and y == 1 and x in (1,2):
                    col, light = "afffff", True
                if m == "muzzle" and side == "front" and x in (1,6) and y in (4,5):
                    col = dark
                if m == "face" and side == "front":
                    if y == 4:
                        col = dark if x in (2,5) else "864833"
                    if y >= 6:
                        col = "61514a" if y == 6 or x in (0,7) else "9d9085"
                    if y == 7 and x in (3,4):
                        col = dark
            if m == "gem":
                light = True
            if m == "disc":
                if side not in ("front", "back"):
                    continue
                r = (x-8.5)**2 + (y-8.5)**2
                if r > 81:
                    continue
                if r > 61:
                    col = gold if r < 74 else "9b744b"
                elif r < 39 and side == "front":
                    col, light = ("cbe8ef" if (x-6)**2+(y-10)**2 < 5 else white), True
                    shade = 0
                elif r < 10 and side == "back":
                    col = colors["leather"]
            pixel = tuple(max(0, min(255, c+shade)) for c in bytes.fromhex(col)) + (255,)
            skin.putpixel((u+x, v+y), pixel)
            if light:
                glow.putpixel((u+x, v+y), pixel)


for line in model.read_text().splitlines():
    if ".texOffs(" not in line:
        continue
    code, material = line.split("//")
    u, v, _, _, _, w, h, d = map(lambda s: int(float(s)), re.findall(r"-?[\d.]+(?=F|,|\))", code))
    paint(material.strip(), u+d, v, w, d, "top")
    paint(material.strip(), u+d+w, v, w, d, "bottom")
    for offset, width, name in [(0,d,"right"), (d,w,"front"), (d+w,d,"left"), (2*d+w,w,"back")]:
        paint(material.strip(), u+offset, v+d, width, h, name)

skin.save(out / "white_knight.png")
glow.save(out / "white_knight_glow.png")
