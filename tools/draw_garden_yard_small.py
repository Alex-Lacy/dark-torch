"""The yard's small things: the plinth with its notches, four items, the pictures the children scratch on the ground, and the ring for a post.
First-draft art by Opus: **needs Astra review**. Run from the repository root."""
import json
import math
import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, 'tools')
from sculpt import Noise, hexes, pick  # noqa: E402

R = Path('src/main/resources/assets/darktorch')
CUT = hexes('716d67 85817a 9a958d ada8a0 bfbab1 d0cbc2')
BARK = hexes('3d2716 553720 6d482b 875c38 a17349')
PALE = hexes('8f7146 b99763 d2b27c e6cb98')
STEPS = (0, 1, 2, 3, 4, 6, 8, 12)


def save(im, name):
    out = R / 'textures' / f'{name}.png'
    out.parent.mkdir(parents=True, exist_ok=True)
    im.save(out)


def write(name, of):
    out = R / f'{name}.json'
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(of, indent=1) + '\n')


# ---- The plinth: her block, empty, at the size it has on her ----

def rough(x, y, r, noise, extra=0):
    stroke = (x + 2 * y + round(2 * noise(x, y, 0, 5))) % 6
    return pick(CUT, 2.3 + noise(x, y, 7, 3) + (-1.4 if stroke == 0 else 0.8 if stroke == 1 else 0) + extra + r.uniform(-0.3, 0.3))


def plinth():
    r, noise = random.Random(5), Noise(5)
    side = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16): side.putpixel((x, y), (*rough(x, y, r, noise, 0.8 if y == 0 else 0), 255))
    save(side, 'block/garden_yard_plinth_side')
    seat = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            far = max(abs(x - 5.5), abs(y - 5.5))
            seat.putpixel((x, y), (*(pick(CUT, 5.2 - 0.35 * far + r.uniform(-0.2, 0.2)) if far < 4 and (x, y) not in ((2, 2), (9, 9)) else rough(x, y, r, noise, 0.7)), 255))
    save(seat, 'block/garden_yard_plinth_seat')
    dark = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16): dark.putpixel((x, y), (*r.choice(((78, 74, 70), (86, 82, 77), (92, 88, 83))), 255))
    save(dark, 'block/garden_yard_plinth_hollow')
    # The front: eight rows of it, and under them the two rows of its top edge, which the first six notches run over. The next six are a second row.
    plain = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16): plain.putpixel((x, y), (*(CUT[4] if y in (0, 9) and r.random() < 0.8 else rough(x, y + 20, r, noise, 0.9 if y in (8, 9) else 0)), 255))
    for n in STEPS:
        im = plain.copy()
        for i in range(n):
            row, k = divmod(i, 6)
            x = 1 + 2 * k
            for y in ((9, 0) if row == 0 else (2,)): im.putpixel((x, y), (58, 53, 49, 255))
            if row == 0: im.putpixel((x, 1), (*CUT[1], 255))
        save(im, f'block/garden_yard_plinth_front_{n}')
        write(f'models/block/garden_yard_plinth_{n}', model(n))
    write('models/block/garden_yard_plinth', {'parent': 'darktorch:block/garden_yard_plinth_0'})


