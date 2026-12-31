"""The calmer finish of this skin. tools/draw_unicorn.py runs it last, over the skin it has just drawn."""
from pathlib import Path
from PIL import Image

source = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/darktorch/textures/entity/chesed/unicorn.png'
skin = Image.open(source).convert('RGBA')
alpha = skin.getchannel('A')
for y in range(skin.height):
    for x in range(skin.width):
        r,g,b,a = skin.getpixel((x,y))
        if not a:
            continue
        # Broad pearl coat, blue-grey belly and dark stockings.
        if y < 23:
            depth = y - (14 if x < 44 else 9)
            colour = (202,213,202) if depth < 6 else (146,161,160)
        elif y < 42 and x < 84:
            colour = (202,213,202) if x >= 20 else (146,161,160)
        elif 42 <= y < 57 and x < 50:
            if abs(r-b) > 40 or r < 65: continue
            colour = (232,234,214) if 10 <= x <= 11 else (202,213,202)
        elif 42 <= y < 57 and 86 <= x < 113: continue
        elif (57 <= y < 74 and 80 <= x < 98) or (74 <= y < 92 and 20 <= x < 44) or (92 <= y < 110 and (12 <= x < 30 or 72 <= x < 96)):
            colour = (202,213,202) if y < (68 if y < 74 else 87 if y < 92 else 105) else (146,161,160)
        elif y >= 57:
            colour = (35,51,64) if (y < 74 and x >= 108) or (74 <= y < 92 and 66 <= x < 78) or (92 <= y < 110 and 40 <= x < 52) or y >= 110 else (70,91,103)
        elif r >= 110:
            colour = (146,161,160) if r < 170 else (202,213,202)
        else:
            colour = (35,51,64) if r < 60 else (70,91,103)
        skin.putpixel((x,y),(*colour,a))

# UV origin and dimensions of each cuboid in the source model.
boxes = [(0, 0, 8, 9, 14), (44, 0, 10, 11, 9), (82, 0, 11, 10, 9), (0, 23, 6, 10, 4), (20, 23, 4, 3, 2), (32, 23, 7, 11, 8), (62, 23, 5, 8, 6), (84, 23, 4, 14, 3), (98, 23, 3, 9, 4), (112, 23, 2, 7, 3), (0, 42, 6, 7, 8), (28, 42, 5, 5, 6), (50, 42, 4, 4, 4), (66, 42, 3, 4, 3), (78, 42, 2, 4, 2), (86, 42, 3, 5, 3), (98, 42, 2, 7, 2), (106, 42, 1, 6, 1), (110, 42, 3, 6, 3), (0, 57, 2, 9, 2), (8, 57, 2, 7, 2), (16, 57, 4, 7, 4), (32, 57, 3, 4, 3), (44, 57, 2, 8, 3), (54, 57, 1, 4, 2), (60, 57, 2, 6, 2), (68, 57, 2, 1, 4), (80, 57, 4, 12, 5), (98, 57, 2, 9, 3), (108, 57, 3, 3, 3), (0, 74, 1, 2, 4), (10, 74, 1, 2, 4), (20, 74, 5, 11, 7), (44, 74, 3, 8, 4), (58, 74, 2, 5, 2), (66, 74, 3, 3, 3), (78, 74, 1, 2, 4), (88, 74, 1, 2, 4), (98, 74, 2, 8, 3), (108, 74, 1, 4, 2), (114, 74, 2, 6, 2), (0, 92, 2, 1, 4), (12, 92, 4, 12, 5), (30, 92, 2, 9, 3), (40, 92, 3, 3, 3), (52, 92, 1, 2, 4), (62, 92, 1, 2, 4), (72, 92, 5, 11, 7), (96, 92, 3, 8, 4), (110, 92, 2, 5, 2), (0, 110, 3, 3, 3), (12, 110, 1, 2, 4), (22, 110, 1, 2, 4)]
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
                    # Warm ivory coat, retaining the original eye, striped horn and hair.
                    if (u,v) in [(60,57),(114,74)] and (r<90 or r>g):
                        base,shade = (r,g,b),0
                    elif v==42 and u==50:
                        if r==9:
                            base,shade = (9,15,19),0
                        else:
                            base = (76,84,91) if j==3 and face>=2 else (118,125,130)
                    elif v==42 and u in (0,28) and (r<65 or abs(r-b)>40):
                        base,shade = (r,g,b),0
                    elif v==42 and u in (86,98,106):
                        base,shade = (r,g,b),0
                    elif (u,v) in [(108,57),(66,74),(40,92),(0,110),(0,74),(10,74),
                                  (78,74),(88,74),(52,92),(62,92),(12,110),(22,110)]:
                        base = (40,49,60)
                        shade = step*4
                    elif (u,v) in [(98,57),(58,74),(30,92),(110,92)] and (face==1 or (face>=2 and j>=H-2)):
                        base = (83,91,99)
                    elif v==23 and u>=84 or v==42 and u>=66 or v==57 and u<60 or v==74 and u in (98,108):
                        base = (87,99,109) if r<100 else (153,162,164)
                    else:
                        base = (242,238,224)
                        if v==42 and u==0 and x in (10,11): base = (252,249,238)
                        shade = 5*step
                    skin.putpixel((x,y),(*tint(base,shade),a))


