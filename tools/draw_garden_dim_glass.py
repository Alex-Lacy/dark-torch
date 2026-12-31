"""Draws Dusk Glass (the Dark Room spec, section 3): clear, with a thin dark violet line along the top and bottom of its sides, so that a row
of it joins with no bars. In the hand it has all four edges and a glint, or there would be nothing to see. No pixel is half see-through.
First draft by Opus; needs Astra review. Run from the repository root: python3 tools/draw_garden_dim_glass.py
"""
from PIL import Image

OUT = 'src/main/resources/assets/darktorch/textures/block/garden_dim_dusk_glass'
DARK, MID, PALE = (34, 23, 52, 255), (42, 29, 63, 255), (54, 38, 80, 255)
# Lengths that don't divide the side evenly, so the line isn't a row of dashes when panes are joined.
LINE = 'MMDMMMPMMDMMMMDM'
TONE = {'D': DARK, 'M': MID, 'P': PALE}

side, held = Image.new('RGBA', (16, 16)), Image.new('RGBA', (16, 16))
for x, c in enumerate(LINE):
    side.putpixel((x, 0), TONE[c])
    side.putpixel((x, 15), DARK if c != 'P' else MID)
    for at in ((x, 0), (0, x)): held.putpixel(at, (104, 82, 142, 255) if c == 'M' else (80, 60, 112, 255))
    for at in ((x, 15), (15, x)): held.putpixel(at, (70, 52, 100, 255) if c != 'D' else MID)
glint = [(3, 6), (4, 5), (5, 4), (6, 3), (3, 7), (4, 6), (9, 12), (10, 11), (11, 10), (12, 9)]
for at in glint: held.putpixel(at, (170, 146, 214, 255) if at[0] < 7 else (120, 96, 164, 255))
side.save(OUT + '.png')
held.save(OUT + '_held.png')
# With only air above, no top rail: it would cross the Dims' eyes for whoever looks down into a low window.
for x in range(16): side.putpixel((x, 0), (0, 0, 0, 0))
side.save(OUT + '_open.png')
