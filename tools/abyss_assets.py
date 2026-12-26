"""
Writes the block states, models, item definitions, loot tables, recipes, tags and names of everything in the Abyss.
Run from the repository: python3 tools/abyss_assets.py

Only writes JSON; the textures come from draw_abyss_blocks.py. Names go in their own language file
(assets/darktorch_abyss/lang), so that work on other parts of the mod never meets it.
"""
import json
from pathlib import Path

RES = Path('src/main/resources')
A, D = RES / 'assets/darktorch', RES / 'data/darktorch'
NS = 'darktorch:'
TEX = NS + 'block/abyss/'
MOD = NS + 'block/abyss/'
ITEM = NS + 'item/abyss/'
MC = 'minecraft:block/'
names, pickaxe, shovel, axe, tags = {}, [], [], [], {}


def write(path, data):
    # Loot, offerings, sounds and names are tuned by hand and by other threads, so what's there already wins over what's written here.
    if path.exists():
        if 'loot_table/' in path.as_posix() or 'tags/item/tithe/' in path.as_posix():
            return
        if 'tags/item/relic_slot/' in path.as_posix():
            there = json.loads(path.read_text())['values']
            data = {**data, 'values': there + [v for v in data['values'] if v not in there]}
        if path.name in ('sounds.json', 'en_us.json'):
            data = {**data, **json.loads(path.read_text())}
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=1) + '\n')


def model(name, data):
    write(A / f'models/block/abyss/{name}.json', data)
    return MOD + name


def state(block, data):
    write(A / f'blockstates/{block}.json', data)


def item(name, ref):
    write(A / f'items/{name}.json', {'model': {'type': 'minecraft:model', 'model': ref}})


def flat(name, texture, parent='minecraft:item/generated'):
    write(A / f'models/item/abyss/{name}.json', {'parent': parent, 'textures': {'layer0': texture}})
    item(name, ITEM + name)


def spawn_egg(mob, otherwise):
    """A spawn egg: its own picture from draw_spawn_eggs.py if it has one, or the vanilla one it stands in for."""
    if (RES / f'assets/darktorch/textures/item/{mob}_spawn_egg.png').exists():
        flat(mob + '_spawn_egg', f'{NS}item/{mob}_spawn_egg')
    else:
        item(mob + '_spawn_egg', otherwise)


def title(block):
    small = {'of', 'the'}
    return ' '.join(w if w in small else w.capitalize() for w in block.split('_'))


def drops(block, entry=None, condition=True):
    pool = {'rolls': 1, 'entries': [entry or {'type': 'minecraft:item', 'name': NS + block}]}
    if condition:
        pool['condition'] = {'type': 'minecraft:survives_explosion'}
    write(D / f'loot_table/blocks/{block}.json', {'type': 'minecraft:block', 'pools': [pool], 'random_sequence': f'{NS}blocks/{block}'})


SILK = 'minecraft:tool/can_silk_touch'


def named(block, tool=None, name=None):
    names[f'block.darktorch.{block}'] = name or title(block)
    if tool is not None:
        tool.append(NS + block)


def shaped(name, result, count, pattern, key, category='building'):
    write(D / f'recipe/abyss/{name}.json', {'type': 'minecraft:crafting_shaped', 'category': category, 'pattern': pattern, 'key': key, 'result': {'id': result, 'count': count}})


def cut(of, result, count=1):
    write(D / f'recipe/abyss/{result}_from_{of}_cutting.json', {'type': 'minecraft:stonecutting', 'ingredient': NS + of, 'result': {'id': NS + result, 'count': count}})


def smelt(of, result):
    write(D / f'recipe/abyss/{result}.json', {'type': 'minecraft:smelting', 'category': 'blocks', 'cookingtime': 200, 'experience': 0.1, 'ingredient': NS + of, 'result': {'id': NS + result}})


def tag(where, *ids):
    tags.setdefault(where, []).extend(ids)


# ---- Shapes ----

FACES = ('down', 'up', 'north', 'south', 'west', 'east')


def box(texture, glow=False, faces=FACES, frm=(0, 0, 0), to=(16, 16, 16)):
    e = {'from': list(frm), 'to': list(to), 'faces': {f: {'texture': texture if isinstance(texture, str) else texture[f], 'uv': [0, 0, 16, 16], 'cullface': f} for f in faces}}
    if glow:
        e['light_emission'] = 15
    return e


def cube(block, texture=None, glow=None, tool=None, drop=True, name=None):
    texture = texture or block
    if glow:
        m = model(block, {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + texture, 'all': TEX + texture, 'glow': TEX + glow},
                          'elements': [box('#all'), box('#glow', True)]})
    else:
        m = model(block, {'parent': MC + 'cube_all', 'textures': {'all': TEX + texture}})
    state(block, {'variants': {'': {'model': m}}})
    item(block, m)
    named(block, tool, name)
    if drop:
        drops(block)
    return m


QUARTERS = (0, 90, 180, 270)


def raw_ground(block, *others, turns=(0, 180), of=None):
    """Raw ground turned and mirrored at random, as Minecraft lays its stone, so that an island of it shows no pattern. others: plainer textures for the most of it.
    Rock with strata only turns half round: a quarter turn breaks its lines up. of: the block whose texture it borrows."""
    ways = []
    for texture in (block, *others):
        t, often = {'all': TEX + (of or texture)}, {'weight': 3} if texture != block else {}
        for m in (model(texture, {'parent': MC + 'cube_all', 'textures': t}), model(texture + '_mirrored', {'parent': MC + 'cube_mirrored_all', 'textures': t})):
            ways += [{'model': m, **({'y': y} if y else {}), **often} for y in turns]
    state(block, {'variants': {'': ways}})


AXES = {'axis=y': {}, 'axis=z': {'x': 90}, 'axis=x': {'x': 90, 'y': 90}}


def column(block, side, end, glow=None, tool=None, drop=True):
    if glow:
        sides = ('north', 'south', 'west', 'east')
        m = model(block, {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + side, 'side': TEX + side, 'end': TEX + end, 'glow': TEX + glow},
                          'elements': [box({f: '#side' if f in sides else '#end' for f in FACES}), box('#glow', True, sides)]})
    else:
        m = model(block, {'parent': MC + 'cube_column', 'textures': {'side': TEX + side, 'end': TEX + end}})
    state(block, {'variants': {k: {'model': m, **v} for k, v in AXES.items()}})
    item(block, m)
    named(block, tool)
    if drop:
        drops(block)


def stairs(block, texture, tool, of):
    t = {k: TEX + texture for k in ('bottom', 'top', 'side')}
    m = {s: model(block + x, {'parent': MC + p, 'textures': t}) for s, x, p in (('straight', '', 'stairs'), ('inner', '_inner', 'inner_stairs'), ('outer', '_outer', 'outer_stairs'))}
    v = {}
    for facing, y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
        for half in ('bottom', 'top'):
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                turn = y
                if half == 'bottom' and shape.endswith('left'):
                    turn += 270
                if half == 'top' and shape.endswith('right'):
                    turn += 90
                e = {'model': m[shape.split('_')[0]]}
                if half == 'top':
                    e['x'] = 180
                if turn % 360:
                    e['y'] = turn % 360
                if len(e) > 1:
                    e['uvlock'] = True
                v[f'facing={facing},half={half},shape={shape}'] = e
    state(block, {'variants': v})
    item(block, m['straight'])
    named(block, tool)
    drops(block)
    shaped(block, NS + block, 4, ['#  ', '## ', '###'], {'#': NS + of})
    tag('block/stairs', NS + block)
    tag('item/stairs', NS + block)


def slab(block, texture, tool, of, full):
    t = {k: TEX + texture for k in ('bottom', 'top', 'side')}
    low, high = model(block, {'parent': MC + 'slab', 'textures': t}), model(block + '_top', {'parent': MC + 'slab_top', 'textures': t})
    state(block, {'variants': {'type=bottom': {'model': low}, 'type=top': {'model': high}, 'type=double': {'model': MOD + full}}})
    item(block, low)
    named(block, tool)
    drops(block, {'type': 'minecraft:item', 'name': NS + block, 'modifier': [{'type': 'minecraft:set_count', 'count': 2, 'condition': {
        'type': 'minecraft:match_block', 'blocks': NS + block, 'state': {'type': 'double'}}}, {'type': 'minecraft:explosion_decay'}]}, False)
    shaped(block, NS + block, 6, ['###'], {'#': NS + of})
    tag('block/slabs', NS + block)
    tag('item/slabs', NS + block)


SIDES = (('north', 0), ('east', 90), ('south', 180), ('west', 270))


def turned(ref, y):
    return {'model': ref, 'uvlock': True, **({'y': y} if y else {})}


def wall(block, texture, tool, of):
    t = {'wall': TEX + texture}
    post, side, tall = (model(f'{block}_{x}', {'parent': MC + 'template_wall_' + x, 'textures': t}) for x in ('post', 'side', 'side_tall'))
    parts = [{'when': {'up': 'true'}, 'apply': {'model': post}}]
    for f, y in SIDES:
        parts.append({'when': {f: 'low'}, 'apply': turned(side, y)})
        parts.append({'when': {f: 'tall'}, 'apply': turned(tall, y)})
    state(block, {'multipart': parts})
    item(block, model(block + '_inventory', {'parent': MC + 'wall_inventory', 'textures': t}))
    named(block, tool)
    drops(block)
    shaped(block, NS + block, 6, ['###', '###'], {'#': NS + of})
    tag('block/walls', NS + block)
    tag('item/walls', NS + block)


def fence(block, texture, planks):
    t = {'texture': TEX + texture}
    post, side = (model(f'{block}_{x}', {'parent': MC + 'fence_' + x, 'textures': t}) for x in ('post', 'side'))
    state(block, {'multipart': [{'apply': {'model': post}}] + [{'when': {f: 'true'}, 'apply': turned(side, y)} for f, y in SIDES]})
    item(block, model(block + '_inventory', {'parent': MC + 'fence_inventory', 'textures': t}))
    named(block, axe)
    drops(block)
    shaped(block, NS + block, 3, ['#/#', '#/#'], {'#': NS + planks, '/': 'minecraft:stick'})
    tag('block/wooden_fences', NS + block)
    tag('item/wooden_fences', NS + block)


def gate(block, texture, planks):
    t = {'texture': TEX + texture}
    m = {(w, o): model(block + w + o, {'parent': MC + 'template_fence_gate' + w + o, 'textures': t}) for w in ('', '_wall') for o in ('', '_open')}
    v = {}
    for f, y in (('south', 0), ('west', 90), ('north', 180), ('east', 270)):
        for w in ('', '_wall'):
            for o in ('', '_open'):
                v[f'facing={f},in_wall={"true" if w else "false"},open={"true" if o else "false"}'] = turned(m[w, o], y)
    state(block, {'variants': v})
    item(block, m['', ''])
    named(block, axe)
    drops(block)
    shaped(block, NS + block, 1, ['/#/', '/#/'], {'#': NS + planks, '/': 'minecraft:stick'}, 'redstone')
    tag('block/fence_gates', NS + block)
    tag('item/fence_gates', NS + block)


def family(prefix, of, tool, walls=True, sources=()):
    stairs(prefix + '_stairs', of, tool, of)
    slab(prefix + '_slab', of, tool, of, of)
    if walls:
        wall(prefix + '_wall', of, tool, of)
    if tool is pickaxe:
        for s in (of, *sources):
            cut(s, prefix + '_stairs')
            cut(s, prefix + '_slab', 2)
            if walls:
                cut(s, prefix + '_wall')


def wood(name, glow=None, log=None):
    tag('block/logs', NS + (log or name + '_log'))
    tag('item/logs', NS + (log or name + '_log'))
    cube(name + '_planks', tool=axe)
    p = name + '_planks'
    write(D / f'recipe/abyss/{p}.json', {'type': 'minecraft:crafting_shapeless', 'category': 'building', 'ingredients': [f'#{NS}{name}_logs'], 'result': {'id': NS + p, 'count': 4}})
    tag('block/planks', NS + p)
    tag('item/planks', NS + p)
    family(name, p, axe, False)
    fence(name + '_fence', p, p)
    gate(name + '_fence_gate', p, p)


def cross(size=1.0, tall=1.0, glow=False, texture='#cross'):
    """Two crossed sheets, size blocks wide and tall blocks high, standing on the ground."""
    a, b, h = 8 - 7.2 * size, 8 + 7.2 * size, 16 * tall
    rot = {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45, 'rescale': size <= 1}
    out = []
    for frm, to, fs in (([a, 0, 8], [b, h, 8], ('north', 'south')), ([8, 0, a], [8, h, b], ('west', 'east'))):
        e = {'from': frm, 'to': to, 'rotation': rot, 'shade_direction_override': 'up', 'faces': {f: {'uv': [0, 0, 16, 16], 'texture': texture} for f in fs}}
        if glow:
            e['light_emission'] = 15
        out.append(e)
    return out


def plant(block, glow=None, extra=None, name=None):
    els = cross()
    t = {'particle': TEX + block, 'cross': TEX + block}
    if glow:
        els += cross(glow=True, texture='#glow')
        t['glow'] = TEX + glow
    m = model(block, {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': t, 'elements': els})
    state(block, extra(m) if extra else {'variants': {'': {'model': m}}})
    flat(block, TEX + block)
    named(block, name=name)


# ---- Keter ----

ash = {}
for look, top in (('none', 'pale_ash'), ('fresh', 'trodden_ash'), ('bare', 'bare_ash'), ('faint', 'trodden_ash_faint'), ('old', 'trodden_ash_faint')):
    if look == 'old':
        for n in range(1, 9):
            ash[f'layers={n},print=old'] = ash[f'layers={n},print=faint']
        continue
    for n in range(1, 9):
        h = n * 2
        e = {'from': [0, 0, 0], 'to': [16, h, 16], 'faces': {'down': {'uv': [0, 0, 16, 16], 'texture': '#ash', 'cullface': 'down'}, 'up': {'uv': [0, 0, 16, 16], 'texture': '#top', **({'cullface': 'up'} if n == 8 else {})},
             **{f: {'uv': [0, 16 - h, 16, 16], 'texture': '#ash', 'cullface': f} for f in ('north', 'south', 'west', 'east')}}}
        m = model(f'pale_ash_{look}_{n}', {'parent': MC + 'block', 'textures': {'particle': TEX + 'pale_ash', 'ash': TEX + 'pale_ash', 'top': TEX + top}, 'elements': [e]})
        # Untrodden ash turns at random, so a drift shows no grid.
        ash[f'layers={n},print={look}'] = [{'model': m, **({'y': y} if y else {})} for y in (0, 90, 180, 270)] if look == 'none' else {'model': m}
# But for the way whoever left them was going.
ash = {k: v for look, m in ash.items() for k, v in ([(look, m)] if 'none' in look else [(f'facing={way},{look}', {**m, **({'y': y} if y else {})}) for y, way in ((0, 'north'), (90, 'east'), (180, 'south'), (270, 'west'))])}
state('pale_ash', {'variants': ash})
item('pale_ash', MOD + 'pale_ash_none_8')
named('pale_ash', shovel)
write(D / 'loot_table/blocks/pale_ash.json', {'type': 'minecraft:block', 'random_sequence': NS + 'blocks/pale_ash', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [
    {'type': 'minecraft:item', 'name': NS + 'pale_ash', 'condition': {'type': 'minecraft:all_of', 'terms': [SILK, {'type': 'minecraft:match_block', 'blocks': NS + 'pale_ash', 'state': {'layers': '8'}}]}},
    {'type': 'minecraft:item', 'name': NS + 'ash', 'modifier': {'type': 'minecraft:set_count', 'count': 4}, 'condition': {'type': 'minecraft:match_block', 'blocks': NS + 'pale_ash', 'state': {'layers': '8'}}},
    {'type': 'minecraft:item', 'name': NS + 'ash'}]}]}]})
shaped('pale_ash', NS + 'pale_ash', 1, ['##', '##'], {'#': NS + 'ash'})
cube('packed_ash', tool=pickaxe)
shaped('packed_ash', NS + 'packed_ash', 4, ['##', '##'], {'#': NS + 'pale_ash'})
cube('packed_ash_bricks', tool=pickaxe)
shaped('packed_ash_bricks', NS + 'packed_ash_bricks', 4, ['##', '##'], {'#': NS + 'packed_ash'})
cut('packed_ash', 'packed_ash_bricks')
family('packed_ash_brick', 'packed_ash_bricks', pickaxe, sources=('packed_ash',))
smelt('pale_ash', 'ashglass')
smelt('star_dust', 'star_glass')
for g in ('ashglass', 'star_glass'):
    cube(g)
    drops(g, {'type': 'minecraft:item', 'name': NS + g, 'condition': SILK}, False)

for s in ('crownstone', 'sagestone', 'nightstone'):
    cube(s, tool=pickaxe)
    for made, frm in ((f'polished_{s}', s), (f'{s}_bricks', f'polished_{s}')):
        cube(made, tool=pickaxe)
        shaped(made, NS + made, 4, ['##', '##'], {'#': NS + frm})
        cut(s, made)
    cut(f'polished_{s}', f'{s}_bricks')
    family(s, s, pickaxe)
    family(f'{s}_brick', f'{s}_bricks', pickaxe, sources=(s,))

column('crownwood_log', 'crownwood_log', 'crownwood_log_top', tool=axe)
write(D / 'tags/item/crownwood_logs.json', {'values': [NS + 'crownwood_log']})
wood('crownwood')
m = model('crownwood_thorn', {'parent': MC + 'cross', 'render_type': 'minecraft:cutout', 'textures': {'cross': TEX + 'crownwood_thorn'}})
TURNS = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'west': {'x': 90, 'y': 270}, 'east': {'x': 90, 'y': 90}}
state('crownwood_thorn', {'variants': {f'facing={f}': {'model': m, **t} for f, t in TURNS.items()}})
flat('crownwood_thorn', TEX + 'crownwood_thorn')
named('crownwood_thorn', axe)
drops('crownwood_thorn')
cube('halo_stone', tool=pickaxe)
cube('inscribed_halo_stone', glow='inscribed_halo_stone_glow', tool=pickaxe)
cut('halo_stone', 'inscribed_halo_stone')
family('halo_stone', 'halo_stone', pickaxe, False)
great = model('pinion_great', {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'pinion', 'cross': TEX + 'pinion'}, 'elements': cross(1.9, 2.0)})
plant('pinion', extra=lambda m: {'variants': {f'great={g}': [{'model': r, **({'y': y} if y else {})} for y in (0, 90, 180, 270)] for g, r in (('false', m), ('true', great))}})
drops('pinion', {'type': 'minecraft:item', 'name': 'minecraft:feather', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 2}}})
plant('ghost_grass')
m = model('ash_lichen', {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'ash_lichen', 'l': TEX + 'ash_lichen'}, 'elements': [
    {'from': [0, 0, 0.1], 'to': [16, 16, 0.1], 'faces': {'north': {'uv': [16, 0, 0, 16], 'texture': '#l'}, 'south': {'uv': [0, 0, 16, 16], 'texture': '#l'}}}]})
state('ash_lichen', {'multipart': [{'when': {f: 'true'}, 'apply': {'model': m, 'uvlock': True, **t}} for f, t in
                                   (('north', {}), ('east', {'y': 90}), ('south', {'y': 180}), ('west', {'y': 270}), ('up', {'x': 270}), ('down', {'x': 90}))]})
flat('ash_lichen', TEX + 'ash_lichen')
named('ash_lichen')
drops('ash_lichen')


def part(frm, to):
    return {'from': frm, 'to': to, 'faces': {f: {'texture': '#all'} for f in FACES}}


t = {'particle': TEX + 'packed_ash', 'all': TEX + 'ash_cast'}
# Caught mid-step: legs well apart, head clear of the shoulders, one arm reaching ahead and the other left behind.
low = model('ash_cast_lower', {'parent': MC + 'block', 'textures': t, 'elements': [part([4, 0, 0], [7.4, 2, 5]), part([4, 2, 1], [7.4, 13, 4.6]), part([8.6, 0, 11], [12, 2.5, 15.4]), part([8.6, 2.5, 10.6], [12, 13, 14]), part([4, 11.5, 4], [12, 16, 11])]})
top = model('ash_cast_upper', {'parent': MC + 'block', 'textures': t, 'elements': [part([3.8, 0, 4], [12.2, 7.6, 9]), part([6.6, 7.6, 4.6], [9.4, 9, 7.4]), part([4.8, 9, 1.8], [11.2, 15.2, 8]),
                                                                                   part([12.2, 3.8, -4], [14.8, 7, 7.6]), part([1.2, -4.4, 7], [3.8, 6.8, 10.4])]})
state('ash_cast', {'variants': {f'facing={f},half={h}': {'model': m, **({'y': y} if y else {})} for f, y in SIDES for h, m in (('lower', low), ('upper', top))}})
item('ash_cast', model('ash_cast_item', {'parent': MC + 'block', 'textures': t, 'elements': [part([6, 0, 6], [10, 6, 10]), part([6, 6, 6.5], [10, 12, 9.5]), part([6.2, 12, 6], [9.8, 15.6, 9.6])]}))
named('ash_cast')
write(D / 'loot_table/blocks/ash_cast.json', {'type': 'minecraft:block', 'random_sequence': NS + 'blocks/ash_cast', 'pools': [
    {'rolls': 1, 'condition': {'type': 'minecraft:match_block', 'blocks': NS + 'ash_cast', 'state': {'half': 'lower'}}, 'entries': [{'type': 'minecraft:item', 'name': NS + 'ash', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 3, 'max': 6}}}]},
    {'rolls': 1, 'condition': {'type': 'minecraft:match_block', 'blocks': NS + 'ash_cast', 'state': {'half': 'lower'}}, 'entries': [
        {'type': 'minecraft:empty', 'weight': 10}, {'type': 'minecraft:item', 'name': 'minecraft:bone', 'weight': 5}, {'type': 'minecraft:item', 'name': 'minecraft:compass', 'weight': 1}, {'type': 'minecraft:item', 'name': NS + 'empedocles_sandal', 'weight': 3},
        {'type': 'minecraft:item', 'name': 'minecraft:iron_pickaxe', 'weight': 1, 'modifier': {'type': 'minecraft:set_damage', 'damage': {'type': 'minecraft:uniform', 'min': 0.05, 'max': 0.3}}}]}]})

# ---- Chokmah ----

cube('starry_sagestone', glow='starry_sagestone_glow', tool=pickaxe)
write(D / 'loot_table/blocks/starry_sagestone.json', {'type': 'minecraft:block', 'random_sequence': NS + 'blocks/starry_sagestone', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': NS + 'starry_sagestone', 'condition': SILK}, {'type': 'minecraft:item', 'name': NS + 'sagestone'}]}]},
    {'rolls': 1, 'condition': {'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:inverted', 'term': SILK}, {'type': 'minecraft:random_chance', 'chance': 0.4}]}, 'entries': [{'type': 'minecraft:item', 'name': NS + 'star_speck'}]}]})
shaped('starry_sagestone', NS + 'starry_sagestone', 4, [' # ', '#*#', ' # '], {'#': NS + 'sagestone', '*': NS + 'star_speck'})
cube('scorched_sagestone', tool=pickaxe)
cube('star_dust', tool=shovel)
seeds = {}
for burnt, ground, top in (('false', 'star_dust', 'ember_seed'), ('true', 'scorched_sagestone', 'ember_seed_scorched')):
    t = {'particle': TEX + ground, 'all': TEX + ground, 'top': TEX + top, 'glow': TEX + 'ember_seed_glow'}
    lying = box({f: '#top' if f == 'up' else '#all' for f in FACES})
    armed = model(top, {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': t, 'elements': [lying, box('#glow', True, ('up',))]})
    swell = model(top + '_swelling', {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': t,
                                      'elements': [lying, {'from': [5, 13, 5], 'to': [11, 19, 11], 'light_emission': 15, 'faces': {f: {'uv': [7.2, 7.2, 8.8, 8.8], 'texture': '#top'} for f in FACES}}]})
    for stage, m in enumerate((armed, swell, MOD + ground)):
        seeds[f'scorched={burnt},stage={stage}'] = {'model': m}
    if burnt == 'false':
        live = armed
state('ember_seed', {'variants': seeds})
item('ember_seed', live)
named('ember_seed', shovel)
drops('ember_seed', {'type': 'minecraft:item', 'name': 'minecraft:blaze_powder', 'condition': {'type': 'minecraft:all_of', 'terms': [
    {'type': 'minecraft:match_block', 'blocks': NS + 'ember_seed', 'state': {'stage': '2'}}, {'type': 'minecraft:random_chance', 'chance': 0.2}]}}, False)
column('starwood_log', 'starwood_log', 'starwood_log_top', 'starwood_log_glow', axe)
column('stripped_starwood_log', 'stripped_starwood_log', 'stripped_starwood_log_top', tool=axe)
tag('block/logs', NS + 'stripped_starwood_log')
write(D / 'tags/item/starwood_logs.json', {'values': [NS + 'starwood_log', NS + 'stripped_starwood_log']})
wood('starwood')
cube('wheelwork', tool=pickaxe)
family('wheelwork', 'wheelwork', pickaxe, False)
eye = {f: '#front' if f == 'north' else '#side' for f in FACES}
shut = model('wheel_eye_shut', {'parent': MC + 'block', 'textures': {'particle': TEX + 'wheelwork', 'side': TEX + 'wheelwork', 'front': TEX + 'wheel_eye_shut'}, 'elements': [box(eye)]})
wide = model('wheel_eye_open', {'parent': MC + 'block', 'textures': {'particle': TEX + 'wheelwork', 'side': TEX + 'wheelwork', 'front': TEX + 'wheel_eye_open'}, 'elements': [box(eye)]})
LOOK = {'north': {}, 'east': {'y': 90}, 'south': {'y': 180}, 'west': {'y': 270}, 'up': {'x': 270}, 'down': {'x': 90}}
state('wheel_eye', {'variants': {f'facing={f},open={o}': {'model': m, **t} for f, t in LOOK.items() for o, m in (('true', wide), ('false', shut))}})
item('wheel_eye', model('wheel_eye_item', {'parent': MOD + 'wheel_eye_open', 'textures': {'front': TEX + 'wheel_eye_item'}}))
named('wheel_eye', pickaxe)
drops('wheel_eye')
m = model('sage_shelf', {'parent': MC + 'cube_column', 'textures': {'side': TEX + 'sage_shelf', 'end': TEX + 'polished_sagestone'}})
state('sage_shelf', {'variants': {'': {'model': m}}})
item('sage_shelf', m)
named('sage_shelf', pickaxe)
drops('sage_shelf', {'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': NS + 'sage_shelf', 'condition': SILK},
                                                                 {'type': 'minecraft:item', 'name': 'minecraft:book', 'modifier': [{'type': 'minecraft:set_count', 'count': 3}, {'type': 'minecraft:explosion_decay'}]}]}, False)
column('armillary_ring', 'armillary_ring', 'armillary_ring', tool=pickaxe)
plant('stargrass', 'stargrass_glow')
plant('comet_thistle')
drops('comet_thistle')
plant('cinder_bloom', 'cinder_bloom_glow')
drops('cinder_bloom')
write(D / 'recipe/abyss/orange_dye_from_cinder_bloom.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [NS + 'cinder_bloom'], 'result': {'id': 'minecraft:orange_dye', 'count': 1}})

# ---- The veil, and camps ----

column('veilbark', 'veilbark', 'crownwood_log_top', drop=False)
bark = [({'parent': MC + 'cube_column', 'textures': {'side': TEX + 'veilbark', 'end': TEX + 'crownwood_log_top'}}, 'veilbark', 9)] + [
    ({'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'veilbark', 'side': TEX + n, 'end': TEX + 'crownwood_log_top', 'glow': TEX + n + '_glow'},
      'elements': [box({f: '#side' if f in ('north', 'south', 'west', 'east') else '#end' for f in FACES}), box('#glow', True, ('north', 'south', 'west', 'east'))]}, n, often)
    for n, often in (('veilbark_vein', 1), ('veilbark_thread', 1), ('veilbark_glint', 1))]
state('veilbark', {'variants': {k: [{'model': model(n, m), **v, 'weight': often} for m, n, often in bark] for k, v in AXES.items()}})


# What the Tree is on each floor (tools/draw_tree.py)
SIDES4 = ('north', 'south', 'west', 'east')


def skin(block, end, kinds, own=True, turns=False):
    """A log whose bark has more than one face, each as often as its weight. kinds: (texture, weight), and True after it if it glows from its own picture."""
    out = []
    for i, (t, often, *lit) in enumerate(kinds):
        name = block if i == 0 else t
        out.append((column_model(name, t, end, lit), often))
    # Turned a quarter at a time where its cut end is up, so that a plain of them shows no pattern.
    state(block, {'variants': {k: [{'model': m, **v, **({'y': y} if y else {}), 'weight': often} for m, often in out for y in ((0, 90, 180, 270) if turns and k == 'axis=y' else (v.get('y', 0),))] for k, v in AXES.items()}})
    if own:
        item(block, out[0][0])
        named(block, axe)
        drops(block)
        tag('block/logs', NS + block)
        tag('item/logs', NS + block)


def column_model(name, side, end, lit):
    if not lit:
        return model(name, {'parent': MC + 'cube_column', 'textures': {'side': TEX + side, 'end': TEX + end}})
    return model(name, {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + side, 'side': TEX + side, 'end': TEX + end, 'glow': TEX + side + '_glow'},
                        'elements': [box({f: '#side' if f in SIDES4 else '#end' for f in FACES}), box('#glow', True, SIDES4)]})


skin('crownwood_log', 'crownwood_log_top', (('crownwood_log', 11), ('crownwood_log_gilt', 1)), False, True)
skin('carved_heartwood', 'stripped_heartwood_log_top', (('carved_heartwood', 1),))
skin('overgrown_laurelwood', 'laurelwood_log_top', (('overgrown_laurelwood', 6), ('overgrown_laurelwood_red', 1), ('overgrown_laurelwood_white', 1)))
skin('hallwood_bark', 'hallwood_bark_top', (('hallwood_bark', 7), ('hallwood_bark_written', 1)))
skin('tidewood', 'tidewood_top', (('tidewood', 1),))
skin('lined_tidewood', 'tidewood_top', (('tidewood_lined', 1),))
skin('barnacled_tidewood', 'tidewood_top', (('tidewood_barnacled', 1),))
skin('pitch_root', 'pitch_root_top', (('pitch_root', 5), ('pitch_root_seeping', 1)), False)
item('pitch_root', NS + 'block/abyss/pitch_root')
named('pitch_root')
for log, planks in (('carved_heartwood', 'heartwood'), ('overgrown_laurelwood', 'laurelwood'), ('tidewood', None), ('lined_tidewood', None), ('barnacled_tidewood', None), ('hallwood_bark', 'hallwood')):
    # Each saws to the planks of the floor it grew on; Yesod has none of its own, and its wood is as good as birch.
    write(D / f'recipe/abyss/{log}_to_planks.json', {'type': 'minecraft:crafting_shapeless', 'category': 'building', 'ingredients': [NS + log], 'result': {'id': 'minecraft:birch_planks' if planks is None else NS + planks + '_planks', 'count': 4}})
