"""Paint the moon_dog atlas in Minecraft box UV order."""
from pathlib import Path
from random import Random

from PIL import Image

out = Path("src/main/resources/assets/darktorch/textures/entity/yesod")
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(79)
colors = {
    "silver": "a2b6c2", "chest": "d6e5e6", "slate": "586c80", "paw": "344357",
    "mask": "99adbc", "nose": "172234", "mouth": "552f41", "halo": "c6dce4",
    "flare": "deeff4", "tuft": "7991a5", "shell": "62788e", "muzzle": "d5dedf",
}


def box(material, u, v, w, h, d):
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for face, (dx, dy, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                p = u+dx+x, v+dy+y
                front = face == 3
                edge = min(x, width-1-x)
                ink = colors[material]
                shine = False
                tone = [12, -23, -6, 0, -6, -9][face] + rng.randrange(-7, 8)
                if face >= 2:
                    tone -= int(19*y/height)
                if material == "mask" and front:
                    if y == 1 and edge in (0, 1):
                        ink = "ecfaff"
                    if y in (2, 3) and edge < 2:
                        ink = "111725"
                        if edge == 1 and y == 2:
                            ink, shine = "eaffff", True
                    if y >= 4 and edge == 0:
                        ink = "dae7e7"
                elif material in ("flare", "halo", "shell", "silver", "tuft", "slate"):
                    if y < height//2 + (x*7 % 3):
                        tone -= 24
                    if front and ((material == "halo" and y == 0) or
                                  (material == "flare" and y <= 2-edge//2)):
                        ink = "f5ffff"
                        shine = edge > 0
                    if material == "shell" and front and y > 0 and edge:
                        ink = "b28990"
                rgb = bytes.fromhex(ink)
                skin.putpixel(p, tuple(max(0, min(255, c+tone)) for c in rgb)+(255,))
                if shine:
                    glow.putpixel(p, (231, 253, 255, 255))


box("silver", 0, 0, 7, 9, 9)  # body
box("tuft", 32, 0, 6, 6, 8)  # body
box("silver", 60, 0, 7, 8, 5)  # body
box("chest", 84, 0, 6, 9, 5)  # body
box("chest", 106, 0, 4, 8, 6)  # neck
box("mask", 0, 18, 6, 6, 6)  # head
box("muzzle", 24, 18, 4, 2, 5)  # head
box("nose", 42, 18, 3, 1, 1)  # head
box("mouth", 50, 18, 3, 1, 4)  # jaw
box("shell", 64, 18, 3, 5, 2)  # earRight
box("slate", 74, 18, 1, 1, 2)  # earRight
box("shell", 80, 18, 3, 5, 2)  # earLeft
box("slate", 90, 18, 1, 1, 2)  # earLeft
box("halo", 96, 18, 5, 6, 2)  # ruff0
box("halo", 110, 18, 5, 6, 2)  # ruff1
box("flare", 0, 30, 5, 6, 2)  # ruff2
box("halo", 14, 30, 5, 6, 2)  # ruff3
box("halo", 28, 30, 5, 6, 2)  # ruff4
box("halo", 42, 30, 5, 6, 2)  # ruff5
box("flare", 56, 30, 5, 6, 2)  # ruff6
box("halo", 70, 30, 5, 6, 2)  # ruff7
box("slate", 84, 30, 3, 3, 7)  # tail
box("silver", 104, 30, 4, 4, 7)  # brush
box("chest", 0, 41, 2, 2, 3)  # brush
box("silver", 10, 41, 3, 8, 4)  # foreRight
box("slate", 24, 41, 2, 7, 2)  # foreRightShin
box("paw", 32, 41, 2, 1, 2)  # foreRightPaw
box("paw", 40, 41, 3, 1, 3)  # foreRightPaw
box("silver", 52, 41, 3, 8, 5)  # hindRight
box("slate", 68, 41, 2, 7, 2)  # hindRightShin
box("paw", 76, 41, 2, 2, 2)  # hindRightPaw
box("paw", 84, 41, 3, 1, 3)  # hindRightPaw
box("silver", 96, 41, 3, 8, 4)  # foreLeft
box("slate", 110, 41, 2, 7, 2)  # foreLeftShin
box("paw", 118, 41, 2, 1, 2)  # foreLeftPaw
box("paw", 0, 54, 3, 1, 3)  # foreLeftPaw
box("silver", 12, 54, 3, 8, 5)  # hindLeft
box("slate", 28, 54, 2, 7, 2)  # hindLeftShin
box("paw", 36, 54, 2, 2, 2)  # hindLeftPaw
box("paw", 44, 54, 3, 1, 3)  # hindLeftPaw

skin.save(out / "moon_dog.png")
glow.save(out / "moon_dog_glow.png")
