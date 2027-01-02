"""Draw the Python item parts, pack icons and muzzle flash with Pillow."""
import json
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/darktorch"
MODELS = ASSETS / "models/item/relic/colt_python"
ITEM = ASSETS / "textures/item/relic"
ENTITY = ASSETS / "textures/entity"
for directory in (MODELS, ITEM, ENTITY):
    directory.mkdir(parents=True, exist_ok=True)

# A through F are the walnut, g through m the brass and paper.
palette = dict(zip("0123456789ABCDEFghijklmno", (
    "0b0e19 141929 1d2739 2c3a50 415570 607d96 88a9be bbd6dc e6f4eb 080910 "
    "291622 492126 74352a 9d5132 c87b45 f0a15a 523123 91512c c58638 e7b84d "
    "ffdf80 fff3b6 d1ac68 fcf0ba a93124").split()))
sheet = Image.new("RGB", (64, 64), "#141929")
tiles = {}


def paint(image, x, y, rows):
    for v, row in enumerate(rows):
        for u, key in enumerate(row):
            if key != ".":
                image.putpixel((x + u, y + v), tuple(bytes.fromhex(palette[key])))


def tile(name, x, y, *rows):
    assert all(len(row) == len(rows[0]) for row in rows)
    paint(sheet, x, y, rows)
    tiles[name] = (x, y, len(rows[0]), len(rows))


for i, key in enumerate(palette):
    tile(key, i, 63, key)

tile("barrel", 0, 0,
     "455555555555555555566665", "677766666666555566666776",
     "455554444444444444455555", "333333332222333333333344",
     "222222222222222222222233", "111111111111111111111112")
tile("lug", 0, 6,
     "344444444444444444444455", "233333333333333333333334",
     "122222222222222222222223", "011111111111111111111112",
     "122333332222222222333344")
tile("rib", 0, 11, "667776666665556666666777", "333344444444444444445555")
tile("rail", 0, 13, "555555555555555555555566", "232323232323232323232323",
     "323232323232323232323232", "555555555555555555555566")
tile("bore", 25, 0, "34566543", "45677654", "35200253", "34099043",
     "23099032", "22200222", "12233221", "01222210")
tile("panel", 34, 0, "56666665", "45555554", "34444443", "33333333",
     "33322333", "22222222", "12222221", "01122110")
tile("flute", 43, 0, "555555555566", "211111123455", "100000012344", "344444433344")
tile("lower", 43, 4, "222222222233", "100000012233", "233333322233", "111111111122")
tile("band", 43, 9, "444444444455", "333333333344", "222222222233")
tile("steel", 43, 13, "45555554", "34444443", "33333333", "22222222", "12222221")
tile("pin", 56, 0, "333333", "321123", "317513", "315313", "321123", "333333")
tile("wood", 0, 18, "ABBCCCCBBA", "BDEDDCCDCB", "CECDCCBCDB", "CDCBBBCDCB",
     "CDCBCCDDCB", "BCBCCDCBCB", "BCBCDCBBCB", "BCDCBBCDCB", "BCDCAACDCB",
     "BDCBE4BCDB", "CDCB33BCDB", "CDCCAABCCB", "BCDCBBCCBA", "BCCDDCBCBA",
     "BCBCCDCBBA", "ABCBCCDCBA")
tile("heel", 11, 18, "BCCCDDDCCBBA", "CDCBCBCCDCBA", "BCBCCBCBCCBA",
     "ABCCCCCCCBBA", "AABBBBBBBBAA")
tile("grain", 11, 24, "BCCDCB", "BCDCCB", "BDCCCB", "BDCBCB", "BCCBCB", "BCCDCB")
tile("paper", 24, 18, "ggmmmgg", "mlngnlm", "lnngnnl", "lnnnnnl", "lnmnnml",
     "lnnnnnl", "lnmmnnl", "lnnnnnl", "lnnmmnl", "lnnnnnl", "mllnllm")
tile("head", 32, 18, "hiijih", "ikkkki", "jkhhkj", "jkhikj", "ijjjji", "hiiiih")
tile("empty", 39, 18, "ghhihg", "h0000h", "h0990h", "g0990g", "g1001g", "gghhgg")
tile("case", 46, 18, "kkkkkkkk", "llllllll", "jjjjjjjj", "iiiiiiii", "hhhhhhhh")
tile("nose", 55, 18, "EEFF", "DDEE", "CCDD", "BBCC")
tile("spur", 25, 10, "65656565", "34343434", "22222222")
tile("blade", 35, 10, "34444", "3oooo", "22222")
sheet.save(ITEM / "colt_python_held.png")

parts = {name: [] for name in ("frame", "cylinder", "hammer", "trigger", "round", "case")}


