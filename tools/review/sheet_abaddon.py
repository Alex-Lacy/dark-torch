"""Abaddon in each phase, his eye, and the angel gear on a player. Run: python3 tools/review/sheet_abaddon.py <out dir>"""
import re, sys
from common import *
from ents import *
from angel import *

NIGHT = (16, 16, 24); DUSK = (60, 70, 96)


def relief_table():
    src = open(os.path.join(ROOT, "src/main/java/io/github/alexlacy/darktorch/client/AbaddonRelief.java")).read()
    rows = re.findall(r'"([0-9]+)"', src)
    joined = "".join(rows)
    return [joined[i * 256:(i + 1) * 256] for i in range(4)] if len(joined) >= 1024 else None


def cam(az, pitch):
    a, p = math.radians(az), math.radians(pitch)
    d = np.array([math.sin(a) * math.cos(p), math.sin(p), math.cos(a) * math.cos(p)]); right = np.array([math.cos(a), 0, -math.sin(a)])
    return right, np.cross(d, right)


def boss(size=(520, 470), az=180, pitch=6, bg=NIGHT, ppb=44, player=True, **kw):
    sc = Scene(); right, up = cam(az, pitch)
    if player:
        humanoid(sc, at=(5.4, 0, 0), yaw=180)
    abaddon(sc, cam_right=right, cam_up=up, relief=relief_table(), **kw)
    return render(sc, ortho(az, pitch, (0.6, 2.4, 0), ppb, size), size, bg=bg, two_sided_light=False)


def main(out):
    cells = [("Phase look: gold wheels (a player stands at the right for scale)", boss()),
             ("Eclipse: wheels cool to violet", boss(eclipse=1.0, spin=140, t=90)),
             ("Judgement: white-hot, three red eyes about to fire", boss(heat=1.0, spin=260, t=150, gaze={3, 15, 27})),
             ("Enraged, shielded, a red gaze eye", boss(enraged=True, shielded=True, spin=90, gaze={9}, face=1)),
             ("Same gold look against daylight", boss(bg=(150, 170, 190))),
             ("Wheels folded flat for the dive", boss(align=1.0, spin=200))]
    print(grid_sheet(cells, 2, (530, 474), "Abaddon as drawn by the renderer", os.path.join(out, "06-abaddon.png"), 26,
                     sub="Ported from AbaddonRenderer; glow is additive here as in game, bloom and particles are not shown"))
    # head faces flat, the eye, and the gear
    head = texture("darktorch:entity/abaddon/head"); eye = texture("darktorch:entity/abaddon/eye")
    cells = [("head texture: man, lion, ox, eagle / top, bottom", up(head, 8, (16, 16, 24))), ("eye: open, firing", up(eye, 10, (16, 16, 24)))]
    print(grid_sheet(cells, 2, (530, 260), "Abaddon's textures", os.path.join(out, "07-abaddon-textures.png"), 26))
    cells = []
    for label, kw, az, bg in (("Halo of Flame, front", dict(halo="flame"), 160, NIGHT), ("Abyssal Halo, front", dict(halo="abyssal"), 160, NIGHT),
                              ("Divine Wings, back", dict(wings=True), 20, NIGHT), ("Divine Wings, side", dict(wings=True), 90, NIGHT),
                              ("Halo and wings, day", dict(halo="flame", wings=True), 35, (150, 170, 190)), ("Abyssal Halo, day", dict(halo="abyssal"), 160, (150, 170, 190)),
                              ("Wings while gliding, from behind", dict(wings=True, glide=1.0), 20, NIGHT), ("Wings over netherite armour", dict(wings=True, armour=True), 35, DUSK)):
        sc = Scene()
        arm = kw.pop("armour", False)
        m = humanoid(sc, yaw=0, armour=texture("entity/equipment/humanoid/netherite") if arm else None, leggings=texture("entity/equipment/humanoid_leggings/netherite") if arm else None)
        gear(sc, m, **kw)
        cells.append((label, render(sc, ortho(az, 8, (0, 1.15, 0), 84, (260, 260)), (260, 260), bg=bg, two_sided_light=False)))
    print(grid_sheet(cells, 4, (266, 262), "Angel gear worn", os.path.join(out, "08-angel-gear.png"), 26))


if __name__ == "__main__":
    main(sys.argv[1])
