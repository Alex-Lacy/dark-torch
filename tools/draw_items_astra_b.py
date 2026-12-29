"""Draw Dark Torch inventory and status sprites with Pillow."""

from pathlib import Path
from textwrap import dedent

from PIL import Image, ImageColor

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures"


def sprite(path, colors, art):
    """Center the ink, reserving one pixel for a four-connected contour."""
    size = 18 if path.startswith("mob_effect/") else 16
    palette = [ImageColor.getrgb("#" + c) for c in colors.split()]
    rows = dedent(art).strip("\n").splitlines()
    width = max(map(len, rows))
    assert max(width, len(rows)) <= size - 2, path
    image = Image.new("RGBA", (size, size))
    ink = {}
    cutouts = []
    for y, row in enumerate(rows, (size - len(rows)) // 2):
        for x, key in enumerate(row, (size - width) // 2):
            if key == "-":
                cutouts.append((x, y))
            elif key != ".":
                ink[x, y] = palette[int(key, 16)]
    for x, y in ink:
        for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
            image.putpixel((x + dx, y + dy), palette[0])
    for point, color in ink.items():
        image.putpixel(point, color)
    for point in cutouts:
        image.putpixel(point, (0, 0, 0, 0))
    image.save(ROOT / (path + ".png"))


def provisions():
    sprite("item/abyss/must", "381c29 854038 c16844 f2a65d ffdb91 75204a c34469 ff8690 9ca044", """
        .........8.88
        ..88....8888
        ...88....8
        ..3448776853
        .437766565553
        .344336665332
        ..1233455321
        .342211651121
        34433326212221
        34322225222211
        33222222221111
        .233222211111
        ..1221111111
        ...22222111
    """)
    sprite("item/abyss/wine", "201628 243436 39615a 83ad8a 87163b e03e55 fce3aa b8865c", """
        ..5544
        ..5444
        ...54
        ...32
        ...31
        ..3211
        .332111
        .321141
        .366677
        .664447
        .764477
        .321141
        .211111
        .222211
    """)
    sprite("item/abyss/moondew", "201942 443078 7752c1 807eff 70defc efffff", """
        ......4
        .....544
        .....543
        ....54332
        ...5432221
        ..543255211
        .54325521114
        .43255111113
        5432551111124
        4322554111523
        .32245555532
        .43224444323
        ..443222234
        ....45544
    """)
    sprite("item/abyss/manna", "694039 b87948 e7ae61 ffdb8e fff0c0 fffef2", """
        .......54
        ..54..5543
        .5543..32
        ..32......54
        ......54.5543
        .54..5543.32
        5543..32
        .32......554
        ....554.55443
        ...55443.332
        ....332
    """)


def equipment():
    sprite("item/abyss/chashmal_shard", "542033 b33b21 f77916 ffc737 ffe983 fffff3", """
        ..........44
        .......444332
        ......4322331
        ......32443221
        .....343225321
        ....443335321
        ....43355221
        ....325521
        ...432521
        ..432551
        ..32531
        .45521
        .331
        41
    """)
    sprite("item/bolt_arrow", "282046 655494 779aff 63efff fffff1 b27b45 f4cf8c", """
        ............34
        ..........343
        .......34443
        ......3432
        .......234443
        ........343
        ......643
        .....65
        ....65
        .4.65
        .465
        34333
        3222
        2
    """)
    sprite("item/pale_fish", "382538 89617a c497a0 f3c8b7 fff0ce fffff0 d65769", """
        .....232
        ....3421....34
        ..4555443..432
        .5544444434321
        5505432444431
        440443633332
        .344426321332
        ..3336121..432
        ....2212....33
        .......1
    """)
    sprite("item/letter_knife", "342138 753439 b9663b ffbe55 9384a1 d6cddd fff7df", """
        .............6
        ...........665
        .........66654
        ........66554
        .......66554
        ......66554
        .....66554
        ....36554
        ....2334
        ...2113
        ..231
        .221
        321
        31
    """)

    # The hollow print follows the very same perimeter, including the instep.
    tread = [
        "..44444..",
        ".4333334.",
        "432222234",
        "432111124",
        "421111124",
        "432111124",
        ".4321124.",
        "..432124.",
        "...43214.",
        "...43214.",
        "..4321124",
        "..4211124",
        "..432224.",
        "...4444..",
    ]
    sprite("item/ash_step", "21191e 423333 70514a b17550 ffb458", "\n".join(tread))
    rim = "\n".join(tread).translate(str.maketrans("1234", "---1"))
    sprite("item/empty_step", "221826 ffd475", rim)


def effects():
    sprite("mob_effect/anointed", "25192b 734046 c47432 ffb92d fff5a2 857497 d6c9da ef4345", """
        .......44
        .......43
        .....444433
        .....333332
        .......32
        ...6644333366
        ..664333223356
        .66433122123356
        .54332622652325
        6632256226522355
        652256.21.655225
        552.65.21.55.215
        5..55..77..55..5
        ...5..7777..5
        .......77
    """)
    sprite("mob_effect/sane", "211d33 48405b 83758b bcb1ac f5e1ba", """
        .44.........3
        .344.......33
        ..344.....433
        ...344...433
        .....4.1.4
        ......434
        .....13431
        ....1123411
        .....433341
        ....4322234
        ...443232344
        ..44332223444
        .443.32223.344
        .43.3311222.34
        ....3211222
        ...222112222
    """)
    sprite("mob_effect/winded", "22182d 55445f 9a89a7 ece1df a21f40 ff4c51 ffd592", """
        .............666
        ...........66665
        ..........655555
        ...........5555
        .33.......56.5
        .3332....56..5
        .23332..56...33
        ..2233256..3332
        .33222565423221
        ..233565442233
        ...2155.41221
        ....56..4.32
        ...56.....1
        ..56....4
        .56
        56
    """)
    sprite("mob_effect/lit", "28152b 8f2443 ef364b ff834c ffe78c fffff1", """
        ............44
        ...........45
        ..........454
        ....222224544
        ...23333454332
        ..23...454...32
        .23.55455..55.32
        23.55455555.55.3
        23.55..454..55.3
        .23.55454..55.32
        ..23.454.....32
        ...24543333332
        ....45222222
        ...454
        ...54
        ..4
    """)
    sprite("mob_effect/webbed", "231c31 736183 b5a4bf fff3e6 da415f", """
        3......3......3
        .3.....3.....3
        ..333..3..333
        ..3..33333..3
        ..3.3..2..3.3
        ...3.3...3.3
        ...3..4.4..3
        33332..4..23333
        ...2..4.4..2
        ...2.2...2.2
        ..2.2..2..2.2
        ..2..22222..2
        ..222..2..222
        .2.....2.....2
        2......2......2
    """)
    sprite("mob_effect/sapped", "21192c 60314b bd5560 ffab78 587b32 97cd30 e7ff7a", """
        ......33
        ...33.32.32
        ...32.32.32.32
        ...32.32.32.32
        ...32.32.32.32
        33.32232232232
        33232566552221
        .3225665555421
        .325555445544
        ..24454224454
        ...2154211451
        ....154111.4
        ....241111
        .....4....5
        .....5
    """)
    sprite("mob_effect/drunk", "25192d 755674 b7a1b0 ffeac7 91214e e54b65", """
        .........33
        ......33332
        ...33332222..2
        .3332222222...2
        ..322222222...2
        2..35555552..2
        2..35444442
        .2..254442
        .....22232
        ........3
        ........32
        .........3
        .........32.33
        .........3332
        ......3332
    """)
    sprite("mob_effect/mercy_spent", "251b30 534058 877087 c4b1b1 ffe2bf b94459", """
        ..4444....333
        .443333..33222
        44333333..22221
        4333333..222221
        433333..5222221
        3333333..522211
        .3333333..2211
        ..32222..2111
        ...222..2111
        ....2..2111
        .......111
        ......51
        ......5
    """)


def fish_in_bucket():
    # Position the fish against the waterline, with no contour below it.
    colors = "382538 c497a0 f3c8b7 fff0ce fffff0 d65769"
    palette = [ImageColor.getrgb("#" + c) for c in colors.split()]
    image = Image.new("RGBA", (16, 16))
    for y, row in enumerate((
        "...000.00.",
        "..04440020",
        ".044333310",
        "0430325230",
        "0330325220",
        ".02325100.",
    )):
        for x, key in enumerate(row, 3):
            if key != ".":
                image.putpixel((x, y), palette[int(key)])
    image.save(ROOT / "item/pale_fish_in_bucket.png")


if __name__ == "__main__":
    provisions()
    equipment()
    effects()
    fish_in_bucket()
