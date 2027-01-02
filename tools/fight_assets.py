"""What each of the later bosses needs in the data: its name, its spawn egg, and its place in the bosses tag. Run after adding one to BOSSES."""
import json
from pathlib import Path

RES = Path(__file__).resolve().parent.parent / 'src/main/resources'
# id: (name, the vanilla egg it borrows until it has one)
BOSSES = {
    'great_boar': ('The Great Boar', 'hoglin'),
    'smith': ('The Smith', 'piglin_brute'),
    'weeping_mother': ('The Weeping Mother', 'ghast'),
    'obelus': ('The Obelus', 'iron_golem'),
    'great_hermit': ('The Great Hermit', 'panda'),
    'mill_giant': ('The Giant of the Great Mill', 'iron_golem'),
    'chained_dragon': ('The Chained Dragon', 'wither'),
    'lord_of_the_vintage': ('The Lord of the Vintage', 'evoker'),
    'reveller': ('Reveller', 'zombie_villager'),
    'ziz': ('The Ziz', 'phantom'),
    'great_beetle': ('The Great Beetle', 'spider'),
    'frog_king': ('The Frog King', 'frog'),
    'glutton': ('The Glutton', 'camel'),
    'ladon': ('Ladon', 'ravager'),
    'atalanta': ('Atalanta', 'player'),
    'argus': ('Argus', 'ravager'),
    'procession': ('The Procession', 'ravager'),
    'tide_hunter': ('The Hunter in the Tide', 'glow_squid'),
    'lamp_eater': ('The Lamp-eater', 'phantom'),
    'amanuensis': ('The Amanuensis', 'iron_golem'),
    'chashmalim': ('The Chashmalim', 'blaze'),
    'concordancer': ('The Concordancer', 'evoker'),
    'unkindness': ('The Unkindness', 'parrot'),
    'wrestler': ('The Wrestler', 'iron_golem'),
    'molten_calf': ('The Molten Calf', 'cow'),
    'moon_man': ('The Man in the Moon', 'wandering_trader'),
    'eel_mother': ('The Eel-mother', 'elder_guardian'),
    'separator': ('The Separator', 'wither_skeleton'),
    'lilith': ('Lilith, the Monarch of the Void', 'witch'),
    'white_knight': ('The Knight of the White Moon', 'skeleton_horse'),
    'red_rider': ('The Red Rider', 'zombie_horse'),
    'victors_general': ("The Victor's General", 'player'),
    'coverer': ('The Coverer', 'enderman'),
    'felt_dark': ('The Felt Dark', 'warden'),
    'astrologer': ('The Astrologer', 'evoker'),
    'swallower': ('The Swallower', 'warden'),
    'lean_kine': ('The Lean Kine', 'cow'),
    'kine': ('Lean Beast', 'cow'),
    'hinderer': ('Hinderer', 'horse'),
    'unicorn_at_bay': ('The Unicorn at Bay', 'horse'),
    'horn_gate': ('The Keeper of the Horn Gate', 'camel'),
}
MOBS = {'boar': ('Boar', 'darktorch:item/abyss/boar_spawn_egg')}
OTHER = {'distant_proxy': 'Lesser Proxy of the Distant One', 'fat_kine': 'Fat Cow', 'boar_flowers': 'Flowers', 'fight_prop': 'Something of the Fight', 'fight_nag': 'Nag'}
TEXT = {
    'block.darktorch.weights_end': 'Bottomless Hole',
    'message.darktorch.concordancer.reads': 'Somebody has come to read what you wrote',
    'message.darktorch.concordancer.read': 'He has read that one already. He wants one of yours',
    'message.darktorch.concordancer.blank': 'There is nothing written in it',
    'message.darktorch.concordancer.ibid': 'Ibid.',
    'message.darktorch.concordancer.refuted': 'That is not what it says here',
    'message.darktorch.concordancer.blank_page': 'He turns to the last page, and it is blank',
    'message.darktorch.concordancer.cites_blade': 'It is written that you will strike. It will not land',
    'message.darktorch.concordancer.cites_shot': 'It is written that you will shoot. It will not land',
    'message.darktorch.concordancer.cites_guard': 'It is written that you will raise a shield. It will not hold',
    'message.darktorch.concordancer.cites_leap': 'It is written that you will jump. You will not leave the ground',
    'message.darktorch.concordancer.cites_meal': 'It is written that you will eat. You will not be filled',
    'message.darktorch.concordancer.cites_wing': 'It is written that you will fly. Your wings will fold',
    'message.darktorch.chashmalim.back_0': 'The turn goes round backward, on a low note',
    'message.darktorch.chashmalim.back_1': 'The turn goes round backward, on a middle note',
    'message.darktorch.chashmalim.back_2': 'The turn goes round backward, on a high note',
    'message.darktorch.chashmalim.last': 'There is nobody left to listen to it',
    'message.darktorch.chashmalim.asks': 'It is speaking to you. Stand still, and hear it out',
    'message.darktorch.wrestler.lies': 'You lay your head on the stone',
    'message.darktorch.wrestler.keeper': 'Not while the Doorkeeper is abroad',
    'message.darktorch.wrestler.courts': 'You have not wrestled in all three courts',
    'message.darktorch.wrestler.rises': 'Somebody is standing over you. Do not let him go before morning',
    'message.darktorch.wrestler.lamp_1': 'One lamp is out',
    'message.darktorch.wrestler.lamp_2': 'Let me go, for the day breaketh',
    'message.darktorch.wrestler.going': 'He is making for a door',
    'message.darktorch.wrestler.back': 'He turns back from the door',
    'message.darktorch.wrestler.limp': 'He has touched the hollow of your thigh',
    'message.darktorch.wrestler.parted': 'You have lost hold of him',
    'message.darktorch.wrestler.lost': 'He is gone, and it is still night',
    'message.darktorch.wrestler.day': 'It is morning, and you still have hold of him',
    'message.darktorch.wrestler.name': 'What is thy name?',
    'message.darktorch.wrestler.wherefore': 'Wherefore is it that thou dost ask after my name?',
    'message.darktorch.wrestler.title': 'Thou hast prevailed',
    'message.darktorch.wrestler.prevailed': 'and thy name shall be called no more what it was',
    'message.darktorch.amanuensis.struck': '%s struck the page,',
    'message.darktorch.amanuensis.guarded': 'Its hand is in the way. Come at it from the open side',
    'message.darktorch.amanuensis.weighed': '%s: %s',
    'message.darktorch.amanuensis.line.greeting': '%s came into the hall of Law and',
    'message.darktorch.amanuensis.line.shelving': 'and %s stood there, and the shelves fell where they stood.',
    'message.darktorch.amanuensis.line.run_on': 'and the shelves fell where %s stood, and on the next,',
    'message.darktorch.amanuensis.line.run_on_two': 'and on the next.',
    'message.darktorch.amanuensis.line.seal': 'and where %s stood was sealed.',
    'message.darktorch.amanuensis.line.pressing': 'and %s was there, and what was in the air was pressed.',
    'message.darktorch.amanuensis.line.summons': 'and a Shelver was called to %s.',
    'message.darktorch.amanuensis.line.entry': 'and it was entered here that %s.',
    'message.darktorch.amanuensis.line.last': 'Here the record of this hall ends.',
    'message.darktorch.amanuensis.entry.shelving': 'the shelves were next to fall',
    'message.darktorch.amanuensis.entry.run_on': 'two rows of shelves were next to fall',
    'message.darktorch.amanuensis.entry.seal': 'a seal was next to be set',
    'message.darktorch.amanuensis.entry.pressing': 'a page was next to come down',
    'message.darktorch.amanuensis.entry.summons': 'a Shelver was next to be called',
    'block.darktorch.still_ink': 'Still Ink',
    'message.darktorch.molten_calf.dish': 'A dish for gold, and nothing else will do',
    'message.darktorch.molten_calf.wakes': 'The gold takes, and the dance quickens under it',
    'message.darktorch.molten_calf.swells': 'All the gold has gone to one part of it',
    'message.darktorch.molten_calf.quickens': 'Nothing of it is lit, and they dance twice as fast',
    'message.darktorch.molten_calf.melts': 'They have tipped the dish over it',
    'message.darktorch.molten_calf.still': 'It has set in mid-step. The millstones hang over it, on one chock',
    'message.darktorch.molten_calf.beam': 'The stones are down. Take the beam and walk it round',
    'message.darktorch.molten_calf.wrong': 'It will not go the way the dance went',
    'message.darktorch.molten_calf.again': 'Nobody turned the mill, and they have it dancing again',
    'entity.darktorch.tide_hunter.prince': 'The Blind Prince',
    'message.darktorch.tide_hunter.dumb': 'It has no tongue to ring with',
    'message.darktorch.tide_hunter.clapper': 'The tongue of a bell, bigger than your arm',
    'message.darktorch.tide_hunter.hung': 'It will ring now, if anything is there to hear it',
    'message.darktorch.tide_hunter.dry': 'It rings, and only the air hears. The tide is still below it',
    'message.darktorch.tide_hunter.ebb': 'It rings under the tide, and the tide is going out',
    'message.darktorch.tide_hunter.fouled': 'It has wound itself round the bone',
    'message.darktorch.tide_hunter.runs': 'It goes deep, and means to leave. Turn it round a bone',
    'message.darktorch.tide_hunter.gone': 'It has gone out with the tide',
    'block.darktorch.firm_moonstone': 'Firm Moonstone',
    'block.darktorch.cracked_moonstone': 'Cracked Moonstone',
    'effect.darktorch.sane': 'In Your Right Mind',
    'message.darktorch.moon_man.hearth': 'A cold hearth, and somebody has laid thorns in it. It would take nine sticks',
    'message.darktorch.moon_man.early': 'The smoke goes up, and there is nobody to come down it. The Moon should be half or more, and growing',
    'message.darktorch.moon_man.fed': 'It catches. %s more',
    'message.darktorch.moon_man.whole': 'All of him has come',
    'message.darktorch.moon_man.half': 'Only half of him has come',
    'message.darktorch.moon_man.out': 'Part of him has gone out',
    'message.darktorch.moon_man.wood': 'You have %s of his sticks. The fire would take them',
    'message.darktorch.moon_man.burned': 'It burns. He has %s left in the world',
    'message.darktorch.moon_man.fire': 'You have none of his wood to burn',
    'message.darktorch.moon_man.tide': 'The tide stands over the dial',
    'message.darktorch.moon_man.bare': 'His back is bare',
    'message.darktorch.moon_man.sits': 'He has nothing left to carry',
    'message.darktorch.moon_man.gone': 'The Moon has gone, and so has he',
    'message.darktorch.eel_mother.dry': 'It is an egg, and it does not move. Something might come for it if the tide stood in the hull',
    'message.darktorch.eel_mother.high': 'The hull is brimful. Nobody could stand in it until the tide is lower',
    'message.darktorch.eel_mother.rising': 'The tide is coming in. This is a thing to do as it goes out',
    'message.darktorch.eel_mother.carry': 'It is warm. Sneak to throw it',
    'message.darktorch.eel_mother.held': 'She has you. Strike her',
    'message.darktorch.eel_mother.dropped': 'She has dropped it',
    'message.darktorch.eel_mother.back': 'The egg has slid back to the top deck',
    'message.darktorch.eel_mother.races': 'She has her egg, and is going home. The hatches will shut',
    'message.darktorch.eel_mother.hatch': 'It would drop a grating over the hatch, but only once',
    'message.darktorch.eel_mother.jammed': 'It has been dropped already',
    'message.darktorch.eel_mother.blocked': 'She is in the hatch',
    'message.darktorch.eel_mother.sealed': 'The hull is dry. She has sealed herself in with the others',
    'message.darktorch.eel_mother.home': 'She only wanted the egg',
    'message.darktorch.lamp_eater.light': 'The lamp keeps you awake. It would have to be a darker night',
    'message.darktorch.lamp_eater.crescent': 'You sleep a little. Something will come when the last of the Moon goes',
    'message.darktorch.lamp_eater.bell': 'Somebody is ringing a handbell',
    'message.darktorch.lamp_eater.glitters': 'You are covered in its dust, and you shine',
    'message.darktorch.lamp_eater.drunk': 'It has drunk your light. The lamp will not keep them off you for a moment',
    'message.darktorch.lamp_eater.dark': 'It has covered the lamp',
    'message.darktorch.lamp_eater.lit': 'It is the lamp now. Stay under it',
    'message.darktorch.lamp_eater.jammed': 'The chain is jammed',
    'message.darktorch.lamp_eater.shutters': 'It works the shutters on the lamp',
    'block.darktorch.beam_edge': 'Edge of the Beam',
    'message.darktorch.separator.brand': 'There is one fresh brand on the post',
    'message.darktorch.separator.brands': 'There are %s fresh brands on the post',
    'message.darktorch.separator.wide': 'The beam lies flat for you',
    'message.darktorch.separator.narrow': 'The beam turns on its side',
    'message.darktorch.separator.edge': 'The beam turns up its edge. Only a soft step will hold on it',
    'message.darktorch.separator.fell': 'You are set down where you began, with one more brand',
    'message.darktorch.separator.walk': 'It has to be walked',
    'message.darktorch.separator.taken': 'Somebody else is on it',
    'message.darktorch.separator.across': 'You are across',
    'message.darktorch.white_knight.terms1': 'I hold this bridge while the Moon is full.',
    'message.darktorch.white_knight.terms2': 'Three touches, and the bridge is yours. Three falls, and you go home and rest.',
    'message.darktorch.white_knight.terms3': 'What my horse has cracked will not bear him again, but it will bear a nag. My lance is on my left.',
    'message.darktorch.white_knight.terms4': 'Mount to accept. No arrows, no wings, and nobody on foot.',
    'message.darktorch.white_knight.mount': 'Mount the nag to take up his challenge',
    'message.darktorch.white_knight.turn': 'He is waiting for you to face him',
    'message.darktorch.white_knight.taken': 'This challenge is somebody else\'s',
    'message.darktorch.white_knight.killed': 'It will not have you on its back',
    'message.darktorch.white_knight.left': 'He grounds his lance and waits',
    'message.darktorch.white_knight.touch': 'Touch %s of 3',
    'message.darktorch.white_knight.fall': 'Fall %s of 3',
    'message.darktorch.white_knight.foul': 'He pulls up and shakes his head. Foul %s of 3',
    'message.darktorch.white_knight.drawn': 'Drawn. He salutes you',
    'message.darktorch.white_knight.won': 'The bridge is yours',
    'message.darktorch.white_knight.lost': 'You gave your word. Go home and rest',
    'message.darktorch.white_knight.wakes': 'You wake, and the giants are only windmills',
    'message.darktorch.lean_kine.dark': 'Nothing will keep in the dark of the Moon',
    'block.darktorch.standing_wheat': 'Standing Moon Wheat',
    'item.darktorch.moon_sheaf': 'Sheaf of Moon Wheat',
    'message.darktorch.hinderer.done': 'It gives you up',
    'message.darktorch.unicorn.lotus': 'The lotus shuts',
    'message.darktorch.unicorn.rain': 'The rain is only rain',
    'message.darktorch.unicorn.amends': 'It eats from your hand',
    'message.darktorch.horn_gate.end': 'The gate stands open',
    'message.darktorch.horn_gate.shut': 'Somebody is dreaming here already',
    'message.darktorch.chained_dragon.bound': 'Bound by %s',
    'item.darktorch.evening_apple': 'Evening Apple',
    'item.darktorch.dull_apple': 'Dull Apple',
    'message.darktorch.ladon.awake': '%s of its %s heads are awake',
    'message.darktorch.ladon.closes': 'Every one of them is looking at you',
    'message.darktorch.ladon.shut': 'The garden is shut to you for now',
    'message.darktorch.atalanta.hands': 'She looks at your hands, and away. There is no apple in them',
    'message.darktorch.atalanta.later': 'She shakes her head. Not yet',
    'message.darktorch.atalanta.ribbon': 'Run. She will give you five knocks',
    'message.darktorch.atalanta.knock': 'Knock %s of %s',
    'message.darktorch.atalanta.void': 'She stops, and shakes her head. That was not running',
    'message.darktorch.atalanta.caught': 'Something touches your heel',
    'message.darktorch.atalanta.won': 'She walks the rest of the way',
    'message.darktorch.atalanta.look': 'She looks at you, once',
    'message.darktorch.general.proof': '%s will not work on him twice',
    'message.darktorch.general.scorched': 'Fire has had him once. Take down what it won',
    'message.darktorch.general.taken': 'That can hurt him again, and he will not be done until something has',
    'message.darktorch.general.manner.blade': 'Steel',
    'message.darktorch.general.manner.arrow': 'Arrows',
    'message.darktorch.general.manner.fall': 'A fall',
    'message.darktorch.general.manner.fire': 'Fire',
    'message.darktorch.general.manner.water': 'Water',
    'message.darktorch.general.manner.beast': 'A beast',
    'message.darktorch.general.manner.burst': 'A blast',
    'message.darktorch.general.manner.weight': 'A weight',
    'message.darktorch.general.manner.thorn': 'Thorns',
    'message.darktorch.general.manner.draught': 'A draught',
    'item.darktorch.pool_frog': 'Frog',
    'message.darktorch.frog_king.host': 'He sets you back on the bank, and gives you a frog for your trouble',
    'message.darktorch.frog_king.eyes': 'Both his eyes are on your %s',
    'message.darktorch.frog_king.takes': 'He has your %s, and has left you a frog for it',
    'message.darktorch.frog_king.bought': 'He takes the frog and gives you back your %s',
    'message.darktorch.frog_king.bows': 'A frog sets down your %s, bows, and goes',
    'message.darktorch.frog_king.back': 'What he took has been sent after you',
    'message.darktorch.frog_king.hid': 'A frog has got in among your things',
    'message.darktorch.frog_king.jumps': 'It comes up a frog',
    'message.darktorch.felt_dark.hood': 'You cover your lamp',
    'message.darktorch.felt_dark.bare': 'You bare your lamp',
    'message.darktorch.felt_dark.out': 'It has put your lamp out',
    'message.darktorch.felt_dark.dead': 'Your lamp will not light',
    'message.darktorch.felt_dark.cover': 'Only a covered lamp could take it',
    'message.darktorch.felt_dark.full': 'You have one already',
    'message.darktorch.felt_dark.carry': 'You have it under your lamp\'s cover',
    'item.darktorch.beetles_ember': 'The Ember of the Great Beetle',
    'message.darktorch.astrologer.cup': 'The cup is cold, and it was made to hold a fire',
    'message.darktorch.astrologer.star': 'He knows where you are',
    'message.darktorch.swallower.stone': 'Strike to throw it',
    'message.darktorch.swallower.cup': 'An empty cup',
    'message.darktorch.swallower.inside': 'Something is ringing in here',
    'message.darktorch.swallower.draught': 'His mouth hangs open',
    'message.darktorch.ziz.safe': 'You have been brought to safety',
    'block.darktorch.stone_child': 'Stone Child',
    'message.darktorch.smith.end': 'Set down your work',
}


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=1, ensure_ascii=False) + '\n')


