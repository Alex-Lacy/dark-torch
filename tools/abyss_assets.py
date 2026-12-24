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


def wood(name, glow=None):
    tag('block/logs', NS + name + '_log')
    tag('item/logs', NS + name + '_log')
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
for look, top in (('none', 'pale_ash'), ('fresh', 'trodden_ash'), ('faint', 'trodden_ash_faint'), ('old', 'trodden_ash_faint')):
    if look == 'old':
        for n in range(1, 9):
            ash[f'layers={n},print=old'] = ash[f'layers={n},print=faint']
        continue
    for n in range(1, 9):
        h = n * 2
        e = {'from': [0, 0, 0], 'to': [16, h, 16], 'faces': {'down': {'uv': [0, 0, 16, 16], 'texture': '#ash', 'cullface': 'down'}, 'up': {'uv': [0, 0, 16, 16], 'texture': '#top', **({'cullface': 'up'} if n == 8 else {})},
             **{f: {'uv': [0, 16 - h, 16, 16], 'texture': '#ash', 'cullface': f} for f in ('north', 'south', 'west', 'east')}}}
        m = model(f'pale_ash_{look}_{n}', {'parent': MC + 'block', 'textures': {'particle': TEX + 'pale_ash', 'ash': TEX + 'pale_ash', 'top': TEX + top}, 'elements': [e]})
        # Untrodden ash turns at random, so a drift shows no grid. Prints keep one heading.
        ash[f'layers={n},print={look}'] = [{'model': m, **({'y': y} if y else {})} for y in (0, 90, 180, 270)] if look == 'none' else {'model': m}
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

column('veilbark', 'veilbark', 'crownwood_log_top', 'veilbark_glow', drop=False)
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
write(D / 'tags/item/ebonwood_logs.json', {'values': [NS + 'ebonwood_log', NS + 'stripped_ebonwood_log']})
wood('ebonwood')
plant('weeping_strands')
drops('weeping_strands')
plant('asphodel', 'asphodel_glow')
drops('asphodel')
state('mourner', {'variants': {'': {'model': model('mourner', {'textures': {'particle': TEX + 'black_sand'}})}}})
item('mourner', stones[2])
names['block.darktorch.mourner'] = 'Mourner'

for mob, base in (('shrouded_zombie', 'zombie'), ('shrouded_drowned', 'drowned'), ('shrouded_skeleton', 'skeleton'), ('shroud', 'phantom')):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    item(mob + '_spawn_egg', f'minecraft:item/{base}_spawn_egg')
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': [
        {'rolls': 1, 'entries': [{'type': 'minecraft:loot_table', 'value': f'minecraft:entities/{base}'}]},
        {'rolls': 1, 'condition': {'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:killed_by_player'}, CHANCE(0.02)]}, 'entries': [{'type': 'minecraft:item', 'name': NS + 'mourners_veil'}]}]})

# ---- Da'at ----

cube('deep', drop=False, name='The Deep')
cube('hollow', drop=False)
state('hollow', {'variants': {'': {'model': model('hollow', {'parent': MC + 'block', 'textures': {'particle': TEX + 'hollow', 'all': TEX + 'hollow'}, 'elements': [box('#all', True)]})}}})
for b in ('deep', 'hollow'):
    (A / f'items/{b}.json').unlink()
# The false things wear the game's own textures. Da'at has no colour, so they needn't match anything else in it.
FALSE = {'stone': 'stone', 'earth': 'coarse_dirt', 'planks': 'spruce_planks', 'leaves': 'azalea_leaves'}
for of, tex in FALSE.items():
    state('doubt_' + of, {'variants': {'': {'model': model('doubt_' + of, {'parent': MC + 'cube_all', 'textures': {'all': MC + tex}, **({'render_type': 'minecraft:cutout'} if of == 'leaves' else {})})}}})
state('doubt_log', {'variants': {'': {'model': MC + 'spruce_log'}}})
state('doubt_bush', {'variants': {'': {'model': MC + 'dead_bush'}}})
state('doubt_lantern', {'variants': {'': {'model': MC + 'lantern_hanging'}}})
state('doubt_chest', {'variants': {'': {'model': MC + 'chest'}}})
names |= {f'block.darktorch.doubt_{of}': 'Doubt' for of in (*FALSE, 'log', 'bush', 'lantern', 'chest')}
names |= {'entity.darktorch.ferryman': 'The Ferryman', 'message.darktorch.ferryman.fare': 'He holds out his hand. Two obols: one for each eye.'}

