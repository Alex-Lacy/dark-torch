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
      ("55546777",
       "45416776",
       "33205766",
       "10012666",
       "42441665",
       "34541665",
       "21000565",
       "33221554"),
      ("56676776",
       "45556766",
       "34445656",
       "33441655",
       "44321665",
       "33413655",
       "33315544",
       "23224434"))
# body
stone(32, 0, 8, 12, 4, 3,
      ("43211777",
       "54321676",
       "35441666",
       "23420565",
       "34331655",
       "33241555",
       "22321535",
       "32221324",
       "21221223",
       "22112122",
       "11221211",
       "12111112"))
# right_arm
stone(56, 0, 4, 12, 4, 3,
      ("5444",
       "4343",
       "3323",
       "2322",
       "1212",
       "4543",
       "3443",
       "3334",
       "2323",
       "3434",
       "3232",
       "2121"))
# right_leg
stone(72, 0, 4, 12, 4, 2,
      ("3232",
       "2322",
       "1223",
       "2322",
       "2121",
       "3232",
       "2332",
       "2212",
       "1222",
       "1112",
       "2222",
       "1111"))
# left_arm
stone(88, 0, 4, 12, 4, 5,
      ("7778",
       "6767",
       "6667",
       "5656",
       "4556",
       "3455",
       "2345",
       "3445",
       "2324",
       "2323",
       "1223",
       "1122"))
# left_leg
stone(104, 0, 4, 12, 4, 2,
      ("3232",
       "2322",
       "1223",
       "2322",
       "2121",
       "3232",
       "2332",
       "2212",
       "1222",
       "1112",
       "2222",
       "1111"))
# cast
stone(0, 16, 2, 4, 5, 6)
# runoff
stone(14, 16, 1, 4, 1, 6,
      ("7",
       "6",
       "5",
       "8"))
# bead
stone(18, 16, 1, 2, 1, 6)
# shoulder
stone(22, 16, 2, 4, 3, 6)
# peel
stone(32, 16, 1, 5, 2, 5)

skin.save(OUT / "grey_zombie.png")
glow.save(OUT / "grey_zombie_glow.png")

# The calmer finish goes on last.
import runpy
runpy.run_path(str(__import__("pathlib").Path(__file__).with_name("soft_shade") / "grey_zombie.py"))
