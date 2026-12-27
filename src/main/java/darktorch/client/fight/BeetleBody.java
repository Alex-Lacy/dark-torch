package darktorch.client.fight;

import darktorch.client.GreatBeetleAnimations;
import darktorch.client.GreatBeetleModel;
import darktorch.fight.GreatBeetle;
import darktorch.fight.GreatBeetle.Act;
import net.minecraft.util.Mth;

/** The Great Beetle, made at half its size, and what's in its ball. */
final class BeetleBody {
    private BeetleBody() {}

    private static final String CRUST = "darktorch:abyss/scorched_sagestone", HOT = "magma", GLOW = "white_concrete";

    static final Played.Look<GreatBeetle> LOOK = new Played.Look<GreatBeetle>("chokmah/great_beetle", GreatBeetleModel::createBodyLayer).sized(2, 2.4)
            .stands(GreatBeetleAnimations.IDLE, GreatBeetleAnimations.MOVE, 1).strides(3.3).pivots(GreatBeetleAnimations.PIVOT, 55)
            .on(Act.PUSHES, GreatBeetleAnimations.TURN).on(Act.DANCES, GreatBeetleAnimations.DANCE, GreatBeetle.DANCE, 2.5).on(Act.TURNS, GreatBeetleAnimations.TURN).on(Act.LONGS, GreatBeetleAnimations.LONG_TURN)
            .on(Act.SCRAPES, GreatBeetleAnimations.SCRAPE, GreatBeetle.SCRAPE, 1.05).on(Act.RAKES, GreatBeetleAnimations.RAKE).on(Act.TOSSES, GreatBeetleAnimations.TOSS, GreatBeetle.TOSS, 0.92)
            .on(Act.MENDS, s -> s.last == null || !s.last.walks(), GreatBeetleAnimations.MEND).on(Act.SLABS, GreatBeetleAnimations.TOSS, 6, 0.92).on(Act.SPLITS, s -> s.age > 16, GreatBeetleAnimations.TURN)
            .on(Act.SETS, s -> s.age > GreatBeetle.SET - 12, GreatBeetleAnimations.TURN).on(Act.ROLLS, GreatBeetleAnimations.TURN)
            .on(Act.RUNS, s -> s.age >= GreatBeetle.RUN - GreatBeetle.DANCE + 10 && s.age < GreatBeetle.RUN, GreatBeetleAnimations.DANCE, GreatBeetle.RUN - GreatBeetle.DANCE + 10, 0, GreatBeetle.RUN, 2.5).on(Act.RUNS, s -> s.age >= GreatBeetle.RUN, GreatBeetleAnimations.RAKE)
            .on(Act.REACHES, GreatBeetleAnimations.REACH, GreatBeetle.REACH, 2.6).on(Act.ENDS, s -> s.age > 20, GreatBeetleAnimations.REACH, 24, 0.5, 44, 2.4);

    static void prop(Rig r, FightRenderers.PropState s) {
        s.lightCoords = DragonBody.lit(s.lightCoords, 7);
        switch (s.kind) {
            case "clod" -> r.stand(CRUST, 0.5 + s.state * 0.16, 0.1 + s.state * 0.05, 0.42);
            case "slab" -> r.push().turn(s.age * 11).nod(s.age * 17).round(CRUST, 1.8, 0.5, 1.4).pop();
            case "rift" -> crack(r, GreatBeetle.RIFT * Mth.clamp(s.age / 6, 0.1f, 1), s.state == 0 ? 0.55 : 0.8, s, s.state);
            case "seam" -> crack(r, 17 * Mth.clamp(s.age / 12, 0.05f, 1), 1.1, s, 0);
            case "ember" -> {
                float beat = 1 + 0.03f * Mth.sin(s.age * 0.2f);
                // It turns over the way it goes, as far as it goes.
                r.push().move(0, 1.5, 0).size(beat, beat, beat);
                double round = 180 / (Math.PI * 1.5);
                r.push().nod((float) (s.z * round % 360)).lean((float) (-s.x * round % 360)).turn(s.age * 1.5f);
                r.bright(true).tint(0xFFFFFFFF).round(HOT, 2.1, 2.1, 2.1).turn(45).round(HOT, 2, 2, 2).nod(45).round(HOT, 1.95, 1.95, 1.95).plain();
                for (int k = 0; k < 5; k++) r.push().turn(k * 72).nod(k * 50).move(0, 1.05, 0).round(CRUST, 0.9, 0.24, 0.7).pop();
                r.pop();
                // What shines round it lies on the ground. A pale box about it only looked like a box.
                r.pop().bright(true);
                for (int k = 0; k < 3; k++) r.tint((0x30 + 0x14 * k) << 24 | 0xFF8A30).push().turn(k * 30 + 15).box(GLOW, -2.3 + k * 0.5, 0.02 + k * 0.006, -2.3 + k * 0.5, 2.3 - k * 0.5, 0.022 + k * 0.006, 2.3 - k * 0.5).pop();
                r.plain();
            }
            default -> {}
        }
    }

    /** Zigzag, black at the lips and burning in the middle. */
    private static void crack(Rig r, double run, double wide, FightRenderers.PropState s, int state) {
        int n = (int) Math.ceil(run);
        float beat = 0.75f + 0.25f * Mth.sin(s.age * (state == 1 ? 0.6f : 0.12f));
        for (int k = -n; k < n; k++) {
            double taper = 1 - Math.abs(k + 0.5) / (n + 0.6), w = wide * (0.35 + 0.65 * taper), off = Mth.sin(k * 2.3f + s.yaw) * 0.32, next = Mth.sin((k + 1) * 2.3f + s.yaw) * 0.32;
            float yaw = (float) Math.toDegrees(Math.atan2(next - off, 1));
            r.push().move(off, 0, k).turn(yaw);
            r.box("black_concrete", -w - 0.16, 0, 0, w + 0.16, 0.012, 1.06);
            int g = (int) (110 + 90 * beat);
            r.bright(true).tint(0xFF000000 | 255 << 16 | g << 8 | 60).box(HOT, -w, 0.012, 0, w, 0.03, 1.06);
            if (state > 0) r.tint((state == 1 ? 0x50 : 0x90) << 24 | 0xFFB050).box(GLOW, -w * 0.7, 0.03, 0, w * 0.7, state == 1 ? 0.5 * beat : 2.6 + Mth.sin(s.age * 0.9f + k) * 0.8, 1);
            r.plain();
            // The crust stands up a little at the sides.
            r.push().move(w + 0.2, 0, 0.5).lean(-14).stand(CRUST, 0.3, 0.16, 0.8).pop().push().move(-w - 0.2, 0, 0.4).lean(14).stand(CRUST, 0.3, 0.14, 0.7).pop();
            r.pop();
        }
    }
}
