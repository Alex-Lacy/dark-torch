package darktorch.client.fight;

import darktorch.fight.Watcher;
import darktorch.fight.Watcher.Act;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The Watcher, as still as a statue wherever it's seen: ash hung on something too thin for it, no face, and a ring behind its head with a piece gone. */
final class WatcherBody {
    private WatcherBody() {}

    private static final String ASH = "darktorch:abyss/packed_ash", PALE = "darktorch:abyss/pale_ash", HALO = "darktorch:abyss/halo_stone", GOLD = "gold_block", LIGHT = "darktorch:fight/light", DARK = "darktorch:abyss/deep_pupil";

    static void read(Watcher e, FightState s) {
        s.more[2] = e.isInvisible() ? 0 : 1;
        s.more[1] = (float) (e.getX() * 0.7 + e.getZ() * 0.9);
    }

    static void body(Rig r, FightState s) {
        if (!(s.act instanceof Act act) || act != Act.CAUGHT && act != Act.TAKES && act != Act.CHANGES && act != Act.SITS && (act != Act.SHOWS || s.more[2] == 0) && s.dying < 0) return;
        // The shard's light is on it, and there's no other here.
        r.bright(true).tint(act == Act.SITS ? 0xFF9C968A : 0xFF6A645C);
        // One moment out of a walk, another each time. It doesn't move again until it isn't seen.
        float stride = Mth.sin(s.more[1] * 2.1f) > 0 ? 1 : -1, tilt = Mth.sin(s.more[1] * 5.3f);
        if (s.dying >= 0) {
            r.push().size(1, 1 - 0.75f * s.dying * s.dying, 1);
            walks(r, stride, tilt, 1);
            r.pop();
            return;
        }
        if (act == Act.SITS) sits(r);
        else if (act == Act.TAKES) holds(r);
        else if (act == Act.CHANGES) {
            float down = s.form == 1 ? s.t(6, 26) : 0;
            if (down < 0.5f) walks(r, stride, tilt, 0);
            else crawls(r, stride);
        } else if (s.form == 1) crawls(r, stride);
        else walks(r, stride, tilt, 0);
    }

    static void walks(Rig r, float stride, float tilt, float whole) {
        for (int side = -1; side <= 1; side += 2) {
            float by = side * stride;
            r.push().move(side * 0.16, 1.7, 0).nod(by * -24).hang(ASH, 0.16, 0.95, 0.16).move(0, -0.92, 0).nod(by > 0 ? 10 : 34).hang(PALE, 0.13, 0.86, 0.13).move(0, -0.84, 0.12).stand(ASH, 0.18, 0.06, 0.46).pop();
        }
        // What hangs on it, in strips that end at different heights.
        for (int k = 0; k < 9; k++) {
            float a = k * 40 + 11, l = 1.15f + 0.42f * Mth.sin(k * 2.7f);
            r.push().turn(a).move(0, 1.95, 0.2).nod(-4 - 5 * Mth.sin(k * 1.9f + stride)).hang(k % 3 == 0 ? PALE : ASH, 0.2, l, 0.05).pop();
        }
        r.push().move(0, 1.62, 0).nod(7 + 3 * tilt);
        chest(r);
        for (int side = -1; side <= 1; side += 2) arm(r, side, side * stride * 20 + 6, 10 + 5 * side * tilt, 1.35f);
        head(r, 9 * tilt, whole);
        r.pop();
    }

    /** Both feet together, bent over, and its hands out to somebody's head. */
    private static void holds(Rig r) {
        for (int side = -1; side <= 1; side += 2) r.push().move(side * 0.16, 1.7, 0).nod(-4).hang(ASH, 0.16, 0.95, 0.16).move(0, -0.92, 0).nod(8).hang(PALE, 0.13, 0.86, 0.13).move(0, -0.84, 0.12).stand(ASH, 0.18, 0.06, 0.46).pop();
        for (int k = 0; k < 9; k++) r.push().turn(k * 40 + 11).move(0, 1.95, 0.2).nod(-4).hang(k % 3 == 0 ? PALE : ASH, 0.2, 1.15f + 0.42f * Mth.sin(k * 2.7f), 0.05).pop();
        r.push().move(0, 1.62, 0).nod(20);
        chest(r);
        for (int side = -1; side <= 1; side += 2) r.push().move(side * 0.4, 0.05, 0).lean(side * 4).nod(-70).hang(ASH, 0.12, 0.8, 0.12).move(0, -0.78, 0).lean(side * -14).nod(-6).hang(PALE, 0.09, 0.85, 0.09).move(0, -0.84, 0).nod(20).stand(PALE, 0.02, 0.02, 0.02).pop();
        head(r, 0, 0);
        r.pop();
    }

