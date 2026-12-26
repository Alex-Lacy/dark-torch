#!/usr/bin/env python3
"""
The countries of the Abyss's floors (Countries.java): a biome for each, the dimension's list of them, and their names. Run from the
repository's root, after tools/abyss_assets.py.
"""
import json
from pathlib import Path

R = Path('src/main/resources')
D = R / 'data/darktorch'

# Country: its name, and its haze, grass, leaves and water. The haze is only for what asks the biome; AbyssSight has the real one.
COUNTRIES = {
    'keter_drifts': ('Keter, the Drifts', '#b6b2b2', '#c9c5bd', '#c9c5bd', '#dfe6ea'),
    'keter_thorn_brake': ('Keter, the Thorn Brake', '#a7a19c', '#b8ae9e', '#a89c88', '#cfd4d2'),
    'keter_shard_field': ('Keter, the Shard Field', '#c2bba6', '#d6cda9', '#d6cda9', '#efe6bd'),
    'keter_feather_fall': ('Keter, the Feather Fall', '#cfcbc8', '#dcd8d0', '#dcd8d0', '#e6ecee'),
    'keter_court': ('Keter, the Court', '#a9a399', '#c2bba9', '#c2bba9', '#d8d6cc'),
    'chokmah_starfields': ('Chokmah, the Starfields', '#040814', '#6f8fd0', '#6f8fd0', '#3e62c8'),
    'chokmah_burning': ('Chokmah, the Burning', '#140b08', '#8a7a6a', '#8a7a6a', '#6a4a40'),
    'chokmah_wheelyard': ('Chokmah, the Wheelyard', '#0a0710', '#8a7fb0', '#8a7fb0', '#5a4a94'),
    'binah_yards': ('Binah, the Yards', '#090c0e', '#59645c', '#4e5a52', '#1c2a30'),
    'binah_shore': ('Binah, the Shore', '#080e12', '#4d5f66', '#4d5f66', '#122630'),
    'binah_weeping': ('Binah, the Weeping', '#0c0912', '#5c5570', '#5c5570', '#2a1c40'),
    'chesed_meadow': ('Chesed, the Meadow', '#0b1720', '#5fa27c', '#5fa27c', '#3f8fc4'),
    'chesed_ice': ('Chesed, the Ice', '#111c2c', '#8fb8c4', '#8fb8c4', '#7fb6e6'),
    'chesed_kings_land': ("Chesed, the King's Land", '#0d1326', '#6d9a90', '#6d9a90', '#4a6fd0'),
    'gevurah_cinder': ('Gevurah, the Cinder', '#240a04', '#a0583a', '#a0583a', '#8a2a14'),
    'gevurah_swords': ('Gevurah, the Field of Swords', '#1c0808', '#93524a', '#93524a', '#6e1c1c'),
    'gevurah_works': ('Gevurah, the Works', '#14100e', '#7c685c', '#7c685c', '#4a3c34'),
    'tiferet_lit_country': ('Tiferet, the Lit Country', '#c29a5e', '#d8c25a', '#d8b64a', '#6fb0d8'),
    'tiferet_black_country': ('Tiferet, the Black Country', '#000000', '#6e6a60', '#6e6a60', '#22262c'),
    'tiferet_open_floor': ('Tiferet, the Open Floor', '#332214', '#b7a052', '#b7974a', '#4c7488'),
    'netzach_garden': ('Netzach, the Pleasure Garden', '#0e150c', '#7c8268', '#6e755e', '#4a6a5a'),
    'netzach_vintage': ('Netzach, the Vintage', '#160d14', '#7d7058', '#6e5c58', '#4e2c44'),
    'netzach_victory': ('Netzach, the Field of Victory', '#18140a', '#a89a6c', '#8f8560', '#5a8478'),
    'hod_reading_wing': ('Hod, the Reading Wing', '#130b05', '#8a7a50', '#8a7a50', '#4a5a6a'),
    'hod_records_wing': ('Hod, the Records Wing', '#151006', '#8a7a50', '#8a7a50', '#4a5a6a'),
    'hod_lost_wing': ('Hod, the Lost Wing', '#080504', '#5a5040', '#5a5040', '#2a2a30'),
    'yesod_high': ('Yesod, the High', '#2b2844', '#c8cbd8', '#c8cbd8', '#8f98d0'),
    'yesod_low': ('Yesod, the Low', '#1c2034', '#6f8a92', '#6f8a92', '#6a78b0'),
    'yesod_ivory_country': ('Yesod, the Ivory Country', '#38332c', '#e0d8c2', '#e0d8c2', '#b8ae94'),
    'malkuth_black_plains': ('Malkuth, the Black Plains', '#000000', '#3a3832', '#3a3832', '#16140f'),
    'malkuth_russet_desert': ('Malkuth, the Russet Desert', '#060200', '#8a5a34', '#8a5a34', '#3a1e10'),
    'malkuth_olive_fen': ('Malkuth, the Olive Fen', '#020300', '#6e7434', '#6e7434', '#2e3216'),
    'malkuth_citrine_highland': ('Malkuth, the Citrine Highland', '#040300', '#b89c3c', '#b89c3c', '#4a3e18'),
}