for twig, glow in (('splintered_crownwood', False), ('star_twig', True), ('ember_twig', True), ('coral_twig', False)):
    t = {'particle': TEX + twig, 'cross': TEX + twig} | ({'glow': TEX + twig + '_glow'} if glow else {})
    m = model(twig, {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': t, 'elements': cross() + (cross(glow=True, texture='#glow') if glow else [])})
    state(twig, {'variants': {f'facing={f}': {'model': m, **v} for f, v in TURNS.items()}})
    flat(twig, TEX + twig)
    named(twig)
drops('star_twig'); drops('coral_twig')
write(D / 'loot_table/blocks/splintered_crownwood.json', {'type': 'minecraft:block', 'random_sequence': NS + 'blocks/splintered_crownwood'})
drops('ember_twig', {'type': 'minecraft:item', 'name': 'minecraft:charcoal'})
for hangs, end in (('grave_cloth', '_tail'), ('root_hair', '_tail'), ('well_rope', '_end')):
    m = {t: model(hangs + ('_tail' if t else ''), {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + hangs, 'cross': TEX + hangs + (end if t else '')}, 'elements': cross()}) for t in (False, True)}
    state(hangs, {'variants': {f'tail={"true" if t else "false"}': {'model': m[t]} for t in (False, True)}})
    flat(hangs, TEX + hangs + end)
    named(hangs)
    drops(hangs)
write(D / 'recipe/abyss/lead_from_weeping_strands.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [NS + 'weeping_strands'] * 4, 'result': {'id': 'minecraft:lead', 'count': 1}})
write(D / 'recipe/abyss/string_from_grave_cloth.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [NS + 'grave_cloth'], 'result': {'id': 'minecraft:string', 'count': 2}})
plant('mistletoe')
drops('mistletoe')
for leaf, flower in (('mercy_leaves', 'mercy_leaves_blossom'), ('laurel_leaves', 'laurel_leaves_bloom')):
    ms = [model(n, {'parent': MC + 'cube_all', 'render_type': 'minecraft:cutout', 'textures': {'all': TEX + n}}) for n in (leaf, flower)]
    state(leaf, {'variants': {'': [{'model': ms[0], 'weight': 4}, {'model': ms[1], 'weight': 1}]}})
    item(leaf, ms[0])
    named(leaf)
    drops(leaf)
for full in (False, True):
    side = 'bough_nest' + ('_full' if full else '')
    def comb(frm, to, uv):
        return {'from': frm, 'to': to, 'faces': {f: {'texture': '#end' if f in ('up', 'down') else '#side', 'uv': [frm[0], frm[2], to[0], to[2]] if f in ('up', 'down') else uv} for f in FACES}}
    model(side, {'parent': MC + 'block', 'textures': {'particle': TEX + 'bough_nest', 'side': TEX + side, 'end': TEX + 'bough_nest_end'},
                 'elements': [comb([5, 14, 5], [11, 16, 11], [5, 0, 11, 2]), comb([2, 5, 2], [14, 14, 14], [2, 2, 14, 11]), comb([4, 2, 4], [12, 5, 12], [4, 11, 12, 14])]})
state('bough_nest', {'variants': {f'full={f}': {'model': f'{NS}block/abyss/bough_nest' + ('_full' if f == 'true' else '')} for f in ('false', 'true')}})
item('bough_nest', NS + 'block/abyss/bough_nest')
named('bough_nest')
drops('bough_nest', {'type': 'minecraft:item', 'name': 'minecraft:honeycomb', 'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}}]})
gem = lambda frm, to: {'from': frm, 'to': to, 'faces': {f: {'texture': '#skin', 'uv': [0, 0, 8, 8]} for f in FACES}}
hung = cross(texture='#stem')
for e in hung: e['from'][1], e['to'][1] = 8, 16; [face.update(uv=[0, 0, 16, 8]) for face in e['faces'].values()]
m = model('bough_fruit', {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'bough_fruit', 'skin': TEX + 'bough_fruit', 'stem': TEX + 'bough_fruit_stem'},
                          'elements': hung + [gem([5, 2, 5], [11, 9, 11]), gem([6, 1, 6], [10, 2, 10])]})
state('bough_fruit', {'variants': {'': {'model': m}}})
flat('bough_fruit', TEX + 'bough_fruit_item')
named('bough_fruit')
drops('bough_fruit')


def bracket(frm, to):
    e = {'from': frm, 'to': to, 'faces': {f: {'texture': '#gills' if f == 'down' else '#cap', 'uv': [frm[0], frm[2], to[0], to[2]] if f in ('up', 'down') else [0, 0, to[0] - frm[0], 2 * (to[1] - frm[1])]} for f in FACES}}
    under = {'from': [frm[0] + 1, frm[1] - 1, frm[2] + 1], 'to': [to[0] - 1, frm[1], to[2]], 'light_emission': 15, 'faces': {f: {'texture': '#gills', 'uv': [frm[0], 0, to[0] - 2, 1 if f != 'down' else 8]} for f in FACES if f != 'up'}}
    return [e, under]


m = model('lamp_fungus', {'parent': MC + 'block', 'ambientocclusion': False, 'textures': {'particle': TEX + 'lamp_fungus', 'cap': TEX + 'lamp_fungus', 'gills': TEX + 'lamp_fungus_gills'},
                          'elements': bracket([1, 10, 7], [10, 12, 16]) + bracket([7, 5, 9], [15, 7, 16])})
state('lamp_fungus', {'variants': {f'facing={f}': {'model': m, **({'y': y} if y else {})} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
flat('lamp_fungus', TEX + 'lamp_fungus_item')
named('lamp_fungus')
drops('lamp_fungus')
m = model('vigil_lamp', {'parent': MC + 'block', 'textures': {'particle': TEX + 'halo_stone', 'stone': TEX + 'halo_stone', 'flame': TEX + 'vigil_lamp'}, 'elements': [
    {'from': [4, 0, 4], 'to': [12, 2, 12], 'faces': {f: {'texture': '#stone'} for f in FACES}},
    {'from': [5.5, 2, 5.5], 'to': [10.5, 9, 10.5], 'light_emission': 15, 'faces': {f: {'uv': [4, 4, 12, 12], 'texture': '#flame'} for f in FACES}},
    *[{'from': [x, 2, z], 'to': [x + 1, 9, z + 1], 'faces': {f: {'texture': '#stone'} for f in FACES}} for x in (4.25, 10.75) for z in (4.25, 10.75)],
    {'from': [4, 9, 4], 'to': [12, 10.5, 12], 'faces': {f: {'texture': '#stone'} for f in FACES}},
    {'from': [6, 10.5, 6], 'to': [10, 12, 10], 'faces': {f: {'texture': '#stone'} for f in FACES}}]})
state('vigil_lamp', {'variants': {'': {'model': m}}})
item('vigil_lamp', m)
named('vigil_lamp')

# ---- Items, tags, loot, names ----

for i in ('ash', 'star_speck'):
    flat(i, NS + 'item/abyss/' + i)
    names[f'item.darktorch.{i}'] = title(i)

# ---- Binah ----

cube('cracked_nightstone_bricks', tool=pickaxe)
smelt('nightstone_bricks', 'cracked_nightstone_bricks')
column('nightstone_pillar', 'nightstone_pillar', 'nightstone_pillar_top', tool=pickaxe)
cut('nightstone', 'nightstone_pillar')
cube('black_sand', tool=shovel)
tag('block/sand', NS + 'black_sand')
smelt('black_sand', 'dark_glass')
cube('dark_glass')
drops('dark_glass', {'type': 'minecraft:item', 'name': NS + 'dark_glass', 'condition': SILK}, False)
cube('gravesoil', tool=shovel)
cube('seabed', drop=False)
(A / 'items/seabed.json').unlink()
state('heavy_water', {'variants': {'': {'model': model('heavy_water', {'textures': {'particle': NS + 'block/heavy_water_still'}})}}})
names['block.darktorch.heavy_water'] = 'Heavy Water'
cube('buried_bones', drop=False, tool=shovel)
GEAR = [{'type': 'minecraft:item', 'name': 'minecraft:' + g, 'weight': w, 'modifier': {'type': 'minecraft:set_damage', 'damage': {'type': 'minecraft:uniform', 'min': 0.05, 'max': 0.45}}}
        for g, w in (('leather_helmet', 3), ('leather_chestplate', 3), ('leather_leggings', 3), ('leather_boots', 3), ('iron_helmet', 2), ('iron_chestplate', 1), ('iron_leggings', 1), ('iron_boots', 2), ('iron_sword', 3), ('iron_shovel', 2), ('bow', 2))]
CHANCE = lambda c: {'type': 'minecraft:random_chance', 'chance': c}
write(D / 'loot_table/blocks/buried_bones.json', {'type': 'minecraft:block', 'random_sequence': NS + 'blocks/buried_bones', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:bone', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 4}}}]},
    {'rolls': 1, 'condition': CHANCE(0.5), 'entries': [{'type': 'minecraft:item', 'name': NS + 'obol', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 2}}}]},
    {'rolls': 1, 'condition': CHANCE(0.3), 'entries': GEAR},
    {'rolls': 1, 'condition': CHANCE(0.02), 'entries': [{'type': 'minecraft:item', 'name': NS + 'heart_scarab'}, {'type': 'minecraft:item', 'name': NS + 'mourners_veil'}]}]})
flat('obol', NS + 'item/abyss/obol')
names['item.darktorch.obol'] = 'Obol'


def slabs_of(boxes):
    """Boxes cut from the headstone's face, each showing the part of the texture it covers."""
    out = []
    for frm, to in boxes:
        uv = lambda a, b: [a, 16 - to[1] if to[1] <= 16 else 0, b, min(16, 16 - frm[1])]
        out.append({'from': frm, 'to': to, 'faces': {f: {'texture': '#all', 'uv': uv(frm[0], to[0]) if f in ('north', 'south') else uv(frm[2], to[2]) if f in ('east', 'west') else [frm[0], frm[2], to[0], to[2]]} for f in FACES}})
    return out


SHAPES = [slabs_of([([2, 0, 6], [14, 12, 10]), ([3, 12, 6], [13, 14, 10]), ([5, 14, 6], [11, 15, 10])]),
          slabs_of([([4, 0, 5], [12, 2, 11]), ([6.5, 2, 6.5], [9.5, 16, 9.5]), ([3, 9, 6.5], [13, 12, 9.5])]),
          slabs_of([([4, 0, 4], [12, 3, 12]), ([5, 3, 5], [11, 13, 11]), ([6, 13, 6], [10, 15, 10]), ([7, 15, 7], [9, 16, 9])]),
          slabs_of([([2, -1, 6], [14, 11, 10]), ([3, 11, 6], [13, 13, 10]), ([5, 13, 6], [11, 14, 10])])]
for e in SHAPES[3]:
    e['rotation'] = {'origin': [8, 0, 8], 'axis': 'z', 'angle': 22.5 / 2.5}
stones = [model(f'headstone_{i}', {'parent': MC + 'block', 'textures': {'particle': TEX + 'headstone', 'all': TEX + 'headstone'}, 'elements': els}) for i, els in enumerate(SHAPES)]
state('headstone', {'variants': {f'facing={f},shape={i}': {'model': m, **({'y': y} if y else {})} for i, m in enumerate(stones) for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
item('headstone', stones[0])
named('headstone', pickaxe)
drops('headstone')
cube('marahstone', tool=pickaxe)
cube('marahstone_bricks', tool=pickaxe)
shaped('marahstone_bricks', NS + 'marahstone_bricks', 4, ['##', '##'], {'#': NS + 'marahstone'})
cut('marahstone', 'marahstone_bricks')
cube('dark_marahstone', tool=pickaxe)
cut('marahstone', 'dark_marahstone')
family('marahstone', 'marahstone', pickaxe)
cube('marah_lamp', glow='marah_lamp_glow')
IRON = TEX + 'mourning_iron_fence'
rail = lambda name, frm, to, faces: model(name, {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'particle': IRON, 'bars': IRON}, 'elements': [{'from': frm, 'to': to, 'faces': {f: {'uv': uv, 'texture': '#bars'} for f, uv in faces.items()}}]})
side = rail('mourning_iron_fence_side', [8, 0, 0], [8, 16, 8], {'west': [0, 0, 8, 16], 'east': [8, 0, 0, 16]})
far = rail('mourning_iron_fence_far', [8, 0, 8], [8, 16, 16], {'west': [8, 0, 16, 16], 'east': [16, 0, 8, 16]})
post = rail('mourning_iron_fence_post', [7, 0, 7], [9, 16, 9], {f: [5, 0, 7, 16] for f in ('north', 'south', 'east', 'west')})
state('mourning_iron_fence', {'multipart': [{'when': {f: 'false' for f in ('north', 'south', 'east', 'west')}, 'apply': {'model': post}},
      {'when': {'north': 'true'}, 'apply': {'model': side}}, {'when': {'east': 'true'}, 'apply': {'model': side, 'y': 90}}, {'when': {'south': 'true'}, 'apply': {'model': far}}, {'when': {'west': 'true'}, 'apply': {'model': far, 'y': 90}}]})
flat('mourning_iron_fence', IRON)
named('mourning_iron_fence', pickaxe)
drops('mourning_iron_fence')
column('ebonwood_log', 'ebonwood_log', 'ebonwood_log_top', tool=axe)
column('stripped_ebonwood_log', 'stripped_ebonwood_log', 'stripped_ebonwood_log_top', tool=axe)
tag('block/logs', NS + 'stripped_ebonwood_log')
skin('ebonwood_log', 'ebonwood_log_top', (('ebonwood_log', 5), ('ebonwood_log_moss', 1)), False)
write(D / 'tags/item/ebonwood_logs.json', {'values': [NS + 'ebonwood_log', NS + 'stripped_ebonwood_log']})
wood('ebonwood')
plant('weeping_strands')
drops('weeping_strands')
plant('asphodel', 'asphodel_glow')
drops('asphodel')
state('mourner', {'variants': {'': {'model': model('mourner', {'textures': {'particle': TEX + 'black_sand'}})}}})
item('mourner', stones[2])
names['block.darktorch.mourner'] = 'Mourner'
state('standing_scythe', {'variants': {'': {'model': model('standing_scythe', {'textures': {'particle': TEX + 'mourning_iron_fence'}})}}})
names['block.darktorch.standing_scythe'] = 'Scythe of the Grave Warden'

for mob, base in (('shrouded_zombie', 'zombie'), ('shrouded_drowned', 'drowned'), ('shrouded_skeleton', 'skeleton'), ('shroud', 'phantom')):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    spawn_egg(mob, f'minecraft:item/{base}_spawn_egg')
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': [
        {'rolls': 1, 'entries': [{'type': 'minecraft:loot_table', 'value': f'minecraft:entities/{base}'}]},
        {'rolls': 1, 'condition': {'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:killed_by_player'}, CHANCE(0.02)]}, 'entries': [{'type': 'minecraft:item', 'name': NS + 'mourners_veil'}]}]})

# ---- Da'at ----

cube('deep', drop=False, name='The Deep')
cube('hollow', drop=False)
state('hollow', {'variants': {'': {'model': model('hollow', {'parent': MC + 'block', 'textures': {'particle': TEX + 'hollow', 'all': TEX + 'hollow'}, 'elements': [box('#all', True)]})}}})
for b in ('deep', 'hollow'):
    (A / f'items/{b}.json').unlink()


def seems(block, of):
    """The blockstate of one of the game's own blocks, as it is."""
    known = Path('/opt/mcsrc/assets/minecraft/blockstates') / f'{of}.json'
    if known.exists():
        write(RES / f'assets/darktorch/blockstates/{block}.json', json.loads(known.read_text()))


# The false things wear the game's own textures. Da'at has no colour, so they needn't match anything else in it.
FALSE = {'stone': 'stone', 'earth': 'coarse_dirt', 'planks': 'spruce_planks', 'leaves': 'azalea_leaves', 'pale': 'calcite', 'dark': 'blackstone', 'bricks': 'stone_bricks'}
for of, tex in FALSE.items():
    state('doubt_' + of, {'variants': {'': {'model': model('doubt_' + of, {'parent': MC + 'cube_all', 'textures': {'all': MC + tex}, **({'render_type': 'minecraft:cutout'} if of == 'leaves' else {})})}}})
# The Trees, true and false: pale bark under dark leaves, and a stalk for the fruit.
EDEN = {'bark': model('eden_bark', {'parent': MC + 'cube_all', 'textures': {'all': TEX + 'veilbark'}}),
        'crown': model('eden_crown', {'parent': MC + 'cube_all', 'textures': {'all': TEX + 'laurel_leaves'}, 'render_type': 'minecraft:cutout'}),
        'stalk': model('eden_stalk', {'parent': MC + 'block', 'textures': {'particle': TEX + 'veilbark', 'all': TEX + 'veilbark'}, 'elements': [{'from': [7, 0, 7], 'to': [9, 16, 9], 'faces': {f: {'uv': [7, 0, 9, 16], 'texture': '#all'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}]})}
for of, m in (*EDEN.items(), ('glow', EDEN['crown'])):
    state('doubt_' + of, {'variants': {'': {'model': m}}})
state('doubt_log', {'variants': {'': {'model': MC + 'spruce_log'}}})
state('doubt_bush', {'variants': {'': {'model': MC + 'dead_bush'}}})
state('doubt_lantern', {'variants': {'': {'model': MC + 'lantern_hanging'}}})
state('doubt_chest', {'variants': {'': {'model': MC + 'chest'}}})
UNREAL = {'log': 'spruce_log', 'bush': 'dead_bush', 'lantern': 'lantern_hanging', 'chest': 'chest', 'carpet': 'gray_carpet', 'candle': 'candle_three_candles'}
for of in ('carpet', 'candle'):
    state('doubt_' + of, {'variants': {'': {'model': MC + UNREAL[of]}}})
SEEMS = {'doubt_brick_stairs': 'stone_brick_stairs', 'doubt_brick_slab': 'stone_brick_slab', 'doubt_fence': 'spruce_fence', 'doubt_door': 'spruce_door'}
for of, as_ in SEEMS.items():
    seems(of, as_)
for t in ('knowledge', 'life'):
    for part, m in (('wood', 'bark'), ('leaves', 'crown'), ('stalk', 'stalk')):
        state(f'{t}_{part}', {'variants': {'': {'model': EDEN[m]}}})
    names |= {f'block.darktorch.{t}_stalk': f'Tree of {t.title()}', f'block.darktorch.{t}_wood': f'Tree of {t.title()}', f'block.darktorch.{t}_leaves': f'Tree of {t.title()}', f'block.darktorch.{t}_fruit': f'Fruit of {t.title()}'}
    m = model(f'{t}_fruit', {'parent': MC + 'block', 'render_type': MC + 'cutout', 'textures': {'particle': TEX + f'fruit_of_{t}', 'all': TEX + f'fruit_of_{t}', 'stalk': TEX + 'veilbark'}, 'elements': [
        *({'from': a, 'to': b, 'faces': {f: {'uv': uv, 'texture': '#all'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}} for a, b, uv in (([4, 5, 4], [12, 12, 12], [3, 6, 13, 14]), ([5, 4, 5], [11, 13, 11], [4, 5, 12, 14]))),
        {'from': [7, 13, 7], 'to': [9, 16, 9], 'faces': {f: {'uv': [7, 0, 9, 3], 'texture': '#stalk'} for f in ('north', 'south', 'east', 'west')}}]})
    for b in (f'{t}_fruit', 'doubt_dark_fruit' if t == 'knowledge' else 'doubt_pale_fruit'):
        state(b, {'variants': {'': {'model': m}}})
names |= {'message.darktorch.fruit.eaten': 'You have eaten. There is no other for you.', 'message.darktorch.fruit.knowledge': 'Thou shalt surely die.', 'message.darktorch.fruit.life': 'Thou shalt live a peaceful life, free of sin.'}
names |= {f'block.darktorch.doubt_{of}': 'Doubt' for of in (*FALSE, *UNREAL, *EDEN, 'glow', 'dark_fruit', 'pale_fruit')} | {f'block.darktorch.{of}': 'Doubt' for of in SEEMS}
names |= {'entity.darktorch.ferryman': 'The Ferryman', 'message.darktorch.ferryman.fare': 'He holds out his hand. Two obols: one for each eye.'}

# ---- Chesed ----

for b in ('mercystone', 'polished_mercystone', 'mercystone_bricks', 'mossy_mercystone_bricks', 'palace_marble', 'polished_palace_marble', 'chiseled_palace_marble'):
    cube(b, tool=pickaxe)
# Most of the polished marble is plain: the vein is in one block of six.
state('polished_palace_marble', {'variants': {'': [{'model': model(n, {'parent': MC + 'cube_all', 'textures': {'all': TEX + n}}), 'weight': w} for n, w in (('polished_palace_marble', 1), ('polished_palace_marble_plain', 3), ('polished_palace_marble_worn', 2))]}})
shaped('polished_mercystone', NS + 'polished_mercystone', 4, ['##', '##'], {'#': NS + 'mercystone'})
shaped('mercystone_bricks', NS + 'mercystone_bricks', 4, ['##', '##'], {'#': NS + 'polished_mercystone'})
shaped('polished_palace_marble', NS + 'polished_palace_marble', 4, ['##', '##'], {'#': NS + 'palace_marble'})
shaped('chashmal_cluster', NS + 'chashmal_cluster', 1, ['##', '##'], {'#': NS + 'chashmal_shard'})
write(D / 'recipe/abyss/mossy_mercystone_bricks.json', {'type': 'minecraft:crafting_shapeless', 'category': 'building', 'ingredients': [NS + 'mercystone_bricks', NS + 'dew_moss'], 'result': {'id': NS + 'mossy_mercystone_bricks'}})
for of, to in (('mercystone', 'polished_mercystone'), ('mercystone', 'mercystone_bricks'), ('palace_marble', 'polished_palace_marble'), ('palace_marble', 'chiseled_palace_marble'), ('palace_marble', 'palace_marble_pillar'), ('palace_marble', 'palace_column'), ('palace_marble', 'slender_palace_column')):
    cut(of, to)
family('mercystone', 'mercystone', pickaxe)
family('mercystone_brick', 'mercystone_bricks', pickaxe, sources=('mercystone',))
family('palace_marble', 'palace_marble', pickaxe, False)
column('palace_marble_pillar', 'palace_marble_pillar', 'palace_marble_pillar_top', tool=pickaxe)
# The columns' models are written by draw_palace_column.py, and the lights' by draw_palace_lights.py. In the hand a column is a foot.
for b in ('palace_column', 'slender_palace_column'):
    lying = {'piece=lying_z': {'model': TEX + b + '_lying', 'x': 90}, 'piece=lying_x': {'model': TEX + b + '_lying', 'x': 90, 'y': 90}}
    # Only the thick one has a stone without a joint, and stones that stood in the flood.
    other = {p: p for p in ('drum', 'soaked_base', 'tide')} if b == 'palace_column' else {'drum': 'shaft', 'soaked_base': 'base', 'tide': 'shaft'}
    state(b, {'variants': {f'piece={p}': {'model': TEX + b + '_' + of} for p, of in ({p: p for p in ('base', 'shaft', 'capital', 'broken')} | other).items()} | lying})
    item(b, TEX + b + '_base')
    named(b, pickaxe)
    drops(b)
for b in ('palace_lamp', 'candle_cage', 'raindrop_lamp'):
    state(b, {'variants': {f'hanging={h}': {'model': TEX + b + ('_hanging' if h == 'true' else '')} for h in ('false', 'true')} if b == 'raindrop_lamp' else {'': {'model': TEX + b}}})
    item(b, TEX + b)
    named(b, pickaxe)
    drops(b)
cube('dark_loam', tool=shovel)
tag('block/dirt', NS + 'blasphemous_soil', NS + 'dark_loam')  # this file is shared with the other soil
cube('dew_moss')
m = model('dew_moss_carpet', {'parent': MC + 'carpet', 'textures': {'wool': TEX + 'dew_moss'}})
state('dew_moss_carpet', {'variants': {'': {'model': m}}})
item('dew_moss_carpet', m)
named('dew_moss_carpet')
drops('dew_moss_carpet')
shaped('dew_moss_carpet', NS + 'dew_moss_carpet', 3, ['##'], {'#': NS + 'dew_moss'})
cube('fulgurite')
column('mercywood_log', 'mercywood_log', 'mercywood_log_top', tool=axe)
column('stripped_mercywood_log', 'stripped_mercywood_log', 'stripped_mercywood_log_top', tool=axe)
tag('block/logs', NS + 'stripped_mercywood_log')
write(D / 'tags/item/mercywood_logs.json', {'values': [NS + 'mercywood_log', NS + 'stripped_mercywood_log']})
wood('mercywood')
plant('mercy_blossom', 'mercy_blossom_glow')
drops('mercy_blossom')
plant('rain_reeds')
drops('rain_reeds')
plant('frost_fern')
drops('frost_fern')
plant('chashmal_cluster', 'chashmal_cluster_glow')
drops('chashmal_cluster', {'type': 'minecraft:item', 'name': NS + 'chashmal_shard', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}}}, False)
# The pad lies on the water, and the flower stands in it.
els = [{'from': [0, 0.25, 0], 'to': [16, 0.25, 16], 'faces': {f: {'uv': [0, 0, 16, 16] if f == 'up' else [0, 16, 16, 0], 'texture': '#pad'} for f in ('up', 'down')}}]
for angle in (22.5, 67.5):
    els.append({'from': [3, 0.3, 8], 'to': [13, 9.3, 8], 'rotation': {'origin': [8, 0, 8], 'axis': 'y', 'angle': angle if angle < 46 else angle - 90}, 'faces': {f: {'uv': [2, 3, 13, 12], 'texture': '#flower'} for f in ('north', 'south')}})
els.append({'from': [8, 0.3, 3], 'to': [8, 9.3, 13], 'rotation': {'origin': [8, 0, 8], 'axis': 'y', 'angle': 0}, 'faces': {f: {'uv': [2, 3, 13, 12], 'texture': '#flower'} for f in ('west', 'east')}})
state('blue_lotus', {'variants': {'': [{'model': model('blue_lotus', {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'blue_lotus_pad', 'pad': TEX + 'blue_lotus_pad', 'flower': TEX + 'blue_lotus'}, 'elements': els}), **({'y': y} if y else {})} for y in (0, 90, 180, 270)]}})
flat('blue_lotus', TEX + 'blue_lotus')
named('blue_lotus')
drops('blue_lotus')
flat('manna', NS + 'item/abyss/manna')
flat('chashmal_shard', NS + 'item/abyss/chashmal_shard')
state('manna', {'variants': {'': [{'model': model('manna', {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'manna', 'all': TEX + 'manna'}, 'elements': [
    {'from': [0, h, 0], 'to': [16, h, 16], 'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#all'} for f in ('up', 'down')}} for h in (0.4, 0.8, 1.2)]}), **({'y': y} if y else {})} for y in (0, 90, 180, 270)]}})
names |= {'item.darktorch.manna': 'Manna', 'block.darktorch.manna': 'Manna', 'item.darktorch.chashmal_shard': 'Chashmal Shard', 'effect.darktorch.shocked': 'Shocked', 'effect.darktorch.mercy_spent': 'Mercy Spent',
          'message.darktorch.chesed.mercy': 'You should have died. The floor has let you off, once.', 'message.darktorch.chesed.sister': 'She had done nothing to you. There is no mercy left here for you now.',
          'message.darktorch.chesed.honi': 'You stand in the circle, and it begins to rain.', 'message.darktorch.chesed.honi_still': 'The sky has not forgotten the last time. Wait a while.',
          'biome.darktorch.daat': 'Da\'at, the Unknowing', 'biome.darktorch.chesed': 'Chesed, the Drowned Mercy', 'relic.darktorch.floor.daat': 'Da\'at', 'relic.darktorch.floor.chesed': 'Chesed',
          'advancement.darktorch.drowned_mercy': 'The Drowned Mercy', 'advancement.darktorch.drowned_mercy.description': 'Reach the floor where it always rains',
          'advancement.darktorch.unknowing': 'The Unknowing', 'advancement.darktorch.unknowing.description': 'Set foot on the floor that is not counted'}
