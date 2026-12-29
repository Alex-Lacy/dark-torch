"""Shape the chest markings on the gold and russet coats."""
from pathlib import Path

from PIL import Image, ImageColor

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity"


def patch(image, x, y, palette, *rows):
    for v, row in enumerate(rows):
        for u, key in enumerate(row):
            if key != ".":
                image.putpixel((x + u, y + v), ImageColor.getrgb("#" + palette[key]) + (255,))


def deer():
    path = ROOT / "tiferet/golden_deer.png"
    skin = Image.open(path).convert("RGBA")
    gold = dict(g="c59852", h="d7ab66", b="e3c18b", c="ecd09b")
    # Curve the belly up between the shoulders and haunches.
    for x, width, y, rows in [
        (0, 8, 17, ("hhgggggggg", "bbbhhggggg")),
        (36, 7, 16, ("gggggggggh", "gggggghhbb")),
    ]:
        patch(skin, x, y, gold, *rows)
        patch(skin, x + 10 + width, y, gold, *(row[::-1] for row in rows))
        patch(skin, x + 20 + width, y, gold, "g" * width, "g" * width)
    patch(skin, 46, 16, gold, "ggghggg", "gghbhgg")
    patch(skin, 10, 14, gold, "ggghhggg", "gghbbhgg", "gghcchgg", "gghbbhgg", "ggghhggg")
    # Fill the gaps in the lower neck front and shade the sloping underside.
    patch(skin, 63, 24, gold, *["ghcchg"] * 4, "hbccbh", "hbccbh")
    patch(skin, 69, 19, gold, "ghcchg", "ghcchg", "hbccbh", "hbccbh", "ghcchg")
    skin.save(path)


def jackal():
    path = ROOT / "malkuth/jackal.png"
    skin = Image.open(path).convert("RGBA")
    fur = dict(r="734b32", t="986a46", b="bd9268", c="e4bd8c", p="ffe2b5")
    # From the jaw along the underside of the tilted neck.
    patch(skin, 11, 21, fur, *["rppr"] * 7)
    patch(skin, 7, 31, fur, "rccr", "rccr")
    patch(skin, 56, 9, fur, "rrccrr", "rrccrr", "rrccrr", "rbccrr", "rtccbr", "rrbcrr", "rrrbrr")
    # Let the lighter flank rise towards the waist on both sides.
    for x, y, width, rows in [
        (48, 14, 6, ("tttrrrrr", "tttttrrr")),
        (104, 10, 5, ("rrrtttt", "rtttttt")),
        (46, 30, 5, ("rrrrr", "rrrtt")),
    ]:
        patch(skin, x, y, fur, *rows)
        patch(skin, x + len(rows[0]) + width, y, fur, *(row[::-1] for row in rows))
    skin.save(path)


if __name__ == "__main__":
    deer()
    jackal()
