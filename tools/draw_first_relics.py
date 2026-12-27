"""Draws the Mustard Seed, Og's Measure and the Scrip with Pillow. By Astra. The Unspent Charge is in draw_first_builds.py."""

from pathlib import Path

from PIL import Image, ImageColor

TEXTURES = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures"


def draw(name, palette, pattern):
    colors = {key: ImageColor.getcolor("#" + value, "RGBA")
              for key, value in palette.items()}
    colors["."] = (0, 0, 0, 0)
    rows = pattern.split()
    assert len(rows) == 16 and all(len(row) == 16 for row in rows), name
    image = Image.new("RGBA", (16, 16))
    image.putdata([colors[key] for row in rows for key in row])
    image.save(TEXTURES / (name + ".png"))


def wearables():
    # A loop of flax cord pinched into a gold ferrule.
    draw("item/relic/mustard_seed", {
        "x": "39251a", "b": "80502a", "t": "c88b42", "g": "ffc64a",
        "y": "fff3a2", "o": "dc711b", "k": "102c38", "d": "14556a",
        "m": "26889b", "a": "61cccf", "l": "b3f6ec", "w": "ffffff",
    }, """
        .........xxxxx..
        .......xxttttbx.
        ......xtbxxxxxtx
        .....xtxx....xbx
        .....xtx.....xbx
        .....xbx....xtx.
        .....xxx..xxtbx.
        ....xygbxxbbxx..
        ...kkxxxkkxx....
        ..klwwlaamk.....
        .klwlaaaamdk....
        .kwalxgxamdk....
        .klaaxoxamdk....
        ..kammmmlmk.....
        ...kddmmdk......
        ....kkkkk.......
    """)

    # The striking face carries a small three-pointed crown.
    draw("item/relic/ogs_measure", {
        "x": "15191e", "s": "29303a", "d": "414d59", "m": "667583",
        "l": "95a5af", "h": "c8d3d5", "w": "f4f8ee", "b": "754722",
        "g": "d18c35", "y": "ffe082",
    }, """
        ................
        .....xxxxxxxxx..
        ...xxhwwhhhhhlx.
        ..xlhmmdddddmhlx
        .xlhdsxxxxxxsdmx
        .xhmxx......xsmx
        xlhmx.......xdmx
        xhlmxxxxxxxxlhlx
        xlhlhhhlhhlhlmdx
        xlmmlsssysssmdsx
        xmdwhsydgdysldsx
        .xdmmdyggggdmsx.
        .xdsddbbbbbdssx.
        ..xssddddddssx..
        ...xxxxxxxxxx...
        ................
    """)

    draw("item/relic/scrip", {
        "x": "2e1915", "s": "53291c", "d": "7c3b20", "b": "a85429",
        "r": "c87539", "t": "e79b54", "h": "ffc87b", "k": "593e22",
        "g": "c49a52", "y": "ffe5a2", "w": "fff5ce",
    }, """
        ................
        ...xxx..xxx.....
        ..xtrbxxrtbxxx..
        ...xtrdbrrdbbx..
        ....xrbdbddsx...
        ...xkyyygggkx...
        ..xykgkkkggbkx..
        ..xgxrtttrbdxgx.
        .xkrthtrrrbbdxx.
        .xthtrrbdbbbdsx.
        xrtwbwdybydgssx.
        xrtdydbdyddgssx.
        xbrybydgbgdgssx.
        .xdbbbdddssssx..
        ..xssssssssxx...
        ...xxxxxxxx.....
    """)


if __name__ == "__main__":
    wearables()
