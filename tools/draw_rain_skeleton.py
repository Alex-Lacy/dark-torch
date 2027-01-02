"""Four ticks of rain on the skeleton nobody sees, by Astra (job 225). Run from the repository root. All coordinates are on the vanilla skeleton UV sheet."""
from pathlib import Path
from PIL import Image

out = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
water = [(70,99,121,255),(109,144,165,255),(169,199,214,255),(235,247,250,255)]
# Moving gaps leave two or three short, disconnected lips on each side.
lips = ["12..0.21", ".21.12.0", "1.012..2", "21..21.1"]
for tick in range(4):
    frame = Image.new("RGBA",(64,32))
    def dot(x,y,i):
        frame.putpixel((x,y),water[i])

    def rim(u,v,phase,width=8):
        for x,c in enumerate(lips[(tick+phase)%4][:width]):
            if c!='.':
                dot(u+x,v,int(c))

    def run(x,y,phase,length=4):
        # A bead falls one row per tick. Its tail drains away as the
        # next bead forms at the lip, including across tick 3 -> 0.
        for j in range(length):
            age = (tick+phase-j)%4
            if age<2:
                dot(x,y+j,0 if age else (2 if j==2 else 1))

    for side in range(4):
        rim(8*side,8,side)
    for x,phase,n in [(2,0,5),(7,2,2),(8,3,6),(14,1,2),(15,0,4),
                      (18,1,3),(22,3,6),(25,1,5),(30,2,4)]:
        run(x,9,phase,n)
    # Two small impacts moving out from the crown to the lip.
    for x,y,p in [(10,2,0),(13,5,2)]:
        a = (tick+p)%4
        for dx,dy,i in [[(0,0,3),(1,0,1)], [(-1,0,2),(0,1,1),(1,-1,2)],
                        [(-2,0,1),(0,2,2),(2,0,1),(-1,-1,0)],
                        [(1,2,0),(2,-1,0)]][a]:
            dot(x+dx,y+dy,i)
    rim(8,0,2)
    rim(8,7,0)
    for j in (1,3,5):
        dot(8, j+tick%2, 1)
        dot(15,j+1-tick%2, (tick+j)%3)
    for u,p,w in [(16,3,4),(20,1,8),(28,0,4),(32,2,8),(40,2,8)]:
        rim(u,18 if u==40 else 20,p,w)
    for x,p,n in [(16,2,4),(20,0,6),(26,2,3),(31,0,3),(34,3,5),
                  (39,1,3),(40,1,5),(43,3,3),(46,2,4)]:
        run(x,19 if x>=40 else 21,p,n)
    # A few detached beads continue below the shoulder runs.
    dot(20,27+(tick+2)%4,0)
    dot(39,26+tick,0)
    dot(40,25+(tick+1)%4,0)
    for x in (20,27):
        dot(x,16+tick,1)
        dot(x,16+(tick+1)%4,2)
    dot(42+tick%2,16+tick//2,2)
    dot(42+tick//2,17-tick%2,1)
    if tick%2==0:
        dot(42,18,3)
    frame.save(out/f"rain_skeleton_{tick}.png")
