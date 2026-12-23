"""Draw the Book of Raziel atlas, emissive overlay and inventory miniature."""
from pathlib import Path
from PIL import Image

ROOT = Path("src/main/resources/assets/darktorch_raziel/textures")
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
palette = dict(zip("0123456789abcdefghi", (
    "09122a", "0d1a3f", "16306b", "2a55a8", "5f93e0", "a9d0ff",
    "293c52", "51697c", "8296a6", "aabac2", "d3dfe1", "f4ffff",
    "22647b", "4db5c1", "99f6ef", "874514", "d7831d", "ffba36", "fff198"
)))


def paint(x, y, rows, target=skin):
    for j, row in enumerate(rows):
        for i, key in enumerate(row):
            if key != ".":
                target.paste("#" + palette[key], (x+i, y+j, x+i+1, y+j+1))


def block(u, v, w, h, d, top, bands):
    # The top has a cut border, a second line at the corners and a quiet centre.
    for j in range(d):
        for i in range(w):
            r = min(i, j, w-1-i, d-1-j)
            key = top[min(r, len(top)-1)]
            if r == 0 and (i+j) % 5 == 1 and key == "a":
                key = "9"
            paint(u+d+i, v+j, [key])
            paint(u+d+w+i, v+j, [bands[-1]])
    for j, key in enumerate(bands):
        paint(u, v+d+j, [key * (2*w+2*d)])


for args in [
    (0, 0, 14, 1, 14, "987", "7"),
    (0, 16, 13, 2, 13, "a89", "96"),
    (0, 32, 12, 1, 12, "a78c9", "8"),
    (0, 46, 10, 1, 6, "a76", "7"),
    (0, 54, 8, 2, 4, "86", "98"),
    (0, 61, 10, 1, 5, "a73", "c"),
    (32, 54, 1, 2, 3, "a", "a8"),
    (42, 54, 1, 6, 4, "b", "a9878a"),
    (54, 54, 1, 4, 2, "a", "9879"),
    (60, 0, 10, 12, 3, "43", "432222222213"),
    (88, 0, 1, 12, 3, "a", "327433232731"),
    (98, 0, 1, 1, 4, "a", "9"),
    (98, 6, 2, 1, 4, "9", "a"),
    (60, 20, 4, 3, 2, "a6", "796"),
    (74, 20, 3, 2, 1, "9", "87"),
    (60, 28, 4, 1, 1, "8", "6"),
]:
    block(*args)

for k in range(4):
    paint(14*k, 14, ["68" + "7778777787" + "86"])
    paint(13*k, 29, ["a989a989a989a", "8767876787678"])
    paint(12*k, 44, ["9aa898898aa9"])
    paint(10*k, 51, ["89" + "766667" + "98"])
for x in (4, 16):
    paint(x, 58, ["87cddc78", "76c33c67"])
for x in (42, 47):
    paint(x, 58, ["9aa9", "8998", "7cc7", "6886", "7887", "8998"])

# Broad oblique planes meet along a sharp, pale bevel.
paint(63, 3, [
    "4555544434", "4433211104", "4322111003", "3221110023",
    "2211100223", "2111002223", "1100022234", "1000222335",
    "1002223324", "1022233213", "1222332113", "2334421112"])
paint(76, 3, [
    "3444555544", "4111233343", "3011122332", "3001112232",
    "3200111221", "3220011121", "4322001111", "5432200111",
    "4233220011", "3123322001", "3112332201", "2111244332"])
paint(73, 3, ["453", "342", "342", "231", "321", "311",
              "411", "531", "432", "343", "233", "122"])
paint(88, 3, ["343", "232", "89a", "232", "143", "132",
              "132", "143", "232", "89a", "232", "123"])
paint(60, 22, ["a9455549a443", "872333782332", "761222671221"])
paint(79, 21, ["343", "232"])
paint(61, 29, ["7aa7"])
paint(66, 29, ["7997"])
# Shared enamel, seal bosses, engraved strokes, fissure, pupil and lid seam.
for i, (base, lit) in enumerate([
    ("6", ""), ("7", ""), ("d", "e"), ("4", "5"), ("5", "5"),
    ("4", "4"), ("5", "b"), ("b", "b"), ("c", ""), ("0", ""),
    ("b", "b"), ("h", "h"), ("3", ""), ("8", ""), ("a", "a")
]):
    paint(i*4, 72, [base*4]*2)
    if lit:
        paint(i*4, 72, [lit*4]*2, glow)

# The iris uses a neutral rim even where the stepped faces turn away.
for x, colour in [(60, "h"), (64, "g")]:
    paint(x, 72, ["6666", "6" + colour + "66"])
    paint(x+1, 73, [colour], glow)

for i, (edge, face) in enumerate([("a", "9a"), ("8", "87"), ("d", "cd"), ("c", "7c")]):
    paint(i*6, 76, [edge*6, "6"+face+"6"+face[::-1]])
paint(24, 76, ["bbbb", "aeae"])

icon = Image.new("RGBA", (16, 16))
paint(0, 0, [
    "......9aa9......", "....9a7..7a9....", "....8.cccd.8....",
    "....7ah0ha77....", "....8cghg.c8....", ".....a9ccd9.....",
    "......7897......", "....a45444a.....", "....9315513.....",
    "....3211153.....", "....4355514.....", "....3215113.....",
    "...a9a333a98....", "..98caaaaac89...", ".a89e89e89e89a..",
    ".6778888888776.."], icon)

for image, name in [(skin, "entity/book_of_raziel"), (glow, "entity/book_of_raziel_glow"),
                    (icon, "item/book_of_raziel_icon")]:
    path = ROOT / (name + ".png")
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)
