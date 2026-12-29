"""Draws the Mile-a-Minute vine, live and dry, and writes its models: one lying along the way it grows, one climbing.
Run with Python and Pillow. All coordinates wrap on a 16-pixel repeat."""
import json
from pathlib import Path
from PIL import Image, ImageColor

ASSETS = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch"
OUT = ASSETS / "textures/block/relic"
# Shadow through folded edge, then stem shadow, bark, and growing edge.
LIVE = "192f24 25432b 385932 52763b 749644 98b84f c4d66c 392f20 79532c b88942 e1bc60"
DEAD = "30221f 483028 60402b 805434 a57140 c49354 e4bb74 30211e 583829 915c36 c58a4b"
# Two side lobes flank a longer central point. Veins converge at the left.
BLADE = (
    "....66...",
    "..565....",
    ".455.556.",
    "255566656",
    ".345.343.",
    "..344....",
    "....45...",
)
CURL = (
    "...56....",
    "..6453...",
    ".4353..6.",
    "25556654.",
    ".325432..",
    "..326....",
    "....4....",
)
FLOWER = ("..l.", ".lhp", "phv.", ".plv", "..v.", "..p.")
BLOOM = dict(v="502e57", p="894799", l="c17bce", h="f2b5df")

def paint(dry, runner):
    im = Image.new("RGBA", (16,16))
    codes = dict(zip("0123456789A", (DEAD if dry else LIVE).split()))
    codes.update(BLOOM)
    colors = {k:ImageColor.getrgb("#"+v)+(255,) for k,v in codes.items()}
    colors["-"] = (0,0,0,0)

    def dot(x,y,k):
        im.putpixel((x%16,y%16), colors[k])

    def stamp(x,y,rows,shade=0,flip=False):
        for j,row in enumerate(rows[::-1] if flip else rows):
            for i,k in enumerate(row):
                if k != ".":
                    dot(x+i,y+j,str(max(0,int(k)-shade)) if shade else k)

    leaf = CURL if dry else BLADE
    if not runner:
        # Low canopy. Offset the courses so there is no square border.
        for y in range(16):
            for x in range(16):
                dot(x,y,"0112"[(x//3+y//2)%4])
        for x,y in [(-2,0),(6,-1),(2,8),(10,7)]:
            stamp(x,y,leaf,2 if y in (0,7) else 1, y<1)
        for x,y in [(0,6),(8,13),(4,1),(12,9)]:
            stamp(x,y,("--.",".-." ) if dry else ("-.",))
        if dry:
            for x,y in [(6,5),(14,12),(1,14),(10,3)]:
                stamp(x,y,(".--","--."))
    else:
        # Full-width runner on the outer planes. The tips meet at y=8.
        for x,y in enumerate([8,8,8,7,7,7,6,6,6,6,7,7,7,8,8,8]):
            dot(x,y+1,"7")
            dot(x,y,"9" if x in (0,1,4,7,8,12,15) else "8")
        stamp(1,4,("..98",".98.","98..","8..."))
        stamp(5,7,("8...","89..",".89.","..89"))
        stamp(10,3,("..9.",".98.","98..","8..."))
        stamp(1,0,leaf)
        stamp(6,9,leaf,0,True)
        if dry:
            stamp(12,2,(".9.","84.",".3."))
        else:
            stamp(11,1,FLOWER)
    # Keep the boundary pixels identical, including transparency.
    if not runner:
        for i in range(16):
            im.putpixel((15,i),im.getpixel((0,i)))
            im.putpixel((i,15),im.getpixel((i,0)))
    else:
        for i in range(16):
            top, bottom = im.getpixel((i,0)), im.getpixel((i,15))
            if top[3]:
                im.putpixel((i,15),top)
            elif bottom[3]:
                im.putpixel((i,0),bottom)
    return im

def model(dry, up):
    """The stem runs along x, or up. The core meets its neighbours along the stem, so a run has no gaps in it."""
    turn = dict(rotation=90) if up else {}

    def face(tex, uv, turned=True):
        return dict(uv=uv, texture="#" + tex, **(turn if turned else {}))

    def box(start, end, faces, **more):
        return {"from": start, "to": end, **more, "faces": faces}

    def pair(a, b, first, second):
        return {a: face("runner", first), b: face("runner", second)}

    whole, back = [0, 0, 16, 16], [0, 16, 16, 0] if up else [16, 0, 0, 16]
    a, b = .6, 15.4
    x0, x1 = (a, b) if up else (0, 16)
    side = [0, a, 16, b] if up else [x0, 0, x1, 16]
    end = [0, a, 16, b] if up else [a, 0, b, 16]
    core = dict(north=face("leaves", side), south=face("leaves", side), west=face("leaves", end), east=face("leaves", end),
                up=face("leaves", [x0, a, x1, b], False), down=face("leaves", [x0, a, x1, b], False))
    parts = [box([x0, 0, a], [x1, 16, b], core)]
    for angle in (45, -45):
        parts.append(box([-1.6, 0, 8], [17.6, 16, 8], pair("north", "south", whole, whole), rotation=dict(origin=[8, 8, 8], axis="y", angle=angle), shade=False))
    # Leaves that stand off each side, so that its edge is never a straight line.
    parts += [box([0, 0, z], [16, 16, z], pair("north", "south", back, whole)) for z in (-.4, 16.4)]
    if up:
        parts += [box([x, 0, 0], [x, 16, 16], pair("west", "east", whole, back)) for x in (-.4, 16.4)]
    else:
        parts.append(box([0, 16.4, 0], [16, 16.4, 16], pair("up", "down", whole, whole)))
    name = "darktorch:block/relic/kudzu" + "_dry" * dry
    return dict(render_type="minecraft:cutout", textures=dict(leaves=name, runner=name + "_runner", particle=name), elements=parts)


if __name__ == "__main__":
    ways = {}
    for dry in (False, True):
        name = "kudzu" + "_dry" * dry
        for up in (False, True):
            (ASSETS / f"models/block/relic/{name}{'_up' * up}.json").write_text(json.dumps(model(dry, up), indent=1) + "\n")
        lying = dict(model=f"darktorch:block/relic/{name}")
        # Half of a lying run is turned end for end, so that the flowers don't come at even steps.
        for axis, way in (("x", [lying, dict(lying, y=180)]), ("y", dict(model=lying["model"] + "_up")), ("z", [dict(lying, y=90), dict(lying, y=270)])):
            ways[f"axis={axis},dry={str(dry).lower()}"] = way
    (ASSETS / "blockstates/kudzu.json").write_text(json.dumps(dict(variants=ways), indent=1) + "\n")
    for dry in (False,True):
        for runner in (False,True):
            name = "kudzu" + "_dry"*dry + "_runner"*runner + ".png"
            paint(dry,runner).save(OUT/name)


