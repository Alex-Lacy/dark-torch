"""Draw the Swordbearer's marble, battle damage and emissive inlay."""
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

# Width, height, depth, atlas origin. Opposite limbs share their carving.
ATLAS = {
    "fold_14_26_10": (14, 26, 10, 178, 0),
    "mantle_18_12_12": (18, 12, 12, 16, 94),
    "belt_15_4_11": (15, 4, 11, 0, 138),
    "gold_20_3_13": (20, 3, 13, 116, 119),
    "sash_6_21_2": (6, 21, 2, 120, 94),
    "sun_8_8_2": (8, 8, 2, 0, 153),
    "fold_12_26_3": (12, 26, 3, 72, 61),
    "rock_8_3_6": (8, 3, 6, 44, 153),
    "rock_3_2_4": (3, 2, 4, 98, 153),
    "rock_2_2_3": (2, 2, 3, 182, 153),
    "face_10_12_10": (10, 12, 10, 152, 94),
    "veil_12_5_12": (12, 5, 12, 12, 119),
    "gold_13_2_13": (13, 2, 13, 52, 138),
    "veil_11_11_4": (11, 11, 4, 104, 138),
    "nose_2_4_2": (2, 4, 2, 112, 153),
    "sun_3_4_1": (3, 4, 1, 192, 153),
    "veil_3_10_7": (3, 10, 7, 60, 119),
    "gold_3_4_2": (3, 4, 2, 120, 153),
    "fold_8_19_10": (8, 19, 10, 102, 61),
    "pleat_4_17_2": (4, 17, 2, 0, 119),
    "fold_3_16_10": (3, 16, 10, 220, 61),
    "hem_8_16_12": (8, 16, 12, 150, 61),
    "pleat_4_14_2": (4, 14, 2, 182, 119),
    "hem_3_15_12": (3, 15, 12, 190, 61),
    "foot_7_4_12": (7, 4, 12, 194, 119),
    "sleeve_7_17_7": (7, 17, 7, 76, 94),
    "mantle_9_8_9": (9, 8, 9, 80, 119),
    "gold_10_2_10": (10, 2, 10, 190, 138),
    "stone_6_14_6": (6, 14, 6, 224, 94),
    "cuff_7_6_7": (7, 6, 7, 162, 138),
    "fist_6_6_6": (6, 6, 6, 230, 138),
    "stone_2_4_3": (2, 4, 3, 88, 153),
    "feather_9_40_5": (9, 40, 5, 96, 0),
    "ridge_7_34_7": (7, 34, 7, 132, 0),
    "gold_4_27_2": (4, 27, 2, 138, 61),
    "feather_5_57_4": (5, 57, 4, 0, 0),
    "quill_5_18_3": (5, 18, 3, 208, 94),
    "feather_5_52_4": (5, 52, 4, 18, 0),
    "quill_5_19_3": (5, 19, 3, 192, 94),
    "feather_5_47_4": (5, 47, 4, 44, 0),
    "quill_5_20_3": (5, 20, 3, 136, 94),
    "feather_5_42_4": (5, 42, 4, 78, 0),
    "quill_5_21_3": (5, 21, 3, 104, 94),
    "feather_5_37_4": (5, 37, 4, 160, 0),
    "quill_5_22_3": (5, 22, 3, 0, 94),
    "grip_2_2_12": (2, 2, 12, 134, 138),
    "sun_4_4_4": (4, 4, 4, 72, 153),
    "gold_16_3_3": (16, 3, 3, 130, 153),
    "sun_6_4_6": (6, 4, 6, 20, 153),
    "blade_5_2_31": (5, 2, 31, 0, 61),
    "edge_3_2_4": (3, 2, 4, 168, 153),
    "gold_1_2_2": (1, 2, 2, 200, 153),
    "chin_6_4_2": (6, 4, 2, 0, 230),
    "wave_7_3_12": (7, 3, 12, 16, 230),
    "brow_4_1_2": (4, 1, 2, 54, 230),
    "drape_4_20_3": (4, 20, 3, 66, 230),
}

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/tiferet"
STONE = ["736454", "978675", "bfb5a1", "dad2bc", "eee6d6", "f7f3e8", "fffef6"]
GOLD = ["613514", "90531a", "bb7921", "db9a29", "efb83c", "ffda66", "fff5ad"]


def rgb(code):
    return tuple(bytes.fromhex(code))