SHARD = lambda c, lo, hi: {'rolls': 1, 'condition': c, 'entries': [{'type': 'minecraft:item', 'name': NS + 'chashmal_shard', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}}]}
for mob, base in (('rain_zombie', 'zombie'), ('rain_skeleton', 'skeleton'), ('rain_stray', 'stray'), ('rain_spider', 'spider'), ('rain_creeper', 'creeper'), ('chashmal', 'blaze'), ('sister_of_mercy', 'witch')):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    spawn_egg(mob, f'minecraft:item/{base}_spawn_egg')
    if mob == 'chashmal':
        pools = [SHARD({'type': 'minecraft:killed_by_player'}, 1, 3)]
    elif mob == 'sister_of_mercy':
        pools = [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': NS + 'anointing_oil', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}}]},
                 {'rolls': 1, 'condition': CHANCE(0.3), 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:potion', 'modifier': {'type': 'minecraft:set_potion', 'id': 'minecraft:healing'}}]}]
    else:
        # The charge in a charged one is a line of data on it, which the last pool looks for.
        pools = [{'rolls': 1, 'entries': [{'type': 'minecraft:loot_table', 'value': f'minecraft:entities/{base}'}]},
                 SHARD({'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:killed_by_player'}, CHANCE(0.25), {'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'minecraft:nbt': '{Charged:1b}'}}]}, 1, 1)]
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': pools})

# Its traps, its oil, and its animals. Textures: draw_chesed_life.py.
crystal = [([6, 0, 6], [10, 11, 10], None), ([3, 0, 7], [6, 7, 10], ('z', 22.5, [4.5, 0, 8.5])), ([10, 0, 6], [13, 8, 9], ('z', -22.5, [11.5, 0, 7.5])), ([7, 0, 3], [10, 6, 6], ('x', -22.5, [8.5, 0, 4.5])), ([6, 0, 10], [9, 7, 13], ('x', 22.5, [7.5, 0, 11.5]))]
def crystals(bright):
    out = []
    for lo, hi, turn in crystal:
        e = {'from': lo, 'to': hi, 'faces': {f: {'texture': '#all'} for f in FACES}}
        g = {'from': lo, 'to': hi, 'neoforge_data': {'block_light': 15, 'sky_light': 15}, 'light_emission': 15, 'faces': {f: {'texture': '#all' if bright else '#glow'} for f in FACES}}
        if turn: e['rotation'] = g['rotation'] = {'axis': turn[0], 'angle': turn[1], 'origin': turn[2]}
        out += [g] if bright else [e, g]
    return out
for awake in (False, True):
    model('chashmal_node' + ('_awake' if awake else ''), {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'chashmal_node', 'all': TEX + 'chashmal_node', 'glow': TEX + 'chashmal_node_glow'}, 'elements': crystals(awake)})
state('chashmal_node', {'variants': {f'awake={str(a).lower()},hanging={str(h).lower()}': {'model': MOD + 'chashmal_node' + ('_awake' if a else ''), **({'x': 180} if h else {})} for a in (False, True) for h in (False, True)}})
item('chashmal_node', MOD + 'chashmal_node')
named('chashmal_node', pickaxe)
drops('chashmal_node', {'type': 'minecraft:item', 'name': NS + 'chashmal_shard', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}}}, False)
LIVE = ('coal', 'iron', 'copper', 'redstone', 'gold', 'lapis', 'diamond', 'emerald')
state('live_ore', {'variants': {f'ore={o}': {'model': f'minecraft:block/deepslate_{o}_ore'} for o in LIVE}})
item('live_ore', 'minecraft:block/deepslate_iron_ore')
named('live_ore', pickaxe)
write(D.parent / 'c/tags/block/ores.json', {'values': [NS + 'live_ore']})
cube('lotus_heart')
state('stormlight', {'variants': {'': {'model': model('stormlight', {'parent': MC + 'block', 'textures': {'particle': TEX + 'stormlight', 'all': TEX + 'stormlight'}, 'elements': [{'from': lo, 'to': hi, 'light_emission': 12, 'faces': {f: {'texture': '#all'} for f in FACES}} for lo, hi in (([4, 0, 5], [10, 5, 11]), ([9, 0, 4], [12, 3, 8]), ([8, 0, 9], [12, 4, 12]), ([5, 5, 6], [8, 7, 9]))]})}}})
item('stormlight', MOD + 'stormlight')
named('stormlight')
drops('stormlight')
flat('anointing_oil', NS + 'item/abyss/anointing_oil')
names |= {'item.darktorch.anointing_oil': 'Flask of Anointing Oil', 'entity.darktorch.anointing_oil': 'Flask of Anointing Oil', 'effect.darktorch.oiled': 'Oiled', 'effect.darktorch.heavy_air': 'Heavy Air'}
for mob, egg, pools in (('dew_frog', 'frog', []), ('heron', 'parrot', [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:feather', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}}]}]),
                        ('rain_jelly', 'glow_squid', [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:slime_ball', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}}]}, {'rolls': 1, 'condition': CHANCE(0.2), 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:cod'}]}])):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    item(mob + '_spawn_egg', f'minecraft:item/{egg}_spawn_egg')
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': pools})

# ---- Gevurah ----

for b in ('wrathstone', 'polished_wrathstone', 'wrathstone_bricks'):
    cube(b, tool=pickaxe)
shaped('polished_wrathstone', NS + 'polished_wrathstone', 4, ['##', '##'], {'#': NS + 'wrathstone'})
shaped('wrathstone_bricks', NS + 'wrathstone_bricks', 4, ['##', '##'], {'#': NS + 'polished_wrathstone'})
cut('wrathstone', 'polished_wrathstone')
cut('wrathstone', 'wrathstone_bricks')
cut('polished_wrathstone', 'wrathstone_bricks')
family('wrathstone', 'wrathstone', pickaxe)
family('wrathstone_brick', 'wrathstone_bricks', pickaxe, sources=('wrathstone',))
cube('cracked_wrathstone', tool=pickaxe)
cube('wrath_grit', tool=shovel)
cube('cinders', tool=shovel)
cube('slag', tool=shovel)
cube('brimstone', glow='brimstone_glow', tool=pickaxe)
column('emberwood_log', 'emberwood_log', 'emberwood_log_top', glow='emberwood_log_glow', tool=axe)
column('stripped_emberwood_log', 'stripped_emberwood_log', 'stripped_emberwood_log_top', tool=axe)
tag('block/logs', NS + 'stripped_emberwood_log')
write(D / 'tags/item/emberwood_logs.json', {'values': [NS + 'emberwood_log', NS + 'stripped_emberwood_log']})
wood('emberwood')


def corner(k, face, out):
    """One face of one half-size corner of a block (1 is east, 2 is up, 4 is south), textured by where it is in the block."""
    x, y, z = (k & 1) * 8, (k >> 1 & 1) * 8, (k >> 2) * 8
    uv = {'north': [8 - x, 8 - y, 16 - x, 16 - y], 'south': [x, 8 - y, x + 8, 16 - y], 'east': [8 - z, 8 - y, 16 - z, 16 - y], 'west': [z, 8 - y, z + 8, 16 - y], 'up': [x, z, x + 8, z + 8], 'down': [x, 8 - z, x + 8, 16 - z]}
    return {'from': [x, y, z], 'to': [x + 8, y + 8, z + 8], 'faces': {face: {'uv': uv[face], 'texture': '#all'} | ({'cullface': face} if out else {})}}


# A great sword is built of the corners it has. A face inside the block only shows where the next corner is missing.
# On a blade the faces the flat looks out of are dark steel, and all the others are its edges, ground bright.
ENDS = {'west': (1, 0, 'x'), 'east': (1, 1, 'x'), 'down': (2, 0, 'y'), 'up': (2, 1, 'y'), 'north': (4, 0, 'z'), 'south': (4, 1, 'z')}
CORNERS = [('upper_' if k & 2 else 'lower_') + ('south' if k & 4 else 'north') + ('east' if k & 1 else 'west') for k in range(8)]


def corners(b, edge=None):
    parts = []
    def piece(texture, k, face, out):
        return model(f'corners/{texture}/{CORNERS[k]}_{face}', {'parent': MC + 'block', 'textures': {'particle': TEX + texture, 'all': TEX + texture}, 'elements': [corner(k, face, out)]})
    for k, name in enumerate(CORNERS):
        for face, (bit, end, axis) in ENDS.items():
            out = bool(k & bit) == bool(end)
            shown = {name: 'true'} | ({} if out else {CORNERS[k ^ bit]: 'false'})
            if edge:
                parts.append({'when': shown | {'flat': axis}, 'apply': {'model': piece(b, k, face, out)}})
                parts.append({'when': shown | {'flat': '|'.join(a for a in 'xyz' if a != axis)}, 'apply': {'model': piece(edge, k, face, out)}})
            else: parts.append({'when': shown, 'apply': {'model': piece(b, k, face, out)}})
    state(b, {'multipart': parts})
    shard = lambda x0, y0, z0, x1, y1, z1: {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {f: {'texture': '#edge' if f in ('up', 'east', 'west') else '#all'} for f in ENDS}}
    item(b, model(b + '_item', {'parent': MC + 'block', 'textures': {'particle': TEX + b, 'all': TEX + b, 'edge': TEX + (edge or b)}, 'elements':
                                [shard(3, 0, 7, 13, 10, 9), shard(5, 10, 7, 11, 13, 9), shard(7, 13, 7, 9, 16, 9)] if edge else [shard(1, 6, 6, 15, 10, 10)]}))
    named(b, pickaxe if b != 'blade_grip' else axe)


for b in ('blade', 'quartz_blade'): corners(b, 'blade_edge')
for b in ('blade_guard', 'blade_grip'): corners(b)
drops('blade', {'type': 'minecraft:item', 'name': 'minecraft:iron_nugget', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}})
drops('blade_guard', {'type': 'minecraft:item', 'name': 'minecraft:gold_nugget', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}})
drops('blade_grip', {'type': 'minecraft:item', 'name': 'minecraft:leather', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}})
drops('quartz_blade', {'type': 'minecraft:item', 'name': 'minecraft:quartz', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}}})
write(D / 'damage_type/blades.json', {'exhaustion': 0.1, 'message_id': 'darktorch.blades', 'scaling': 'when_caused_by_living_non_player'})
names['death.attack.darktorch.blades'] = '%1$s was cut to ribbons'
names['death.attack.darktorch.blades.player'] = '%1$s was cut to ribbons while running from %2$s'
for b in ('great_blade', 'great_hilt'):
    state(b, {'variants': {'': {'model': model(b, {'textures': {'particle': TEX + ('blade' if b == 'great_blade' else 'blade_guard')}})}}})
    named(b, pickaxe, "Giant's Sword")
from swordgrass import swordgrass
swordgrass(state, NS + 'block/abyss/swordgrass')
flat('swordgrass', NS + 'item/abyss/swordgrass', 'minecraft:item/handheld')
named('swordgrass')
drops('swordgrass', {'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': NS + 'swordgrass', 'condition': SILK},
      {'type': 'minecraft:item', 'name': 'minecraft:iron_nugget', 'condition': {'type': 'minecraft:random_chance', 'chance': 0.2}}]}, False)
side = {f: {'uv': [1, 5, 15, 16], 'texture': '#front' if f == 'north' else '#side'} for f in ('north', 'south', 'west', 'east')}
m = model('blood_chest', {'parent': MC + 'block', 'textures': {'particle': TEX + 'blood_chest_side', 'side': TEX + 'blood_chest_side', 'front': TEX + 'blood_chest_front', 'top': TEX + 'blood_chest_top', 'spike': TEX + 'blood_spike'}, 'elements': [
    {'from': [1, 0, 1], 'to': [15, 11, 15], 'faces': side | {f: {'uv': [1, 1, 15, 15], 'texture': '#top' if f == 'up' else '#side'} for f in ('up', 'down')}}] +
    [{'from': [8 - w, lo, 8 - w], 'to': [8 + w, hi, 8 + w], 'faces': {f: {'uv': [8 - w, 16 - hi, 8 + w, 16 - lo], 'texture': '#spike'} for f in FACES if f != 'down'}} for w, lo, hi in ((1.5, 11, 12.5), (1, 12.5, 14.5), (0.5, 14.5, 16))]})
state('blood_chest', {'variants': {f'facing={f}': {'model': m, **({'y': y} if y else {})} for f, y in SIDES}})
item('blood_chest', m)
named('blood_chest')
names |= {'biome.darktorch.gevurah': 'Gevurah, the Furnace', 'relic.darktorch.floor.gevurah': 'Gevurah', 'effect.darktorch.open_wounds': 'Open Wounds', 'effect.darktorch.wrath': 'Wrath', 'entity.darktorch.golachab': 'Golachab',
          'message.darktorch.blood.look': 'Place your hand on the spike.', 'message.darktorch.blood.too_little': 'You have too little left to give.', 'message.darktorch.gevurah.boils': 'The water has boiled away.',
          'message.darktorch.gevurah.golachab': 'That one is getting up again.',
          'advancement.darktorch.furnace': 'The Furnace', 'advancement.darktorch.furnace.description': 'Reach the floor where wounds stay open'}
for mob, base in (('war_husk', 'husk'), ('gremlin', 'husk'), ('war_creeper', 'creeper'), ('wither_archer', 'wither_skeleton')):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    spawn_egg(mob, f'minecraft:item/{base}_spawn_egg')
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:loot_table', 'value': f'minecraft:entities/{base}'}]}]})

# Gevurah's traps and its pillory row. Textures: draw_gevurah_traps.py.


def bar(frm, to, texture, glow=False):
    """A box that takes its picture from where it stands."""
    (x0, y0, z0), (x1, y1, z1) = frm, to
    f = lambda v: max(0, min(16, v % 16 if v > 16 else v))
    side = lambda a, b: [f(a), max(0, 16 - (y1 - y0)), f(a) + min(16 - f(a), b - a), 16]
    e = {'from': list(frm), 'to': list(to), 'faces': {'north': {'uv': side(x0, x1), 'texture': texture}, 'south': {'uv': side(x0, x1), 'texture': texture}, 'west': {'uv': side(z0, z1), 'texture': texture},
         'east': {'uv': side(z0, z1), 'texture': texture}, 'up': {'uv': [x0, z0, x1, z1], 'texture': texture}, 'down': {'uv': [x0, z0, x1, z1], 'texture': texture}}}
    return e | ({'light_emission': 15} if glow else {})


keg = [bar((3, 0, 3), (13, 10, 13), '#side')]
keg[0]['faces'] |= {f: {'uv': [3, 3, 13, 13], 'texture': '#top'} for f in ('up', 'down')}
textures = {'particle': TEX + 'petard_side', 'side': TEX + 'petard_side', 'top': TEX + 'petard_top', 'match': TEX + 'petard_match'}
rope = {f: {'uv': [0, 0, 2, 4], 'texture': '#match'} for f in FACES}
cut_ = model('petard', {'parent': MC + 'block', 'textures': textures, 'elements': keg})
live = model('petard_live', {'parent': MC + 'block', 'textures': textures, 'elements': keg + [{'from': [7, 10, 7], 'to': [9, 13, 9], 'faces': {f: {'uv': [0, 6, 2, 9], 'texture': '#match'} for f in FACES}},
                                                                                         {'from': [7, 13, 7], 'to': [9, 14.5, 9], 'light_emission': 15, 'faces': {f: {'uv': [0, 0, 2, 2], 'texture': '#match'} for f in FACES}}]})
state('petard', {'variants': {'live=false': {'model': cut_}, 'live=true': {'model': live}}})
item('petard', live)
named('petard', axe)
drops('petard')
cube('maiden_holes', tool=pickaxe, drop=False, name='Wrathstone Bricks')
cube('crucible_plate', tool=pickaxe, drop=False, name='Loose Wrathstone Bricks')
m = model('maiden', {'parent': MC + 'cube_bottom_top', 'textures': {'top': TEX + 'maiden', 'side': TEX + 'wrathstone_bricks', 'bottom': TEX + 'wrathstone_bricks'}})
turned_ = model('maiden_x', {'parent': MC + 'cube_bottom_top', 'textures': {'top': TEX + 'maiden', 'side': TEX + 'wrathstone_bricks', 'bottom': TEX + 'wrathstone_bricks'}})
state('maiden', {'variants': {'axis=z': {'model': m}, 'axis=x': {'model': turned_, 'y': 90}}})
item('maiden', m)
named('maiden', pickaxe, 'The Maiden')
m = model('crucible', {'parent': MC + 'block', 'textures': {'particle': TEX + 'gibbet_iron', 'iron': TEX + 'gibbet_iron', 'lava': TEX + 'poured_lava'}, 'elements':
          [bar((1, 0, 1), (15, 2, 15), '#iron'), bar((1, 2, 1), (3, 11, 15), '#iron'), bar((13, 2, 1), (15, 11, 15), '#iron'), bar((3, 2, 1), (13, 11, 3), '#iron'), bar((3, 2, 13), (13, 11, 15), '#iron'), bar((3, 2, 3), (13, 9, 13), '#lava', True)]})
state('crucible', {'variants': {'': {'model': m}}})
item('crucible', m)
named('crucible', pickaxe)
state('poured_lava', {'variants': {'': {'model': model('poured_lava', {'textures': {'particle': TEX + 'poured_lava', 'all': TEX + 'poured_lava'}, 'elements': [{'from': [0, 0, 0], 'to': [16, 3, 16], 'light_emission': 15, 'faces': {f: {'uv': [0, 0, 16, 16] if f in ('up', 'down') else [0, 13, 16, 16], 'texture': '#all'} for f in FACES}}]})}}})
named('poured_lava', name='Dark Lava')
wood_, iron = TEX + 'emberwood_planks', TEX + 'gibbet_iron'
# A post, and two boards on it with a hole for the neck and one for each hand.
stocks = [bar((6.5, 0, 6.5), (9.5, 13, 9.5), '#post'), bar((0, 13, 7), (16, 16, 9), '#wood'), bar((0, 19, 7), (16, 23, 9), '#wood')]
stocks += [bar((a, 16, 7), (b, 19, 9), '#wood') for a, b in ((0, 1.5), (4, 5.5), (10.5, 12), (14.5, 16))] + [bar((0, 12.5, 6.7), (1, 23.4, 9.3), '#iron'), bar((15, 12.5, 6.7), (16, 23.4, 9.3), '#iron')]
cage = [bar((2, 1, 2), (14, 2, 14), '#iron'), bar((2, 23, 2), (14, 24, 14), '#iron'), bar((2, 13, 2), (14, 14, 3), '#iron'), bar((2, 13, 13), (14, 14, 14), '#iron'), bar((13, 13, 3), (14, 14, 13), '#iron'), bar((7, 24, 7), (9, 32, 9), '#iron')]
cage += [bar((x, 2, z), (x + 1, 23, z + 1), '#iron') for x in (2, 5.7, 9.3, 13) for z in (2, 13)] + [bar((13, 2, z), (14, 23, z + 1), '#iron') for z in (5.7, 9.3)]
# Its door, hanging open to the west.
cage += [bar((-8, 3, 2), (2, 4, 3), '#iron'), bar((-8, 21, 2), (2, 22, 3), '#iron')] + [bar((x, 4, 2), (x + 1, 21, 3), '#iron') for x in (-8, -4.5, -1)]
for b, parts, tool in (('pillory', stocks, axe), ('gibbet_cage', cage, pickaxe)):
    m = model(b, {'parent': MC + 'block', 'textures': {'particle': wood_ if b == 'pillory' else iron, 'wood': wood_, 'post': TEX + 'stripped_emberwood_log', 'iron': iron}, 'elements': parts,
                  'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, -2, 0], 'scale': [0.42, 0.42, 0.42]}}})
    state(b, {'variants': {f'facing={f}': {'model': m, **({'y': y} if y else {})} for f, y in SIDES}})
    item(b, m)
    named(b, tool)
    drops(b)
write(D / 'damage_type/maiden.json', {'exhaustion': 0.1, 'message_id': 'darktorch.maiden', 'scaling': 'never'})
spawn_egg('doorkeeper', 'minecraft:item/iron_golem_spawn_egg')
names |= {'entity.darktorch.doorkeeper': 'Doorkeeper', 'item.darktorch.doorkeeper_spawn_egg': 'Doorkeeper Spawn Egg', 'entity.darktorch.light_door': 'Door', 'item.darktorch.crypt_key': 'Crypt Key', 'item.darktorch.crypt_key.lore': 'It fits one lock, and turns once.', 'effect.darktorch.lit': 'Lit',
          'message.darktorch.tiferet.bell_1': 'A bell. The Doorkeeper is looking for you.', 'message.darktorch.tiferet.bell_2': 'A second bell. Its light burns white.', 'message.darktorch.tiferet.bell_3': 'A third bell. It knows where you are.',
          'message.darktorch.tiferet.nobody': 'Nobody comes to the door.', 'message.darktorch.tiferet.knocked': 'Your knock goes on for a long time. Something answers it.'}
names |= {'effect.darktorch.held': 'Held', 'death.attack.darktorch.maiden': '%1$s was embraced by the Maiden', 'death.attack.darktorch.maiden.player': '%1$s was embraced by the Maiden while running from %2$s'}
for mob, egg, pools in (('ash_ram', 'goat', [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:mutton', 'modifier': [{'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 2}}]}]}]), ('salamander', 'axolotl', [])):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    item(mob + '_spawn_egg', f'minecraft:item/{egg}_spawn_egg')
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': pools})

# ---- Tiferet ----

cube('gilt_marble', tool=pickaxe)
family('gilt_marble', 'gilt_marble', pickaxe, False)
FORTUNE = [{'type': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'}, {'type': 'minecraft:explosion_decay'}]
flat('fools_gold', NS + 'item/abyss/fools_gold')
names |= {'item.darktorch.fools_gold': "Fool's Gold", 'block.darktorch.gilt_marble_gold_ore': 'Gilt Marble Gold Ore'}
for b, gives in (('gilt_marble_gold_ore', 'minecraft:raw_gold'), ('fools_gold_ore', NS + 'fools_gold')):
    cube(b, tool=pickaxe, name='Gilt Marble Gold Ore')
    drops(b, {'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': NS + b, 'condition': SILK}, {'type': 'minecraft:item', 'name': gives, 'modifier': FORTUNE}]}, False)
tag('block/needs_iron_tool', NS + 'gilt_marble_gold_ore', NS + 'fools_gold_ore')
cube('sun_moss')
for b in ('bethel_stone', 'polished_bethel_stone', 'bethel_bricks', 'chiseled_bethel_stone', 'gilded_tiles'):
    cube(b, tool=pickaxe)
shaped('polished_bethel_stone', NS + 'polished_bethel_stone', 4, ['##', '##'], {'#': NS + 'bethel_stone'})
shaped('bethel_bricks', NS + 'bethel_bricks', 4, ['##', '##'], {'#': NS + 'polished_bethel_stone'})
shaped('gilded_tiles', NS + 'gilded_tiles', 8, ['###', '#G#', '###'], {'#': NS + 'bethel_bricks', 'G': 'minecraft:gold_ingot'})
for to in ('polished_bethel_stone', 'bethel_bricks', 'chiseled_bethel_stone', 'bethel_pillar'):
    cut('bethel_stone', to)
family('polished_bethel_stone', 'polished_bethel_stone', pickaxe, False, sources=('bethel_stone',))
family('bethel_brick', 'bethel_bricks', pickaxe, sources=('bethel_stone',))
family('gilded_tile', 'gilded_tiles', pickaxe, False)
column('bethel_pillar', 'bethel_pillar', 'bethel_pillar_top', tool=pickaxe)
cube('amber_glass')
drops('amber_glass', {'type': 'minecraft:item', 'name': NS + 'amber_glass', 'condition': SILK}, False)
cube('gold_mosaic', tool=pickaxe)
cube('street_lamp', glow='street_lamp_glow', tool=pickaxe)
cube('dead_street_lamp', tool=pickaxe)
column('heartwood_log', 'heartwood_log', 'heartwood_log_top', glow='heartwood_log_glow', tool=axe)
column('dead_heartwood_log', 'dead_heartwood_log', 'dead_heartwood_log_top', tool=axe)
tag('block/logs', NS + 'dead_heartwood_log')
column('stripped_heartwood_log', 'stripped_heartwood_log', 'stripped_heartwood_log_top', tool=axe)
tag('block/logs', NS + 'stripped_heartwood_log')
write(D / 'tags/item/heartwood_logs.json', {'values': [NS + 'heartwood_log', NS + 'dead_heartwood_log', NS + 'stripped_heartwood_log']})
wood('heartwood')


def door(block, planks):
    """A door, with vanilla's shapes for it."""
    t = {'bottom': f'{TEX}{block}_bottom', 'top': f'{TEX}{block}_top'}
    kinds = [f'{h}_{side}{o}' for h in ('bottom', 'top') for side in ('left', 'right') for o in ('', '_open')]
    m = {k: model(f'{block}_{k}', {'parent': f'{MC}door_{k}', 'render_type': 'minecraft:cutout', 'textures': t}) for k in kinds}
    turn = {'east': 0, 'south': 90, 'west': 180, 'north': 270}
    state(block, {'variants': {f'facing={f},half={half},hinge={hinge},open={str(o).lower()}': turned(m[f"{'top' if half == 'upper' else 'bottom'}_{hinge}{'_open' if o else ''}"], (y + (0 if not o else 90 if hinge == 'left' else 270)) % 360)
          for f, y in turn.items() for half in ('lower', 'upper') for hinge in ('left', 'right') for o in (False, True)}})
    flat(block, f'{NS}item/abyss/{block}')
    named(block, axe)
    write(D / f'loot_table/blocks/{block}.json', {'type': 'minecraft:block', 'random_sequence': f'{NS}blocks/{block}', 'pools': [{'rolls': 1, 'condition': {'type': 'minecraft:survives_explosion'},
          'entries': [{'type': 'minecraft:item', 'name': NS + block, 'condition': {'type': 'minecraft:match_block', 'blocks': NS + block, 'state': {'half': 'lower'}}}]}]})
    shaped(block, NS + block, 3, ['##', '##', '##'], {'#': NS + planks}, 'redstone')
    for kind in ('block', 'item'): tag(kind + '/wooden_doors', NS + block)


door('heartwood_door', 'heartwood_planks')
flat('crypt_key', NS + 'item/abyss/crypt_key')
cube('heartwood_leaves')
model('heartwood_leaves', {'parent': MC + 'cube_all', 'render_type': 'minecraft:cutout', 'textures': {'all': TEX + 'heartwood_leaves'}})
# The King's tree, what comes down from it, and the branch.
cube('gold_leaves', drop=False)
model('gold_leaves', {'parent': MC + 'cube_all', 'render_type': 'minecraft:cutout', 'textures': {'all': TEX + 'gold_leaves'}})
named('fallen_gold_leaves')
for n in (1, 2, 3):
    model(f'fallen_gold_leaves_{n}', {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'all': TEX + f'fallen_gold_leaves_{n}', 'particle': TEX + 'gold_leaves'}, 'elements': [
        {'from': [0, h, 0], 'to': [16, h, 16], 'shade': False, 'faces': {'up': {'texture': '#all', 'uv': [0, 0, 16, 16]}, 'down': {'texture': '#all', 'uv': [0, 16, 16, 0]}}} for h in ((0.3,) if n == 1 else (0.3, 0.9))]})
state('fallen_gold_leaves', {'variants': {f'facing={f},thick={n}': {'model': f'{NS}block/abyss/fallen_gold_leaves_{n}', 'y': y} for n in (1, 2, 3) for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
flat('fallen_gold_leaves', TEX + 'fallen_gold_leaves_3')
for b in ('plucked_branch', 'plucked_branch_gold'): write(A / f'models/item/abyss/{b}.json', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': NS + 'item/relic/' + b}})
write(A / 'items/plucked_branch.json', {'model': {'type': 'minecraft:condition', 'property': 'minecraft:custom_model_data', 'index': 0, 'on_true': {'type': 'minecraft:model', 'model': ITEM + 'plucked_branch_gold'},
      'on_false': {'type': 'minecraft:model', 'model': ITEM + 'plucked_branch'}}})
names |= {'entity.darktorch.disputer_elder': 'The Elder', 'entity.darktorch.disputer_younger': 'The Younger', 'entity.darktorch.great_scales': 'Scales', 'entity.darktorch.scale_pan': 'Pan', 'entity.darktorch.hall_throne': 'Throne',
          'entity.darktorch.rebuke_bolt': 'Rebuke', 'message.darktorch.tiferet.disputers.enough': '"Enough."', 'message.darktorch.tiferet.disputers.agreed': '"Agreed."', 'message.darktorch.tiferet.disputers.speaking_elder': '"I was speaking."',
          'message.darktorch.tiferet.disputers.speaking_younger': '"I was speaking."', 'message.darktorch.tiferet.disputers.uneven': '"You favour my brother. The scales object."', 'message.darktorch.tiferet.disputers.you_see': '"You see?"'}
names |= {'item.darktorch.plucked_branch': 'Broken Branch', 'entity.darktorch.wood_king': 'King of the Wood', 'entity.darktorch.wood_king.of': 'King of the Wood, %s', 'entity.darktorch.grove_spear': 'Spear', 'effect.darktorch.winded': 'Winded',
          'message.darktorch.tiferet.spear_fast': 'The spear is not yours to take. Somewhere near, a low branch stirs.', 'message.darktorch.tiferet.challenge': 'The branch is your challenge. Hold on to it until this is settled.', 'message.darktorch.tiferet.spear_his': 'His spear. He keeps it for those who will not stand and fight.',
          'message.darktorch.tiferet.vacant': 'This wood has no King. The next will not come while anyone is here.', 'message.darktorch.netzach.hydra_copper': 'Copper will not burn. It could still be buried.', 'message.darktorch.tiferet.wait': 'The branch will not break until the last fight is settled.', 'message.darktorch.tiferet.hands_full': 'You need a free hand to break the branch.', 'message.darktorch.tiferet.gave_up': 'The branch withers.', 'message.darktorch.tiferet.king': '%s is King of the Wood.',
          'message.darktorch.tiferet.likeness': '%s, King of the Wood'}
cube('heart_gold', glow='heart_gold', tool=axe)
cube('dead_heart_gold', tool=axe)


def unmade(b):
    """A block that can't be had as an item."""
    (A / f'items/{b}.json').unlink(missing_ok=True)


column('sealed_heartwood', 'heartwood_log', 'heartwood_log_top', glow='heartwood_log_glow', drop=False)
column('sealed_dead_heartwood', 'dead_heartwood_log', 'dead_heartwood_log_top', drop=False)
cube('temple_veil', drop=False)
veil = model('temple_veil', {'parent': MC + 'cube_column', 'textures': {'side': TEX + 'temple_veil', 'end': TEX + 'temple_veil_flat'}})
state('temple_veil', {'variants': {'': [{'model': veil, 'y': y} if y else {'model': veil} for y in (0, 90, 180, 270)]}})
cube('crypt_door', drop=False)
m = model('wrestling_light', {'parent': MC + 'cube_all', 'render_type': 'minecraft:translucent', 'textures': {'all': TEX + 'wrestling_light'}})
state('wrestling_light', {'variants': {'': {'model': m}}})
named('wrestling_light')
m = model('judgment_light', {'parent': MC + 'cube_all', 'render_type': 'minecraft:translucent', 'textures': {'all': TEX + 'judgment_light'}})
state('judgment_light', {'variants': {'': {'model': m}}})
named('judgment_light')
off = cube('trial_lamp', drop=False)
lit = model('trial_lamp_lit', {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'trial_lamp_lit', 'all': TEX + 'trial_lamp_lit', 'glow': TEX + 'trial_lamp_lit_glow'}, 'elements': [box('#all'), box('#glow', True)]})
state('trial_lamp', {'variants': {'lit=false': {'model': off}, 'lit=true': {'model': lit}}})


def bowl(name, inside, glow):
    def part(frm, to, faces, texture='#bowl', emit=False):
        e = {'from': frm, 'to': to, 'faces': {f: {'uv': [frm[0], 16 - to[1], to[0], 16 - frm[1]] if f not in ('up', 'down') else [frm[0], frm[2], to[0], to[2]], 'texture': texture} for f in faces}}
        if emit: e['light_emission'] = 15
        return e
    return model(name, {'parent': MC + 'block', 'textures': {'particle': TEX + 'brazen_bowl', 'bowl': TEX + 'brazen_bowl', 'in': TEX + inside}, 'elements': [
        part([4, 0, 4], [12, 2, 12], FACES), part([6, 2, 6], [10, 7, 10], FACES), part([2, 7, 2], [14, 10, 14], FACES),
        part([0, 10, 0], [16, 14, 2], FACES), part([0, 10, 14], [16, 14, 16], FACES), part([0, 10, 2], [2, 14, 14], FACES), part([14, 10, 2], [16, 14, 14], FACES),
        part([2, 10, 2], [14, 12.5, 14], ['up'], '#in', glow)]})


state('brazen_bowl', {'variants': {'lit=false': {'model': bowl('brazen_bowl', 'brazen_bowl_coals', False)}, 'lit=true': {'model': bowl('brazen_bowl_lit', 'brazen_bowl_fire', True)}}})
named('brazen_bowl')
for b in ('sealed_heartwood', 'sealed_dead_heartwood', 'temple_veil', 'crypt_door', 'trial_lamp'): unmade(b)
names |= {'block.darktorch.temple_veil': 'Veil of the Temple', 'block.darktorch.trial_lamp': 'Lamp of the Door', 'biome.darktorch.tiferet': 'Tiferet, the Heart', 'relic.darktorch.floor.tiferet': 'Tiferet',
          'advancement.darktorch.heart': 'The Heart', 'advancement.darktorch.heart.description': 'Reach the middle of the Tree, where there is still a light on',
          'message.darktorch.tiferet.bowl': 'Cold coals. Light them, beat the angels, and a lamp is lit under the Heart.', 'message.darktorch.tiferet.bowl_dead': "The coals won't catch.", 'message.darktorch.tiferet.bowl_done': 'You have wrestled here already.',
          'message.darktorch.tiferet.bowl_thief': "The bowl won't light for a thief.", 'message.darktorch.tiferet.begins': 'They will not let you go until it is finished.',
          'message.darktorch.tiferet.won_1': 'They bless you. A lamp is lit over the door under the Heart. Two are dark.', 'message.darktorch.tiferet.won_2': 'They bless you. A second lamp is lit under the Heart. One is dark.',
          'message.darktorch.tiferet.won_3': 'They bless you. All three lamps are lit over the door under the Heart.', 'message.darktorch.tiferet.door_0': 'Shut. Its three lamps are dark. Each court in the city lights one.', 'message.darktorch.tiferet.door_1': 'Shut. One of the three lamps is lit.',
          'message.darktorch.tiferet.door_2': 'Shut. Two of the three lamps are lit.', 'message.darktorch.tiferet.door_dead': "It isn't locked. There is nobody left to lock it.", 'message.darktorch.tiferet.door_root': "Shut. It isn't yours to open.", 'message.darktorch.tiferet.door_open': 'The door is open. It will not stay open long.',
          'message.darktorch.tiferet.thief': 'Every statue in the city has turned its head. Thief.', 'message.darktorch.tiferet.court_chest': 'The angels are watching it. Light the bowl and wrestle them first.', 'entity.darktorch.malach': 'Malach', 'entity.darktorch.javelin': 'Javelin'}
for city in ('Bethel', 'Peniel', 'Mahanaim', 'Succoth', 'Shechem', 'Luz', 'Gilead', 'Mizpah', 'Beersheba', 'Haran'): names['city.darktorch.' + city.lower()] = city.upper()
write(D / 'loot_table/entities/malach.json', {'type': 'minecraft:entity', 'pools': [], 'random_sequence': NS + 'entities/malach'})

# ---- Netzach ----

for b in ('travertine', 'polished_travertine', 'travertine_bricks', 'chiseled_travertine'):
    cube(b, tool=pickaxe)
shaped('polished_travertine', NS + 'polished_travertine', 4, ['##', '##'], {'#': NS + 'travertine'})
shaped('travertine_bricks', NS + 'travertine_bricks', 4, ['##', '##'], {'#': NS + 'polished_travertine'})
for to in ('polished_travertine', 'travertine_bricks', 'chiseled_travertine'):
    cut('travertine', to)
family('travertine', 'travertine', pickaxe)
family('polished_travertine', 'polished_travertine', pickaxe, False, sources=('travertine',))
family('travertine_brick', 'travertine_bricks', pickaxe, sources=('travertine',))
for b, gives, n in (('travertine_copper_ore', 'minecraft:raw_copper', (3, 7)), ('travertine_emerald_ore', 'minecraft:emerald', (1, 2))):
    cube(b, tool=pickaxe)
    drops(b, {'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': NS + b, 'condition': SILK},
              {'type': 'minecraft:item', 'name': gives, 'modifier': [{'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': n[0], 'max': n[1]}}, *FORTUNE]}]}, False)