def box(part, width, bottom, start, top, end, side="panel", *,
        x=8, up="4", down="1", front="3", rear="2", tilt=0, pivot=None):
    # Z increases from muzzle to butt. East reads muzzle to butt in reverse.
    element = {"from": [round(x - width/2, 4), bottom, start],
               "to": [round(x + width/2, 4), top, end], "faces": {}}
    if tilt:
        element["rotation"] = {"origin": pivot, "x": tilt, "y": 0, "z": 0}
    for face, name in dict(north=front, south=rear, east=side, west=side,
                           up=up, down=down).items():
        u, v, w, h = tiles[name]
        uv = [u, v, u+w, v+h]
        if face == "east":
            uv[0], uv[2] = uv[2], uv[0]
        element["faces"][face] = {"texture": "#all", "uv": [i/4 for i in uv]}
    parts[part].append(element)


def frame(*args, **kwargs):
    box("frame", *args, **kwargs)


# Barrel, full underlug, rib and sights.
frame(1.32, 9.22, -1.5, 10.54, 4.46, "barrel", front="bore", up="5")
frame(1.1, 8.13, -1.49, 9.25, 4.42, "lug", front="2")
frame(.82, 10.91, -1.48, 11.14, 5.1, "rib", up="rail")
for z in (-1.47, -.07, 1.33, 2.73, 4.13):
    frame(.68, 10.5, z, 10.94, z+.39, "3")
frame(.29, 11.12, -1.23, 11.53, -.45, "blade", rear="o", up="2")
frame(1.1, 11.06, 7.53, 11.42, 8.77, "spur", up="spur", rear="1")

# Window, recoil shield and thumb latch.
frame(1.48, 10.62, 4.26, 11.1, 8.94, "rib", up="rail")
frame(1.63, 7.32, 4.29, 10.66, 4.68)
frame(1.72, 7.02, 4.4, 7.43, 8.73)
frame(2.17, 7.41, 7.45, 10.64, 8.37, rear="panel")
frame(1.77, 7.23, 8.3, 10.65, 9.37, "steel", rear="panel")
frame(1.68, 7.82, 8.95, 9.27, 9.75, "steel", rear="2")
frame(.28, 8.96, 7.88, 9.57, 8.74, "spur", x=6.83, up="6")

# Stocks and flared heel.
stock = dict(tilt=-22.5, pivot=[8, 8.26, 8.86], front="grain", rear="grain", down="A")
frame(1.96, 4.54, 7.77, 8.38, 9.98, "wood", up="C", **stock)
frame(2.18, 3.69, 7.49, 4.78, 10.21, "heel", up="C", **stock)
frame(1.99, 3.51, 7.59, 3.71, 10.13, "A", up="B", **stock)

# Guard and tied exhibit label.
frame(.59, 5.56, 5.1, 7.12, 5.39, tilt=-22.5, pivot=[8, 7, 5.22])
frame(.58, 5.43, 5.63, 5.71, 8.12)
frame(.64, 5.58, 7.93, 7.13, 8.2)
frame(.78, 5.36, 5.89, 5.79, 6.04, "m", up="l", down="g", front="g", rear="g")
frame(.09, 4.43, 5.92, 5.4, 6.01, "m", front="m", rear="m")
frame(.13, 2.66, 5.39, 4.57, 6.54, "paper", up="l", down="g", front="m", rear="m",
      tilt=22.5, pivot=[8, 4.43, 5.96])

box("hammer", .64, 9.21, 9.02, 10.78, 9.69, rear="spur")
box("hammer", .58, 10.42, 9.38, 10.8, 10.58, "spur", up="spur",
    tilt=-22.5, pivot=[8, 10.6, 9.44])
box("trigger", .34, 6.28, 6.66, 7.24, 6.96, tilt=-22.5, pivot=[8, 7.2, 6.81])
box("trigger", .31, 5.99, 6.63, 6.36, 7.19, tilt=22.5, pivot=[8, 6.26, 7.11])

# Five crosspieces and ten webs leave six through holes. Keep the web
# boundaries exact so the front and back faces meet without overlapping.
def drum(width, lo, hi, x=8, side="3", cap="3"):
    box("cylinder", width, lo, 4.72, hi, 7.29, side, x=x, front=cap, rear=cap,
        up="4" if hi >= 10.08 else "1")


for width, lo, hi, shade in [(1.48, 7.64, 7.92, "1"), (2.36, 8.32, 8.36, "2"),
                             (2.84, 8.76, 9.24, "3"), (2.36, 9.64, 9.68, "4"),
                             (1.48, 10.08, 10.36, "5")]:
    drum(width, lo, hi, side="band" if width == 2.84 else shade, cap=shade)
for sign in (-1, 1):
    for y in (8.12, 9.88):
        drum(.87, round(y-.2, 2), round(y+.2, 2), 8+sign*.665, "5" if y > 9 else "2")
    for y in (8.56, 9.44):
        drum(.32, round(y-.2, 2), round(y+.2, 2), 8+sign*1.15, "flute" if y > 9 else "lower")
for lo, hi in [(8.36, 8.76), (9.24, 9.64)]:
    drum(1.06, lo, hi, side="0", cap="3")

