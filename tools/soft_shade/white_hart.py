"""The calmer finish of this skin. tools/draw_white_hart.py runs it last, over the skin it has just drawn."""
from pathlib import Path
from PIL import Image

source = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/darktorch/textures/entity/chesed/white_hart.png'
skin = Image.open(source).convert('RGBA')
alpha = skin.getchannel('A')

# UV origin and dimensions of each cuboid in the source model.
boxes = [(0, 0, 8, 8, 18), (72, 0, 7, 10, 7), (18, 26, 3, 5, 2), (52, 0, 5, 13, 5), (160, 0, 4, 10, 2), (172, 0, 6, 6, 6), (0, 26, 4, 3, 5), (120, 26, 4, 2, 1), (52, 26, 2, 4, 1), (196, 0, 2, 8, 2), (212, 0, 1, 8, 1), (36, 26, 1, 5, 1), (28, 26, 1, 6, 1), (40, 26, 1, 5, 1), (58, 26, 1, 4, 1), (112, 26, 1, 3, 1), (132, 0, 3, 9, 4), (216, 0, 2, 7, 2), (62, 26, 2, 2, 3), (100, 0, 3, 9, 5), (224, 0, 2, 7, 2), (72, 26, 2, 2, 3), (82, 26, 2, 4, 1), (204, 0, 2, 8, 2), (232, 0, 1, 8, 1), (44, 26, 1, 5, 1), (32, 26, 1, 6, 1), (48, 26, 1, 5, 1), (88, 26, 1, 4, 1), (116, 26, 1, 3, 1), (146, 0, 3, 9, 4), (236, 0, 2, 7, 2), (92, 26, 2, 2, 3), (116, 0, 3, 9, 5), (244, 0, 2, 7, 2), (102, 26, 2, 2, 3)]
original = Image.open(source).convert('RGBA')
plan = skin.copy()

# Paint in local face coordinates. The staggered patches are two to
# four texels across, with a slightly brighter crown and shaded rim.
def patch(i,j,seed):
    q = ((i+seed%3+j%2)//3)*71 + ((j+seed%5)//2)*137 + seed*19
    return ((q*q*17 + q*31 + 13)%101)/50 - 1

def tint(rgb,amount):
    return tuple(max(0,min(255,round(c+amount))) for c in rgb[:3])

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
                    if (v==0 and (u<196 or u in (216,224,236,244))) or (v==26 and u in (0,18)):
                        if min(r,g,b)>135:
                            base = (234,240,236)
                            shade = step*6
                            if face>=2 and t>0.74:
                                shade -= 10 if t<0.9 else 17
                        else:
                            base,shade = (r,g,b),0
                    else:
                        base,shade = (r,g,b),0
                    skin.putpixel((x,y),(*tint(base,shade),a))

finish()
assert skin.getchannel('A').tobytes() == alpha.tobytes()
skin.save(source)