tag('block/needs_stone_tool', NS + 'travertine_copper_ore')
tag('block/needs_iron_tool', NS + 'travertine_emerald_ore')
cube('dry_moss')
cube('withered_soil', tool=shovel)
cube('bramble_hedge', tool=axe)
model('bramble_hedge', {'parent': MC + 'cube_all', 'render_type': 'minecraft:cutout', 'textures': {'all': TEX + 'bramble_hedge'}})
plant('dead_vine')
drops('dead_vine')
tag('block/climbable', NS + 'dead_vine')
tag('block/climbable', NS + 'well_rope')
tag('block/climbable', NS + 'light_ladder')
cube_of_black = model('well_dark', {'parent': MC + 'cube_all', 'textures': {'all': MC + 'black_concrete'}})
state('well_dark', {'variants': {'': {'model': cube_of_black}}})
item('well_dark', cube_of_black)
named('well_dark')
plant('briar')
drops('briar', {'type': 'minecraft:item', 'name': 'minecraft:stick'})
plant('dead_rose')
drops('dead_rose')
column('laurelwood_log', 'laurelwood_log', 'laurelwood_log_top', tool=axe)
column('stripped_laurelwood_log', 'stripped_laurelwood_log', 'stripped_laurelwood_log_top', tool=axe)
tag('block/logs', NS + 'stripped_laurelwood_log')
write(D / 'tags/item/laurelwood_logs.json', {'values': [NS + 'laurelwood_log', NS + 'stripped_laurelwood_log']})
wood('laurelwood')
m = NS + 'block/abyss/bronze_serpent'  # tools/draw_bronze_serpent.py
state('bronze_serpent', {'variants': {'': {'model': m}}})
item('bronze_serpent', m)
named('bronze_serpent', pickaxe)
drops('bronze_serpent')
shaped('bronze_serpent', NS + 'bronze_serpent', 1, ['CC', '/C', '/C'], {'C': 'minecraft:copper_ingot', '/': 'minecraft:stick'})
m = model('hanging_pomegranate', {'parent': MC + 'block', 'textures': {'particle': TEX + 'pomegranate_skin', 'skin': TEX + 'pomegranate_skin'}, 'elements': [
    {'from': [5, 7, 5], 'to': [11, 13, 11], 'faces': {f: {'uv': [2, 2, 8, 8], 'texture': '#skin'} for f in FACES}}, {'from': [6.5, 5.6, 6.5], 'to': [9.5, 7, 9.5], 'faces': {f: {'uv': [10, 10, 13, 12], 'texture': '#skin'} for f in FACES}},
    {'from': [7.6, 13, 7.6], 'to': [8.4, 16, 8.4], 'faces': {f: {'uv': [14, 0, 15, 3], 'texture': '#skin'} for f in FACES}}]})
state('hanging_pomegranate', {'variants': {'': {'model': m}}})
named('hanging_pomegranate', name='Pomegranate')
# What comes up where a body ends, the vine between the islands, and what's made of the grapes. The pictures are tools/draw_vintage.py's.
state('brief_green', {'variants': {f'kind={k}': {'model': model(f'brief_green_{k}', {'parent': MC + 'cross', 'render_type': MC + 'cutout', 'textures': {'cross': MC + t}})}
      for k, t in enumerate(('oak_sapling', 'lily_of_the_valley', 'wheat_stage3', 'azalea_plant'))}})
named('brief_green', name='Brief Green')
# The webs there: a sheet with nothing to it but its threads, seen from both sides. A little light of its own, or in Netzach's dark it can't be seen even close to.
def sheet(name, light):
    return model(name, {'parent': MC + 'block', 'ambientocclusion': False, 'textures': {'particle': TEX + name, 'web': {'sprite': TEX + name, 'force_translucent': True}},
                        'elements': [{'from': [0, 8, 0], 'to': [16, 8, 16], 'shade': False, 'light_emission': light, 'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#web'} for f in ('up', 'down')}}]})


m = [[{'model': sheet(name + end, light), 'y': turn, 'weight': weight} for end, weight in (('', 3), ('_1', 1), ('_2', 3)) for turn in (0, 90, 180, 270)] for name, light in (('strung_web', 4), ('strung_web_burning', 15))]
state('strung_web', {'variants': {f'fire={k}': m[k > 0] for k in range(10)}})
write(A / 'models/item/abyss/strung_web.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': TEX + 'strung_web'}})
item('strung_web', ITEM + 'strung_web')
named('strung_web', name='Strung Web')
m = model('vine_mat', {'parent': MC + 'cube_all', 'render_type': MC + 'cutout', 'textures': {'all': TEX + 'vine_mat'}})
state('vine_mat', {'variants': {'': [{'model': m}, {'model': m, 'y': 90}, {'model': m, 'y': 180}, {'model': m, 'x': 90}]}})
item('vine_mat', m)
named('vine_mat', axe, name='Knitted Vine')
drops('vine_mat', {'type': 'minecraft:item', 'name': NS + 'dead_vine'})


def tub(name, side, inside, y, high):
    """An open tub of boards on a floor, with something standing in it."""
    boards = [([0, 0, 0], [16, 2, 16]), ([0, 2, 0], [16, high, 2]), ([0, 2, 14], [16, high, 16]), ([0, 2, 2], [2, high, 14]), ([14, 2, 2], [16, high, 14])]
    def side_of(f, a, b):
        across = {'n': (16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]), 's': (a[0], 16 - b[1], b[0], 16 - a[1]), 'w': (a[2], 16 - b[1], b[2], 16 - a[1]), 'e': (16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1])}
        return list(across.get(f[0], (a[0], a[2], b[0], b[2])))

    parts = [{'from': a, 'to': b, 'faces': {f: {'uv': side_of(f, a, b), 'texture': '#side'} for f in FACES}} for a, b in boards]
    if inside:
        parts.append({'from': [2, 2, 2], 'to': [14, y, 14], 'faces': {'up': {'uv': [2, 2, 14, 14], 'texture': '#in'}}})
    return model(name, {'parent': MC + 'block', 'textures': {'particle': TEX + side, 'side': TEX + side, 'in': inside or TEX + side}, 'elements': parts})


press = [tub(f'wine_press_{n}', 'wine_press', TEX + ('grape_heap' if n < 4 else 'must_top') if n else None, (0, 5, 7, 10, 9, 8, 7)[n], 13) for n in range(7)]
state('wine_press', {'variants': {f'holds={n}': {'model': m} for n, m in enumerate(press)}})
vats = {(n, r): tub(f'wine_vat_{n}' + '_ripe' * r, 'wine_vat', TEX + ('wine_top' if r else 'must_top') if n else None, 3 + n * 3, 15) for n in range(4) for r in (0, 1)}
state('wine_vat', {'variants': {f'holds={n},ripe={str(bool(r)).lower()}': {'model': m} for (n, r), m in vats.items()}})
for b, m in (('wine_press', press[0]), ('wine_vat', vats[0, 0])):
    item(b, m)
    named(b, axe)
    drops(b)
shaped('wine_press', NS + 'wine_press', 1, ['# #', '###', '/ /'], {'#': NS + 'laurelwood_planks', '/': 'minecraft:stick'})
shaped('wine_vat', NS + 'wine_vat', 1, ['# #', 'C C', '###'], {'#': NS + 'laurelwood_planks', 'C': 'minecraft:copper_ingot'})
# Keter's way to an old trail's end (ScratchedPinion). The picture is tools/draw_scratched_pinion.py's.
flat('scratched_pinion', NS + 'item/abyss/scratched_pinion')
SCRATCHED = {'near': 'The scratches end close by, to the %s', 'walk': 'The trail on it runs to the %s', 'far': 'The trail on it runs a long way to the %s'}
names |= {'item.darktorch.scratched_pinion': 'Scratched Pinion', 'message.darktorch.scratched_pinion.elsewhere': "The scratches don't mean anything here",
          'message.darktorch.scratched_pinion.there': 'This is where the trail on it ended'}
names |= {f'message.darktorch.scratched_pinion.{k}{u}': v + w for k, v in SCRATCHED.items() for u, w in (('', ''), ('.up', ', and up'), ('.down', ', and down'))}
names |= {f'direction.darktorch.{w}': w for w in ('north', 'northeast', 'east', 'southeast', 'south', 'southwest', 'west', 'northwest')}
for i in ('grapes', 'must', 'wine'):
    flat(i, NS + 'item/abyss/' + i)
names |= {'item.darktorch.grapes': 'Grapes', 'item.darktorch.must': 'Must', 'item.darktorch.wine': 'Wine', 'effect.darktorch.drunk': 'Drunk'}
flat('pomegranate', NS + 'item/abyss/pomegranate')
names |= {'item.darktorch.pomegranate': 'Pomegranate', 'biome.darktorch.netzach': 'Netzach, the Dead Garden', 'relic.darktorch.floor.netzach': 'Netzach',
          'advancement.darktorch.dead_garden': 'The Dead Garden', 'advancement.darktorch.dead_garden.description': 'Come down inside the root, to where nothing stays dead'}

names |= {'effect.darktorch.bound_below': 'Bound Below', 'effect.darktorch.webbed': 'Webbed', 'effect.darktorch.fiery_bite': 'Fiery Bite', 'entity.darktorch.garden_queen': 'The Queen in the Garden', 'entity.darktorch.risen_player': 'Risen',
          'entity.darktorch.weaver_web': 'Web', 'entity.darktorch.locust_swarm': 'Locusts', 'message.darktorch.netzach.already_dead': 'It is already dead. Only fire will keep it down.', 'message.darktorch.netzach.swarm': 'Something is droning, a long way off.', 'message.darktorch.netzach.unkindness': 'You have left too many lying. Something has come for them.',
          'message.darktorch.queen.sit': 'Sit. They will not cross my hedge.', 'message.darktorch.queen.nobody': 'Nobody is following you. How strange that must feel.', 'message.darktorch.queen.one': 'One came with you. It is patient. So am I.',
          'message.darktorch.queen.came': '%s came with you. They are patient. So am I.', 'message.darktorch.queen.walking': "%1$s is walking, %2$s of here, or something is with %1$s's face.", 'message.darktorch.queen.only': 'It carries something there is only one of. It will not give it back.',
          'message.darktorch.queen.dies': 'Nothing here dies. I did try.', 'message.darktorch.queen.half': 'Half of me is always somewhere else. Forgive the half that is here.', 'message.darktorch.queen.planted': 'Plant something, if you like. It will not last, but good.',
          'message.darktorch.queen.eat': 'Eat, if you like. You know what it costs.', 'message.darktorch.queen.again': 'One a day. The tree is as tired as I am.', 'message.darktorch.queen.leaving': 'They are getting up.'}
for n, word in enumerate(('None', 'One', 'Two', 'Three', 'Four', 'Five', 'Six', 'Seven', 'Eight', 'Nine', 'Ten', 'Eleven', 'Twelve')):
    names['message.darktorch.queen.number.' + word.lower()] = word
for way in ('north', 'north_east', 'east', 'south_east', 'south', 'south_west', 'west', 'north_west'):
    names['message.darktorch.queen.way.' + way] = way.replace('_', ' and ')
write(D / 'tags/item/lit_torches.json', {'values': ['minecraft:torch', 'minecraft:soul_torch', 'minecraft:copper_torch']})
write(D / 'tags/item/burns_bodies.json', {'values': ['minecraft:flint_and_steel', 'minecraft:fire_charge', 'minecraft:torch', 'minecraft:soul_torch', 'minecraft:copper_torch']})
write(D / 'tags/item/ravens_follow.json', {'values': [{'id': NS + 'ravens_token', 'required': False}]})
write(D / 'tags/entity_type/stays_dead.json', {'values': [NS + e for e in ('raven', 'garden_queen', 'risen_player', 'hydra_head')]})

# ---- Yesod ----

for b in ('violet_rock', 'polished_violet_rock', 'violet_bricks'):
    cube(b, tool=pickaxe)
# The Moon's lit part shows a little in the dark.
marks = [model(f'crescent_violet_rock_{phase}', {'parent': MC + 'block', 'render_type': MC + 'cutout', 'textures': {'particle': TEX + 'polished_violet_rock', 'all': TEX + f'crescent_violet_rock_{phase}', 'glow': TEX + f'crescent_violet_rock_{phase}_glow'},
          'elements': [box('#all'), *([{**box('#glow'), 'light_emission': 6}] if phase != 4 else [])]}) for phase in range(8)]
state('crescent_violet_rock', {'variants': {f'phase={phase}': {'model': m} for phase, m in enumerate(marks)}})
item('crescent_violet_rock', marks[7])
named('crescent_violet_rock', pickaxe, 'Moon-Marked Violet Rock')
drops('crescent_violet_rock')
shaped('polished_violet_rock', NS + 'polished_violet_rock', 4, ['##', '##'], {'#': NS + 'violet_rock'})
shaped('violet_bricks', NS + 'violet_bricks', 4, ['##', '##'], {'#': NS + 'polished_violet_rock'})
for to in ('polished_violet_rock', 'violet_bricks', 'crescent_violet_rock'):
    cut('violet_rock', to)
family('violet_rock', 'violet_rock', pickaxe)
family('polished_violet_rock', 'polished_violet_rock', pickaxe, False, sources=('violet_rock',))
family('violet_brick', 'violet_bricks', pickaxe, sources=('violet_rock',))
state('sealed_violet_rock', {'variants': {'': {'model': TEX + 'violet_rock'}}})
named('sealed_violet_rock', name='Violet Rock')
for rock in ('crownstone', 'sagestone', 'nightstone', 'mercystone', 'wrathstone', 'travertine'):
    if rock != 'travertine':
        cube('chiseled_' + rock, tool=pickaxe)
        cut(rock, 'chiseled_' + rock)
    if rock != 'nightstone':
        column(rock + '_pillar', rock + '_pillar', rock + '_pillar_top', tool=pickaxe)
        cut(rock, rock + '_pillar')
for raw in ('packed_ash', 'crownstone', 'sagestone', 'scorched_sagestone', 'star_dust', 'nightstone', 'black_sand', 'gravesoil', 'seabed', 'marahstone', 'mercystone', 'dark_loam', 'dew_moss', 'wrathstone', 'cracked_wrathstone', 'wrath_grit', 'cinders', 'slag',
            'sun_moss', 'bethel_stone', 'travertine', 'dry_moss', 'withered_soil', 'violet_rock', 'violet_silt', 'moon_salt'): raw_ground(raw)
raw_ground('gilt_marble', 'gilt_marble_plain')
cube('violet_silt', tool=shovel)
cube('moon_salt', tool=shovel)
cube('whitewash', tool=pickaxe)
family('whitewash', 'whitewash', pickaxe, False)
shaped('whitewash', NS + 'whitewash', 8, ['###', '#S#', '###'], {'#': NS + 'violet_rock', 'S': NS + 'moon_salt'})
for b in ('horn', 'ivory'):
    column(b, b, b + '_top', tool=axe)
MOON = lambda **looks: {'type': NS + 'moon', **{k: {'model': m} for k, m in looks.items()}}
CUT = 'minecraft:cutout'
for stone, tops in (('moonstone', False), ('shadowstone', True)):
    looks = {}
    for look in ('solid', 'going', 'coming', 'gone'):
        name = stone if look == 'solid' else f'{stone}_{look}'
        t = {'particle': TEX + stone, 'all': TEX + name}
        els = [box('#all' if not (tops and look == 'solid') else {**{f: '#all' for f in FACES}, 'up': '#top'})]
        if tops and look == 'solid': t['top'] = TEX + 'shadowstone_top'
        if stone == 'moonstone' and look == 'going':
            t['glow'] = TEX + 'moonstone_going_glow'
            els.append(box('#glow', True))
        looks[look] = model(name, {'parent': MC + 'block', **({} if look == 'solid' else {'render_type': CUT}), 'textures': t, 'elements': els})
    if stone == 'moonstone':
        wet = model('moonstone_dew', {'parent': MC + 'block', 'render_type': CUT, 'textures': {'particle': TEX + stone, 'all': TEX + stone, 'glow': TEX + 'moondew_beads'}, 'elements': [box('#all'), box('#glow', True, ('up',))]})
        state(stone, {'variants': {'dew=false': MOON(**looks), 'dew=true': MOON(**{**looks, 'solid': wet})}})
    else:
        state(stone, {'variants': {'': MOON(**looks)}})
    item(stone, looks['solid'])
    named(stone, pickaxe)
    drops(stone)
for b, gives, n in (('moonstone_lapis_ore', 'minecraft:lapis_lazuli', (6, 12)), ('moonstone_diamond_ore', 'minecraft:diamond', (1, 2))):
    cube(b, tool=pickaxe)
    drops(b, {'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': NS + b, 'condition': SILK},
              {'type': 'minecraft:item', 'name': gives, 'modifier': [{'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': n[0], 'max': n[1]}}, *FORTUNE]}]}, False)
tag('block/needs_stone_tool', NS + 'moonstone_lapis_ore')
tag('block/needs_iron_tool', NS + 'moonstone_diamond_ore')
plant('moon_wheat')
drops('moon_wheat', {'type': 'minecraft:item', 'name': 'minecraft:wheat'})
dials = {}
for phase in range(8):
    dials[f'phase={phase}'] = {'model': model(f'moon_dial_{phase}', {'parent': MC + 'block', 'textures': {'particle': TEX + 'polished_violet_rock', 'side': TEX + 'polished_violet_rock', 'top': TEX + f'moon_dial_{phase}'}, 'elements': [
        {'from': [3, 0, 3], 'to': [13, 10, 13], 'faces': {f: {'texture': '#side'} for f in FACES if f != 'up'}}, {'from': [0, 10, 0], 'to': [16, 14, 16], 'faces': {f: {'texture': '#top' if f == 'up' else '#side'} for f in FACES}}]})}
state('moon_dial', {'variants': dials})
item('moon_dial', MOD + 'moon_dial_0')
named('moon_dial', pickaxe)
drops('moon_dial')
m = model('dream_cot', {'parent': MC + 'block', 'textures': {'particle': TEX + 'dream_cot', 'cloth': TEX + 'dream_cot', 'leg': TEX + 'horn'}, 'elements': [
    {'from': [1, 5, 0], 'to': [15, 8, 16], 'faces': {f: {'texture': '#cloth'} for f in FACES}},
    *({'from': [x, 0, z], 'to': [x + 2, 8.6, z + 2], 'faces': {f: {'texture': '#leg'} for f in FACES}} for x in (0, 14) for z in (0, 14))]})
state('dream_cot', {'variants': {'axis=z': {'model': m}, 'axis=x': {'model': m, 'y': 90}}})
item('dream_cot', m)
named('dream_cot', axe)
drops('dream_cot')
cube('hermit_crab_shell', tool=pickaxe, name='Hermit Crab')
drops('hermit_crab_shell', {'type': 'minecraft:item', 'name': NS + 'violet_rock'})
for lit in ('', '_lit'):
    faces = lambda uv: {f: {'texture': '#all', 'uv': uv} for f in FACES}
    model('dew_lantern' + lit, {'parent': MC + 'block', 'textures': {'particle': TEX + 'dew_lantern', 'all': TEX + 'dew_lantern' + lit}, 'elements': [
        {'from': [4, 0, 4], 'to': [12, 8, 12], 'faces': faces([0, 0, 16, 16])},
        {'from': [5.5, 8, 5.5], 'to': [10.5, 9.5, 10.5], 'faces': faces([0, 0, 16, 1.5])},
        {'from': [7, 9.5, 7], 'to': [9, 11, 9], 'faces': faces([0, 0, 2, 2])}]})
state('dew_lantern', {'variants': {'lit=false': {'model': NS + 'block/abyss/dew_lantern'}, 'lit=true': {'model': NS + 'block/abyss/dew_lantern_lit'}}})
item('dew_lantern', NS + 'block/abyss/dew_lantern')
named('dew_lantern', pickaxe)
drops('dew_lantern')
shaped('dew_lantern', NS + 'dew_lantern', 1, ['aga', 'gbg', 'aaa'], {'a': NS + 'violet_rock', 'g': 'minecraft:glass_pane', 'b': 'minecraft:glass_bottle'})
flat('moondew', NS + 'item/abyss/moondew')
flat('country_apron', NS + 'item/abyss/country_apron')
flat('dulcineas_favour', NS + 'item/abyss/dulcineas_favour')
names |= {'entity.darktorch.dulcinea': 'Country Girl', 'item.darktorch.country_apron': 'A Good Apron', 'item.darktorch.country_apron.stitches': '%s stitches in it, and room for %s', 'item.darktorch.dulcineas_favour': "Dulcinea's Favour",
          'message.darktorch.dulcinea.sieve': 'Mind the sieve.', 'message.darktorch.dulcinea.obols': "Six obols. I'll give you my apron for them, and it's a good apron.", 'message.darktorch.dulcinea.terrible': "You look terrible. Someone's been at you.",
          'message.darktorch.dulcinea.still': "Still here? I've work.", 'message.darktorch.dulcinea.count': 'You kept count. Nobody keeps count.', 'message.darktorch.dulcinea.last': 'Somewhere, somebody has put down a sieve.'}
write(D / 'damage_type/echo.json', {'exhaustion': 0.1, 'message_id': 'darktorch.echo', 'scaling': 'never'})
names |= {'death.attack.darktorch.echo': '%1$s was hit twice', 'death.attack.darktorch.echo.player': '%1$s was hit twice by %2$s'}
for t in ('no_knockback', 'bypasses_cooldown'):
    write(RES / f'data/minecraft/tags/damage_type/{t}.json', {'values': [NS + 'echo']})
write(D / 'damage_type/leviathan.json', {'exhaustion': 0, 'message_id': 'darktorch.leviathan', 'scaling': 'never'})
names |= {'item.darktorch.moondew': 'Moondew', 'death.attack.darktorch.leviathan': '%1$s stayed too long under the tide', 'death.attack.darktorch.leviathan.player': '%1$s stayed too long under the tide',
          'message.darktorch.yesod.leviathan': 'Something vast has noticed you. Get out of the tide.', 'message.darktorch.cot.nothing': 'You close your eyes, and nothing comes.', 'message.darktorch.cot.restless': 'You can\'t settle out here. Only a camp or a dream temple is quiet enough.', 'message.darktorch.yesod.lifted': 'The Pit is gone. You are not.', 'message.darktorch.cot.dreamt': "You won't dream again until the Moon turns."}
names |= {'biome.darktorch.yesod': "Yesod, the Moon's Country", 'relic.darktorch.floor.yesod': 'Yesod', 'relic.darktorch.floor.hod': 'Hod',
          'advancement.darktorch.moons_country': "The Moon's Country", 'advancement.darktorch.moons_country.description': 'Come out of the last cloud, under a Moon'}

# ---- Hod ----

wood('hallwood', log='hallwood_post')
column('hallwood_post', 'hallwood_post', 'hallwood_post_top', tool=axe)
write(D / 'tags/item/hallwood_logs.json', {'values': [NS + 'hallwood_post']})
cube('hall_plaster', tool=pickaxe)
cube('hall_ceiling', tool=axe)


def capped(block, bottom, tool, top=None):
    """A block with something else on its underside, and on top if that's given."""
    m = model(block, {'parent': MC + 'cube_bottom_top', 'textures': {'top': TEX + (top or block), 'side': TEX + block, 'bottom': TEX + bottom}})
    state(block, {'variants': {'': {'model': m}}})
    item(block, m)
    named(block, tool)
    drops(block)


# A storey's floor is the ceiling of the one below.
capped('hall_parquet', 'hall_ceiling', axe)
capped('hall_flagstone', 'hall_ceiling', pickaxe)
for b in ('hall_wainscot', 'archive_shelf', 'archive_shelf_worn', 'archive_shelf_empty', 'card_drawers', 'pigeonholes'): capped(b, 'hallwood_planks', axe, 'hallwood_planks')
capped('scroll_niches', 'hall_flagstone', pickaxe, 'hall_flagstone')
capped('charred_shelf', 'charred_hallwood', axe, 'charred_hallwood')
cube('charred_hallwood', tool=axe)
for b in ('lead_sheet', 'lead_door_leaf'): cube(b, tool=pickaxe)
# A vault's walls and door: the same lead, but nothing short of a slip gets through it.
state('vault_lead', {'variants': {'leaf=false': {'model': TEX + 'lead_sheet'}, 'leaf=true': {'model': TEX + 'lead_door_leaf'}}})
item('vault_lead', TEX + 'lead_sheet')
named('vault_lead', pickaxe, name='Vault Lead')
state('vault_door', {'variants': {'slot=false': {'model': TEX + 'lead_door_leaf'}, 'slot=true': {'model': model('vault_door_slot', {'parent': MC + 'cube_all', 'textures': {'all': TEX + 'vault_door_slot'}})}}})
item('vault_door', TEX + 'vault_door_slot')
named('vault_door', pickaxe, name='Vault Door')
flat('vault_slip', NS + 'item/abyss/vault_slip')
cube('hall_lamp', glow='hall_lamp_glow', tool=pickaxe)
cube('dull_hall_lamp', 'hall_lamp', tool=pickaxe)
shaped('hall_parquet', NS + 'hall_parquet', 4, ['##', '##'], {'#': NS + 'hallwood_planks'})
tube = {'from': [0, 4, 4], 'to': [16, 12, 12], 'faces': {f: {'uv': [0, 4, 16, 12] if f not in ('west', 'east') else [6, 4, 14, 12], 'texture': '#all', **({'cullface': f} if f in ('west', 'east') else {})} for f in FACES}}
m = model('hall_brass', {'parent': MC + 'block', 'textures': {'particle': TEX + 'hall_brass', 'all': TEX + 'hall_brass'}, 'elements': [tube]})
stand = {**tube, 'from': [4, 0, 4], 'to': [12, 16, 12], 'faces': {f: {'uv': [6, 4, 14, 12], 'texture': '#all', 'cullface': f} if f in ('up', 'down') else {'uv': [0, 4, 16, 12], 'texture': '#all', 'rotation': 90} for f in FACES}}
up = model('hall_brass_upright', {'parent': MC + 'block', 'textures': {'particle': TEX + 'hall_brass', 'all': TEX + 'hall_brass'}, 'elements': [stand]})
state('hall_brass', {'variants': {'axis=x': {'model': m}, 'axis=y': {'model': up}, 'axis=z': {'model': m, 'y': 90}}})
item('hall_brass', m)
named('hall_brass', pickaxe)
drops('hall_brass')
fence('hall_brass_rail', 'hall_brass', 'hallwood_planks')
(D / 'recipe/abyss/hall_brass_rail.json').unlink(missing_ok=True)
for lit in (True, False):
    b = 'reading_lamp' + ('' if lit else '_off')
    piece = lambda a, c, tex, uv, **k: {'from': a, 'to': c, 'faces': {f: {'uv': uv, 'texture': tex} for f in FACES}, **k}
    model(b, {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'hall_brass', 'brass': TEX + 'hall_brass', 'lamp': TEX + 'hall_lamp', 'glow': TEX + 'hall_lamp_glow'}, 'elements': [
        piece([5, 0, 5], [11, 1, 11], '#brass', [2, 5, 8, 11]), piece([7.25, 1, 7.25], [8.75, 5, 8.75], '#brass', [6, 4, 8, 12]), piece([5, 5, 5], [11, 10, 11], '#lamp', [3, 3, 13, 13]),
        *([piece([4.99, 4.99, 4.99], [11.01, 10.01, 11.01], '#glow', [3, 3, 13, 13], light_emission=15, shade=False)] if lit else [])]})
