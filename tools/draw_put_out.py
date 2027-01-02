"""Draw the three static textures with Pillow. Dots are transparent."""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures"


def draw(name, size, colors, pattern):
    rows = pattern.split()
    assert len(rows) == size and all(len(row) == size for row in rows)
    palette = dict(zip("0123456789abcdef", colors.split()))
    image = Image.new("RGBA", (size, size))
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key != ".":
                image.putpixel((x, y), tuple(bytes.fromhex(palette[key])) + (255,))
    image.save(ROOT / name)


if __name__ == "__main__":
    draw("mob_effect/weighed.png", 18, """
        21192e 514763 938aa9 dcd5ee fff9ef ff4846 c3a997
    """, """
......000000......
.....04333210.....
.....03000010.....
....0040000100....
...043333332210...
...032200002110...
..04321055501110..
..03210055500110..
.0431055555550110.
.0321105555501110.
.0221110555011110.
.0111111050111110.
..00000000000000..
004433666666334400
033600433334006330
.00.0366006630.00.
....0000..0000....
..................
""")

    # Iron hood, smoked glass and wick, then the two six-pixel end faces.
    draw("block/abyss/put_out_lantern.png", 16, """
        191822 292736 39394c 515369 73798a 999eab
        232331 343440 434651 575e69 727e87
    """, """
.4322.3442.343..
.2111.4223.3.2..
4543323222.212..
2111102211..3...
3a8761.....323..
297761.....2.1..
287061.....211..
432222..........
121110..........
344332122221....
422212233312....
321112231112....
321012211012....
221112211112....
122221111110....
................
""")

    draw("block/abyss/put_out_glowstone.png", 16, """
        211e26 302b32 403840 51464a 665957 81736a
        39373f 4b4a52 626269 808084 999a98
    """, """
2100353100677810
10610210078a9860
0787610231787760
1899761542076602
0677711433100123
3106010200677102
42001760108a9861
1017998706887770
017a888701778610
2068776011006013
4107600343160124
3100101454279612
0078870123188760
1789986010066760
1667761032010610
0106100253107701
""")
