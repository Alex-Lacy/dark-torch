"""Rebuild the five held item models and their pixel sheets with Pillow."""
import json
import math
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch"


class Relic:
    def __init__(self, name, colours):
        self.name = name
        self.palette = [tuple(bytes.fromhex(c)) + (255,) for c in colours.split()]
        self.image = Image.new("RGBA", (32, 32))
        self.parts = []

    def paint(self, x, y, rows):
        rows = rows.split()
        w = len(rows[0])
        for j, row in enumerate(rows):
            assert len(row) == w
            for i, digit in enumerate(row):
                self.image.putpixel((x+i, y+j), self.palette[int(digit, 16)])
        return [x/2, y/2, (x+w)/2, (y+len(rows))/2]

    def box(self, x, y, z, w, h, d, skin, *, front=None, top=None, turn=None, fire=False):
        """Centres relative to the grip. South faces out from the player's palm."""
        pos = [x+8, y+8, z+8]
        def corner(sign):
            return [round(p+sign*s/2, 4) for p, s in zip(pos, (w, h, d))]
        faces = {}
        for face in "north south west east up down".split():
            uv = skin
            if face == "south" and front:
                uv = front
            if face in ("up", "down") and top:
                uv = top
            faces[face] = dict(texture="#all", uv=uv)
        part = {"from": corner(-1), "to": corner(1), "faces": faces}
        if turn:
            part["rotation"] = dict(origin=pos, x=turn[0], y=turn[1], z=turn[2])
        if fire:
            part.update(light_emission=15, shade=False)
        self.parts.append(part)

    def save(self, scale, reach, lift, yaw, palm=0, drop=0, lit=False):
        display = {}
        for hand, sign in (("righthand", 1), ("lefthand", -1)):
            display["thirdperson_"+hand] = dict(rotation=[-90, 0, 0],
                                                translation=[0, palm, drop], scale=[scale]*3)
            display["firstperson_"+hand] = dict(rotation=[0, yaw*sign, 0],
                                                translation=[-1.6, lift, -1.6], scale=[reach]*3)
        name = self.name + ("_lit" if lit else "") + "_held"
        tex = "darktorch:item/relic/" + name
        model = dict(parent="minecraft:item/handheld", gui_light="front",
                     textures=dict(all=tex, particle=tex), elements=self.parts, display=display)
        assert len(self.parts) <= 25
        (ROOT / f"models/item/relic/{name}.json").write_text(json.dumps(model, indent=1)+"\n")
        self.image.save(ROOT / f"textures/item/relic/{name}.png")


def hand():
    r = Relic("hand_of_glory", "201f18 484334 797454 aca77e e1d8ac 28529a 4695e7 89dfff e6ffff")
    palm = r.paint(0, 0, """
        343233232 332232122 223322221 322233211 332222321 232211122 221122221
    """)
    wrist = r.paint(10, 0, "33221 32211 32221 23221 23211 13211 13221 22111")
    tendon = r.paint(16, 0, "332 321 321 221 231")
    nail = r.paint(20, 0, "443 433 322 231")
    side = r.paint(24, 0, "32 32 21 22")
    cut = r.paint(0, 9, "11111 12021 11011")
    r.box(0, 0, 0, 4.1, 6.6, 2.65, wrist, top=cut)
    r.box(0, 3.7, 0, 6.2, 2.3, 2.9, palm)
    r.box(0, 6, 0, 8.7, 4.3, 2.55, palm)
    r.box(-3.65, 5.25, .6, 2.7, 4.1, 2.3, tendon, turn=(0, 0, 33))
    # Two bones per finger. The shorter fingers curl further into the palm.
    tips = []
    for x, length, spread, curl in [(-3.45, 5.8, 8, 12), (-1.15, 6.9, 2, 9),
                                    (1.15, 6, -4, 18), (3.45, 4.3, -11, 28)]:
        a = math.radians(spread)
        b = math.radians(curl)
        dx = -math.sin(a)*length*.58
        y = 7.8 + math.cos(a)*length*.58
        r.box(x+dx/2, (7.8+y)/2, 0, 1.68, length*.58+.35, 1.85, tendon, turn=(0, 0, spread))
        dy, dz = math.cos(b)*length*.42, math.sin(b)*length*.42
        r.box(x+dx, y+dy/2, dz/2, 1.45, length*.42+.27, 1.56, side, front=nail,
              turn=(curl, 0, 0))
        tips.append((x+dx, y+dy, dz))
    r.box(-5.45, 7.58, 1.33, 1.85, 3.65, 1.83, side, front=nail, turn=(12, 0, 20))
    tips.append((-6, 9.2, 1.68))
    r.save(.36, .325, 2, -52, palm=.7, drop=-.55)
    wick = r.paint(0, 14, "566 677 788 886")
    tongue = r.paint(4, 14, "55 66 76")
    for i, (x, y, z) in enumerate(tips):
        h = [1.65, 2, 1.4, 1.75, 1.45][i]
        r.box(x, y+h/2, z, 1.27, h+.18, 1.25, wick, fire=True)
        r.box(x+.32, y+h+.45, z, .65, 1.22, .72, tongue, turn=(0, 0, -18), fire=True)
    r.save(.36, .325, 2, -52, palm=.7, drop=-.55, lit=True)


