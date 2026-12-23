"""
The Ferryman and his boat: draws his two textures. Run from the repository: python3 tools/draw_ferryman.py
With --java it also writes FerrymanModel.java from the same list of boxes, so shape and skin can't drift apart.

The prow lantern lights the paint: every pixel knows where it sits on the resting model, how far the lantern is
and whether it faces it.
"""
import math, random, sys
import numpy as np
from PIL import Image

SIZE = 256
OUT = 'src/main/resources/assets/darktorch/textures/entity/binah/ferryman'
JAVA = 'src/main/java/darktorch/client/FerrymanModel.java'


def ramp(*hexes): return [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) for h in hexes]


TAR = ramp('101416', '1b2123', '283032', '374042', '495253', '616a67', '7f8780')
SHROUD = ramp('12171a', '1c2327', '283136', '36424a', '48555e', '5e6d76', '7c8b92')
LINEN = ramp('3c3a33', '57534a', '746f63', '918b7c', 'aea896', 'c9c4b2', 'e0dccc')
SKIN = ramp('30383a', '465052', '5f6a69', '7a8581', '95a099', 'afb8ae', 'c8cfc3')
HAIR = ramp('4f585a', '6d7778', '8c9694', 'a9b1ac', 'c4cac3', 'd9ddd5', 'ebeee6')
IRON = ramp('0c0e10', '15181b', '20252a', '2e353b', '40484f', '56606a', '707b85')
BRONZE = ramp('2c2110', '46361b', '675027', '8b6d36', 'b08d4a', 'cfb06a', 'ead39a')
FLAME = [(214, 206, 170), (240, 234, 200), (255, 252, 232)]
WARM = np.array([255, 226, 164])

