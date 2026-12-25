"""Draws the Divine Wings' inventory sprite to match what they look like on the back (client/AngelGearLayer): two fans of
light, white along the arch of the wing and burning down to gold at the tips of long, separate feathers.

Run from the repository root: python3 tools/draw_divine_wings.py
"""
from PIL import Image

OUT = 'src/main/resources/assets/darktorch/textures/item/divine_wings.png'
COLOURS = dict(zip('012345', (tuple(bytes.fromhex(c)) for c in '6b3a12 b8681e eca03a ffcb62 ffe9a6 fffbea'.split())))
# The left wing, from its tip in to the spine; the right one mirrors it.
WING = """
..0000..
.055550.
05555540
05555555
05545554
04535454
04435354
0342434.
0342330.
0231320.
0230220.
0120210.
0110100.
.010.0..
..0.....
........
"""

im = Image.new('RGBA', (16, 16))
for y, row in enumerate(WING.split()):
    for x, ch in enumerate(row):
        if ch != '.':
            for at in (x, 15 - x):
                im.putpixel((at, y), (*COLOURS[ch], 255))
im.save(OUT)
