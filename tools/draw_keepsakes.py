"""Draws the keepsakes that tools/keepsakes.py doesn't take from their finds: the headstone, the half globe, the ram's horn and the potted helmet. It writes each one's models, in place and in the hand. Run from the repository root:
python3 tools/draw_keepsakes.py"""
import json
from math import atan2, cos, degrees, hypot, radians, sin
from pathlib import Path

ASSETS = Path("src/main/resources/assets/darktorch")
INFO = {d["block"]: d for d in json.loads(Path("src/main/resources/data/darktorch/keepsakes.json").read_text()).values()}
models = {}
faces = dict(west=(2,1),east=(2,1),south=(0,1),north=(0,1),up=(0,2),down=(0,2))

def start(name, particle):
    global model
    model = models[name] = dict(textures=dict(particle=texture(particle)), elements=[])

def texture(t):
    return ('darktorch:block/abyss/' if t.startswith('hall') else 'minecraft:block/') + t

def box(t,x,y,z,X,Y,Z):
    a,b = [x,y,z],[X,Y,Z]
    size = [round(h-l,5) for h,l in zip(b,a)]
    assert min(size)>=.5, (a,b)
    model['textures'][t]=texture(t)
    sides={}
    for face,(u,v) in faces.items():
        w,h=min(size[u],16),min(size[v],16)
        left,top=(16-w)/2,(16-h)/2
        sides[face]=dict(texture='#'+t,uv=[left,top,left+w,top+h])
    model['elements'].append({'from':a,'to':b,'faces':sides})

stone='smooth_stone'
dark='polished_deepslate'
black='black_concrete'
brass='hall_brass'

# The name on the plaque is drawn by the game, at `name` in keepsakes.json.
for lit in (False,True):
    start('own_headstone'+('_lit' if lit else ''),'blackstone')
    box(dark,1,0,6,16,1.25,13)
    box('polished_andesite',5.5,1.25,7,16,2.5,12.9)
    box('stone',6.5,2.5,8,16,10.75,11.8)
    box('stone',7.5,10.75,8,15,12.75,11.8)
    box('stone',9,12.75,8,13.5,14.2,11.8)
    box('polished_blackstone',7.25,7.25,11.8,15.25,9.75,12.45)
    box(brass,1.5,1.25,8.5,5,1.85,12)
    box('sandstone_top',2,1.85,9,4.5,5.6,11.5)
    box('yellow_concrete' if lit else black,2.875,5.6,9.875,3.625,6.6,10.625)
    if lit:
        box('orange_concrete',2.625,6.6,9.625,3.875,7.6,10.875)
        box('yellow_concrete',3,7.6,10,3.5,8.35,10.5)

# A turned stand and narrow fork outside the swept radius of the globe.
wood='stripped_spruce_log'
start('half_globe',wood)
box(wood,4,0,4.25,12,1.5,11.75)
box('hallwood_planks',5.5,1.5,5.5,10.5,3,10.5)
box(wood,6.5,3,6.5,9.5,14,9.5)
box(brass,6,14,6,10,15,10)
box(wood,5,15,5.5,11,16,10.5)
box(wood,.75,16,6.5,15.25,17.25,9.5)
box(brass,7.5,17.25,7.5,8.5,18.4,8.5)
for x in (1,14.25):
    box(brass,x,17.25,7.5,x+.75,24.2,8.5)
for x in (1.75,13.75):
    box(brass,x,23.45,7.6,x+.5,24.2,8.4)

start('half_globe_ball',wood)
def layer(t,y,Y,r,s):
    box(t,8-r,y,8-s,8+r,Y,8+s)
    if r>s:
        box(t,8-s,y,8-r,8+s,Y,8-s)
        box(t,8-s,y,8+s,8+s,Y,8+r)

sea='blue_concrete'
land='lime_terracotta'
layer('hall_plaster',18.4,19.5,2.25,2.25)
layer('hall_plaster',19.5,21.5,4.25,2.5)
layer('hall_plaster',21.5,23.4,5,2.5)
layer(brass,23.4,24,5.15,2.5)
layer(sea,24,26,5,2.5)
layer(sea,26,27.75,4.25,2.5)
layer(sea,27.75,29,2.25,2.25)
box(brass,7.5,29,7.5,8.5,30.08,8.5)
for x,y,z,X,Y,Z in [
 (6,24,12.75,7.5,26,13.48),(6,26,12,9.5,27.5,12.75),
 (8.5,24.5,2.52,10,26,3.25),(7.5,26,3.25,10,27.75,4),
 (2.52,24,7,3.25,25.5,9.5),(12.75,25,6,13.48,26,8),
 (12,26,6.5,12.75,27.5,9)]:
    box(land,x,y,z,X,Y,Z)

