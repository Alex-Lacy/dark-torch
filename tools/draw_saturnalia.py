"""Saturnalia: a mouth in a knot of swaddling bands. Every frame is 32 x 32 with the pack slot's 16 x 16 in its middle, so the tongue can hang out of the slot.
Two rows of frames: what lies behind the thing in its mouth, and what lies before it."""
import math
from PIL import Image
P={'O':(62,52,52),'d':(142,128,116),'m':(180,168,150),'l':(216,207,186),'w':(243,237,218),'r':(112,16,24),'R':(168,36,42),'k':(20,7,10),'K':(48,12,18),'t':(250,246,232),'T':(206,192,166),'g':(196,74,92),'G':(228,112,122),'D':(138,40,58)}
W=32
class F:
    def __init__(s): s.b,s.f=Image.new('RGBA',(W,W)),Image.new('RGBA',(W,W))
    def p(s,x,y,c,back=False):
        x+=8;y+=8
        if 0<=x<W and 0<=y<W: (s.b if back else s.f).putpixel((x,y),P[c]+(255,) if c else (0,0,0,0))
    def piece(s,rows,x,y):
        for j,r in enumerate(rows):
            for i,c in enumerate(r):
                if c!='.': s.p(x+i,y+j,c)
from pathlib import Path
OUT=Path(__file__).resolve().parents[1]/'src'/'main'/'resources'/'assets'/'darktorch'/'textures'
P.update(dict(zip('ABCDE',(P[k] for k in 'Owlmd'))))
P.update(O=(57,46,49),s=(100,79,75),d=(149,121,105),m=(193,168,139),
         l=(227,207,174),w=(251,241,214),h=(255,251,232),
         r=(101,22,36),R=(166,44,55),a=(213,73,73),b=(250,139,122),
         t=(255,254,240),T=(213,202,187),D=(133,37,59),g=(211,67,89),
         q=(180,168,150),G=(244,108,116),H=(255,186,162))
# The original tied ends, above overlapping, turned-back edges.
UP="""......AA.AAA....
.....ABCACBqA...
.....AqCAAqEA...
..OOOOOmdOOOOO..
.OwwwllsmlwwlmO.
.OhwlmdwhwwlmdO.
OwwmdswhwlmdsmlO
OlmdswwlmdslwlmO""".splitlines()
P.update(o=(22,48,36),n=(44,104,58),N=(92,158,82),Z=(190,34,44),z=(255,142,122))
# A sprig of holly, tucked into the knot (AL: "a little something, maybe a little leaf").
HOLLY='''................
.........oo.oo..
.......zZonNnNo.
......zZZnNnno..
.......ZonNo....
.........oo.....'''.splitlines()
LO="""OmlwwlmdswllmddO
OwhwlmdswwwlmdsO
.OwmdswhwwlmdsO.
.OOdswwllmddsOO.
...OOOOOOOOOO...""".splitlines()

def tongue(f,y,length,bend):
    # The two crossings trail the tip in opposite directions.
    phase=[(0,0,0)] if length==5 else [
        (0,-1,0),(4,0,0),(5,1,2),(3,1,1),
        (0,1,0),(-4,0,0),(-5,-1,2),(-3,-1,1)]
    tip,lag,lift=phase[bend]
    n=length-lift
    for i in range(n):
        t=i/(n-1)
        x=5+round(tip*t**1.5+lag*4*t*(1-t))
        row=('DggggD' if i==0 else 'DGGggD' if i==1 else
             'DHGggD' if i==2 else 'DGGggD' if i<5 else 'DGgggD')
        if i==n-2: row='DggggD' if not tip else '.DggD.'
        if i==n-1: row='.DDDD.' if not tip else '..DD..'
        f.piece([row],x,y+i)

def cheek(f,side,cy,wide):
    # The cloth wraps around the bite. Shade the underside of the fold.
    rows=['..Owwl','.Owwlm','Owwlmd','Owlmds','Olmdsw','Omdswl','.Oswlm','..Omlm']
    for j,row in enumerate(rows):
        for i,c in enumerate(row):
            x=i-wide
            if c!='.' and x<3 and (j not in (0,7) or x<2):
                f.p(x if side==0 else 15-x,cy+j-3,c)

