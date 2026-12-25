package darktorch.client.fight;

import darktorch.fight.Hinderer;
import darktorch.fight.Hinderer.Act;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The Hinderer, put together from blocks until it has a body of its own: a piece of a wheel's rim, the stumps of its spokes, and an eye in the middle. */
final class Arc {
    private Arc() {}

    private static final String IRON = "darktorch:abyss/wheelwork";
    private static final int PIECES = 7;
    private static final double RIM = 2.7;

    static void read(Hinderer e, FightState s) {
        Entity who = e.watching();
        float taken = e.taken();
        Vec3 eye = e.position().add(0, 1.6, 0), to = who == null ? eye.add(Vec3.directionFromRotation(0, e.getYRot())) : who.getEyePosition(s.partialTick);
        // It slides from your face to what you're looking at, so you can see it being taken in.
        if (taken > 0) to = to.lerp(e.drawn(), Mth.clamp(taken * 1.2f - 0.2f, 0, 1));
        Vec3 look = to.subtract(eye).normalize().yRot((float) Math.toRadians(s.bodyRot));
        s.more[0] = (float) look.x;
        s.more[1] = (float) look.y;
        s.more[2] = (float) look.z;
        s.more[3] = e.lid() / (float) Hinderer.LIDS;
        s.more[4] = s.ageInTicks;
    }

    static void draw(Rig r, FightState s) {
        float up = s.is(Act.SETTLES) ? s.t(0, Hinderer.SETTLE - 2) : s.is(Act.ROCKS) ? 0 : 1;
        if (s.is(Act.ROLLS) || s.is(Act.LEAVES)) {
            // On its rim, end over end.
            r.push().move(0, 1.5, 0).turn(90).lean(s.age * 17).move(0, -1.3, 0);
            wheel(r, s);
            r.pop();
            return;
        }
        float rock = s.is(Act.ROCKS) ? Mth.sin(s.more[4] * 0.06f) * 9 : 0, lean = s.is(Act.LEANS) ? s.t(0, 5, 8, Hinderer.LEAN) * 16 : 0;
        r.push().nod(lean).lean(rock);
        // On its back, and then over on to its two ends.
        r.move(0, 1.35, 0).lean(180 * (1 - up)).move(0, -1.35, 0);
        wheel(r, s);
        r.pop();
    }

    private static void wheel(Rig r, FightState s) {
        r.plain().tint(0xFFC09078);
        for (int k = 0; k < PIECES; k++) {
            float a = -57 + 114f * k / (PIECES - 1);
            r.push().move(0, 2.2 - RIM + 0.35, 0).lean(-a).move(0, RIM, 0).box(IRON, -0.5, -0.45, -0.5, 0.5, 0.45, 0.5);
            // Its spokes are broken off, and none at the same length.
            if (k % 2 == 1) r.box(IRON, -0.16, -1.1 - 0.25 * (k % 3), -0.16, 0.16, -0.4, 0.16);
            r.pop();
        }
        float lid = s.is(Act.SHUTS) ? Math.max(s.more[3] * 0.66f, s.t(0, 20)) : s.more[3];
        for (int side = 1; side >= -1; side -= 2) {
            r.push().move(0, 1.95, side * 0.5).tint(0xFFFFFFFF);
            r.box("bone_block_side", -0.5, -0.5, -0.08, 0.5, 0.5, 0.08);
            double x = Mth.clamp(s.more[0], -0.7f, 0.7f) * 0.42, y = Mth.clamp(s.more[1], -0.7f, 0.7f) * 0.42;
            r.bright(true).box("shroomlight", x - 0.2, y - 0.2, -0.12, x + 0.2, y + 0.2, 0.12).bright(false).box("black_concrete", x - 0.09, y - 0.13, -0.15, x + 0.09, y + 0.13, 0.15);
            if (lid > 0) r.tint(0xFFA07860).box(IRON, -0.54, 0.54 - 1.08 * lid, -0.2, 0.54, 0.54, 0.2);
            r.pop();
        }
        r.plain();
    }
}
