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
stone(0, 0, 8, 8, 8, 3,
      ("55433455",
       "43522534",
       "34200243",
       "42066024",
       "30600603",
       "40000004",
       "20600602",
       "32066023"))
# body0
stone(32, 0, 6, 6, 6, 2)
# body1
stone(56, 0, 10, 8, 12, 3,
      ("5544334455",
       "3455335543",
       "2344554432",
       "2233443322",
       "1222332221",
       "2112222112",
       "2211111122",
       "1111111111"),
      ("6544334456",
       "3456226543",
       "2245665422",
       "1224554221",
       "2312442132",
       "3421221243",
       "2232112322",
       "1111221111"))
# right_hind_leg
stone(0, 20, 16, 2, 2, 3,
      ("1233456733454332",
       "1122344522333221"))
# right_middle_hind_leg
stone(36, 20, 16, 2, 2, 3,
      ("1233456733454332",
       "1122344522333221"))
# right_middle_front_leg
stone(72, 20, 16, 2, 2, 3,
      ("1233456733454332",
       "1122344522333221"))
# right_front_leg
stone(0, 24, 16, 2, 2, 3,
      ("1233456733454332",
       "1122344522333221"))
# right_mandible
stone(36, 24, 2, 5, 2, 5,
      ("65",
       "76",
       "65",
       "54",
       "43"))
# right_fang
stone(44, 24, 2, 1, 1, 7)
# left_hind_leg
stone(50, 24, 16, 2, 2, 3,
      ("2334543376543321",
       "1223332254432211"))
# left_middle_hind_leg
stone(86, 24, 16, 2, 2, 3,
      ("2334543376543321",
       "1223332254432211"))
# left_middle_front_leg
stone(0, 31, 16, 2, 2, 3,
      ("2334543376543321",
       "1223332254432211"))
# left_front_leg
stone(36, 31, 16, 2, 2, 3,
      ("2334543376543321",
       "1223332254432211"))
# left_mandible
stone(72, 31, 2, 5, 2, 5,
      ("65",
       "76",
       "65",
       "54",
       "43"))
# left_fang
stone(80, 31, 2, 1, 1, 7)

skin.save(OUT / "grey_spider.png")
glow.save(OUT / "grey_spider_glow.png")

# The calmer finish goes on last.
import runpy
runpy.run_path(str(__import__("pathlib").Path(__file__).with_name("soft_shade") / "grey_spider.py"))