def cylinder():
    r = Relic("poison_cylinder", "24212a 394250 657482 9aaebb d9e6e7 b4921e ffdf32 "
              "967746 e0ca93 fff3ce 82201c cc3a2a ff7950 875123 c48934 f4c667")
    warning = r.paint(11, 0, """
        3443332221 3322222211 3322222211 6666666655 6611611655
        6661616655 6666166655 6661616655 3322222211 3222222111 2221111111
    """)
    edge = r.paint(22, 0, "332 322 221 665 665 665 665 665 222 221 111")
    bevel = r.paint(0, 12, "34433222 33222211")
    base = r.paint(0, 15, "23322211 12111110")
    brass = r.paint(9, 12, "ffed feed eedd")
    wheel = r.paint(14, 12, "cbbbb bbaaa")
    tag = r.paint(20, 12, "99898 98888 97778 88888 87788 88887")
    cord = r.paint(26, 12, "87 87 87")
    hole = r.paint(29, 12, "00")
    # Stepped corners, with the warning band running all the way around.
    r.box(0, -9.75, 0, 6, 10.5, 9, warning, top=base)
    for s in (-1, 1):
        r.box(s*3.45, -9.75, 0, 1.12, 10.38, 8, edge, top=base)
        r.box(s*4.2, -9.75, 0, .66, 10.26, 6, edge, top=base)

    r.box(0, -15.35, 0, 7.6, .88, 7.6, base)
    r.box(0, -4.08, 0, 7.5, 1.1, 7.5, bevel)
    r.box(0, -3.15, 0, 5.6, .9, 5.6, bevel)
    r.box(0, -1.65, 0, 2.85, 2.3, 2.85, bevel)
    r.box(0, .25, 0, 1.9, 2.2, 1.9, brass)
    r.box(1.45, .18, 0, 1.6, 1.3, 1.4, brass)
    r.box(2.32, .18, 0, .46, 1.65, 1.65, brass)
    r.box(2.57, .18, 0, .12, .92, .92, hole)
    for s in (-1, 1):
        r.box(0, 1.87, s*1.93, 4.65, .8, .82, wheel)
        r.box(s*1.91, 1.87, 0, .8, .76, 3.12, wheel)
    r.box(0, 1.78, 0, 4, .64, .65, wheel)
    r.box(0, 1.57, 0, 1, 1, 1, brass)
    r.box(-1.68, -2.89, 2.68, .29, 5.85, .3, cord, turn=(-46, 0, -26))
    r.box(-3.13, -6.29, 4.74, 2.95, 3.75, .32, cord, front=tag, turn=(0, 0, -12))
    r.save(.43, .31, 7.8, -61, palm=.92, drop=1.05)