lang = dict(TEXT)
for mob, (name, egg) in {**BOSSES, **MOBS}.items():
    lang[f'entity.darktorch.{mob}'] = name
    lang[f'item.darktorch.{mob}_spawn_egg'] = name.removeprefix('The ') + ' Spawn Egg'
    write(RES / f'assets/darktorch/items/{mob}_spawn_egg.json', {'model': {'type': 'minecraft:model', 'model': egg if ':' in egg else f'minecraft:item/{egg}_spawn_egg'}})
for thing, name in OTHER.items():
    lang[f'entity.darktorch.{thing}'] = name
write(RES / 'assets/darktorch_fights/lang/en_us.json', dict(sorted(lang.items())))

tag = RES / 'data/darktorch/tags/entity_type/bosses.json'
values = json.loads(tag.read_text())['values']
values += [f'darktorch:{b}' for b in (*BOSSES, 'distant_proxy') if f'darktorch:{b}' not in values]
tag.write_text(json.dumps({'values': values}, indent=2) + '\n')

# The stone child: a small veiled figure.
def cube(x0, y0, z0, x1, y1, z1):
    return {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {f: {'texture': '#all'} for f in ('north', 'south', 'east', 'west', 'up', 'down')}}


write(RES / 'assets/darktorch/models/block/stone_child.json', {'parent': 'minecraft:block/block', 'textures': {'all': 'minecraft:block/calcite', 'particle': 'minecraft:block/calcite'},
    'elements': [cube(5, 0, 5, 11, 5, 11), cube(5.5, 5, 6, 10.5, 9, 10), cube(4.5, 5, 6.5, 5.5, 8.5, 9.5), cube(10.5, 5, 6.5, 11.5, 8.5, 9.5), cube(6, 9, 6, 10, 13, 10), cube(5.5, 8, 8.5, 10.5, 13.5, 10.5)]})
