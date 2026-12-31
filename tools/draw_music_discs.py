"""
Draws the Abyss's music discs, one for each song: the game's own disc, pressed from the stuff of the song's floor, with a small mark at the middle for the song.
Run from anywhere: python3 tools/draw_music_discs.py FOLDER
"""
import sys
from pathlib import Path
from PIL import Image

# The game's disc: a its rim, b and c its face and the grooves that catch the light, e the near edge of the face, g the side of it.
DISC = [
    '................', '................', '................',
    '.....aaaaa......',
    '..aaabbbbbaaa...',
    '.abbbbcbccbbba..',
    'abbccbbbbbbcbba.',
    'abcbbbbbbbbbcba.',
    'abbcbbbbbccbbba.',
    'aebbbccbcbbbbea.',
    '.geeebbbbbeeeg..',
    '..gggeeeeeggg...',
    '.....ggggg......',
    '................', '................', '................',
]
# Each floor's rim, face, groove, near edge and side, and what is scattered on the face or run round the edge, as column,row,colour.
FLOORS = {
    # Slate with stars in it.
    'chokmah': ('2b343b 46525b 5a6871 38434b 1d242a', '3,6,cfe0f5 11,5,cfe0f5 12,8,9db8de 4,9,9db8de 9,10,cfe0f5'),
    # The dark sea.
    'binah': ('142422 213c37 2f5b53 1a302c 0b1413', '2,10,4c877a 3,10,3c7166 6,11,4c877a 7,11,6ba497 8,11,4c877a 11,10,3c7166 12,10,4c877a'),
    # Black leaves, and the pale bark under them.
    'daat': ('0a0e0c 161f1a 243328 0f1612 050706', '1,10,9a8d7e 2,10,ded5c4 4,11,c3b8a6 5,11,9a8d7e 7,11,fbf7ec 8,11,c3b8a6 10,11,ded5c4 12,10,c3b8a6'),
    # Rain and sky.
    'chesed': ('5a7890 86a9bf a9cadb 7095ac 40586c', '4,5,dcedf5 3,6,dcedf5 11,9,dcedf5 10,10,dcedf5'),
    # Cooling slag, still red at the edge.
    'gevurah': ('2a1412 451b18 5e2420 35100e 180807', '2,10,c8451c 3,10,8a2a16 4,11,e8752a 6,11,c8451c 7,11,f5b13d 9,11,e8752a 11,10,c8451c 12,10,e8752a'),
    # White marble run with gold.
    'tiferet': ('a08c5c e6dfcd fbf8ef cfc3a5 7c6a40', '2,7,d9a53a 3,8,d9a53a 4,9,e6b94c 11,5,e6b94c 12,6,d9a53a 8,10,d9a53a'),
    # Moss and ivy.
    'netzach': ('2c3a1c 4b6130 647d40 3b4d26 1c2612', '2,10,86a653 4,11,6f8e45 7,11,86a653 10,11,6f8e45 12,10,86a653 2,6,86a653 12,7,86a653'),
    # Panelling and brass.
    'hod': ('2b180d 5c3820 7a4d2c 472a17 170c06', '2,10,b07f2c 3,10,d9a94a 4,11,b07f2c 5,11,d9a94a 6,11,f0cd72 7,11,f0cd72 8,11,d9a94a 9,11,b07f2c 10,11,b07f2c 11,10,d9a94a 12,10,b07f2c'),
    # Salt under the moon.
    'yesod': ('46466e 6f6f9e 8d8dbb 5a5a87 2d2d4c', '2,10,e3e1ec 3,10,b9b8d8 5,11,b9b8d8 7,11,f8f8fc 8,11,e3e1ec 11,10,b9b8d8 12,10,e3e1ec'),
    # Earth, in the four colours it has there.
    'malkuth': ('211c17 3b332b 4d4338 2d2620 13100d', '1,10,c9b04c 2,10,dcc765 3,10,c9b04c 4,11,7a8240 5,11,8f994e 6,11,7a8240 8,11,b65d32 9,11,cf713f 10,11,b65d32 11,10,6f7a8c 12,10,55606f'),
    # Leaves in the light, and blossom.
    'paradise': ('2f7a34 5cb84a 86d765 469c3e 1f5526', '2,6,fff6c9 3,9,fbd3e0 11,5,fbd3e0 12,8,fff6c9 9,10,fbd3e0 2,8,d2f59a'),
}
# Each song's floor, its mark, seven wide from the fourth column and the sixth row, and the mark's colours. The disc's hole is always h.
SONGS = {
    # O Holy Night: the stable, with the light on in it, and the star
    'music.abyss.chokmah': ('chokmah', '...y... ..rrr.. .rrhrr. rrylyrr .rylyr.', 'y=ffe9a3 r=a9763f h=3a2a1c l=fff8dc'),
    # Star in the East
    'music.abyss.chokmah.2': ('chokmah', '...y... ..yyy.. wyyhyyw ..yyy.. ...y...', 'y=ffe9a3 w=e0b455 h=2a3037'),
    # We Three Kings: a crown with three stones
    'music.abyss.chokmah.3': ('chokmah', 'b..w..r y..y..y yyyhyyy .yyyyy. .ooooo.', 'y=ffd35a o=c98d2c b=6fb4e8 w=ffffff r=e8584f h=2a3037'),
    # The Ferryman's Song: the ferry, and the lamp on it
    'music.abyss.binah': ('binah', '.l..... .p..... .p.h..b bbbbbbb .bbbbb.', 'l=ffd35a p=a9c2ba b=eef4ee h=0b1413'),
    # The Music Box, open, with its key
    'music.abyss.binah.2': ('binah', 'ddddd.. dgggd.. bbbhbkk bmmmb.k bbbbb..', 'd=8a5a3c g=ffd35a b=c79a62 m=7a4c30 k=eef4ee h=0b1413'),
    # Jesus, Lover of My Soul: a heart
    'music.abyss.binah.3': ('binah', '.ll.ll. lllllmm .llhmm. ..lmm.. ...m...', 'l=eef4ee m=a9c2ba h=0b1413'),
    # Wayfaring Stranger, at rest: a scythe laid by, and a light over it
    'music.abyss.binah.rest': ('binah', '...y... ..yyy.. ...h... sssss.. ....pss', 'y=ffcf7a s=eef4ee p=8a5a3c h=0b1413'),
    # Pange Lingua: the bread and the cup
    'music.daat.tree': ('daat', '..www.. .ccwcc. .crhrc. ..ccc.. ..ddd..', 'w=fffdf2 c=e6b94c d=a87424 r=c02a3c h=2a0a10'),
    # Showers of Blessing
    'music.abyss.chesed': ('chesed', '..www.. .wwwww. wwwhwww .b.b.b. b.b.b..', 'w=ffffff b=2f6fa8 h=40586c'),
    # Come, Ye Sinners: the door standing open
    'music.abyss.chesed.2': ('chesed', '..www.. .wyyyw. .wyhyw. .wyyyw. .wyyyw.', 'w=ffffff y=ffd766 h=9a6a1e'),
    # Come, Thou Fount of Every Blessing
    'music.abyss.chesed.3': ('chesed', '.bb.bb. b..b..b b..h..b sssssss .ttttt.', 'b=2f6fa8 s=ffffff t=c9c2b4 h=1d4a78'),
    # Dies Irae: a skull
    'music.abyss.gevurah': ('gevurah', '.wwwww. .wkwkw. .wwhww. ..sss.. ..s.s..', 'w=f0e6d2 s=c0ad90 k=1a0807 h=1a0807'),
    # Didn't My Lord Deliver Daniel: the lion
    'music.abyss.gevurah.2': ('gevurah', '.mmmmm. mykykym mmyhymm .mwwwm. ..mmm..', 'm=a85a1c y=f0b54a k=1a0807 w=f7e2b0 h=1a0807'),
    # Were You There: the cross
    'music.abyss.gevurah.3': ('gevurah', '...w... ..www.. ...h... ...w... ...s...', 'w=f0e6d2 s=c0a585 h=a8805c'),
    # Battle Hymn of the Republic: the terrible swift sword
    'music.abyss.gevurah.4': ('gevurah', '...s... ...s... ...h... .ggggg. ...o...', 's=f0f0f0 h=9aa0a6 g=e0a03a o=b06a20'),
    # Jacob's Ladder
    'music.abyss.tiferet': ('tiferet', '.g...g. .gooog. .g.h.g. .gooog. .g...g.', 'g=7a4a10 o=c9861c h=6b4a14'),
    # Wrestling Jacob: the breaking of the day
    'music.abyss.tiferet.2': ('tiferet', '...o... .o.y.o. ..yhy.. oyyyyyo bbbbbbb', 'y=ffcf3f o=d98b1f b=7a5a8c h=6b4a14'),
    # Angel Band: a pair of wings
    'music.abyss.tiferet.lit': ('tiferet', 'bb...bb bbb.bbb .bbhbb. .cb.bc. ..c.c..', 'b=5f8fc4 c=3f6a9c h=6b4a14'),
    # Angel Band, slow: a lyre
    'music.abyss.tiferet.lit.2': ('tiferet', 'oo...oo .ggggg. .oshso. .osyso. ..ooo..', 'o=d98b1f g=8a5a14 s=fffdf2 y=8a5a14 h=6b4a14'),
    # Go Down, Moses: the sea, and the way through it
    'music.abyss.netzach': ('netzach', 'wb...bw bb.s.bb bbshsbb bsssssb bsssssb', 'b=2f7fb0 w=d5f0f7 s=e2cc8a h=6d5a2a'),
    # Lo, How a Rose E'er Blooming
    'music.abyss.netzach.2': ('netzach', '...r... ..rpr.. .rphpr. ..rrd.. .g.d.g.', 'r=d83a4c p=f38a92 d=8d1b2f h=4a0f1b g=a3c566'),
    # Bringing in the Sheaves
    'music.abyss.netzach.3': ('netzach', 'y.y.y.y .yyyyy. ..rhr.. ..yyy.. .o.o.o.', 'y=f5cf5a o=c9952e r=b5472c h=5a1f12'),
    # Wonderful Words of Life: the book
    'music.abyss.hod': ('hod', '....... pppsppp ptthttp pppsppp ccccccc', 'p=f3e8cb t=a58f66 s=c8b488 c=a8352c h=2b180d'),
    # O Come, O Come, Emmanuel: the key of David
    'music.abyss.hod.2': ('hod', 'ggg.... g.g.... g.ghggg ggg.g.g .......', 'g=f0cd72 h=a87a2a'),
    # How Firm a Foundation: laid stone
    'music.abyss.hod.3': ('hod', '.sstss. ttttttt ssshsss ttttttt sstsstt', 's=cfc6b4 t=8d8270 h=2b180d'),
    # Der Mond ist aufgegangen
    'music.abyss.yesod': ('yesod', '..www.. .ww.... .wwh... .www.w. ..www..', 'w=fbfbff h=2d2d4c'),
    # Fairest Lord Jesus: a lily
    'music.abyss.yesod.2': ('yesod', 'w..w..w ww.w.ww .wwhww. ..www.. ...g...', 'w=fbfbff g=8fc48a h=d9a94a'),
    # All Through the Night: a candle
    'music.abyss.yesod.3': ('yesod', '...y... ..yoy.. ..yhy.. ..wwv.. ..wwv..', 'y=ffe9a3 o=ff9d3a w=fbfbff v=c5c4e0 h=b0481c'),
    # Abide with Me: the last of the sun
    'music.abyss.malkuth': ('malkuth', '..rrr.. .rooor. roohoor ddddddd .......', 'r=b65d32 o=f08a3a d=6f7a8c h=2a2119'),
    # What Wondrous Love Is This: the crown laid down
    'music.abyss.malkuth.2': ('malkuth', '....... g..g..g ggghggg .ggggg. .ddddd.', 'g=f0c64e d=a87424 h=2a2119'),
    # Lead, Kindly Light: a lantern
    'music.abyss.malkuth.3': ('malkuth', '...i... ..iii.. .iyhyi. .iywyi. .iiiii.', 'i=8b93a0 y=ffb93f w=fff3c0 h=a35a12'),
    # Shall We Gather at the River
    'music.abyss.pardes': ('paradise', 'bbb.... .bwbb.. ...hbbb .bbwbb. bbbb...', 'b=2f8fd0 w=d5f3ff h=1a4a78'),
    # For the Beauty of the Earth: the fruit
    'music.abyss.pardes.2': ('paradise', '...sl.. ..oso.. .oyhoo. .oyooo. ..ooo..', 'o=f08a24 y=ffd35a s=6a4220 l=c6f28a h=7a3a0c'),
    # In the Sweet By and By: the house over there
    'music.abyss.pardes.3': ('paradise', '...r... ..rrr.. .rrhrr. .wwdww. .wwdww.', 'r=c4483a w=fffbe8 d=d9a53a h=5a1a14'),
}


def rgb(h):
    return (*bytes.fromhex(h), 255)


def draw(song):
    floor, mark, colours = SONGS[song]
    ramp, more = FLOORS[floor]
    im = Image.new('RGBA', (16, 16))

    def put(x, y, rows, of):
        for j, row in enumerate(rows):
            for i, c in enumerate(row):
                if c != '.': im.putpixel((x + i, y + j), rgb(of[c]))

    put(0, 0, DISC, dict(zip('abceg', ramp.split())))
    for at in more.split():
        x, y, c = at.split(',')
        im.putpixel((int(x), int(y)), rgb(c))
    put(4, 5, mark.split(), dict(c.split('=') for c in colours.split()))
    return im


if __name__ == '__main__':
    out = Path(sys.argv[1])
    out.mkdir(parents=True, exist_ok=True)
    for s in SONGS: draw(s).save(out / f'music_disc_{s.replace(".", "_")}.png')
