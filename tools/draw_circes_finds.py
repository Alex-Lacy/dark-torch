"""Draw the three pack pictures and build their matching hand models."""
import json
import math
from pathlib import Path
from PIL import Image
from sculpt import hexes

root = Path('src/main/resources/assets/darktorch')
art = root / 'textures/item/relic'
palette = dict(zip('Kabcdef123456GHIJLmnopq', hexes(
    '11131b 222733 394150 596679 8496a6 b6c9d2 f4f6ed '
    '17385d 245995 348bc1 64c6e6 b8eff5 f4fff9 '
    '63361d a25b2f d58a43 f4bc55 ffe99e 311c19 532b1d 814328 a85730 ce7841')))


palette.update(zip('rstuvw', hexes('081f26 0c343b 125054 207070 40968a 7bc6a6')))


def icon(name, rows):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        assert len(row) == 16, row
        for x, c in enumerate(row):
            if c != '.':
                im.putpixel((x, y), (*palette[c], 255))
    im.save(art / (name + '.png'))


icon('lotus', [
    '.......1........',
    '......161.......',
    '...11.5651.11...',
    '...1625642161...',
    '...1564543651...',
    '11..15543541.11.',
    '1651265LJ452561.',
    '.165435JI34551..',
    '..14453334531...',
    'rrs122444221srr.',
    'rvutttsssttuvvtr',
    'rsuvutssutuvutsr',
    '.rstuvutr.ruttr.',
    '..rssttr...rsr..',
    '....rrr.........',
    '................'])
icon('cupbearer', [
    '......KKK.......',
    '.....KeKfbK.....',
    '....KbK.KcK.....',
    '...KfK...KeK....',
    '..KdK.....KbK...',
    '.KcKKKKKKKKKdK..',
    'KefKfeeddcdeKecK',
    'KdKedbaaaabdKKdK',
    'KcKfefeedddcKcdK',
    '.KddeedcbcdbcbK.',
    '..KKbfedbdcKKK..',
    '....KKcdcKK.....',
    '......KJK.......',
    '.....KedcK......',
    '....KfedbcK.....',
    '.....KKKKK......'])
icon('spring_heels', [
    '....mmmmmm......',
    '..mmqppppomm....',
    '.mqpnnnnnnnom...',
    '.mpmmmmmmmmpm...',
    '.mqoppppdfopm...',
    '.mpoooonceonm...',
    '..mnnooonnnm....',
    '..KbbbbbbbbK....',
    '..KfffeeeddK....',
    '...KbbdddeefK...',
    '..KdeeddbbbK....',
    '..KffeeddccK....',
    '.KbbbbbddefeK...',
    '.KddcccccccbK...',
    '.KbaaaaaaaabK...',
    '..KKKKKKKKKK....'])

# Each patch is eight texels across. Separate the dark interior from the lip.
patches = ['Kabaabca', 'bbcdccbb', 'defeedcd', 'aacbbcba',
           'IHJLJIGH', 'bccdeedc', 'nopqpoon', 'abcddcba',
           '34566543', '45666654', '12344321', 'KLJJLJIK']


