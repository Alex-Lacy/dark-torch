"""Paint the hairy_one cuboids in model order. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

rng = Random(34)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
colors = {
    'wool': '604537', 'mane': '8e6849', 'ash': 'b89972', 'hoof': '302823',
    'horn': 'c3a57b', 'face': '46352c', 'eye': '271e1b', 'nose': '342523',
    'gullet': '360f13', 'hide': '49332b', 'ear': '885342',
}


def paint(u, v, w, h, d, material):
    base = ImageColor.getrgb('#' + colors[material])
    for face, (left, top, width, height) in enumerate((
        (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
        (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)
    )):
        for x in range(width):
            lock = rng.randrange(-13, 14)
            for y in range(height):
                point = (u+left+x, v+top+y)
                t = y / max(1, height-1)
                shade = (14, -19, -6, 0, -6, -9)[face] + rng.randrange(-7, 8)
                shade += lock + int(13 - 25*t)
                if material in ('wool', 'mane', 'plume', 'wing'):
                    if (y + x % 3) % 5 == 0:
                        shade += 19
                    if y == height-1 and x % 3 == 1 and face >= 2:
                        shade -= 22
                ink = None
                lit = False
                if material == 'horn':
                    shade += (-42, 9, -6)[y % 3] if face >= 2 else 0
                if material == 'eye' and face in (2, 3, 4) and y == 1:
                    ink = 'ffcf65' if x != 1 else 'ffed9b'
                    lit = True
                if material == 'nose' and face == 3:
                    if y == 0 and x in (0, width-1):
                        ink = '110d0b'
                    elif y == height-1:
                        ink = '160e0c'
                if material == 'hoof' and face == 3 and x == width//2:
                    ink = '130f10'
                if material == 'gullet' and face == 3:
                    edge = min(y, height-1-y)
                    ink = '220e0d' if edge else '96392a'
                    if edge == 1 or edge == 2 and x % 2:
                        ink = 'e5bc85'
                    if edge == 3 and 1 < x < width-2:
                        ink, lit = 'ff6431', True
                rgb = ImageColor.getrgb('#' + ink) if ink else tuple(
                    max(5, min(255, c+shade)) for c in base)
                skin.putpixel(point, rgb)
                if lit:
                    glow.putpixel(point, rgb)


paint(0, 0, 10, 8, 10, 'wool')  # body
paint(40, 0, 11, 13, 10, 'wool')  # spine
paint(82, 0, 12, 8, 12, 'mane')  # spine
paint(130, 0, 8, 4, 9, 'ash')  # spine
paint(164, 0, 11, 10, 10, 'wool')  # mantle
paint(206, 0, 9, 11, 6, 'mane')  # mantle
paint(236, 0, 6, 5, 4, 'wool')  # mantle
paint(0, 23, 8, 8, 2, 'gullet')  # throat
paint(20, 23, 8, 8, 8, 'face')  # head
paint(52, 23, 4, 5, 5, 'ash')  # head
paint(70, 23, 6, 4, 5, 'mane')  # head
paint(92, 23, 5, 3, 4, 'nose')  # head
paint(110, 23, 4, 2, 6, 'face')  # jaw
paint(130, 23, 3, 5, 2, 'wool')  # jaw
paint(140, 23, 3, 2, 2, 'eye')  # leftEye
paint(150, 23, 2, 6, 2, 'ear')  # leftEar
paint(158, 23, 3, 8, 3, 'horn')  # leftHorn
paint(170, 23, 2, 7, 2, 'horn')  # leftHook
paint(178, 23, 1, 5, 1, 'horn')  # leftTip
paint(182, 23, 3, 9, 4, 'ash')  # leftLock
paint(196, 23, 2, 5, 3, 'mane')  # leftLock
paint(206, 23, 5, 11, 6, 'wool')  # leftThigh
paint(228, 23, 4, 7, 3, 'mane')  # leftThigh
paint(242, 23, 3, 6, 3, 'hide')  # leftShin
paint(0, 40, 2, 5, 2, 'ash')  # leftShin
paint(8, 40, 4, 3, 5, 'hoof')  # leftHoof
paint(26, 40, 6, 9, 7, 'mane')  # leftArm
paint(52, 40, 5, 8, 5, 'wool')  # leftArm
paint(72, 40, 4, 7, 3, 'ash')  # leftArm
paint(86, 40, 3, 11, 4, 'hide')  # leftWrist
paint(100, 40, 4, 6, 5, 'mane')  # leftWrist
paint(118, 40, 4, 3, 5, 'hoof')  # leftWrist
paint(136, 40, 1, 4, 2, 'hoof')  # leftDigits
paint(142, 40, 2, 3, 2, 'hoof')  # leftDigits
paint(150, 40, 3, 2, 2, 'eye')  # rightEye
paint(160, 40, 2, 6, 2, 'ear')  # rightEar
paint(168, 40, 3, 8, 3, 'horn')  # rightHorn
paint(180, 40, 2, 7, 2, 'horn')  # rightHook
paint(188, 40, 1, 5, 1, 'horn')  # rightTip
paint(192, 40, 3, 9, 4, 'ash')  # rightLock
paint(206, 40, 2, 3, 3, 'mane')  # rightLock
paint(216, 40, 5, 11, 6, 'wool')  # rightThigh
paint(238, 40, 4, 7, 3, 'mane')  # rightThigh
paint(0, 57, 3, 6, 3, 'hide')  # rightShin
paint(12, 57, 2, 5, 2, 'ash')  # rightShin
paint(20, 57, 4, 3, 5, 'hoof')  # rightHoof
paint(38, 57, 6, 9, 7, 'mane')  # rightArm
paint(64, 57, 5, 8, 5, 'wool')  # rightArm
paint(84, 57, 4, 7, 3, 'ash')  # rightArm
paint(98, 57, 3, 11, 4, 'hide')  # rightWrist
paint(112, 57, 4, 6, 5, 'mane')  # rightWrist
paint(130, 57, 4, 3, 5, 'hoof')  # rightWrist
paint(148, 57, 1, 4, 2, 'hoof')  # rightDigits
paint(154, 57, 2, 3, 2, 'hoof')  # rightDigits

out = Path('src/main/resources/assets/darktorch/textures/entity/malkuth')
out.mkdir(parents=True, exist_ok=True)
skin.save(out / 'hairy_one.png')
glow.save(out / 'hairy_one_glow.png')
