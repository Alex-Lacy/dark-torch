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


def blend(a, b, k):
    return tuple(round(x + (y-x)*max(0, min(1, k))) for x, y in zip(a[:3], b))


def marks():
    """A buff saddle that fades to a white belly, with a fallow deer's rows of white spots in it; a ruff in locks; dark shins. Needs Astra review."""
    saddle = {(0,0): (.95, 0), (52,0): (.75, .12)}
    ruff = [(72,0), (160,0), (18,26)]
    shins = [(216,0), (224,0), (236,0), (244,0)]
    thighs = [(132,0), (146,0), (100,0), (116,0)]
    buff, white, dusk, slate, spine = (188,160,122), (252,250,242), (156,150,146), (78,84,90), (124,98,76)
    for u,v,w,h,d in boxes:
        faces = [(d,0,w,d),(d+w,0,w,d),(0,d,d,h),(d,d,w,h),(d+w,d,d,h),(2*d+w,d,w,h)]
        for face,(sx,sy,W,H) in enumerate(faces):
            for j in range(H):
                for i in range(W):
                    x,y = u+sx+i, v+sy+j
                    r,g,b,a = skin.getpixel((x,y))
                    if not a: continue
                    here = (r,g,b)
                    if (u,v) in saddle:
                        top, foot = saddle[(u,v)]
                        # Uneven where the two colours meet, as a coat is.
                        t = 0 if face == 0 else 1 if face == 1 else min(1, max(0, (j + (i*5 % 3 == 0) - .5)/(H*.62)))
                        here = blend(blend(here, white, .45), buff, (top+(foot-top)*t)*.8)
                        if (u,v) == (0,0):
                            if face == 0 and i in (3,4): here = blend(here, spine, .55)
                            elif face == 0 and i in (1,6) and j % 3 == 1: here = white
                            elif face in (2,4) and (j == 1 and i % 3 == 1 or j == 3 and i % 3 == 2 and i % 9 != 8): here = white
                        elif face == 5 and i == 2: here = blend(here, spine, .4)
                    elif (u,v) in ruff and face != 1:
                        # Locks, each ending at its own length.
                        lock = (i*3 + face*2 + u) % 4
                        here = blend(here, dusk, .55 if lock == 0 else .2) if lock < 2 and j < H-1-(lock == 0) else blend(here, white, .7)
                    elif (u,v) == (172,0):
                        # A buff brow and bridge between pale cheeks.
                        if face == 0 or face == 3 and j < 3 and 0 < i < W-1: here = blend(here, buff, .6)
                    elif (u,v) in thighs:
                        part = (j+.5)/H if face >= 2 else face
                        here = blend(blend(here, white, .3), buff, .5*(1-part))
                    elif (u,v) in shins:
                        part = (j+.5)/H if face >= 2 else face
                        here = blend(here, slate, .15+.75*part)
                    skin.putpixel((x,y), (*here,a))


finish()
marks()
assert skin.getchannel('A').tobytes() == alpha.tobytes()
skin.save(source)
