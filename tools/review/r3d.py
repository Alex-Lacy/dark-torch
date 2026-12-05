"""A small offline renderer for reviewing Dark Torch's visuals without a client.

It reads the mod's own model and texture files, the dark and abyssal twins that tools/dark_assets.py builds, and
vanilla's files from an unpacked reference (the vanilla-ref branch), and draws blocks, mobs and worn gear as boxes
of texels. Nothing from Minecraft is stored in this repository.

Needs numpy and Pillow. Paths come from the environment:
  DT_GEN      output folder of dark_assets.py           (default /home/user/dt-out/gen)
  MC_REF_DIR  unpacked vanilla reference (has assets/)   (default /home/user/vref)
"""
import json, math, os
import numpy as np
from PIL import Image

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
ROOTS = [os.path.join(ROOT, "src/main/resources/assets"),
         os.path.join(os.environ.get("DT_GEN", "/home/user/dt-out/gen"), "assets"),
         os.path.join(os.environ.get("MC_REF_DIR", "/home/user/vref"), "assets")]


def find(ns, kind, path, ext):
    for r in ROOTS:
        f = os.path.join(r, ns, kind, path + ext)
        if os.path.isfile(f):
            return f
    raise FileNotFoundError("%s:%s/%s%s" % (ns, kind, path, ext))


# ----- matrices -----

def T(x, y, z):
    m = np.eye(4); m[:3, 3] = (x, y, z); return m


def S(x, y=None, z=None):
    y = x if y is None else y; z = x if z is None else z
    return np.diag([x, y, z, 1.0])


def R(axis, deg):
    a = math.radians(deg); c, s = math.cos(a), math.sin(a)
    m = np.eye(4)
    if axis == "x":
        m[1, 1], m[1, 2], m[2, 1], m[2, 2] = c, -s, s, c
    elif axis == "y":
        m[0, 0], m[0, 2], m[2, 0], m[2, 2] = c, s, -s, c
    else:
        m[0, 0], m[0, 1], m[1, 0], m[1, 1] = c, -s, s, c
    return m


def mul(*ms):
    out = np.eye(4)
    for m in ms:
        out = out @ m
    return out


# ----- scene: a list of quads (4 points, colour) -----

class Scene:
    def __init__(self):
        self.quads = []   # (4x3 array, (r, g, b), alpha)

    def quad(self, pts, rgb, m=None, alpha=1.0):
        p = np.asarray(pts, float)
        if m is not None:
            p = (np.c_[p, np.ones(4)] @ m.T)[:, :3]
        self.quads.append((p, rgb, alpha))

    def box(self, lo, hi, colour, m=None, faces="nsewud", alpha=1.0):
        """An axis-aligned box in local space. `colour` is one rgb or a function of the face letter."""
        x0, y0, z0 = lo; x1, y1, z1 = hi
        f = {"w": [(x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)],
             "e": [(x1, y0, z0), (x1, y1, z0), (x1, y1, z1), (x1, y0, z1)],
             "d": [(x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1)],
             "u": [(x0, y1, z0), (x0, y1, z1), (x1, y1, z1), (x1, y1, z0)],
             "n": [(x0, y0, z0), (x0, y1, z0), (x1, y1, z0), (x1, y0, z0)],
             "s": [(x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)]}
        for k in faces:
            self.quad(f[k], colour(k) if callable(colour) else colour, m, alpha)


LIGHTS = [(np.array([0.35, 0.85, 0.4]), 0.4), (np.array([-0.5, 0.3, -0.8]), 0.2)]


def shade(n):
    n = n / (np.linalg.norm(n) + 1e-9)
    b = 0.6 if LIGHTS else 1.0
    for l, w in LIGHTS:
        b += w * max(0.0, float(n @ (l / np.linalg.norm(l))))
    return min(1.0, b)


