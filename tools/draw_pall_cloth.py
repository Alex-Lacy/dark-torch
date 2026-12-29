"""Draw the Coverer's Pall as it lies over things: old grey weave, a sewn hem and a frayed edge. The folds come from the cloth's shape, so the picture stays quiet."""
from pathlib import Path
from random import Random

from PIL import Image

N = 64
GREYS = ["66676b", "6f7074", "77787c", "808185"]
rng = Random(7)
cloth = Image.new("RGBA", (N, N))
column = [rng.choice((0, 1, 1, 2, 2, 3)) for _ in range(N)]
for x in range(N):
    y = 0
    while y < N:
        # Threads run the length of it, thick and thin by turns.
        run, step = rng.randint(5, 14), rng.choice((-1, 0, 0, 0, 1))
        for k in range(y, min(N, y + run)):
            cloth.putpixel((x, k), tuple(bytes.fromhex(GREYS[max(0, min(3, column[x] + step))])) + (255,))
        y += run
for x in range(N):
    for y in range(N):
        edge = min(x, y, N - 1 - x, N - 1 - y)
        if edge == 2 and (x + y) % 3:
            cloth.putpixel((x, y), (76, 77, 82, 255))
        if edge == 0 and rng.random() < 0.55:
            cloth.putpixel((x, y), (0, 0, 0, 0))
cloth.save(Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/pall.png")