def model(n):
    def box(x, y, z, w, h, d, front='#side', top='#side', uv=None):
        """In her own units: x to her left, y down from the ground, z from her front."""
        a, b = [x + 8, -y - h, z + 8], [x + w + 8, -y, z + d + 8]
        u, v = uv or (0, 0)
        flat = lambda t, w, h, u=u, v=v: {'uv': [u, v, min(16, u + w), min(16, v + h)], 'texture': t}
        faces = {f: flat('#side', w if f in ('south', 'down') else d, d if f == 'down' else h) for f in ('south', 'east', 'west', 'down')}
        # North is seen from the front, so its pixels run from her left to her right.
        faces['north'] = flat(front, w, h, 6 - x - w, y + 8) if front == '#front' else flat(front, w, h)
        # Turned about, so that each notch in the edge meets its other half in the front.
        faces['up'] = {'uv': [12, 10, 0, 8], 'texture': '#front'} if top == '#front' else flat(top, w, d, 0, 2) if top == '#seat' else flat(top, w, d)
        if y + h == 0: faces['down']['cullface'] = 'down'
        return {'from': a, 'to': b, 'faces': faces}
    boxes = [box(-6, -1, -6, 12, 1, 2, '#front'), box(-6, -8, -6, 12, 3, 2, '#front', '#front'), *(box(x, -5, -6, 2, 4, 2, '#front') for x in (-6, -1, 4)),
             box(-6, -8, -4, 12, 8, 10, '#hollow', '#seat'), box(-6.4, -8.6, -3.5, 3, 2, 3, uv=(4, 3)), box(3.4, -8.8, 3.4, 3, 2, 3, uv=(9, 5)), box(-6.5, -4, 1, 1, 3, 4, uv=(2, 8)), box(5.5, -5.5, -3, 1, 4, 3, uv=(7, 9)), box(-3, -5, 5.6, 5, 4, 1, uv=(5, 6))]
    at = 'darktorch:block/garden_yard_plinth_'
    return {'parent': 'minecraft:block/block', 'textures': {'particle': at + 'side', 'side': at + 'side', 'seat': at + 'seat', 'hollow': at + 'hollow', 'front': f'{at}front_{n}'}, 'elements': boxes}


# ---- Pictures in letters ----

def draw(rows, colours):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        assert len(row) == 16, (row, len(row))
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), (*colours[ch], 255))
    return im


def item(name, im):
    save(im, f'item/{name}')
    write(f'models/item/{name}', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'darktorch:item/{name}'}})
    write(f'items/{name}', {'model': {'type': 'minecraft:model', 'model': f'darktorch:item/{name}'}})


def ring(radius, thick, at):
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            d, a = math.hypot(x - 7.5, y - 7.5), math.degrees(math.atan2(y - 7.5, x - 7.5))
            if radius - thick <= d < radius: im.putpixel((x, y), (*at(d, a, x, y), 255))
    return im


def hoop(d, a, x, y):
    lit = (1.4 if x + y < 14 else -0.2) if d > 6.2 else (-1.4 if x + y < 15 else 0.6)
    if -82 < a < -28: return pick(PALE, 1.8 + lit * 0.8)
    if -98 < a <= -82 or -28 <= a < -12: return BARK[0]
    return pick(BARK, 2.1 + lit)


SLATE = ['................', '..ffffffffffff..', '.fhhhhhhhhhhhhF.', '.fhsssssssssssF.', '.fhswwwsssssssF.', '.fhswswssssssaF.', '.fhswwwsssswwaF.', '.fhsswssssswssF.', '.fhwwwwwsswwssF.', '.fhsswsssswsssF.', '.fhswswswwwsssF.', '.fhswswswsssssF.', '.fhsssssssssssF.', '.fssaaaasaaaaaF.', '..FFFFFFFFFFFF..', '................']
HORNS = ['................', '................', '..y..........y..', '.yoo........ooy.', '.oor........roo.', '.rer........rer.', '.der........red.', '.dde........edd.', '.ddd........ddd.', '.mddd......dddm.', '..mdddm..mdddm..', '...mddml.mddm...', '....mmll.lmm....', '......l..l......', '................', '................']
PENNANT = ['..gg............', '..bprr..........', '..bprrrrr.......', '..bqrrrrrrrr....', '..bpqrwwrrrrrrr.', '..bqrrwwrrrrrrq.', '..bprrrrrrrrq...', '..bqrrrrrq......', '..bpqqq.........', '..bk............', '..bk............', '..bk............', '..bk............', '..bk............', '..bk............', '..kk............']