def render(scene, project, size, bg=(58, 62, 70), ss=3, two_sided_light=True):
    """Rasterise with a depth buffer. `project` maps Nx3 world points to Nx3 (x px, y px, depth: larger is nearer)."""
    W, H = size[0] * ss, size[1] * ss
    col = np.empty((H, W, 3), float); col[:] = bg
    zb = np.full((H, W), -1e18)
    for pts, rgb, alpha in scene.quads:
        n = np.cross(pts[1] - pts[0], pts[3] - pts[0])
        if two_sided_light:
            br = max(shade(n), shade(-n))
        else:
            br = shade(n)
        mode = None
        if isinstance(alpha, tuple):          # ("add", a): additive glow; ("emis", a): unshaded
            mode, alpha = alpha
            br = 1.0
        c = np.array(rgb, float) * br
        p = project(pts)
        if p is None:
            continue
        p = p.copy(); p[:, :2] *= ss
        for tri in ((0, 1, 2), (0, 2, 3)):
            a, b, d = p[tri[0]], p[tri[1]], p[tri[2]]
            x0 = max(int(math.floor(min(a[0], b[0], d[0]))), 0); x1 = min(int(math.ceil(max(a[0], b[0], d[0]))), W - 1)
            y0 = max(int(math.floor(min(a[1], b[1], d[1]))), 0); y1 = min(int(math.ceil(max(a[1], b[1], d[1]))), H - 1)
            if x1 < x0 or y1 < y0:
                continue
            den = (b[1] - d[1]) * (a[0] - d[0]) + (d[0] - b[0]) * (a[1] - d[1])
            if abs(den) < 1e-12:
                continue
            ys, xs = np.mgrid[y0:y1 + 1, x0:x1 + 1]
            px, py = xs + 0.5, ys + 0.5
            w0 = ((b[1] - d[1]) * (px - d[0]) + (d[0] - b[0]) * (py - d[1])) / den
            w1 = ((d[1] - a[1]) * (px - d[0]) + (a[0] - d[0]) * (py - d[1])) / den
            w2 = 1 - w0 - w1
            z = w0 * a[2] + w1 * b[2] + w2 * d[2]
            e = -1e-6
            ok = (w0 >= e) & (w1 >= e) & (w2 >= e) & (z > zb[y0:y1 + 1, x0:x1 + 1])
            if not ok.any():
                continue
            sub = col[y0:y1 + 1, x0:x1 + 1]
            if mode == "add":
                sub[ok] = np.minimum(255, sub[ok] + c * alpha)
            elif alpha >= 1:
                sub[ok] = c
                zb[y0:y1 + 1, x0:x1 + 1][ok] = z[ok]
            else:
                sub[ok] = sub[ok] * (1 - alpha) + c * alpha
    img = Image.fromarray(np.clip(col, 0, 255).astype(np.uint8))
    return img.resize(size, Image.LANCZOS)


def ortho(azimuth, pitch, centre, px_per_block, size):
    """Camera circling the subject: azimuth 0 looks at the player's front, 90 at their left side... pitch looks down."""
    a, p = math.radians(azimuth), math.radians(pitch)
    d = np.array([math.sin(a) * math.cos(p), math.sin(p), math.cos(a) * math.cos(p)])   # towards the camera
    right = np.array([math.cos(a), 0, -math.sin(a)])
    up = np.cross(d, right)
    c = np.asarray(centre, float)

    def project(pts):
        q = pts - c
        return np.c_[size[0] / 2 + (q @ right) * px_per_block, size[1] / 2 - (q @ up) * px_per_block, q @ d]
    return project


def perspective(fov_deg, size):
    """The first-person hand camera: at the origin looking down -z, vertical field of view as the game's fixed 70."""
    f = 1 / math.tan(math.radians(fov_deg) / 2)

    def project(pts):
        z = -pts[:, 2]
        if (z < 0.05).any():
            return None
        x = pts[:, 0] * f / z; y = pts[:, 1] * f / z
        return np.c_[size[0] / 2 + x * size[1] / 2, size[1] / 2 - y * size[1] / 2, 1 / z]
    return project


# ----- textures and models -----

def split(ref):
    return ref.split(":") if ":" in ref else ("minecraft", ref)


def texture(ref):
    ns, path = split(ref)
    return np.asarray(Image.open(find(ns, "textures", path, ".png")).convert("RGBA")).astype(float)


def load_model(ref):
    """A model with its parents folded in (textures and elements inherit as in the game)."""
    ns, path = split(ref)
    m = json.load(open(find(ns, "models", path, ".json")))
    parent = m.get("parent")
    if parent and "builtin/" not in parent:
        p = load_model(parent)
        out = dict(p)
        out["textures"] = {**p.get("textures", {}), **m.get("textures", {})}
        if "elements" in m:
            out["elements"] = m["elements"]
        return out
    m.setdefault("textures", {})
    return m


# ----- block models -----

def _resolve(model, ref):
    seen = 0
    while ref.startswith("#") and seen < 8:
        ref = model["textures"].get(ref[1:], "minecraft:block/stone"); seen += 1
    return ref


_TEX = {}


def _tex16(ref):
    if ref not in _TEX:
        t = texture(ref); w = t.shape[1]
        _TEX[ref] = t[:w]          # the first frame of an animated strip
    return _TEX[ref]