state('reading_lamp', {'variants': {'lit=true': {'model': MOD + 'reading_lamp'}, 'lit=false': {'model': MOD + 'reading_lamp_off'}}})
item('reading_lamp', MOD + 'reading_lamp')
named('reading_lamp')
drops('reading_lamp')
m = model('shelfmark', {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'shelfmark', 'all': TEX + 'shelfmark'}, 'elements': [{'from': [0, 0, 15.5], 'to': [16, 16, 15.5], 'faces': {'north': {'uv': [0, 0, 16, 16], 'texture': '#all'}}}]})
state('shelfmark', {'variants': {f'facing={f}': {'model': m, 'y': y} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
flat('shelfmark', TEX + 'shelfmark')
named('shelfmark')
drops('shelfmark')
side = lambda uv: {f: {'uv': uv, 'texture': '#wood'} for f in FACES}
slope = {'rotation': {'angle': -22.5, 'axis': 'x', 'origin': [8, 8, 8]}}
m = model('your_book', {'parent': MC + 'block', 'textures': {'particle': TEX + 'hallwood_planks', 'wood': TEX + 'hallwood_planks', 'brass': TEX + 'hall_brass', 'pages': TEX + 'your_book_pages'}, 'elements': [
    {'from': [1, 0, 1], 'to': [15, 2, 15], 'faces': side([1, 1, 15, 15])}, {'from': [5, 2, 5], 'to': [11, 13, 11], 'faces': side([5, 2, 11, 13])},
    {'from': [4.5, 2, 4.5], 'to': [11.5, 3.5, 11.5], 'faces': {f: {'uv': [2, 5, 9, 7], 'texture': '#brass'} for f in FACES}},
    {'from': [0.5, 13, 3], 'to': [15.5, 15, 16], 'faces': side([0, 2, 15, 15]), **slope},
    {'from': [1.5, 15, 4.5], 'to': [14.5, 15.4, 15], 'faces': {f: {'uv': [0, 13, 16, 15], 'texture': '#pages'} for f in FACES}, **slope},
    {'from': [2, 15.4, 5], 'to': [14, 16.2, 14.5], 'faces': {**{f: {'uv': [0, 11, 16, 12], 'texture': '#pages'} for f in FACES}, 'up': {'uv': [0, 0, 16, 13], 'rotation': 180, 'texture': '#pages'}}, **slope}]})
state('your_book', {'variants': {f'facing={f}': {'model': m, 'y': y} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
flat('your_book', 'minecraft:item/written_book')
named('your_book')
m = model('loose_paper', {'parent': MC + 'block', 'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'loose_paper', 'all': TEX + 'loose_paper'}, 'elements': [{'from': [0, 0.25, 0], 'to': [16, 0.25, 16], 'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#all'} for f in ('up', 'down')}}]})
state('loose_paper', {'variants': {'': [{'model': m, 'y': y} for y in (0, 90, 180, 270)]}})
flat('loose_paper', TEX + 'loose_paper')
named('loose_paper')
drops('loose_paper', {'type': 'minecraft:item', 'name': 'minecraft:paper'})
names |= {'biome.darktorch.hod': 'Hod, the Halls', 'relic.darktorch.floor.hod': 'Hod'}


# ---- Malkuth ----

KINGDOM = ('kingdomstone', 'polished_kingdomstone', 'kingdomstone_bricks', 'cracked_kingdomstone_bricks', 'chiseled_kingdomstone')
for b in KINGDOM: cube(b, tool=pickaxe)
shaped('polished_kingdomstone', NS + 'polished_kingdomstone', 4, ['##', '##'], {'#': NS + 'kingdomstone'})
shaped('kingdomstone_bricks', NS + 'kingdomstone_bricks', 4, ['##', '##'], {'#': NS + 'polished_kingdomstone'})
smelt('kingdomstone_bricks', 'cracked_kingdomstone_bricks')
for to in ('polished_kingdomstone', 'kingdomstone_bricks', 'chiseled_kingdomstone'): cut('kingdomstone', to)
family('kingdomstone', 'kingdomstone', pickaxe)
family('polished_kingdomstone', 'polished_kingdomstone', pickaxe, False, sources=('kingdomstone',))
family('kingdomstone_brick', 'kingdomstone_bricks', pickaxe, sources=('kingdomstone',))
raw_ground('sealed_kingdomstone', turns=QUARTERS, of='kingdomstone')
named('sealed_kingdomstone', name='Kingdomstone')
for b, gives, n in (('kingdomstone_iron_ore', 'minecraft:raw_iron', (2, 5)), ('kingdomstone_gold_ore', 'minecraft:raw_gold', (2, 5)), ('kingdomstone_diamond_ore', 'minecraft:diamond', (1, 3))):
    cube(b, tool=pickaxe)
    drops(b, {'type': 'minecraft:alternatives', 'children': [{'type': 'minecraft:item', 'name': NS + b, 'condition': SILK},
              {'type': 'minecraft:item', 'name': gives, 'modifier': [{'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': n[0], 'max': n[1]}}, *FORTUNE]}]}, False)
tag('block/needs_stone_tool', NS + 'kingdomstone_iron_ore')
tag('block/needs_iron_tool', NS + 'kingdomstone_gold_ore', NS + 'kingdomstone_diamond_ore')
raw_ground('kingdomstone', turns=QUARTERS)
for b in ('black_earth', 'russet_sand', 'fen_mud', 'fen_moss'):
    cube(b, tool=shovel)
    raw_ground(b, turns=QUARTERS)
for b in ('russet_rock', 'citrine_rock'):
    cube(b, tool=pickaxe)
    raw_ground(b)
m = model('citrine_turf', {'parent': MC + 'cube_bottom_top', 'textures': {'top': TEX + 'citrine_turf', 'side': TEX + 'citrine_turf_side', 'bottom': TEX + 'citrine_rock'}})
state('citrine_turf', {'variants': {'': {'model': m}}})
item('citrine_turf', m)
named('citrine_turf', shovel)
drops('citrine_turf')
for b in ('pitch', 'burning_pitch'):
    top = {f: '#top' for f in ('up', 'down')} | {f: '#side' for f in ('north', 'south', 'west', 'east')}
    hot = b == 'burning_pitch'
    m = model(b, {'parent': MC + 'block', **({'render_type': 'minecraft:cutout'} if hot else {}), 'textures': {'particle': TEX + b, 'top': TEX + b, 'side': TEX + b, **({'glow': TEX + 'burning_pitch_glow'} if hot else {})}, 'elements': [box(top), *([box('#glow', True, ('up',))] if hot else [])]})
    state(b, {'variants': {f'facing={f}': {'model': m, 'y': y} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
    item(b, m)
    named(b)
column('olive_log', 'olive_log', 'olive_log_top', tool=axe)
write(D / 'tags/item/olive_logs.json', {'values': [NS + 'olive_log']})
wood('olive')
cube('olive_leaves')
model('olive_leaves', {'parent': MC + 'cube_all', 'render_type': 'minecraft:cutout', 'textures': {'all': TEX + 'olive_leaves'}})
for b in ('edom_thorn', 'edom_nettle', 'fen_reeds', 'citrine_grass', 'russet_bone_grass'): plant(b)
drops('edom_thorn', {'type': 'minecraft:item', 'name': 'minecraft:stick'})
cube('fire_temple_brick', tool=pickaxe)
cube('fire_temple_plaster', tool=pickaxe)
cube('fire_temple_plaster_sooty', tool=pickaxe, name='Sooty Fire Temple Plaster')
family('fire_temple_brick', 'fire_temple_brick', pickaxe)
flame = lambda x0, z0, x1, z1: {'from': [x0, 11, z0], 'to': [x1, 27, z1], 'shade': False, 'light_emission': 15, 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45},
                                'faces': {f: {'texture': '#fire', 'uv': [0, 0, 16, 16]} for f in (('north', 'south') if x0 != x1 else ('west', 'east'))}}
m = model('fire_bowl', {'parent': MC + 'block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'fire_bowl', 'side': TEX + 'fire_bowl', 'top': TEX + 'fire_bowl_top', 'fire': 'minecraft:block/fire_0'}, 'elements': [
    {'from': [4, 0, 4], 'to': [12, 4, 12], 'faces': {f: {'texture': '#side'} for f in FACES}},
    {'from': [1, 4, 1], 'to': [15, 12, 15], 'faces': {f: {'texture': '#side'} for f in FACES if f != 'up'} | {'up': {'texture': '#top', 'uv': [1, 1, 15, 15]}}},
    flame(0, 8, 16, 8), flame(8, 0, 8, 16)]})
state('fire_bowl', {'variants': {'': {'model': m}}})
item('fire_bowl', m)
named('fire_bowl')
m = model('offering_stone', {'parent': MC + 'cube_column', 'textures': {'side': TEX + 'offering_stone', 'end': TEX + 'offering_stone_top'}})
state('offering_stone', {'variants': {'': {'model': m}}})
item('offering_stone', m)
named('offering_stone')
for b in ('clean_marble', 'clean_marble_trim', 'shut_door_frame'): cube(b, drop=False)
# The carving on the shut door, 3 blocks by 6, the same way round from behind.
door = {}
for piece in range(18):
    back = piece // 3 * 3 + 2 - piece % 3
    m = model(f'shut_door_leaf_{piece}', {'parent': MC + 'cube', 'textures': {'particle': TEX + 'shut_door_frame', 'north': TEX + f'shut_door_leaf_{piece}', 'south': TEX + f'shut_door_leaf_{back}', **{f: TEX + 'shut_door_frame' for f in ('up', 'down', 'east', 'west')}}})
    for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)): door[f'facing={f},part={piece}'] = {'model': m, 'y': y}
state('shut_door_leaf', {'variants': door})
item('shut_door_leaf', TEX + 'shut_door_leaf_7')
named('shut_door_leaf')
state('spent_torch', {'variants': {'': {'model': model('spent_torch', {'parent': MC + 'template_torch', 'render_type': 'minecraft:cutout', 'textures': {'torch': TEX + 'spent_torch'}})}}})
named('spent_torch')
drops('spent_torch', {'type': 'minecraft:item', 'name': 'minecraft:stick'})
state('carried_light', {'variants': {'': {'model': model('carried_light', {'textures': {'particle': TEX + 'kingdomstone'}})}}})
named('carried_light', name='Light')
# ---- Paradise ----

cube('garden_loam', tool=shovel)
raw_ground('garden_loam')
m = model('garden_turf', {'parent': MC + 'cube_bottom_top', 'textures': {'top': TEX + 'garden_turf', 'side': TEX + 'garden_turf_side', 'bottom': TEX + 'garden_loam'}})
state('garden_turf', {'variants': {'': [{'model': m, **({'y': y} if y else {})} for y in QUARTERS]}})
item('garden_turf', m)
named('garden_turf', shovel)
drops('garden_turf')
cube('gold_sand', tool=shovel)
raw_ground('gold_sand', turns=QUARTERS)
# The very same surface as water has, at the same height, over marble you can see through it.
wet = {'from': [0, 14.2, 0], 'to': [16, 14.2, 16], 'faces': {'up': {'uv': [0, 0, 16, 16], 'texture': '#water', 'tintindex': 0}}}
bed = {'from': [0, 0, 0], 'to': [16, 6, 16], 'faces': {'up': {'uv': [0, 0, 16, 16], 'texture': '#bed'}, 'down': {'texture': '#bed', 'cullface': 'down'}, **{f: {'uv': [0, 10, 16, 16], 'texture': '#bed', 'cullface': f} for f in ('north', 'south', 'east', 'west')}}}
# Laid deep, only the top one has the surface and only the lowest the bed.
def clear_marble(name, elements):
    return model(name, {'parent': MC + 'block', 'render_type': 'minecraft:translucent', 'textures': {'particle': TEX + 'clear_marble', 'bed': TEX + 'polished_palace_marble', 'water': {'sprite': MC + 'water_still', 'force_translucent': True}}, 'elements': elements})
state('clear_marble', {'variants': {
    'up=false,down=false': {'model': clear_marble('clear_marble', [bed, wet])}, 'up=false,down=true': {'model': clear_marble('clear_marble_top', [wet])},
    'up=true,down=false': {'model': clear_marble('clear_marble_bed', [bed])}, 'up=true,down=true': {'model': clear_marble('clear_marble_middle', [])}}})
flat('clear_marble', TEX + 'clear_marble')
named('clear_marble', pickaxe)
drops('clear_marble')
# It shines a little less than it seems to.
for b in ('spring_eye',):
    m = model(b, {'parent': MC + 'block', 'textures': {'particle': TEX + b, 'all': TEX + b}, 'elements': [box('#all', True)]})
    state(b, {'variants': {'': {'model': m}}})
    item(b, m)
    named(b)
plant('first_shoot', name='Old Sapling')
drops('first_shoot', {'type': 'minecraft:item', 'name': 'minecraft:stick'})
state('garden_fruit', {'variants': {f'sort={n}': {'model': model(f'garden_fruit_{c}', {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + f'garden_fruit_{c}', 'cross': TEX + f'garden_fruit_{c}'}, 'elements': cross()})} for n, c in enumerate(('red', 'yellow', 'fig'))}})
named('garden_fruit', name='Fruit')
m = model('garden_hive', {'parent': MC + 'orientable', 'textures': {'top': TEX + 'garden_hive_side', 'side': TEX + 'garden_hive_side', 'front': TEX + 'garden_hive_front'}})
state('garden_hive', {'variants': {f'facing={f}': {'model': m, **({'y': y} if y else {})} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
item('garden_hive', m)
named('garden_hive', axe, name='Full Hive')
drops('garden_hive')
pane = {'from': [0, 0, 7], 'to': [16, 16, 9], 'light_emission': 15, 'shade': False, 'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#all'} for f in ('north', 'south')}}
m = model('garden_light', {'ambientocclusion': False, 'textures': {'particle': TEX + 'garden_light', 'all': TEX + 'garden_light'}, 'elements': [pane]})
state('garden_light', {'variants': {'axis=z': {'model': m}, 'axis=x': {'model': m, 'y': 90}}})
named('garden_light', name='The Way Out')

names |= {'biome.darktorch.malkuth': 'Malkuth, the Kingdom', 'relic.darktorch.floor.malkuth': 'Malkuth'}

EPITAPHS = ['Gone down.', 'She said she would be back by supper.', 'Here lies the lamp-bearer. The lamp was not found.', 'He counted the stars and lost count.', 'Rest. It is allowed here.',
            'A mother. A daughter. A mother.', 'He asked what was at the bottom.', 'Two coins, paid.', 'Nobody knew his name, so we gave him this stone instead.', 'Loved. Late, but loved.',
            'She went ahead to look.', 'The rope was long enough. The knot was not.', 'He would not take the wings off.', 'Do not wake him. He walked a long way.', 'Remembered by the one who cut this.',
            'It was dark, and then it was not.', 'They fell together, so they lie together.', 'He told us it was only water.', 'The seventh to try.', 'Still here.', 'Her hands were always cold.',
            'We dug this one for a stranger.', 'Out of his depth.', 'He heard someone weeping, and went to help.', 'Leave him his coins.', 'She sat down for a moment.', 'Unfinished', 'The rain never came, but the flowers did.']
for n, text in enumerate(EPITAPHS):
    names[f'epitaph.darktorch.{n}'] = text
names['message.darktorch.daat'] = 'The bark will hold you.'
names['message.darktorch.mourner'] = 'She says nothing. She is watching your hands.'
names['epitaph.darktorch.blank'] = 'Nothing is carved here yet.'
names['epitaph.darktorch.player'] = '%s, who died in %s'


# ---- Voices ----

# The creatures of Netzach and Yesod use the game's own recordings, under their own names.
VOICES = {
    'bramble_husk.ambient': ('entity.husk.ambient', 'Bramble Husk groans'),
    'bramble_husk.hurt': ('entity.husk.hurt', 'Bramble Husk hurts'),
    'bramble_husk.death': ('entity.husk.death', 'Bramble Husk falls'),
    'hollow.ambient': ('entity.zombie.ambient', 'Hollow groans'),
    'hollow.hurt': ('entity.zombie.hurt', 'Hollow hurts'),
    'hollow.death': ('entity.zombie.death', 'Hollow falls'),
    'blossom_skull.ambient': ('entity.bogged.ambient', 'Blossom Skull rattles'),
    'blossom_skull.hurt': ('entity.bogged.hurt', 'Blossom Skull hurts'),
    'blossom_skull.death': ('entity.bogged.death', 'Blossom Skull falls'),
    'canopy_weaver.ambient': ('entity.spider.ambient', 'Canopy Weaver hisses'),
    'canopy_weaver.hurt': ('entity.spider.hurt', 'Canopy Weaver hurts'),
    'canopy_weaver.death': ('entity.spider.death', 'Canopy Weaver falls'),
    'fiery_serpent.ambient': ('entity.silverfish.ambient', 'Fiery Serpent hisses'),
    'fiery_serpent.hurt': ('entity.silverfish.hurt', 'Fiery Serpent hurts'),
    'fiery_serpent.death': ('entity.silverfish.death', 'Fiery Serpent falls'),
    'fiery_serpent.strike': ('entity.baby_cat.hiss', 'Fiery Serpent strikes'),
    'hedge_mimic.wake': ('entity.creaking.activate', 'Something wakes'),
    'hedge_mimic.strike': ('entity.evoker_fangs.attack', 'Something bites'),
    'hedge_mimic.ambient': ('entity.creaking.ambient', 'Something creaks'),
    'hedge_mimic.death': ('entity.creaking.death', 'Something falls apart'),
    'raven.cry': ('entity.parrot.imitate.phantom', 'Raven cries'),
    'raven.hurt': ('entity.parrot.hurt', 'Raven hurts'),
    'raven.death': ('entity.parrot.death', 'Raven falls'),
    'hermit_crab.hurt': ('entity.turtle.hurt', 'Hermit Crab hurts'),
    'hermit_crab.death': ('entity.turtle.death', 'Hermit Crab dies'),
    'moon_hare.ambient': ('entity.rabbit.ambient', 'Moon Hare squeaks'),
    'moon_hare.hurt': ('entity.rabbit.hurt', 'Moon Hare hurts'),
    'moon_hare.death': ('entity.rabbit.death', 'Moon Hare dies'),
    'moon_hare.strike': ('entity.rabbit.attack', 'Moon Hare kicks'),
    'tide_eel.leap': ('entity.dolphin.jump', 'Tide Eel leaps'),
    'tide_eel.strike': ('entity.phantom.bite', 'Tide Eel bites'),
    'tide_eel.hurt': ('entity.guardian.hurt', 'Tide Eel hurts'),
    'tide_eel.death': ('entity.guardian.death', 'Tide Eel dies'),
    'mare.ambient': ('entity.vex.ambient', 'Mare murmurs'),
    'mare.strike': ('entity.vex.charge', 'Mare shrieks'),
    'mare.hurt': ('entity.vex.hurt', 'Mare hurts'),
    'mare.death': ('entity.vex.death', 'Mare dies'),
    'pale_enderman.ambient': ('entity.enderman.ambient', 'Pale Enderman vwoops'),
    'pale_enderman.scream': ('entity.enderman.scream', 'Pale Enderman cries out'),
    'pale_enderman.hurt': ('entity.enderman.hurt', 'Pale Enderman hurts'),
    'pale_enderman.death': ('entity.enderman.death', 'Pale Enderman dies'),
    'leviathan.near': ('entity.elder_guardian.ambient', 'Something vast moves below'),
    'leviathan.strike': ('entity.ravager.roar', 'Leviathan roars'),
    'heart.beats': ('entity.warden.heartbeat', 'A great heart beats'),
    'doorkeeper.bell': ('block.bell.use', 'Bell tolls'),
    'doorkeeper.keys': ('block.chain.step', 'Keys chink'),
    'doorkeeper.hiss': ('block.fire.ambient', 'Lantern hisses'),
    'doorkeeper.found': ('block.bell.resonate', 'Doorkeeper has found somebody'),
    'doorkeeper.moths': ('block.amethyst_block.chime', 'Moths ring'),
    'doorkeeper.chain': ('block.chain.fall', 'Lantern swings down'),
    'doorkeeper.blow': ('item.mace.smash_ground', 'Staff strikes'),
    'doorkeeper.shutter': ('block.iron_trapdoor.close', 'Shutter clicks'),
    'doorkeeper.flash': ('block.beacon.activate', 'Lantern flashes'),
    'doorkeeper.ring': ('block.bell.resonate', 'Ears ring'),
    'doorkeeper.lamp': ('block.candle.extinguish', 'Lamp goes out'),
    'doorkeeper.lamps': ('block.fire.extinguish', 'Lamps go out'),
    'doorkeeper.latch': ('block.iron_door.open', 'Latch lifts'),
    'doorkeeper.hinge': ('block.wooden_door.open', 'Door opens'),
    'doorkeeper.unfold': ('entity.iron_golem.step', 'Doorkeeper unfolds'),
    'doorkeeper.door_blow': ('item.mace.smash_ground_heavy', 'Staff comes down'),
    'doorkeeper.turns': ('block.anvil.land', 'Light turns a blow'),
    'doorkeeper.breaks': ('block.glass.break', 'Lantern shatters'),
    'wood_king.stirs': ('block.azalea_leaves.step', 'Low branch stirs'),
    'wood_king.branch': ('block.azalea.break', 'Branch snaps'),
    'wood_king.spear': ('item.trident.riptide_1', 'Spear is drawn from a tree'),
    'wood_king.spear_lands': ('item.trident.hit_ground', 'Spear stands in the ground'),
    'wood_king.draws': ('item.armor.equip_iron', 'Sword is drawn'),
    'wood_king.foot': ('block.rooted_dirt.step', 'Foot scrapes'),
    'wood_king.lunge': ('item.trident.throw', 'Sword thrusts'),
    'wood_king.ring': ('block.amethyst_block.resonate', 'Blade rings'),
    'wood_king.breath': ('entity.player.breath', 'Sharp breath'),
    'wood_king.cut': ('entity.player.attack.sweep', 'Sword comes down'),
    'wood_king.guards': ('item.shield.block', 'Sword turns a blow'),
    'wood_king.broken': ('item.shield.break', 'Guard is broken'),
    'wood_king.throws': ('item.trident.throw', 'Spear flies'),
    'wood_king.wreath': ('block.beacon.power_select', 'Wreath glows'),
    'wood_king.leaves': ('block.azalea_leaves.fall', 'Leaves fall'),
    'wood_king.waits': ('item.trident.hit_ground', 'The King plants his blade and waits'),
    'wood_king.knock': ('entity.player.attack.knockback', 'Pommel strikes'),
    'wood_king.yields': ('item.armor.equip_leather', 'King kneels'),
    'wood_king.hurt': ('entity.player.hurt', 'King hurts'),
    'disputers.murmur': ('entity.evoker.ambient', 'Disputers murmur'),
    'disputers.hush': ('block.beacon.deactivate', 'Everything goes quiet'),
    'disputers.enough': ('entity.evoker.prepare_attack', 'Disputer: Enough'),
    'disputers.speak': ('entity.vindicator.ambient', 'Disputer speaks'),
    'disputers.see': ('entity.evoker.celebrate', 'Disputer: You see?'),
    'disputers.breath': ('entity.vindicator.hurt', 'His brother gasps'),
    'disputers.kneels': ('item.armor.equip_netherite', 'Disputer strains to rise'),
    'disputers.crown': ('block.bell.use', 'Crown falls'),
    'disputers.tear': ('block.deepslate.break', 'Floor gives way'),
    'disputers.hurt': ('entity.vindicator.hurt', 'Disputer hurts'),
    'scales.light': ('block.beacon.activate', 'Scales light up'),
    'scales.creak': ('block.iron_door.close', 'Beam creaks'),
    'scales.click': ('block.piston.extend', 'Chain ratchets'),
    'scales.fall': ('item.mace.smash_ground_heavy', 'Pan strikes the floor'),
    'scales.struck': ('block.bell.use', 'Pan is struck'),
    'scales.swing': ('entity.ender_dragon.flap', 'Scales swing'),
    'scales.chain': ('block.chain.place', 'Chain strains'),
    'elder.scrape': ('block.grindstone.use', 'Elder drags his sword'),
    'elder.blow': ('item.mace.smash_ground', 'Sword comes down'),
    'elder.crouch': ('item.armor.equip_netherite', 'Elder crouches'),
    'elder.leaps': ('item.trident.riptide_2', 'Elder leaps'),
    'elder.lands': ('item.mace.smash_ground_heavy', 'Elder lands'),
    'elder.lifts': ('block.gilded_blackstone.break', 'Elder lifts something heavy'),
    'elder.throws': ('entity.iron_golem.attack', 'Throne is thrown'),
    'elder.throne_lands': ('block.gilded_blackstone.break', 'Throne smashes'),
    'elder.breaks': ('block.glass.break', 'Wall of light shatters'),
    'elder.light': ('item.trident.thunder', 'Blade of light cuts the hall'),
    'younger.taps': ('block.amethyst_block.hit', 'Staff rings'),
    'younger.bolt': ('entity.blaze.shoot', 'Light is loosed'),
    'younger.knock': ('block.anvil.land', 'Younger strikes the floor'),
    'younger.wall': ('block.beacon.power_select', 'Wall of light goes up'),
    'hydra.sleeps': ('block.bubble_column.upwards_ambient', 'Mud bubbles'),
    'hydra.breathes': ('entity.ravager.ambient', 'Hydra breathes'),
    'hydra.rattle': ('entity.camel.dash_ready', 'Dry rattle rises'),
    'hydra.gulp': ('entity.frog.eat', 'Something climbs a throat'),
    'hydra.snaps': ('entity.evoker_fangs.attack', 'Jaws snap'),
    'hydra.stuck': ('block.mud.break', 'Jaw sticks in the mud'),
    'hydra.chews': ('entity.generic.eat', 'Hydra chews'),
    'hydra.grows': ('block.pointed_dripstone.fall', 'Head grows'),
    'hydra.spits': ('entity.llama.spit', 'Hydra spits'),
    'hydra.splash': ('entity.slime.squish', 'Spit bursts'),
    'hydra.cut': ('entity.turtle.egg_break', 'Head is cut'),
    'hydra.falls': ('block.mud.fall', 'Head falls in the mud'),
    'hydra.bud': ('block.sculk_catalyst.bloom', 'Stump swells'),
    'hydra.douses': ('block.fire.extinguish', 'Spit drowns the flames'),
    'hydra.sealed': ('block.vault.close_shutter', 'Stump is sealed'),
    'hydra.burns': ('block.fire.ambient', 'Stump burns'),
    'hydra.shaken': ('block.candle.extinguish', 'Flame shakes out in your hand'),
    'hydra.gutters': ('block.copper_bulb.turn_off', 'Flame gutters green'),
    'hydra.crawls': ('block.mud.step', 'Severed head drags itself'),
    'hydra.buried': ('block.mud.place', 'Head is buried'),
    'hydra.knock': ('block.wood.hit', 'Something knocks from under a stone'),
    'hydra.stone': ('block.deepslate.fall', 'Stone comes loose'),
    'hydra.hurt': ('entity.ravager.hurt', 'Hydra hurts'),
    'hydra.dies': ('entity.ravager.death', 'Hydra dies'),
    'hydra.splits': ('block.wood.break', 'Trunk splits'),
    'doorkeeper.hurt': ('entity.iron_golem.hurt', 'Doorkeeper hurts'),
    'doorkeeper.death': ('entity.iron_golem.death', 'Doorkeeper dies'),
}
write(RES / 'assets/darktorch_abyss/sounds.json', {i: {'subtitle': f'subtitles.darktorch.{i}', 'sounds': [{'name': 'minecraft:' + of, 'type': 'event'}]} for i, (of, _) in VOICES.items()})
names |= {f'subtitles.darktorch.{i}': text for i, (_, text) in VOICES.items()}

# The vanilla mining tags are written by dark_assets.py, which takes these in.
for tool, blocks in (('pickaxe', pickaxe), ('shovel', shovel), ('axe', axe)):
    write(D / f'tags/block/abyss/mineable_{tool}.json', {'values': sorted(blocks)})
tag('block/needs_iron_tool', NS + 'wheelwork', NS + 'wheel_eye', NS + 'wheelwork_stairs', NS + 'wheelwork_slab')
tag('block/enchantment_power_provider', NS + 'sage_shelf')
for where, ids in tags.items():
    write(RES / f'data/minecraft/tags/{where}.json', {'values': sorted(set(ids))})


# ---- Creatures ----

for mob, base in (('grey_zombie', 'zombie'), ('grey_skeleton', 'skeleton'), ('grey_spider', 'spider'), ('grey_creeper', 'creeper'), ('lesser_ophan', 'blaze')):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    spawn_egg(mob, f'minecraft:item/{base}_spawn_egg')
    if mob != 'lesser_ophan':
        write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': [
            {'rolls': 1, 'entries': [{'type': 'minecraft:loot_table', 'value': f'minecraft:entities/{base}'}]},
            {'rolls': 1, 'condition': {'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:killed_by_player'}, {'type': 'minecraft:random_chance', 'chance': 0.25}]}, 'entries': [{'type': 'minecraft:item', 'name': NS + 'star_speck'}]}]})
names['entity.darktorch.greater_ophan'] = 'Greater Ophan'
names['item.darktorch.greater_ophan_spawn_egg'] = 'Greater Ophan Spawn Egg'
spawn_egg('greater_ophan', 'minecraft:item/blaze_spawn_egg')
names['entity.darktorch.lift_ophan'] = 'Lift Ophan'
names['item.darktorch.lift_ophan_spawn_egg'] = 'Lift Ophan Spawn Egg'
spawn_egg('lift_ophan', 'minecraft:item/blaze_spawn_egg')
write(D / 'loot_table/entities/lift_ophan.json', {'type': 'minecraft:entity', 'random_sequence': NS + 'entities/lift_ophan', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': NS + 'star_speck', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 3}}}]}]})
# Its reward is in the chest it guards.
write(D / 'loot_table/entities/greater_ophan.json', {'type': 'minecraft:entity', 'random_sequence': NS + 'entities/greater_ophan', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': NS + 'star_speck', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 4, 'max': 8}}}]}]})
write(D / 'loot_table/entities/lesser_ophan.json', {'type': 'minecraft:entity', 'random_sequence': NS + 'entities/lesser_ophan', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': NS + 'star_speck', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 3}}}]},
    {'rolls': 1, 'condition': {'type': 'minecraft:killed_by_player'}, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:blaze_powder', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}}]}]})


# ---- The way in ----

quad = {'from': [8, 0, 2], 'to': [8, 12, 14], 'shade': False, 'light_emission': 15, 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45},
        'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#core'} for f in ('west', 'east')}}
state('set_angel_core', {'variants': {'': {'model': model('set_angel_core', {'ambientocclusion': False, 'render_type': 'minecraft:cutout', 'textures': {'particle': NS + 'block/abyss/set_angel_core', 'core': NS + 'block/abyss/set_angel_core'},
      'elements': [quad, {**quad, 'from': [2, 0, 8], 'to': [14, 12, 8], 'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#core'} for f in ('north', 'south')}}]})}}})
state('abyss_gate', {'variants': {'': {'model': model('abyss_gate', {'textures': {'particle': 'minecraft:block/crying_obsidian'}})}}})
drops('set_angel_core', {'type': 'minecraft:item', 'name': NS + 'angel_core'})


def pool(rolls, *entries):
    return {'rolls': rolls if isinstance(rolls, (int, float)) else {'type': 'minecraft:uniform', 'min': rolls[0], 'max': rolls[1]}, 'entries': list(entries)}


def loot(name, weight=1, lo=1, hi=1, **more):
    e = {'type': 'minecraft:item', 'name': name, 'weight': weight, **more}
    if hi > 1:
        e['modifier'] = {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}
    return e


NOTHING = {'type': 'minecraft:empty', 'weight': 1}
BOOK = {'modifier': {'type': 'minecraft:enchant_randomly', 'options': '#minecraft:on_random_loot'}}


def chest(name, *pools):
    write(D / f'loot_table/chests/{name}.json', {'type': 'minecraft:chest', 'pools': list(pools), 'random_sequence': f'{NS}chests/{name}'})


# ---- Relics ----

def relic(name, title_, does, lore=None):
    write(RES / f'assets/darktorch/models/item/relic/{name}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/relic/' + name}})
    item(name, NS + 'item/relic/' + name)
    names[f'item.darktorch.{name}'] = title_
    names[f'item.darktorch.{name}.does'] = does
    if lore:
        names[f'item.darktorch.{name}.lore'] = lore


relic('hollow_crown', 'The Hollow Crown', 'It does nothing at all.', 'Keter is in Malkuth, and Malkuth is in Keter.')
# Lying in the world it's the crown itself, standing on its band; in a slot, its picture.
RING = [([3, 8, 3], [13, 9.8, 3.6]), ([3, 8, 12.4], [13, 9.8, 13]), ([3, 8, 3.6], [3.6, 9.8, 12.4]), ([12.4, 8, 3.6], [13, 9.8, 12.4])]
POINTS = [(7.7, 2.9, 2.6), (2.9, 2.9, 1.5), (12.3, 2.9, 2.1), (2.9, 7.7, 0.7), (12.3, 7.7, 2.4), (2.9, 12.3, 1.8), (7.7, 12.3, 1.1), (12.3, 12.3, 2.2)]
write(RES / 'assets/darktorch/models/item/relic/hollow_crown_lying.json', {
    'textures': {'all': NS + 'item/relic/hollow_crown_metal', 'particle': NS + 'item/relic/hollow_crown_metal'},
    'elements': [part(a, b) for a, b in RING] + [{'from': [x, 9.8, z], 'to': [x + 0.8, 9.8 + h, z + 0.8], 'faces': {f: {'uv': [14, 0, 15, 4], 'texture': '#all'} for f in FACES}} for x, z, h in POINTS],
    'display': {'fixed': {'rotation': [-90, 0, 0], 'translation': [0, 0, 0], 'scale': [1.9, 1.9, 1.9]}, 'ground': {'translation': [0, -2, 0], 'scale': [0.9, 0.9, 0.9]}}})
write(A / 'items/hollow_crown.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:display_context',
                                               'cases': [{'when': ['fixed', 'ground'], 'model': {'type': 'minecraft:model', 'model': NS + 'item/relic/hollow_crown_lying'}}],
                                               'fallback': {'type': 'minecraft:model', 'model': NS + 'item/relic/hollow_crown'}}})
relic('empedocles_sandal', "Empedocles' Sandal", "Hot ground doesn't burn you, and fire on you goes out in half the time.", 'He leapt into Etna. The mountain gave back one bronze sandal.')
relic('page_of_raziel', 'Page of Raziel', 'Use it to read it. Fire will not take it.')
relic('star_chart', 'Star Chart', 'Read it in the Abyss and it draws what lies within 1,000 blocks on that floor.', 'The stars it was made for have moved.')
relic('grey_owls_pinion', "Grey Owl's Pinion", 'Snap it, and you fall slowly for 15 seconds.', 'Dropped without a sound.')
relic('ariadnes_thread', "Ariadne's Thread", 'Sneak and use it on a block to tie it off, or press its key where you stand. Once tied, sneak and press to move it. The thread leads back there from anywhere on the same floor, and holding its key for 2 seconds pulls you back to the knot from up to 300 blocks. Then it is spent for 10 minutes.', 'It brought one man out of the labyrinth.')
relic('graeaes_eye', "The Graeae's Eye", 'Unopened chests show through walls within 24 blocks.', 'Three grey sisters shared it, and one of them is still holding out her hand.')
relic('caught_star', 'The Caught Star', 'Use it, and it flares: everything within 8 blocks burns as if in lava, except you. Three flares. Lava gives one back; a star gives all of them.', 'It still leans toward the others.')
relic('mazzaroth_astrolabe', 'The Mazzaroth Astrolabe', "Its needle points across and up or down to the floor's nearest camp. Hold it, and it tells you how far. Where there is none, it spins.", 'Canst thou bring forth Mazzaroth in his season?')
# A working dial wherever it's a flat picture, and a real thing everywhere else (client/relic/AstrolabeLook, tools/draw_astrolabe.py).
FLAT = [f'needle_{i:02d}' for i in range(32)] + ['up', 'down']
for n in ['dial'] + FLAT:
    write(RES / f'assets/darktorch/models/item/relic/astrolabe/{n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/relic/astrolabe/' + n}})