    private static void chest(Rig r) {
        r.stand(ASH, 0.34, 0.5, 0.22).move(0, 0.48, 0).stand(PALE, 0.44, 0.55, 0.26).move(0, 0.5, 0);
        // Ribs, where the ash has slipped.
        for (int k = 0; k < 4; k++) r.box(ASH, -0.2, -0.12 - k * 0.1, 0.12, 0.2, -0.08 - k * 0.1, 0.17);
        r.box(PALE, -0.4, -0.02, -0.12, 0.4, 0.09, 0.12);
    }

    /** From the shoulder, longer than it should be, and all its fingers with it. */
    private static void arm(Rig r, int side, float swing, float out, float longer) {
        r.push().move(side * 0.4, 0.05, 0).lean(side * out).nod(-swing).hang(ASH, 0.12, 0.8 * longer, 0.12).move(0, -0.78 * longer, 0).nod(-14).hang(PALE, 0.09, 0.85 * longer, 0.09).move(0, -0.84 * longer, 0);
        hand(r);
        r.pop();
    }

    private static void hand(Rig r) {
        r.hang(PALE, 0.16, 0.16, 0.07).move(0, -0.14, 0);
        for (int k = 0; k < 4; k++) r.push().move(-0.066 + k * 0.044, 0, 0).nod(-6 - k * 3).hang(ASH, 0.03, 0.34 - Math.abs(k - 1.4) * 0.05, 0.035).pop();
    }

    private static void head(Rig r, float turned, float whole) {
        r.push().move(0, 0.08, 0.02).stand(ASH, 0.12, 0.2, 0.12).move(0, 0.17, 0.03).turn(turned).nod(12);
        r.stand(PALE, 0.27, 0.42, 0.3).box(PALE, -0.11, 0.42, -0.12, 0.11, 0.47, 0.13);
        r.move(0, 0.26, -0.3).lean(17).nod(-10);
        ring(r, whole);
        r.pop();
    }

    /** Two thirds of a ring, with a line of light along it. */
    static void ring(Rig r, float whole) {
        int all = 20;
        for (int k = 0; k < all; k++) {
            if (k / (float) all > 0.68f + 0.32f * whole) continue;
            r.push().lean(k * 360f / all).move(0, 0.44, 0).box(HALO, -0.075, -0.05, -0.035, 0.075, 0.05, 0.035).bright(true).tint(0xFFFFD98A).box(LIGHT, -0.075, -0.012, -0.045, 0.075, 0.012, 0.045).plain().pop();
        }
    }

    static void crawls(Rig r, float stride) {
        r.push().move(0, 0.86, -0.3).nod(72);
        chest(r);
        r.pop();
        for (int side = -1; side <= 1; side += 2) {
            float by = side * stride;
            // Its elbows stand up higher than its back.
            r.push().move(side * 0.38, 1.02, 0.55).lean(side * 34).nod(-28 * by - 20).stand(ASH, 0.12, 0.62, 0.12).move(0, 0.6, 0).lean(side * -44).nod(-by * 18).hang(PALE, 0.1, 1.55, 0.1).move(0, -1.5, 0).nod(-80);
            hand(r);
            r.pop();
            r.push().move(side * 0.2, 0.88, -0.4).lean(side * 40).nod(30 + 14 * by).stand(ASH, 0.15, 0.5, 0.15).move(0, 0.48, 0).lean(side * -52).nod(16).hang(PALE, 0.12, 1.25, 0.12).pop();
        }
        for (int k = 0; k < 8; k++) r.push().move((k % 2 * 2 - 1) * (0.14 + 0.03 * k % 3), 1.0, 0.45 - k * 0.17).lean((k % 2 * 2 - 1) * -9).hang(k % 3 == 0 ? PALE : ASH, 0.05, 0.62 + 0.18 * Mth.sin(k * 2.3f), 0.2).pop();
        // The head last: what lights its ring puts out the rest.
        r.push().move(0, 0.86, -0.3).nod(72).move(0, 0.98, 0).nod(-62);
        head(r, 14 * stride, 0);
        r.pop();
    }