def add_block_model(scene, model_ref, at=(0, 0, 0), y=0, tints=None, m=None, x=0):
    """A block model's boxes at a block position, turned `y` degrees as a blockstate does, one quad per texel."""
    model = load_model(model_ref)
    base = mul(T(*at), T(.5, .5, .5), R("y", -y), R("x", -x), T(-.5, -.5, -.5), S(1 / 16))
    if m is not None:
        base = m @ base
    for el in model.get("elements", []):
        x0, y0, z0 = el["from"]; x1, y1, z1 = el["to"]
        ebase = base
        rot = el.get("rotation")
        if rot and "axis" in rot:
            o = rot.get("origin", [8, 8, 8])
            ebase = mul(base, T(*o), R(rot["axis"], rot.get("angle", 0)), T(-o[0], -o[1], -o[2]))
        for side, f in el["faces"].items():
            tex = _tex16(_resolve(model, f["texture"])); n = tex.shape[1]
            tint = None
            if "tintindex" in f and tints:
                tint = np.array(tints[min(f["tintindex"], len(tints) - 1)], float) / 255
            # the face's two in-plane axes: a runs with u, b runs with v
            if side in ("north", "south"):
                a0, a1, b0, b1 = x0, x1, y0, y1
                duv = [16 - x1, 16 - y1, 16 - x0, 16 - y0] if side == "north" else [x0, 16 - y1, x1, 16 - y0]
            elif side in ("east", "west"):
                a0, a1, b0, b1 = z0, z1, y0, y1
                duv = [16 - z1, 16 - y1, 16 - z0, 16 - y0] if side == "east" else [z0, 16 - y1, z1, 16 - y0]
            else:
                a0, a1, b0, b1 = x0, x1, z0, z1
                duv = [x0, z0, x1, z1] if side == "up" else [x0, 16 - z1, x1, 16 - z0]
            u0, v0, u1, v1 = f.get("uv", duv)
            flip_a = side in ("north", "east")
            flip_b = side in ("north", "south", "east", "west", "down")
            if a1 - a0 <= 0 or b1 - b0 <= 0:
                continue
            ea = sorted(set([a0, a1] + [k for k in range(int(math.floor(a0)) + 1, int(math.ceil(a1)))]))
            eb = sorted(set([b0, b1] + [k for k in range(int(math.floor(b0)) + 1, int(math.ceil(b1)))]))
            for i in range(len(ea) - 1):
                for j in range(len(eb) - 1):
                    ca, cb = (ea[i] + ea[i + 1]) / 2, (eb[j] + eb[j + 1]) / 2
                    fa = (ca - a0) / (a1 - a0); fb = (cb - b0) / (b1 - b0)
                    if flip_a: fa = 1 - fa
                    if flip_b: fb = 1 - fb
                    u = u0 + fa * (u1 - u0); v = v0 + fb * (v1 - v0)
                    c = tex[min(n - 1, max(0, int(v / 16 * n))), min(n - 1, max(0, int(u / 16 * n)))]
                    if c[3] < 25:
                        continue
                    rgb = c[:3] * tint if tint is not None else c[:3]
                    A0, A1, B0, B1 = ea[i], ea[i + 1], eb[j], eb[j + 1]
                    if side == "north": q = [(A0, B0, z0), (A0, B1, z0), (A1, B1, z0), (A1, B0, z0)]
                    elif side == "south": q = [(A0, B0, z1), (A1, B0, z1), (A1, B1, z1), (A0, B1, z1)]
                    elif side == "west": q = [(x0, B0, A0), (x0, B0, A1), (x0, B1, A1), (x0, B1, A0)]
                    elif side == "east": q = [(x1, B0, A0), (x1, B1, A0), (x1, B1, A1), (x1, B0, A1)]
                    elif side == "up": q = [(A0, y1, B0), (A0, y1, B1), (A1, y1, B1), (A1, y1, B0)]
                    else: q = [(A0, y0, B0), (A1, y0, B0), (A1, y0, B1), (A0, y0, B1)]
                    scene.quad(q, tuple(rgb), ebase, c[3] / 255 if c[3] < 250 else 1.0)




def add_block(scene, name, at=(0, 0, 0), prefer=("lit=true", "hanging=false", "facing=north", "axis=y", "candles=1", "powered=false"), ns="darktorch"):
    """A block as its blockstate draws it: the variant matching most of `prefer`, or every unconditional multipart."""
    bs = json.load(open(find(ns, "blockstates", name, ".json")))
    picks = []
    if "variants" in bs:
        def score(k):
            parts = k.split(",")
            return sum(p in parts for p in prefer) * 10 - len(k) * 0.001
        key = max(bs["variants"], key=score)
        v = bs["variants"][key]
        picks.append(v[0] if isinstance(v, list) else v)
    else:
        for part in bs["multipart"]:
            w = part.get("when")
            ok = w is None or all(str(val).split("|")[0] in ("true", "north", "up") or ("%s=%s" % (k, val)) in prefer for k, val in w.items() if k not in ("OR", "AND"))
            if ok:
                a = part["apply"]; picks.append(a[0] if isinstance(a, list) else a)
    for v in picks:
        add_block_model(scene, v["model"], at, v.get("y", 0), x=v.get("x", 0))
