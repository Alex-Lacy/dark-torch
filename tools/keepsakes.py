"""Turns ten small finds' drawings into real blocks: the keepsakes, one for each floor.

Each `loose` piece of the find (data/darktorch/finds/<name>.json) becomes the elements of its block's model, stretched
and turned the way the find shows it; `set` blocks that are part of the shape come too. The whole is scaled to one
block across, and up to two high. Pieces that move (a globe's ball, the scale's pans) go in models of their own, drawn
by the block's renderer, and where they turn about is written to data/darktorch/keepsakes.json.

The ones marked `drawn` have models of their own, by tools/draw_keepsakes.py; everything else about them still comes from here.

Run again whenever a find is redrawn:  python3 tools/keepsakes.py
"""
import json
import math
import os
import zipfile

ROOT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources')
MOD = os.path.join(ROOT, 'assets', 'darktorch')
FINDS = os.path.join(ROOT, 'data', 'darktorch', 'finds')
JAR = '/root/.gradle/caches/neoformruntime/artifacts/minecraft_26.3_client.jar'
VANILLA = zipfile.ZipFile(JAR)

# What a state is when the find doesn't say: what a block display shows.
DEFAULTS = {'axis': 'y', 'type': 'bottom', 'lit': 'false', 'candles': '1', 'half': 'lower', 'waterlogged': 'false', 'up': 'true',
            'north': 'false', 'east': 'false', 'south': 'false', 'west': 'false', 'facing': 'north', 'face': 'floor', 'powered': 'false',
            'hanging': 'false', 'snowy': 'false'}
WALL_SIDES = {'north': 'none', 'east': 'none', 'south': 'none', 'west': 'none'}


def is_moving(name, step):
    return False


# Each keepsake: its block's id, which `set` blocks of the find belong to it, which loose pieces to leave out, which move,
# and which piece is a candle that's lit when the block is.
def white(s):
    return s[4] == 'white_concrete'


KEEPSAKES = {
    'chokmah_hourglass': dict(block='hourglass', sets=[(0, 1, 0), (0, 3, 0)], tall=True, title='Hourglass',
                              # The whole glass turns over; the sand in each end and the thread between are drawn by how far it has run.
                              parts={'frame': lambda s: not white(s),
                                     'top': lambda s: white(s) and s[2] > 2.6,
                                     'bottom': lambda s: white(s) and s[2] < 1.6 and s[7] == 0,
                                     'stream': lambda s: white(s) and s[7] != 0}),
    'daat_own_grave': dict(block='own_headstone', sets=[(0, 1, -1), (0, 2, -1), (-1, 1, -1)], title='Your Own Headstone',
                           leave=lambda s: s[3] > -0.3, lit=True, points={'name': [0, 1.8965, -0.49]}, drawn=True),
    'chesed_loaf_scale': dict(block='loaf_scale', sets=[(0, 1, 0)], title='Loaf Scale',
                              # The weight in the right pan is something put on it; the scale starts empty and level.
                              leave=lambda s: s[4] == 'polished_deepslate' and abs(s[1] - 0.83) < 0.01 and s[8] > 0.15,
                              level=True,
                              parts={'beam': lambda s: s[4] == 'stripped_spruce_wood',
                                     'left': lambda s: s[1] < -0.3,
                                     'right': lambda s: s[1] > 0.3}),
    'gevurah_ram_horn': dict(block='rams_horn', sets=[], title="Ram's Horn", drawn=True),
    'tiferet_statues_lantern': dict(block='statues_lantern', sets=[(0, 1, 0)], title="Statue's Lantern", lit=True),
    'netzach_potted_helmet': dict(block='potted_helmet', sets=[], title='Potted Helmet',
                                  # The dead sprig isn't part of it: a plant put in grows where it stood.
                                  leave=lambda s: s[4] in ('stripped_spruce_wood', 'stripped_oak_wood'), anchors={'plant': 'dirt'}, drawn=True),
    'hod_half_globe': dict(block='half_globe', sets=[(0, 1, 0)], title='Half Globe', drawn=True,
                           parts={'ball': lambda s: s[2] > 2.1 and s[4] != 'stripped_spruce_wood' and not (s[4] == 'hall_brass' and abs(abs(s[1]) - 0.4) < 0.06)}),
    'yesod_ivory_hare': dict(block='ivory_hare', sets=[], title='Ivory Hare', parts={'hare': lambda s: True}),
    'malkuth_small_throne': dict(block='small_throne', sets=[], title='Small Throne', anchors={'seat': 'red_wool'}),
    'paradise_bird_bath': dict(block='bird_bath', sets=[], title='Bird Bath'),
}


