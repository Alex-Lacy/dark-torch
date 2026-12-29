"""Argus's skin, calmed so that only his eyes are bright. Run it from the repository, after the script in tools/creatures/ if that is ever run again."""
import io
import subprocess

from PIL import Image, ImageColor

BASE = 'e78130b4345ad103dd8497d83f1395e7f4eb1f24'  # Where the skins as they first were are kept.
ENTITY = 'src/main/resources/assets/darktorch/textures/entity/'

im = Image.open(io.BytesIO(subprocess.check_output(['git', 'show', f'{BASE}:{ENTITY}binah/argus.png']))).convert('RGBA')
pixels = im.load()


def paint(x, y, tone):
    if pixels[x,y][3]:
        pixels[x,y] = (*ImageColor.getrgb('#'+tone), pixels[x,y][3])


# Follow the existing belt, preserving the torn edge and holes in the skirt.
for start, width in [(8,13),(21,20),(41,13),(54,20)]:
    for u in range(width):
        for v in range(15):
            fold = (u + (v>=10)) % 7
            tone = 'aca593'
            if fold == 0 or v == 0: tone = '8b847a'
            if fold == 1 and 1 <= v < 10: tone = 'ccc5b0'
            if v >= 13 + (u%4==1): tone = '67615b'
            paint(start+u,13+v,tone)

# Broad strips of worn linen, with one light selvage.
for x,y,w,h in [(194,118,50,6),(244,118,58,6),(180,141,82,5)]:
    for u in range(w):
        for v in range(h):
            tone = 'aca593'
            if v == 0: tone = 'ccc5b0'
            if v == h-1: tone = '8b847a'
            paint(x+u,y+v,tone)

im.save(ENTITY + 'binah/argus.png')
