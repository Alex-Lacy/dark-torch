"""Draw the runner's ash strata, scattered cinders and gold inlay."""
from pathlib import Path
from random import Random

from PIL import Image

skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(313)
ash = ["#171b20", "#252b30", "#333a40", "#424b51", "#566065",
       "#727b7d", "#969d9b", "#b7bbb4", "#dad9cd", "#f4edda"]
gold = ["#cf802d", "#ffbf46", "#ffdf74", "#fff2a6"]


def dust(u, v, w, h, d, top, bottom, mark=""):
    for x in range(2 * (w + d)):
        for y in range(-d, h):
            if y < 0 and not d <= x < d + 2 * w:
                continue
            t = max(0, y) / max(1, h - 1)
            level = round(top + (bottom - top) * t)
            level += rng.choice([-1, 0, 0, 0, 0, 1, 2])
            if y < 0:
                level += 1 if x < d + w else bottom - top - 2
            elif x in (0, d, d + w, 2 * d + w):
                level += 1
            point = u + x, v + d + y
            skin.putpixel(point, rgb(ash[min(9, max(0, level))]))
            i = x % (w + d) - d
            if (mark == "sand" or
                    mark == "ring" and y == 1 or
                    mark == "touch" and y == 2 and i == 0 or
                    mark == "heel" and y == 0 and x >= 2 * d + w or
                    mark == "lane" and i >= 0 and y == min(i, w - 1 - i) or
                    mark == "spark" and y == 0):
                color = rgb(rng.choice(gold))
                skin.putpixel(point, color)
                glow.putpixel(point, color)


def rgb(code):
    return tuple(bytes.fromhex(code[1:])) + (255,)



# body
dust(0, 0, 6, 3, 4, 2, 4)

# torso
dust(21, 0, 5, 3, 3, 4, 2)
dust(38, 0, 7, 2, 4, 7, 4, 'lane')
dust(61, 0, 1, 4, 3, 4, 2)
dust(70, 0, 1, 4, 3, 4, 2)
dust(79, 0, 3, 2, 2, 2, 3)

# sand
dust(90, 0, 3, 1, 1, 6, 6, 'sand')
dust(99, 0, 1, 1, 1, 5, 5, 'sand')
dust(104, 0, 3, 1, 1, 6, 6, 'sand')

# head
dust(0, 8, 6, 5, 6, 6, 1)
dust(25, 8, 4, 1, 5, 2, 1)
dust(44, 8, 5, 1, 5, 8, 7)
dust(65, 8, 3, 1, 2, 8, 7)
dust(76, 8, 1, 1, 1, 7, 6)
dust(81, 8, 4, 3, 1, 6, 3)

# leftWake
dust(92, 8, 2, 2, 4, 7, 4)
dust(105, 8, 1, 1, 2, 8, 7)

# leftDrift
dust(112, 8, 1, 1, 3, 5, 4)
dust(121, 8, 1, 1, 1, 7, 7, 'spark')
dust(0, 20, 1, 1, 1, 6, 5)
dust(5, 20, 1, 1, 1, 8, 6)

# leftDust
dust(10, 20, 1, 1, 1, 5, 4)
dust(15, 20, 1, 1, 1, 7, 5)

# leftSocket

# leftArm
dust(20, 20, 3, 5, 3, 7, 3)
dust(33, 20, 2, 3, 2, 3, 2)

# leftForearm
dust(42, 20, 3, 4, 3, 5, 2, 'ring')
dust(55, 20, 2, 2, 2, 2, 4)

# leftHand
dust(64, 20, 2, 3, 3, 5, 8, 'touch')
dust(75, 20, 1, 2, 1, 5, 6)

# leftThigh
dust(80, 20, 3, 5, 4, 3, 5)
dust(95, 20, 2, 2, 3, 4, 2)

# leftShin
dust(106, 20, 3, 4, 3, 6, 3, 'lane')
dust(119, 20, 2, 3, 2, 3, 1)

# leftFoot
dust(0, 30, 3, 2, 4, 4, 2, 'heel')

# rightWake
dust(15, 30, 2, 2, 4, 7, 4)
dust(28, 30, 1, 1, 2, 8, 7)

# rightDrift
dust(35, 30, 1, 1, 3, 5, 4)
dust(44, 30, 1, 1, 1, 7, 7, 'spark')
dust(49, 30, 1, 1, 1, 6, 5)
dust(54, 30, 1, 1, 1, 8, 6)

# rightDust
dust(59, 30, 1, 1, 1, 5, 4)
dust(64, 30, 1, 1, 1, 7, 5)

# rightSocket

# rightArm
dust(69, 30, 3, 5, 3, 7, 3)
dust(82, 30, 2, 3, 2, 3, 2)

# rightForearm
dust(91, 30, 3, 4, 3, 5, 2, 'ring')
dust(104, 30, 2, 2, 2, 2, 4)

# rightHand
dust(113, 30, 2, 3, 3, 5, 8, 'touch')
dust(124, 30, 1, 2, 1, 5, 6)

# rightThigh
dust(0, 39, 3, 5, 4, 3, 5)
dust(15, 39, 2, 2, 3, 4, 2)

# rightShin
dust(26, 39, 3, 4, 3, 6, 3, 'lane')
dust(39, 39, 2, 3, 2, 3, 1)

# rightFoot
dust(48, 39, 3, 2, 4, 4, 2, 'heel')

folder = Path("src/main/resources/assets/darktorch/textures/entity/keter")
skin.save(folder / "ash_runner.png")
glow.save(folder / "ash_runner_glow.png")
