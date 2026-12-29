"""One of the Two Who Call, his fleece in locks and his stone apart from his hand. Run it from the repository, after the script in tools/creatures/ if that is ever run again."""
import io
import subprocess

from PIL import Image, ImageColor

BASE = 'e78130b4345ad103dd8497d83f1395e7f4eb1f24'  # Where the skins as they first were are kept.
ENTITY = 'src/main/resources/assets/darktorch/textures/entity/'

im = Image.open(io.BytesIO(subprocess.check_output(['git', 'show', f'{BASE}:{ENTITY}malkuth/caller_pale.png']))).convert('RGBA')
pixels = im.load()


def paint(x, y, tone):
    if pixels[x,y][3]:
        pixels[x,y] = (*ImageColor.getrgb('#'+tone), pixels[x,y][3])


# Keep face, horns, hands and hooves. Group the fleece into stepped locks.
shadow, body, light, tip = '71614e a3947a c3b597 ddd2b8'.split()
for x,y,w,h,d in [(24, 26, 17, 8, 12), (158, 0, 22, 10, 11), (192, 26, 9, 10, 9), (118, 0, 11, 15, 9), (224, 0, 6, 15, 6), (124, 47, 7, 8, 7), (228, 26, 5, 12, 5), (0, 66, 6, 9, 5), (82, 26, 7, 12, 8), (152, 47, 5, 10, 5), (0, 26, 6, 15, 6), (172, 47, 7, 8, 7), (84, 47, 5, 12, 5), (22, 66, 6, 9, 5), (112, 26, 7, 12, 8), (200, 47, 5, 10, 5)]:
    start = x
    for width in (d,w,d,w):
        for u in range(width):
            lock = (0,1,1,2,2,0,0)[u%7]
            for v in range(h):
                tone = body
                if v < 1+lock: tone = light
                if v == 0 and lock == 2: tone = tip
                if v >= h-3+lock: tone = shadow
                paint(start+u,y+d+v,tone)
        start += width
# Stone gets a chipped light rim and one shadow plane.
for u in range(54):
    for v in range(13):
        tone = '524d48'
        if v < 1+(u%13 in (3,4,5)): tone = '69635c'
        if v >= 10+(u%9<5): tone = '3d3936'
        paint(u,13+v,tone)

im.save(ENTITY + 'malkuth/caller_pale.png')