# name, parent, pivot, resting turn (radians, x y z), boxes: (x, y, z, w, h, d, material)
PARTS = [
    ('ferry', None, (0, 24, 0), (0, 0, 0), []),
    ('boat', 'ferry', (0, 0, 0), (0, 0, 0), []),
    ('hull', 'boat', (0, 0, 0), (0, 0, 0), [
        (-11, 1, -27, 22, 2, 46, 'floor'), (-9, 3, -27, 18, 3, 46, 'keel'),
        (11, -2, -27, 2, 6, 46, 'side'), (-13, -2, -27, 2, 6, 46, 'side'),
        (12, -7, -28, 2, 5, 48, 'rail'), (-14, -7, -28, 2, 5, 48, 'rail')]),
    ('prow', 'boat', (0, 0, -27), (0, 0, 0), [(-9, -1, -7, 18, 6, 7, 'side'), (-10, -9, -7, 2, 8, 8, 'rail'), (8, -9, -7, 2, 8, 8, 'rail'), (-6, -10, -12, 12, 13, 5, 'side')]),
    ('stem', 'boat', (0, -6, -36.8), (0.22, 0, 0), [(-2, -20, -2, 4, 24, 4, 'post')]),
    ('stem_curl', 'stem', (0, -19, 0), (0.75, 0, 0), [(-1.5, -9, -1.5, 3, 10, 3, 'post')]),
    ('stem_tip', 'stem_curl', (0, -8, 0), (0.95, 0, 0), [(-1, -7, -1, 2, 7, 2, 'post')]),
    ('stern', 'boat', (0, 0, 19), (0, 0, 0), [(-12, -3, 0, 24, 8, 17, 'deck'), (10, -9, 0, 2, 6, 15, 'rail'), (-12, -9, 0, 2, 6, 15, 'rail'), (-8, -11, 16, 16, 14, 4, 'side')]),
    ('stern_post', 'boat', (0, -9, 36.5), (-0.3, 0, 0), [(-2, -10, -2, 4, 14, 4, 'post')]),
    ('bowl', 'boat', (6, -3, 24), (0, 0.35, 0), [(-3, -3, -3, 6, 3, 6, 'bowl'), (-2, -4, -2, 4, 1, 4, 'coins')]),
    ('rope', 'boat', (-6, 1, 12), (0, 0.3, 0), [(-3, -2, -3, 6, 2, 6, 'rope')]),
    ('lantern', 'boat', (0, -34, -49.3), (0, 0, 0), [(-0.5, 0, -0.5, 1, 4, 1, 'iron'), (-2, 3, -2, 4, 2, 4, 'cap'), (-3, 5, -3, 6, 7, 6, 'lamp'), (-2, 12, -2, 4, 1, 4, 'cap')]),
    ('ferryman', 'ferry', (-3, -3, 29), (0, 0, 0), []),
    ('robe', 'ferryman', (0, -19, 0), (0, 0, 0), [(-5.5, -1, -4, 11, 13, 8, 'robe')]),
    ('hem', 'robe', (0, 10, 0), (0, 0, 0), [(-6.5, 0, -5, 13, 9, 10, 'hem')]),
    ('hem_front', 'robe', (0, 2, -4.4), (-0.06, 0, 0), [(-4, 0, -0.5, 8, 15, 1, 'strip')]),
    ('hem_back', 'robe', (0, 1, 4.4), (0.12, 0, 0), [(-5, 0, -0.5, 10, 18, 1, 'strip')]),
    ('torso', 'ferryman', (0, -18, 0), (0.32, 0, 0), [(-5, -13, -3.5, 10, 14, 7, 'torso')]),
    ('sash', 'torso', (0, -2, 0), (0, 0, 0.12), [(-5.5, -1.5, -4, 11, 3, 8, 'linen')]),
    ('mantle', 'torso', (0, -13, 0.5), (0, 0, 0), [(-7, -1.5, -4.5, 14, 6, 9, 'mantle')]),
    ('mantle_back', 'torso', (0, -10, 4.8), (0.1, 0, 0), [(-5.5, 0, -0.5, 11, 15, 1, 'strip')]),
    ('head', 'torso', (0, -13.5, -2), (-0.12, 0, 0), [(-3, -7, -4, 6, 7, 5, 'face')]),
    ('hood', 'head', (0, 0, 0), (0, 0, 0), [(-5, -9, -5, 10, 2, 10, 'hood'), (-5, -7, -5, 2, 9, 10, 'hood'), (3, -7, -5, 2, 9, 10, 'hood'), (-3, -7, 3, 6, 9, 2, 'hood')]),
    ('hood_brow', 'hood', (0, -8.5, -5), (0.3, 0, 0), [(-4, -1, -1.5, 8, 2, 2, 'brow')]),
    ('hood_tail', 'hood', (0, -7, 5), (0.5, 0, 0), [(-3, -1, -1, 6, 8, 2, 'hood')]),
    ('beard', 'head', (0, -1.5, -4), (-0.1, 0, 0), [(-2.5, 0, -1, 5, 7, 2, 'beard')]),
    ('beard_tip', 'beard', (0, 6.5, 0), (0.1, 0, 0), [(-1.5, 0, -0.5, 3, 5, 1, 'beard')]),
]
for side, s in (('left', 1), ('right', -1)):
    PARTS += [
        (f'{side}_arm', 'torso', (6 * s, -11.5, 0), (0, 0, 0), [(-2.5, -2, -2.5, 5, 12, 5, 'sleeve')]),
        (f'{side}_forearm', f'{side}_arm', (0, 9.5, 0), (0, 0, 0), [(-3, -1.5, -3, 6, 7, 6, 'cuff'), (-1.5, 5.5, -1.5, 3, 6, 3, 'arm')]),
        (f'{side}_hand', f'{side}_forearm', (0, 11.5, 0), (0, 0, 0), [(-1.5, 0, -2, 3, 2, 4, 'arm')]),
        (f'{side}_fingers', f'{side}_hand', (0, 2, -1.5), (0, 0, 0), [(-1.5, -0.5, -1, 3, 4, 1, 'arm')])]
PARTS.append(('pole', 'ferryman', (-11.5, -24, -3), (0, 0, 0), [(-1, -20, -1, 2, 84, 2, 'pole')]))

BY = {p[0]: p for p in PARTS}