def block(t,c,d,angles=(0,0,0)):
    lo=[round(v-w/2,6) for v,w in zip(c,d)]
    hi=[round(v+w/2,6) for v,w in zip(c,d)]
    box(t,*lo,*hi)
    if any(angles):
        model['elements'][-1]['rotation']=dict(origin=[round(v,6) for v in c],
            **dict(zip('xyz',[round(a,6) for a in angles])))

# The bowl of the find it's kept from: material, from, to, and its turns.
SHELL=[
 ('polished_andesite',6.2,0.0,6.2011,9.8,1.44,9.8011,0.0,-45.0,0.0),
 ('polished_andesite',6.6688,0.792,10.1211,9.3312,2.632,11.2251,0,0,0),
 ('polished_andesite',4.7792,0.792,9.3387,7.4416,2.632,10.4427,0.0,-45.0,0.0),
 ('polished_andesite',3.9968,0.792,7.4491,6.6592,2.632,8.5531,-0.0,-90.0,0.0),
 ('polished_andesite',4.7792,0.792,5.5595,7.4416,2.632,6.6635,180.0,-45.0,180.0),
 ('polished_andesite',6.6688,0.792,4.7771,9.3312,2.632,5.8811,180.0,-0.0,180.0),
 ('polished_andesite',8.5584,0.792,5.5595,11.2208,2.632,6.6635,180.0,45.0,180.0),
 ('polished_andesite',9.3408,0.792,7.4491,12.0032,2.632,8.5531,-0.0,90.0,0.0),
 ('polished_andesite',8.5584,0.792,9.3387,11.2208,2.632,10.4427,0.0,45.0,0.0),
 ('polished_andesite',3.9808,2.344,10.0331,7.1552,4.76,10.8331,0.0,-45.0,0.0),
 ('polished_andesite',2.9728,2.344,7.6011,6.1472,4.76,8.4011,-0.0,-90.0,0.0),
 ('polished_andesite',3.9808,2.344,5.1691,7.1552,4.76,5.9691,180.0,-45.0,180.0),
 ('polished_andesite',6.4128,2.344,4.1611,9.5872,4.76,4.9611,180.0,-0.0,180.0),
 ('polished_andesite',8.8448,2.344,5.1691,12.0192,4.76,5.9691,180.0,45.0,180.0),
 ('polished_andesite',9.8528,2.344,7.6011,13.0272,4.76,8.4011,-0.0,90.0,0.0),
 ('polished_andesite',8.8448,2.344,10.0331,12.0192,4.76,10.8331,0.0,45.0,0.0),
 ('smooth_stone',3.6144,4.552,10.1339,7.112,5.144,11.1419,0.0,-45.0,0.0),
 ('smooth_stone',2.5232,4.552,7.4971,6.0208,5.144,8.5051,-0.0,-90.0,0.0),
 ('smooth_stone',3.6144,4.552,4.8603,7.112,5.144,5.8683,180.0,-45.0,180.0),
 ('smooth_stone',6.2512,4.552,3.7691,9.7488,5.144,4.7771,180.0,-0.0,180.0),
 ('smooth_stone',8.888,4.552,4.8603,12.3856,5.144,5.8683,180.0,45.0,180.0),
 ('smooth_stone',9.9792,4.552,7.4971,13.4768,5.144,8.5051,-0.0,90.0,0.0),
 ('smooth_stone',8.888,4.552,10.1339,12.3856,5.144,11.1419,0.0,45.0,0.0),
]

# Retain the original overlapping octagonal shell. Leave its south panel
# open for two dark inset slots and a continuous metal nose bar.
steel='polished_andesite'
start('potted_helmet',steel)
for i,(mat,*spot) in enumerate(SHELL):
    a,b,r=spot[:3],spot[3:6],spot[6:]
    # Stagger adjacent facets slightly so their overlapping tops cannot flicker.
    c=[(x+y)/2 for x,y in zip(a,b)]
    if i and abs(r[1])==45:
        c[1]+=.025
    block(mat,c,[y-x-.01 if j!=1 else y-x for j,(x,y) in enumerate(zip(a,b))],
          r)
