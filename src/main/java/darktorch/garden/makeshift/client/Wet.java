package darktorch.garden.makeshift.client;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftParticles;
import net.minecraft.util.Mth;

/** How wet one makeshift's soot is, on the side that draws it. It runs in rain or water, and once it's out again it shakes itself and is crisp. */
final class Wet {
    private static final String NOTE = "looks.wet";
    /** Ticks it takes to run, waits before it shakes, and shakes for. */
    private static final int RUNS = 30, WAITS = 14, SHAKES = 12;
    /** Not worth shaking for less than this, and how far it turns, in degrees. */
    private static final float DAMP = 0.3f, TURNS = 16;
    private static final int DROPS = 5;

    private int tick = -1, dry, shaking = -1;
    private float run, run0;

    static Wet of(Makeshift m) {
        Wet w = (Wet) m.notes.computeIfAbsent(NOTE, k -> new Wet());
        for (int i = Math.max(w.tick, m.tickCount - 3); i < m.tickCount; i++) w.tick(m);
        w.tick = m.tickCount;
        return w;
    }

    private void tick(Makeshift m) {
        run0 = run;
        if (m.isInWaterOrRain()) {
            run = Math.min(1, run + 1f / RUNS);
            dry = 0;
            shaking = -1;
            return;
        }
        if (run <= 0 && shaking < 0) return;
        if (++dry < WAITS) return;
        if (shaking < 0) {
            shaking = 0;
            if (run > DAMP) for (int i = 0; i < DROPS; i++) {
                double turn = i * Mth.TWO_PI / DROPS;
                m.level().addParticle(MakeshiftParticles.SOOT_PUFF, m.getX() + Math.cos(turn) * 0.3, m.getY() + 1, m.getZ() + Math.sin(turn) * 0.3, Math.cos(turn) * 0.06, 0.02, Math.sin(turn) * 0.06);
            }
        }
        run = Math.max(0, run - 2f / SHAKES);
        if (++shaking > SHAKES) {
            shaking = -1;
            dry = 0;
        }
    }

    /** 0 crisp, 1 run as far as it goes. */
    float run(float partial) {
        return Mth.lerp(partial, run0, run);
    }

    /** Like a dog, from the head down. */
    void shake(Body b, float partial) {
        if (shaking < 0) return;
        float t = Math.min(shaking + partial, SHAKES), much = TURNS * Body.bump(t / SHAKES);
        for (int i = 0; i < 3; i++) b.turned[i] += much * (0.4f + 0.3f * i) * Mth.sin((t - (2 - i)) * 1.9f);
    }
}