write(RES / 'assets/darktorch/models/item/relic/astrolabe/held.json', {
    'gui_light': 'side', 'textures': {'particle': NS + 'item/relic/mazzaroth_astrolabe'},
    'display': {'thirdperson_righthand': {'rotation': [-75, 0, 0], 'translation': [0, 4.6, 3.6], 'scale': [0.4, 0.4, 0.4]}, 'firstperson_righthand': {'rotation': [0, 0, 0], 'translation': [-2, 4.4, -1], 'scale': [0.34, 0.34, 0.34]},
                'ground': {'translation': [0, 4, 0], 'scale': [0.5, 0.5, 0.5]}, 'head': {'translation': [0, 14, 0]}}})


def flat(name):
    return {'type': 'minecraft:model', 'model': NS + 'item/relic/astrolabe/' + name}


write(A / 'items/mazzaroth_astrolabe.json', {'model': {
    'type': 'minecraft:select', 'property': 'minecraft:display_context',
    'cases': [{'when': ['gui', 'fixed'], 'model': {'type': 'minecraft:composite', 'models': [
        flat('dial'),
        {'type': 'minecraft:range_dispatch', 'property': 'minecraft:compass', 'target': 'lodestone', 'scale': 32,
         'entries': [{'threshold': max(0, i - 0.5), 'model': flat(f'needle_{i % 32:02d}')} for i in range(33)]},
        {'type': 'minecraft:range_dispatch', 'property': NS + 'astrolabe_height',
         'entries': [{'threshold': -1, 'model': flat('down')}, {'threshold': -0.5, 'model': {'type': 'minecraft:empty'}}, {'threshold': 0.5, 'model': flat('up')}]}]}}],
    'fallback': {'type': 'minecraft:special', 'base': NS + 'item/relic/astrolabe/held', 'model': {'type': NS + 'mazzaroth_astrolabe'}}}})
relic('mourners_veil', "Mourner's Veil", 'The undead notice you from half as far.', 'They take you for one of the family.')
relic('saturns_hourglass', "Saturn's Hourglass", 'Press its key: every mob within 16 blocks is slowed heavily for 10 seconds.', 'The sand falls as slowly as he likes.')
relic('mothers_tear', "The Mother's Tear", 'Stand still and unhurt for 5 seconds, and you slowly heal.', 'Rachel weeping for her children.')
relic('heart_scarab', 'The Heart Scarab', 'One more heart. Two can be worn, and both count.', 'O my heart, do not stand up as a witness against me.')
# The queue after AL's review of 24 December. The Seven Rings of Iarchas: a planet and a floor each, double on their own floor.
for ring, title_, does in (('ring_of_saturn', 'The Ring of Saturn', 'Knockback moves you less. Twice as much in Binah.'),
                           ('ring_of_jupiter', 'The Ring of Jupiter', 'One more heart. Two in Chesed.'),
                           ('ring_of_mars', 'The Ring of Mars', 'Your blows hit a little harder. Twice as hard again in Gevurah.'),
                           ('ring_of_the_sun', 'The Ring of the Sun', 'Fire and lava hurt you less. Less still in Tiferet.'),
                           ('ring_of_venus', 'The Ring of Venus', 'Healing does more for you. More still in Netzach.'),
                           ('ring_of_mercury', 'The Ring of Mercury', 'You move a little faster. Faster still in Hod.'),
                           ('ring_of_the_moon', 'The Ring of the Moon', 'You sneak faster, and mobs notice you from a little less far. More so in Yesod.')):
    relic(ring, title_, does, 'One of the seven Iarchas gave Apollonius, one for each day.')
relic('the_week', 'The Week', 'All seven rings in one: each works as its own ring does, and twice on its own floor.', 'He wore each on its own day, and never grew old.')
relic('balm_of_gilead', 'Balm of Gilead', 'Use it to heal 5 hearts over 10 seconds, even where wounds do not close. Used up.', 'Is there no balm in Gilead?')
relic('talion', 'The Talion', 'A mob that hurts you hand to hand takes a heart back.', 'Eye for eye.')
relic('fruit_of_knowledge', 'The Fruit of Knowledge', 'Eat it, and your eyes are opened for good: every disguise, every trap, every hunter. And nothing will ever cheat death for you again.', 'Your eyes shall be opened.')
relic('fruit_of_life', 'The Fruit of Life', 'Eat it for 10 more hearts, for good. Your blows are a fifth weaker, for good.', 'And eat, and live for ever.')
relic('quality_of_mercy', 'The Quality of Mercy', "Chesed's mercy, anywhere: once every 10 minutes, a blow that would kill you leaves you on half a heart.", 'It is twice blest.')
relic('omer', 'The Omer', 'Carried, bolts that strike the ground near you are twice as likely to leave manna.', 'He that gathered much had nothing over.')
relic('thunder_band', 'The Thunder Band', 'It takes a Shock for you, so your wings stay open. It holds 3 charges: your next blow hand to hand spends one as lightning that jumps to the nearest enemies. Stand by a rod as it is struck to fill it.', 'Bound from what the storm left in the rod.')
# A stud goes out for every spark spent.
for n in range(3):
    write(RES / f'assets/darktorch/models/item/relic/thunder_band_{n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + f'item/relic/thunder_band_{n}'}})
write(A / 'items/thunder_band.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:component', 'component': NS + 'charges',
                                                'cases': [{'when': n, 'model': {'type': 'minecraft:model', 'model': NS + f'item/relic/thunder_band_{n}'}} for n in range(3)],
                                                'fallback': {'type': 'minecraft:model', 'model': NS + 'item/relic/thunder_band'}}})
relic('ring_of_polycrates', 'The Ring of Polycrates', 'About one ore block in four you mine drops twice. Mobs notice you from half as far again. It binds to whoever finds it first: lose it anywhere, and the next thing they kill drops it, or the next thing they fish up is it.', 'He threw it in the sea to pay for his luck. It came back in a fish.')
relic('keraunos', 'The Keraunos', 'Raise it and a storm gathers over you for 60 seconds and follows you, striking your nearest enemies. It is a true storm: its rain heals and charges every mob under it, and its bolts strike you too unless you carry a lightning rod or wear the Thunder Band. Once every 5 minutes after it clears.', "The King's sceptre. It was never his to give.")
write(A / 'items/keraunos.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:display_context',
                                            'cases': [{'when': ['gui', 'fixed', 'ground'], 'model': {'type': 'minecraft:model', 'model': NS + 'item/relic/keraunos'}}],
                                            'fallback': {'type': 'minecraft:model', 'model': NS + 'item/relic/keraunos_held'}}})
relic('alicorn', 'The Alicorn', 'Strike anything with it to strip every effect from it. Use it to clear your own harmful effects, every 2 minutes.', 'Cut from the brow of what would not be ridden.')
# A picture in the inventory, a horn in the hand (tools/draw_held_relics.py).
write(A / 'items/alicorn.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:display_context',
                                           'cases': [{'when': ['gui', 'fixed', 'ground'], 'model': {'type': 'minecraft:model', 'model': NS + 'item/relic/alicorn'}}],
                                           'fallback': {'type': 'minecraft:model', 'model': NS + 'item/relic/alicorn_held'}}})
# Nehushtan stands where it's set: a bronze serpent on a pole (tools/draw_held_relics.py).
names['block.darktorch.nehushtan'] = 'Nehushtan'
names['item.darktorch.nehushtan.does'] = 'Set it down to stand it up (it needs two blocks of room). It draws bolts from 16 blocks, and anyone within 16 blocks who looks at it is cleared of Shocked and poison. Take it up again with an empty hand.'
names['item.darktorch.nehushtan.lore'] = 'Every one that is bitten, when he looketh upon it, shall live.'
state('nehushtan', {'variants': {'': {'model': NS + 'block/relic/nehushtan'}}})
write(RES / 'assets/darktorch/models/item/relic/nehushtan.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/relic/nehushtan'}})
write(A / 'items/nehushtan.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:display_context',
                                             'cases': [{'when': 'gui', 'model': {'type': 'minecraft:model', 'model': NS + 'item/relic/nehushtan'}}],
                                             'fallback': {'type': 'minecraft:model', 'model': NS + 'block/relic/nehushtan'}}})
# ---- abyss-relics.md section 27: approved ideas, details and numbers PROVISIONAL until AL and Balance confirm ----
relic('spear_that_stirred_the_sea', 'The Spear That Stirred the Sea', 'Point it down into empty air and hold. The drops from its point gather into an island up to 24 blocks away. The first island of each day stays; any more that day crumble after 2 minutes. It will not form within 8 blocks of other ground, or where it would trap something.', 'The brine that fell from its point became the first island.')
relic('clarent', 'Clarent', 'It eats what it kills. At 100 souls it stirs and strikes harder at bosses and crowned heads. At 1,000 it wakes, and once a minute one blow sweeps out to 8 blocks. Taken from someone you killed, it keeps every soul; come by any other way, it sleeps. A day without a kill costs it a tenth.', 'The sword of peace, stolen to give a king his death.')


def shown(picture, thing):
    """A picture in the pack and in a frame, and the thing itself anywhere else (tools/draw_held_relics.py)."""
    plain = lambda n: {'type': 'minecraft:model', 'model': NS + n}
    return {'type': 'minecraft:select', 'property': 'minecraft:display_context', 'cases': [{'when': ['gui', 'fixed'], 'model': plain('item/relic/' + picture)}], 'fallback': plain(thing)}


write(A / 'items/spear_that_stirred_the_sea.json', {'model': shown('spear_that_stirred_the_sea', 'item/relic/spear_held')})
for n in ('clarent_stirring', 'clarent_awake', 'kept_heart'):
    write(RES / f'assets/darktorch/models/item/relic/{n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/relic/' + n}})
# How awake Clarent is, from the souls in it (client/relic/ClarentLook.java): the same steps as ClarentItem's.
write(A / 'items/clarent.json', {'model': {'type': 'minecraft:range_dispatch', 'property': NS + 'clarent_souls', 'fallback': shown('clarent', 'item/relic/clarent_held'),
                                           'entries': [{'threshold': 100, 'model': shown('clarent_stirring', 'item/relic/clarent_stirring_held')}, {'threshold': 1000, 'model': shown('clarent_awake', 'item/relic/clarent_awake_held')}]}})
names['item.darktorch.clarent.stage.0'] = 'Asleep: %s souls'
names['item.darktorch.clarent.stage.1'] = 'Stirring: %s souls'
names['item.darktorch.clarent.stage.2'] = 'Awake: %s souls'
names['message.darktorch.clarent.stage.1'] = '"I am awake enough to want."'
names['message.darktorch.clarent.stage.2'] = '"Now. Show me a crown."'
names['message.darktorch.clarent.murder'] = '"Yes."'
names['message.darktorch.spear_no'] = 'The drops will not gather there.'
relic('gauntlet_thrown', 'The Gauntlet Thrown', 'Throw it at a player or a mob within 16 blocks. A sealed ring 24 blocks across closes round the two of you for 90 seconds: nothing gets in or out, and every block broken or placed inside is put back when it ends. It ends early when one of you dies. Once every 10 minutes after.', 'Pick it up, or be called coward.')
write(A / 'items/gauntlet_thrown.json', {'model': shown('gauntlet_thrown', 'item/relic/gauntlet_held')})
names['message.darktorch.gauntlet_no'] = 'There is no one there to challenge.'
names['message.darktorch.gauntlet_left'] = '%s'
relic('soot_jar', 'The Soot Jar', 'Holds 100 measures of soot. Tap its key to pick a shape, hold it to make or unmake it: Wings (60) glide, and flap when you crouch in the air; a Shell (40) takes harm from the front; a Hand (30) reaches 16 blocks to hold a mob still, fetch an item or work a door; a Cloud (30) is darkness 8 blocks across. Harm to a shape destroys its soot. Refill near anything burning. Water and rain wash every shape away.', 'Dust and ashes, and a black thread rising.')
names['message.darktorch.soot.pick'] = '%s (%s) of %s soot'
names['message.darktorch.soot.empty'] = 'Not enough soot.'
for k, v in (('wings', 'Wings'), ('shell', 'Shell'), ('hand', 'Hand'), ('cloud', 'Cloud')):
    names[f'message.darktorch.soot.{k}'] = v
relic('pareidolia', 'Pareidolia', 'Pick it up and it is gone from your hand. For your first 3 hours it learns what you want most: killing, gathering, hoarding, fleeing or exploring. Then it pays for that desire, more the longer you follow it, and itches at the rest. It leaves only when you die.', 'Two pits and a crack, and it is looking at you.')
for k, v in (('killing', 'Killing.'), ('gathering', 'Gathering.'), ('hoarding', 'Hoarding.'), ('fleeing', 'Fleeing.'), ('exploring', 'Exploring.')):
    names[f'message.darktorch.pareidolia.{k}'] = v
# abyss-relics.md section 30 and the Raven's Token: details PROVISIONAL until Balance confirms.
relic('red_death', 'The Red Death', 'Every hit you land marks its target for 30 seconds: it cannot heal by itself, and it bleeds half a heart every 2 seconds for 6. While you wear it, you cannot heal by yourself either. Potions and the Balm still work.', 'And Darkness and Decay and the Red Death held illimitable dominion over all.')
relic('breastplate_of_judgment', 'The Breastplate of Judgment', 'No single blow takes more than 4 hearts from you. After it stops one, it is dull for 20 seconds.', 'Twelve stones, one for each name, over the heart.')
relic('ravens_token', "The Raven's Token", 'Carried, the ravens follow you and settle near you wherever you stop. Near you they clean the dead, and they leave what you drop alone.', 'Jet, carved into a bird that is watching you.')
# Its stones are dark while it's dull.
write(RES / 'assets/darktorch/models/item/relic/breastplate_of_judgment_dull.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/relic/breastplate_of_judgment_dull'}})
write(A / 'items/breastplate_of_judgment.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:component', 'component': NS + 'dull',
                                                           'cases': [{'when': True, 'model': {'type': 'minecraft:model', 'model': NS + 'item/relic/breastplate_of_judgment_dull'}}],
                                                           'fallback': {'type': 'minecraft:model', 'model': NS + 'item/relic/breastplate_of_judgment'}}})
# The ephod under its plate (tools/draw_worn_relics.py).
write(A / 'equipment/judgment.json', {'layers': {'humanoid': [{'texture': NS + 'judgment'}]}})
names['message.darktorch.clarent.wants'] = '"%s."'
names['message.darktorch.clarent.given'] = '"Good."'
names['message.darktorch.clarent.fed'] = '"More."'
names['message.darktorch.clarent.refused'] = '"You will regret your mercy."'
names['message.darktorch.clarent.lessened'] = '"Then I will sleep."'
# The Kept Heart is set down. Its cage is in tools/draw_held_relics.py.
names['block.darktorch.kept_heart'] = 'The Kept Heart'
names['item.darktorch.kept_heart.does'] = 'Set it down and it takes one of your hearts. It drinks from everything that dies within 16 blocks, up to 20 hearts. On the same floor (within 256 blocks outside the Abyss), a blow that would kill you is paid from it if it holds enough. Broken by anyone else while it keeps your heart, all it holds lands on you. Break it yourself to take your heart back.'
names['item.darktorch.kept_heart.lore'] = 'His death was kept in a needle, in an egg, in a duck, in a hare, in a chest.'
# full=0..4 is how full it is, and each has a model: the heart swells, brightens and beats harder, and blood rises in the tray.
state('kept_heart', {'variants': {f'full={n}': {'model': NS + f'block/relic/kept_heart_{n}'} for n in range(5)}})
write(A / 'items/kept_heart.json', {'model': shown('kept_heart', 'block/relic/kept_heart_0')})
drops('kept_heart', condition=False)
# The Lamp (LampItem, LampBlock, LampRoom). Stand-in looks until its art comes: vanilla's lantern.
relic('lamp', 'The Lamp', 'Rub it (use it) and keep still for 3 seconds, and you go into its room: 64 blocks each way, yours to build in, and kept as you leave it. The lamp is left where you stood. Sneak and use it on a block to set it down; anyone who uses it there goes in too, and sneaking with an empty hand takes it up. Use its twin in the middle of the room to come out beside wherever the lamp is now. Holding it while others are inside, rub it to turn them all out at your feet. No relic of Briah or above can be left inside.', 'Rub the lamp, and the room is there.')
# A flame at the spout while anyone is inside (tools/draw_held_relics.py, and draw_relics.py for the pictures).
write(RES / 'assets/darktorch/models/item/relic/lamp_lit.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/relic/lamp_lit'}})
write(A / 'items/lamp.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:component', 'component': NS + 'lit',
                                        'cases': [{'when': True, 'model': shown('lamp_lit', 'block/relic/lamp_lit')}], 'fallback': shown('lamp', 'block/relic/lamp')}})
state('lamp', {'variants': {'lit=false': {'model': NS + 'block/relic/lamp'}, 'lit=true': {'model': NS + 'block/relic/lamp_lit'}}})
state('lamp_twin', {'variants': {'': {'model': NS + 'block/relic/lamp_twin'}}})
# The inside of the lamp: beaten brass, and one block in sixty with a star cut in it.
for n in range(4):
    write(RES / f'assets/darktorch/models/block/relic/lamp_wall_{n}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + f'block/relic/lamp_wall_{n}'}})
state('lamp_wall', {'variants': {'': [{'model': NS + f'block/relic/lamp_wall_{n}', 'weight': 20 if n < 3 else 1} for n in range(4)]}})
names['block.darktorch.lamp'] = 'The Lamp'
names['block.darktorch.lamp_twin'] = "The Lamp's Twin"
names['block.darktorch.lamp_wall'] = "The Lamp's Wall"
names['message.darktorch.lamp.still'] = 'Keep still...'
names['message.darktorch.lamp.broken'] = 'You moved, and the room is gone.'
# Salt-stone, raised by the Spear. Mined, it drops nothing.
for n, title_ in (('salt_stone', 'Salt-Stone'), ('brief_salt_stone', 'Brief Salt-Stone')):
    write(RES / f'assets/darktorch/models/block/relic/{n}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': NS + 'block/relic/' + n}})
    state(n, {'variants': {'': {'model': NS + 'block/relic/' + n}}})
    names[f'block.darktorch.{n}'] = title_
# Clarent enchants as a sword, the Spear as a trident.
for t in ('sword', 'sharp_weapon', 'weapon', 'melee_weapon', 'fire_aspect', 'durability', 'sweeping'):
    write(RES / f'data/minecraft/tags/item/enchantable/{t}.json', {'replace': False, 'values': [NS + 'clarent']})
write(RES / 'data/minecraft/tags/item/enchantable/trident.json', {'replace': False, 'values': [NS + 'spear_that_stirred_the_sea']})
# (Mined with a pickaxe: listed in tools/dark_assets.py, which owns minecraft's mineable tags.)
write(D / 'recipe/abyss/the_week.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'result': {'id': NS + 'the_week'},
                                   'ingredients': [NS + r for r in ('ring_of_saturn', 'ring_of_jupiter', 'ring_of_mars', 'ring_of_the_sun', 'ring_of_venus', 'ring_of_mercury', 'ring_of_the_moon')]})

SLOTS = {'head': ['hollow_crown', 'halo_of_flame', 'abyssal_halo'], 'face': ['mourners_veil', 'red_death'], 'eye': ['graeaes_eye'], 'necklace': ['quality_of_mercy'], 'back': ['divine_wings'], 'belt': ['saturns_hourglass', 'soot_jar'],
         'feet': ['empedocles_sandal'], 'bracelet': ['ariadnes_thread', 'thunder_band'], 'hands': [],
         'ring': ['ring_of_saturn', 'ring_of_jupiter', 'ring_of_mars', 'ring_of_the_sun', 'ring_of_venus', 'ring_of_mercury', 'ring_of_the_moon', 'the_week', 'ring_of_polycrates'],
         'charm': ['mothers_tear', 'heart_scarab', 'talion']}
for slot, ids in SLOTS.items():
    values = [NS + i for i in ids]
    # The companion's relic is another branch's; it joins this tag when it's there.
    write(D / f'tags/item/relic_slot/{slot}.json', {'values': values + ([{'id': NS + 'the_eleventh', 'required': False}] if slot == 'charm' else [])})
    # With Curios installed, its slot of the same name takes the same relics.
    write(RES / f'data/curios/tags/item/{slot}.json', {'values': [{'id': '#' + NS + 'relic_slot/' + slot, 'required': False}]})
for slot, size in {'face': 1, 'eye': 1, 'feet': 1, 'necklace': 1, 'belt': 1, 'hands': 1, 'bracelet': 2, 'ring': 2, 'charm': 2}.items():
    write(D / f'curios/slots/{slot}.json', {'size': size})
write(D / 'curios/entities/relics.json', {'entities': ['minecraft:player'], 'slots': [s for s in SLOTS if s not in ('head', 'back')]})

PAGES = [
    "In the fourth heaven, pay the king his tenth before you take your nine, and bring him nothing with eyes.",
    "The first crown you find is a husk. I wore it for a year and nothing came of it.\n\nThe true one is where the falling stops.",
    "A star swells before it flares. You have two breaths. Stone will not hide you. Get well beyond its light, or be proof against fire.",
    "Among the lamps of the second floor I have never been hunted. Something in that light is still kept.",
    "In the place of graves the ravens watch you.\n\nWhile they sit, dig if you must. When they rise all together, get outside the fence.",
    "Two coins for the eyes of the dead. Do not spend them on bread. The boatman will take nothing else, and he is the only road down.",
    "The kneeling women will not harm you. But count how many turn their heads.",
    "The wheels were not made cruel. Each was given one gift and told to guard it. Learn the gift by its colour and you will know where not to stand.",
    "There is a floor that is not counted.\n\nMost of what you see there is not there. A chest that will bear your weight is telling the truth.",
    "The rider among the graves keeps an hourglass. Turned, it does not stop his enemies. It only makes them wait, as he does.",
    "There is an eye further down that sees everything that hides.\n\nWhat it sees, sees you.",
    "The angel wrote the first of this book. Those he gave it to wrote the rest, and so have I.\n\nGo back up. I did not.",
]
for i, text in enumerate(PAGES):
    names[f'page.darktorch.raziel.{i + 1}'] = text

names |= {'relic.darktorch.grade.' + g: t for g, t in {'husk': 'Husk', 'assiah': 'Assiah', 'yetzirah': 'Yetzirah', 'briah': 'Briah', 'atziluth': 'Atziluth'}.items()}
names |= {'relic.darktorch.slot.' + s: title(s) for s in SLOTS}
names |= {
    'relic.darktorch.unique': ', the only one', 'item.darktorch.star_chart.drawn': 'Star Chart of %s', 'relic.darktorch.floor.keter': 'Keter', 'relic.darktorch.floor.chokmah': 'Chokmah',
    'relic.darktorch.panel.open': 'Relics', 'relic.darktorch.panel.close': 'Put the relics away', 'relic.darktorch.panel.key': 'Works the next relic you wear that has a power',
    'relic.darktorch.panel.refused': "That doesn't go there", 'relic.darktorch.astrolabe.up': '%s blocks across, %s up', 'relic.darktorch.astrolabe.down': '%s blocks across, %s down',
    'relic.darktorch.astrolabe.level': '%s blocks across', 'relic.darktorch.astrolabe.here': 'The needle goes still. It is here.',
    'relic.darktorch.chart.camp': 'Camp', 'relic.darktorch.chart.stacks': 'Stacks', 'relic.darktorch.chart.wheel': 'Broken wheel', 'relic.darktorch.chart.remnant': 'Remnant', 'relic.darktorch.chart.arrival': 'The way home',
    'message.darktorch.relic.astrolabe_still': 'The rings turn, and settle on nothing.', 'message.darktorch.relic.chart_blank': 'The chart is blank. It knows no stars here.',
    'message.darktorch.relic.thread_tied': 'The thread is tied off here.', 'message.darktorch.relic.found': '%s has found %s',
    'message.darktorch.relic.thread_holds': 'The thread is already tied. Hold its key to ride back to the knot, or sneak to tie it here instead.',
    'message.darktorch.relic.thread_gone': 'The thread is spent. It will come back to you.', 'message.darktorch.relic.thread_too_far': 'The thread does not reach that far.', 'message.darktorch.relic.released': '%s can be found again',
    'key.category.darktorch.relics': 'Dark Torch: Relics', 'key.darktorch.relic_1': 'Relic power 1', 'key.darktorch.relic_2': 'Relic power 2', 'key.darktorch.relic_3': 'Relic power 3'}

CLAIM = {'modifier': {'type': NS + 'claim_relic'}}

chest('chokmah_stacks', pool((1, 2), loot('minecraft:book', 3, **BOOK), loot('minecraft:paper', 4, 2, 5)), pool(1, NOTHING | {'weight': 12}, loot('minecraft:music_disc_otherside'), loot('minecraft:silence_armor_trim_smithing_template')),
      pool((1, 3), loot(NS + 'star_speck', 3, 1, 4), loot('minecraft:candle', 2, 1, 3), loot('minecraft:ink_sac', 2, 1, 2)),
      pool(1, NOTHING | {'weight': 8}, loot(NS + 'star_chart', 4, 1, 2), loot(NS + 'ariadnes_thread', 2), loot(NS + 'grey_owls_pinion', 3, 1, 2)))
chest('chokmah_wheel', pool((1, 3), loot(NS + 'star_speck', 5, 2, 6), loot('minecraft:gold_ingot', 4, 1, 4), loot('minecraft:blaze_powder', 3, 1, 3), loot('minecraft:ender_pearl', 2, 1, 2)),
      pool(1, NOTHING | {'weight': 12}, loot(NS + 'caught_star', 4, **CLAIM), loot(NS + 'graeaes_eye', 3, **CLAIM), loot(NS + 'mazzaroth_astrolabe', 1, **CLAIM)),
      pool(1, NOTHING | {'weight': 6}, loot(NS + 'star_chart', 2), loot(NS + 'empedocles_sandal', 3), loot(NS + 'grey_owls_pinion', 3, 1, 3)))
# A Greater Ophan's nest: the hub's loot as planned, plus the miniboss roll, which always gives one of the floor's relics.
chest('chokmah_nest', pool((1, 3), loot(NS + 'star_speck', 5, 2, 6), loot('minecraft:gold_ingot', 4, 1, 4), loot('minecraft:blaze_powder', 3, 1, 3), loot('minecraft:ender_pearl', 2, 1, 2)),
      pool(1, NOTHING | {'weight': 12}, loot(NS + 'caught_star', 4, **CLAIM), loot(NS + 'graeaes_eye', 3, **CLAIM), loot(NS + 'mazzaroth_astrolabe', 1, **CLAIM)),
      pool(1, NOTHING | {'weight': 6}, loot(NS + 'star_chart', 2), loot(NS + 'empedocles_sandal', 3), loot(NS + 'grey_owls_pinion', 3, 1, 3)),
      pool(1, loot(NS + 'caught_star', 4, **CLAIM), loot(NS + 'graeaes_eye', 3, **CLAIM), loot(NS + 'mazzaroth_astrolabe', 1, **CLAIM)))
chest('chokmah_camp', pool((2, 4), loot('minecraft:bread', 6, 2, 5), loot('minecraft:cooked_beef', 4, 1, 4), loot('minecraft:arrow', 5, 6, 16), loot('minecraft:golden_apple', 1), loot('minecraft:torch', 3, 2, 8)),
      pool(1, NOTHING | {'weight': 2}, loot('minecraft:compass'), loot('minecraft:spyglass'), loot('minecraft:recovery_compass')),
      pool((1, 2), NOTHING | {'weight': 5}, loot(NS + 'grey_owls_pinion', 4, 1, 3), loot(NS + 'star_chart', 3), loot(NS + 'ariadnes_thread', 3), loot(NS + 'empedocles_sandal', 2)))
chest('chokmah_camp_barrel', pool((1, 3), loot(NS + 'starwood_planks', 4, 4, 12), loot('minecraft:string', 3, 1, 4), loot('minecraft:rotten_flesh', 3, 1, 4), loot('minecraft:glass_bottle', 2, 1, 2)))

# Binah's chests lean toward the enchantments of water.
WET = {'type': 'minecraft:item', 'name': 'minecraft:book', 'weight': 5, 'modifier': {'type': 'minecraft:enchant_randomly', 'options': ['minecraft:' + e for e in ('respiration', 'aqua_affinity', 'depth_strider', 'luck_of_the_sea', 'lure', 'riptide', 'loyalty', 'channeling', 'impaling', 'frost_walker')]}}
OLD = [loot('minecraft:bone', 5, 2, 6), loot(NS + 'obol', 5, 1, 3), loot('minecraft:gold_ingot', 3, 1, 4), loot('minecraft:saddle', 1), loot('minecraft:name_tag', 1), loot('minecraft:lead', 2), loot('minecraft:iron_ingot', 3, 2, 6)]
chest('binah_mausoleum', pool(1, loot(NS + 'obol', 1, 1, 2)), pool((3, 5), *OLD, loot('minecraft:diamond', 2, 1, 2), loot('minecraft:golden_apple', 2)), pool(1, WET), {**pool(1, {'type': 'minecraft:item', 'name': NS + 'mourners_veil'}, {'type': 'minecraft:item', 'name': NS + 'heart_scarab'}), 'condition': CHANCE(0.2)})
chest('binah_barrow', pool((4, 7), *OLD, loot(NS + 'obol', 6, 2, 5), loot('minecraft:diamond', 1)), pool((1, 2), WET), {**pool(1, {'type': 'minecraft:item', 'name': NS + 'mothers_tear', **CLAIM}), 'condition': CHANCE(0.12)},
      {**pool(1, {'type': 'minecraft:item', 'name': NS + 'mourners_veil'}, {'type': 'minecraft:item', 'name': NS + 'heart_scarab'}, {'type': 'minecraft:item', 'name': NS + 'ring_of_saturn'}), 'condition': CHANCE(0.35)})
chest('binah_camp', pool((2, 4), loot('minecraft:bread', 6, 2, 5), loot('minecraft:dried_kelp', 4, 2, 6), loot('minecraft:cooked_cod', 4, 1, 4)), pool((1, 3), loot('minecraft:arrow', 5, 6, 16), loot('minecraft:bone', 3, 1, 4), loot('minecraft:string', 3, 1, 4)),
      pool(1, loot(NS + 'obol', 2, 1, 2), {**WET, 'weight': 1}, loot(NS + 'page_of_raziel', 1), {**NOTHING, 'weight': 5}))
chest('binah_camp_barrel', pool((1, 3), loot(NS + 'ebonwood_planks', 4, 4, 12), loot('minecraft:string', 3, 1, 4), loot('minecraft:rotten_flesh', 3, 1, 4), loot('minecraft:glass_bottle', 2, 1, 2)))
# What's real in Da'at: the fare back, and what gets you across.
chest('daat', pool(1, loot(NS + 'obol', 1, 2, 4)), pool((1, 3), loot('minecraft:cobblestone', 5, 12, 32), loot('minecraft:bread', 4, 2, 5), loot('minecraft:cobbled_deepslate', 4, 12, 32), loot('minecraft:ladder', 3, 4, 12), loot('minecraft:feather', 2, 1, 3)),
      pool(1, {'type': 'minecraft:item', 'name': 'minecraft:potion', 'weight': 1, 'modifier': {'type': 'minecraft:set_potion', 'id': 'minecraft:slow_falling'}}, {**NOTHING, 'weight': 2}))