# One line each, as a finger would go. 'o' is where it pressed.
SCRATCHES = {
    'steps': ['................', '................', '..........oxxxx.', '..........x...x.', '..........x...x.', '..........x...x.', '......oxxxx...x.', '......x.......x.', '......x.......x.', '......x.......x.', '..oxxxx.......x.', '..x...........x.', '..x...........x.', '..oxxxxxxxxxxxo.', '................', '................'],
    'posts': ['................', '.xxx........xxx.', '.x.x........x.o.', '.x.x........x.x.', '.x.x........x.x.', '.x.x........x.x.', '.o.x...xx...x.x.', '.x.x..x..x..x.x.', '.x.x.x....x.x.x.', '.x.x.x....o.x.x.', '.x.x..x..x..x.x.', '.x.x...xx...x.x.', '.x.x........x.x.', 'xx.xxxoxxxxxx.xx', '................', '................'],
    'water': ['................', '................', '...xx.....xx....', '..x..x...x..x...', '.o....x.x....x.o', '.......x......x.', '................', '...xx.....xx....', '..x..x...x..x...', '.o....x.x....x.o', '.......x......x.', '................', '...xx.....xx....', '..x..x...x..x...', '.o....x.x....x.o', '.......x......x.'],
    'perch': ['......oxx.......', '......x.x.......', '......xxx.......', '....x..x..x.....', '.....xxxxx......', '.......x........', '......x.x.......', '......x.x.......', '...oxxxxxxxxo...', '...x........x...', '...x........x...', '...x........x...', '...x........x...', '...x........x...', '.xxoxxxxxxxxoxx.', '................'],
    'bell': ['................', '.......xx.......', '......x..x......', '.......xx.......', '.....oxxxxo.....', '....x......x....', '....x......x....', '....x......x....', '....x......x....', '...x........x...', '...x........x...', '..x..........x..', '.oxxxxxxxxxxxxo.', '......x..x......', '.......xx.......', '................'],
    'hoop': ['................', '.....xxxxx......', '...xx.....xx....', '..x.........x...', '..x.........x...', '.x...........x..', '.x...........x..', '.x...........x..', '.x...........o..', '.x...........x..', '..x.........x...', '..x.........x...', '...xx.....xx..x.', '.....xxoxx...x..', '............x...', 'xxxxxxxxxxxx....'],
    'sand': ['...........xx...', '..........x..x..', '...........xx...', '...........x....', '..........x.....', '..........x.....', '.........x......', '......xxxx......', '.....x..x.x.....', '....x..xxx.x....', '...x...xxx..x...', '...x.o..x...x...', '..x......o...x..', '.x..o.....o...x.', 'x......o.......x', 'xxxxxxxxxxxxxxxx'],
    'column': ['......oxxxo.....', '......x.x.x.....', '......xxxxx.....', '......x...x.....', '......x.x.x.....', '......x...x.....', '......xxxxx.....', '......x...x.....', '......x..xx.....', '......x...x.....', '......xxxxx.....', '......x...x.....', '......xx..x.....', '......x...x.....', '.xx.xxoxxxoxx.xx', '................'],
    'ladder': ['................', '....o.....o.....', '....x.....x.....', '....xxxxxxx.....', '....x.....x.....', '....x.....x.....', '....xxxxxxx.....', '....x.....x.....', '....x.....x.....', '....xxxxxxx.....', '....x.....x.....', '....x.....x.....', '....xxxxxxx.....', '....x.....x.....', '.xx.o.xxx.o.xxx.', '................'],
    'flowers': ['................', '...........xx...', '..........xoox..', '...xx.....xoox..', '..xoox.....xx...', '..xoox......x...', '...xx...xx..x.x.', '...x...xoox.xx..', '.x.x...xoox.x...', '..xx.x..xx..x...', '...xx...x...x...', '...x..x.x.x.x...', '...x...xxx..x...', '...x....x...x...', 'xxxxxxxxxxxxxxxx', '................'],
    'children': ['................', '................', '......xxxx......', '.....x....x.....', '.xxx.x.oo.x.xxx.', 'x...xx....xx...x', 'xo.ox.xxxx.xo.ox', 'x...x.x..x.x...x', '.xxx.x....x.xxx.', '.x.x.x....x.x.x.', 'xx.xxx....xxx.xx', 'x...x.x..x.x...x', 'x...x.x..x.x...x', '.x.x..o..o..x.x.', '.o.o........o.o.', '................'],
    'school_hill': ['................', '................', '......x.x.......', '....x.....x.....', '...........x.xo.', '.x..........xxxo', '.xx........x.xo.', '.x.x..x......x..', '.x..x.......xx..', '.x...x.......x..', '.x....x......x..', '.x.....xo....x..', '.x...........x..', '.xxxxxxxx.xxxxxx', '................', '................'],
    'school_pond': ['.......oo.......', '.......xx.......', '..o....xx....o..', '...x...xx...x...', '...x...xx...x...', '.o..x..xx..x..o.', '..x..x....x..x..', '...x..x..x..x...', '....x......x....', '................', 'xx...xxxxxx...xx', '..xxx......xxx..', '................', '.xx...xxxx...xx.', '...xxx....xxx...', '................'],
    'school_night': ['.....xxxx.......', '...xxxx.....o...', '..xxx...........', '..xx.......x....', '.xxx............', '.xxx..........x.', '.xxx............', '..xxx......x....', '..xxxx....x.....', '....xxxxxx......', '................', '..oxx......oxx..', '.xo.xx....xo.xx.', '.x..xx....x..xx.', '..xxx......xxx..', '................'],
    'school_rain': ['..x...x..x...x..', '.x...x..x...x...', '................', '.....xxxxxx.....', '...xx......xx...', '..x..........x..', '.x............x.', '.x..........x.xx', '.x...........xx.', '..............x.', 'xxx..........xxx', '..x..........x..', '..x.xx..xx..xx..', '..xx..xx..xx.x..', '...xxxxxxxxxx...', '................'],
    'school_forge': ['.....o..o..o....', '.....xx.x.xx....', '.....x.x.x.x....', '.....xxxxxxx....', '................', '.....xxxxxx.....', '.....x....x.....', '.....x....x.....', '...xxxxxxxxxx...', '...x...x....x...', '...x...x....x...', '.xxxxxxxxxxxxxx.', '.x...x....x...x.', '.x...x....x...x.', '.xxxxxxxxxxxxxx.', '................'],
    'school_paper': ['................', '.............xxx', '..........xxx.x.', '.......xxx..xx..', '....xxx...xx.x..', '.xxx....xx..x...', 'xxxxxxxx....x...', '.....x.x...x....', '......xx..x.....', '......x.xx......', '......xx........', '...x............', '..x.............', '................', '.x..............', 'x...............'],
    'school_old': ['................', 'xxxxxxxx........', 'x......x........', 'x......xxxxx....', 'x......x....x...', 'x......x.....x..', 'x......x.....x..', 'x......x.oo..x..', 'x......x.oo..x..', 'x......x.....x..', 'x......x....x...', 'x....xxxxxxx....', 'x....x.x..x.....', 'x......x..x.....', 'x......x.xx.....', 'xxxxxxxxxxxxxxx.'],
    'over_the_water': ['................', 'oxx.............', '..xx............', 'xx..x...........', '.x...x..........', '.x....x.........', '.x....x..xx.....', '.x.....xx..x.xx.', '.x.....x...xx..x', '.x..............', '................', '.xx...xxx...xx..', 'x..xxx...xxx..xx', '................', '.xxx...xxx...xx.', 'x...xxx...xxx..x'],
    'two_on_the_wind': ['.......oo.......', '......x..x......', '.......xx.......', '......x..x......', '......xxxx......', 'x....x.oo.x....x', 'xxx..x....x..xxx', '.xxxxxxxxxxxxxx.', '...xx.xxxx.xx...', '.....x....x.....', '....x......x....', '................', '................', '......x..x......', '.......oo.......', '.xxxxxx..xxxxxx.'],
    'into_the_dark': ['................', 'oxx.............', '...xx....xxxxxx.', 'xx...x..xxxxxxxx', '.x....x.xxxxxxxx', '.x.....xxxx.xxxx', '.x......xx.o.xxx', '.x......xxx.xxxx', '.x......xxxxxxxx', '.x......xxxxxxxx', '.x......xxxxxxxx', '.x......xx.x.xxx', '.x......xx.x.xxx', '.x......xxxxxxxx', 'xxxxxxxxxxxxxxxx', '................'],
    'ferry': ['......xx........', '.....x..x.......', '.....xoox.......', '......xx........', '.....x..x.......', '....x.oo.x......', '....x....x...xx.', '.....xxxx...x..x', '.....x..x.......', '..xx...x..x.....', '.x..x.x....x....', 'x....x......x...', '................', '.xx...xxx...xx..', 'x..xxx...xxx..xx', '................'],
    'dry_feet': ['................', '..xx......xx....', '.x..x....x..x...', '.xoox....xoox...', '.x..x....x..x...', '..xx......xx....', '.xxxxx..xxxxx...', '.x..x.xx.x..x...', '.x..x....x..x...', '.oxxo....oxxo...', '................', '..xxx...xxx.....', '.x...x.x...x..x.', 'x.....x.....xx..', '................', 'xxxxxxxxxxxxxxxx'],
    'home_from_the_dark': ['xxxxxx..........', 'xxxxxxx.........', 'xxxxxxxx....x...', 'xxxxxxxx...x.x..', 'xxxxxxx...x...x.', 'xxxxxx...x.....x', 'xxxxx.oo.xxxxxxx', 'xxxx..xx..x...x.', 'xxxx.xxxx.x...x.', 'xxxx.x..x.x.o.x.', 'xxxx.xoox.x.x.x.', 'xxxx..xx..x.x.x.', 'xxxx.x..x.xxxxx.', 'xxxx.o..o.......', 'xxxxxxxxxxxxxxxx', '................'],
    'smock_air': ['................', '.....oxxxxo.....', '.....x....x.....', '.....x....x.....', '....x......x....', '....x......x....', '...x........x...', '...x........x...', '..x..........x..', '.x............x.', 'x..x........x..x', 'ox.xx.xxxx.xx.xo', '.xxx.x....x.xxx.', '................', '......x..x......', '.....xx..xx.....'],
    'smock_water': ['................', '.....oxxxxo.....', '.....x....x.....', '....x......x....', '....x......x....', '...xxx....xxx...', '...x..xxxx..x...', '..x..........x..', '..xxxx....xxxx..', '..x...xxxx...x..', '.x............x.', '.xxxx......xxxx.', '.x...xxxxxx...x.', '.oxxxxxxxxxxxxo.', '......x..x......', '.....xx..xx.....'],
    'smock_games': ['................', '.....oxxxxo.....', '.....x....x.....', '.....x....x.....', '.....x....x.....', '....xxxxxxxxo...', '....xxxxxxxx.x..', '....x......x..x.', '....x......x..x.', '....oxxxxxxo.x..', '......x..x.....x', '......x..x......', '......x..x......', '......x..x......', '.....xx..xx.....', '................'],
    'smock_company': ['................', '.....oxxxxo.....', '.....x....x.....', '....x......x....', '....x......x....', '...x........x...', '..oxxxxxxxxxxo..', '.x............x.', '.x....x.x.....x.', '.x.....x......x.', '.x....x.x.....x.', '.x............x.', '..xx........xx..', '....xxxxxxxx....', '......x..x......', '.....xx..xx.....'],
    'smock_away': ['................', '.....oxxxxo.....', '.xxxxx....xxxxx.', 'x..x........x..x', 'x.x.x......x.x.x', 'x..x........x..x', '.xxxxxxxxxxxxxx.', '...x........x...', '...x........x...', '...x........x...', '....oxxxxxxo....', '.....x....x.....', '.....x....x.....', '.....xxxxxx.....', '......x..x......', '.....xx..xx.....'],
    'torch': ['................', '......oxxo......', '.....x....x.....', '....x..xx..x....', '....x.x..x.x....', '....x..xx..x....', '.....x....x.....', '......oxxo......', '.......xx.......', '.......xx.......', '.......xx.......', '.......xx.......', '.......xx.......', '.......oo.......', '.xxx.xxxxxx.xxx.', '................'],
}


