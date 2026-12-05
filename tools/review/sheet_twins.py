"""Every dark and abyssal block beside its vanilla twin. Run: python3 tools/review/sheet_twins.py <out dir>"""
import sys
from common import *

BASES = ["torch", "soul_torch", "copper_torch", "redstone_torch", "wall_torch", "lantern", "soul_lantern", "copper_lantern",
         "campfire", "soul_campfire", "candle", "end_rod", "jack_o_lantern", "redstone_lamp", "glowstone", "sea_lantern",
         "shroomlight", "ochre_froglight", "verdant_froglight", "pearlescent_froglight", "crying_obsidian", "magma_block", "fire"]
OWN = ["darkness_singularity", "corrupted_singularity", "micro_sun", "essence_condenser", "blasphemous_soil", "dark_wool", "abyssal_wool"]


def one(name, ns, bg, px=92, **kw):
    sc = Scene()
    try:
        add_block(sc, name, ns=ns, **kw)
    except FileNotFoundError as e:
        print("missing", e); return Image.new("RGB", (px, px), bg)
    return shot(sc, (0.5, 0.5, 0.5), px * 0.56, (px, px), az=145, pitch=28, bg=bg)


def trio(base, bg, **kw):
    im = Image.new("RGB", (92 * 3 + 8, 92), BG)
    for i, (ns, n) in enumerate((("minecraft", base), ("darktorch", "dark_" + base), ("darktorch", "abyssal_" + base))):
        im.paste(one(n, ns, bg, **kw), (i * 96, 0))
    return im


def main(out):
    for tag, bg, word in (("day", (150, 170, 190), "against a bright sky"), ("night", (14, 14, 20), "against the dark they make")):
        cells = [(b.replace("_", " "), trio(b, bg)) for b in BASES]
        cells.append(("redstone lamp, unlit", trio("redstone_lamp", bg, prefer=("lit=false",))))
        cells.append(("campfire, unlit", trio("campfire", bg, prefer=("lit=false", "facing=north"))))
        print(grid_sheet(cells, 4, (300, 96), "Twins: vanilla, dark, abyssal (%s)" % word, os.path.join(out, "02-twins-%s.png" % tag), 26,
                         sub="Flat lit, so glow layers and the black painted inside an abyssal core are not shown here"))
    cells = [(n.replace("_", " "), one(n, "darktorch", (150, 170, 190), 120)) for n in OWN]
    cells += [(n.replace("_", " ") + " (night)", one(n, "darktorch", (14, 14, 20), 120)) for n in OWN]
    print(grid_sheet(cells, 7, (130, 124), "Dark Torch's own blocks", os.path.join(out, "03-own-blocks.png"), 26, fs=12))


if __name__ == "__main__":
    main(sys.argv[1])
