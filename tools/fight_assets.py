"""What each of the later bosses needs in the data: its name, its spawn egg, and its place in the bosses tag. Run after adding one to BOSSES."""
import json
from pathlib import Path

RES = Path(__file__).resolve().parent.parent / 'src/main/resources'
# id: (name, the vanilla egg it borrows until it has one)
BOSSES = {
    'great_boar': ('The Great Boar', 'hoglin'),
    'smith': ('The Smith', 'piglin_brute'),
}
MOBS = {'boar': ('Boar', 'hoglin')}
OTHER = {'boar_flowers': 'Flowers', 'fight_prop': 'Something of the Fight'}
TEXT = {
    'message.darktorch.smith.end': 'Set down your work',
}


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=1, ensure_ascii=False) + '\n')


lang = dict(TEXT)
for mob, (name, egg) in {**BOSSES, **MOBS}.items():
    lang[f'entity.darktorch.{mob}'] = name
    lang[f'item.darktorch.{mob}_spawn_egg'] = name.removeprefix('The ') + ' Spawn Egg'
    write(RES / f'assets/darktorch/items/{mob}_spawn_egg.json', {'model': {'type': 'minecraft:model', 'model': f'minecraft:item/{egg}_spawn_egg'}})
for thing, name in OTHER.items():
    lang[f'entity.darktorch.{thing}'] = name
write(RES / 'assets/darktorch_fights/lang/en_us.json', dict(sorted(lang.items())))

tag = RES / 'data/darktorch/tags/entity_type/bosses.json'
values = json.loads(tag.read_text())['values']
values += [f'darktorch:{b}' for b in BOSSES if f'darktorch:{b}' not in values]
tag.write_text(json.dumps({'values': values}, indent=2) + '\n')