def write(path, data):
    # What others have tuned in a chest stays.
    if path.exists() and 'loot_table/' in path.as_posix():
        return
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + '\n')


for key, (_, haze, grass, leaves, water) in COUNTRIES.items():
    biome = json.loads((D / f'worldgen/biome/{key.split("_")[0]}.json').read_text())
    biome['attributes']['minecraft:visual/fog_color'] = haze
    biome['effects'] = {'water_color': water, 'grass_color': grass, 'foliage_color': leaves, 'dry_foliage_color': leaves}
    write(D / f'worldgen/biome/{key}.json', biome)

abyss = json.loads((D / 'dimension/abyss.json').read_text())
abyss['generator']['biome_source']['countries'] = {k: 'darktorch:' + k for k in COUNTRIES}
write(D / 'dimension/abyss.json', abyss)

# A language file of their own, so that this and tools/abyss_assets.py don't write over each other.
names = R / 'assets/darktorch_countries/lang'
names.mkdir(parents=True, exist_ok=True)
# What's written on the small finds, line by line.
SIGNS = {
    'burned_line': ('and there was', 'nobody on it'),
    'half_name': ('Here lies', 'Elea'),
    'bottle': ('To whoever', 'finds this:', 'I was wrong'),
    'tax': ('Owed: a tenth', 'Paid: a tenth', 'Owed: a tenth'),
    'poor_box': ('For the poor', '(locked)'),
    'proclaimed': ('BY THE KING', 'Everyone is', 'to be grateful', 'by sunset'),
    'refuge': ('Whoever flees', 'here shall not', 'be given up', 'tonight'),
    'milestone': ('To the City', '// // //'),
    'inn': ('The Castle', 'Beds', 'Knights free'),
}
words = {'biome.darktorch.' + k: v[0] for k, v in COUNTRIES.items()}
for key, lines in SIGNS.items():
    words |= {f'find.darktorch.{key}.{n + 1}': line for n, line in enumerate(lines)}
write(names / 'en_us.json', words)


