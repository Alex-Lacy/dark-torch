"""One ring of each floor's own lesser Ophan: the fourth ring, all of it in one colour, by the visuals thread (2 January). The other three stay as they are. Run from the repository root."""
import colorsys
from PIL import Image
A='src/main/resources/assets/darktorch/textures/entity/chokmah/'
OWN=dict(binah='weigh',chesed='storm',gevurah='mirror',tiferet='flash',netzach='raise',hod='swap',yesod='tide',malkuth='snuff')
# floor: iron, fire deep, mid, pale
F={'binah':('a39f92','6e6a5e d9d3c0 fffdf2'),'chesed':('6f9fb8','2f7fc8 9fdcff ffffff'),'gevurah':('3a1014','5c0008 b00818 ff5a5a'),'tiferet':('e0d6c0','d8a020 ffe48a ffffff'),
'netzach':('6a3a4a','a8205c f070a0 ffdbe8'),'hod':('7a5418','8c5408 cf942c ffe6a0'),'yesod':('3c2a66','5414a8 a050f8 eed4ff'),'malkuth':('3a3634','4a1c0c c8501c 8a8480')}
h=lambda s:tuple(int(s[i:i+2],16) for i in(0,2,4)); mix=lambda a,b,t:tuple(round(x+(y-x)*t) for x,y in zip(a,b))
for f,(iron,fire) in F.items():
    lo,mi,hi=map(h,fire.split())
    for g in('','_glow'):
        im=Image.open(A+'lesser_ophan'+g+'.png').convert('RGBA'); p=im.load()
        for y in range(144,192):
            for x in range(256):
                r,gg,b,a=p[x,y]
                if not a: continue
                H,S,V=colorsys.rgb_to_hsv(r/255,gg/255,b/255); eye=y%48>=24 and x<20; L=(r+gg+b)/765
                if eye and not(S>.55 and 5<=x<=12): continue
                if S<.3 and V<.75 and not eye: c=mix((0,0,0),h(iron),min(1,V*2.1))
                else: t=max(0,min(1,(L-.28)/.67)); c=mix(lo,mi,t*2) if t<.5 else mix(mi,hi,t*2-1)
                p[x,y]=(*c,a)
        im.save(A+f'lesser_ophan_{OWN[f]}{g}.png')