def aureole():
    """Radiant feathers around a sun eye. Each vane has a hollow central lancet."""
    wing = Image.new("RGBA", (54, 64))
    pen = ImageDraw.Draw(wing)
    amber, honey, ivory = "#ffae22", "#ffdb54", "#ffffcf"
    clear = (0, 0, 0, 0)
    for tip, elbow, root in [
        ((44, 0), (39, 14), (23, 24)),
        ((53, 10), (47, 23), (33, 28)),
        ((53, 27), (48, 35), (36, 38)),
        ((49, 43), (41, 48), (31, 44)),
        ((39, 56), (30, 54), (24, 46)),
        ((27, 63), (19, 56), (16, 45)),
    ]:
        tx, ty = tip
        ex, ey = elbow
        rx, ry = root
        # Offset the inner edge towards the next vane.
        dx, dy = round((ry-ty)*.32), round((tx-rx)*.32)
        pen.polygon([(6, 36), root, elbow, tip, (ex-dx, ey-dy),
                     (rx-dx, ry-dy)], honey, amber)
        pen.line([(6, 36), (rx-dx//2, ry-dy//2), (ex-dx//2, ey-dy//2), tip], ivory, 2)
        pen.line([(rx, ry), (ex-dx//3, ey-dy//3), tip], ivory)
    pen.polygon([(4, 36), (22, 22), (31, 13), (32, 25), (45, 31),
                 (33, 41), (23, 51)], honey, ivory)
    pen.polygon([(10, 36), (31, 24), (44, 31), (31, 42)], clear)
    pen.polygon([(12, 36), (31, 27), (42, 31), (31, 39)], ivory)
    pen.ellipse((27, 28, 35, 37), amber)
    pen.polygon([(31, 29), (33, 33), (31, 36), (29, 33)], ivory)
    return wing


def repaired(kind, w, h, side, x, y):
    """Continue fractures round the side faces, using the front edge as datum."""
    if side < 2:
        return False
    # Unwrap the four upright faces. The back runs in the opposite direction.
    across = [0, 0, 0, x, w-1, w-1-x][side]
    if kind == "feather" and w == 5:
        # The five feather roots step up 2.4 pixels at a time. Trace a single
        # descending break across the exposed shafts below their coverts.
        i = (57-h)//5
        line = [33, 32, 31, 31, 30][i] - (0, 1, 1, 2, 3)[across]
        return y == line or (i == 2 and y in (30, 31, 32, 33) and across == y-29)
    if kind == "stone" and h == 14:
        return y == (5, 5, 4, 3, 3, 2)[across]
    if kind == "mantle" and w == 18:
        return y == (2, 3, 3, 4, 5, 5, 6, 7, 7, 8, 9, 8, 8, 7, 6, 6, 5, 4)[across]
    return False


def draw(worn):
    skin = Image.new("RGBA", (256, 256))
    glow = Image.new("RGBA", skin.size)
    rng = Random(613)
    damage = Random(982)
    for key, (w, h, d, u, v) in ATLAS.items():
        kind = key.split("_")[0]
        faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
                 (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
        for side, (ox, oy, width, height) in enumerate(faces):
            crack = damage.randrange(width)
            for y in range(height):
                crack += damage.choice([-1, -1, 0, 1])
                for x in range(width):
                    pos = u+ox+x, v+oy+y
                    a, b = min(x, width-1-x), min(y, height-1-y)
                    tone = [6, 2, 4, 5, 4, 4][side]
                    gold = kind in ("gold", "grip", "sun")
                    lit = False
                    if kind in ("fold", "hem", "sleeve", "pleat", "veil", "mantle"):
                        tone += (-1, 0, 0, 1, 0, 0, 0)[(x+y//10) % 7]
                        if kind == "veil":
                            strand = abs(2*x-width+1)//2
                            tone = (2, 4, 5, 4, 3)[(strand+y//4) % 5]
                        if kind == "mantle":
                            tone -= int(y < 3 or a == 0)
                        if kind == "hem" and side >= 2 and y >= height-3:
                            gold = True
                            tone = 2 if b == 0 else 5
                    elif kind in ("feather", "quill", "ridge"):
                        tone = 4 if a == 0 else 5
                        if b < 2 or (kind == "quill" and y > height-4+a):
                            tone -= 1
                        if kind == "ridge":
                            tone += int(a == 2)
                    elif kind == "wave":
                        tone = (3, 5, 5, 4, 3, 4)[(x+y//2) % 6] if side < 2 else (5, 4, 3)[y%3]
                    elif kind == "drape":
                        tone = 6 if a else 3
                    elif kind == "chin" and side == 3:
                        tone = [4, 2, 6, 4][y] if a else 5
                    elif key == "gold_3_4_2":
                        gold = y == 3 or (x == 1 and y == 2)
                        tone = 4 if a else 3
                    elif kind == "brow":
                        tone = 3 if side == 1 else 5
                    elif kind == "sun":
                        r = abs(2*x-width+1)+abs(2*y-height+1)
                        tone = 6 if r <= width//2 else 1 if r <= width else 4
                        lit = r <= width//2
                    elif kind == "face" and side == 3:
                        tone = 5 - int(a == 0) - int(y < 5)
                        if y == 5 and 1 <= a <= 3:
                            tone = 0
                            gold = lit = a == 2
                        if y == 6 and a in (1, 2, 3):
                            tone = 3
                        if y == 7 and a in (1, 2):
                            tone = 6
                    elif kind == "rock":
                        tone = rng.randrange(4)
                    elif kind in ("blade", "edge"):
                        tone = 6 if a == 0 else 2
                        gold = lit = a == 2
                    elif kind in ("cuff", "belt"):
                        gold = True
                        tone = 5 if b == 0 else 1 if x % 4 else 4
                    elif kind == "fist":
                        tone -= 2 * (x % 2 == 0 and b > 0)
                    elif gold:
                        tone = 3 + (x//2+y) % 3
                    if repaired(kind, w, h, side, x, y):
                        gold = lit = True
                        tone = 3
                    elif kind not in ("face", "chin", "brow"):
                        tone -= int(rng.randrange(12) == 0)
                    if worn and not gold and height >= 4:
                        if x == crack and y % 19 < 10:
                            tone = damage.choice([-1, 0, 1])
                        elif damage.random() < .025:
                            tone -= 2
                    skin.putpixel(pos, rgb((GOLD if gold else STONE)[max(0, min(6, tone))]))
                    if lit:
                        glow.putpixel(pos, rgb("ffda50" if kind != "face" else "fffbc0"))
    wing = aureole()
    mirror = wing.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    for layer in (skin, glow):
        layer.paste(mirror, (1, 165))
        layer.paste(wing, (56, 165))
        layer.paste(wing, (111, 165))
        layer.paste(mirror, (166, 165))
    return skin, glow


if __name__ == "__main__":
    OUT.mkdir(exist_ok=True, parents=True)
    whole, light = draw(False)
    whole.save(OUT / "malach.png")
    draw(True)[0].save(OUT / "malach_chipped.png")
    light.save(OUT / "malach_glow.png")
