"""The Folding Boat, the Full Quiver and the Phoenix Feather, drawn again after a cold read of every relic's picture
found that they looked like a bucket, a carrot and a streak of fire. Run from the repository root with Pillow."""
from pathlib import Path

from PIL import Image, ImageColor

OUT = Path("src/main/resources/assets/darktorch/textures/item/relic")

# Each map is the coloured inside. The outline, one pixel wide, goes round it.
SPRITES = {
    "folding_boat": ("14213d 30487b 528ace 93d9fa eaffff", """
.......4
......443
.....44433
....4444332
.4.444443322.3
.4411111111133
..44443333442
..34333224432
...233244332
....1244331
"""),
    "full_quiver": ("361926 823528 c66131 f8b658 75bcc3 edfff3", """
.......5
....5.55..5
...55.54.55
...54.3..54
...3..3..3
...53333333
...32222221
....311111
....322211
....322211
....322211
....222111
....222111
....333322
"""),
    "phoenix_feather": ("491329 9f2430 e74422 ff8b22 ffda46 fff4bc", """
............43
..........3443
........234432
.......3345321
......23.4532
........452
.....33452332
....23452.22
....1452
....452222
...45111
..45
.43
.3
"""),
}

for name, (palette, pattern) in SPRITES.items():
    colours = [ImageColor.getrgb("#" + c) for c in palette.split()]
    rows = pattern.strip().splitlines()
    left, top = (16 - max(map(len, rows))) // 2, (16 - len(rows)) // 2
    dots = {(x + left, y + top): int(v) for y, row in enumerate(rows) for x, v in enumerate(row) if v != "."}
    im = Image.new("RGBA", (16, 16))
    for x, y in dots:
        for dx, dy in ((0, 1), (1, 0), (-1, 0), (0, -1)):
            im.putpixel((x + dx, y + dy), colours[0])
    for at, v in dots.items():
        im.putpixel(at, colours[v])
    im.save(OUT / f"{name}.png")
