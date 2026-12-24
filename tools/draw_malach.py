"""Draw the Swordbearer's marble, battle damage and emissive inlay."""
from pathlib import Path
from random import Random

from PIL import Image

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
    "ray_3_52_1": (3, 52, 1, 36, 0),
    "ray_3_49_1": (3, 49, 1, 62, 0),
    "ray_3_46_1": (3, 46, 1, 70, 0),
    "ray_3_43_1": (3, 43, 1, 124, 0),
}

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/tiferet"
STONE = ["736454", "978675", "baaa91", "d1c2a7", "e2d6bd", "f0e7d2", "fff9e8"]
GOLD = ["613514", "90531a", "bb7921", "db9a29", "efb83c", "ffda66", "fff5ad"]


def rgb(code):
    return tuple(bytes.fromhex(code))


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
            seam = rng.randrange(width)
            crack = damage.randrange(width)
            for y in range(height):
                seam += rng.choice([-1, 0, 0, 1, 1])
                crack += damage.choice([-1, -1, 0, 1])
                for x in range(width):
                    pos = u+ox+x, v+oy+y
                    a, b = min(x, width-1-x), min(y, height-1-y)
                    tone = [6, 2, 4, 5, 4, 4][side]
                    gold = kind in ("gold", "grip", "sun", "ray")
                    lit = kind == "ray"
                    if kind in ("fold", "hem", "sleeve", "pleat", "veil", "mantle"):
                        tone += [-2, -1, 1, 0, 0][(x+y//13) % 5]
                        if kind == "hem" and y >= height-3:
                            gold = True
                            tone = 2 if b == 0 else 5
                    elif kind in ("feather", "quill", "ridge"):
                        tone += min(0, a-2) + int(a == 2)
                        if (y-a) % 7 == 0:
                            tone -= 1
                        if b == 0:
                            tone -= 2
                        if kind == "quill" and y+a == height-3:
                            gold = True
                    elif kind == "sun":
                        r = abs(2*x-width+1)+abs(2*y-height+1)
                        tone = 6 if r <= width//2 else 1 if r <= width else 4
                        lit = r <= width//2
                    elif kind == "face" and side == 3:
                        tone = 5 - int(a == 0) - int(y < 5)
                        if y == 5 and 1 <= a <= 3:
                            tone = 0
                            lit = a == 2
                        if y == 6 and a == 2:
                            gold = True
                        if y == 9 and a >= 3:
                            tone = 2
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
                    if height >= 9 and kind not in ("face", "ray", "blade"):
                        if x == seam % width and (y+ox) % 21 < 12:
                            gold = lit = True
                            tone = 5
                    tone += rng.choice([0, 0, 0, 0, -1, 1])
                    if worn and not gold and height >= 4:
                        if x == crack % width and y % 14 < 9:
                            tone = damage.choice([-1, 0, 1])
                        elif damage.random() < .09:
                            tone -= 2
                    skin.putpixel(pos, rgb((GOLD if gold else STONE)[max(0, min(6, tone))]))
                    if lit:
                        glow.putpixel(pos, rgb("fffac2" if (x+y) % 4 else "ffcb42"))
    return skin, glow


if __name__ == "__main__":
    OUT.mkdir(exist_ok=True, parents=True)
    whole, light = draw(False)
    whole.save(OUT / "malach.png")
    draw(True)[0].save(OUT / "malach_chipped.png")
    light.save(OUT / "malach_glow.png")