write(RES / 'assets/darktorch/blockstates/stone_child.json', {'variants': {'': {'model': 'darktorch:block/stone_child'}}})
write(RES / 'assets/darktorch/items/stone_child.json', {'model': {'type': 'minecraft:model', 'model': 'darktorch:block/stone_child'}})
write(RES / 'data/darktorch/loot_table/blocks/stone_child.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'darktorch:stone_child'}]}]})

for item in ('pool_frog', 'evening_apple', 'dull_apple'):
    write(RES / f'assets/darktorch/models/item/{item}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'darktorch:item/{item}'}})
    write(RES / f'assets/darktorch/items/{item}.json', {'model': {'type': 'minecraft:model', 'model': f'darktorch:item/{item}'}})
# What stands at Pharaoh's granary looks like the moon wheat that grows wild. Its sheaf is drawn by tools/draw_moon_sheaf.py.
write(RES / 'assets/darktorch/blockstates/standing_wheat.json', json.loads((RES / 'assets/darktorch/blockstates/moon_wheat.json').read_text()))
write(RES / 'assets/darktorch/items/standing_wheat.json', json.loads((RES / 'assets/darktorch/items/moon_wheat.json').read_text()))
write(RES / 'assets/darktorch/models/item/moon_sheaf.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'darktorch:item/moon_sheaf'}})
write(RES / 'assets/darktorch/items/moon_sheaf.json', {'model': {'type': 'minecraft:model', 'model': 'darktorch:item/moon_sheaf'}})

# The thinnest side of the bridge in Gevurah.
write(RES / 'assets/darktorch/models/block/beam_edge.json', {'parent': 'minecraft:block/block', 'textures': {'all': 'minecraft:block/iron_block', 'particle': 'minecraft:block/iron_block'}, 'elements': [cube(7, 0, 0, 9, 16, 16)]})
write(RES / 'assets/darktorch/models/block/beam_edge_flat.json', {'parent': 'minecraft:block/block', 'textures': {'all': 'minecraft:block/netherite_block', 'particle': 'minecraft:block/netherite_block'}, 'elements': [cube(7, 0, 0, 9, 16, 16)]})
write(RES / 'assets/darktorch/blockstates/beam_edge.json', {'variants': {'up=true': {'model': 'darktorch:block/beam_edge'}, 'up=false': {'model': 'darktorch:block/beam_edge_flat'}}})
write(RES / 'assets/darktorch/items/beam_edge.json', {'model': {'type': 'minecraft:model', 'model': 'darktorch:block/beam_edge'}})

# The Knight's bridge: moonstone that stays, and how it looks when a heavy horse has been over it.
tag = RES / 'data/darktorch/tags/block/abyss/mineable_pickaxe.json'
values = json.loads(tag.read_text())
for block, model in (('firm_moonstone', {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'darktorch:block/abyss/moonstone'}}), ('cracked_moonstone', None)):
    if model: write(RES / f'assets/darktorch/models/block/{block}.json', model)
    write(RES / f'assets/darktorch/blockstates/{block}.json', {'variants': {'': {'model': f'darktorch:block/{block}' if model else 'darktorch:block/abyss/moonstone_going'}}})
    write(RES / f'assets/darktorch/items/{block}.json', {'model': {'type': 'minecraft:model', 'model': f'darktorch:block/{block}' if model else 'darktorch:block/abyss/moonstone_going'}})
    write(RES / f'data/darktorch/loot_table/blocks/{block}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'darktorch:{block}'}], 'condition': {'type': 'minecraft:survives_explosion'}}]})
    if f'darktorch:{block}' not in values['values']: values['values'].append(f'darktorch:{block}')
tag.write_text(json.dumps(values, indent=1) + '\n')

# Where the Astrologer's guest went: a hole in his floor a hand wide, with nothing at the bottom of it.
def bored(x0, z0, x1, z1):
    made = cube(x0, 0, z0, x1, 16, z1)
    for side, inner in (('north', z0 == 10), ('south', z1 == 6), ('west', x0 == 10), ('east', x1 == 6)):
        if inner: made['faces'][side] = {'texture': '#dark'}
    return made


write(RES / 'assets/darktorch/models/block/weights_end.json', {'parent': 'minecraft:block/block', 'textures': {'all': 'darktorch:block/abyss/sagestone', 'dark': 'minecraft:block/black_concrete', 'particle': 'darktorch:block/abyss/sagestone'},
    'elements': [bored(0, 0, 16, 6), bored(0, 10, 16, 16), bored(0, 6, 6, 10), bored(10, 6, 16, 10), {'from': [6, 0, 6], 'to': [10, 0.1, 10], 'faces': {'up': {'texture': '#dark'}}}]})
write(RES / 'assets/darktorch/blockstates/weights_end.json', {'variants': {'': {'model': 'darktorch:block/weights_end'}}})

# Ink that stands in the calf's mill.
write(RES / 'assets/darktorch/models/block/still_ink.json', {'parent': 'minecraft:block/block', 'textures': {'all': 'minecraft:block/black_concrete', 'particle': 'minecraft:block/black_concrete'}, 'elements': [cube(0, 0, 0, 16, 14, 16)]})
write(RES / 'assets/darktorch/blockstates/still_ink.json', {'variants': {'': {'model': 'darktorch:block/still_ink'}}})
write(RES / 'assets/darktorch/items/still_ink.json', {'model': {'type': 'minecraft:model', 'model': 'darktorch:block/still_ink'}})
