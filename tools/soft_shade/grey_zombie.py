"""The calmer finish of this skin. tools/draw_grey_zombie.py runs it last, over the skin it has just drawn."""
from pathlib import Path
from PIL import Image

source = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/darktorch/textures/entity/chokmah/grey_zombie.png'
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
        # Continue the split face down the two shoulders.
        if y < 16 and x < 32:
            ink = 7 if 12 <= x < 28 else 4
            if 8 <= x < 16 and y >= 8:
                ink = 7 if tone >= 6 else (1 if tone <= 2 else 4)
        elif y < 16 and x < 56:
            ink = 5 if 40 <= x < 52 else 3
            if y >= 13: ink = 2
        elif y < 16:
            if x < 72: ink = 3 if y < 12 else 4
            elif 88 <= x < 104: ink = 7 if y < 9 else 5
            else: ink = 3 if y < 14 else 1
        else:
            ink = 7 if tone >= 6 else 4
        skin.putpixel((x,y),(*palette[ink],a))

# UV origin and dimensions of each cuboid in the source model.
boxes = [(0, 0, 8, 8, 8), (32, 0, 8, 12, 4), (56, 0, 4, 12, 4), (72, 0, 4, 12, 4), (88, 0, 4, 12, 4), (104, 0, 4, 12, 4), (0, 16, 2, 4, 5), (14, 16, 1, 4, 1), (18, 16, 1, 2, 1), (22, 16, 2, 4, 3), (32, 16, 1, 5, 2)]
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
                    # Keep the split on the same side. Cut a square eye and a low mouth.
                    if u == 0 and v == 0 and face == 3:
                        if i < 4:
                            base = (72,78,86)
                            if (j==3 and i in (1,2)) or (j==6 and 1<=i<=3):
                                base,shade = (10,13,19),0
                        elif i==4 and j!=6:
                            base = (105,112,120) if j in (2,3,4) else (127,135,144)
                        elif (j==6 and i==4):
                            base,shade = (10,13,19),0
                    elif v == 0 and u >= 32:
                        cloth = (64,75,86)
                        pants = (35,39,51)
                        if u == 32:
                            hem = [10,11,11,10,9,10,11,10]
                            base = pants if face==1 or (face>=2 and j>=hem[i%8]) else cloth
                            if face>=2 and j<3 and (face==4 or (face==3 and i>=5) or (face==5 and i<3)):
                                base = (118,126,135)
                        elif u in (72,104):
                            base = (22,26,32) if face==1 or (face>=2 and j>=10) else pants
                        else:
                            sleeve = face==0 or (face>=2 and j<4+(i%3==0))
                            base = ((126,134,143) if u==88 else cloth) if sleeve else (
                                (95,102,110) if u==88 else (51,55,61))
                        shade = max(-1,min(1,step))*8
                    skin.putpixel((x,y),(*tint(base,shade),a))

finish()
assert skin.getchannel('A').tobytes() == alpha.tobytes()
skin.save(source)
