"""The calmer finish of this skin. tools/draw_bramble_husk.py runs it last, over the skin it has just drawn."""
from pathlib import Path
from PIL import Image

source = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/darktorch/textures/entity/netzach/bramble_husk.png'
skin = Image.open(source).convert('RGBA')
alpha = skin.getchannel('A')

# UV origin and dimensions of each cuboid in the source model.
boxes = [(0, 0, 8, 8, 8), (32, 16, 8, 12, 4), (0, 16, 4, 12, 4), (0, 32, 4, 12, 4), (16, 16, 4, 12, 4), (16, 32, 4, 12, 4), (0, 48, 5, 1, 1), (12, 48, 1, 2, 1), (16, 48, 1, 4, 1), (20, 48, 1, 3, 1), (24, 48, 2, 2, 2)]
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
                    # Preserve the bud, eye sockets, runner and exposed bone.
                    if r>g+30 or r<=14 or v==48:
                        base,shade = (r,g,b),0
                    elif r==30:
                        base,shade = (34,38,21),step*2
                    elif r>=137:
                        base = (147,144,104)
                    elif v==0:
                        base = (91,94,63)
                    elif v==32:
                        base = (59,63,43)
                    else:
                        base = (80,85,54)
                    shade = round(shade*0.78)
                    skin.putpixel((x,y),(*tint(base,shade),a))

finish()
assert skin.getchannel('A').tobytes() == alpha.tobytes()
skin.save(source)