for name in ("round", "case"):
    box(name, .41, 9.7, 5.36 if name == "round" else 5.65, 10.06, 7.3,
        "case", front="empty", up="k", down="h")
    box(name, .53, 9.665, 7.3, 10.095, 7.39, "i", rear="head", up="l", down="g")
for lo, hi in [(9.70, 9.75), (10.01, 10.06)]:
    box("case", .41, lo, 5.36, hi, 5.65, "h", front="g", up="i" if hi > 10 else "0")
for x in (7.82, 8.18):
    box("case", .05, 9.75, 5.36, 10.01, 5.65, "g", x=x, front="h")
box("round", .36, 9.72, 5.01, 10.04, 5.36, "nose", front="D", up="E", down="B")
box("round", .26, 9.76, 4.85, 10, 5.01, "nose", front="E", up="F", down="C")

parts["held"] = sum((parts[key] for key in ("frame", "cylinder", "hammer", "trigger")), [])
assert len(parts["held"]) <= 45
texture = "darktorch:item/relic/colt_python_held"
for name, elements in parts.items():
    model = {"textures": {"all": texture, "particle": texture}, "elements": elements}
    if name == "held":
        display = model["display"] = {}
        for hand, sign in (("right", 1), ("left", -1)):
            display[f"thirdperson_{hand}hand"] = dict(
                rotation=[0, 0, 0], translation=[0, 0, -1.85], scale=[.94]*3)
            display[f"firstperson_{hand}hand"] = dict(
                rotation=[3, -32*sign, 0], translation=[-1.4, 1.45, -2.7], scale=[.94]*3)
    (MODELS / (name + ".json")).write_text(json.dumps(model, indent=1) + "\n", encoding="utf8")


def icon(name, rows):
    assert len(rows) == 16 and all(len(row) == 16 for row in rows)
    image = Image.new("RGBA", (16, 16))
    paint(image, 0, 0, rows)
    image.save(ITEM / (name + ".png"))


icon("colt_python", [
    "............00..",
    "..........006500",
    ".........06.0320",
    "........0555620.",
    "......006.4320..",
    ".....06665320...",
    ".00.07531520....",
    ".0506531430.....",
    "..044314200.....",
    ".0DC232010......",
    ".0EC10..0m......",
    ".0DCB000mlk.....",
    "0DCBA0..lnkm....",
    "0ECBA0...mm.....",
    "0DCBBA0.........",
    ".00000..........",
])
icon("python_round", [
    "................",
    ".....AA.........",
    "....AEFA........",
    "....ADDA...AA...",
    "....ACCA..AEFA..",
    "...gkkkkg.ADDA..",
    "...glkjig.ACCA..",
    "...glkjiggjkkkg.",
    "...gkkjigglkjig.",
    "...gkjjigglkjig.",
    "...gjjiigglkjig.",
    "...ghhhhggjjiig.",
    "...gkkjigghhhhg.",
    "....gggg.gkkjig.",
    "..........gggg..",
    "................",
])

flash = Image.new("RGBA", (64, 16))
pen = ImageDraw.Draw(flash)
for frame_id, rows in enumerate([
    [".......y........", ".......y....y...", "..y....l...y....", "...y..yl..l.....",
     "....lylwyl...yl.", "....ylwwlllyy...", "..yllwwwwwl.....", "yllwwwwwwwwwllyy",
     "..yllwwwwwl.....", "....ylwwwlly....", "...yl.lwly.yl...", "..y...yly...y...",
     "......yl.....y..", "......y.........", ".....y..........", "................"],
    ["....o......o....", ".o..ro....ro..o.", "..ro.or..yr..ro.", "...ryoy.ry.ryo..",
     "o..oyylylyyyo...", ".royyllwllyyyroo", "..oylwwwwllyro..", "oryllwwwwwllyyro",
     ".royllwwwllyro..", "ooyyyllyllyyyo..", ".oyoylyoyy.oyro.", "or.ryyo.oyo..oo.",
     "..oyo....ro.....", "..ro......o.....", ".o..............", "................"],
    [".........o......", "..o..o...r...o..", "...r....ro..r...", "o..oy...y..yo...",
     ".ro..y....ry..or", "...yr..l.y..ro..", "..oy..l....y....", "or..yl..y....yro",
     "...ry..y..ly....", ".oy..y....oyr...", "o...ro..r...yo..", "...oy...y.o...r.",
     "..o....ro..o....", ".......o.....o..", "....o...........", "................"],
    ["................", "............o...", "...y.......r....", "................",
     "........o.......", ".o............y.", ".....y.......r..", "..........o.....",
     "................", "..r.....y.......", ".o...........o..", "......r.........",
     ".....o....o.....", "................", "........o.......", "................"]
]):
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key != ".":
                pen.point((16*frame_id+x, y), dict(w="#ffffff", l="#fff8a3",
                          y="#ffda51", r="#ffa32d", o="#ff7827")[key])
flash.save(ENTITY / "python_flash.png")