# ---- Reading models ----

def read(ref, kind):
    ns, path = ref.split(':') if ':' in ref else ('minecraft', ref)
    if ns == 'minecraft':
        try:
            return json.loads(VANILLA.read(f'assets/minecraft/{kind}/{path}.json'))
        except KeyError:
            return None
    p = os.path.join(ROOT, 'assets', ns, kind, path + '.json')
    return json.load(open(p)) if os.path.exists(p) else None


def block_id(name):
    name = name.split('[')[0]
    if ':' in name:
        return name
    return 'darktorch:' + name if os.path.exists(os.path.join(MOD, 'blockstates', name + '.json')) else 'minecraft:' + name


def props(name):
    out = dict(DEFAULTS)
    if name.split('[')[0].endswith('_wall'):
        out.update(WALL_SIDES)
    if '[' in name:
        for kv in name.split('[')[1].rstrip(']').split(','):
            k, v = kv.split('=')
            out[k] = v
    return out


def matches(cond, state):
    if cond in ('', None):
        return True
    if isinstance(cond, str):
        return all(state.get(k) == v for k, v in (kv.split('=') for kv in cond.split(',')))
    if 'OR' in cond:
        return any(matches(c, state) for c in cond['OR'])
    if 'AND' in cond:
        return all(matches(c, state) for c in cond['AND'])
    return all(state.get(k) in str(v).split('|') for k, v in cond.items())


def variants(name):
    """The models a block's default state shows, each with its x and y turn."""
    bs = read(block_id(name), 'blockstates')
    state = props(name)
    out = []
    if 'variants' in bs:
        for key, v in bs['variants'].items():
            if matches(key, state):
                out.append(v[0] if isinstance(v, list) else v)
                break
    else:
        for part in bs['multipart']:
            if matches(part.get('when'), state):
                a = part['apply']
                out.append(a[0] if isinstance(a, list) else a)
    return out


def elements(model_ref):
    """A model's elements, with each face's texture worked out to a real one."""
    textures, chain = {}, []
    ref = model_ref
    while ref:
        m = read(ref, 'models')
        if m is None:
            raise SystemExit(f'no model {ref}')
        chain.append(m)
        ref = m.get('parent')
        if ref and ref.startswith('builtin/'):
            break
    for m in reversed(chain):
        textures.update(m.get('textures', {}))
    els = next((m['elements'] for m in chain if 'elements' in m), [])

    def resolve(t, depth=0):
        # A texture may be written out in full, with its sprite and how it's drawn.
        t = t['sprite'] if isinstance(t, dict) else t
        while t.startswith('#') and depth < 10:
            t = textures.get(t[1:], t)
            t = t['sprite'] if isinstance(t, dict) else t
            depth += 1
        return t if ':' in t else 'minecraft:' + t

    out = []
    for e in els:
        faces = {d: dict(f, texture=resolve(f['texture'])) for d, f in e['faces'].items() if not f['texture'].startswith('#') or f['texture'][1:] in textures}
        out.append(dict(e, faces=faces))
    return out, resolve('#particle') if 'particle' in textures else None


# ---- Turning ----

def mat_mul(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def rx(d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d))
    return [[1, 0, 0], [0, c, -s], [0, s, c]]


def ry(d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d))
    return [[c, 0, s], [0, 1, 0], [-s, 0, c]]


def rz(d):
    c, s = math.cos(math.radians(d)), math.sin(math.radians(d))
    return [[c, -s, 0], [s, c, 0], [0, 0, 1]]


def apply(m, v):
    return [sum(m[i][k] * v[k] for k in range(3)) for i in range(3)]


def euler_zyx(m):
    """x, y, z in degrees such that Rz(z) Ry(y) Rx(x) = m: how a model element's turn is read."""
    sy = max(-1.0, min(1.0, -m[2][0]))
    y = math.asin(sy)
    if abs(math.cos(y)) > 1e-6:
        x = math.atan2(m[2][1], m[2][2])
        z = math.atan2(m[1][0], m[0][0])
    else:
        x = math.atan2(-m[1][2], m[1][1])
        z = 0.0
    return [round(math.degrees(a), 3) for a in (x, y, z)]


