"""Draws the keepsakes that tools/keepsakes.py doesn't take from their finds: the headstone and the half globe. It writes each one's models, in place and in the hand. Run from the repository root:
python3 tools/draw_keepsakes.py"""
import json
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

def held(high):
    """How it's held and shown in the bag, as tools/keepsakes.py does it."""
    def at(size, turn, move=(0, 0, 0)):
        return dict(rotation=turn, translation=list(move), scale=[size / max(1, high)] * 3)
    return dict(gui=at(.625, [30, 225, 0], (0, -1 if high > 1 else 0, 0)), ground=at(.25, [0, 0, 0], (0, 3, 0)), fixed=at(.5, [0, 0, 0]),
                thirdperson_righthand=at(.375, [75, 45, 0], (0, 2.5, 0)), firstperson_righthand=at(.4, [0, 45, 0]), firstperson_lefthand=at(.4, [0, 225, 0]))


for base in ('own_headstone', 'half_globe'):
    own = {n: m for n, m in models.items() if n.startswith(base)}
    for name, m in own.items():
        (ASSETS / f'models/block/keepsake/{name}.json').write_text(json.dumps(m, indent=1) + '\n')
    whole = [m for n, m in own.items() if not n.endswith('_lit')]
    item = dict(parent='minecraft:block/block', textures={k: v for m in reversed(whole) for k, v in m['textures'].items()},
                elements=[e for m in whole for e in m['elements']], display=held(INFO[base]['box'][4] / 16))
    (ASSETS / f'models/item/keepsake/{base}.json').write_text(json.dumps(item, indent=1) + '\n')