def rot(x, y, z):
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]) @ np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])


def place(name, rest=None):
    """Where a part sits: its turn and its pivot, in model space."""
    _, parent, at, turn, _ = BY[name]
    if rest and name in rest: at, turn = rest[name]
    R, P = place(parent, rest) if parent else (np.eye(3), np.zeros(3))
    return R @ rot(*turn), P + R @ np.array(at, float)


def pack():
    """A texture spot for every box: tallest first, along shelves."""
    boxes = [(n, i, b) for n, _, _, _, bs in PARTS for i, b in enumerate(bs)]
    boxes.sort(key=lambda t: (-(math.ceil(t[2][4]) + math.ceil(t[2][5])), t[0], t[1]))
    spots, used = {}, np.zeros((SIZE, SIZE), bool)
    for n, i, b in boxes:
        w, h = math.ceil(2 * (b[3] + b[5])), math.ceil(b[4] + b[5])
        total = np.pad(used.astype(int).cumsum(0).cumsum(1), ((1, 0), (1, 0)))
        free = np.argwhere(total[h:, w:] - total[:-h, w:] - total[h:, :-w] + total[:-h, :-w] == 0)
        if not len(free): raise SystemExit(f'the texture is full at {n}')
        v, u = map(int, free[0]); used[v:v + h, u:u + w] = True; spots[n, i] = (u, v)
    return spots


def noise(*k): return random.Random(repr(k)).random()