    static void sits(Rig r) {
        r.push().move(0, 0.2, 0);
        for (int side = -1; side <= 1; side += 2) r.push().move(side * 0.18, 0.4, 0).nod(-84).hang(ASH, 0.16, 0.85, 0.16).move(0, -0.82, 0).nod(86).hang(PALE, 0.13, 1.0, 0.13).pop();
        r.move(0, 0.3, 0);
        chest(r);
        for (int side = -1; side <= 1; side += 2) arm(r, side, 34, 16, 1);
        r.push().move(0, -0.5, 0);
        for (int k = 0; k < 7; k++) r.push().move(-0.3 + k * 0.1, 0.62, 0.78).hang(k % 2 == 0 ? PALE : ASH, 0.11, 0.9 + 0.2 * Mth.sin(k * 2f), 0.05).pop();
        r.pop();
        head(r, 0, 0);
        r.pop();
    }

    // ---- What it leaves ----

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "print" -> print(r, s);
            case "shard" -> shard(r, s);
            case "image" -> {
                image(r, s);
            }
            case "goal" -> {
                // Where it can be ended.
                r.bright(true).tint(gold(0.75f + 0.25f * Mth.sin(s.age * 0.25f)));
                for (int k = 0; k < 28; k++) r.push().turn(k * 360f / 28 + s.age).move(0, 0.04, 3.4).box(LIGHT, -0.22, 0, -0.05, 0.22, 0.02, 0.05).pop();
                r.plain();
            }
            case "hands" -> {
                float down = Mth.clamp(s.age / 5, 0, 1);
                for (int side = -1; side <= 1; side += 2) {
                    r.push().move(side * 0.55, 0, 0).turn(side * -7).size(1.9f * down, 1, 1.9f * down);
                    palm(r, 1, side);
                    r.pop();
                }
            }
            default -> {}
        }
    }

    /**
     * How it stands in the water, from where you're looking: feet to its feet and head towards you. It's laid on the water and not hung under it,
     * because brightwater hides all that's in it.
     */
    private static void image(Rig r, FightRenderers.PropState s) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        Vec3 eye = mc.gameRenderer.mainCamera().position(), to = eye.subtract(s.at).multiply(1, 0, 1);
        double far = Math.max(0.5, to.length()), high = Math.max(0.5, eye.y - s.at.y), all = Math.min(3.6, far * 3.6 / (high + 3.6)), room = 0;
        Vec3 way = to.scale(1 / far);
        while (room < all && mc.level != null && mc.level.getFluidState(BlockPos.containing(s.at.x + way.x * room, s.at.y - 0.3, s.at.z + way.z * room)).isSource()) room += 0.1;
        if (room < 0.3) return;
        r.push().move(0, 0.21, 0).turn(s.yaw + (float) Math.toDegrees(Math.atan2(way.x, way.z))).size(1, 0.03f, (float) (room / 3.6)).nod(90).bright(true).tint(0xFF1E1C1F);
        float stride = Mth.sin(s.age * 0.35f);
        walks(r, stride, 0, 0);
        r.plain().pop();
    }

    private static void print(Rig r, FightRenderers.PropState s) {
        int side = (s.state & 1) == 0 ? 1 : -1;
        if (s.state >= 8) {
            // Where they crossed their own way, what was between goes up in gold.
            float t = s.since / 16;
            r.push().move(0, t * 0.5, 0).size(1 - t, 1, 1 - t).bright(true).tint(0xFFFFD98A).box(LIGHT, -0.1, 0.02, -0.2, 0.1, 0.03, 0.2).plain().pop();
            return;
        }
        if (s.state < 2) {
            r.bright(true).tint(0xFF5E5B57).box(ASH, -0.1, 0.012, -0.24, 0.1, 0.016, -0.08).box(ASH, -0.12, 0.012, -0.03, 0.12, 0.016, 0.24).plain();
            return;
        }
        float fades = 1 - Mth.clamp((s.since - 110) / 50, 0, 1), gold = 1 - Mth.clamp(s.since / 40, 0, 1);
        if (fades <= 0) return;
        r.push().size(0.4f + 0.6f * fades, 1, 0.4f + 0.6f * fades);
        if (s.state < 4) {
            // A bare foot, too long, with its toes apart.
            fresh(r, gold);
            double y = 0.03;
            r.box(LIGHT, -0.085, y, -0.4, 0.085, y + 0.006, -0.08).box(LIGHT, -0.072, y, -0.08, 0.1, y + 0.006, 0.02).box(LIGHT, -0.125, y, 0.02, 0.125, y + 0.006, 0.17);
            for (int k = 0; k < 5; k++) r.box(LIGHT, -0.133 + k * 0.058, y, 0.19, -0.099 + k * 0.058, y + 0.006, 0.37 - Math.abs(k - (side > 0 ? 1 : 3)) * 0.035);
            r.plain();
        } else palm(r, gold, side);
        r.pop();
    }

    private static int gold(float how) {
        int a = (int) (255 * how), g = (int) (217 * how), b = (int) (138 * how);
        return 0xFF000000 | a << 16 | g << 8 | b;
    }

    private static void palm(Rig r, float gold, int side) {
        double y = 0.03;
        fresh(r, gold);
        r.box(LIGHT, -0.13, y, -0.2, 0.13, y + 0.004, 0.08);
        for (int k = 0; k < 4; k++) r.push().move(-0.1 + k * 0.066, 0, 0.1).turn((k - 1.5f) * -8).box(LIGHT, -0.02, y, 0, 0.02, y + 0.004, 0.46 - Math.abs(k - 1.4) * 0.07).pop();
        r.push().move(side * 0.15, 0, -0.1).turn(side * -52).box(LIGHT, -0.026, y, 0, 0.026, y + 0.004, 0.27).pop();
        r.plain();
    }

    /** A new print is gold, and cools like iron. There's no light in the Court but what's in the prints and the pools. */
    private static void fresh(Rig r, float gold) {
        r.bright(true).tint(gold(0.24f + 0.76f * gold));
    }

    /** What's on a shard: nothing until it's rung, then a line of light down it and a round of it on the ash; and black while it's spent. */
    private static void shard(Rig r, FightRenderers.PropState s) {
        if (s.state == 0) return;
        if (s.state == 2) {
            for (int k = 0; k < 4; k++) r.push().turn(k * 90).tint(0xFF1C1B1A).box(DARK, -0.06, 0.3, 0.5, 0.06, 4.7, 0.51).plain().pop();
            return;
        }
        if (s.state == 4) {
            // Strike it now.
            float beats = 0.72f + 0.28f * Mth.sin(s.age * 0.9f);
            for (int k = 0; k < 4; k++) r.push().turn(k * 90).bright(true).tint(gold(beats)).box(LIGHT, -0.22, 0.1, 0.5, 0.22, 4.9, 0.515).plain().pop();
            // And as far as its light would go, beating.
            for (int k = 0; k < 40; k++) r.push().turn(k * 9).move(0, 0, 4.7 + 0.3 * beats).bright(true).tint(gold(beats)).box(LIGHT, -0.2, 0.02, -0.03, 0.2, 0.026, 0.03).plain().pop();
            return;
        }
        if (s.state == 3) {
            // It's somewhere near.
            float hums = 0.55f + 0.25f * Mth.sin(s.age * 0.3f);
            for (int k = 0; k < 4; k++) r.push().turn(k * 90).bright(true).tint(gold(hums)).box(LIGHT, -0.05, 0.3, 0.5, 0.05, 4.7, 0.51).plain().pop();
            return;
        }
        float t = Mth.clamp(s.since / 5, 0, 1), left = 1 - Mth.clamp((s.since - 104) / 16, 0, 1);
        for (int k = 0; k < 4; k++) r.push().turn(k * 90).bright(true).tint(0xFFFFEDC4).box(LIGHT, -0.16, 0.1, 0.5, 0.16, 4.9, 0.52).plain().pop();
        // As far as its light goes.
        for (int k = 0; k < 40; k++) r.push().turn(k * 9 + s.age * 0.6f).move(0, 0, 5 * t).bright(true).tint(gold(0.35f + 0.65f * left)).box(LIGHT, -0.22, 0.02, -0.05, 0.22, 0.028, 0.05).plain().pop();
    }
}