def blend(a, b, k):
    return tuple(round(x + (y-x)*max(0, min(1, k))) for x, y in zip(a[:3], b))


def marks():
    """Rain-grey dapples, strongest over the rump and gone by the neck; legs that darken to the hoof; hair with the storm's light in it.
    How strongly each box is dappled at its top and at its foot. Needs Astra review."""
    dappled = {(82,0): (.95,.8), (0,0): (.7,.45), (44,0): (.55,.4), (20,74): (.9,.75), (72,92): (.9,.75), (80,57): (.45,.55), (12,92): (.45,.55), (32,23): (.1,.4)}
    legs = [(98,57), (30,92), (44,74), (96,92), (58,74), (110,92)]
    hair = [(84,23), (98,23), (112,23), (110,42), (0,57), (8,57), (16,57), (32,57), (44,57), (54,57), (98,74), (108,74), (66,42), (78,42)]
    rain, dusk, light, slate = (150,164,186), (84,96,112), (250,248,240), (62,76,94)
    for u,v,w,h,d in boxes:
        faces = [(d,0,w,d),(d+w,0,w,d),(0,d,d,h),(d,d,w,h),(d+w,d,d,h),(2*d+w,d,w,h)]
        for face,(sx,sy,W,H) in enumerate(faces):
            for j in range(H):
                for i in range(W):
                    x,y = u+sx+i, v+sy+j
                    r,g,b,a = skin.getpixel((x,y))
                    if not a: continue
                    here = (r,g,b)
                    if (u,v) in dappled:
                        top, foot = dappled[(u,v)]
                        k = foot if face == 1 else top if face == 0 else top+(foot-top)*j/max(1,H-1)
                        # Pale spots on smooth grey: each a texel or two across, about four apart.
                        spot = False
                        for cj in range(-1, H//3+2):
                            for ci in range(-1, W//4+2):
                                q = ((ci*7919) ^ (cj*104729) ^ (u*31+v*17+face*1299709))*2654435761 >> 7 & 0xffffff
                                if q % 5 == 0: continue
                                sx0, sy0 = ci*4+(cj%2)*2+(q>>4 & 1), cj*3+(q>>5 & 1)
                                spot |= sx0 <= i < sx0+1+((q>>6 & 3) > 0) and sy0 <= j < sy0+1+(q>>8 & 1)
                        here = here if spot else blend(here, rain, k*.72)
                    elif (u,v) in legs:
                        part = (j+.5)/H if face >= 2 else face
                        high = (u,v) in [(44,74),(96,92)]
                        here = blend(here, dusk, .15+.45*part if high else .5+.5*part)
                    elif (u,v) in hair and face != 1:
                        # Locks: dark, with one strand in four catching the light, whiter toward its tip.
                        strand = (i*3+u+face*2) % 5
                        here = blend(here, slate, .6) if strand in (1,2) else blend(here, (186,208,236), .1+.7*j/max(1,H-1)) if strand == 0 else here
                    skin.putpixel((x,y), (*here,a))


finish()
marks()
assert skin.getchannel('A').tobytes() == alpha.tobytes()
skin.save(source)
