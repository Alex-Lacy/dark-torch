"""The calmer finish of this skin. tools/draw_sin_eater.py runs it last, over the skin it has just drawn."""
from pathlib import Path
from PIL import Image

source = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/darktorch/textures/entity/binah/sin_eater.png'
skin = Image.open(source).convert('RGBA')
alpha = skin.getchannel('A')

# UV origin and dimensions of each cuboid in the source model.
boxes = [(0, 0, 14, 10, 12), (52, 0, 15, 2, 13), (108, 0, 16, 8, 10), (160, 0, 10, 6, 2), (184, 0, 16, 14, 14), (0, 28, 18, 9, 12), (60, 28, 19, 2, 13), (124, 28, 12, 4, 10), (168, 28, 5, 2, 5), (188, 28, 8, 2, 7), (218, 28, 2, 16, 15), (0, 59, 2, 16, 15), (34, 59, 4, 6, 4), (50, 59, 4, 5, 4), (66, 59, 4, 5, 4), (82, 59, 2, 2, 2), (90, 59, 2, 2, 2), (98, 59, 2, 2, 2), (106, 59, 8, 8, 8), (138, 59, 9, 6, 5), (166, 59, 6, 3, 4), (186, 59, 2, 3, 2), (194, 59, 3, 1, 1), (202, 59, 2, 10, 2), (210, 59, 4, 7, 5), (228, 59, 5, 3, 7), (0, 90, 5, 9, 5), (20, 90, 4, 4, 4), (36, 90, 5, 2, 5), (56, 90, 4, 3, 3), (70, 90, 3, 2, 2), (80, 90, 2, 2, 2), (88, 90, 3, 1, 1), (96, 90, 2, 10, 2), (104, 90, 4, 7, 5), (122, 90, 5, 3, 7), (146, 90, 5, 9, 5), (166, 90, 4, 4, 4), (182, 90, 5, 2, 5), (202, 90, 4, 3, 3), (216, 90, 3, 2, 2), (226, 90, 2, 2, 2), (234, 90, 4, 2, 3)]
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
                    # Separate the basket, skin, beard, tunic and cargo.
                    if (v==0 and u==184) or (v==28 and u in (0,60,124)) or (v==59 and u==0) or (v==28 and u==218):
                        base = (116,75,46) if u in (0,184) and v!=59 else (84,52,32)
                        if face>=2 and H>6 and j in (1,H-2):
                            base = (146,99,57)
                        shade = step*7
                    elif v==59 and u in (106,186) or v==90 and u in (56,70,80,202,216,226):
                        base = (208,144,105)
                        if r<100: base,shade = (r,g,b),0
                        elif u==106 and face>=2 and (j>=6 or i in (0,7)):
                            base = (185,122,88)
                    elif v==59 and u in (138,166):
                        base = (209,190,151) if u==138 else (231,211,175)
                        if face>=2 and (j==H-1 or i in (0,W-1)):
                            shade -= 18
                    elif v==0 and u in (0,108) or v==90 and u in (0,20,146,166):
                        base = (43,74,75) if b>=r else (106,70,44)
                    else:
                        base = tuple(round(c*0.52+q*0.48) for c,q in zip((r,g,b),average[u,v]))
                        shade = step*4
                    skin.putpixel((x,y),(*tint(base,shade),a))

finish()
assert skin.getchannel('A').tobytes() == alpha.tobytes()
skin.save(source)