def bell():
    r = Relic("passing_bell", "1c120a 4a3216 74501f a07630 c89c4a f0d08a "
              "24222a 35323c 535d68 78838e a3adb6 5b3f25 7f5b37")
    crown = r.paint(0, 0, "5554433 5544322 5443321")
    skirt = r.paint(0, 4, """
        54433322 54433222 44333221 43333221 53332221
    """)
    lip = r.paint(0, 10, "55555444332 54443333221 33222221111")
    dark = r.paint(0, 14, "22111 11110")
    iron = r.paint(12, 0, "a98 987 876")
    ball = r.paint(16, 0, "a998 a987 9876 8766")
    wood = r.paint(21, 0, "ccbb cbbb bb11")
    # Iron bail, with a wooden sleeve over the crossbar.
    r.box(0, 1, 0, 5.8, 1.18, 1.2, iron)
    r.box(0, 1, 0, 4.3, 1.58, 1.6, wood)
    for s in (-1, 1):
        r.box(s*2.35, -1.07, 0, 1, 4, 1, iron)
    r.box(0, -3.38, 0, 5.85, 1.08, 1.15, iron)
    r.box(0, -4, 0, 3.6, 1.15, 3.6, crown)
    r.box(0, -5.1, 0, 6.4, 1.6, 6.4, crown)
    # Four walls at each course leave a dark well around the striker.
    for y, span, height, thick, skin, angle in [
        (-7.35, 7.2, 3.46, 1.25, skirt, 7),
        (-9.48, 8.8, 1.58, 1.55, crown, 22.5),
        (-10.68, 10.7, 1.32, 1.6, lip, 0)
    ]:
        for s in (-1, 1):
            offset = s*(span-thick)/2
            r.box(0, y, offset, span, height, thick, skin, top=dark,
                  turn=(-s*angle, 0, 0))
            r.box(offset, y, 0, thick, height-.12, span-2*thick+.85, skin, top=dark,
                  turn=(0, 0, s*angle))
    r.box(0, -8.53, 0, 1.08, 6, 1.08, iron)
    r.box(0, -11.88, 0, 2.95, 2.68, 2.95, ball, turn=(0, 18, 0))
    r.box(0, -13.32, 0, 1.86, .64, 1.86, iron)
    r.save(.39, .34, 7.55, -58, palm=.75, drop=1.47)


def vessel():
    r = Relic("brazen_vessel", "29190e 492811 69401d a46a2b d59840 ffdb87 784517")
    brass = r.paint(0, 0, """
        45544332 55444332 54444332 44344332 44443322 43433322 33333222
    """)
    bevel = r.paint(9, 0, "55444332 54443322")
    rim = r.paint(9, 3, "55544333 44433322 33222221")
    neck = r.paint(18, 0, "2332221 4543322 5444332")
    handle = r.paint(18, 4, "5443 4432 3322")
    seam = r.paint(23, 4, "2111 1100")
    # Incised star on a raised seal.
    seal = r.paint(0, 9, """
        455555443
        554414443
        544141443
        511111113
        441343143
        431333133
        411111113
        333161332
        333313332
    """)
    r.box(0, -6.66, 0, 6.8, 1.25, 6.8, rim)
    r.box(0, -5.62, 0, 4.85, 1.14, 4.85, neck)
    r.box(0, -4.82, 0, 6.25, .94, 6.25, bevel)
    r.box(0, -3.9, 0, 7.7, 1.15, 7.7, brass)
    r.box(0, -.85, 0, 7.5, 5.45, 10.4, brass)
    for s in (-1, 1):
        r.box(s*4.26, -.85, 0, 1.18, 5.32, 9.1, brass)
        r.box(s*5, -.85, 0, .87, 5.2, 6.6, brass)
        r.box(s*5.62, 3.1, 0, 4.48, 1.08, 1.48, handle, turn=(0, 0, -s*14))
        r.box(s*7.54, 1.42, 0, 1.15, 3.2, 1.35, handle)
        r.box(s*6.43, -.46, 0, 3.12, 1.05, 1.23, handle, turn=(0, 0, s*28))
    r.box(0, 2.32, 0, 8.65, 1.23, 8.65, bevel)
    r.box(0, 3.36, 0, 6.48, 1.23, 6.48, neck)
    r.box(0, 4.14, 0, 5.9, .68, 5.9, seam)
    r.box(0, 4.93, 0, 7.8, 1.17, 7.8, rim)
    r.box(0, 5.95, 0, 5.8, 1.04, 5.8, bevel)
    r.box(0, 6.78, 0, 3.7, .81, 3.7, bevel)
    r.box(0, -.7, 5.27, 5.1, 5.1, .43, seam, turn=(0, 0, 45))
    r.box(0, -.7, 5.61, 4.95, 4.95, .54, rim, front=seal)
    r.save(.36, .32, 4.8, -60, palm=1.25)


if __name__ == "__main__":
    hand()
    cylinder()
    bell()
    vessel()
