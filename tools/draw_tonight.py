"""Paint the five inventory icons and the two GUI sequences. Run from the repo root."""
from pathlib import Path
from math import hypot, sin, cos, radians, sqrt
from random import Random

from PIL import Image, ImageDraw

ROOT = Path('src/main/resources/assets/darktorch/textures')
GUI = ROOT / 'gui/relic'
ITEM = ROOT / 'item/relic'


def icon(name, keys, colours, rows):
    ink = dict(zip(keys, ('#' + c for c in colours.split()), strict=True))
    im = Image.new('RGBA', (16, 16))
    draw = ImageDraw.Draw(im)
    pixels = {(x, y): ink[k] for y, row in enumerate(rows.split())
              for x, k in enumerate(row) if k != '.'}
    for x, y in pixels:
        for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
            draw.point((x + dx, y + dy), ink['k'])
    for xy, colour in pixels.items():
        draw.point(xy, colour)
    im.save(ITEM / (name + '.png'))


icon('hind_sight', 'kabcdfgtw', '201622 62362b a75c2d db9546 ffdf83 154151 21877e 65e4c3 fff9da', """
................
................
.....cddddcc
...cdbbaaaabc
..db.........b
.db..........cb
.ctg.........gt
.bgkdf.....fdkg
.abffgtdddtgffb
..abgkkkkkkgba
....ckwtwkgwkc
.....bwwgkgwb
......acddca
.......faa
""")

icon('the_wick', 'kabcdrstw', '191520 36303b 61515a 9a8173 ffc18a e85829 5392ab a4e7f2 ffffff', """
.........
.........t
.........tw
........tww
.......twwww
.......swwww
........stt
.........d
....cbb..r
...cbaaaab
..cb....aa
..ba
..ab....b
...abaaba
....aaa
""")

icon('the_ringing_shard', 'kabcdeft', '301a20 71402a b36324 eb9e27 ffd85b fff6b1 b48156 ffe99a', """
.........
.....ffa....a
....f...f..a
...f.....aa
...a....dcb
.......ekac
......edcdb
......edcb
.....edcba
.....edcb
.....dcb
....edca
....dcb
....db
....c
""")
# A single wave, hidden where it passes behind the brass.
wave = Image.open(ITEM / 'the_ringing_shard.png').convert('RGBA')
pen = ImageDraw.Draw(wave)
for y, xs in [(6, (3, 11)), (7, (2, 12)), (8, (1, 13)), (9, (1, 13)),
              (10, (2, 3, 11, 12)), (11, range(4, 11))]:
    for x in xs:
        pen.point((x, y), '#fff6b1' if x < 7 else '#ffd85b')
        if not wave.getpixel((x, y + 1))[3]:
            pen.point((x, y + 1), '#874523')
wave.save(ITEM / 'the_ringing_shard.png')

icon('queequegs_coffin', 'kabcdrst', '161421 302733 50404a 806458 c6874a ffd384 458989 91d5bc', """
........
.........cc
........cbabc
......rbatbabd
.....rdattakabd
.....cbbsattbda
....catsaakbdba
...cbattstacada
..rcakbataakara
.rdattkabdaada
.cbatsabdrdra
.akabbbdadba
..aakcaarra
....aaadba
.....aaa
""")

icon('pickpockets_gloves', 'kabcdrst', '191824 383341 5c5865 898794 c1c3c7 b35921 f9aa24 ffe674', """
................
.....d
...d.b.d...tt
.d.bka.c..tssr
.bkckbka..tsrr
.akbcbba.dbrdd
..ccbbba.cbkbbb
..cbbba..akbdba
..bbaa..dcbakba
..cdda..cbacbba
.bccba..abbaaab
.aaaa....baaab
.........dccba
..........bbba
...........aa
""")


def rim():
    im = Image.new('RGBA', (64, 64))
    p = ImageDraw.Draw(im)
    dark, deep, sea, jade = '#171828', '#15394a', '#176462', '#64c6a4'
    # Swept barbs, with longer bronze lashes along the upper arc.
    for angle in (4, 16, 30, 43, 58, 70, 84, 96, 110, 122, 137, 150, 164, 176,
                  189, 201, 214, 226, 240, 251, 263, 277, 289, 300, 314, 326, 339, 351):
        a = radians(angle)
        def point(r, offset):
            b = a + radians(offset if cos(a) > 0 else -offset)
            return round(31.5 + r*cos(b)), round(31.5 + r*sin(b))
        tip = point(32 if sin(a) < 0 else 31, -5)
        p.polygon([point(27, -7), tip, point(30, 2), point(27, 6)], deep, dark)
        p.line([point(28, 3), point(30, -2), tip], sea)
        p.line([point(28, 1), point(30, -3)], jade)
        if sin(a) < 0:
            p.line([point(28, -5), point(33, -10)], '#d99246')
    for y in range(64):
        for x in range(64):
            r = hypot(x-31.5, y-31.5)
            light = x + y < 54
            if r < 26:
                p.point((x, y), (0, 0, 0, 0))
            elif r < 29:
                c = dark if r < 26.7 or r > 28.6 else (
                    ('#ffe292' if light else '#d99043') if r < 27.7 else
                    ('#bd6931' if light else '#793728'))
                p.point((x, y), c)
    im.save(GUI / 'hind_sight_rim.png')


