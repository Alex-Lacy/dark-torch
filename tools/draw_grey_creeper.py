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
                if n >= 0:
                    skin.putpixel(p, ImageColor.getrgb(palette[min(9, n)]))
                if rows and n == 9:
                    glow.putpixel(p, ImageColor.getrgb(palette[9]))


# head
stone(0, 0, 8, 8, 8, 4,
      ("56544565",
       "44354344",
       "30044003",
       "20033002",
       "43100134",
       "31000013",
       "40000004",
       "30133103"))
# body
stone(32, 0, 8, 12, 4, 3,
      ("44233245",
       "35422454",
       "42511443",
       "34201432",
       "43210423",
       "32340134",
       "34211354",
       "32103443",
       "21013424",
       "32124432",
       "43343353",
       "23432432"))
# right_hind_leg
stone(56, 0, 4, 6, 4, 3,
      ("5455",
       "4534",
       "3344",
       "2223",
       "1212",
       "1010"))
# right_front_leg
stone(72, 0, 4, 6, 4, 3,
      ("5455",
       "4534",
       "3344",
       "2223",
       "1212",
       "1010"))
# left_hind_leg
stone(88, 0, 4, 6, 4, 3,
      ("5455",
       "4534",
       "3344",
       "2223",
       "1212",
       "1010"))
# left_front_leg
stone(104, 0, 4, 6, 4, 3,
      ("5455",
       "4534",
       "3344",
       "2223",
       "1212",
       "1010"))
# stem
stone(120, 0, 2, 2, 2, 2,
      ("43",
       "21"))
# fray_right
stone(0, 16, 1, 3, 1, 3,
      ("8",
       "4",
       "2"))
# wick
stone(4, 16, 1, 4, 1, 3,
      ("9",
       "7",
       "3",
       "2"))
# fray_left
stone(8, 16, 1, 2, 1, 3,
      ("7",
       "3"))

skin.save(OUT / "grey_creeper.png")
glow.save(OUT / "grey_creeper_glow.png")

# The calmer finish goes on last.
import runpy
runpy.run_path(str(__import__("pathlib").Path(__file__).with_name("soft_shade") / "grey_creeper.py"))