# Beside each row of strokes on a child's page of the slate.
TALLIES = {
    'air': ['................', '................', '............ooo.', '.........xxxx.x.', '.......xxx...xx.', '.....xxx....xx..', '....xx.....xxx..', '...xx....xxx.x..', '..xx...xxx..xx..', '..x..xxx..xxx...', '.xx.xx..xxx.x...', '.x.x..xxx..xx...', '.oxxxxx.xxxx....', '................', '................', '................'],
    'water': ['................', '.......o........', '.......x........', '......x.x.......', '......x.x.......', '.....x...x......', '.....x...x......', '....x.....x.....', '...x.......x....', '...x.......x....', '...x..x....x....', '...x..xx...x....', '....x..xx.x.....', '.....xx.xx......', '.......o........', '................'],
    'games': ['................', '.....xxxxx......', '...xx.....xx....', '..x.........x...', '..x.........x...', '.x...........x..', '.x...........x..', '.x...........o..', '.x...........x..', '.x...........x..', '..x.........x...', '..x.........x...', '...xx.....xx....', '.....xxoxx......', '................', '................'],
    'company': ['................', '......xxxx......', '.....x....x.....', '....x......x....', '....x......x....', '....x......x.xx.', '....x......xx..x', '....x......x...x', '....x.........x.', '....x........x..', '....x......xx...', '....oxxxxxxo....', '....x.x.x.xx....', '....x.x.x.xx....', '....oxxxxxxo....', '................'],
    'away': ['................', '................', '................', '...oxxxxxxxxo...', '..x..x....x..x..', '.x...x....x...x.', '.x...x....x..xxx', '.x...x....x.x..x', '.x...x....x.x.ox', '.x...x....x.x..x', '..x..x....x..xx.', '...oxxxxxxxxxx..', '................', '................', '................', '................'],
}