# ---- Chesed ----

for b in ('mercystone', 'polished_mercystone', 'mercystone_bricks', 'mossy_mercystone_bricks', 'palace_marble', 'polished_palace_marble', 'chiseled_palace_marble'):
    cube(b, tool=pickaxe)
shaped('polished_mercystone', NS + 'polished_mercystone', 4, ['##', '##'], {'#': NS + 'mercystone'})
shaped('mercystone_bricks', NS + 'mercystone_bricks', 4, ['##', '##'], {'#': NS + 'polished_mercystone'})
shaped('polished_palace_marble', NS + 'polished_palace_marble', 4, ['##', '##'], {'#': NS + 'palace_marble'})
shaped('chashmal_cluster', NS + 'chashmal_cluster', 1, ['##', '##'], {'#': NS + 'chashmal_shard'})
write(D / 'recipe/abyss/mossy_mercystone_bricks.json', {'type': 'minecraft:crafting_shapeless', 'category': 'building', 'ingredients': [NS + 'mercystone_bricks', NS + 'dew_moss'], 'result': {'id': NS + 'mossy_mercystone_bricks'}})
for of, to in (('mercystone', 'polished_mercystone'), ('mercystone', 'mercystone_bricks'), ('palace_marble', 'polished_palace_marble'), ('palace_marble', 'chiseled_palace_marble'), ('palace_marble', 'palace_marble_pillar')):
    cut(of, to)