def paint(mat, f, i, j, w, h, box, seed):
    """One pixel: (ramp, step 0 to 6, or a plain colour), glows?  f is the face, i across, j down. None is clear."""
    n, streak, side = noise(seed, f, i, j), noise(seed, f, i), f in 'nsew'
    edge = i in (0, w - 1)
    if mat in ('floor', 'keel', 'side', 'rail', 'deck'):
        along = (j if f in 'ud' else i); across = (i if f in 'ud' else j)
        k = 2 + (noise(seed, f, across, along // 5) > .62) - (noise(seed, f, across, along // 7, 'd') > .72)
        plank = 5 if mat in ('floor', 'deck') else 3
        if across % plank == plank - 1: k -= 1
        elif across % plank == 0: k += 1
        if mat in ('floor', 'deck') and f == 'u':
            if along % 14 == (5 if (across // plank) % 2 else 11): k = 0
            if along % 14 in ((3, 7) if (across // plank) % 2 else (9, 13)) and across % plank == 2: return IRON, 4, False
        if mat == 'rail':
            if f == 'u': k = 4 + (noise(seed, along // 4) > .5) - (noise(seed, along) > .85)
            if f in 'ew' and h > 3:         # the tally of everyone he has carried, on the inside
                inner = (f == 'e') == (box[0] < 0)
                if inner and j in (1, 2, 3) and i > 2 and i < w - 2:
                    g, m = divmod(i - 3, 10)
                    if noise(seed, 'gap', g) > .18 and (m in (0, 2, 4, 6) or (m == 7 - 2 * (j - 1) or m == 6 - 2 * (j - 1))): return LINEN, 3 if m % 2 == 0 else 4, False
            if j == 0 and side: k += 2
        if mat == 'keel': k -= 1
        return TAR, max(0, k), False
    if mat == 'post':
        k = 3 + (edge and f != 's') - (noise(seed, f, i, j // 4) > .7)
        if side and j % 9 in (6, 7): return LINEN, 2 + (j % 9 == 6) + (n > .7), False        # wrapped where it was mended
        return TAR, k + 1, False
    if mat == 'pole':
        if side and 14 <= j <= 33: return LINEN, 2 + (j % 3 == 0) + (n > .8), False          # worn wrapping where he holds it
        return BRONZE if False else SKIN, 1 + (streak > .5) + (noise(seed, f, j // 5) > .6), False
    if mat == 'bowl':
        return BRONZE, (3 if j == 0 else 1 + (n > .6)) if side else 1, False
    if mat == 'coins': return BRONZE, 3 + int(n * 3), n > .9
    if mat == 'rope': return LINEN, 1 + ((i + j) % 3 == 0) + (j % 2 == 0) if side else 1 + (max(abs(i - 2.5), abs(j - 2.5)) // 1 % 2 == 0) * 2, False
    if mat in ('iron', 'cap'): return IRON, 3 + (n > .7) + (j == 0), False
    if mat == 'lamp':
        if f in 'ud': return IRON, 3, False
        if edge or j in (0, h - 1): return IRON, 4 if j == 0 else 3, False
        d = abs(i - (w - 1) / 2) + abs(j - 3.6) * .7
        return FLAME[2 if d < 1.6 else 1 if d < 2.6 else 0], None, True
    if mat in ('robe', 'hem', 'strip', 'torso', 'mantle', 'sleeve', 'cuff', 'hood', 'brow'):
        if f in 'ud' and mat in ('hem', 'cuff'): return SHROUD, 0, False
        fold = (0, 1, 1, 0, -1, 0, 1, -1)[(i + int(3 * noise(seed, f))) % 8] if side else 0
        k = 2 + fold + (noise(seed, f, i, j // 4) > .75) - (noise(seed, f, i, j // 6, 'x') > .8)
        if mat in ('hem', 'strip'):
            left = h - j - 1; tear = int(noise(seed, f, i // 2) * (6 if mat == 'strip' else 4)) + (streak > .8)
            if side and left < tear: return None
            k -= j > h * .6; k += left == tear                                                # wet and dark below, frayed light at the end
        if mat == 'strip' and j in (4, 5) and side: return LINEN, 2 + (j == 4) - (streak > .75), False
        if mat == 'cuff' and side and j >= h - 2: k += 2 if j == h - 1 else 1
        if mat == 'sleeve' and side and j % 5 == 4 and streak > .3: return LINEN, 2 + (n > .6), False
        if mat == 'mantle' and (j == 0 and side or f == 'u' and (edge or j in (0, h - 1))): k += 1
        if mat == 'mantle' and side and j >= h - 1 - (streak > .5): k -= 1
        if mat == 'torso' and side and (i + j) % 9 in (0, 1) and f == 'n': return LINEN, 2 + ((i + j) % 9 == 0), False
        if mat == 'hood' and f == 'n': return LINEN, 3 + (n > .5) - (j > h - 3), False         # the pale edge round his face
        if mat == 'hood' and f in 'ew' and ((box[0] < 0) == (f == 'e')): k = 0                  # the inside of the hood
        if mat == 'hood' and side and noise(seed, f, 'band', (j + i // 3) // 3) > .72: return LINEN, 1 + (n > .7), False
        if mat == 'brow': return LINEN, 4 - (j if side else 0) + (n > .7), False
        return SHROUD, max(0, min(6, k + 1)), False
    if mat == 'linen': return LINEN, 3 + (j == 0) - (j == h - 1) - (streak > .7), False
    if mat == 'arm':
        k = 3 + (i == 1) - (n > .8) - (side and j % 3 == 2 and h <= 5 and n > .5)
        return SKIN, k, False
    if mat == 'beard':
        if side and j >= h - 1 - (streak > .55): return None if j == h - 1 and streak > .55 else (HAIR, 2, False)
        return HAIR, 3 + (streak > .5) - (streak < .22) * 2 + (j == 0), False
    if mat == 'face':
        if f != 'n': return SKIN, 0 if f != 'u' else 1, False
        rows = ('111111', '122221', '3cbbc3', '2bbbb2', '223322', '144441', '012210')      # brow, eyes, cheeks, mouth
        coin = {(0, 2): 5, (1, 2): 4, (0, 3): 4, (1, 3): 3, (4, 2): 5, (5, 2): 4, (4, 3): 4, (5, 3): 3}.get((i, j))
        if coin is not None: return BRONZE, coin + 1 if coin == 5 else coin, coin == 5      # the dead man's fare, on his own eyes
        k = {'0': 0, '1': 1, '2': 2, '3': 3, '4': 4}.get(rows[j][i], 2)
        return SKIN, k, False
    raise ValueError(mat)


def main():
    spots = pack(); skin, glow = Image.new('RGBA', (SIZE, SIZE)), Image.new('RGBA', (SIZE, SIZE))
    R, P = place('lantern'); lamp = P + R @ np.array([0, 8.5, 0])
    for name, _, _, _, boxes in PARTS:
        R, P = place(name)
        for bi, (x, y, z, w, h, d, mat) in enumerate(boxes):
            u, v = spots[name, bi]; seed = f'{name}{bi}'
            faces = {'u': (u + d, v, w, d, lambda i, j: (x + i, y, z + d - j), (0, -1, 0)), 'd': (u + d + w, v, w, d, lambda i, j: (x + i, y + h, z + d - j), (0, 1, 0)),
                     'w': (u, v + d, d, h, lambda i, j: (x, y + j, z + d - i), (-1, 0, 0)), 'n': (u + d, v + d, w, h, lambda i, j: (x + i, y + j, z), (0, 0, -1)),
                     'e': (u + d + w, v + d, d, h, lambda i, j: (x + w, y + j, z + i), (1, 0, 0)), 's': (u + 2 * d + w, v + d, w, h, lambda i, j: (x + w - i, y + j, z + d), (0, 0, 1))}
            for f, (fu, fv, fw, fh, at, nrm) in faces.items():
                for j in range(fh):
                    for i in range(fw):
                        got = paint(mat, f, i, j, fw, fh, (x, y, z), seed)
                        if got is None: continue
                        ramp_, step, shines = got
                        if step is None: c = np.array(ramp_, float)
                        else:
                            to = lamp - (P + R @ np.array(at(i + .5, j + .5), float)); dist = np.linalg.norm(to)
                            face = float((R @ np.array(nrm)) @ to) / dist
                            light = max(0, .35 + .65 * face) * 2.6 / (1 + (dist / 24) ** 2)
                            light = math.floor(light * 2 + .5 * noise(seed, f, i, j, 'l')) / 2      # in steps, as paint
                            c = np.array(ramp_[int(max(0, min(6, step + math.floor(light + .01))))], float)
                            c = c * (1 - min(.42, .16 * light)) + c * WARM / 200 * min(.42, .16 * light)
                        px = tuple(int(max(0, min(255, q))) for q in c) + (255,)
                        skin.putpixel((fu + i, fv + j), px)
                        if shines: glow.putpixel((fu + i, fv + j), px)
    skin.save(OUT + '.png'); glow.save(OUT + '_glow.png')
    if '--java' in sys.argv: java(spots)


def num(v): return f'{float(v):.4f}'.rstrip('0').rstrip('.') + ('.0F' if float(v) == int(float(v)) else 'F')


def java(spots):
    var = lambda n: 'root' if n is None else ''.join(w.capitalize() if k else w for k, w in enumerate(n.split('_')))
    out = []
    for n, parent, at, turn, boxes in PARTS:
        cubes = 'CubeListBuilder.create()' + ''.join('\n                .texOffs(%d, %d).addBox(%s)' % (*spots[n, i], ', '.join(num(q) for q in b[:6])) for i, b in enumerate(boxes))
        pose = f'PartPose.offsetAndRotation({", ".join(num(q) for q in (*at, *turn))})' if any(turn) else f'PartPose.offset({", ".join(num(q) for q in at)})'
        used = any(p[1] == n for p in PARTS)
        out.append(f'        {"PartDefinition " + var(n) + " = " if used else ""}{var(parent)}.addOrReplaceChild("{n}", {cubes}, {pose});')
    with open(JAVA, 'w', newline='\n') as f:
        f.write('''package darktorch.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** The Ferryman in his boat. The boxes come from tools/draw_ferryman.py, which also paints them: change them there. */
public class FerrymanModel extends EntityModel<LivingEntityRenderState> {
    public FerrymanModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
''' + '\n'.join(out) + f'''
        return LayerDefinition.create(mesh, {SIZE}, {SIZE});
    }}
}}
''')


if __name__ == '__main__': main()