# Chesed's lean toward healing, and lightning.
HEAL = [{'type': 'minecraft:item', 'name': 'minecraft:potion', 'weight': 5, 'modifier': {'type': 'minecraft:set_potion', 'id': 'minecraft:' + p}} for p in ('strong_healing', 'long_regeneration', 'regeneration')]
STORM = {**WET, 'modifier': {'type': 'minecraft:enchant_randomly', 'options': ['minecraft:' + e for e in ('channeling', 'riptide', 'impaling', 'loyalty', 'mending', 'unbreaking', 'protection')]}}
chest('chesed_hospice', pool((2, 4), *HEAL, loot('minecraft:golden_apple', 5, 1, 2), loot('minecraft:glistering_melon_slice', 4, 1, 4), loot('minecraft:honey_bottle', 4, 1, 3), loot('minecraft:ghast_tear', 2)),
      pool((1, 2), loot('minecraft:white_wool', 3, 2, 6), loot('minecraft:candle', 3, 1, 4), loot('minecraft:glass_bottle', 3, 1, 3)), pool(1, STORM, loot(NS + 'manna', 3, 1, 2), loot(NS + 'ring_of_jupiter', 1), {**NOTHING, 'weight': 6}),
      # PROVISIONAL, not yet approved by AL (abyss-relics.md section 28): the Omer in the hospice's pantry chests.
      pool(1, loot(NS + 'omer', 1), {**NOTHING, 'weight': 9}))
# A palace's side rooms: what a merciful king's stores held.
chest('chesed_palace', pool((2, 4), *HEAL, loot('minecraft:golden_apple', 5, 1, 2), loot('minecraft:golden_carrot', 5, 2, 6), loot('minecraft:glistering_melon_slice', 4, 1, 4)),
      pool((2, 4), loot('minecraft:gold_ingot', 5, 2, 8), loot('minecraft:lapis_lazuli', 4, 4, 14), loot('minecraft:copper_ingot', 4, 3, 10), loot('minecraft:diamond', 2, 1, 3), loot('minecraft:lightning_rod', 3, 1, 2)),
      pool(1, STORM, loot(NS + 'manna', 3, 1, 3), loot(NS + 'chashmal_shard', 4, 1, 4), {**NOTHING, 'weight': 4}),
      pool(1, loot(NS + 'ring_of_jupiter', 1), {**NOTHING, 'weight': 7}))
chest('chesed_camp', pool((2, 4), loot('minecraft:bread', 5, 2, 5), loot('minecraft:honey_bottle', 3, 1, 3), loot('minecraft:cooked_cod', 4, 1, 4), HEAL[0]), pool((1, 3), loot('minecraft:arrow', 5, 6, 16), loot('minecraft:copper_ingot', 4, 2, 7), loot('minecraft:lightning_rod', 2)),
      pool(1, loot(NS + 'chashmal_shard', 4, 1, 4), STORM, loot(NS + 'grey_owls_pinion', 2, 1, 2), loot(NS + 'ring_of_jupiter', 1), {**NOTHING, 'weight': 5}))
chest('chesed_camp_barrel', pool((1, 3), loot(NS + 'mercywood_planks', 4, 4, 12), loot('minecraft:string', 3, 1, 4), loot('minecraft:copper_ingot', 3, 1, 4), loot('minecraft:glass_bottle', 2, 1, 2)))
# Gevurah's give what fire and iron give. The forge's you pay for.
FIRE = {**WET, 'modifier': {'type': 'minecraft:enchant_randomly', 'options': ['minecraft:' + e for e in ('fire_aspect', 'flame', 'fire_protection', 'sharpness', 'power', 'unbreaking', 'mending', 'thorns')]}}
# PROVISIONAL, not yet approved by AL: the rings of the four floors not built yet roll rarely here, so the Week can be
# tested. Take each out as its floor arrives (the Sun to Tiferet, Venus to Netzach, Mercury to Hod, the Moon to Yesod).
UNBUILT_RINGS = {**pool(1, *(loot(NS + r, 1) for r in ('ring_of_the_sun', 'ring_of_venus', 'ring_of_mercury', 'ring_of_the_moon'))), 'condition': CHANCE(0.08)}
chest('gevurah_forge', pool((4, 6), loot('minecraft:iron_ingot', 6, 4, 12), loot('minecraft:gold_ingot', 4, 3, 9), loot('minecraft:quartz', 4, 6, 18), loot('minecraft:blaze_rod', 3, 1, 4), loot('minecraft:iron_chain', 3, 3, 8), loot('minecraft:diamond', 3, 1, 4), loot('minecraft:magma_cream', 2, 1, 4)),
      pool(1, loot('minecraft:golden_apple', 5, 1, 2), HEAL[0]), pool(1, FIRE, {**NOTHING, 'weight': 2}), pool(1, loot('minecraft:netherite_scrap', 3, 1, 2), loot('minecraft:netherite_upgrade_smithing_template', 1), {**NOTHING, 'weight': 8}),
      pool(1, loot(NS + 'balm_of_gilead', 3), loot(NS + 'ring_of_mars', 1), {**NOTHING, 'weight': 8}),
      # PROVISIONAL, not yet approved by AL (abyss-relics.md section 28): the Talion pays blood back until the trials exist,
      pool(1, loot(NS + 'talion', 1), {**NOTHING, 'weight': 11}), UNBUILT_RINGS)
chest('gevurah_camp', pool((2, 4), loot('minecraft:bread', 5, 2, 5), loot('minecraft:cooked_porkchop', 4, 1, 4), loot('minecraft:golden_carrot', 2, 1, 4)), pool(1, HEAL[0], loot('minecraft:golden_apple', 3)), pool((1, 3), loot('minecraft:arrow', 5, 6, 16), loot('minecraft:iron_ingot', 4, 2, 6), loot('minecraft:iron_chain', 3, 1, 4)),
      pool(1, {'type': 'minecraft:item', 'name': 'minecraft:potion', 'weight': 3, 'modifier': {'type': 'minecraft:set_potion', 'id': 'minecraft:fire_resistance'}}, FIRE, loot(NS + 'grey_owls_pinion', 2, 1, 2), {**NOTHING, 'weight': 4}),
      pool(1, loot(NS + 'balm_of_gilead', 3), loot(NS + 'ring_of_mars', 1), {**NOTHING, 'weight': 10}), UNBUILT_RINGS)
chest('gevurah_camp_barrel', pool((1, 3), loot(NS + 'emberwood_planks', 4, 4, 12), loot('minecraft:string', 3, 1, 4), loot('minecraft:coal', 3, 1, 6), loot('minecraft:iron_nugget', 3, 3, 12)))
for mob, base, drop in (('dioscurus', 'iron_golem', 'gold_ingot'), ('hunter', 'stray', 'arrow'), ('hound', 'wolf', 'bone'), ('shield_bearer', 'iron_golem', 'gold_nugget'), ('spear_bearer', 'skeleton', 'gold_nugget'), ('putto', 'vex', 'gold_nugget'), ('hierophant', 'evoker', 'candle'), ('acolyte', 'skeleton', 'arrow')):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    spawn_egg(mob, f'minecraft:item/{base}_spawn_egg')
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': [pool(1, loot('minecraft:' + drop, 3, 1, 3), {**NOTHING, 'weight': 2}), pool(1, loot('minecraft:gold_nugget', 1, 1, 4), {**NOTHING, 'weight': 1})]})
for mob, base, rolls in (('bramble_husk', 'husk', [loot('minecraft:rotten_flesh', 3, 1, 2), loot('minecraft:stick', 2, 1, 3)]), ('hollow', 'zombie', [loot('minecraft:rotten_flesh', 3), {**NOTHING, 'weight': 2}]),
                         ('blossom_skull', 'bogged', [loot('minecraft:bone', 3, 1, 2), loot('minecraft:arrow', 3, 1, 3)]), ('canopy_weaver', 'cave_spider', [loot('minecraft:string', 5, 2, 5), loot('minecraft:spider_eye', 2)]),
                         ('fiery_serpent', 'silverfish', [loot('minecraft:raw_copper', 3, 1, 3), loot('minecraft:blaze_powder', 1), {**NOTHING, 'weight': 2}]), ('raven', 'parrot', [loot('minecraft:feather', 2, 1, 2), {**NOTHING, 'weight': 1}]),
                         ('hedge_mimic', 'creaking', [loot(NS + 'bramble_hedge', 1, 2, 6)])):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    spawn_egg(mob, f'minecraft:item/{base}_spawn_egg')
    pools = [pool(1, *rolls)]
    if mob == 'hedge_mimic':
        pools.append(pool((1, 2), loot('minecraft:emerald', 4, 2, 6), loot('minecraft:copper_ingot', 3, 3, 9), loot('minecraft:diamond', 1, 1, 2), loot('minecraft:golden_apple', 1)))
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': pools})
for mob, base, rolls in (('hermit_crab', 'turtle', [loot(NS + 'violet_rock', 1)]), ('moon_hare', 'rabbit', [loot('minecraft:rabbit_hide', 3, 1, 2), loot('minecraft:rabbit_foot', 1), loot(NS + 'moondew', 3, 1, 2)]),
                         ('selenite', 'snow_golem', [loot(NS + 'moonstone', 3, 1, 3), loot('minecraft:quartz', 3, 1, 4), loot('minecraft:diamond', 1)]), ('tide_eel', 'squid', [loot('minecraft:prismarine_shard', 2, 1, 2), {**NOTHING, 'weight': 2}]),
                         ('mare', 'warden', [loot('minecraft:string', 2, 1, 3), loot('minecraft:leather', 2, 1, 2)]), ('pale_enderman', 'enderman', [loot('minecraft:ender_pearl', 2), {**NOTHING, 'weight': 1}])):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    spawn_egg(mob, f'minecraft:item/{base}_spawn_egg')
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': [pool(1, *rolls)]})
chest('netzach_raven', pool(1, loot('minecraft:bread', 5, 1, 3), loot('minecraft:gold_nugget', 4, 2, 8), loot('minecraft:emerald', 4), loot('minecraft:cooked_mutton', 3, 1, 2), loot('minecraft:glow_berries', 2, 2, 5), loot('minecraft:ender_pearl', 2), loot('minecraft:diamond', 1)))
chest('netzach_unkindness', pool(1, loot('minecraft:feather', 1, 6, 14)), pool((2, 3), loot('minecraft:emerald', 5, 4, 10), loot('minecraft:diamond', 4, 1, 4), loot('minecraft:golden_apple', 3, 1, 2), loot('minecraft:ender_pearl', 3, 2, 4)))
# Tiferet's: gold, light to carry, and books. A living city's houses have torches and lanterns in them.
LIGHTS = [loot('minecraft:torch', 6, 4, 12), loot('minecraft:lantern', 4, 1, 3), loot('minecraft:candle', 3, 1, 4)]
RICH = [loot('minecraft:gold_ingot', 6, 3, 9), loot('minecraft:gold_nugget', 4, 6, 20), loot('minecraft:golden_carrot', 3, 2, 6), loot('minecraft:diamond', 2, 1, 3), loot('minecraft:emerald', 2, 1, 4)]
cube('mire_mud')
state('hydra_flesh', {'variants': {'': {'model': model('hydra_flesh', {'textures': {'particle': TEX + 'dry_moss'}})}}})
item('hydra_flesh', f'{NS}block/abyss/dry_moss')
names['block.darktorch.hydra_flesh'] = 'Hydra Flesh'
state('mire_mud', {'variants': {'': [{'model': f'{NS}block/abyss/mire_mud', 'y': y} for y in (0, 90, 180, 270)]}})
column('thornwood', 'thornwood', 'thornwood_top')
for mouth in (False, True):
    skin, wet = '#skin', '#mouth'
    lift = {'rotation': {'origin': [8, 3, 13], 'axis': 'x', 'angle': 22.5}} if mouth else {}

    def lump(frm, to, under=None, **more):
        faces = {f: {'uv': [frm[0], 16 - to[1], to[0], 16 - frm[1]] if f in ('north', 'south') else [frm[2], 16 - to[1], to[2], 16 - frm[1]] if f in ('east', 'west') else [frm[0], frm[2], to[0], to[2]], 'texture': wet if f == under else skin} for f in FACES}
        return {'from': frm, 'to': to, 'faces': faces, **more}
    model('hydras_head_open' if mouth else 'hydras_head', {'parent': MC + 'block', 'textures': {'particle': TEX + 'hydras_head', 'skin': TEX + 'hydras_head', 'mouth': TEX + 'hydras_head_mouth'}, 'elements': [
        lump([4, 0, 2], [12, 3, 13], 'up'), lump([3, 3, 3], [13, 8, 14], 'down', **lift), lump([4.5, 3, 0], [11.5, 6, 3], 'down', **lift), lump([5, 8, 6], [11, 10, 14], **lift), lump([6, 0, 13], [10, 5, 16]),
        *[lump([x, 1.2, 0.6], [x + 1, 3.2, 1.6], **lift) for x in (5, 7.5, 10)], *[lump([x, 7.5, z], [x + 1, 10.5, z + 1], **lift) for x, z in ((3, 11), (12, 11), (3, 7), (12, 7))]]})
state('hydras_head', {'variants': {f'facing={f},open={o}': {'model': f'{NS}block/abyss/hydras_head' + ('_open' if o == 'true' else ''), 'y': y} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for o in ('false', 'true')}})
write(RES / 'assets/darktorch/models/item/relic/hydras_head.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/relic/hydras_head'}})
write(A / 'items/hydras_head.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:display_context',
                                               'cases': [{'when': 'gui', 'model': {'type': 'minecraft:model', 'model': NS + 'item/relic/hydras_head'}}],
                                               'fallback': {'type': 'minecraft:model', 'model': NS + 'block/abyss/hydras_head'}}})
names |= {'block.darktorch.hydras_head': "Hydra's Head", 'block.darktorch.thornwood': 'Thornwood', 'entity.darktorch.hydra': 'Hydra', 'entity.darktorch.hydra_head': 'Hydra', 'entity.darktorch.hydra_pod': 'Hydra', 'entity.darktorch.severed_head': 'Severed Head',
          'entity.darktorch.hydra_glob': 'Spit', 'effect.darktorch.sapped': 'Sapped', 'message.darktorch.queen.never_burn': '"There is one thing in my garden I could never burn. I put it back in the ground."'}
SUN = {**WET, 'modifier': {'type': 'minecraft:enchant_randomly', 'options': ['minecraft:' + e for e in ('smite', 'mending', 'protection', 'projectile_protection', 'unbreaking', 'power', 'feather_falling', 'looting')]}}
chest('tiferet_house', pool((1, 3), *LIGHTS), pool((1, 3), loot('minecraft:bread', 4, 2, 5), loot('minecraft:paper', 3, 1, 5), loot('minecraft:honey_bottle', 2, 1, 2), loot('minecraft:gold_nugget', 4, 3, 12), loot('minecraft:gold_ingot', 3, 1, 3), loot(NS + 'fools_gold', 2, 1, 5)))
# The Doorkeeper's own. The key is the first thing out.
chest('tiferet_doorkeeper', pool(1, loot(NS + 'crypt_key')), pool((4, 6), *RICH), pool(1, SUN, loot('minecraft:golden_apple', 3, 1, 3)), pool(1, loot('minecraft:netherite_scrap', 2, 1, 2), loot('minecraft:diamond', 3, 2, 5)), pool(1, loot('minecraft:lantern', 1), loot('minecraft:soul_lantern', 1)))
chest('tiferet_king', pool((4, 6), *RICH), pool(1, SUN), pool(1, loot('minecraft:golden_apple', 3, 2, 3), loot('minecraft:diamond', 3, 2, 5)), pool(1, loot('minecraft:enchanted_golden_apple', 1), {**NOTHING, 'weight': 5}))
chest('tiferet_disputers', pool((5, 7), *RICH), pool(2, SUN), pool(1, loot('minecraft:netherite_scrap', 2, 1, 2), loot('minecraft:diamond', 3, 3, 6)), pool(1, loot('minecraft:enchanted_golden_apple', 1), loot('minecraft:golden_apple', 4, 2, 4)))
chest('tiferet_hall', pool((5, 8), *RICH, loot('minecraft:gold_block', 2, 1, 3)), pool(1, SUN), pool(1, loot('minecraft:golden_apple', 3, 1, 3), HEAL[0]), pool((1, 2), *LIGHTS))
chest('tiferet_dead', pool((3, 5), *RICH, loot('minecraft:bone', 4, 1, 5)), pool(1, SUN, loot('minecraft:golden_apple', 3), {**NOTHING, 'weight': 4}), pool((0, 1), *LIGHTS))
chest('tiferet_treasury', pool((4, 6), *RICH, loot('minecraft:gold_block', 1)), pool(1, SUN), pool(1, loot('minecraft:golden_apple', 4, 1, 2), HEAL[0]))
chest('tiferet_reliquary', pool((6, 9), *RICH, loot('minecraft:gold_block', 3, 1, 3)), pool(2, SUN), pool(1, loot('minecraft:enchanted_golden_apple', 1), loot('minecraft:golden_apple', 5, 2, 4)), pool(1, loot('minecraft:netherite_scrap', 3, 1, 3), {**NOTHING, 'weight': 2}))
chest('tiferet_court', pool((3, 5), *RICH), pool(1, SUN), pool(1, *HEAL))
chest('tiferet_scriptorium', pool((2, 4), loot('minecraft:book', 5, 2, 6), loot('minecraft:paper', 4, 3, 9), loot('minecraft:ink_sac', 2, 1, 4), loot('minecraft:map', 2)), pool(2, SUN), pool(1, loot(NS + 'page_of_raziel', 3), {**NOTHING, 'weight': 5}))
chest('tiferet_camp', pool((2, 4), loot('minecraft:bread', 5, 2, 5), loot('minecraft:golden_carrot', 4, 1, 4), HEAL[0]), pool((1, 3), loot('minecraft:arrow', 5, 6, 16), *LIGHTS), pool(1, SUN, loot(NS + 'grey_owls_pinion', 2, 1, 2), {**NOTHING, 'weight': 5}))
chest('tiferet_camp_barrel', pool((1, 3), loot(NS + 'heartwood_planks', 4, 4, 12), loot('minecraft:string', 3, 1, 4), loot('minecraft:gold_nugget', 3, 2, 8), loot('minecraft:glass_bottle', 2, 1, 2)))
# Netzach's: what a garden gives, and copper and emerald. The glasshouses keep the best of it.
GROWN = [loot('minecraft:apple', 4, 2, 6), loot('minecraft:sweet_berries', 4, 3, 9), loot('minecraft:honeycomb', 3, 2, 5), loot('minecraft:bone_meal', 4, 4, 12), loot('minecraft:melon_slice', 3, 3, 8)]
GREEN = [loot('minecraft:copper_ingot', 6, 4, 14), loot('minecraft:emerald', 5, 2, 8), loot('minecraft:gold_ingot', 2, 1, 5), loot('minecraft:diamond', 1, 1, 2)]
THORN = {**WET, 'modifier': {'type': 'minecraft:enchant_randomly', 'options': ['minecraft:' + e for e in ('thorns', 'looting', 'sweeping_edge', 'mending', 'unbreaking', 'fortune', 'protection', 'piercing')]}}
LIGHTERS = [loot('minecraft:flint_and_steel', 3), loot('minecraft:fire_charge', 4, 2, 6), loot('minecraft:torch', 4, 3, 9)]
chest('netzach_glasshouse', pool((3, 5), *GREEN), pool((2, 4), *GROWN), pool(1, THORN), pool(1, HEAL[0], loot('minecraft:golden_apple', 5, 1, 2)), pool(1, loot('minecraft:netherite_scrap', 1), loot(NS + 'grey_owls_pinion', 3, 1, 2), {**NOTHING, 'weight': 6}))
chest('netzach_maze', pool((3, 5), *GREEN), pool(2, THORN), pool(1, loot('minecraft:golden_apple', 5, 1, 3), loot('minecraft:totem_of_undying', 1)), pool(1, *LIGHTERS))
chest('netzach_mouth', pool((2, 4), *GREEN, loot('minecraft:bone', 4, 2, 6)), pool(1, *LIGHTERS), pool(1, THORN, {**NOTHING, 'weight': 8}))
chest('netzach_hydra', pool((4, 6), *GREEN), pool(2, THORN), pool(1, loot('minecraft:golden_apple', 4, 1, 3), loot('minecraft:diamond', 3, 2, 5)), pool(1, loot('minecraft:netherite_scrap', 2, 1, 2), loot('minecraft:enchanted_golden_apple', 1), {**NOTHING, 'weight': 3}))
chest('netzach_tower', pool((2, 3), *GREEN), pool(1, *HEAL, loot('minecraft:golden_apple', 5)), pool(1, THORN, loot(NS + 'heart_scarab', 1), loot(NS + 'mourners_veil', 1), {**NOTHING, 'weight': 4}))
chest('netzach_camp', pool((2, 4), loot('minecraft:bread', 5, 2, 5), *GROWN), pool(1, *LIGHTERS), pool((1, 3), loot('minecraft:arrow', 5, 6, 16), loot('minecraft:rotten_flesh', 5, 3, 9), loot('minecraft:copper_ingot', 3, 2, 6)), pool(1, THORN, loot(NS + 'grey_owls_pinion', 3, 1, 2), {**NOTHING, 'weight': 5}))
chest('netzach_camp_barrel', pool((1, 3), loot(NS + 'laurelwood_planks', 4, 4, 12), loot('minecraft:string', 3, 1, 4), loot('minecraft:rotten_flesh', 4, 2, 6), loot('minecraft:wheat_seeds', 3, 1, 4)))
# Yesod's: glass bottles for the dew everywhere, silver-blue things, and what sleepers carried.
BOTTLE = [loot('minecraft:glass_bottle', 6, 2, 5), loot('minecraft:candle', 2, 1, 4)]
PALE = [loot('minecraft:lapis_lazuli', 6, 5, 16), loot('minecraft:amethyst_shard', 5, 3, 9), loot('minecraft:quartz', 4, 4, 12), loot('minecraft:ender_pearl', 3, 1, 3), loot('minecraft:diamond', 2, 1, 3)]
MOONED = {**WET, 'modifier': {'type': 'minecraft:enchant_randomly', 'options': ['minecraft:' + e for e in ('feather_falling', 'soul_speed', 'respiration', 'aqua_affinity', 'depth_strider', 'mending', 'unbreaking', 'silk_touch', 'protection')]}}
chest('yesod_granary', pool((2, 4), loot('minecraft:bread', 6, 3, 8), loot('minecraft:wheat', 5, 4, 12), loot('minecraft:hay_block', 2, 1, 3)), pool((1, 3), *PALE), pool(1, *BOTTLE))
chest('yesod_stepwell', pool((3, 5), *PALE, loot('minecraft:lapis_block', 1, 1, 2)), pool(1, MOONED), pool(1, *HEAL, loot('minecraft:golden_apple', 5)), pool(1, *BOTTLE))
chest('yesod_temple', pool((3, 5), *PALE), pool(1, MOONED), pool(1, loot('minecraft:golden_apple', 4, 1, 2), loot('minecraft:experience_bottle', 4, 4, 10)), pool(1, *BOTTLE))
chest('yesod_ivory', pool((1, 3), loot('minecraft:bone', 5, 2, 7), loot(NS + 'fools_gold', 4, 2, 9), loot('minecraft:cobweb', 2, 1, 3)), pool((0, 1), *PALE))
chest('yesod_observatory', pool((2, 4), *PALE), pool((1, 2), loot('minecraft:spyglass', 3), loot('minecraft:clock', 3), loot('minecraft:compass', 2), loot('minecraft:map', 3)), pool(1, MOONED), pool(1, loot(NS + 'page_of_raziel', 3), {**NOTHING, 'weight': 5}))
chest('yesod_mount', pool((5, 7), *PALE, loot('minecraft:lapis_block', 2, 1, 3)), pool(2, MOONED), pool(1, HEAL[0], loot('minecraft:golden_apple', 4, 1, 3)), pool(1, loot('minecraft:netherite_scrap', 2, 1, 2), {**NOTHING, 'weight': 2}))
chest('yesod_house', pool((1, 3), loot('minecraft:bread', 4, 2, 5), loot('minecraft:cooked_cod', 4, 1, 4), loot('minecraft:string', 3, 1, 4), loot('minecraft:lapis_lazuli', 3, 2, 6)), pool(1, *BOTTLE))
chest('yesod_vault', pool((6, 8), *PALE, loot('minecraft:diamond', 4, 2, 5)), pool(2, MOONED), pool(1, loot('minecraft:netherite_scrap', 2, 1, 2), loot('minecraft:golden_apple', 3, 2, 3), loot('minecraft:totem_of_undying', 1)), pool(1, loot(NS + 'dew_lantern', 1), loot(NS + 'moondew', 2, 3, 6)))
chest('yesod_terrace', pool((3, 5), *PALE, loot('minecraft:obsidian', 3, 2, 6)), pool((1, 2), loot('minecraft:shulker_shell', 3), loot('minecraft:ender_pearl', 4, 2, 4)), pool(1, MOONED))
chest('yesod_wreck', pool((2, 4), *PALE, loot('minecraft:gold_ingot', 4, 2, 8), loot('minecraft:emerald', 3, 2, 6)), pool(1, MOONED, {**NOTHING, 'weight': 3}), pool((1, 2), loot('minecraft:lead', 2), loot('minecraft:prismarine_shard', 4, 2, 8), loot('minecraft:nautilus_shell', 2)))
chest('yesod_ribs', pool((3, 5), *PALE), pool(1, loot('minecraft:trident', 1), loot('minecraft:heart_of_the_sea', 2), loot('minecraft:nautilus_shell', 3, 2, 4)), pool(1, MOONED))
chest('yesod_pit', pool((6, 9), *PALE, loot('minecraft:diamond', 4, 2, 5)), pool(2, MOONED), pool(1, loot('minecraft:enchanted_golden_apple', 1), loot('minecraft:totem_of_undying', 1), loot('minecraft:golden_apple', 4, 2, 4)), pool(1, loot('minecraft:netherite_scrap', 1, 1, 3)))
chest('yesod_camp', pool(1, loot(NS + 'dew_lantern', 1), {**NOTHING, 'weight': 1}), pool((2, 4), loot('minecraft:bread', 5, 2, 5), loot('minecraft:cooked_rabbit', 4, 1, 4), HEAL[0]), pool((1, 3), loot('minecraft:arrow', 5, 6, 16), *PALE), pool(1, *BOTTLE), pool(1, MOONED, loot(NS + 'grey_owls_pinion', 2, 1, 2), {**NOTHING, 'weight': 5}))
chest('yesod_camp_barrel', pool((1, 3), *BOTTLE, loot(NS + 'laurelwood_planks', 4, 4, 12), loot('minecraft:string', 3, 1, 4), loot('minecraft:lapis_lazuli', 3, 2, 6)))
KINGLY = (loot('minecraft:gold_ingot', 4, 2, 7), loot('minecraft:iron_ingot', 4, 3, 9), loot('minecraft:diamond', 2, 1, 3), loot('minecraft:emerald', 2, 2, 5))
LIGHTS = (loot('minecraft:torch', 5, 4, 12), loot('minecraft:lantern', 2), loot('minecraft:coal', 4, 3, 8))
chest('malkuth_camp', pool((2, 3), *LIGHTS), pool((2, 4), loot('minecraft:bread', 5, 2, 5), loot('minecraft:cooked_mutton', 4, 1, 4), HEAL[0]), pool((1, 2), loot('minecraft:arrow', 5, 6, 16), *KINGLY))
chest('malkuth_camp_barrel', pool((1, 3), *LIGHTS, loot(NS + 'olive_planks', 4, 4, 12), loot('minecraft:string', 3, 1, 4)))
chest('malkuth_town', pool((1, 3), *KINGLY, loot('minecraft:rotten_flesh', 4, 1, 4), loot('minecraft:bone', 4, 1, 4)), pool(1, *LIGHTS, {**NOTHING, 'weight': 6}))
chest('malkuth_tower', pool((3, 5), *KINGLY), pool(1, loot('minecraft:golden_apple', 3, 1, 2), loot('minecraft:netherite_scrap', 2, 1, 2), loot('minecraft:spyglass', 2)), pool(1, *LIGHTS))
LETTERED = {'type': 'minecraft:item', 'name': 'minecraft:book', 'weight': 3, 'modifier': {'type': 'minecraft:enchant_with_levels', 'levels': {'type': 'minecraft:uniform', 'min': 25, 'max': 39}}}
DESK = (loot('minecraft:paper', 6, 3, 12), loot('minecraft:book', 5, 1, 4), loot('minecraft:ink_sac', 4, 1, 5), loot('minecraft:feather', 4, 1, 5), loot('minecraft:map', 1), loot('minecraft:writable_book', 2))
KEPT = (loot('minecraft:gold_ingot', 5, 2, 6), loot('minecraft:lapis_lazuli', 5, 4, 12), loot('minecraft:emerald', 3, 1, 4), loot('minecraft:diamond', 2, 1, 3), loot('minecraft:experience_bottle', 4, 2, 7))
chest('hod_room', pool((2, 4), *DESK), pool((1, 2), *KEPT), pool(1, loot(NS + 'vault_slip', 1), {**NOTHING, 'weight': 11}), pool(1, LETTERED, {**NOTHING, 'weight': 9}))
# Its chest always has a slip for a vault in it, laid away with everything else that's worn out.
chest('hod_genizah', pool((2, 4), *DESK), pool((1, 2), *KEPT), pool(1, loot(NS + 'vault_slip')), pool(1, LETTERED, {**NOTHING, 'weight': 9}))
names['item.darktorch.vault_slip'] = 'Vault Slip'
names['item.darktorch.vault_slip.lore'] = 'Admit the bearer. One visit.'
names['message.darktorch.vault'] = "It's shut. There's a slot in it, about as wide as a slip of paper."
chest('hod_hall', pool((2, 4), *KEPT), pool(1, LETTERED), pool(1, LETTERED, loot('minecraft:golden_apple', 3, 1, 2), {**NOTHING, 'weight': 4}))
chest('hod_burnt', pool((1, 3), loot('minecraft:charcoal', 6, 2, 8), loot('minecraft:gunpowder', 3, 1, 5), loot('minecraft:gold_nugget', 4, 3, 12)), pool(1, LETTERED, {**NOTHING, 'weight': 5}))
chest('hod_sealed', pool((2, 4), *KEPT), pool(1, LETTERED, {**NOTHING, 'weight': 2}), pool(1, loot(NS + 'page_of_raziel', 1), {**NOTHING, 'weight': 7}))
chest('hod_lodge', pool((2, 4), loot('minecraft:bread', 5, 2, 5), loot('minecraft:honey_bottle', 3, 1, 3), loot('minecraft:cooked_chicken', 4, 1, 4), HEAL[0]), pool((1, 3), loot('minecraft:arrow', 5, 6, 16), *LIGHTS), pool(1, *DESK))
names |= {'itemGroup.darktorch.abyss': 'Dark Torch: the Abyss', 'biome.darktorch.keter': 'Keter, the Broken Crown', 'biome.darktorch.chokmah': 'Chokmah, the Scattered Stars', 'biome.darktorch.binah': 'Binah, the Black Sea', 'relic.darktorch.floor.binah': 'Binah',
          'advancement.darktorch.black_sea': 'The Black Sea', 'advancement.darktorch.black_sea.description': 'Fall through the second veil, to where the dead are',
          'message.darktorch.abyss.going_home': 'The ring is lifting you home.',
          'item.darktorch.divine_wings.worn': 'Worn on the back, over armour',
          'item.darktorch.halo_of_flame.does': "Fire and lava can't hurt you for 90 seconds of heat. Out of it, the halo fills again in a minute.",
          'advancement.darktorch.broken_crown': 'The Broken Crown', 'advancement.darktorch.broken_crown.description': 'Fall into the Abyss. This is only the top of it',
          'advancement.darktorch.scattered_stars': 'The Scattered Stars', 'advancement.darktorch.scattered_stars.description': 'Fall through the veil beneath the Crown',
          'message.darktorch.abyss.ring_broken': "The ring isn't whole.", 'message.darktorch.abyss.ring_filled': 'Something is lying in the ring.',
          'item.darktorch.angel_core.lore_1': 'Lay a fallen halo of weeping stone, five wide within.',
          'item.darktorch.angel_core.lore_2': 'Set this in its heart, and strike it with abyssal fire.',
          'block.darktorch.set_angel_core': 'Angel Core', 'block.darktorch.abyss_gate': 'Way Down',
          'message.darktorch.abyss.no_deeper': 'The cloud has no other side yet. It lets you out where you came in.'}
