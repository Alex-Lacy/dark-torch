"""Repaint the Molten Calf using the box UVs in its Java layer."""
import re
from pathlib import Path

from PIL import Image, ImageColor, ImageDraw

ROOT = Path(__file__).resolve().parents[1] / "src/main"
MODEL = ROOT / "java/darktorch/client/MoltenCalfModel.java"
DEST = ROOT / "resources/assets/darktorch/textures/entity/hod"
GOLD = [ImageColor.getrgb("#" + c) for c in (
    "6d2c04 994407 bd6205 db8406 f3a40a ffbf10 ffd222 ffdf36 "
    "ffe652 fff080 fff8ac fffff0"
).split()]


def face(im, part, index, side, u, v, w, h):
    # The reflected light follows a sloping plane across each cast face.
    level = dict(top=9, bottom=5, front=8, back=7, left=7, right=7)[side]
    if part == "head" and index == 0:
        level += 1
    if part in ("belly", "tail_tip") or "tendon" in part:
        level -= 1
    if "hoof" in part:
        level -= 2
    if part == "jaw" or (part == "head" and index == 2):
        level -= 1
    if part == "ring" or (part == "body" and index >= 5):
        level += 2
    if part == "melt":
        level += 1
    for y in range(h):
        for x in range(w):
            a = (x + .5) / w
            if side == "right":
                a = 1 - a
            b = (y + .5) / h
            depth = b + .24 * a
            shade = level
            if side not in ("top", "bottom"):
                shade -= sum(depth > t for t in (.58, .86, 1.02))
                if a < .15 + b * .16 and w >= 6:
                    shade += 1
                if a > .89 and w >= 6:
                    shade -= 1
                # Reflected rim curls under the hanging folds of metal.
                lip = ((part.endswith("_thigh") and index == 1)
                       or (part == "belly" and index == 5)
                       or (part == "jaw" and index == 3))
                if lip and y == h - 2 - int(a < .2 or a > .8):
                    shade += 5
                elif y == h - 1 and h >= 4:
                    shade -= 2
                elif y == 0 and h >= 4:
                    shade += 1
                if x == int(b * 2) and w > 6 and .09 < b < .71:
                    shade += 3
                if "cannon" in part and b < .27 - a * .2:
                    shade -= 3
                if part == "jaw" and index == 0 and y == 0:
                    shade = 0
                if "ear" in part and side == "front" and 0 < y < h-1:
                    shade -= 3
            elif side == "top":
                if x == 0 or y == 0:
                    shade += 2
                elif a + b > 1.25:
                    shade -= 1
                if part == "vent" and 0 < x < w-1 and 0 < y < h-1:
                    shade = 0
            # Sand still lodged in the sheltered corners of the casting.
            if part in ("body", "belly", "sprue") and b > .72 and a > .73:
                shade -= int((x * 31 + y * 13 + x*y) % 11 < 3)
            im.putpixel((u+x, v+y), GOLD[max(0, min(shade, 11))])

    draw = ImageDraw.Draw(im)
    if part == "fore_left_ridge" and side == "left":
        for x, y in ((0, 2), (1, 5), (0, 9), (1, 11)):
            draw.line((u+x, v+y+5, u+x+5, v+y), GOLD[4])
            draw.line((u+x, v+y+6, u+x+5, v+y+1), GOLD[11])
    if part == "ring" and index == 4 and side in ("left", "right"):
        draw.rectangle((u+1, v+1, u+2, v+2), "#8c2817")
        draw.point((u+1, v+1), "#ff9671")


def main():
    skin = Image.new("RGBA", (512, 512))
    for line in MODEL.read_text().splitlines():
        if "addOrReplaceChild" in line:
            part = line.split('"')[1]
            index = 0
        if ".texOffs" not in line:
            continue
        u, v, _, _, _, w, h, d = [
            int(float(s)) for s in re.findall(r"-?\d+(?:\.\d+)?", line)
        ]
        for side, x, y, width, height in (
            ("top", d, 0, w, d), ("bottom", d+w, 0, w, d),
            ("right", 0, d, d, h), ("front", d, d, w, h),
            ("left", d+w, d, d, h), ("back", d+w+d, d, w, h),
        ):
            face(skin, part, index, side, u+x, v+y, width, height)
        index += 1
    skin.save(DEST / "molten_calf.png")
    Image.new("RGBA", skin.size).save(DEST / "molten_calf_glow.png")


if __name__ == "__main__":
    main()
