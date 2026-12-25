package darktorch.client.fight;

import darktorch.fight.Obelus;
import darktorch.fight.Obelus.Act;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The Obelus, put together from blocks until it has a body of its own: two black iron legs, and a brass hinge with a clay face and a stud over it. */
final class Dividers {
    private Dividers() {}

    static void read(Obelus e, FightState s) {
        Vec3 l = e.foot(true, s.partialTick), r = e.foot(false, s.partialTick);
        s.more[0] = (float) l.x;
        s.more[1] = (float) l.y;
        s.more[2] = (float) l.z;
        s.more[3] = (float) r.x;
        s.more[4] = (float) r.y;
        s.more[5] = (float) r.z;
    }

    static void draw(Rig r, FightState s) {
        // Its legs go where they go, whichever way the rest of it's turned.
        r.turn(s.bodyRot);
        boolean reels = s.is(Act.REELS), shakes = reels && s.age < 34;
        r.push().move(shakes ? Mth.sin(s.age * 2.4f) * 0.06 : 0, 0.7, 0);
        for (int k = 0; k < 2; k++) leg(r, s.more[k * 3], s.more[k * 3 + 1] - 0.7, s.more[k * 3 + 2]);
        float across = (float) Math.toDegrees(Math.atan2(s.more[0] - s.more[3], s.more[2] - s.more[5]));
        r.turn(across - 90).lean(shakes ? Mth.sin(s.age * 1.7f) * 14 : 0);
        r.tint(0xFFE0B060).round("darktorch:abyss/hall_brass", 1.15, 1.15, 0.62);
        r.push().lean(45).round("darktorch:abyss/hall_brass", 1.12, 1.12, 0.56).pop();
        // A stud above and one below, which is how the sign's drawn.
        r.tint(0xFFFFFFFF).round("polished_blackstone", 0.3, 0.3, 0.8).move(0, 0.95, 0).round("polished_blackstone", 0.42, 0.42, 0.42).move(0, -1.9, 0).round("polished_blackstone", 0.42, 0.42, 0.42).move(0, 0.95, 0);
        // It's looking both ways.
        for (int side = 0; side < 2; side++) {
            r.push().turn(side * 180).tint(0xFFD8A080).box("terracotta", -0.34, -0.36, 0.3, 0.34, 0.38, 0.42).tint(0xFFFFFFFF);
            boolean shut = reels || s.is(Act.FOLDED) || s.dying >= 0;
            for (int e = -1; e <= 1; e += 2) r.box("black_concrete", e * 0.16 - 0.07, 0.06, 0.42, e * 0.16 + 0.07, shut ? 0.09 : 0.2, 0.44);
            r.box("black_concrete", -0.14, -0.2, 0.42, 0.14, reels ? -0.06 : -0.16, 0.44).pop();
        }
        r.pop().plain();
    }

    /** From the hinge to where its point is. */
    private static void leg(Rig r, double x, double y, double z) {
        double flat = Math.hypot(x, z), run = Math.max(0.5, Math.hypot(flat, y));
        r.push().turn((float) Math.toDegrees(Math.atan2(x, z))).nod((float) Math.toDegrees(Math.atan2(flat, y)));
        r.tint(0xFFFFFFFF).box("polished_blackstone", -0.24, 0, -0.17, 0.24, run * 0.55, 0.17).box("netherite_block", -0.17, run * 0.5, -0.12, 0.17, run * 0.86, 0.12);
        r.tint(0xFFE0B060).box("darktorch:abyss/hall_brass", -0.28, run * 0.5, -0.21, 0.28, run * 0.5 + 0.18, 0.21).tint(0xFFB8B8C0).box("iron_block", -0.07, run * 0.84, -0.07, 0.07, run, 0.07).pop();
    }
}