# ---- The King of Tithes (abyss-chesed-spec.md 10, chesed-boss-king-of-tithes.md) ----
# Their models and pictures come from tools/draw_throne_hall.py.
FACE_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}


def turned(ref, f):
    return {'model': MOD + ref, **({'y': FACE_Y[f]} if FACE_Y[f] else {})}


state('tithe_coffer', {'variants': {f'facing={f},lit={lit}': turned('tithe_coffer' + ('_lit' if lit == 'true' else ''), f) for f in FACE_Y for lit in ('false', 'true')}})
item('tithe_coffer', MOD + 'tithe_coffer')
named('tithe_coffer', pickaxe)
drops('tithe_coffer', condition=False)
state('throne_marble', {'variants': {f'piece={p}': {'model': MOD + 'throne_' + ('marble' if p == 'plain' else p)} for p in ('plain', 'gilded', 'crowned', 'storm', 'bolt', 'pillar', 'capital', 'point')}})
item('throne_marble', MOD + 'throne_marble')
named('throne_marble', pickaxe)
drops('throne_marble')
state('hall_window', {'variants': {'lit=false': {'model': MOD + 'hall_window'}, 'lit=true': {'model': MOD + 'hall_window_lit'}}})
named('hall_window')
state('rod_rack', {'variants': {f'facing={f},rods={n}': turned(f'rod_rack_{n}', f) for f in FACE_Y for n in range(7)}})
named('rod_rack')
state('bread_and_wine', {'variants': {'': {'model': MOD + 'bread_and_wine'}}})
named('bread_and_wine', name='Bread and Wine')
# (The mining tags were written above, before this section: write the pickaxe's again with these in.)
write(D / 'tags/block/abyss/mineable_pickaxe.json', {'values': sorted(pickaxe)})
# What an offering is worth goes by these tags (Worth.java). PROVISIONAL lists, for Balance.
TITHE = {
    'insult': ['spider_eye', 'rotten_flesh', 'poisonous_potato', 'fermented_spider_eye', 'pufferfish', 'suspicious_stew', 'bone', 'string'],
    'food': ['bread', 'apple', 'carrot', 'potato', 'baked_potato', 'beetroot', 'wheat', 'melon_slice', 'sweet_berries', 'cooked_beef', 'cooked_porkchop', 'cooked_chicken', 'cooked_mutton',
             'cooked_cod', 'cooked_salmon', 'cookie', 'pumpkin_pie', 'cake', 'honey_bottle', 'mushroom_stew', 'rabbit_stew', 'beetroot_soup', 'milk_bucket', 'egg', 'sugar'],
    'metal': ['iron_ingot', 'copper_ingot', 'gold_ingot', 'iron_block', 'gold_nugget', 'raw_iron', 'raw_gold', 'raw_copper'],
    'manna': [NS + 'manna', NS + 'blue_lotus', NS + 'mercy_blossom'],
    'gem': ['diamond', 'emerald', 'amethyst_shard', 'lapis_lazuli', 'quartz', 'prismarine_crystals', NS + 'chashmal_shard', 'golden_apple', 'golden_carrot', 'glistering_melon_slice'],
    'rare': ['netherite_ingot', 'netherite_scrap', 'diamond_block', 'emerald_block', 'gold_block', 'enchanted_golden_apple', 'nether_star', 'heart_of_the_sea', 'totem_of_undying', 'echo_shard', 'ghast_tear'],
}
for kind, ids in TITHE.items():
    write(D / f'tags/item/tithe/{kind}.json', {'values': [i if ':' in i else 'minecraft:' + i for i in ids]})
# The King's hoard: dropped by him and given for a Royal offering, never in chests. PROVISIONAL rolls, for Balance;
# the relics' rates are the Relics thread's to set (they ask that none be retuned yet).
chest('king_hoard', pool(1, loot('minecraft:gold_ingot', 8, 3, 9), loot('minecraft:diamond', 5, 1, 3), loot('minecraft:emerald', 5, 2, 6), loot(NS + 'manna', 6, 2, 6),
                         loot('minecraft:golden_apple', 4, 1, 2), loot(NS + 'chashmal_shard', 4, 2, 5), loot('minecraft:copper_ingot', 4, 4, 12), loot('minecraft:lightning_rod', 2, 1, 3),
                         loot(NS + 'quality_of_mercy', 1, **CLAIM), loot(NS + 'keraunos', 1, **CLAIM), {**NOTHING, 'weight': 2}))
names |= {'entity.darktorch.king_of_tithes': 'Malki-Tzedek, the King of Tithes', 'entity.darktorch.king_cloud': 'Cloud of the King of Tithes', 'effect.darktorch.anointed': 'Anointed', 'block.darktorch.throne_marble': 'Throne Marble',
          'container.darktorch.tithe_coffer': 'Tithe Coffer', 'gui.darktorch.tithe.offer': 'Offer these items', 'gui.darktorch.tithe.worth': 'Worth: %s (%s)',
          'tithe.darktorch.insult': 'Insult', 'tithe.darktorch.paltry': 'Paltry', 'tithe.darktorch.fair': 'Fair', 'tithe.darktorch.generous': 'Generous', 'tithe.darktorch.royal': 'Royal',
          'message.darktorch.king.demands': 'The King demands his tenth. Pay it at the Coffer.', 'message.darktorch.king.paid': 'The tenth is paid.',
          'message.darktorch.king.tenth_taken': 'Unpaid. The King has taken a tenth of you.', 'message.darktorch.king.not_twice': 'You paid the last tenth. Someone else must pay this one.',
          'message.darktorch.king.storm_broken': 'The storm has spent itself. He rises from the throne.', 'message.darktorch.king.he_owes': 'Now the King owes his own tenth.',
          'message.darktorch.king.he_staggers': 'He did not pay. The bolt falls on him.', 'message.darktorch.king.mercy': 'He should have fallen. He kneels, and sets out bread and wine.',
          'message.darktorch.king.spared': 'You ate at his table. He is gone, and his favour stays with you.', 'message.darktorch.king.oiled': 'The oil holds your wings down.',
          'message.darktorch.king.dead': 'This palace is dead. Nobody takes offerings here now.', 'message.darktorch.king.wait': 'You have given here lately. Come back in %s hours.',
          'message.darktorch.king.due_lifted': 'The cloud over you thins and is gone. Your due is paid.', 'message.darktorch.king.offered': 'The Coffer takes it. %s.',
          'message.darktorch.king.favour.1': "The King's favour: your mercy comes back sooner.", 'message.darktorch.king.favour.2': "The King's favour: the storm spares you, and your mercy comes back sooner.",
          'message.darktorch.king.favour.3': "The King's royal favour, and a gift from his hoard."}
# ---- Gevurah's court (gevurah-boss-trial.md, gevurah-boss-seraph.md) ----
# Judgment: the court's own damage, which fire resistance does not stop (it is in no fire tag).
write(D / 'damage_type/judgment.json', {'exhaustion': 0.1, 'message_id': 'darktorch.judgment', 'scaling': 'never'})
# Drawn by tools/draw_seraphs_coal.py.
write(A / 'models/item/abyss/seraphs_coal.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': ITEM + 'seraphs_coal'}})
item('seraphs_coal', ITEM + 'seraphs_coal')
item('seraph_spawn_egg', 'minecraft:item/blaze_spawn_egg')
write(D / 'loot_table/entities/seraph.json', {'type': 'minecraft:entity', 'random_sequence': NS + 'entities/seraph', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': NS + 'pale_ash', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}}}]}]})
names |= {'entity.darktorch.seraph': 'Seraph', 'entity.darktorch.seraphs_coal': "Seraph's Coal", 'item.darktorch.seraphs_coal': "Seraph's Coal", 'item.darktorch.seraph_spawn_egg': 'Seraph Spawn Egg',
          'effect.darktorch.cleansed': 'Cleansed', 'death.attack.darktorch.judgment': '%1$s was judged', 'death.attack.darktorch.judgment.player': '%1$s was judged by %2$s'}
# The Bailiff: STAND-IN egg; he drops a little iron, and now and then a length of his chain.
item('bailiff_spawn_egg', 'minecraft:item/vindicator_spawn_egg')
item('accuser_spawn_egg', 'minecraft:item/evoker_spawn_egg')
item('executioner_spawn_egg', 'minecraft:item/ravager_spawn_egg')
write(D / 'loot_table/entities/bailiff.json', {'type': 'minecraft:entity', 'random_sequence': NS + 'entities/bailiff', 'pools': [
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:iron_nugget', 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 1, 'max': 4}}}]},
    {'rolls': 1, 'condition': {'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:killed_by_player'}, {'type': 'minecraft:random_chance', 'chance': 0.25}]},
     'entries': [{'type': 'minecraft:item', 'name': 'minecraft:iron_chain'}]}]})
names |= {'entity.darktorch.bailiff': 'Bailiff', 'entity.darktorch.bailiffs_hook': "Bailiff's Hook", 'entity.darktorch.bailiffs_stake': "Bailiff's Stake",
          'item.darktorch.bailiff_spawn_egg': 'Bailiff Spawn Egg', 'entity.darktorch.accuser': 'The Accuser', 'entity.darktorch.executioner': 'The Executioner', 'item.darktorch.executioner_spawn_egg': 'Executioner Spawn Egg', 'entity.darktorch.executioners_shackles': 'Shackles', 'entity.darktorch.fire_mark': 'Mark of Fire', 'item.darktorch.accuser_spawn_egg': 'Accuser Spawn Egg'}
# The trial. Drawn by tools/draw_trial.py.
# Flags with a worn, a cracked and, now and then, a marked one among them.
state('tribunal_stone', {'variants': {'': [{'model': model(b, {'parent': MC + 'cube_all', 'textures': {'all': TEX + b}}), 'weight': w}
                                           for b, w in (('tribunal_stone', 48), ('tribunal_stone_worn', 7), ('tribunal_stone_cracked', 5), ('tribunal_stone_marked', 1))]}})
item('tribunal_stone', MOD + 'tribunal_stone')
# The grate stands like iron bars do, in its own iron.
bars = json.loads(Path('tools/iron_bars_state.json').read_text())
for part in bars['multipart']:
    kind = part['apply']['model'].removeprefix(MC + 'iron_bars_')
    part['apply']['model'] = model('tribunal_grate_' + kind, {'parent': MC + 'iron_bars_' + kind, 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'tribunal_iron', 'bars': TEX + 'tribunal_grate', 'edge': TEX + 'tribunal_iron'}})
state('tribunal_grate', bars)
write(A / 'models/item/abyss/tribunal_grate.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': TEX + 'tribunal_grate'}})
item('tribunal_grate', ITEM + 'tribunal_grate')


def piece(texture, frm, to, uv=None, turn=None, faces='nsewud', glow=False):
    """One box of a trial block, its picture laid on by its own measure unless uv says otherwise."""
    names_ = {'n': 'north', 's': 'south', 'e': 'east', 'w': 'west', 'u': 'up', 'd': 'down'}
    size = [min(16, b - a) for a, b in zip(frm, to)]
    flat_ = {'n': size[:2], 's': size[:2], 'e': size[2:] + size[1:2], 'w': size[2:] + size[1:2], 'u': [size[0], size[2]], 'd': [size[0], size[2]]}
    e = {'from': list(frm), 'to': list(to), 'faces': {names_[f]: {'texture': texture, 'uv': uv[f] if uv and f in uv else [0, 0] + flat_[f]} for f in faces}}
    if turn:
        e['rotation'] = turn
    if glow:
        e['light_emission'] = 15
        e['shade'] = False
    return e


# The chopping block, with the axe left standing in it.
tilt = {'origin': [8, 16, 8], 'axis': 'z', 'angle': -22.5}
m = model('chopping_block', {'parent': MC + 'block', 'textures': {'particle': TEX + 'chopping_block_side', 'side': TEX + 'chopping_block_side', 'top': TEX + 'chopping_block_top', 'axe': TEX + 'headsman_axe', 'haft': TEX + 'stripped_emberwood_log'}, 'elements': [
    box({f: '#top' if f in ('up', 'down') else '#side' for f in FACES}),
    piece('#axe', (2, 14, 10.5), (10, 25, 11.5), {'n': [3, 5, 11, 16], 's': [3, 5, 11, 16]}, tilt), piece('#axe', (0.5, 14, 10.7), (2, 20, 11.3), {'n': [0, 10, 2, 16], 's': [0, 10, 2, 16]}, tilt),
    piece('#axe', (4.5, 22, 9.5), (7.5, 26, 12.5), None, tilt), piece('#haft', (7.5, 23.2, 10.2), (30, 24.8, 11.8), None, tilt), piece('#axe', (30, 22.8, 9.8), (31, 25.2, 12.2), None, tilt)]})
bare = model('chopping_block_bare', {'parent': MC + 'cube_column', 'textures': {'end': TEX + 'chopping_block_top', 'side': TEX + 'chopping_block_side'}})
state('chopping_block', {'variants': {'axe=true': {'model': m}, 'axe=false': {'model': bare}}})
item('chopping_block', m)
# The gong: a disc of beaten iron. At the ring it hangs in the great frame; in the arena it brings its own.
DISC = [(1, 5, 6), (2, 3, 10), (3, 2, 12), (5, 1, 14), (11, 2, 12), (13, 3, 10), (14, 5, 6)]
HIGH = [1, 1, 2, 6, 2, 1, 1]
disc = [piece('#gong', (x, y, 7), (x + w, y + h, 9), {'n': [x, 16 - y - h, x + w, 16 - y], 's': [x, 16 - y - h, x + w, 16 - y], 'e': [15, 5, 16, 5 + h], 'w': [0, 5, 1, 5 + h], 'u': [x, 0, x + w, 1], 'd': [x, 15, x + w, 16]}) for (y, x, w), h in zip(DISC, HIGH)]
disc += [piece('#gong', (6, 6, 6), (10, 10, 10), {f: [6, 6, 10, 10] for f in 'nsewud'}), piece('#iron', (7.25, 14.5, 7.25), (8.75, 16, 8.75))]
frame = [piece('#wood', (x, 0, 6.5), (x + 3, 23, 9.5)) for x in (-4, 17)] + [piece('#iron', (x - 0.5, 0, 3), (x + 3.5, 2, 13)) for x in (-4, 17)]
frame += [piece('#wood', (-7, 19, 6.75), (23, 22, 9.25)), piece('#iron', (7.25, 15.5, 7.25), (8.75, 19.5, 8.75))] + [piece('#iron', (x, 18.5, 6.25), (x + 1, 22.5, 9.75)) for x in (-6, 21)]
looks = {'particle': TEX + 'tribunal_iron', 'gong': TEX + 'trial_gong', 'iron': TEX + 'tribunal_iron', 'wood': TEX + 'stripped_emberwood_log'}
hung = model('trial_gong', {'parent': MC + 'block', 'textures': looks, 'elements': disc})
stood = model('trial_gong_standing', {'parent': MC + 'block', 'textures': looks, 'elements': disc + frame})
state('trial_gong', {'variants': {f'axis={a},standing={str(up).lower()}': {'model': stood if up else hung, **({'y': 90} if a == 'z' else {})} for a in 'xz' for up in (False, True)}})
item('trial_gong', hung)
# The door out: an iron frame standing alone, its door ajar, and nothing in it but light.
swing = {'origin': [9, 8, 14], 'axis': 'y', 'angle': -45}
looks = {'particle': TEX + 'tribunal_iron', 'iron': TEX + 'tribunal_iron'}
sides = [piece('#iron', (6, 0, z), (10, 16, z + 3)) for z in (-1, 14)]
across = {'e': [2, 0, 14, 16], 'w': [2, 0, 14, 16]}
low = model('trial_door', {'parent': MC + 'block', 'textures': looks | {'leaf': TEX + 'trial_door_leaf', 'light': TEX + 'trial_door_light'}, 'elements': sides + [
    piece('#light', (7.5, 0, 2), (8.5, 16, 14), across, faces='ew', glow=True), piece('#leaf', (9, 0, 2), (10.5, 16, 14), across, swing), piece('#iron', (4.5, 0, -2), (11.5, 1, 18))]})
high = model('trial_door_top', {'parent': MC + 'block', 'textures': looks | {'leaf': TEX + 'trial_door_leaf_top', 'light': TEX + 'trial_door_light_top'}, 'elements': [
    piece('#iron', (6, 0, z), (10, 13, z + 3)) for z in (-1, 14)] + [piece('#light', (7.5, 0, 2), (8.5, 13, 14), {'e': [2, 3, 14, 16], 'w': [2, 3, 14, 16]}, faces='ew', glow=True),
    piece('#leaf', (9, 0, 2), (10.5, 13, 14), {'e': [2, 3, 14, 16], 'w': [2, 3, 14, 16]}, swing), piece('#iron', (5.5, 13, -2), (10.5, 16, 18))]})
state('trial_door', {'variants': {'half=lower': {'model': low}, 'half=upper': {'model': high}}})
item('trial_door', low)
# The winnings: a strongbox with the court's seal on every side.
seal = {f: [0, 0, 8, 8] for f in 'nsew'}
m = model('trial_rewards', {'parent': MC + 'block', 'textures': {'particle': TEX + 'trial_rewards_side', 'side': TEX + 'trial_rewards_side', 'top': TEX + 'trial_rewards_top', 'iron': TEX + 'tribunal_iron', 'seal': TEX + 'trial_rewards_seal'}, 'elements': [
    piece('#side', (1.5, 1, 1.5), (14.5, 10, 14.5), {f: [1.5, 6, 14.5, 15] for f in 'nsew'}), piece('#top', (1, 10, 1), (15, 14, 15), {f: [1, 0, 15, 4] for f in 'nsew'} | {'u': [1, 1, 15, 15]}), piece('#top', (2, 14, 2), (14, 15, 14), {f: [2, 1, 14, 2] for f in 'nsew'} | {'u': [2, 2, 14, 14]})]
    + [piece('#iron', (x, 0, z), (x + 3, 2, z + 3)) for x in (0.75, 12.25) for z in (0.75, 12.25)]
    + [piece('#seal', (6, 7, 0.4), (10, 11.5, 1.4), seal, faces='newud'), piece('#seal', (6, 7, 14.6), (10, 11.5, 15.6), seal, faces='sewud'), piece('#seal', (0.4, 7, 6), (1.4, 11.5, 10), seal, faces='wnsud'), piece('#seal', (14.6, 7, 6), (15.6, 11.5, 10), seal, faces='ensud')]})
state('trial_rewards', {'variants': {'': {'model': m}}})
item('trial_rewards', m)
names |= {'block.darktorch.tribunal_stone': 'Tribunal Stone', 'block.darktorch.tribunal_grate': 'Tribunal Grate', 'block.darktorch.chopping_block': 'Chopping Block',
          'block.darktorch.trial_gong': 'Trial Gong', 'block.darktorch.trial_door': 'The Door Out', 'block.darktorch.trial_rewards': 'Trial Winnings',
          'container.darktorch.trial_rewards': 'Your Winnings',
          'message.darktorch.trial.ask': 'Begin trial by combat?', 'message.darktorch.trial.session': 'A trial is in session.',
          'message.darktorch.trial.next': 'Strike the gong for the next round.', 'message.darktorch.trial.wait': 'This court will not hear you again for %s more hours.',
          'message.darktorch.trial.begin': 'Trial by combat.', 'message.darktorch.trial.no_way_out': 'There is no way out in the middle of a round.',
          'message.darktorch.trial.round_won': 'Round %s is won. Strike the gong for the next, or take the door out with your winnings.',
          'message.darktorch.trial.sentence': 'Carry out the sentence.',
          'message.darktorch.trial.last_won': 'Round %s is won, and the court will hear no more today. Take the door out with your winnings.',
          'message.darktorch.trial.won': 'Your winnings wait in the chest by the gong.', 'message.darktorch.trial.left': 'You leave the court with nothing.'}
# Each round's winnings (starting values for Balance).
def ore(n, item, lo, hi):
    return {'type': 'minecraft:item', 'name': item, 'weight': n, 'modifier': {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}}
write(D / 'loot_table/trial/round1.json', {'type': 'minecraft:chest', 'random_sequence': NS + 'trial/round1', 'pools': [
    {'rolls': 4, 'entries': [ore(3, 'minecraft:gold_nugget', 4, 12), ore(3, 'minecraft:quartz', 4, 10), ore(2, 'minecraft:blaze_rod', 1, 3), ore(2, 'minecraft:magma_cream', 2, 5),
                             ore(1, 'minecraft:ghast_tear', 1, 1), ore(2, 'minecraft:nether_wart', 3, 8)]}]})
write(D / 'loot_table/trial/round2.json', {'type': 'minecraft:chest', 'random_sequence': NS + 'trial/round2', 'pools': [
    {'rolls': 4, 'entries': [ore(3, 'minecraft:iron_ingot', 3, 8), ore(3, 'minecraft:gold_ingot', 2, 6), ore(1, 'minecraft:diamond', 1, 2), ore(2, 'minecraft:redstone', 4, 10)]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': NS + 'talion', 'weight': 1, **CLAIM}, {'type': 'minecraft:empty', 'weight': 4}]}]})
write(D / 'loot_table/trial/round3.json', {'type': 'minecraft:chest', 'random_sequence': NS + 'trial/round3', 'pools': [
    {'rolls': 5, 'entries': [ore(3, 'minecraft:iron_ingot', 4, 10), ore(3, 'minecraft:gold_ingot', 3, 8), ore(2, 'minecraft:diamond', 1, 3), ore(1, 'minecraft:netherite_scrap', 1, 1)]},
    # A lesser relic roll. The second Link of the Golden Chain joins it when that relic is built.
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': NS + r, 'weight': 1, **CLAIM} for r in ('mourners_veil', 'heart_scarab', 'ring_of_mars', 'empedocles_sandal')]
                            + [{'type': 'minecraft:empty', 'weight': 8}]}]})
# Round 5: the Executioner's winnings. Their amounts are still open (G8); the Red Death is rare.
write(D / 'loot_table/trial/round5.json', {'type': 'minecraft:chest', 'random_sequence': NS + 'trial/round5', 'pools': [
    {'rolls': 6, 'entries': [ore(3, 'minecraft:diamond', 2, 5), ore(3, 'minecraft:netherite_scrap', 1, 3), ore(1, 'minecraft:netherite_ingot', 1, 1)]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': NS + 'red_death', 'weight': 1, **CLAIM}, {'type': 'minecraft:empty', 'weight': 19}]}]})
# Round 4: a relic roll that can give the Breastplate of Judgment, which joins it when that relic is built.
write(D / 'loot_table/trial/round4.json', {'type': 'minecraft:chest', 'random_sequence': NS + 'trial/round4', 'pools': [
    {'rolls': 6, 'entries': [ore(3, 'minecraft:gold_ingot', 4, 10), ore(3, 'minecraft:diamond', 1, 4), ore(2, 'minecraft:netherite_scrap', 1, 2), ore(1, 'minecraft:ancient_debris', 1, 1)]},
    {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': NS + r, 'weight': 1, **CLAIM} for r in ('mourners_veil', 'heart_scarab', 'ring_of_mars', 'empedocles_sandal')]
                            + [{'type': 'minecraft:empty', 'weight': 2}]}]})

# ---- Creatures of tools/kin.py: vanilla's bodies, reskinned, with something of their own ----


def kin(mob, *pools):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    egg = f'{mob}_spawn_egg'
    write(A / f'models/item/abyss/{egg}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}item/{egg}'}})
    item(egg, ITEM + egg)
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': list(pools)})


def rarely(chance, *entries):
    return {**pool(1, *entries), 'condition': {'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:killed_by_player'}, CHANCE(chance)]}}


kin('snuffer', pool(1, loot('minecraft:gunpowder', 1, 1, 3)), rarely(0.3, loot('minecraft:candle', 2, 1, 3), loot('minecraft:gold_ingot', 1, 1, 2)))
kin('pitch_creeper', pool(1, loot('minecraft:gunpowder', 2, 1, 3), loot('minecraft:coal', 3, 2, 5)))
kin('lamp_bearer', pool(1, loot('minecraft:lantern', 1)), pool(1, loot('minecraft:rotten_flesh', 1, 1, 2), {**NOTHING, 'weight': 1}))
kin('torch_eater', pool(1, loot('minecraft:charcoal', 1, 1, 4)), rarely(0.15, loot('minecraft:diamond', 1, 1, 2)))
kin('blind_archer', pool(1, loot('minecraft:bone', 2, 1, 2), loot('minecraft:arrow', 2, 2, 5)), rarely(0.2, loot('minecraft:raw_gold', 1, 1, 3)))
kin('pitch_bow', pool(1, loot('minecraft:bone', 2, 1, 2), loot('minecraft:arrow', 2, 2, 5)), pool(1, loot('minecraft:torch', 2, 1, 4), {**NOTHING, 'weight': 1}))
kin('shade_spider', pool(1, loot('minecraft:string', 3, 2, 4), loot('minecraft:ink_sac', 2, 1, 3)))
kin('dark_walker', pool(1, loot('minecraft:ender_pearl', 2, 1, 2), loot('minecraft:stick', 1, 2, 6)), rarely(0.25, loot('minecraft:diamond', 1, 1, 3)))
kin('night_hag', pool(1, loot('minecraft:phantom_membrane', 1, 1, 3)))
kin('unicorn', pool(1, loot('minecraft:leather', 1, 1, 3)))
kin('cinder_mite', pool(1, loot('minecraft:blaze_powder', 1), {**NOTHING, 'weight': 5}))
kin('blackwater_bogged', pool(1, loot('minecraft:bone', 2, 1, 2), loot('minecraft:arrow', 2, 2, 5)), rarely(0.2, loot('minecraft:tipped_arrow', 1, 1, 2)))
kin('frozen', pool(1, loot('minecraft:rotten_flesh', 1, 1, 2)), pool(1, loot('minecraft:ice', 1, 1, 2), {**NOTHING, 'weight': 1}))
kin('dew_bee')
kin('tree_serpent')
kin('grey_owl', pool(1, loot('minecraft:feather', 1, 1, 2)))
kin('glimmer_beetle', pool(1, loot(NS + 'star_speck', 1), {**NOTHING, 'weight': 2}))
kin('wheel_mite')
kin('sin_eater', pool(1, loot('minecraft:bread', 1, 1, 3)))
kin('black_dog')
kin('pale_fish', pool(1, loot(NS + 'pale_fish', 1)))
for deer in ('white_hart', 'golden_deer'):
    kin(deer, pool(1, loot('minecraft:leather', 1, 1, 2)), pool(1, loot('minecraft:mutton', 1, 1, 2)))
kin('peacock', pool(1, loot('minecraft:feather', 1, 1, 4)))
kin('sword_crow', pool(1, loot('minecraft:feather', 1), loot('minecraft:gold_nugget', 1, 1, 2)))
kin('mill_sheep', pool(1, loot('minecraft:white_wool', 1)), pool(1, loot('minecraft:mutton', 1, 1, 2)), pool(1, loot('minecraft:stick', 1, 1, 3)))
kin('moon_dog')
kin('enchanter')
kin('drowned_moth')
kin('filer', pool(1, loot('minecraft:clay_ball', 1, 1, 2)), pool(1, loot('minecraft:paper', 1)))
kin('shelver', pool(1, loot('minecraft:book', 1, 3, 5)), pool(1, loot('minecraft:clay_ball', 1, 6, 12)), rarely(0.35, loot('minecraft:gold_ingot', 1, 2, 4)))
kin('bookworm', pool(1, loot('minecraft:string', 1, 0, 2)))
kin('wall_ear')
kin('paper_skeleton', pool(1, loot('minecraft:paper', 1, 1, 3)), pool(1, loot('minecraft:bone', 1, 0, 2)))
kin('ink_silverfish', pool(1, loot('minecraft:ink_sac', 1), {**NOTHING, 'weight': 1}))
names['entity.darktorch.writing_hand'] = 'Writing Hand'
names['item.darktorch.letter_knife'] = 'Letter Knife'
names['item.darktorch.slip'] = 'Filed: %s (%s)'
names['item.darktorch.slip.at'] = 'At %s, %s, %s'
item('letter_knife', ITEM + 'letter_knife')
write(A / 'models/item/abyss/letter_knife.json', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': NS + 'item/letter_knife'}})
kin('ivory_hare', pool(1, loot(NS + 'ivory', 1, 1, 2)))
kin('ivory_selenite', pool(1, loot(NS + 'ivory', 1, 1, 3)))
names['item.darktorch.pale_fish'] = 'Pale Fish'
item('pale_fish', ITEM + 'pale_fish')
write(A / 'models/item/abyss/pale_fish.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': NS + 'item/pale_fish'}})
kin('city_cat', pool(1, loot('minecraft:string', 1, 0, 2)))
names['item.darktorch.scrap'] = 'Scrap of Paper'
names['book.darktorch.reader'] = 'The eye is not satisfied with seeing, nor the ear filled with hearing.\n\nThe eye is not satisfied with seeing, nor the ear filled with hearing.'
for k, line in enumerate(('Of making many books there is no end.', 'He that increaseth knowledge increaseth sorrow.', 'That which is far off, and exceeding deep, who can find it out?', 'A fool also is full of words.')):
    names[f'item.darktorch.scrap.{k}'] = line
write(RES / 'data/minecraft/tags/entity_type/beehive_inhabitors.json', {'values': [NS + 'dew_bee']})
state('passing_light', {'variants': {'': {'model': model('passing_light', {'textures': {'particle': TEX + 'kingdomstone'}})}}})
named('passing_light', name='Light')
flame = [{'from': [0.8, 1.5, z], 'to': [15.2, 13, z], 'shade': False, 'light_emission': 15, 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45, 'rescale': True}, 'faces': {f: {'uv': [0, 3, 16, 16], 'texture': '#fire'} for f in ('north', 'south')}} for z in (8,)]
flame += [{**flame[0], 'rotation': {**flame[0]['rotation'], 'angle': -45}}]
top = {'from': [0, 0, 0], 'to': [16, 2, 16], 'light_emission': 12, 'faces': {'up': {'texture': '#pitch'}, 'down': {'texture': '#pitch', 'cullface': 'down'}, **{f: {'uv': [0, 14, 16, 16], 'texture': '#pitch', 'cullface': f} for f in ('north', 'south', 'east', 'west')}}}
spilt = {'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + 'burning_pitch', 'pitch': TEX + 'burning_pitch', 'fire': MC + 'fire_0'}}
state('spilt_pitch', {'variants': {'': [{'model': model('spilt_pitch', {**spilt, 'elements': [top]}), 'weight': 2}, {'model': model('spilt_pitch_burning', {**spilt, 'elements': [top, *flame]}), 'weight': 3}]}})
named('spilt_pitch')

extra = Path('tools/abyss_names.json')
if extra.exists():
    names |= json.loads(extra.read_text())
write(RES / 'assets/darktorch_abyss/lang/en_us.json', dict(sorted(names.items())))
print(len(names), 'names,', len(pickaxe) + len(shovel) + len(axe), 'minable blocks')

# ---- Reaching each floor ----

above = 'wheels_within_wheels'
for floor, icon in (('broken_crown', 'halo_stone'), ('scattered_stars', 'starry_sagestone'), ('black_sea', 'headstone'), ('unknowing', 'veilbark'), ('drowned_mercy', 'chashmal_shard'), ('furnace', 'brimstone'), ('heart', 'heart_gold'), ('dead_garden', 'briar')):
    write(D / f'advancement/{floor}.json', {'parent': NS + above, 'display': {'icon': {'id': NS + icon}, 'title': {'translate': 'advancement.darktorch.' + floor},
          'description': {'translate': 'advancement.darktorch.' + floor + '.description'}, 'frame': 'task', 'show_toast': True, 'announce_to_chat': True, 'hidden': True},
          'criteria': {'reached': {'trigger': 'minecraft:impossible'}}})
    above = floor