IDENTITY = [[1, 0, 0], [0, 1, 0], [0, 0, 1]]


def auto_uv(d, f, t):
    fx, fy, fz = f
    tx, ty, tz = t
    return {'down': [fx, 16 - tz, tx, 16 - fz], 'up': [fx, fz, tx, tz], 'north': [16 - tx, 16 - ty, 16 - fx, 16 - fy],
            'south': [fx, 16 - ty, tx, 16 - fy], 'west': [fz, 16 - ty, tz, 16 - fy], 'east': [16 - tz, 16 - ty, 16 - fz, 16 - fy]}[d]


def boxes_of(block, centre, size, turn, lit=False):
    """A piece's boxes in the find's own coordinates: (low, high, turn matrix, origin, faces)."""
    out = []
    for v in variants(block):
        if v.get('x', 0) or v.get('y', 0):
            print(f'  note: {block} is turned in its blockstate; drawn unturned')
        ref = v['model']
        if lit and 'candle' in ref and not ref.endswith('_lit'):
            ref += '_lit'
        els, _ = elements(ref)
        for e in els:
            f, t = e['from'], e['to']
            lo = [centre[k] + size[k] * (f[k] / 16 - 0.5) for k in range(3)]
            hi = [centre[k] + size[k] * (t[k] / 16 - 0.5) for k in range(3)]
            m, origin = turn, centre
            r = e.get('rotation')
            if r:
                # Its own turn, about its own middle, then the piece's. Close enough when the piece is stretched.
                own = {'x': rx, 'y': ry, 'z': rz}[r['axis']](r['angle']) if 'axis' in r else mat_mul(mat_mul(rz(r.get('z', 0)), ry(r.get('y', 0))), rx(r.get('x', 0)))
                o = [centre[k] + size[k] * (r['origin'][k] / 16 - 0.5) for k in range(3)]
                # Turn the element about o, then the whole about the centre: same as turning about o' = centre + turn(o - centre).
                origin = [centre[k] + apply(turn, [o[j] - centre[j] for j in range(3)])[k] for k in range(3)]
                lo = [origin[k] + (lo[k] - o[k]) for k in range(3)]
                hi = [origin[k] + (hi[k] - o[k]) for k in range(3)]
                m = mat_mul(turn, own)
            faces = {}
            for d, face in e['faces'].items():
                face = {k: v for k, v in face.items() if k not in ('cullface', 'tintindex')}
                if 'uv' not in face:
                    face['uv'] = auto_uv(d, f, t)
                faces[d] = face
            out.append((lo, hi, m, origin, faces, e.get('light_emission')))
    return out


def corners(b):
    lo, hi, m, o, _, _ = b
    for c in range(8):
        p = [hi[k] if c >> k & 1 else lo[k] for k in range(3)]
        yield [o[k] + apply(m, [p[j] - o[j] for j in range(3)])[k] for k in range(3)]


# ---- Writing ----

def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(data, f, indent=1)
        f.write('\n')


def model_json(boxes, fit, particle):
    k, cx, y0, cz = fit
    textures, els = {}, []

    def tex(t):
        if t not in textures.values():
            textures[f't{len(textures)}'] = t
        return '#' + next(n for n, v in textures.items() if v == t)

    def px(p):
        return [round(((p[0] - cx) * k + 0.5) * 16, 4), round((p[1] - y0) * k * 16, 4), round(((p[2] - cz) * k + 0.5) * 16, 4)]

    for lo, hi, m, o, faces, glow in boxes:
        a, b = px(lo), px(hi)
        e = {'from': [min(a[i], b[i]) for i in range(3)], 'to': [max(a[i], b[i]) for i in range(3)],
             'faces': {d: dict(f, texture=tex(f['texture'])) for d, f in faces.items()}}
        if m != IDENTITY:
            x, y, z = euler_zyx(m)
            if abs(x) + abs(y) + abs(z) > 1e-3:
                e['rotation'] = {'origin': px(o), 'x': x, 'y': y, 'z': z}
        if glow:
            e['light_emission'] = glow
        els.append(e)
    textures['particle'] = particle or next(iter(textures.values()), 'minecraft:block/stone')
    return {'textures': textures, 'elements': els}


