"""Before and after for redrawn textures. Run: python3 tools/review/before_after.py <new textures dir> <out png> [title]
Compares each PNG under the new dir with the mod's current one, enlarged and at hotbar size."""
import sys
from common import *


def main(new, out, title):
    cells = []
    for kind in ("item", "block"):
        d = os.path.join(new, kind)
        for f in sorted(os.listdir(d)) if os.path.isdir(d) else []:
            if not f.endswith(".png"): continue
            a = frame0(texture("darktorch:%s/%s" % (kind, f[:-4])))
            b = frame0(np.asarray(Image.open(os.path.join(d, f)).convert("RGBA")).astype(float))
            im = Image.new("RGB", (16 * 7 * 2 + 16 + 56, 16 * 7), BG)
            im.paste(up(a, 7, (24, 24, 28)), (0, 0)); im.paste(up(b, 7, (24, 24, 28)), (16 * 7 + 16, 0))
            for j, t in enumerate((a, b)):
                for i, bg in enumerate((SLOT, (24, 24, 28))):
                    s = Image.new("RGBA", (20, 20), bg + (255,)); s.alpha_composite(img(t).resize((16, 16), Image.NEAREST), (2, 2))
                    im.paste(s.convert("RGB"), (16 * 7 * 2 + 22 + i * 24, 8 + j * 56))
            cells.append((f[:-4].replace("_", " "), im))
    print(grid_sheet(cells, 4, (300, 116), title, out, 26, sub="Each: current, proposed, then hotbar size on a slot and on dark (current above, proposed below)"))


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], sys.argv[3] if len(sys.argv) > 3 else "Before and after")
