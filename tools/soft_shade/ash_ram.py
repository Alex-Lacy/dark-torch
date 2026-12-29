"""The calmer finish of this skin. tools/draw_ash_ram.py runs it last, over the skin it has just drawn."""
from pathlib import Path
from PIL import Image

source = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/darktorch/textures/entity/gevurah/ash_ram.png'
skin = Image.open(source).convert('RGBA')
alpha = skin.getchannel('A')

# UV origin and dimensions of each cuboid in the source model.
boxes = [(0, 0, 8, 9, 16), (48, 0, 10, 10, 7), (82, 0, 9, 9, 6), (112, 0, 2, 5, 2), (0, 25, 7, 9, 6), (26, 25, 5, 8, 3), (42, 25, 6, 7, 6), (66, 25, 4, 4, 5), (84, 25, 2, 4, 2), (92, 25, 3, 2, 5), (108, 25, 4, 2, 1), (0, 40, 3, 3, 4), (14, 40, 3, 3, 4), (28, 40, 3, 3, 4), (42, 40, 3, 3, 4), (56, 40, 2, 2, 4), (68, 40, 2, 2, 4), (80, 40, 1, 1, 3), (88, 40, 1, 1, 2), (94, 40, 3, 6, 4), (108, 40, 2, 5, 2), (116, 40, 3, 2, 3), (0, 50, 3, 6, 4), (14, 50, 2, 5, 2), (22, 50, 3, 2, 3), (34, 50, 4, 2, 1), (44, 50, 3, 3, 4), (58, 50, 3, 3, 4), (72, 50, 3, 3, 4), (86, 50, 3, 3, 4), (100, 50, 2, 2, 4), (112, 50, 2, 2, 4), (0, 60, 1, 1, 3), (8, 60, 1, 1, 2), (14, 60, 3, 6, 4), (28, 60, 2, 5, 2), (36, 60, 3, 2, 3), (48, 60, 3, 6, 4), (62, 60, 2, 5, 2), (70, 60, 3, 2, 3)]
original = Image.open(source).convert('RGBA')
plan = skin.copy()

# Paint in local face coordinates. The staggered patches are two to
# four texels across, with a slightly brighter crown and shaded rim.
def patch(i,j,seed):
    q = ((i+seed%3+j%2)//3)*71 + ((j+seed%5)//2)*137 + seed*19
    return ((q*q*17 + q*31 + 13)%101)/50 - 1

def tint(rgb,amount):
    return tuple(max(0,min(255,round(c+amount))) for c in rgb[:3])

from PIL import ImageStat
average = {}
for u,v,w,h,d in boxes:
    tile = original.crop((u,v,u+2*(w+d),v+h+d))
    average[u,v] = ImageStat.Stat(tile,tile.getchannel("A")).mean[:3]

def finish():
    for u,v,w,h,d in boxes:
        faces = [(d,0,w,d),(d+w,0,w,d),(0,d,d,h),(d,d,w,h),
                 (d+w,d,d,h),(2*d+w,d,w,h)]
        for face,(sx,sy,W,H) in enumerate(faces):
            for j in range(H):
                for i in range(W):
                    x,y = u+sx+i,v+sy+j
                    r,g,b,a = original.getpixel((x,y))
                    if not a:
                        continue
                    base = plan.getpixel((x,y))[:3]
                    t = (j+0.5)/H
                    seed = u+v*3+face
                    cloud = patch(i,j,seed)*0.75 + patch(i+2,j+1,seed+5)*0.45
                    edge = W>3 and i in (0,W-1)
                    light = (0.5-t)*1.65 if face>=2 else (0.55 if face==0 else -0.55)
                    step = round((light+cloud*0.88-0.38*edge)*1.6)
                    shade = 6*step
                    if v==0 or (v==25 and u in (0,26)):
                        base = (193,187,164) if v==25 and u==26 else (
                            (78,82,83) if u in (48,0) and (v==25 or u==48) else (106,110,108))
                        shade = step*7
                    elif v==25:
                        base = (r,g,b)
                        shade = 0
                    else:
                        base = tuple(round(c*0.63+q*0.37) for c,q in zip((r,g,b),average[u,v]))
                        shade = step*4
                    skin.putpixel((x,y),(*tint(base,shade),a))

finish()
assert skin.getchannel('A').tobytes() == alpha.tobytes()
skin.save(source)