def box(x, y, z, w, h, d, patch, rx=0, ry=0, rz=0, top=None):
    centre = [round(x + 8, 3), round(y, 3), round(z + 8, 3)]
    def corner(sign):
        return [round(a + sign * b / 2, 3) for a, b in zip(centre, (w, h, d))]

    faces = {}
    for face in ('north', 'east', 'south', 'west', 'up', 'down'):
        i = top if face == 'up' and top is not None else patch
        u, v = 4 * (i % 4), 4 * (i // 4)
        faces[face] = {'texture': '#all', 'uv': [u, v, u + 4, v + 4]}
    elements.append({'from': corner(-1), 'to': corner(1),
                     'rotation': dict(origin=centre, x=rx, y=ry, z=rz), 'faces': faces})


def save(name, scale, lift):
    texture = name if name.endswith('_held') else name + '_held'
    im = Image.new('RGBA', (32, 32))
    for i, row in enumerate(patches + ({
            'lotus_held': ['sttuutts', 'tuuvvuut', 'rsssstsr'],
            'spring_heels': ['defffeed', 'abccdcba']
    }).get(name, [])):
        for y in range(8):
            for x, c in enumerate(row):
                if i in (8, 9, 10):
                    ramp = '123456'
                    c = ramp[max(0, min(5, int(c) - 1 + (y < 3) - y // 4))]
                elif name == 'lotus_held' and i >= 12:
                    if i == 13 and y == 0:
                        c = 'v'
                    elif x == 3 or (y < 4 and abs(x - 3) == 4 - y):
                        c = 'v' if i == 13 else 'u'
                    elif y >= 5:
                        c = 's'
                elif y == 7:
                    c = row[0]
                elif y == 0:
                    c = row[3]
                im.putpixel((8 * (i % 4) + x, 8 * (i // 4) + y), (*palette[c], 255))
    im.save(art / (texture + '.png'))
    display = {}
    for hand, sign in [('right', -1), ('left', 1)]:
        display['thirdperson_' + hand + 'hand'] = dict(rotation=[-90, 0, 0],
            translation=[0, lift, 0], scale=[scale] * 3)
        display['firstperson_' + hand + 'hand'] = dict(rotation=[12, sign * 24, 0],
            translation=[-1.6, 4.8, -1.6], scale=[.34] * 3)
    path = 'darktorch:item/relic/' + texture
    data = dict(parent='minecraft:item/handheld', gui_light='front',
                textures=dict(all=path, particle=path), elements=elements, display=display)
    (root / 'models/item/relic' / (name + '.json')).write_text(json.dumps(data, indent=1) + '\n')
    elements.clear()


elements = []
# Seven rising facets leave a wedge open on the near edge of the pad.
box(0, 5, 0, 7.6, .62, 6.5, 14, top=12)
for angle in range(0, 360, 45):
    if angle == 180:
        continue
    a = math.radians(angle)
    box(4.85 * math.sin(a), 5.64, 4.85 * math.cos(a),
        5.65, .56, 4.35, 12, -24, angle, top=13)
# The two staggered whorls rise from the centre of the leaf.
for count, phase, radius, height, lean, width, length, colour in [
        (8, 0, 3.7, 7.2, 53, 3.3, 5.8, 8), (6, 30, 2.1, 8, 21, 2.3, 5.6, 9)]:
    for i in range(count):
        angle = phase + i * 360 / count
        a = math.radians(angle)
        box(radius * math.sin(a), height, radius * math.cos(a),
            width, length, 1.15, colour, lean, angle, top=9)
box(0, 8, 0, 2.7, 5, 2.7, 4, top=11)
save('lotus_held', .43, .48)

box(0, 2, 0, 5, .85, 4, 2)
box(0, 3.4, 0, 1.7, 2.4, 1.7, 4)
box(0, 4.7, 0, 5, 1.2, 4, 5)
box(0, 6.5, 0, 8, 2.9, 6, 2, top=3)
for side in (-1, 1):
    box(0, 8.3, side * 3, 8.7, 1, .68, 2)
    box(side * 4, 8.3, 0, .7, 1, 5.6, 2)
    box(side * 5, 8, 0, 2.5, .85, 1, 2, rz=side * 12)
    box(side * 6.1, 6.8, 0, .8, 3.1, .86, 5, rz=-side * 8)
    box(side * 5, 5.4, 0, 2.5, .8, 1, 5, rz=-side * 12)
    for j in range(6):
        box(side * (5.7 - j), 8.65 + j, 0, .46 if j % 2 else .82, 1.72, .78 if j % 2 else .45, 5 if j % 2 else 2, rz=side * 45)
box(0, 14.4, 0, 1.3, 1.3, 1.3, 4, rz=45)
save('cupbearer_held', .38, 1.2)

for side in (-1, 1):
    box(0, 12, side * 4, 9, 3, 1, 6)
    box(side * 4, 12, 0, 1, 3, 7.3, 6)
box(2, 12, -4.69, 3.2, 3.4, .56, 5)
box(2, 12, -5, 1.6, 1.6, .5, 6)
box(0, 10, 0, 9.7, 1.25, 9.7, 13)
for i, (x, z, rx, rz) in enumerate([
        (0, -3.7, 0, -10), (3.7, 0, 10, 0), (0, 3.7, 0, 10),
        (-3.7, 0, -10, 0), (0, -3.7, 0, -10)]):
    box(x, 8.45 - i * 1.31, z, 1.8 if rx else 9.1, 1.8, 9.1 if rx else 1.8, 12, rx, 0, rz)
box(0, 1.65, 0, 10, 1.8, 10, 13)
save('spring_heels', .4, 1.25)
