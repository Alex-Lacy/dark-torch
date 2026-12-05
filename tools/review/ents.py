"""Entity models as boxes of texels, with vanilla's box UV layout (read from the 26.3 client's model layer definitions)."""
from common import *

# model space: pixels, y down, feet at y=24, facing -z. World: blocks, y up.
MODEL = mul(S(1 / 16), T(0, 24, 0), S(1, -1, 1))


def box(scene, tex, uv, lo, size, m=None, inflate=0.0, tint=None, tw=64, th=32, alpha=None):
    """One model box. tex: RGBA array. uv: texOffs. lo: min corner (model px). size: (w, h, d)."""
    u, v = uv; w, h, d = size; x0, y0, z0 = lo; x1, y1, z1 = x0 + w, y0 + h, z0 + d
    g = inflate
    sx, sy = tex.shape[1] / tw, tex.shape[0] / th
    M = MODEL if m is None else MODEL @ m
    tint = None if tint is None else np.array(tint, float) / 255

    def face(u0, v0, nu, nv, f):
        for j in range(nv):
            for i in range(nu):
                c = tex[min(tex.shape[0] - 1, int((v0 + j + 0.5) * sy)), min(tex.shape[1] - 1, int((u0 + i + 0.5) * sx))]
                if c[3] < 25:
                    continue
                rgb = c[:3] * tint if tint is not None else c[:3]
                a = (c[3] / 255 if c[3] < 250 else 1.0) if alpha is None else alpha
                scene.quad(f(i / nu, (i + 1) / nu, j / nv, (j + 1) / nv), tuple(rgb), M, a)
    X0, X1, Y0, Y1, Z0, Z1 = x0 - g, x1 + g, y0 - g, y1 + g, z0 - g, z1 + g
    lx = lambda a: X0 + a * (X1 - X0); ly = lambda a: Y0 + a * (Y1 - Y0); lz = lambda a: Z0 + a * (Z1 - Z0)
    face(u + d, v + d, w, h, lambda a0, a1, b0, b1: [(lx(a0), ly(b0), Z0), (lx(a1), ly(b0), Z0), (lx(a1), ly(b1), Z0), (lx(a0), ly(b1), Z0)])          # front
    face(u + d + w + d, v + d, w, h, lambda a0, a1, b0, b1: [(lx(1 - a0), ly(b0), Z1), (lx(1 - a1), ly(b0), Z1), (lx(1 - a1), ly(b1), Z1), (lx(1 - a0), ly(b1), Z1)])  # back
    face(u, v + d, d, h, lambda a0, a1, b0, b1: [(X0, ly(b0), lz(1 - a0)), (X0, ly(b0), lz(1 - a1)), (X0, ly(b1), lz(1 - a1)), (X0, ly(b1), lz(1 - a0))])
    face(u + d + w, v + d, d, h, lambda a0, a1, b0, b1: [(X1, ly(b0), lz(a0)), (X1, ly(b0), lz(a1)), (X1, ly(b1), lz(a1)), (X1, ly(b1), lz(a0))])
    face(u + d, v, w, d, lambda a0, a1, b0, b1: [(lx(a0), Y0, lz(1 - b0)), (lx(a1), Y0, lz(1 - b0)), (lx(a1), Y0, lz(1 - b1)), (lx(a0), Y0, lz(1 - b1))])   # top
    face(u + d + w, v, w, d, lambda a0, a1, b0, b1: [(lx(a0), Y1, lz(b0)), (lx(a1), Y1, lz(b0)), (lx(a1), Y1, lz(b1)), (lx(a0), Y1, lz(b1))])


def creeper(scene, tex, at=(0, 0, 0), yaw=0):
    m = mul(T(at[0] * 16, -at[1] * 16, at[2] * 16), R("y", yaw))
    box(scene, tex, (0, 0), (-4, -2, -4), (8, 8, 8), m)
    box(scene, tex, (16, 16), (-4, 6, -2), (8, 12, 4), m)
    for px, pz in ((-4, 2), (0, 2), (-4, -6), (0, -6)):
        box(scene, tex, (0, 16), (px, 18, pz), (4, 6, 4), m)


def sheep(scene, skin, wool=None, wool_tint=None, at=(0, 0, 0), yaw=0):
    m = mul(T(at[0] * 16, -at[1] * 16, at[2] * 16), R("y", yaw))
    body = mul(m, T(0, 5, 2), R("x", 90))
    box(scene, skin, (0, 0), (-3, 2, -14), (6, 6, 8), m)
    box(scene, skin, (28, 8), (-4, -10, -7), (8, 16, 6), body)
    for px, pz in ((-5, 5), (1, 5), (-5, -7), (1, -7)):
        box(scene, skin, (0, 16), (px, 12, pz), (4, 12, 4), m)
    if wool is not None:
        box(scene, wool, (0, 0), (-3, 2, -12), (6, 6, 6), m, 0.6, wool_tint)
        box(scene, wool, (28, 8), (-4, -10, -7), (8, 16, 6), body, 1.75, wool_tint)
        for px, pz in ((-5, 5), (1, 5), (-5, -7), (1, -7)):
            box(scene, wool, (0, 16), (px, 12, pz), (4, 6, 4), m, 0.5, wool_tint)


SKIN = (150, 150, 156)


def _flat(rgb, w=64, h=64):
    t = np.zeros((h, w, 4)); t[:, :, :3] = rgb; t[:, :, 3] = 255
    # a little texel noise so the form reads
    rs = np.random.RandomState(4); t[:, :, :3] += rs.randint(-8, 8, (h, w, 1))
    return t


def humanoid(scene, at=(0, 0, 0), yaw=0, armour=None, leggings=None, show=("head", "chest", "legs", "feet"), tint=None, overlay=None):
    """A grey mannequin, with the armour layers vanilla draws (outer 1.0, leggings 0.5)."""
    m = mul(T(at[0] * 16, -at[1] * 16, at[2] * 16), R("y", yaw))
    skin = _flat(SKIN)
    parts = {"head": ((0, 0), (-4, -8, -4), (8, 8, 8)), "body": ((16, 16), (-4, 0, -2), (8, 12, 4)),
             "rarm": ((40, 16), (-8, 0, -2), (4, 12, 4)), "larm": ((40, 16), (4, 0, -2), (4, 12, 4)),
             "rleg": ((0, 16), (-4, 12, -2), (4, 12, 4)), "lleg": ((0, 16), (0, 12, -2), (4, 12, 4))}
    for uv, lo, size in parts.values():
        box(scene, skin, uv, lo, size, m, tw=64, th=64)
    def layer(tex, names, g, t):
        for n in names:
            uv, lo, size = parts[n]
            box(scene, tex, uv, lo, size, m, g, t)
    for tex, t in ((armour, tint), (overlay, None)):
        if tex is None:
            continue
        if "head" in show: layer(tex, ("head",), 1.0, t)
        if "chest" in show: layer(tex, ("body", "rarm", "larm"), 1.0, t)
        if "feet" in show: layer(tex, ("rleg", "lleg"), 1.0, t)
    if leggings is not None and "legs" in show:
        layer(leggings, ("body", "rleg", "lleg"), 0.5, tint)
    return m
