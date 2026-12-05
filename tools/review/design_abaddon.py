"""Design sheet for Abaddon's head: four faces as burnished metal idols, a larger head, deeper relief, and a dark
underlay so the wings and wheels hold their colour by day. Run: python3 tools/review/design_abaddon.py <out png>"""
import sys, random
from common import *
from ents import *
import angel
from angel import *
from sheet_abaddon import relief_table, cam, NIGHT

MAN = """
kmmmmmmmmmmmmmmk
mhhhhhhGGhhhhhhm
mllllllllllllllm
mlBBBBllllBBBBlm
mlEPEllllllEPElm
mllllllNNllllllm
mllllllNNllllllm
mlllllNNNNlllllm
mllllllllllllllm
mlllMMMMMMMMlllm
mlldllllllllldlm
mdldldldldldldlm
kdldldldldldldlk
kkdldldldldldlkk
kkkdldldldldlkkk
kkkkdldlldldkkkk"""
LION = """
RMRMRMRMRMRMRMRM
MRMMRMMRRMMRMMRM
RMMFFFFFFFFFFMMR
MRFFFFFFFFFFFFRM
RMFBBBFFFFBBBFMR
MMFEPEFFFFEPEFMM
RMFFFFFFFFFFFFMR
MRFFFFFNNFFFFFRM
RMFFFFNNNNFFFFMR
MMFFFFFNNFFFFFMM
RMFFFmmFFmmFFFMR
MRFFwmmmmmmwFFRM
RMMFFwFFFFwFFMMR
MRMMFFFFFFFFMMRM
RMRMMFFFFFFMMRMR
MRMRMRMMMMRMRMRM"""
OX = """
WWOOOOOOOOOOOOWW
WWWOOOoOOoOOOWWW
OWWWOOOOOOOOWWWO
OOWWOOOOOOOOWWOO
OOOOOOOOOOOOOOOO
OOBBBOOOOOOBBBOO
OOEPEOOOOOOEPEOO
OOooOOOOOOOOooOO
OOOOOOOooOOOOOOO
OOOOOOOOOOOOOOOO
OOOZZZZZZZZZZOOO
OOZZZZZZZZZZZZOO
OOZZNNZZZZNNZZOO
OOZZZZGZZGZZZZOO
OOOZZZGGGGZZZOOO
OOOOOOOOOOOOOOOO"""
EAGLE = """
FfFFfFFFFFFfFFfF
FFFFFFFFFFFFFFFF
FBBFFFFFFFFFFBBF
FFBBBFFFFFFBBBFF
FFEPEBFFFFBEPEFF
FFFFFFYYYYFFFFFF
FfFFFYYYYYYFFFfF
FFFFFYYYYYYFFFFF
FFFFFYYYYYyFFFFF
FfFFFFYYYyyFFFfF
FFFFFFFYYyyFFFFF
FFfFFFFYyyFFFfFF
FFFFFFFFyyFFFFFF
FfFFfFFFyFFfFFfF
FFFFFFFFFFFFFFFF
FFfFFfFFFFfFFfFF"""
GLOW_WHITE, PUPIL = (255, 250, 222), (255, 110, 30)
PAL = {MAN: {'k': (88, 52, 18), 'm': (150, 96, 34), 'l': (212, 156, 66), 'h': (255, 222, 132), 'G': (255, 250, 222), 'B': (110, 66, 22), 'N': (240, 190, 96), 'M': (92, 52, 20), 'd': (140, 88, 30)},
       LION: {'M': (206, 140, 30), 'R': (150, 88, 14), 'F': (250, 204, 84), 'B': (150, 92, 20), 'N': (120, 66, 14), 'm': (110, 56, 14), 'w': (255, 244, 200)},
       OX: {'O': (150, 84, 44), 'o': (112, 58, 28), 'W': (250, 232, 180), 'Z': (198, 126, 74), 'N': (60, 30, 14), 'B': (96, 50, 22), 'G': (255, 214, 90)},
       EAGLE: {'F': (236, 226, 196), 'f': (190, 176, 140), 'B': (120, 100, 64), 'Y': (255, 190, 44), 'y': (196, 122, 16)}}
REL = {MAN: {'k': 1, 'm': 2, 'l': 2, 'h': 4, 'G': 5, 'B': 5, 'N': 7, 'M': 1, 'd': 4},
       LION: {'M': 4, 'R': 6, 'F': 2, 'B': 4, 'N': 7, 'm': 1, 'w': 5},
       OX: {'O': 2, 'o': 2, 'W': 8, 'Z': 5, 'N': 3, 'B': 4, 'G': 7},
       EAGLE: {'F': 2, 'f': 3, 'B': 5, 'Y': 8, 'y': 6}}


def head_and_relief():
    old = texture("darktorch:entity/abaddon/head").copy(); rnd = random.Random(41); rel = []
    for i, art in enumerate((MAN, LION, OX, EAGLE)):
        rows = art.strip().splitlines(); pal = dict(PAL[art], E=GLOW_WHITE, P=PUPIL); hs = dict(REL[art], E=1, P=1)
        assert all(len(r) == 16 for r in rows) and len(rows) == 16, art
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                c = pal[ch]
                if ch not in "EPG":
                    j = rnd.randint(-7, 7); c = tuple(max(0, min(255, v + j)) for v in c)
                old[y, 16 * i + x, :3] = c
        rel.append("".join(str(hs[ch]) for row in rows for ch in row))
    return old, rel


def boss(new, bg, size=(470, 430), ppb=40, zoom=None, **kw):
    sc = Scene(); right, up = cam(180, 6)
    humanoid(sc, at=(5.4, 0, 0), yaw=180)
    if new:
        tex, rel = head_and_relief()
        angel.UNDERLAY = 0.55 if sum(bg) > 300 else 0.0
        abaddon(sc, cam_right=right, cam_up=up, head_tex=tex, relief=rel, head_half=1.08, relief_step=0.75, **kw)
        angel.UNDERLAY = 0.0
    else:
        abaddon(sc, cam_right=right, cam_up=up, relief=relief_table(), **kw)
    c = (0.6, 2.4, 0) if zoom is None else (0, 2.25, 0)
    return render(sc, ortho(180, 6, c, zoom or ppb, size), size, bg=bg, two_sided_light=False)


def main(out):
    DAY = (150, 170, 190)
    cells = [("Now, at night", boss(False, NIGHT)), ("Proposed, at night", boss(True, NIGHT)),
             ("Now, by day", boss(False, DAY)), ("Proposed, by day: a dark underlay holds the colour", boss(True, DAY)),
             ("Now: the man's face", boss(False, NIGHT, zoom=120)), ("Proposed: the man, a bronze idol", boss(True, NIGHT, zoom=120)),
             ("Proposed: the lion", boss(True, NIGHT, zoom=120, face=1)), ("Proposed: the ox", boss(True, NIGHT, zoom=120, face=2)),
             ("Proposed: the eagle", boss(True, NIGHT, zoom=120, face=3)), ("Proposed, in the Eclipse", boss(True, NIGHT, eclipse=1.0, spin=140, t=90))]
    print(grid_sheet(cells, 2, (480, 434), "Design: Abaddon's head and daylight look", out, 26,
                     sub="Head a third larger, four faces as burnished metal idols with deeper relief. Wheels, eyes, wings and fight tells unchanged"))


if __name__ == "__main__":
    main(sys.argv[1])
