"""Regenerate the Gevurah swordgrass models and atlas from the repository root."""
import json
import math
from pathlib import Path

from PIL import Image
from swordgrass import about, angles, apply, mul

ROOT = Path("src/main/resources/assets/darktorch")
STEEL = ["4a525e", "56606d", "66717f", "7d8997"]
GROOVE = ["2b3039", "333943", "3d444f", "505a67"]
EDGE = ["c3ccd4", "e4eaef", "ffffff"]
BRASS = ["4a3a24", "665031", "86693f", "a88a55", "d1af70"]
HIDE = ["1c1210", "2e1d19", "3a2520", "4d3229"]
BLOOD = ["4a0a0c", "6d1012", "921a18", "b33124"]
RUST = ["3f2a1e", "5a3a26", "77502f", "a46336"]


def atlas():
    im = Image.new("RGBA", (32, 32))

    def row(x, y, colors):
        for i, color in enumerate(colors):
            im.putpixel((x+i, y), tuple(bytes.fromhex(color)) + (255,))

    for y in range(32):
        # Three full blade widths. A reflection travels diagonally across the grind.
        for skin in range(3):
            strip = []
            for x in range(8):
                d = min(x, 7-x)
                light = (y + x//2) % 15
                flash = int(light < 3) - int(light in (8, 9))
                edge = EDGE[2 if light < 4 else 0 if light > 10 else 1]
                c = [edge, STEEL[3 if flash >= 0 else 2],
                     STEEL[1+flash], GROOVE[1+flash]][d]
                if skin == 1:
                    # A pooled stain at the buried end, drawn up along one edge.
                    start = [13, 9, 14, 22, 20, 25, 23, 26][x]
                    if y >= start or (x, y) in ((2, 10), (4, 17), (5, 21)):
                        c = BLOOD[3-d if y < start+3 or d == 0 else max(0, 2-d)]
                if skin == 2 and d and (y > [0, 21, 17, 19, 15, 12, 18, 0][x]
                                         or (x-2)**2 + (y-7)**2 < 8):
                    c = RUST[(3 if d == 1 else 2 if d == 2 else 1) - int(light > 9)]
                strip.append(c)
            row(8*skin, y, strip)

        if y < 8:
            # Cast rims, recessed panels and a central rivet.
            for offset, ramp in ((0, BRASS), (8, GROOVE + [STEEL[3]])):
                pattern = ["34444443", "23333332", "32111123", "32144123",
                           "32133123", "21100112", "12222221", "01111110"][y]
                row(24, y+offset, [ramp[int(i)] for i in pattern])
        elif y >= 16:
            row(24, y, [HIDE[(0, 3, 2, 1)[(y+x//2) % 4]] for x in range(8)])
            # Bright lips along the two exposed sides of each fracture.
            if y < 22:
                row(28, y, [EDGE[0]]*3+[EDGE[2]] if y == 16 else
                    [GROOVE[2], STEEL[1], STEEL[3], EDGE[1]])
    im.save(ROOT / "textures/block/abyss/swordgrass.png")


def face(rect):
    return {"texture": "#all", "uv": [v/2 for v in rect]}


class Blade:
    def __init__(self, x, spin, lean, pitch, skin):
        self.foot = (8+x, 0, 8)
        self.matrix = mul(about("y", spin), mul(about("x", pitch), about("z", lean)))
        self.u = skin*8
        self.elements = []
        self.high = 0

    def part(self, center, half, rotation, faces):
        origin = [a+b for a, b in zip(self.foot, apply(self.matrix, center))]
        m = mul(self.matrix, rotation)
        self.high = max(self.high, origin[1]+sum(abs(a*b) for a, b in zip(m[1], half)))
        x, y, z = angles(m)
        def corner(sign):
            return [round(a+sign*b, 5) for a, b in zip(origin, half)]
        self.elements.append({"from": corner(-1), "to": corner(1),
                              "rotation": {"origin": corner(0), "x": x, "y": y, "z": z},
                              "faces": faces})

    def fitting(self, x, y, w, h, depth, metal, tilt=0, omit=()):
        faces = {}
        for side in ("north", "south", "east", "west", "up", "down"):
            if side in omit:
                continue
            if metal == "wrap":
                rect = (24, 16, 28, 16+min(16, round(h*2.6)))
            elif side in ("up", "down"):
                rect = (25, metal+1, 31, metal+3)
            elif w > 2*h:
                rect = (24, metal, 32, metal+3)
            else:
                rect = (24, metal, 32, metal+8)
            faces[side] = face(rect)
        self.part((x, y, 0), (w/2, h/2, depth/2), about("z", tilt), faces)

    def whole(self, height, style, *, original_height=None):
        # Four facets meet at two knife edges. UVs run from edge to fuller.
        w, span, grip, metal = [
            (1.85, 4.6, .21, 0),   # cross
            (2.25, 4.8, .24, 8),   # swept wings
            (.73, 3.2, .23, 0),    # knuckle bow
            (1.05, 2.0, .32, 8),   # disc guard
            (1.42, 4.0, .22, 0),   # S guard
            (2.55, 3.5, .19, 8),   # cleaver
            (1.15, 5.1, .26, 0),   # long quillons
        ][style]
        original_height = original_height or height
        scale = min(1, original_height/21)
        w *= scale
        span *= scale
        grip *= original_height
        cap = (1.6 if style != 3 else .76)*scale
        guard = (1.5 if style == 5 else .96)*scale
        y = height-grip-cap-guard
        ridge = .16 + .084*w
        for sign in (-1, 1):
            width = w*(.54 if style == 5 and sign == -1 else 1)
            for front, side in ((1, "south"), (-1, "north")):
                a = math.degrees(math.atan2(ridge, width))*sign*front
                u = self.u + (4 if sign > 0 else 0)
                uv = (u, 1, u+4, 32) if front == 1 else (u+4, 1, u, 32)
                self.part((sign*width/2, (y-2.9)/2, front*ridge/2),
                          (math.hypot(width, ridge)/2, (y+3.1)/2, 0),
                          about("y", a), {side: face(uv)})

        mid = y + guard/2
        depth = 1.65*scale
        if style == 1:
            for sign in (-1, 1):
                angle = -sign*28
                self.fitting(sign*span*.49, mid+sign*span*.49*math.tan(math.radians(angle)),
                             span*1.08, guard*.86, depth*.76, metal, angle)
            self.fitting(0, mid, 2*w+.1, 1.42*scale, depth, 8-metal)
        else:
            self.fitting(0, mid, (1.78 if style == 4 else 2)*span, guard, 2*span if style == 3 else depth, metal)
            if style == 4:
                for sign in (-1, 1):
                    self.fitting(sign*span, mid+sign*.57*scale, 2.35*scale, .8*scale,
                                 depth*.81, metal, 46)
            if style in (0, 6):
                for sign in (-1, 1):
                    self.fitting(sign*span, mid-.27*scale, .85*scale, 1.65*scale,
                                 depth*1.1, metal, -sign*(12 if style == 0 else 45))
            if style == 2:
                angle = math.atan2(span*.8, grip)
                self.fitting(span*.54, mid+grip/2, .53*scale, grip/math.cos(angle),
                             .77*scale, metal, math.degrees(angle))
        self.fitting(0, y+guard+grip/2, 1.18*scale, grip, 1.18*scale, "wrap",
                     omit=("up", "down"))
        self.fitting(0, height-cap/2, (2.55 if style == 5 else 1.92)*scale,
                     cap, 1.72*scale, metal if style != 1 else 0)

    def broken(self, height, width, run, simple=False):
        """A sheared blade. Negative widths mirror the fracture."""
        sign = 1 if width > 0 else -1
        w = abs(width)
        length = math.hypot(w, run)
        sin, cos = w/length, run/length
        angle = sign*math.degrees(math.atan2(w, run))
        depth = min(.19, .055+.034*w)
        edge = face((0, 1, 1, 14))
        steel = face((1, 2, 2, 16))
        left, right = ("west", "east") if sign > 0 else ("east", "west")

        def broad(u, v, end, bottom):
            if sign < 0:
                u, end = end, u
            return {"south": face((u, v, end, bottom)),
                    "north": face((end, v, u, bottom))}

        # Distances along and perpendicular to the cut, from the virtual
        # apex. Stop each bevel just where its inner corner hits the spine.
        lip = .21 if simple else .052
        bevels = [(0, lip)] if simple else [(0, lip), (lip, .202)]
        for i, (inner, outer) in enumerate(bevels):
            start = outer*w*cos/sin
            along = (start+length)/2
            inset = (inner+outer)*w/2
            x = along*sin-inset*cos
            y = height-along*cos-inset*sin
            faces = broad(2 if i else 1, 1, 1 if i else 0, 16)
            faces.update({"up": edge, "down": steel, left: steel})
            if not i:
                faces[right] = edge
            self.part((sign*(x-w/2), y, 0),
                      ((outer-inner)*w/2, (length-start)/2, depth+.024-i*.012),
                      about("z", angle), faces)

        # The stock shares a single UV projection. Each strip ends inside
        # the bevel, so no steps or exposed end grain appear in silhouette.
        cuts = [0, .2, .4, .6, .8, 1] if simple else [0, .05, .10, .15, .2, .4, .6, .8, 1]
        for a, b in zip(cuts, cuts[1:]):
            top = height-max(b*run, lip*length)
            faces = broad(self.u+8*a, 1+29*(height-top)/(height+4), self.u+8*b, 30)
            if a == 0:
                faces[left] = edge
            if b == 1:
                faces[right] = edge
            self.part((sign*(a+b-1)*w/2, (top-4)/2, 0),
                      ((b-a)*w/2, (top+4)/2, depth), about("z", 0), faces)

    def finish(self, target):
        # Compensate for lean so each outline reaches its allotted height.
        dy = round(target-self.high, 5)
        for e in self.elements:
            for p in (e["from"], e["to"], e["rotation"]["origin"]):
                p[1] = round(p[1]+dy, 5)
                assert min(p) >= -16 and max(p) <= 32
        return self.elements


# Width (signed for handedness), length of cut as a fraction of height,
# yaw and lean. Long cuts continue into the soil on the loose sword tips.
BREAKS = {
    (1, 0): (3.3, .77, 5, -9),
    (1, 1): (-1.28, .63, 54, 19),
    (1, 2): (4.2, .51, -16, 17),
    (1, 3): (-2.2, 1.08, 33, 9),
    (1, 4): (-2.6, .84, -8, 14),
    (1, 5): (1.08, .74, 70, -24),
    (1, 6): (3.8, .55, 38, -18),
    (1, 8): (3.55, 1.12, 24, -14),
    (2, 0): (4.1, .67, 38, -6),
    (2, 2): (-1.45, .38, -15, 23),
    (2, 5): (-3.9, .43, 8, -10),
    (2, 8): (2.25, .96, 62, 7),
    (2, 11): (-4.7, .65, 2, 13),
    (3, 1): (2.9, .36, 55, 11),
    (3, 6): (-1.6, .54, 6, -16),
    (3, 9): (4.35, .61, -17, -11),
    (4, 2): (-5.1, .34, 30, 12),
    (4, 8): (2.6, .51, -9, -5),
}

# Companion splinters vary in height and direction independently.
PAIRS = {
    (1, 1): (1.65, .48, 4, -12),
    (1, 5): (-1.3, .78, 16, -15),
    (2, 2): (-1.8, .43, 25, 13),
}


def generate():
    atlas()
    folder = ROOT / "models/block/abyss/swordgrass"
    for size, (low, high, styles) in enumerate([
        (6, 11, "---------"), (12, 19, "-3-10-24-56-"),
        (20, 26, "0-2613-45-10"), (26, 31, "14-30265-1")
    ], 1):
        for i, style in enumerate(styles):
            target = low+.2+(high-low-.4)*((i*7+size) % len(styles))/(len(styles)-1)
            spin = (i*53+size*19) % 140 - 45
            if (size, i) in ((4, 4), (3, 7), (4, 1)):
                spin = -12
            lean = (i*13+size*7) % 35 - 17
            pitch = (i*9+size*4) % 19 - 9
            skin = {(1, 6): 1, (2, 5): 2, (2, 9): 1, (3, 3): 2,
                    (3, 8): 1, (4, 4): 1, (4, 7): 2}.get((size, i), 0)
            key = size, i
            if key == (1, 7):
                # Only the hilt and the last few inches of a cleaver remain.
                blade = Blade(0, 7, -23, pitch, skin)
                blade.whole(target, 5, original_height=21)
            elif style == "-":
                width, fraction, spin, lean = BREAKS[key]
                blade = Blade(-2 if key in PAIRS else 0, spin, lean, pitch, skin)
                blade.broken(target, width, target*fraction, key in PAIRS)
            else:
                blade = Blade(0, spin, lean, pitch, skin)
                blade.whole(target, int(style))
            elements = blade.finish(target)
            if key in PAIRS:
                width, ratio, yaw, tilt = PAIRS[key]
                shard = Blade(2.2, yaw, tilt, -pitch, 0)
                shard.broken(target*ratio, width, target*ratio*.85, True)
                elements.extend(shard.finish(target*ratio))
            model = {"ambientocclusion": False,
                     "textures": {"particle": "darktorch:block/abyss/blade",
                                  "all": "darktorch:block/abyss/swordgrass"},
                     "elements": elements}
            (folder / f"{size}_{i}.json").write_text(json.dumps(model, indent=1)+"\n",
                                                    encoding="utf-8", newline="\n")


if __name__ == "__main__":
    generate()