def scratch(rows, seed):
    """Pale lines, rubbed thin in places."""
    r, im = random.Random(seed), Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        assert len(row) == 16, (row, len(row))
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), (*((250, 246, 234) if ch == 'o' else r.choice(((232, 224, 206), (240, 233, 217), (216, 206, 186)))), 255))
    return im


def scratches():
    for i, (name, rows) in enumerate(SCRATCHES.items()): save(scratch(rows, i), f'block/garden_yard_draw_{name}')
    for i, (name, rows) in enumerate(TALLIES.items()): save(scratch(rows, 50 + i), f'gui/garden_yard/tally_{name}')


if __name__ == '__main__' and sys.argv[1:] == ['scratches']:
    scratches()
elif __name__ == '__main__':
    plinth()
    item('garden_yard_hoop', ring(7.7, 2.3, hoop))
    item('garden_yard_slate', draw(SLATE, dict(zip('fFhsaw', hexes('8a613a 553720 3a4048 4a525c 5b6570 eef0ea')))))
    item('garden_yard_horns', draw(HORNS, dict(zip('dmleroy', hexes('4c3e38 3b302c 6e5c52 74261a c23f15 ee7420 ffc058')))))
    item('garden_yard_pennant', draw(PENNANT, dict(zip('gbkprqw', hexes('d8b066 a17349 6d482b a51f20 d0342c 8a181c f4e6cf')))))
    save(ring(6.4, 2.1, lambda d, a, x, y: pick(PALE, 2.1 + ((1 if x + y < 15 else -0.6) if d > 5.4 else (-1.3 if x + y < 15 else 0.4)))), 'block/garden_yard_ring')
    scratches()
