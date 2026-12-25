#!/usr/bin/env python3
"""Draws the two fruits of Da'at, to carry and as they hang: Knowledge, almost black, with a bright line down it like a closed eyelid; and Life, pale gold, split over its seeds."""
from pathlib import Path
from draw_vintage import grid

T = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures'

KNOWLEDGE = """
................
.........t......
........tt.gg...
........t.gGGg..
.....ddt.tggg...
...ddmmdtdmdd...
..dmmlmmdmmmmd..
..dmlhlmmmmwmd..
.dmmllmmmmwWmdd.
.dmmlmmmmmwWmkd.
.dmmmmmmmwWmmkd.
.dkmmmmmmwWmkkd.
..dkmmmmwWmkkd..
..dkkmmmwmkkkd..
...ddkkkmkkdd...
.....dddddd.....
""".split()
LIFE = """
................
..ggg...t...gg..
.gGGGg.tt.ggGg..
..ggGGgt.gGGg...
....ggtttgg.....
...oooaaaoooo...
..oahhaaaaabbo..
.oahhaaorraaabo.
.oahaaorsRraabo.
.oaaaaorRsraabo.
.oaaaorsRRraabo.
.obaaorRsRraabo.
..obaorRRsraboo.
..obbaorrraabo..
...oobbaaabboo..
.....oooooo.....
""".split()
KEYS = {'fruit_of_knowledge': (KNOWLEDGE, {'t': '4a3a2a', 'g': '2f4a33', 'G': '4f7350', 'd': '0b0a12', 'm': '1c1a2a', 'k': '12101c', 'l': '34304a', 'h': '5a5478', 'w': '9fa8c8', 'W': 'eef2ff'}),
        'fruit_of_life': (LIFE, {'t': '6a4c2c', 'g': '5f8a45', 'G': '9cc46c', 'o': '8f6a2a', 'a': 'e9cf86', 'b': 'c9a450', 'h': 'fff6d2', 'r': '9c2f3a', 'R': 'e0586a', 's': 'fff0dc'})}

if __name__ == '__main__':
    for name, (rows, key) in KEYS.items():
        for at in (f'item/relic/{name}', f'block/abyss/{name}'):
            grid(rows, key).save(T / f'{at}.png')
