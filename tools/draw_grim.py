"""Draw the Grim's skin. Boxes are UV islands in the order of GrimModel; the last number is the dog's side."""
from pathlib import Path
from PIL import Image

boxes = [
    ('rib', 0, 0, 10, 13, 11, 0),
    ('loin', 42, 0, 8, 10, 11, 0),
    ('ridge', 80, 0, 7, 3, 11, 0),
    ('ruff', 116, 0, 9, 11, 7, 0),
    ('throat', 148, 0, 6, 7, 7, 0),
    ('cord', 174, 0, 7, 8, 1, 0),
    ('knot', 190, 0, 2, 2, 2, 0),
    ('cord', 198, 0, 1, 4, 1, 0),
    ('face', 202, 0, 8, 7, 8, 0),
    ('dome', 0, 24, 6, 2, 6, 0),
    ('snout', 24, 24, 4, 3, 7, 0),
    ('nose', 46, 24, 3, 2, 2, 0),
    ('chin', 56, 24, 3, 1, 8, 0),
    ('brow', 78, 24, 3, 1, 2, -1),
    ('lip', 88, 24, 1, 2, 6, -1),
    ('cheek', 102, 24, 2, 3, 3, -1),
    ('ear', 112, 24, 2, 6, 5, -1),
    ('silk', 126, 24, 2, 3, 4, -1),
    ('root', 138, 24, 1, 7, 2, -1),
    ('root', 144, 24, 1, 5, 1, -1),
    ('root', 148, 24, 1, 7, 2, -1),
    ('root', 154, 24, 1, 8, 1, -1),
    ('root', 158, 24, 1, 7, 2, -1),
    ('root', 164, 24, 1, 5, 1, -1),
    ('leg', 168, 24, 3, 12, 4, -1),
    ('feather', 182, 24, 3, 8, 3, -1),
    ('shin', 194, 24, 3, 8, 3, -1),
    ('paw', 206, 24, 4, 2, 5, -1),
    ('toe', 224, 24, 3, 1, 2, -1),
    ('leg', 234, 24, 4, 12, 6, -1),
    ('feather', 0, 42, 3, 8, 3, -1),
    ('shin', 12, 42, 3, 8, 3, -1),
    ('paw', 24, 42, 4, 2, 5, -1),
    ('toe', 42, 42, 3, 1, 2, -1),
    ('brow', 52, 42, 3, 1, 2, 1),
    ('lip', 62, 42, 1, 2, 6, 1),
    ('cheek', 76, 42, 2, 3, 3, 1),
    ('ear', 86, 42, 2, 6, 5, 1),
    ('silk', 100, 42, 2, 3, 4, 1),
    ('root', 112, 42, 1, 7, 2, 1),
    ('root', 118, 42, 1, 5, 1, 1),
    ('root', 122, 42, 1, 7, 2, 1),
    ('root', 128, 42, 1, 8, 1, 1),
    ('root', 132, 42, 1, 7, 2, 1),
    ('root', 138, 42, 1, 5, 1, 1),
    ('leg', 142, 42, 3, 12, 4, 1),
    ('feather', 156, 42, 3, 8, 3, 1),
    ('shin', 168, 42, 3, 8, 3, 1),
    ('paw', 180, 42, 4, 2, 5, 1),
    ('toe', 198, 42, 3, 1, 2, 1),
    ('leg', 208, 42, 4, 12, 6, 1),
    ('feather', 228, 42, 3, 8, 3, 1),
    ('shin', 240, 42, 3, 8, 3, 1),
    ('paw', 0, 60, 4, 2, 5, 1),
    ('toe', 18, 60, 3, 1, 2, 1),
    ('earth', 28, 60, 9, 5, 14, 0),
    ('moss', 74, 60, 8, 2, 12, -1),
    ('moss', 114, 60, 4, 4, 8, 1),
    ('slate', 138, 60, 5, 5, 2, -1),
    ('slate', 152, 60, 3, 2, 2, -1),
    ('moss', 162, 60, 3, 4, 7, -1),
    ('earth', 182, 60, 7, 3, 6, 0),
    ('moss', 208, 60, 4, 2, 5, -1),
    ('brush', 226, 60, 3, 11, 4, 0),
    ('tip', 240, 60, 3, 5, 3, 0),
    ('wax', 0, 90, 2, 3, 2, 0),
    ('flame', 10, 90, 1, 2, 1, 0),
]
skin = Image.new('RGBA', (256, 256))
glow = Image.new('RGBA', skin.size)
coat, silver, eye = '292e2d', '918970', 'd2ed9c'
colors = dict(nose='17171c', cord='987053', knot='be9060', ear='24252c',
              silk='28272c', tip='393941', brow=silver, chin=silver,
              lip=silver, snout=silver, toe=silver, bib=silver,
              moss='707c46', earth='513f32', root='866042', slate='78796b',
              wax='f0deaa', flame='ffb445')

