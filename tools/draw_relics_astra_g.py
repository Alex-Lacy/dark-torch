"""Draw the relics from hand-placed pixels, with light from the upper left."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/item/relic"
STEEL = "151e2b 354559 65798e a2b6c2 e1eff3 fffffb"
BRONZE = "361e19 75381e b86a31 e9a84f ffe39a"
IVORY = "2a2227 68554b a58e78 ddcdb0 fff4d9 fffff3"


def draw(name, palette, rows):
    colors = [(*bytes.fromhex(code), 255) for code in palette.split()]
    image = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows.split()):
        for x, key in enumerate(row):
            if key != ".":
                image.putpixel((x, y), colors[int(key, 24)])
    image.save(OUT / (name + ".png"))


# A motionless meniscus and a single reflected star.
draw("clear_marble", "102e4c 165781 2488aa 51b6cd 92dce6 ace4ec ffffff", """
....0000000000
...033333333310
..0344444444430
.03444444444420
.03444444444420
.02222222222210
.04644444444320
.06665555555320
.05655555555320
.05555555555320
.04555555554320
.04444444444310
.0344444444320
..022333333210
...0111111110
....00000000
""")

# Sleepers project beyond both flanges.
draw("iron_road", STEEL + " 49291c 95532b d69350", """
....00....00
..008700008700
.04444444443330
.03087000087020
0034444444433200
087700....007770
04030......02030
04030......02030
087700....007770
.04440000004420
.03080544307320
..0380400207320
..0440450203330
...08033320770
....000000000
""")


draw("balm_of_gilead", IVORY + " 714625 c89145 f8d982 35411e 75872b b8c84e", """
.
.
....00000000
..004444443300
.04316666661230
.04688884487620
.03445544443320
..012233332210
.04321111111220
04333444433a9900
043333333aba9920
04333332aba99210
02333229aa922210
.01222992222110
..011111111110
...0000000000
""")

# Offset the near shoe to leave the other instep visible.
draw("shoes_of_peace", IVORY + " 47342c 946032 d6a95b", """
.
.000..00
054000430
0401067830
043227048400
0433444034440
0333333333320
0111000000110
.00054000430
...0401067830
...043227048400
...0433444034440
...0433333333320
...0222222222210
...011111111110
....0000000000
""")


draw("shield_of_faith", STEEL + " 8c501f c48a30 e9b543 ffe698", """
......0000
...0005443000
0005444444433000
0444555555443320
0435555555444320
0435555575444320
0435555775544320
0435557755544320
.03555785754320
.03457888744320
..034689864320
...0346964320
....03444320
.....033320
......0120
.......00
""")
