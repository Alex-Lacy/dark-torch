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


def chance(p, entries):
    return {'rolls': 1, 'condition': {'type': 'minecraft:random_chance', 'chance': p}, 'entries': entries}


WORN = {'type': 'minecraft:set_damage', 'damage': between(0.2, 0.6)}
# Finished goods only, of kinds that Dominion lets a chest here keep. The golden apple Balance was in two minds about is left out.
GOODS = [item('bread', 10, 2, 5), item('arrow', 10, 6, 14), item('baked_potato', 8, 3, 6), item('torch', 8, 6, 12), item('cooked_cod', 6, 2, 4), item('scaffolding', 6, 6, 12),
         item('pumpkin_pie', 5, 1, 3), item('ladder', 4, 4, 8), item('lantern', 4, 1, 2), item('candle', 3, 1, 4), item('bow', 1, **WORN), item('crossbow', 1, **WORN),
         item('fishing_rod', 1, **WORN), item('spectral_arrow', 2, 2, 4), item('compass', 1), item('spyglass', 1)]
POTIONS = [item('potion', 1, type='minecraft:set_potion', id='minecraft:' + p) for p in ('slow_falling', 'healing', 'swiftness', 'night_vision', 'regeneration')]
HUSKS = [item('darktorch:hollow_crown', 1), item('darktorch:ravens_token', 1)]
GRADES = ('assiah', 'yetzirah', 'briah', 'atziluth')

write('keter_find', [{'rolls': between(2, 3), 'entries': GOODS}, chance(0.3, POTIONS), chance(1 / 6, HUSKS), *(relic('keter', g) for g in GRADES)])
# A climb: twice the chance of everything.
write('keter_thorns', [{'rolls': between(3, 4), 'entries': GOODS}, chance(0.6, POTIONS), chance(1 / 3, HUSKS), *(relic('keter', g, big=True) for g in GRADES),
                       {'rolls': 1, 'entries': [item('darktorch:scratched_pinion', 1), {'type': 'minecraft:empty', 'weight': 2}]}])
# At the end of the second trail there's always a relic.
write('keter_trail', [relic('keter', 'yetzirah', sure=True), {'rolls': 2, 'entries': GOODS}])

for floor in ('chokmah', 'binah', 'chesed', 'gevurah', 'tiferet', 'netzach', 'hod', 'yesod', 'malkuth'):
    pools = json.loads((D / ('hod_room.json' if floor == 'hod' else f'{floor}_find.json')).read_text())['pools']
    goods = [e for e in pools[0]['entries'] if e['name'].split(':')[1] not in SCARCE]
    write(f'{floor}_small', [{'rolls': between(2, 3), 'entries': goods}, *(relic(floor, g) for g in GRADES)])
