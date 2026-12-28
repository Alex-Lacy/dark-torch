"""Paint the Glutton's shared hide, cloth, face and ember islands."""
from pathlib import Path
from random import Random
from PIL import Image, ImageDraw

out = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
out.mkdir(parents=True, exist_ok=True)
rng = Random(472)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
draw = ImageDraw.Draw(skin)


def tint(color, delta):
    return tuple(max(0, min(255, c + delta)) for c in color)


def field(x, y, w, h, base, depth):
    # Large broken patches with small flakes on their edges.
    patches = {}
    for j in range(h):
        for i in range(w):
            shade = rng.choice([-5, 0, 0, 0, 5])
            for size in (3, 8):
                key = size, i // size, j // size
                if key not in patches:
                    patches[key] = rng.randrange(-9, 10)
                shade += patches[key]
            skin.putpixel((x+i, y+j), tint(base, shade - int(depth*j/h)))


# The front of every lobe maps the midline to u=99 and the pivot to v=100.
# Sides share the gradient. Leave the top of the atlas for bone and ash.
field(0, 0, 256, 110, (151, 151, 141), 0)
for y in range(110):
    for x in range(256):
        strain = max(0, 1 - abs(y-77)/25)
        shadow = min(1, max(0, (y-83)/20))
        noise = skin.getpixel((x, y))[0] - 151
        shade = noise - int(58*shadow) - 18*int(y in (96, 97, 103))
        color = (145 + int(32*strain), 145 + int(19*strain - 12*shadow),
                 139 - int(5*strain + 7*shadow))
        draw.point((x, y), tint(color, shade))

# Fine branches run towards the collar from the pulled stitches.
for path in (
    [(88, 82), (87, 77), (83, 74), (83, 69), (87, 65), (87, 60), (93, 54), (93, 49)],
    [(83, 70), (79, 68), (78, 64), (74, 62)],
    [(96, 81), (96, 76), (93, 72), (94, 68)],
    [(106, 82), (107, 76), (112, 71), (112, 66), (109, 62), (110, 57), (105, 51)],
    [(112, 69), (118, 64), (118, 60)],
    [(109, 62), (105, 59), (105, 55)],
):
    draw.line(path, (140, 121, 103), width=3)
    draw.line(path, (93, 78, 70))

for _ in range(115):
    x, y = rng.randrange(240), rng.randrange(86, 107)
    for i in range(rng.randrange(2, 13)):
        p = x+i, y+int(i > 6)
        draw.point(p, tint(skin.getpixel(p)[:3], -21))

field(0, 111, 181, 39, (48, 54, 53), 24)
for _ in range(155):
    x, y = rng.randrange(180), rng.randrange(111, 144)
    draw.line((x, y, x, y+rng.randrange(1, 7)), rng.choice(["#161b1c", "#414543"]))
field(0, 151, 96, 44, (150, 134, 124), 42)
for x in (183, 205, 227):
    field(x, 120, 16, 26, (174, 171, 150), 39)
    draw.line((x+4, 124, x+4, 145), "#998e80")
    draw.line((x+6, 124, x+6, 145), "#bdb599")

field(100, 155, 54, 24, (226, 224, 205), 37)
field(160, 155, 40, 13, (74, 50, 45), 30)
field(100, 182, 42, 15, (178, 157, 141), 52)
field(150, 182, 32, 10, (93, 55, 47), 43)
# The brows rise toward the nose. Leave one cold glint inside each socket.
face = [
    "..............",
    "....bb..bb....",
    "..bb......bb..",
    ".sssss..sssss.",
    "s####ssss####s",
    "s##*##ss##*##s",
    "s##o##ss##o##s",
    ".####s..s####.",
    ".sbsb....bsbs.",
    "..b..ssss..b..",
    "..b.s####s.b..",
]
palette = dict(b="#776c60", s="#4c4843", o="#aba697")
palette.update({"#": "#141719", "*": "#fff5d7"})
for y, row in enumerate(face):
    for x, c in enumerate(row):
        if c in palette:
            draw.point((113+x, 168+y), palette[c])
for x in (171, 172, 175, 178):
    draw.point((x, 167), "#ddd2ac")
draw.line((112, 193, 119, 193), "#332421")

# Paint all six faces of both ember cubes, including their caps.
for u, w, h in ((0, 14, 12), (60, 10, 16)):
    for x, y, height in ([(u+i*w, 195+w, h) for i in range(4)] +
                         [(u+i*w, 195, w) for i in (1, 2)]):
        for j in range(height):
            for i in range(w):
                radius = max(abs((2*i+1)/w-1), abs((2*j+1)/height-1))
                color = ["#fffde2", "#fff7b1", "#ffb431", "#ff6814", "#d83609"][
                    min(4, int(radius*4 + rng.random()*0.8))]
                for canvas in (skin, glow):
                    ImageDraw.Draw(canvas).point((x+i, y+j), color)

# Discoloured nail plates on the three short toes of each foot.
field(101, 130, 24, 13, (157, 135, 120), 47)
draw.rectangle((109, 139, 112, 142), "#57473d")
draw.rectangle((110, 139, 111, 140), "#baaa8c")

skin.save(out / "glutton.png")
glow.save(out / "glutton_glow.png")
