"""Abaddon, the Watching Eye and the angel gear, ported from the client renderers (AbaddonRenderer, AngelGearLayer,
OphanimWheels, WatchingEyeRenderer) so they can be drawn offline. Lightning geometry is drawn additively."""
from common import *
from ents import *

RADIUS = [2.2, 3.0, 3.8]; EYES = [8, 12, 16]
TURN = [0.055, -0.038, 0.027]; PRECESS = [0.011, -0.017, 0.007]
TILT_X = [1.15, 0.45, -0.75]; TILT_Z = [0.25, -1.05, 0.55]; OFFSET = [0, 2.1, 4.2]
SIZE = 1.2; HEAD_HALF = 0.8; SEG = 64
Rr = lambda ax, rad: R(ax, math.degrees(rad))


def plane(i, spin, align=0.0, wobble=0.0):
    w = wobble * math.sin(spin * 0.09 + i * 1.7) * 0.35
    return mul(Rr("y", OFFSET[i] + spin * PRECESS[i]), Rr("x", (TILT_X[i] + w) * (1 - align)), Rr("z", (TILT_Z[i] - w) * (1 - align)))


def tf(m, v):
    return (m @ np.array([v[0], v[1], v[2], 1.0]))[:3]


def rim(pl, radius, a):
    return tf(pl, (radius * math.cos(a), 0, radius * math.sin(a)))


HALO_R = 1.0        # the halo's radius on the larger head
UNDERLAY = 0.0      # design option: a darker layer drawn under the glow so it holds its colour against a bright sky


def band(sc, M, pl, radius, half, flat, rgb, alpha, seg=SEG):
    if alpha <= 0:
        return
    col = tuple(c * 255 for c in rgb)
    if UNDERLAY:
        u = UNDERLAY; globals()['UNDERLAY'] = 0.0
        for k in range(seg):
            a0, a1 = k * 2 * math.pi / seg, (k + 1) * 2 * math.pi / seg
            if flat:
                q = [rim(pl, radius - half, a0), rim(pl, radius + half, a0), rim(pl, radius + half, a1), rim(pl, radius - half, a1)]
            else:
                lift = tf(pl, (0, half, 0)); q0, q1 = rim(pl, radius, a0), rim(pl, radius, a1)
                q = [q0 - lift, q0 + lift, q1 + lift, q1 - lift]
            sc.quad(q, tuple(c * 0.45 for c in col), M, ("emis", min(1, alpha) * u))
        globals()['UNDERLAY'] = u
    for k in range(seg):
        a0, a1 = k * 2 * math.pi / seg, (k + 1) * 2 * math.pi / seg
        if flat:
            q = [rim(pl, radius - half, a0), rim(pl, radius + half, a0), rim(pl, radius + half, a1), rim(pl, radius - half, a1)]
        else:
            lift = tf(pl, (0, half, 0)); q0, q1 = rim(pl, radius, a0), rim(pl, radius, a1)
            q = [q0 - lift, q0 + lift, q1 + lift, q1 - lift]
        sc.quad(q, col, M, ("add", min(1, alpha)))


def colours(eclipse=0.0, heat=0.0, enraged=False):
    gold = [1.0, 0.78, 0.28, 1.0, 0.42, 0.06]; dark = [0.62, 0.30, 1.0, 0.24, 0.02, 0.45]; white = [1.0, 0.98, 0.92, 1.0, 0.80, 0.48]
    out = []
    for k in range(6):
        c = gold[k] + (dark[k] - gold[k]) * eclipse
        out.append(c + (white[k] - c) * heat)
    if enraged:
        out[1] *= 0.6; out[2] *= 0.4; out[4] *= 0.4; out[5] *= 0.3
    return out


def billboard(sc, M, tex, at, right, up, size, open_, u0, u1, alpha=1.0):
    """A camera-facing textured quad, one small quad per texel."""
    h, w = tex.shape[:2]; x0, x1 = int(u0 * w), int(u1 * w)
    v0, v1 = 0.5 - 0.5 * open_, 0.5 + 0.5 * open_
    n = x1 - x0
    for j in range(h):
        fv0, fv1 = j / h, (j + 1) / h
        if fv1 <= v0 or fv0 >= v1:
            continue
        for i in range(n):
            c = tex[j, x0 + i]
            if c[3] < 25:
                continue
            ax, bx = -1 + 2 * i / n, -1 + 2 * (i + 1) / n
            ay = 1 - 2 * (max(fv0, v0) - v0) / (v1 - v0); by = 1 - 2 * (min(fv1, v1) - v0) / (v1 - v0)
            pts = [at + right * size * x + up * size * open_ * y for x, y in ((ax, by), (bx, by), (bx, ay), (ax, ay))]
            sc.quad(pts, tuple(c[:3]), M, ("emis", alpha * c[3] / 255))


