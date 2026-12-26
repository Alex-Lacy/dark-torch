"""The chests of 26 December: Keter's three tables, and the small one each other floor's lesser finds have.

    python3 tools/small_chests.py

Balance's numbers (floor-changes.md, R1 to R3). The small tables are made from each floor's own table for finds, without what's scarce, so run this
again after changing one of those.
"""
import json
from pathlib import Path

D = Path(__file__).resolve().parent.parent / 'src/main/resources/data/darktorch/loot_table/chests'
SCARCE = {'diamond', 'emerald', 'golden_apple', 'enchanted_golden_apple', 'gold_ingot', 'ender_pearl', 'spyglass', 'page_of_raziel', 'netherite_scrap', 'golden_carrot', 'chashmal_shard'}


def between(lo, hi):
    return {'type': 'minecraft:uniform', 'min': lo, 'max': hi}


def item(name, weight, lo=1, hi=1, **modifier):
    out = {'type': 'minecraft:item', 'name': name if ':' in name else 'minecraft:' + name, 'weight': weight}
    if modifier:
        out['modifier'] = modifier
    elif hi > 1:
        out['modifier'] = {'type': 'minecraft:set_count', 'count': between(lo, hi)}
    return out


def relic(floor, grade, **more):
    return {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:stick', 'modifier': {'type': 'darktorch:relic_roll', 'floor': floor, 'grade': grade, **more}}]}


def write(name, pools):
    (D / f'{name}.json').write_text(json.dumps({'type': 'minecraft:chest', 'pools': pools}, indent=1) + '\n')


def worn(name, weight):
    return {**item(name, weight), 'modifier': WORN}


WORN = [{'type': 'minecraft:set_damage', 'damage': between(0.2, 0.6)}, {'type': 'minecraft:set_name', 'name': {'translate': 'chest.darktorch.scratched_name'}, 'target': 'custom_name'}]
GRADES = ('assiah', 'yetzirah', 'briah', 'atziluth')

# Keter's, as the council read of 26 December has it (panel/batch-10-keter-chests/summary.md): something to eat, something to use, and always one thing worth keeping.
# Nothing gives light there, so there's nothing to give it, but for a few torches to mark a way with.
FOOD = [item('bread', 5, 2, 5), item('baked_potato', 4, 3, 6), item('cooked_cod', 4, 2, 4), item('apple', 4, 2, 4), item('pumpkin_pie', 4, 1, 3)]
GEAR = [item('arrow', 10, 8, 16), item('scaffolding', 7, 8, 16), item('firework_rocket', 5, 3, 6), item('spectral_arrow', 4, 4, 8), item('ladder', 3, 4, 8), item('torch', 3, 6, 12),
        worn('bow', 1), worn('crossbow', 1), item('spyglass', 1)]
KEPT = [*(item('potion', w, type='minecraft:set_potion', id='minecraft:' + p) for p, w in (('slow_falling', 3), ('fire_resistance', 3), ('swiftness', 2), ('healing', 1), ('regeneration', 1))),
        item('darktorch:page_of_raziel', 3), item('darktorch:ravens_token', 1), item('darktorch:hollow_crown', 1), item('darktorch:grey_owls_pinion', 4, 1, 2), item('darktorch:scratched_pinion', 2), item('darktorch:star_chart', 2)]


def keter(gear, keepsakes, more=()):
    return [{'rolls': 1, 'entries': FOOD}, {'rolls': gear, 'entries': [*GEAR, *more]}, {'rolls': keepsakes, 'entries': KEPT}]


write('keter_find', [*keter(between(1, 2), 1), *(relic('keter', g) for g in GRADES)])
# A climb: twice the chance of everything.
write('keter_thorns', [*keter(between(2, 3), 2, [item('golden_apple', 1)]), *(relic('keter', g, big=True) for g in GRADES),
                       {'rolls': 1, 'entries': [item('darktorch:scratched_pinion', 1), {'type': 'minecraft:empty', 'weight': 2}]}])
# At the end of the second trail there's always a relic.
write('keter_trail', [relic('keter', 'yetzirah', sure=True), *keter(1, 1)])

for floor in ('chokmah', 'binah', 'chesed', 'gevurah', 'tiferet', 'netzach', 'hod', 'yesod', 'malkuth'):
    pools = json.loads((D / ('hod_room.json' if floor == 'hod' else f'{floor}_find.json')).read_text())['pools']
    goods = [e for e in pools[0]['entries'] if e['name'].split(':')[1] not in SCARCE]
    write(f'{floor}_small', [{'rolls': between(2, 3), 'entries': goods}, *(relic(floor, g) for g in GRADES)])