def lid(stage):
    im = Image.new('RGBA', (64, 64))
    p = ImageDraw.Draw(im)
    shades = ['#121625', '#143344', '#135258', '#21756c', '#3e9985', '#78c5a2']
    for x in range(64):
        u = abs(x - 31.5)
        # Both margins meet on a gently bowed sleeping line.
        bow = 3 - 6*(u/26)**2
        gap = (2-stage)*26/3 * max(0, 1-(u/26)**2)**.72
        for y in range(64):
            if hypot(u, y-31.5) >= 27:
                continue
            v = y-31.5-bow*(stage+1)/3
            distance = abs(v)-gap
            if distance < 0:
                continue
            # Staggered fans of feather tips above and below the lash line.
            row = int(distance//6)
            curl = (u + .45*distance + 4*(row%2)) % 9
            edge = distance%6 - 1.6 + abs(curl-4)*.48
            tone = 2 if edge < 0 else 4 if edge < 1.3 else 3
            tone += int(x < 30 and v < 0) - int(v > 0 or u > 20)
            if distance < 3:
                tone = 0 if distance < 1.2 else 4 if v < 0 else 2
            p.point((x, y), shades[tone])
    im.save(GUI / f'hind_sight_lid_{stage}.png')


rim()
for stage in range(3):
    lid(stage)


def wish():
    im = Image.new('RGBA', (32, 32))
    p = ImageDraw.Draw(im)
    rng = Random(714)

    def stroke(colour, *points):
        # Rub over a fine continuous line with a broken, lighter second edge.
        p.line(points, colour)
        for (x, y), (a, b) in zip(points, points[1:]):
            n = max(abs(a-x), abs(b-y))
            for i in range(n):
                if rng.random() < .32:
                    continue
                dx, dy = (0, 1) if abs(a-x) > abs(b-y) else (1, 0)
                p.point((round(x+(a-x)*i/n)+dx, round(y+(b-y)*i/n)+dy), colour)

    def frame(n):
        im.save(GUI / f'childs_favor_{n}.png')

    pink, sun, blue, green = '#ff6393', '#ffde42', '#53ccff', '#a3eb42'
    stroke(pink, (2,21),(7,22),(14,20),(13,28),(2,29),(2,20))
    stroke('#ff9437', (3,24),(11,23),(4,26),(12,25),(8,27))
    stroke(sun, (7,22),(7,24),(9,23),(8,21))
    frame(0)
    stroke(blue, (2,21),(1,16),(3,14),(11,13),(13,15),(14,20))
    stroke(green, (2,20),(9,18),(14,20))
    stroke(sun, (6,17),(5,12))
    stroke(sun, (10,16),(11,11),(13,10))
    frame(1)
    stroke(sun, (3,6),(7,5),(8,1),(10,5),(14,5),(11,8),(12,12),(8,9),(5,11),(6,8),(3,6))
    stroke(pink, (14,12),(17,9),(17,7))
    stroke(blue, (3,12),(1,10))
    frame(2)

    def person(x, y, colour, smile):
        stroke(colour, (x,y),(x-3,y-2),(x-3,y-5),(x,y-7),(x+2,y-6),(x+3,y-2),(x,y))
        p.point([(x-1,y-4),(x+1,y-4)], smile)
        p.line([(x-1,y-2),(x,y-1),(x+1,y-2)], smile)
        stroke(colour, (x,y),(x+1,25),(x-2,29))
        stroke(colour, (x+1,25),(x+3,28))
    person(19,19,green,pink)
    stroke(green, (16,19),(19,22),(23,21))
    frame(3)
    person(27,16,blue,sun)
    stroke(blue, (23,21),(27,19),(30,16))
    stroke('#ff9637', (24,11),(26,10),(29,10),(31,13))
    frame(4)
    stroke('#ff4266', (22,8),(18,5),(18,2),(20,1),(22,3),(24,1),(26,2),(25,5),(22,8))
    frame(5)


wish()
