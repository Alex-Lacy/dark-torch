"""Paint the Carp's Tail box nets, one texel per model unit."""
from pathlib import Path

from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures/entity/worn')
INK = dict(zip('abcdefpqrst', (
    '631e1a', '922719', 'cb4020', 'ef6929', 'ff9d41', 'ffd478',
    '915044', 'c28a71', 'e7b996', 'ffdfb6', 'fff6df')))
skin = Image.new('RGBA', (128, 64))


def stamp(u, v, rows):
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key != '.':
                skin.putpixel((u + x, v + y), tuple(bytes.fromhex(INK[key])))


def box(u, v, front, side, back=None, top='c', bottom='b'):
    w, d = len(front[0]), len(side[0])
    stamp(u + d, v, [top * w] * d)
    stamp(u + d + w, v, [bottom * w] * d)
    stamp(u, v + d, side)
    stamp(u + d, v + d, front)
    stamp(u + w + d, v + d, [row[::-1] for row in side])
    stamp(u + w + 2 * d, v + d, back or [row[::-1] for row in front])


# Wet pink roots at the shirt, then the scalloped lips of the first scales.
box(0, 10, ['pqabbpqp', 'efcdrrdc', 'bdeqstqb'],
    ['paba', 'decq', 'cbdp'], ['apqbaapb', 'efcdefcd', 'bcdabcda'], 'p')
box(0, 0, ['cderrrdc', 'fdrsstec', 'cbsttsbc', 'defqqdec'],
    ['cbed', 'ecbd', 'bdec', 'dcbf'], ['bcdbbcdb', 'abefabed', 'edbcdebc', 'bssbbcca'])
box(26, 0, ['ceqssdc', 'dfrsrdb', 'bbstqed', 'edqqrdb', 'bdrscec'],
    ['ecbc', 'bded', 'csrb', 'strd', 'qbbc'],
    ['cstbced', 'rsqedbc', 'ttsbefc', 'tsqaada', 'qbedbce'])
box(50, 0, ['bqsrc', 'erded', 'dqsbc', 'bestq', 'dcqpc'],
    ['bde', 'ecb', 'bcd', 'dec', 'cbd'],
    ['dedcb', 'cbdef', 'efbac', 'dcbed', 'abedb'])
box(68, 0, ['drb', 'eqd', 'bdc', 'deb'], ['bc', 'de', 'cb', 'dc'],
    ['bde', 'ecb', 'cde', 'bdc'])
box(80, 0, ['beec', 'dffd'], ['bc', 'cd'], bottom='d')

# Soft fins with milky, frayed ends.
box(26, 10, ['b', 'c', 'c', 'b', '.'],
    ['ab..', 'cdeb', 'defq', 'bfrs', '..qt'], top='.', bottom='.')
# The two narrow roots open into a scalloped fan. Carry the red margins
# around the sides only where the membrane reaches the edge of the box.
fin = ['.b.', '.c.', '.dr', 'crc', 'csc', '.t.']
for u, sign in ((38, 1), (48, -1)):
    rows = [row[::sign] for row in fin]
    box(u, 10, rows, ['.'] * 6, top='.', bottom='.')
    stamp(u, 11, [row[0] for row in rows])
    stamp(u + 4, 11, [row[-1] for row in rows])
    stamp(u + 5, 10, ['t'])

# From the cleft to the leading edge of one lobe. Leave gaps between rays.
lobe = [
    'bcc.........',
    'decb........',
    'cfrdcb......',
    'brcfrd......',
    '.brcdrc.....',
    '..cscrscr...',
    '...crsccsr..',
    '....c.trcrc.',
    '.......c.sc.',
    '..........rc',
]
# Leave the thin web open at the edges so the last texel of the curl
# doesn't appear detached when viewed edge-on.
reverse = [row[::-1] for row in lobe]
box(0, 22, reverse, ['.'] * 10, lobe, top='.', bottom='.')
box(26, 22, lobe, ['.'] * 10, reverse, top='.', bottom='.')
ray = list('bccddcccbc')
box(52, 22, ray, ray, top='b', bottom='c')

skin.save(OUT / 'carps_tail_swim.png')
Image.new('RGBA', skin.size).save(OUT / 'carps_tail_swim_glow.png')