def gui(height):
    s = 0.625 / max(1.0, height)
    return {'gui': {'rotation': [30, 45, 0], 'translation': [0, -1 if height > 1 else 0, 0], 'scale': [s, s, s]},
            'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.25 / max(1, height)] * 3},
            'fixed': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [0.5 / max(1, height)] * 3},
            'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375 / max(1, height)] * 3},
            'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 0, 0], 'scale': [0.4 / max(1, height)] * 3},
            'firstperson_lefthand': {'rotation': [0, 45, 0], 'translation': [0, 0, 0], 'scale': [0.4 / max(1, height)] * 3}}


def build(find, spec, info):
    steps = json.load(open(os.path.join(FINDS, find + '.json')))['do']
    leave = spec.get('leave', lambda s: False)
    parts = spec.get('parts', {})
    lit_variants = [False, True] if spec.get('lit') else [False]
    made = {}
    for lit in lit_variants:
        groups = {'': []}
        for p in parts:
            groups[p] = []
        for s in steps:
            if s[0] == 'set' and tuple(s[1:4]) in spec['sets']:
                groups[next((p for p, f in parts.items() if f(['loose', s[1], s[2] + 0.5, s[3], s[4], 0, 0, 0, 1, 1, 1])), '')] += boxes_of(s[4], [s[1], s[2] + 0.5, s[3]], [1, 1, 1], IDENTITY, lit)
            elif s[0] == 'loose' and not leave(s):
                name, yaw, pitch, roll, sx, sy, sz = s[4], s[5], s[6], s[7], s[8], s[9], s[10]
                x, y, z = s[1], s[2], s[3]
                if spec.get('level'):
                    if name == 'stripped_spruce_wood':
                        roll = 0
                    elif x < -0.3:
                        y += 0.12
                    elif x > 0.3:
                        y -= 0.12
                turn = mat_mul(mat_mul(ry(-yaw), rx(pitch)), rz(roll))
                group = next((p for p, f in parts.items() if f(s)), '')
                groups[group] += boxes_of(name, [x, y, z], [sx, sy, sz], turn, lit)
        made[lit] = groups
    # One fit for all of it, so the parts line up with the rest.
    allc = [c for g in made[False].values() for b in g for c in corners(b)]
    lo = [min(c[k] for c in allc) for k in range(3)]
    hi = [max(c[k] for c in allc) for k in range(3)]
    width = max(hi[0] - lo[0], hi[2] - lo[2])
    height = hi[1] - lo[1]
    k = min(1.0, 1.0 / width, 2.0 / height)
    fit = (k, (lo[0] + hi[0]) / 2, lo[1], (lo[2] + hi[2]) / 2)
    tall = height * k > 1.0001
    block = spec['block']
    _, particle = elements(variants(next((s[4] for s in steps if s[0] == 'loose' and not leave(s)), 'stone'))[0]['model'])
    for lit, groups in made.items():
        if spec.get('drawn'):
            continue
        suffix = '_lit' if lit else ''
        write(os.path.join(MOD, 'models', 'block', 'keepsake', block + suffix + '.json'), model_json(groups[''], fit, particle))
        for p in parts:
            if lit:
                continue
            write(os.path.join(MOD, 'models', 'block', 'keepsake', f'{block}_{p}.json'), model_json(groups[p], fit, particle))
    whole = model_json([b for g in made[False].values() for b in g], fit, particle)
    whole['display'] = gui(height * k)
    whole['parent'] = 'minecraft:block/block'
    if not spec.get('drawn'):
        write(os.path.join(MOD, 'models', 'item', 'keepsake', block + '.json'), whole)
    write(os.path.join(MOD, 'items', block + '.json'), {'model': {'type': 'minecraft:model', 'model': f'darktorch:item/keepsake/{block}'}})
    if tall:
        write(os.path.join(MOD, 'models', 'block', 'keepsake', block + '_upper.json'), {'textures': {'particle': particle}})

    # Facing: the model as drawn faces south; the block faces whoever put it down.
    turns = {'south': 0, 'west': 90, 'north': 180, 'east': 270}
    var = {}
    for facing, y in turns.items():
        for lit in lit_variants:
            for half in (['lower', 'upper'] if tall else [None]):
                key = [f'facing={facing}']
                if half:
                    key.append(f'half={half}')
                if spec.get('lit'):
                    key.append(f'lit={str(lit).lower()}')
                name = block + ('_upper' if half == 'upper' else '_lit' if lit else '')
                v = {'model': f'darktorch:block/keepsake/{name}'}
                if y:
                    v['y'] = y
                var[','.join(key)] = v
    write(os.path.join(MOD, 'blockstates', block + '.json'), {'variants': var})

    def px(p):
        return [round(((p[0] - fit[1]) * k + 0.5) * 16, 3), round((p[1] - fit[2]) * k * 16, 3), round(((p[2] - fit[3]) * k + 0.5) * 16, 3)]

    a, b = px(lo), px(hi)
    entry = {'block': block, 'title': spec['title'], 'tall': tall, 'scale': round(k, 4),
             'box': [round(max(0, min(a[i], b[i])), 2) for i in range(3)] + [round(min(32 if i == 1 else 16, max(a[i], b[i])), 2) for i in range(3)], 'parts': {}}
    for p in parts:
        cs = [c for bx in made[False][p] for c in corners(bx)]
        if not cs:
            continue
        plo = [min(c[i] for c in cs) for i in range(3)]
        phi = [max(c[i] for c in cs) for i in range(3)]
        entry['parts'][p] = {'low': px(plo), 'high': px(phi)}
    # Points the block's code needs, in the model's own pixels: the top middle of some pieces, or a place in the find.
    # The real blocks of the find that go with it when it's broken.
    entry['takes'] = sorted({block_id(st[4]) for st in steps if st[0] == 'set' and tuple(st[1:4]) in spec['sets']})
    entry['points'] = {}
    for name, of in spec.get('anchors', {}).items():
        cs = [c for s in steps if s[0] == 'loose' and s[4] == of for c in corners(boxes_of(s[4], s[1:4], s[8:11], mat_mul(mat_mul(ry(-s[5]), rx(s[6])), rz(s[7])))[0])]
        entry['points'][name] = px([sum(c[0] for c in cs) / len(cs), max(c[1] for c in cs), sum(c[2] for c in cs) / len(cs)])
    for name, at in spec.get('points', {}).items():
        entry['points'][name] = px(at)
    info[find] = entry
    print(f'{find}: {block}, scale {k:.3f}, {height * k:.2f} high, {len(made[False][""])} still boxes' + ''.join(f', {p} {len(made[False][p])}' for p in parts))

    # It gives itself back, from its lower half only.
    # Written as 26.3 writes its own: one condition each, under "condition".
    item = {'type': 'minecraft:item', 'name': f'darktorch:{block}'}
    if tall:
        item['condition'] = {'type': 'minecraft:match_block', 'blocks': f'darktorch:{block}', 'state': {'half': 'lower'}}
    pool = {'condition': {'type': 'minecraft:survives_explosion'}, 'entries': [item], 'rolls': 1}
    write(os.path.join(ROOT, 'data', 'darktorch', 'loot_table', 'blocks', block + '.json'), {'type': 'minecraft:block', 'pools': [pool]})
    # And the find, broken, gives it.
    write(os.path.join(ROOT, 'data', 'darktorch', 'loot_table', 'finds', find + '.json'),
          {'type': 'minecraft:chest', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'darktorch:{block}'}]}]})


