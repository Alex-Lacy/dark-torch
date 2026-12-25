"""Paint the amber facets and three shared discharge ramps."""
from pathlib import Path

from PIL import Image

DEST = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
skin = Image.new("RGBA", (32, 32))
glow = Image.new("RGBA", skin.size)
amber = ("481a10", "762610", "ab390d", "df5b08", "ff9013",
         "ffbb32", "ffdf70", "fffac1", "fffef3")


def dot(x, y, shade, lit=False):
    color = bytes.fromhex(amber[shade])
    skin.putpixel((x, y), tuple(color))
    if lit or shade >= 5:
        glow.putpixel((x, y), tuple(color))


def facet(u, v, width, top, bottom, sides):
    for k, face in enumerate((top, bottom)):
        for y, row in enumerate(face):
            for x, shade in enumerate(row):
                dot(u + (k + 1) * width + x, v + y, int(shade))
    for k, face in enumerate(sides):
        for y, row in enumerate(face):
            for x, shade in enumerate(row):
                dot(u + k * width + x, v + width + y, int(shade))


facet(0, 0, 5, ["45543", "56754", "55654", "45544", "34433"],
      ["12321", "23432", "23532", "12332", "01221"],
      [["34543", "23532", "12521", "01311"],
       ["46765", "35754", "24543", "12332"],
       ["43324", "53213", "42112", "31101"],
       ["45654", "36543", "25432", "13221"]])
facet(0, 10, 4, ["5665", "6755", "5654", "4544"], ["3343"] * 4,
      [["4543"], ["5655"], ["4333"], ["4554"]])
facet(16, 10, 4, ["3322"] * 4, ["1221", "2332", "1322", "0121"],
      [["1221"], ["2342"], ["2101"], ["1332"]])
facet(0, 16, 2, ["76", "65"], ["45", "54"], [["45"], ["65"], ["43"], ["54"]])
facet(10, 16, 2, ["32", "22"], ["01", "11"],
      [["21", "11"], ["32", "21"], ["10", "00"], ["22", "10"]])

# Short and long strokes use the same strip of hot metal.
for i, ramp in enumerate(("67867675", "45565454", "56547544")):
    for x, shade in enumerate(ramp):
        for y in range(2):
            dot(x, 22 + i * 3 + y, int(shade), True)

DEST.mkdir(parents=True, exist_ok=True)
skin.save(DEST / "chashmal.png")
glow.save(DEST / "chashmal_glow.png")