def wing(sc, M, side, sweep, lift, hang, t, glow=1.0):
    """AngelGearLayer.wing: feathers in wing-plane (u out, v up), model space y down."""
    def place(u, v, depth):
        return np.array([side * (0.06 + u * math.cos(sweep)), 0.12 - v, 0.24 + u * math.sin(sweep) + depth])
    N = 11
    for layer in range(2):
        covert = layer == 1
        for k in range(N):
            f = k / (N - 1)
            bu, bv = 0.08 + 0.78 * f, 0.08 + 0.55 * f - 0.32 * f * f + lift * f
            ang = (-1.62 + (-0.55 + 1.62) * f) * hang + (1 - hang) * (-0.35 + 0.40 * f)
            length = (0.42 if covert else 1.0) * (0.42 + 0.72 * f) * (1 + 0.03 * math.sin(t * 0.13 + k))
            du, dv = math.cos(ang), math.sin(ang); half = 0.075 if covert else 0.06
            c0 = np.array([255, 248 if covert else 236, 220 if covert else 180]); a0 = (150 if covert else 120) / 255
            c1 = np.array([255, 210 if covert else 170, 140 if covert else 70]); a1 = (50 if covert else 18) / 255
            depth = -0.015 if covert else 0
            S_ = 6
            for s in range(S_):
                g0, g1 = s / S_, (s + 1) / S_
                w0, w1 = half * (1 - 0.7 * g0), half * (1 - 0.7 * g1)
                def pt(g, w, sgn):
                    return place(bu + du * length * g - sgn * dv * w, bv + dv * length * g + sgn * du * w, depth)
                gm = (g0 + g1) / 2
                q = [pt(g0, w0, 1), pt(g0, w0, -1), pt(g1, w1, -1), pt(g1, w1, 1)]
                if UNDERLAY:
                    sc.quad(q, (150, 120, 70), M, ("emis", (a0 + (a1 - a0) * gm) * UNDERLAY))
                sc.quad(q, tuple(c0 + (c1 - c0) * gm), M, ("add", (a0 + (a1 - a0) * gm) * glow))


