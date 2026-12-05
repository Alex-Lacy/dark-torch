"""Fluids beside vanilla's, and how alike look-alike textures are. Run: python3 tools/review/sheet_fluids.py <out dir>"""
import sys, json
from common import *


def tile(ref, tint=None, k=6, bg=(110, 110, 110)):
    t = frame0(texture(ref)).copy()
    if tint: t[:, :, :3] *= np.array(tint) / 255
    return up(t, k * 16 // t.shape[1], bg)


def diff(a, b):
    """Mean colour distance between two textures, 0 (same) to 100 (black against white), over pixels either one draws."""
    A, B = frame0(texture(a)), frame0(texture(b))
    if A.shape != B.shape: return None
    m = (A[:, :, 3] > 25) | (B[:, :, 3] > 25)
    A = A[:, :, :3] * (A[:, :, 3:] / 255); B = B[:, :, :3] * (B[:, :, 3:] / 255)
    return float(np.sqrt(((A - B) ** 2).sum(2))[m].mean() / 441.7 * 100)


PAIRS = [("dark core / darkness matter", "darktorch:item/dark_core", "darktorch:item/darkness_matter"),
         ("dark core / abyssal core", "darktorch:item/dark_core", "darktorch:item/abyssal_core"),
         ("dark striker / abyssal striker", "darktorch:item/dark_striker", "darktorch:item/abyssal_striker"),
         ("dark / abyssal sheep egg", "darktorch:item/dark_sheep_spawn_egg", "darktorch:item/abyssal_sheep_spawn_egg"),
         ("dark / abyssal creeper egg", "darktorch:item/dark_creeper_spawn_egg", "darktorch:item/abyssal_creeper_spawn_egg"),
         ("dark water bucket / empty bucket", "darktorch:item/dark_water_bucket", "item/bucket"),
         ("brightwater bucket / milk bucket", "darktorch:item/brightwater_bucket", "item/milk_bucket"),
         ("solar blade / golden sword", "darktorch:item/solar_blade", "item/golden_sword"),
         ("abyssal blade / netherite sword", "darktorch:item/abyssal_blade", "item/netherite_sword"),
         ("dark ochre / dark verdant froglight", "darktorch:block/dark_ochre_froglight_side", "darktorch:block/dark_verdant_froglight_side"),
         ("dark ochre / dark pearlescent froglight", "darktorch:block/dark_ochre_froglight_side", "darktorch:block/dark_pearlescent_froglight_side"),
         ("dark / abyssal ochre froglight", "darktorch:block/dark_ochre_froglight_side", "darktorch:block/abyssal_ochre_froglight_side"),
         ("dark / abyssal sea lantern", "darktorch:block/dark_sea_lantern", "darktorch:block/abyssal_sea_lantern"),
         ("dark / abyssal magma", "darktorch:block/dark_magma", "darktorch:block/abyssal_magma"),
         ("dark glowstone / dark shroomlight", "darktorch:block/dark_glowstone", "darktorch:block/dark_shroomlight"),
         ("abyssal wool / crying obsidian", "darktorch:block/abyssal_wool", "block/crying_obsidian"),
         ("dark crying obsidian / crying obsidian", "darktorch:block/dark_crying_obsidian", "block/crying_obsidian"),
         ("dark wool / black wool", "darktorch:block/dark_wool", "block/black_wool"),
         ("dark torch / abyssal torch", "darktorch:block/dark_torch", "darktorch:block/abyssal_torch"),
         ("dark sheep / abyssal sheep skin", "darktorch:entity/dark/sheep/sheep", "darktorch:entity/abyssal/sheep/sheep"),
         ("for scale: iron / gold ingot", "item/iron_ingot", "item/gold_ingot"),
         ("for scale: torch / soul torch", "block/torch", "block/soul_torch"),
         ("for scale: glowstone / shroomlight", "block/glowstone", "block/shroomlight")]


def main(out):
    cells = [("water (vanilla, plains tint)", tile("block/water_still", (0x3F, 0x76, 0xE4))), ("dark water", tile("darktorch:block/dark_water_still")),
             ("lava (vanilla)", tile("block/lava_still")), ("dark lava", tile("darktorch:block/dark_lava_still")), ("brightwater", tile("darktorch:block/brightwater_still")),
             ("fire (vanilla)", tile("block/fire_0", bg=(40, 40, 46))), ("dark fire", tile("darktorch:block/dark_fire_0", bg=(40, 40, 46))), ("abyssal fire", tile("darktorch:block/abyssal_fire_0", bg=(40, 40, 46))),
             ("dark fire on day sky", tile("darktorch:block/dark_fire_0", bg=(150, 170, 190))), ("abyssal fire on day sky", tile("darktorch:block/abyssal_fire_0", bg=(150, 170, 190)))]
    print(grid_sheet(cells, 5, (150, 100), "Fluids and fire, first frame", os.path.join(out, "11-fluids-fire.png"), 26, fs=12))
    res = {}
    for label, a, b in PAIRS:
        try: res[label] = round(diff(a, b), 1)
        except FileNotFoundError as e: res[label] = str(e)
    json.dump(res, open(os.path.join(out, "look-alikes.json"), "w"), indent=1)
    for k, v in res.items(): print("%-46s %s" % (k, v))


if __name__ == "__main__":
    main(sys.argv[1])