def item(name, weight, low=1, high=1):
    entry = {'type': 'minecraft:item', 'name': name if ':' in name else 'minecraft:' + name, 'weight': weight}
    if high > 1:
        entry['modifier'] = {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': low, 'max': high}}
    return entry


# What's in the chests and barrels of a floor's small finds: a little, and of that floor.
FINDS = {
    'keter': [('feather', 6, 2, 6), ('bone', 4, 1, 4), ('gold_nugget', 5, 3, 9), ('golden_apple', 1), ('book', 3, 1, 2), ('candle', 3, 1, 3), ('quartz', 4, 2, 6), ('darktorch:page_of_raziel', 1)],
    'chokmah': [('lapis_lazuli', 5, 3, 9), ('book', 5, 1, 3), ('paper', 4, 2, 6), ('spyglass', 1), ('gold_ingot', 3, 1, 3), ('glowstone_dust', 4, 2, 6), ('amethyst_shard', 4, 2, 5), ('darktorch:page_of_raziel', 2)],
    'binah': [('bone', 5, 1, 4), ('string', 4, 1, 4), ('darktorch:obol', 5, 1, 3), ('candle', 4, 1, 3), ('iron_nugget', 4, 3, 9), ('book', 2), ('emerald', 1, 1, 2), ('ink_sac', 3, 1, 4)],
    'chesed': [('bread', 6, 1, 4), ('honey_bottle', 4, 1, 2), ('copper_ingot', 4, 2, 6), ('emerald', 3, 1, 3), ('apple', 5, 1, 4), ('darktorch:chashmal_shard', 2, 1, 2), ('golden_carrot', 2, 1, 3), ('lapis_lazuli', 3, 2, 6)],
    'gevurah': [('iron_ingot', 5, 1, 5), ('iron_chain', 4, 1, 4), ('coal', 5, 2, 7), ('gold_nugget', 4, 3, 9), ('arrow', 5, 4, 12), ('flint', 3, 1, 4), ('diamond', 1), ('golden_apple', 1)],
    'netzach': [('bone_meal', 5, 2, 7), ('string', 4, 1, 4), ('candle', 3, 1, 3), ('honeycomb', 3, 1, 4), ('copper_ingot', 5, 2, 6), ('emerald', 3, 1, 3), ('bread', 4, 1, 3), ('glass_bottle', 4, 1, 4)],
    'tiferet': [('bread', 4, 1, 4), ('gold_nugget', 5, 3, 9), ('candle', 4, 1, 4), ('honey_bottle', 3, 1, 2), ('gold_ingot', 3, 1, 3), ('arrow', 4, 4, 12), ('book', 3, 1, 2), ('leather', 3, 1, 4)],
    'yesod': [('quartz', 5, 2, 6), ('amethyst_shard', 4, 2, 5), ('bread', 4, 1, 4), ('lapis_lazuli', 4, 2, 6), ('ender_pearl', 2), ('candle', 3, 1, 3), ('phantom_membrane', 3, 1, 2), ('diamond', 1)],
    'malkuth': [('bread', 4, 1, 4), ('torch', 6, 3, 10), ('coal', 5, 3, 9), ('gold_ingot', 4, 2, 6), ('diamond', 2, 1, 3), ('iron_ingot', 5, 2, 7), ('emerald', 3, 1, 4), ('golden_apple', 1), ('bone', 4, 1, 4)],
}
for floor, things in FINDS.items():
    pool = {'rolls': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}, 'entries': [item(*t) for t in things]}
    write(D / f'loot_table/chests/{floor}_find.json', {'type': 'minecraft:chest', 'pools': [pool]})

# On the head of a trunk in Keter, among the thorns: plain things, some of whoever climbed up, and now and then the way to somewhere.
write(D / 'loot_table/chests/keter_thorns.json', {'type': 'minecraft:chest', 'pools': [
    {'rolls': {'type': 'minecraft:uniform', 'min': 3, 'max': 5}, 'entries': [item('feather', 6, 3, 8), item('darktorch:ashglass', 5, 2, 6), item('darktorch:halo_stone', 4, 3, 8), item('bread', 4, 1, 3), item('apple', 3, 1, 3), item('string', 3, 1, 4), item('golden_apple', 1)]},
    {'rolls': 1, 'entries': [item('bone', 5, 1, 3), item('iron_pickaxe', 1), item('compass', 1), item('book', 3), item('leather_boots', 2), item('lantern', 2)]},
    {'rolls': 1, 'entries': [item('darktorch:scratched_pinion', 1), {'type': 'minecraft:empty', 'weight': 2}]}]})

