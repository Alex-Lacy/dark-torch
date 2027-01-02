"""Paint the soot scales and singed edges of a lamp eater."""
from pathlib import Path

from PIL import Image, ImageDraw

folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/malkuth"
folder.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (32, 32))
glow = Image.new("RGBA", skin.size)
draw = ImageDraw.Draw(skin)
draw.rectangle((0, 0, 9, 4), "#201817")
draw.line((4, 0, 4, 3), fill="#382c27")
draw.rectangle((12, 0, 17, 1), "#372924")
draw.line((13, 0, 14, 0), fill="#594034")
draw.rectangle((20, 0, 23, 1), "#2b201d")
draw.rectangle((26, 0, 31, 2), "#51392c")
draw.line((28, 0, 29, 0), fill="#bb8251")

# The underside of each wing runs backwards in V.
palette = ["#1b1718", "#292021", "#382c2a", "#4b3830", "#79523c", "#ac7854", "#dfb486"]
for v, rows in [(8, ("12345", "01236", "1235.")), (14, ("123", "235", "46."))]:
    draw.line((0, v + 3, 5 + 2 * len(rows[0]), v + 3), fill="#332421")
    for y, row in enumerate(rows):
        for x, scale in enumerate(row):
            if scale == ".":
                continue
            for uv in [(3 + x, v + y), (3 + len(row) + x, v + 2 - y)]:
                draw.point(uv, fill=palette[int(scale)])
                if scale == "6":
                    glow.putpixel(uv, (176, 113, 67, 255))

skin.save(folder / "lantern_moth.png")
glow.save(folder / "lantern_moth_glow.png")