def main():
    info = {}
    for find, spec in KEEPSAKES.items():
        build(find, spec, info)
    write(os.path.join(ROOT, 'data', 'darktorch', 'keepsakes.json'), info)
    # The moving parts, as states of one block that's never placed, so their renderers can draw them.
    parts = {f'part={e["block"]}_{p}': {'model': f'darktorch:block/keepsake/{e["block"]}_{p}'} for e in info.values() for p in e['parts']}
    write(os.path.join(MOD, 'blockstates', 'keepsake_part.json'), {'variants': parts})
    print('parts:', ' '.join(k[5:] for k in parts))
    # Their names, added by hand to the Abyss's word list, which keeps its own order and layout.
    lang = os.path.join(ROOT, 'assets', 'darktorch_abyss', 'lang', 'en_us.json')
    text = open(lang).read()
    words = json.loads(text)
    new = [f' "block.darktorch.{e["block"]}": {json.dumps(e["title"])}' for e in info.values() if f'block.darktorch.{e["block"]}' not in words]
    if new:
        end = text.rstrip().rindex('}')
        body = text[:end].rstrip()
        text = body + ',\n' + ',\n'.join(new) + '\n}\n'
        json.loads(text)
        open(lang, 'w').write(text)

if __name__ == '__main__':
    main()