# The table under the great instrument. One in so many has the Astrolabe itself in it; Balance's to move.
ASTROLABE = 3
write(D / 'loot_table/chests/chokmah_observatory.json', {'type': 'minecraft:chest', 'pools': [
    {'rolls': 1, 'entries': [item('darktorch:mazzaroth_astrolabe', 1), {'type': 'minecraft:empty', 'weight': ASTROLABE - 1}]},
    {'rolls': {'type': 'minecraft:uniform', 'min': 3, 'max': 6}, 'entries': [item(*t) for t in FINDS['chokmah']]}]})

# On the stone in the middle of the fire, and beside the throne in the dead city.
write(D / 'loot_table/chests/malkuth_pit.json', {'type': 'minecraft:chest', 'pools': [
    {'rolls': {'type': 'minecraft:uniform', 'min': 5, 'max': 8}, 'entries': [item('gold_ingot', 6, 4, 12), item('diamond', 5, 2, 6), item('magma_cream', 3, 2, 6), item('blaze_powder', 4, 2, 8), item('obsidian', 4, 3, 9), item('fire_charge', 4, 2, 7)]},
    {'rolls': 1, 'entries': [item('netherite_scrap', 3, 1, 3), item('enchanted_golden_apple', 1), item('ancient_debris', 1, 1, 2)]}]})
write(D / 'loot_table/chests/malkuth_city.json', {'type': 'minecraft:chest', 'pools': [
    {'rolls': {'type': 'minecraft:uniform', 'min': 6, 'max': 9}, 'entries': [item('gold_ingot', 6, 4, 14), item('emerald', 5, 4, 12), item('diamond', 4, 2, 5), item('golden_apple', 2, 1, 2), item('lapis_lazuli', 4, 6, 16), item('book', 3, 1, 3), item('golden_carrot', 4, 2, 6)]},
    {'rolls': 1, 'entries': [item('netherite_scrap', 2, 1, 2), item('totem_of_undying', 1), item('enchanted_golden_apple', 1)]}]})

# What's in the barrels of a place that has no chest: food, light, and the floor's own stone.
GOODS = {
    'gevurah': [('bread', 5, 1, 4), ('coal', 5, 2, 6), ('iron_nugget', 4, 3, 9), ('iron_chain', 3, 1, 3), ('torch', 4, 2, 6)],
    'netzach': [('apple', 5, 1, 4), ('bread', 4, 1, 3), ('candle', 4, 1, 4), ('string', 3, 1, 4), ('darktorch:travertine', 4, 4, 12)],
    'yesod': [('wheat', 5, 2, 7), ('bread', 5, 1, 4), ('candle', 4, 1, 4), ('cod', 3, 1, 3), ('darktorch:whitewash', 4, 4, 12), ('string', 3, 1, 4)],
}
for floor, things in GOODS.items():
    write(D / f'loot_table/chests/{floor}_goods.json', {'type': 'minecraft:chest', 'pools': [{'rolls': {'type': 'minecraft:uniform', 'min': 2, 'max': 5}, 'entries': [item(*t) for t in things]}]})

# ---- Paradise ----


def lands():
    """Its three countries. Nothing is spawned in any of them."""
    for name, (title, sky, fog, grass, leaves, water) in {
            'paradise_orchard': ('Paradise, the Orchard', '#7fc0ff', '#d6ecff', '#74c94c', '#5fb23c', '#3fa9f0'),
            'paradise_river': ('Paradise, the River', '#86c8ff', '#dcf3ff', '#6fd068', '#6cbf4e', '#46c4f2'),
            'paradise_marble': ('Paradise, the Marble', '#8fc4ff', '#f3f6ff', '#93cf5a', '#7dba4a', '#5cb4f6')}.items():
        write(D / f'worldgen/biome/{name}.json', {
            'attributes': {'minecraft:visual/sky_color': sky, 'minecraft:visual/fog_color': fog, 'minecraft:gameplay/natural_mob_spawns': {'argument': {'spawn_costs': {}, 'spawns_by_category': {
                k: [] for k in ('ambient', 'axolotls', 'creature', 'misc', 'monster', 'underground_water_creature', 'water_ambient', 'water_creature')}}, 'modifier': 'overlay'}},
            'carvers': [], 'downfall': 0.4, 'effects': {'water_color': water, 'grass_color': grass, 'foliage_color': leaves, 'dry_foliage_color': grass}, 'features': [], 'has_precipitation': False, 'temperature': 0.8})
        words[f'biome.darktorch.{name}'] = title