# Fill below the lip with metal, then set the earth inside the facets.
block(steel,(8,2.34,8.001),(4.55,1.95,4.55))
block(steel,(8,2.36,8.001),(4.5,1.92,4.5),(0,45,0))
block('dirt',(8,4.02,8.001),(4.78,1.64,4.78))
block('dirt',(8,3.95,8.001),(4.8,1.7,4.8),(0,45,0))
block(steel,(8,2.55,11.21),(3.8,.7,1.38))
block('black_concrete',(8,3.61,11.28),(3.76,1.42,1.2))
block(steel,(8,3.61,11.85),(.66,1.42,.68))
block('smooth_stone',(8,4.7,11.35),(4,.76,1.55))
for sign in (-1,1):
    ang=sign*45
    block(steel,(8+sign*2.54,5.85,10.54),(1.76,2.7,.85),(0,ang,0))
    block('smooth_stone',(8+sign*2.88,5.92,10.88),(.7,.7,.54),(0,ang,0))


# The spiral lies in a plane tilted back about X. Each station is
# (horizontal position, height along plane). Convert the local frame
# Rx(tilt) Rz(heading) into the model's ZYX Euler convention.
start('rams_horn','blackstone')
box('blackstone',2,0,4,14,1.5,12.8)
box('polished_blackstone',3,1.5,5,13,2.1,12.25)
# Back stop under the thick outer turn.
box('blackstone',3.02,2.1,6.5,3.65,4.6,8.5)
tilt=radians(-48)
C,S=cos(tilt),sin(tilt)
def pos(x,h,w=0):
    return (x,5.65+C*h-S*w,8+S*h+C*w)

path=[(14,2.9),(11.5,4.25),(8.3,4.75),(5.35,4.25),
      (3.05,2.45),(2.05,-.2),(2.7,-2.85),(4.75,-4.65),
      (7.6,-5.15),(10.05,-4.45),(11.65,-2.7),(11.95,-.7),
      (11.15,1.05),(9.45,1.9),(7.65,1.6),(6.55,.45),
      (6.55,-.88),(7.3,-1.8),(8.5,-2.12)]
bone='bone_block_side'
for i,((x,y),(X,Y)) in enumerate(zip(path,path[1:])):
    length=hypot(X-x,Y-y)
    u,v=(X-x)/length,(Y-y)/length
    angles=tuple(map(degrees,(atan2(S*u,C),atan2(-S*v,hypot(u,C*v)),atan2(C*v,u))))
    width=round(3.6-i*.18,3)
    def segment(mat,start,end,size,dy=0,dz=0,depth=None):
        d=(start+end)/2
        block(mat,pos(x+d*u-dy*v,y+d*v+dy*u,dz),
              (end-start,size,depth or size),angles)
    overlap=width*.21
    segment(bone,-overlap if i else .55,length+overlap,width)
    if i==17:
        # Kick the narrow tip out of the plane toward the viewer.
        block(bone,pos(8.68,-2.15,.32),(.86,.5,.5),(-48,-28,18))
    if i in (1,3,5,7):
        segment('stripped_birch_log',length/2-.28,length/2+.28,width+.2)
    if i==0:
        # A small recessed bore, with the same material around all four edges.
        segment('coal_block',.04,.55,1.5)
        for side in (-1,1):
            segment(bone,-.25,.55,1.05,side*1.275,0,3.6)
            segment(bone,-.25,.55,1.5,0,side*1.275,1.05)


def held(high):
    """How it's held and shown in the bag, as tools/keepsakes.py does it."""
    def at(size, turn, move=(0, 0, 0)):
        return dict(rotation=turn, translation=list(move), scale=[size / max(1, high)] * 3)
    return dict(gui=at(.625, [30, 45, 0], (0, -1 if high > 1 else 0, 0)), ground=at(.25, [0, 0, 0], (0, 3, 0)), fixed=at(.5, [0, 180, 0]),
                thirdperson_righthand=at(.375, [75, 45, 0], (0, 2.5, 0)), firstperson_righthand=at(.4, [0, 45, 0]), firstperson_lefthand=at(.4, [0, 45, 0]))


for base in ('own_headstone', 'half_globe', 'rams_horn', 'potted_helmet'):
    own = {n: m for n, m in models.items() if n.startswith(base)}
    for name, m in own.items():
        (ASSETS / f'models/block/keepsake/{name}.json').write_text(json.dumps(m, indent=1) + '\n')
    whole = [m for n, m in own.items() if not n.endswith('_lit')]
    item = dict(parent='minecraft:block/block', textures={k: v for m in reversed(whole) for k, v in m['textures'].items()},
                elements=[e for m in whole for e in m['elements']], display=held(INFO[base]['box'][4] / 16))
    (ASSETS / f'models/item/keepsake/{base}.json').write_text(json.dumps(item, indent=1) + '\n')
