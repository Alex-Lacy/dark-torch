"""The calmer finish of this skin. tools/draw_grey_skeleton.py runs it last, over the skin it has just drawn."""
from pathlib import Path
from PIL import Image

source = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/darktorch/textures/entity/chokmah/grey_skeleton.png'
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
        # Ivory skull, clean sockets and alternating bone and shadow.
        if x < 32:
            ink = 8 if y < 10 else 7
            if 8 <= x < 16 and y >= 8:
                if tone <= 2: ink = 1
                elif y == 14 and tone == 3: ink = 4
        elif x < 56:
            ink = 8 if tone >= 5 else 2
            if 39 <= x <= 40 and y >= 4: ink = 7
        elif x < 88:
            ink = 6 if y < 12 else 4
        else:
            ink = 8 if tone >= 6 else 2
        skin.putpixel((x,y),(*palette[ink],a))

# UV origin and dimensions of each cuboid in the source model.
boxes = [(0, 0, 8, 8, 8), (32, 0, 8, 12, 4), (56, 0, 2, 12, 2), (64, 0, 2, 12, 2), (72, 0, 2, 12, 2), (80, 0, 2, 12, 2), (88, 0, 3, 2, 2), (98, 0, 1, 4, 1), (102, 0, 2, 1, 1), (108, 0, 1, 4, 1)]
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
                    if u==32 and base[0]>100:
                        base = (181,189,195)
                    elif 56 <= u < 88:
                        # Short shadow at either end, pale shafts and a recessed elbow/knee.
                        centre = abs(j-5.5)
                        value = (84 if face == 1 else 108) if face < 2 else (
                            78 if j in (0,11) else 106 if j in (1,10) else
                            121 if centre < 1 else 146 if centre < 3 else 134)
                        if u in (56,72): value -= 15
                        base = (value,value+8,value+16)
                        shade = round(8*cloud)+(4 if i==0 else -3)
                    elif base[0] < 30:
                        shade = 0
                    skin.putpixel((x,y),(*tint(base,shade),a))

finish()
assert skin.getchannel('A').tobytes() == alpha.tobytes()
skin.save(source)
