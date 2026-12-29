"""Paint the stone skin. Front patterns run from the creature's right to left."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
skin = Image.new("RGBA", (128, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(71)
palette = ["#0b0e13", "#171b22", "#282d35", "#393f48", "#4d545e",
           "#646c76", "#7f8790", "#a2a9b0", "#c7cdd1", "#f1f4f4"]


def stone(u, v, w, h, d, tone, front=(), back=()):
    # Broken planes with a pale lip and a darker underside.
    for x0, y0, width, height, light, rows in (
        (u+d, v, w, d, 1, ()), (u+d+w, v, w, d, -1, ()),
        (u, v+d, d, h, 0, ()), (u+d, v+d, w, h, 0, front),
        (u+d+w, v+d, d, h, 0, ()), (u+2*d+w, v+d, w, h, 0, back)
    ):
        for y in range(height):
            for x in range(width):
                p = (x0+x, y0+y)
                n = tone + light + rng.choice([-1, 0, 0, 0, 1])
                if y == 0 or x == 0 and y < height//2:
                    n += 1
                elif y == height-1:
                    n -= 1
                if rows:
                    n = int(rows[y][x])
                if not rows:
                    n = min(n, 8)
                # Cut through both sides of the rib cage between the ribs.
                if (u, v) == (32, 0) and height == h and y in (4, 6, 8, 9):
                    if not rows or x not in (3, 4):
                        continue
                if n >= 0:
                    skin.putpixel(p, ImageColor.getrgb(palette[min(9, n)]))
                if rows and n == 9:
                    glow.putpixel(p, ImageColor.getrgb(palette[9]))


# head
stone(0, 0, 8, 8, 8, 5,
      ("67776676",
       "56666555",
       "44455444",
       "10044001",
       "00033000",
       "35400543",
       "62266226",
       "45454544"))
# body
stone(32, 0, 8, 12, 4, 3,
      ("76544567",
       "14677641",
       "51055015",
       "65566556",
       "10044001",
       "66555566",
       "10044001",
       "55544555",
       "10044001",
       "00055000",
       "24566542",
       "65322356"),
      ("67755776",
       "45677654",
       "11066011",
       "65566556",
       "10055001",
       "66566566",
       "10055001",
       "55566555",
       "10044001",
       "00055000",
       "24566542",
       "65322356"))
# right_arm
stone(56, 0, 2, 12, 2, 5,
      ("76",
       "65",
       "54",
       "54",
       "44",
       "32",
       "65",
       "45",
       "54",
       "44",
       "32",
       "55"))
# right_leg
stone(64, 0, 2, 12, 2, 4,
      ("55",
       "45",
       "44",
       "43",
       "32",
       "66",
       "53",
       "44",
       "34",
       "33",
       "22",
       "55"))
# left_arm
stone(72, 0, 2, 12, 2, 5,
      ("76",
       "65",
       "54",
       "54",
       "44",
       "32",
       "65",
       "45",
       "54",
       "44",
       "32",
       "55"))
# left_leg
stone(80, 0, 2, 12, 2, 4,
      ("55",
       "45",
       "44",
       "43",
       "32",
       "66",
       "53",
       "44",
       "34",
       "33",
       "22",
       "55"))
# arch
stone(88, 0, 3, 2, 2, 6)
# crook
stone(98, 0, 1, 4, 1, 6)
# tip
stone(102, 0, 2, 1, 1, 7)
# pendant
stone(108, 0, 1, 4, 1, 3,
      ("2",
       "4",
       "2",
       "8"))

skin.save(OUT / "grey_skeleton.png")
glow.save(OUT / "grey_skeleton_glow.png")

# The calmer finish goes on last.
import runpy
runpy.run_path(str(__import__("pathlib").Path(__file__).with_name("soft_shade") / "grey_skeleton.py"))