def abaddon(sc, at=(0, 0, 0), cam_right=(1, 0, 0), cam_up=(0, 1, 0), spin=40.0, t=40.0, eclipse=0.0, heat=0.0, enraged=False, gaze=None, face=0,
            align=0.0, shielded=False, eye_tex=None, head_tex=None, relief=None, head_half=HEAD_HALF, relief_step=0.5):
    """The boss at entity position `at` (feet). Entity height 3.84, centre at 0.58 of it."""
    eye_tex = texture("darktorch:entity/abaddon/eye") if eye_tex is None else eye_tex
    head_tex = texture("darktorch:entity/abaddon/head") if head_tex is None else head_tex
    cam_right, cam_up = np.array(cam_right, float), np.array(cam_up, float)
    M = mul(T(at[0], at[1] + 3.84 * 0.58, at[2]), S(SIZE))
    h = head_half
    # head: four faces round the sides (tile col k, row 0), top and bottom from row 1
    Mh = mul(M, R("y", 90 * face))
    normals = [(0, 0, -1), (1, 0, 0), (0, 0, 1), (-1, 0, 0)]
    def tile(col, row, normal, upv):
        n, u = np.array(normal, float), np.array(upv, float); r = np.cross(-n, u)
        for y in range(16):
            for x in range(16):
                c = head_tex[row * 16 + y, col * 16 + x]
                if c[3] < 25:
                    continue
                ht = 0
                if relief is not None and row == 0:
                    ht = int(relief[col][y * 16 + x])
                px = 2 * h / 16; outd = h + ht * px * relief_step
                x0, y1 = -h + x * px, h - y * px
                q = [n * outd + r * xx + u * yy for xx, yy in ((x0, y1), (x0, y1 - px), (x0 + px, y1 - px), (x0 + px, y1))]
                sc.quad(q, tuple(c[:3]), Mh, ("emis", 1.0) if c[3] > 250 else ("emis", c[3] / 255))
    for k in range(4):
        tile(k, 0, normals[k], (0, 1, 0))
    tile(0, 1, (0, 1, 0), (0, 0, -1)); tile(1, 1, (0, -1, 0), (0, 0, 1))
    # wings: three pairs behind the head
    height, size, sweep0 = [0.95, 0, -0.95], [2.3, 2.2, 2.0], [0.18, 0.27, 0.36]
    for k in range(3):
        ph = t + k * 14
        sweep = sweep0[k] + 0.12 * math.sin(ph * 0.08); lift = 0.05 * math.sin(ph * 0.08 + 0.6) + (1 - k) * 0.06
        Mw = mul(M, T(0, height[k] * h, h * 0.5 + 0.04 * k), S(size[k], -size[k], size[k]))
        for side in (-1, 1):
            wing(sc, Mw, side, sweep, lift, 0.4, ph)
    # wheels and their eyes
    c = colours(eclipse, heat, enraged)
    first = 0
    for i in range(3):
        pl = plane(i, spin, align, heat)
        fl = 0.85 + 0.15 * math.sin(t * 0.9 + i * 2.1)
        for flat in (True, False):
            band(sc, M, pl, RADIUS[i], 0.10, flat, c[:3], 0.9 * fl)
            band(sc, M, pl, RADIUS[i], 0.34, flat, c[3:], 0.32 * fl)
        for j in range(EYES[i]):
            idn = first + j
            a = spin * TURN[i] + j * 2 * math.pi / EYES[i]
            red = gaze is not None and idn in gaze
            billboard(sc, M, eye_tex, rim(pl, RADIUS[i], a), cam_right, cam_up, 0.5 if red else 0.3, 1.0, 0.5 if red else 0, 1.0 if red else 0.5)
        first += EYES[i]
    if shielded:
        for k in range(SEG):
            a0, a1 = k * 2 * math.pi / SEG, (k + 1) * 2 * math.pi / SEG
            d = lambda r, a: cam_right * r * math.cos(a) + cam_up * r * math.sin(a)
            sc.quad([d(1.55, a0), d(1.85, a0), d(1.85, a1), d(1.55, a1)], (150, 70, 255), M, ("add", 0.5))
    # halo over the head
    k = head_half / HEAD_HALF       # the halo grows with the head (and a little more: it was small for the old head too)
    hr = 0.42 if k == 1 else HALO_R
    Mhalo = mul(T(at[0], at[1] + 3.84 * 0.58 + (head_half + 0.45 * k) * SIZE, at[2]), S(SIZE))
    tilt = Rr("x", 0.35)
    band(sc, Mhalo, tilt, hr, 0.05 * hr / 0.42, True, c[:3], 0.9); band(sc, Mhalo, tilt, hr, 0.14 * hr / 0.42, True, c[3:], 0.35)


def gear(sc, m, halo=None, wings=False, t=20.0, glide=0.0):
    """Halo and Divine Wings on a humanoid whose model matrix is `m` (model px, y down)."""
    P = MODEL @ m @ S(16)       # the layer works in blocks, y down
    if halo:
        c = [0.66, 0.34, 1.0, 0.30, 0.04, 0.55] if halo == "abyssal" else [1.0, 0.80, 0.32, 1.0, 0.42, 0.06]
        Mh = mul(P, T(0, -0.74, 0.07)); tilt = Rr("x", -0.32)
        band(sc, Mh, tilt, 0.29, 0.028, True, c[:3], 0.95); band(sc, Mh, tilt, 0.29, 0.085, True, c[3:], 0.40); band(sc, Mh, tilt, 0.29, 0.035, False, c[3:], 0.35)
    if wings:
        sweep = (0.55 + 0.10 * math.sin(t * 0.09)) * (1 - glide) + 0.12 * glide
        lift = 0.04 * math.sin(t * 0.09 + 0.6) * (1 - glide); hang = 1 - 0.65 * glide
        for side in (-1, 1):
            wing(sc, P, side, sweep, lift, hang, t)