lands()
write(D / 'dimension/paradise.json', {'type': 'darktorch:paradise', 'generator': {'type': 'darktorch:paradise', 'biome_source': {'type': 'darktorch:paradise', 'lands': [f'darktorch:paradise_{k}' for k in ('orchard', 'river', 'marble')]}}})
write(D / 'dimension_type/paradise.json', {
    'ambient_light': 0.42,
    'attributes': {
        'minecraft:audio/background_music': {'default': {'sound': {'sound_id': 'darktorch:music.paradise'}, 'min_delay': 6000, 'max_delay': 12000}},
        'minecraft:gameplay/bed_rule': {'can_set_spawn': 'always', 'can_sleep': 'never', 'error_message': {'translate': 'message.darktorch.paradise.day'}},
        'minecraft:gameplay/respawn_anchor_works': False,
        'minecraft:visual/ambient_light_color': '#4a4436', 'minecraft:visual/cloud_color': '#70ffffff', 'minecraft:visual/cloud_height': 236.33,
        'minecraft:visual/fog_color': '#dcefff', 'minecraft:visual/sky_color': '#7fc0ff', 'minecraft:visual/sun_angle': 338.0},
    'coordinate_scale': 1.0, 'has_ceiling': False, 'has_ender_dragon_fight': False, 'has_fixed_time': True, 'has_skylight': True, 'height': 256, 'infiniburn': '#minecraft:infiniburn_overworld',
    'logical_height': 256, 'min_y': 0, 'monster_spawn_block_light_limit': 0, 'monster_spawn_light_level': 0, 'timelines': []})
write(D / 'tags/item/opens_the_shut_door.json', {'values': [{'id': 'darktorch:crown_of_sacrifice', 'required': False}]})
words |= {'message.darktorch.paradise.welcome': 'You may stay.', 'message.darktorch.paradise.other': 'Other', 'message.darktorch.paradise.day': 'It is always day here.',
          'message.darktorch.paradise.leaving': 'Stay in the light, and it lets you out.', 'message.darktorch.paradise.leaving_first': 'Leaving will cost you a heart, for good. Stay in the light if you still mean to.',
          'message.darktorch.paradise.looked': 'You looked too long.', 'message.darktorch.paradise.washed': 'What you were given has gone back where it came from.',
          'message.darktorch.paradise.cut': 'It was here before you. Your name is Other now, until something you plant has grown.', 'message.darktorch.paradise.planted': 'Now let it grow.',
          'message.darktorch.paradise.grown': 'You have your name again.', 'message.darktorch.paradise.water': 'Do not say: water, water.',
          'message.darktorch.paradise.honey': 'Sweet, and enough.', 'message.darktorch.paradise.honey_more': 'More is too much.',
          'find.darktorch.camp_dial.1': 'No stairs here,', 'find.darktorch.camp_dial.2': 'only the wells.', 'find.darktorch.camp_dial.3': 'Touch the dial,', 'find.darktorch.camp_dial.4': 'follow its thread.',
          'find.darktorch.vault.1': 'NO ADMITTANCE', 'find.darktorch.vault.2': 'without a slip', 'find.darktorch.vault.3': 'from the genizah',
          'find.darktorch.carved_name.1': 'you were', 'find.darktorch.carved_name.2': 'here'}
write(names / 'en_us.json', words)
