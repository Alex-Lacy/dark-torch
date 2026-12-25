"""Paint the mare model's unfolded cubes, including the emissive overlay."""
from pathlib import Path
from random import Random

from PIL import Image

# Part, material, UV origin, width, height, depth
BOXES = [
    ('husk', 'ash', 0, 0, 10, 7, 13),
    ('husk', 'dark', 46, 0, 8, 3, 10),
    ('husk', 'bone', 82, 0, 6, 2, 11),
    ('neck', 'ash', 116, 0, 5, 13, 6),
    ('neck', 'dark', 138, 0, 2, 11, 3),
    ('throat', 'bone', 148, 0, 4, 13, 4),
    ('throat', 'ash', 164, 0, 3, 10, 3),
    ('head', 'mask', 176, 0, 10, 9, 7),
    ('head', 'ash', 210, 0, 8, 7, 3),
    ('head', 'mouth', 232, 0, 6, 3, 4),
    ('jaw', 'teeth', 0, 20, 5, 3, 5),
    ('earLeft', 'bone', 20, 20, 2, 8, 2),
    ('earLeft', 'dark', 28, 20, 1, 4, 1),
    ('threadLeft', 'ink', 32, 20, 1, 7, 1),
    ('ribLeft0', 'bone', 36, 20, 2, 6, 2),
    ('ribLeft1', 'bone', 44, 20, 2, 6, 2),
    ('ribLeft2', 'bone', 52, 20, 2, 6, 2),
    ('ribLeft3', 'bone', 60, 20, 2, 6, 2),
    ('foreLeft', 'ash', 68, 20, 3, 9, 3),
    ('foreLeftShin', 'leg', 80, 20, 2, 9, 2),
    ('foreLeftShin', 'hoof', 88, 20, 3, 3, 4),
    ('midLeft', 'ash', 102, 20, 3, 9, 3),
    ('midLeftShin', 'leg', 114, 20, 2, 9, 2),
    ('midLeftShin', 'hoof', 122, 20, 3, 3, 4),
    ('rearLeft', 'ash', 136, 20, 3, 9, 3),
    ('rearLeftShin', 'leg', 148, 20, 2, 9, 2),
    ('rearLeftShin', 'hoof', 156, 20, 3, 3, 4),
    ('earRight', 'bone', 170, 20, 2, 8, 2),
    ('earRight', 'dark', 178, 20, 1, 4, 1),
    ('threadRight', 'ink', 182, 20, 1, 5, 1),
    ('ribRight0', 'bone', 186, 20, 2, 6, 2),
    ('ribRight1', 'bone', 194, 20, 2, 6, 2),
    ('ribRight2', 'bone', 202, 20, 2, 6, 2),
    ('ribRight3', 'bone', 210, 20, 2, 6, 2),
    ('foreRight', 'ash', 218, 20, 3, 9, 3),
    ('foreRightShin', 'leg', 230, 20, 2, 9, 2),
    ('foreRightShin', 'hoof', 238, 20, 3, 3, 4),
    ('midRight', 'ash', 0, 32, 3, 9, 3),
    ('midRightShin', 'leg', 12, 32, 2, 9, 2),
    ('midRightShin', 'hoof', 20, 32, 3, 3, 4),
    ('rearRight', 'ash', 34, 32, 3, 9, 3),
    ('rearRightShin', 'leg', 46, 32, 2, 9, 2),
    ('rearRightShin', 'hoof', 54, 32, 3, 3, 4),
]

skin = Image.new("RGBA", (256, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(71)

PALETTE = {
    'ash': '545860 83898a abb0a9 cdd0c2',
    'bone': '989d99 cccdbf e7e6d6 fff9e6',
    'dark': '10121c 202432 343945 515862',
    'hoof': '11141b 232530 393b45 676762',
}


def pixel(mat, side, x, y, w, h):
    edge = min(x, w-1-x)
    lit = False
    if mat == 'mask' and side == 'front':
        face = [
            '1122332211',
            '1233333321',
            '2223333222',
            '1001221001',
            '0**0000**0',
            '10*0220*01',
            '2101331012',
            '2202222022',
            '1211001121',
        ][y][x]
        if face == '*':
            return (255, 242, 170), True
        return tuple(bytes.fromhex(['10121c', '979791', 'e7e6d6', 'fff9e6'][int(face)])), False
    if mat == 'leg':
        mat = 'dark' if y >= 5 else 'ash'
    if mat == 'teeth':
        mat = 'bone' if y or x % 2 == 0 else 'dark'
    if mat in ('ink', 'mouth'):
        mat = 'dark'
    if mat == 'mask':
        mat = 'bone'
    value = 2 + rng.choice([-1, 0, 0, 0, 1])
    if side == 'bottom' or y == h-1:
        value -= 1
    if side == 'top':
        value += 1
    if mat == 'ash' and h > 6 and y % 3 == 1:
        value -= 1
    return tuple(bytes.fromhex(PALETTE[mat].split()[max(0, min(3, value))])), lit

for part, material, u, v, w, h, d in BOXES:
    for side, left, top, width, height in [
        ("top", d, 0, w, d), ("bottom", d+w, 0, w, d),
        ("right", 0, d, d, h), ("front", d, d, w, h),
        ("left", d+w, d, d, h), ("back", 2*d+w, d, w, h)
    ]:
        for y in range(height):
            for x in range(width):
                color, lit = pixel(material, side, x, y, width, height)
                point = u+left+x, v+top+y
                skin.putpixel(point, color)
                if lit:
                    glow.putpixel(point, color)

folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/yesod"
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "mare.png")
glow.save(folder / "mare_glow.png")
