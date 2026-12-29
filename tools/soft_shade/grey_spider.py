"""The calmer finish of this skin. tools/draw_grey_spider.py runs it last, over the skin it has just drawn."""
from pathlib import Path
from PIL import Image

source = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/darktorch/textures/entity/chokmah/grey_spider.png'
skin = Image.open(source).convert('RGBA')
palette = {1:(11,14,19),2:(23,27,34),3:(40,45,53),4:(57,63,72),
           5:(77,84,94),6:(100,108,118),7:(127,135,144),8:(162,169,176),9:(199,205,209)}
alpha = skin.getchannel('A')
for y in range(skin.height):
    for x in range(skin.width):
        r,g,b,a = skin.getpixel((x,y))
        if not a:
            continue
        # Indices follow the original cool grey ramp, darkest first.
        ramp = [11,23,40,57,77,100,127,162,199,241]
        tone = ramp.index(r)+1
        ink = 4
        # Keep the ring of eyes, repeat its light value at each leg joint.
        legs = [(0,20),(36,20),(72,20),(0,24),(50,24),(86,24),(0,31),(36,31)]
        if y < 20:
            ink = 5 if x < 32 else 3
            if 8 <= x < 16 and 8 <= y < 16:
                if tone == 1: ink = 1
                if tone == 7: ink = 9
            if x >= 56 and tone >= 6: ink = 5
        else:
            ink = 5 if tone >= 7 else 3
            for j,(u,v) in enumerate(legs):
                if u <= x < u+36 and v <= y < v+4:
                    s = (x-u-2)%18
                    if y-v < 2: s = (x-u-2)%16
                    elif x-u >= 18: s = 15-s
                    if j < 4: s = 15-s
                    ink = 7 if 10 <= s <= 12 else 3
        skin.putpixel((x,y),(*palette[ink],a))

# UV origin and dimensions of each cuboid in the source model.
boxes = [(0, 0, 8, 8, 8), (32, 0, 6, 6, 6), (56, 0, 10, 8, 12), (0, 20, 16, 2, 2), (36, 20, 16, 2, 2), (72, 20, 16, 2, 2), (0, 24, 16, 2, 2), (36, 24, 2, 5, 2), (44, 24, 2, 1, 1), (50, 24, 16, 2, 2), (86, 24, 16, 2, 2), (0, 31, 16, 2, 2), (36, 31, 16, 2, 2), (72, 31, 2, 5, 2), (80, 31, 2, 1, 1)]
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
                    if w==16:
                        # The back strip runs in reverse. Mirror the other four legs.
                        pos = 15-i if face==5 else 0 if face==2 else 15 if face==4 else i
                        if u in (0,36,72) and v==20 or (u,v)==(0,24):
                            pos = 15-pos
                        value = 73 - 9*(pos//3)
                        base = (value,value+6,value+14)
                        shade = round(cloud*5)+(4 if face==0 else -4 if face==1 else 0)
                    elif u==56 and v==0:
                        base = (44,50,59)
                    elif base[0] in (11,199):
                        shade = 0
                    skin.putpixel((x,y),(*tint(base,shade),a))

finish()
assert skin.getchannel('A').tobytes() == alpha.tobytes()
skin.save(source)