def rgb(hexcode, delta):
    return tuple(max(5,min(255,int(hexcode[i:i+2],16)+delta)) for i in (0,2,4))

for k,u,v,w,h,l,side in boxes:
    for face,X,Y,W,H in [('top',l,0,w,l),('base',l+w,0,w,l),('right',0,l,l,h),
                         ('front',l,l,w,h),('left',l+w,l,l,h),('back',l+w+l,l,w,h)]:
        for x in range(W):
            for y in range(H):
                c = colors.get(k,coat)
                hot = False
                # Long, slightly swept guard hairs, darker at the ends.
                strand = (x-y//4+u//2)%7
                d = [2,3,0,-4,-3,0,1][strand] + 7-19*y//H
                if face=='top': d = 9+(x+y//3)%4
                if face=='base': d = -19
                if k in ('lock','silk','feather','tip','ear','brush'):
                    d += (9 if strand in (1,2,5) else -2) + (9 if y==H-1 else 0)
                if k in ('shin','leg','loin'): d -= 5
                if k=='shin' and y>=H-[1,3,2][x%3]: d+=18
                if k=='paw': d+=15 if y==0 else 3
                if k=='toe': d-=42 if x==1 and face=='front' else 10
                if k in ('cord','knot'): d=18 if (x+y)%3==1 else -15
                if k=='face' and face=='front':
                    a=min(x,7-x)
                    if y==2 and a in (0,1,2): c,d='141314',0
                    if y==2 and a==1: c,hot=eye,True
                    if y==3 and a==1: c,d=silver,-44
                    if y>=4 and a>0: c,d=silver,-28
                if k=='face' and face in ('left','right'):
                    a=x if face=='left' else W-1-x
                    if a==0 and y==2: c,d=eye,-30
                    if y>=4 and a<3: c,d=silver,-40
                if k=='snout':
                    d-=23
                    if face=='top' and x in (1,2): d-=30
                    if face=='front' and x in (1,2): d-=50
                if k=='nose' and face=='front':
                    d=28 if y==0 and x!=2 else -13
                if k=='lip':
                    d-=13
                    if y==H-1: d-=45
                    elif y==0 and x%3==0: d-=27
                if k=='cheek' and y>=x%2+1: c,d=silver,-42
                if k=='moss':
                    d+= [12,-8,4,18,-12][(x*3+y//2)%5]
                    if y==H-1 and x%3: c='50452e'
                if k=='earth' and y<(x*7%5): c='626c3e'
                if k=='root': d+=14 if x==0 else -18
                if k=='slate':
                    if x==0 or y==0: d+=28
                    if face in ('front','back') and (x==2 or y==2 and x in (1,3)): d-=50
                if k=='wax':
                    d=(16,0,-14)[y] if face not in ('top','base') else 20
                    hot = y==0 and face!='base'
                    if y==2 and x==1 or y==1 and x==0 and face=='front': d+=14
                if k=='flame':
                    hot,d=True,0
                    if y==0 and face!='base': c='ffeeb0'
                pt=(u+X+x,v+Y+y)
                skin.putpixel(pt,rgb(c,d))
                if hot: glow.putpixel(pt,rgb(c,0))

out = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/binah'
skin.save(out / 'grim.png')
glow.save(out / 'grim_glow.png')
