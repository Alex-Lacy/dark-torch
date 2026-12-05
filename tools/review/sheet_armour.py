"""Dark and abyssal armour, worn and as icons. Run: python3 tools/review/sheet_armour.py <out dir>"""
import sys
from common import *
from ents import *

MATS = [("leather", "leather"), ("chainmail", "chainmail"), ("copper", "copper"), ("iron", "iron"), ("gold", "golden"), ("diamond", "diamond"), ("netherite", "netherite")]
LEATHER = (0xA0, 0x65, 0x40)


def eq(ns, tier, mat, layer):
    return texture("%s:entity/equipment/%s/%s%s" % (ns, layer, tier, mat))


def worn(tier, mat, bg, light=1.0):
    ns = "darktorch" if tier else "minecraft"
    sc = Scene()
    a, l = eq(ns, tier, mat, "humanoid"), eq(ns, tier, mat, "humanoid_leggings")
    ov = None; tint = None
    if mat == "leather":
        tint = LEATHER if not tier else None
        try: ov = eq(ns, tier, "leather_overlay", "humanoid")
        except FileNotFoundError: ov = None
    humanoid(sc, armour=a, leggings=l, tint=tint, overlay=ov, yaw=0)
    im = shot(sc, (0, 1.0, 0), 62, (110, 150), az=155, pitch=10, bg=bg)
    if light < 1:
        arr = np.asarray(im).astype(float); mask = (np.abs(arr - np.array(bg)).sum(2) > 0)[:, :, None]
        im = Image.fromarray(np.where(mask, arr * light, arr).astype(np.uint8))
    return im


def icons(tier, item):
    im = Image.new("RGBA", (4 * 34, 34), BG + (255,))
    for i, p in enumerate(("helmet", "chestplate", "leggings", "boots")):
        ns = "darktorch" if tier else "minecraft"
        t = texture("%s:item/%s%s_%s" % (ns, tier, item, p))
        if item == "leather" and not tier:
            t = t.copy(); t[:, :, :3] *= np.array(LEATHER) / 255
        s = Image.new("RGBA", (34, 34), SLOT + (255,)); s.alpha_composite(img(t).resize((32, 32), Image.NEAREST), (1, 1))
        im.paste(s, (i * 34, 0))
    return im.convert("RGB")


def main(out):
    cells = []
    for mat, item in MATS:
        im = Image.new("RGB", (4 * 114 + 4, 150 + 40), BG)
        for i, (tier, bg, light) in enumerate((("", (150, 170, 190), 1), ("dark_", (150, 170, 190), 1), ("abyssal_", (150, 170, 190), 1), ("abyssal_", (10, 10, 14), 0.28))):
            im.paste(worn(tier, mat, bg, light), (i * 114, 0))
        for i, tier in enumerate(("", "dark_", "abyssal_")):
            im.paste(icons(tier, item), (i * 142, 154))
        cells.append((mat, im))
    print(grid_sheet(cells, 2, (470, 194), "Armour: vanilla, dark, abyssal, abyssal in its own darkness", os.path.join(out, "05-armour.png"), 26,
                     sub="Worn on a grey mannequin; icons below in the same order (vanilla, dark, abyssal)"))


if __name__ == "__main__":
    main(sys.argv[1])