family('mercystone', 'mercystone', pickaxe)
family('mercystone_brick', 'mercystone_bricks', pickaxe, sources=('mercystone',))
family('palace_marble', 'palace_marble', pickaxe, False)
column('palace_marble_pillar', 'palace_marble_pillar', 'palace_marble_pillar_top', tool=pickaxe)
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
    item(mob + '_spawn_egg', f'minecraft:item/{base}_spawn_egg')
    if mob == 'chashmal':
        pools = [SHARD({'type': 'minecraft:killed_by_player'}, 1, 3)]
    elif mob == 'sister_of_mercy':
        pools = [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:glass_bottle'}]}]
    else:
        # The charge in a charged one is a line of data on it, which the last pool looks for.
        pools = [{'rolls': 1, 'entries': [{'type': 'minecraft:loot_table', 'value': f'minecraft:entities/{base}'}]},
                 SHARD({'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:killed_by_player'}, CHANCE(0.25), {'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'minecraft:nbt': '{Charged:1b}'}}]}, 1, 1)]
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
swordgrass(model, state, TEX)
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
for mob, base in (('war_husk', 'husk'), ('war_creeper', 'creeper'), ('wither_archer', 'wither_skeleton')):
    names[f'entity.darktorch.{mob}'] = title(mob)
    names[f'item.darktorch.{mob}_spawn_egg'] = title(mob) + ' Spawn Egg'
    item(mob + '_spawn_egg', f'minecraft:item/{base}_spawn_egg')
    write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:loot_table', 'value': f'minecraft:entities/{base}'}]}]})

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
    item(mob + '_spawn_egg', f'minecraft:item/{base}_spawn_egg')
    if mob != 'lesser_ophan':
        write(D / f'loot_table/entities/{mob}.json', {'type': 'minecraft:entity', 'random_sequence': f'{NS}entities/{mob}', 'pools': [
            {'rolls': 1, 'entries': [{'type': 'minecraft:loot_table', 'value': f'minecraft:entities/{base}'}]},
            {'rolls': 1, 'condition': {'type': 'minecraft:all_of', 'terms': [{'type': 'minecraft:killed_by_player'}, {'type': 'minecraft:random_chance', 'chance': 0.25}]}, 'entries': [{'type': 'minecraft:item', 'name': NS + 'star_speck'}]}]})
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
# STAND-IN looks, from blocks already drawn, until the art thread draws them.
FACE_Y = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
MARBLE = TEX + 'polished_palace_marble'
m = model('tithe_coffer', {'parent': MC + 'block', 'textures': {'particle': MC + 'gold_block', 'gold': MC + 'gold_block', 'marble': MARBLE}, 'elements': [
    {'from': [1, 0, 2], 'to': [15, 10, 14], 'faces': {f: {'texture': '#marble'} for f in FACES}},
    {'from': [0.5, 10, 1.5], 'to': [15.5, 13, 14.5], 'faces': {f: {'texture': '#gold'} for f in FACES}},
    {'from': [6.5, 6, 1.5], 'to': [9.5, 10, 2], 'faces': {f: {'texture': '#gold'} for f in FACES}}]})
state('tithe_coffer', {'variants': {f'facing={f}': {'model': m, **({'y': y} if y else {})} for f, y in FACE_Y.items()}})
item('tithe_coffer', m)
named('tithe_coffer', pickaxe)
drops('tithe_coffer', condition=False)
cube('throne_marble', 'chiseled_palace_marble', tool=pickaxe)
unlit = model('hall_window', {'parent': MC + 'cube_all', 'textures': {'all': MC + 'gray_stained_glass'}})
lit = model('hall_window_lit', {'parent': MC + 'cube_all', 'textures': {'all': MC + 'yellow_stained_glass'}})
state('hall_window', {'variants': {'lit=false': {'model': unlit}, 'lit=true': {'model': lit}}})
named('hall_window')
racks = []
for n in range(7):
    els = [{'from': [1, 0, 6], 'to': [15, 3, 10], 'faces': {f: {'texture': '#wood'} for f in FACES}},
           {'from': [1, 9, 6], 'to': [15, 11, 10], 'faces': {f: {'texture': '#wood'} for f in FACES}}]
    for k in range(n):
        x = 2 + k * 2
        els.append({'from': [x, 3, 7.5], 'to': [x + 1, 15, 8.5], 'faces': {f: {'texture': '#rod'} for f in FACES}})
    racks.append(model(f'rod_rack_{n}', {'parent': MC + 'block', 'textures': {'particle': MC + 'stripped_dark_oak_log', 'wood': MC + 'stripped_dark_oak_log', 'rod': MC + 'lightning_rod'}, 'elements': els}))
state('rod_rack', {'variants': {f'facing={f},rods={n}': {'model': racks[n], **({'y': y} if y else {})} for f, y in FACE_Y.items() for n in range(7)}})
named('rod_rack')
bread = model('bread_and_wine', {'parent': MC + 'block', 'textures': {'particle': MC + 'white_wool', 'cloth': MC + 'white_wool', 'bread': MC + 'hay_block_side', 'cup': MC + 'gold_block', 'wine': MC + 'red_wool'}, 'elements': [
    {'from': [1, 0, 1], 'to': [15, 0.5, 15], 'faces': {f: {'texture': '#cloth'} for f in FACES}},
    {'from': [3, 0.5, 5], 'to': [9, 3.5, 11], 'faces': {f: {'texture': '#bread'} for f in FACES}},
    {'from': [10.5, 0.5, 6.5], 'to': [11.5, 3.5, 7.5], 'faces': {f: {'texture': '#cup'} for f in FACES}},
    {'from': [9.5, 3.5, 5.5], 'to': [12.5, 7, 8.5], 'faces': {**{f: {'texture': '#cup'} for f in FACES if f != 'up'}, 'up': {'texture': '#wine'}}}]})
state('bread_and_wine', {'variants': {'': {'model': bread}}})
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
names |= {'entity.darktorch.king_of_tithes': 'Malki-Tzedek, the King of Tithes', 'effect.darktorch.oiled': 'Anointed', 'block.darktorch.throne_marble': 'Throne Marble',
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

extra = Path('tools/abyss_names.json')
if extra.exists():
    names |= json.loads(extra.read_text())
write(RES / 'assets/darktorch_abyss/lang/en_us.json', dict(sorted(names.items())))
print(len(names), 'names,', len(pickaxe) + len(shovel) + len(axe), 'minable blocks')

# ---- Reaching each floor ----

above = 'wheels_within_wheels'
for floor, icon in (('broken_crown', 'halo_stone'), ('scattered_stars', 'starry_sagestone'), ('black_sea', 'headstone'), ('unknowing', 'veilbark'), ('drowned_mercy', 'chashmal_shard'), ('furnace', 'brimstone')):
    write(D / f'advancement/{floor}.json', {'parent': NS + above, 'display': {'icon': {'id': NS + icon}, 'title': {'translate': 'advancement.darktorch.' + floor},
          'description': {'translate': 'advancement.darktorch.' + floor + '.description'}, 'frame': 'task', 'show_toast': True, 'announce_to_chat': True, 'hidden': True},
          'criteria': {'reached': {'trigger': 'minecraft:impossible'}}})
    above = floor
