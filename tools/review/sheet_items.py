"""Item sprites at hotbar size and enlarged. Run: python3 tools/review/sheet_items.py <out dir>"""
import glob, sys
from common import *

HAND = ["darkness_matter", "dark_core", "abyssal_core", "singularity_core", "angel_core", "dark_striker", "abyssal_striker",
        "solar_blade", "abyssal_blade", "halo_of_flame", "abyssal_halo", "divine_wings", "eye_of_the_ophanim",
        "world_essence", "grove_essence", "terra_essence", "universal_essence",
        "dark_water_bucket", "dark_lava_bucket", "brightwater_bucket",
        "dark_sheep_spawn_egg", "abyssal_sheep_spawn_egg", "dark_creeper_spawn_egg", "abyssal_creeper_spawn_egg"]


def cell(tex, k=8):
    """Enlarged on dark and on light, plus true size in a hotbar slot."""
    t = frame0(texture(tex)); n = t.shape[1]
    kk = k * 16 // n
    im = Image.new("RGB", (16 * k * 2 + 60, 16 * k), BG)
    im.paste(up(t, kk, (24, 24, 28)), (0, 0)); im.paste(up(t, kk, (198, 198, 198)), (16 * k + 4, 0))
    for j, bg in enumerate((SLOT, (24, 24, 28))):
        s = Image.new("RGBA", (20, 20), bg + (255,)); s.alpha_composite(img(t).resize((16, 16), Image.NEAREST), (2, 2))
        im.paste(s.convert("RGB"), (16 * k * 2 + 12, 10 + j * 30))
        im.paste(s.convert("RGB").resize((40, 40), Image.NEAREST), (16 * k * 2 + 12, 68)) if j == 0 else None
    return im


def main(out):
    cells = [(n.replace("_", " "), cell("darktorch:item/" + n)) for n in HAND]
    print(grid_sheet(cells, 4, (330, 132), "Hand-drawn item sprites", os.path.join(out, "01-items.png"),
                     sub="Each: enlarged on dark and on light, then true size in a hotbar slot, on dark, and at GUI scale 2"))


if __name__ == "__main__":
    main(sys.argv[1])