def mouth(gap,tl=0,bend=0,left=0,right=0,slide=0,drop=0,clench=False,up=None):
    f=F()
    u=8+drop-((gap+1)//2 if up is None else up)
    v=u+gap+1
    f.piece(UP,0,u-8)
    f.piece(HOLLY,0,u-8)
    f.piece(LO,slide,v+1)
    if gap:
        f.piece(['OmrrRabbaRRRrrmO'],0,u)
        f.piece(['OdrRRaaabaaaRrdO'],slide,v)
        for y in range(u+1,v):
            bulge=int(gap>=4 and u+1<y<v-1)
            for x in range(2,14):
                f.p(x,y,'K' if x in (2,13) or y==u+1 else 'k',True)
            f.piece(['Omr' if bulge else 'Or'],-bulge,y)
            f.piece(['rdO' if bulge else 'rO'],14,y)
        for x in range(2,14):
            if clench:
                f.p(x,u+1,'T' if x%3==1 else 't')
                f.p(x,v-1,'m' if x%3==1 else 'T')
            elif x%3!=1:
                f.p(x,u+1,'t')
                if gap>=4:
                    f.p(x,u+2,'T' if x%3==0 else 't')
                    f.p(x+slide,v-1,'T' if x%3==0 else 't')
        if gap>=4:
            f.piece(['rR'],1,u)
            f.piece(['Rr'],13,u)
            f.piece(['rRR'],1+slide,v)
            f.piece(['RRr'],12+slide,v)
    else:
        f.piece(['OmrRRaaarRRRrrdO','OdrrrrrrrrrrrrsO'],0,u)
        f.piece(['RRaaRR'],5+2*slide,v+1)
        if left==right==1:
            f.piece(['RaabRRR'],4,u)
            f.piece(['dmlwwlmd'],3,v+2)
    for side,n in enumerate((left,right)):
        if n>=2: cheek(f,side,9,2 if n==3 else 1)
    if tl: tongue(f,v-2,tl,bend)
    return f

def swallow(stage):
    f=F()
    if stage==1:
        rows=UP[:4]+"""..OwwlmddlwlmO..
..OwlmdwhwlmdO..
.OwlmswhwmdslmO.
.OlmswwlmdslmdO.
.OmdrRRaaRRrdmO.
.OlddrrrrrrdmlO.
.OwwlmwhhwmlmdO.
OwwlmwhhwldssmlO
OlmdmwwllmdsllmO
.OdwwllmddslmdO.
..OmlmddsmmddO..
...OOOOOOOOOO...""".splitlines()
        f.piece(rows,0,-2)
        f.piece(HOLLY,0,-2)
    else:
        rows=UP[:3]+['..OOOOOmdOOOOO..',UP[4],UP[6],
            'OlmrrRaaaRRrrmlO','OmdmrrrrrrrrdmlO',
            'OwlmdmllllmdslmO','OmdslwhhwllmdsmO',
            'OdsmwhwwwlmdsmlO','.OmdwwwwllmdsmO.',
            '..OOmlmmmddsOO..','....OOOOOOOO....']
        f.piece(rows,0,3)
        f.piece(HOLLY,0,3)
    return f

def only(ps):
    f=F()
    for x,y,c in ps: f.p(x,y,c)
    return f
B={}
def add(n,f): B[n]=(len(B),f)
add('shut',mouth(0)); add('breath',mouth(0,drop=0,left=1,right=1)); add('ajar',mouth(2)); add('half',mouth(4)); add('open',mouth(6)); add('lick',mouth(6,5,0))
for i in range(8): add(f'wag{i}',mouth(6 if i%4 else 7,10,i))
add('bite',mouth(2,clench=True,up=1)); add('left',mouth(0,left=3,slide=-1)); add('grind',mouth(2,clench=True,left=1,right=1)); add('right',mouth(0,right=3,slide=1))
add('full',mouth(0,left=3,right=3)); add('gulp1',swallow(1)); add('gulp2',swallow(2))
add('openL',mouth(5,left=2,slide=-1)); add('openR',mouth(5,right=2,slide=1))
def pleased(much):
    """Shut and well fed: a thin line that curls up at one corner (AL: "slightly more smug as it finishes")."""
    f=mouth(0)
    f.piece(['OwlmdswwlmdswlmO','OlmdswwlmdswllmO'],0,8)
    f.piece(LO,0,10)
    low=[(x,9,'r') for x in range(3,11)]+[(x,10,'a' if x in (6,7) else 'R') for x in range(5,9)]
    if much==1: line=low+[(2,8,'r'),(11,8,'r'),(12,8,'r')]
    else: line=low+[(2,8,'r'),(11,8,'r'),(12,7,'r'),(13,6,'r'),(13,5,'s'),(14,6,'s'),(12,8,'w'),(13,7,'w'),(13,8,'l')]
    for x,y,c in line: f.p(x,y,c)
    return f
def sink(d,dark):
    """d pixels down into the slot, through a dark place in its floor."""
    f=F(); g=pleased(2)
    for y in range(-8,16-d):
        for x in range(16):
            c=g.f.getpixel((x+8,y+8)); 
            if c[3] and y+d<=14 and 0<=y+d: f.f.putpixel((x+8,y+d+8),c)
    for x in range(8-dark,8+dark): f.p(x,15,'k'); 
    for x in range(9-dark,7+dark): f.p(x,14,'k',True)
    return f
for d,k in ((1,7),(3,8),(5,8),(7,8),(9,8),(11,7),(13,6)): add(f'sink{d}',sink(d,k))
for k in (5,3,1): add(f'hole{k}',only([(x,15,'k') for x in range(8-k,8+k)]+[(x,14,'k') for x in range(9-k,7+k)]))
add('gone',F())
add('smile',pleased(1)); add('smirk',pleased(2))
def sheet():
    s=Image.new('RGBA',(W*len(B),W*2))
    for i,f in B.values(): s.paste(f.b,(i*W,0)); s.paste(f.f,(i*W,W))
    return s

if __name__=='__main__':
    s=sheet()
    s.save(OUT/'gui'/'saturnalia_mouth.png')
    B['shut'][1].f.crop((8,8,24,24)).save(OUT/'item'/'relic'/'saturnalia.png')
