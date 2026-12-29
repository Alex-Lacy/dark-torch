"""Ten relic pictures, matched to how each looks when it's worn, and the Fletcher's three arrows as one set.
Run from the repository root with Pillow. Each character places one solid pixel."""
from pathlib import Path
from PIL import Image

NEW = Path("src/main/resources/assets/darktorch/textures/item/relic")
icons = {}

def sprite(name, colors, rows, base=None):
    palette = {key: bytes.fromhex(value) + b'\xff'
               for key, value in (pair.split('=') for pair in colors.split())}
    icon = Image.new('RGBA', (16,16)) if base is None else base.copy()
    for y, row in enumerate(rows.strip().splitlines()):
        assert len(row) <= 16 and y < 16, (name, row)
        for x, key in enumerate(row):
            if key != '.':
                icon.putpixel((x,y), tuple(palette[key]))
    if name:
        icons[name] = icon
        icon.save(NEW / (name+'.png'))
    return icon

sprite('albatross', 'k=202533 d=404b61 s=77859a m=a6b5c2 w=e4e9ec W=fbfcf8 b=5a3f26 t=b98f58 o=92421c a=ef9e35 y=ffda79', """
...tb........tb
....tb......tb
.....tb....tb
......btbbtb
.......bttbkk
......kWWmsdk
......kWmsmdk
......kWsdssk
......kwmddsk
......kWwsddk
.....kWWwmsdk
....kWWWWmksk
...okWkwwskk
.oyaaWwmsk
oaaaaoook
.oo
""")

sprite('iron_road', 'k=232933 d=4e5966 s=8898a6 m=b2c2cc w=e5eff2 b=502c1c r=a96937 t=e1a45b', """
................
....kbkkkbkk
..kbbtmmmtbbkk
.kmwtbsssbtrwmk
.btbrbmmmbrbbtb
kwrkmkbbbkkskrmk
ktbm........sbrk
kmbk........kbsk
kwbb..b..b..bbsk
btwtkktkktkktmrb
brmwwwwwwwwwmsbr
kmbrddrddrddrbsk
.kstbbtbbtbbtsk
..kmwwwwwwwmsk
...rddrddrddr
...b..b..b..b
""")

sprite('four_rivers', 'k=120f11 b=261f1c c=433930 h=66564a r=501511 R=bd4520 t=e47338 g=293214 G=798b30 v=4b5e21 y=785116 Y=dfb53e l=f6d765', """
................
....kkkkkkkk
..kkhccccccckk
.kccbbbbbbbbcck
.kbbkkkkkkkkbbk
.kbk........kbk
.khck......kcbk
.rbhhcccccccbbk.
.rtRbbbbbbbbRRr.
.gRttRRRRRRRrrgr
.gvvrrrrrrrrgvgr
.yGGGGGGGGGGvgy
.ylvvvvvvvvvyyk
..yYllYYYYYYyk
...kyyyyyyyyk
""")

sprite('sleepwalker', 'k=291b49 d=3f2a66 v=6440a0 m=8f66d0 h=bd9cf0', """
................
..........dhhmd
..dhhmd..dhv.kv
.dhv.vmd.hm..kv
.hm...vmhm..dmk
.dv...dhhddmmk
..dhhmhvmhvvk
.dhmvvdkvmhmmd
dhv..dhvk..vmmd
mv..dhv..dmmkvmk
v..dhv.dhmvk.mvk
v.dhmdmvvk...dmk
vmhmvvk....dmvmk
dhvmd...dhmvk.mv
.mvvmhhmvvk...kv
.vk.dkkkk......k
""")

sprite('keraunos', 'k=203461 b=396ac1 s=75baff i=c4f4ff w=ffffff g=60320e a=c67a16 y=ffce49 h=fff4a1', """
..............sk
............siwk
..........siwwb
........siwwwb
......siwwwib
....siwwib
...kbbghykkk
.....ghayysisk
.....sgyagwik
....siwggwbk
...siwwwib
..kbbwiwk
..kiwsk
.kiwbk
.wwk
sk
""")

sprite('ogs_measure', 'k=15191e d=29303a s=52606f m=95a5af h=c8d3d5 w=f4faf7', """
................
................
................
..kk.kk..kk.kk
.kwhkhhkkhhkhhk
kwhmmhmhhmhmhmsk
khkkmkkmskkmkkmk
km..s..ms..s..sk
km..d..sd..d..sk
ks..d..sd..d..dk
kskkmkkmskkmkkdk
kmmmhmmmhmmhmmsk
.kssmsssmsssmsk
..kddddddddddk
...kkkkkkkkkk
""")

sprite('mustard_seed', 'b=39251a r=694638 t=927355 k=385364 d=769ba9 m=b5d7dc i=e1f6f6 w=ffffff o=ad5f10 y=ffb922 h=fff08d', """
..tr........tr
...tr......tr
....tr....tr
.....tr..tr
......bbbb
......ttrb
....kkimmkk
...kwwiiimdk
..kwwm....mdk
..kwm.hy...mk
..ki.hyyy..dk
..ki.yyyo..dk
..kmi.oo..mdk
...kmi...mdk
....kdmmmdk
......kkk
""")

# All shafts follow x + y = 15. The heads overlap the same joint.
def arrow(name, feathers, colors, rows):
    base = sprite(None, 'F=15171b D=32251a H=6b5233 T=ab8554 '+feathers, """
.
.
.
.
.
.........TD
........THDF
.......THDF
......THDF
.....THDF
..CB.HHDF
.CBCHHDF
.BCBCDF
..FBCBBF
...FBCF
....FF
""")
    sprite(name+'_arrow', 'A=8d97a3 I=565e69 G=d2dae0 E=2b2f36 F=15171b '+colors, rows, base)

arrow('pinning', 'C=4a3f52 B=6f617a', 'D=32251a H=6b5233', """
.
..........AIF.GF
.........AF.AGGF
........IF.AIGF
..........AIAFIF
.......AID.IF.IF
......IF.H..F.EF
..........AIF
...........EF
...........F
""")

arrow('splitting', 'C=94372a B=e17050', 'D=32251a H=876239 T=ab8554', """
......AF.....AGF
.....AGIF....GGF
....AGIIEF..AIAF
......THD..AIF
......THD.HDF
.......HDHDF.I
.......HHDF.AGIF
........HHHHHGIF
.........DDDIIF
.............F
""")

arrow('lamp', 'C=93856b B=f2dfad', 'o=bb5312 a=fa9120 y=ffdf46 w=fffddb k=432818 t=b88136', """
.............AGF
.............GGF
............AIAF
..........tkIF
.........tkaktk
........tkyayktt
........kwwkoyak
........kyywkyk
.........ktkkk
..........kk
""")
