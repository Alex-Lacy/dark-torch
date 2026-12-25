package darktorch.client.fight;

import darktorch.fight.Swallower;
import darktorch.fight.Swallower.Act;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The Swallower, put together out of blocks until he has a body of his own: lead-grey, heavy-bellied, and open from his beard to his chest. */
final class SwallowerBody {
    private SwallowerBody() {}

    private static final String SKIN = "darktorch:abyss/lead_sheet", DARK = "deepslate_tiles", FOLD = "polished_deepslate", GUM = "mud", TOOTH = "bone_block_side", CLOTH = "darktorch:abyss/grave_cloth", BEARD = "light_gray_wool", HOLE = "black_concrete", RUST = "exposed_copper", EYE = "ochre_froglight_side";

    static void read(Swallower e, FightState s) {
        s.more[0] = e.belly();
        s.more[1] = e.knuckle() ? 1 : 0;
        Vec3 to = e.jaw().subtract(e.position());
        double yaw = Math.toRadians(e.yBodyRot);
        // Where his jaw's coming down, from him: how far out, and how far to his left.
        s.more[2] = (float) (to.x * -Math.sin(yaw) + to.z * Math.cos(yaw));
        s.more[3] = (float) (to.x * Math.cos(yaw) + to.z * Math.sin(yaw));
        // The floor has no light of its own, and he has a little.
        s.lightCoords = DragonBody.lit(s.lightCoords, 7);
    }

    static void draw(Rig r, FightState s) {
        float t = s.ageInTicks, up = s.form > 0 ? 1 : s.is(Act.STANDS) ? s.t(20, 80) : 0, full = 1 + s.more[0] * 0.07f, breath = 1 + 0.015f * Mth.sin(t * 0.06f);
        float shrinks = s.is(Act.GIVES) ? 1 - 0.8f * s.t(30, 200) : 1, wakes = s.is(Act.SLEEPS) ? 0 : s.is(Act.WAKES) ? s.t(8, 50) : 1;
        float stoop = 0, open = 0.12f, gulp = 0, sits = s.is(Act.SQUATS) ? s.t(Swallower.SQUAT - 5, Swallower.SQUAT) * (1 - s.t(132, 148)) : 0;
        Vec3 left = new Vec3(3.6, 1.2, 3.4), right = new Vec3(-3.6, 1.2, 3.4);
        if (up > 0) {
            left = new Vec3(4.6, 3 + Mth.sin(t * 0.05f) * 0.3, 2);
            right = new Vec3(-4.6, 3 - Mth.sin(t * 0.05f) * 0.3, 2);
        }
        float over = up * 12;
        if (s.is(Act.DEVOURS)) {
            float back = s.t(0, 14, Swallower.DEVOUR - 5, Swallower.DEVOUR), down = s.t(Swallower.DEVOUR - 5, Swallower.DEVOUR) * (1 - s.t(Swallower.DEVOUR + 10, Swallower.DEVOUR + 24));
            stoop = -22 * back + 62 * down;
            open = 0.3f + 0.7f * s.t(2, 14, Swallower.DEVOUR + 2, Swallower.DEVOUR + 8);
        } else if (s.is(Act.HEAVES)) {
            // His knuckle on the bell, and his fist at his chest.
            float rap = s.t(6, 13) * (1 - s.t(Swallower.HEAVE + 6, Swallower.HEAVE + 20));
            right = right.lerp(new Vec3(-1.6, s.more[1] > 0 ? 13.4 : 13.2 + 0.8 * Mth.sin(s.age * 0.55f), up > 0 ? 1 : 4.4), rap);
            left = left.lerp(new Vec3(0.8, 5.4, 4), s.t(4, 14));
            stoop = 26 * s.t(Swallower.HEAVE - 8, Swallower.HEAVE);
            open = 0.12f + 0.7f * s.t(Swallower.HEAVE - 6, Swallower.HEAVE);
            gulp = Mth.sin(s.age * 0.52f);
        } else if (s.is(Act.HANDS)) {
            Vec3 at = new Vec3(3.4, 1 + 9 * s.t(0, 12) - 9 * s.t(Swallower.HAND - 4, Swallower.HAND), 7 * s.t(4, Swallower.HAND));
            left = left.lerp(at, s.t(0, 8) * (1 - s.t(Swallower.HAND + 4, Swallower.HAND + 14)));
            stoop = 14 * s.t(6, Swallower.HAND);
        } else if (s.is(Act.GAGS)) {
            stoop = 34 + 8 * Mth.sin(t * 0.5f);
            open = 0.6f + 0.2f * Mth.sin(t * 0.5f);
            left = new Vec3(2, 0.4, 5);
            right = new Vec3(-2, 0.4, 5);
        } else if (s.is(Act.COUNTS)) {
            left = new Vec3(3.6, 9.4, 4);
            stoop = 10 + 14 * s.t(60, 80);
        } else if (s.is(Act.INHALES)) {
            stoop = -14 * s.t(0, Swallower.INHALE) + 26 * s.t(Swallower.INHALE, Swallower.INHALE + 8);
            open = s.t(Swallower.INHALE - 6, Swallower.INHALE + 2) * (1 - s.t(Swallower.INHALE + Swallower.DRAWS, Swallower.INHALE + Swallower.DRAWS + 12));
            full += 0.18f * s.t(0, Swallower.INHALE);
        } else if (s.is(Act.SQUATS)) stoop = -26 * s.t(8, Swallower.SQUAT, 60, 90);
        else if (s.form == 2 && !s.is(Act.DRAUGHT)) {
            stoop = 24 + 4 * Mth.sin(t * 0.22f);
            open = 0.35f;
            left = new Vec3(1.4, 4.4, 4);
            right = new Vec3(-1.4, 3.6, 4.2);
        }
        if (s.is(Act.DOUBLES)) stoop = 60 * s.t(2, 14);
        if (s.is(Act.DRAUGHT) || s.is(Act.GIVES)) {
            stoop = s.is(Act.DRAUGHT) ? 52 * s.t(0, 30) : 52 * (1 - s.t(180, 220));
            open = s.is(Act.DRAUGHT) ? 1 : 0.8f * (1 - s.t(190, 215));
            left = new Vec3(4, 0.2, 5);
            right = new Vec3(-4, 0.2, 5);
        }
        stoop = Mth.lerp(wakes, 30, stoop + over);
        r.push().size(shrinks, shrinks, shrinks).move(0, 2.6 * up - 2.6 * sits, -1.4 * sits);
        legs(r, up * (1 - sits), t, s);
        // His lap, and the weight of him over it.
        r.push().move(0, 1.2, 0);
        r.push().size(full * breath, 1, full * breath).move(0, 0, 0.3).stand(SKIN, 6.2, 2.4, 5.6).move(0, 0.6, 0.2).stand(DARK, 5.4, 2.6, 6.2).pop();
        r.push().move(0, -0.6, 0.4).stand(CLOTH, 6.6, 1.5, 6).pop();
        r.nod(stoop);
        r.push().size(full, 1, full).move(0, 2, 0).stand(SKIN, 5.8, 2.4, 4.8).pop();
        r.push().move(0, 4.2, -0.2).stand(FOLD, 6.4, 2.6, 4).pop();
        for (int k = 0; k < 4; k++) r.push().move(0, 2.2 + k * 1.1, -2.6 - 0.15 * (k % 2)).stand(k % 2 == 0 ? DARK : SKIN, 5.6 - k * 0.3, 0.9, 0.7).pop();
        maw(r, open, gulp, t, s);
        head(r, s, t, wakes, open);
        Vec3 from = new Vec3(3.3, 6, 0);
        r.pop();
        // Shoulders move with him. Hands go where they're wanted.
        double sn = Math.sin(Math.toRadians(stoop)), cs = Math.cos(Math.toRadians(stoop));
        for (int k = -1; k < 2; k += 2) {
            Vec3 shoulder = new Vec3(from.x * k, 1.2 + from.y * cs, from.y * sn), hand = (k > 0 ? left : right).add(0, -2.6 * up * (s.is(Act.HEAVES) || s.is(Act.COUNTS) ? 1 : 0.4), 0);
            Vec3 mid = shoulder.lerp(hand, 0.5).add(1.6 * k, -0.4, -1);
            limb(r, shoulder, mid, SKIN, 1.7);
            limb(r, mid, hand, FOLD, 1.35);
            fist(r, hand, k, s, t);
        }
        r.pop();
    }

    private static void legs(Rig r, float up, float t, FightState s) {
        float step = s.is(Act.STANDS) || s.is(Act.TURNS) ? Mth.sin(s.age * 0.24f) * 0.6f : 0;
        for (int k = -1; k < 2; k += 2) {
            // Crossed under him at table, and two pillars when he's off it.
            Vec3 hip = new Vec3(1.9 * k, 1.8, 0.4), knee = new Vec3((3.4 - 1.1 * up) * k, 1.5 + 0.2 * up, 3.6 - 2.2 * up), foot = new Vec3((0.6 + 1.6 * up) * k, 0.4 - 2.7 * up + Math.max(0, step * k), 4.4 - 3 * up);
            limb(r, hip, knee, SKIN, 2);
            limb(r, knee, foot, FOLD, 1.7);
            r.push().move(foot.x, foot.y - 0.3, foot.z).stand(DARK, 1.6, 0.7, 2.4).pop();
        }
    }

    /** It goes from under his nose to his breastbone, and it opens like a sack. */
    private static void maw(Rig r, float open, float gulp, float t, FightState s) {
        double wide = 1.5 + 1.1 * open, tall = 2.4 + 2.2 * open;
        r.push().move(0, 6.4 - tall, 2.1 + 0.3 * open);
        r.box(HOLE, -wide, 0, -0.4, wide, tall, 0.12);
        r.box(GUM, -wide - 0.3, -0.3, -0.5, -wide + 0.08, tall, 0.45).box(GUM, wide - 0.08, -0.3, -0.5, wide + 0.3, tall, 0.45);
        // The jaw comes away from him.
        r.push().move(0, 0, 0.1).nod(40 * open).box(GUM, -wide - 0.3, -0.5, -0.3, wide + 0.3, 0.1, 1.2 + open);
        for (int k = 0; k < 6; k++) r.box(TOOTH, -wide + 0.12 + k * wide / 3, 0, 0.9 + open, -wide + 0.42 + k * wide / 3, 0.5 + k % 2 * 0.16, 1.15 + open);
        for (int k = 0; k < 7; k++) r.box(BEARD, -wide - 0.1 + k * 0.32 * wide, -1.7 - (k == 3 ? 1 : k % 2 * 0.5), 0.5 + open, -wide + 0.22 + k * 0.32 * wide, -0.3, 1 + open);
        r.pop();
        for (int k = 0; k < 6; k++) r.box(TOOTH, -wide + 0.12 + k * wide / 3, tall - 0.55 - k % 2 * 0.14, -0.05, -wide + 0.42 + k * wide / 3, tall, 0.3);
        // Far down, something's still ringing.
        if (open > 0.5f) r.bright(true).tint(0xFFFFE0A0).push().move(0, tall * 0.35, 0.1).round(EYE, 0.24 + 0.1 * Mth.sin(t * 0.2f), 0.24, 0.1).pop().plain();
        r.pop();
        if (s.more[0] > 0 && s.form == 2) r.push().move(0, 3.2 + 1.6 * ((t * 0.02) % 1), 2.4).round(GUM, 2, 0.9, 0.9).pop();
        if (Math.abs(gulp) > 0.2f) r.push().move(0, 3, 2.3).round(SKIN, 2.2 + gulp * 0.4, 1.4, 0.8 + gulp * 0.3).pop();
    }

    private static void head(Rig r, FightState s, float t, float wakes, float open) {
        r.push().move(0, 6.4, 0.4).nod(-8 - 20 * open);
        r.stand(SKIN, 3.1, 2.5, 3).push().move(0, 2.4, -0.1).stand(FOLD, 2.4, 0.4, 2.3).pop();
        r.box(DARK, -1.65, 1.35, 1.3, 1.65, 1.75, 1.75).box(SKIN, -0.32, 0.2, 1.4, 0.32, 1.35, 1.95);
        boolean seeks = s.is(Act.COUNTS);
        for (int k = -1; k < 2; k += 2) r.box(HOLE, 0.95 * k - 0.4, 0.75, 1.42, 0.95 * k + 0.4, 1.35, 1.56).bright(true).tint(0xFFFFE8B0).box(EYE, 0.95 * k - 0.13 + (seeks ? Mth.sin(t * 0.15f) * 0.2 : 0), 0.95, 1.5, 0.95 * k + 0.13 + (seeks ? Mth.sin(t * 0.15f) * 0.2 : 0), 0.95 + 0.26 * wakes, 1.6).plain();
        for (int k = -1; k < 2; k += 2) r.box(BEARD, 1.5 * k - 0.24, -0.9, -0.4, 1.5 * k + 0.24, 1.2, 1.3);
        // What's left of a crown, worn in.
        for (int k = 0; k < 7; k++) if (k != 2 && k != 5) r.push().turn(k * 51).box(RUST, -0.42, 1.9, 1.5, 0.42, 2.4 + k % 2 * 0.4, 1.72).pop();
        r.pop();
    }

    private static void fist(Rig r, Vec3 at, int k, FightState s, float t) {
        r.push().move(at.x, at.y, at.z);
        boolean flat = s.is(Act.HANDS) && k > 0 && s.age > 6;
        r.round(SKIN, flat ? 0.8 : 1.7, 1.5, 1.7);
        boolean counts = s.is(Act.COUNTS) && k > 0;
        for (int f = 0; f < 4; f++) {
            float shut = counts ? s.t(14 + f * 14, 20 + f * 14) : flat ? 0 : 0.8f;
            r.push().move(flat ? 0 : (f - 1.5) * 0.44, counts ? 0.7 : flat ? (f - 1.5) * 0.4 : 0.3, counts ? 0 : 0.8).nod(counts ? -90 + 100 * shut : 80 * shut).box(FOLD, -0.2, -0.2, 0, 0.2, 0.2, 1.3).pop();
        }
        r.push().move(0.8 * k * -1, 0, 0.2).turn(30 * k).box(FOLD, -0.22, -0.22, 0, 0.22, 0.22, 1).pop();
        r.pop();
    }

    private static void limb(Rig r, Vec3 from, Vec3 to, String of, double w) {
        Vec3 d = to.subtract(from);
        r.push().move(from.x, from.y, from.z).turn((float) Math.toDegrees(Math.atan2(d.x, d.z))).nod((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
        r.box(of, -w / 2, -w / 2, -w * 0.25, w / 2, w / 2, d.length() + w * 0.25).pop();
    }

    // ---- What's in the tower ----

    private static void rung(Rig r, float swing, double big, String of) {
        r.push().move(0, 1.6 * big, 0).lean(swing).size((float) big, (float) big, (float) big);
        r.box(of, -0.12, -0.2, -0.12, 0.12, 0.25, 0.12).box(of, -0.36, -0.6, -0.36, 0.36, -0.15, 0.36).box(of, -0.46, -1.1, -0.46, 0.46, -0.6, 0.46).box(of, -0.6, -1.32, -0.6, 0.6, -1.1, 0.6).box("iron_block", -0.12, -1.55, -0.12, 0.12, -1.2, 0.12).pop();
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        s.lightCoords = DragonBody.lit(s.lightCoords, 8);
        float swing = s.state == 0 && s.since > s.age - 1 ? 0 : 26 * Mth.sin(s.since * 0.35f) * (float) Math.exp(-s.since / 22);
        switch (s.kind) {
            case "bell" -> {
                rung(r, swing, 1.15, "weathered_copper");
                // The crack in it.
                r.push().move(0, 1.84, 0).lean(swing).box(HOLE, 0.1, -1.45, 0.5, 0.2, -0.7, 0.72).box(HOLE, 0.18, -0.95, 0.48, 0.28, -0.45, 0.6).pop();
            }
            case "small" -> rung(r, swing, 0.7, "gold_block");
            case "trough" -> r.box("deepslate_bricks", -0.8, 0, -0.5, 0.8, 0.2, 0.5).box("deepslate_bricks", -0.8, 0.2, -0.5, -0.6, 0.8, 0.5).box("deepslate_bricks", 0.6, 0.2, -0.5, 0.8, 0.8, 0.5).box("deepslate_bricks", -0.6, 0.2, -0.5, 0.6, 0.8, -0.35).box("deepslate_bricks", -0.6, 0.2, 0.35, 0.6, 0.8, 0.5).box(HOLE, -0.6, 0.2, -0.35, 0.6, 0.62, 0.35);
            case "cup" -> {
                r.stand(SKIN, 0.34, 0.06, 0.34).push().move(0, 0.05, 0).stand(SKIN, 0.12, 0.2, 0.12).move(0, 0.18, 0).stand(SKIN, 0.44, 0.34, 0.44);
                if (s.state == 1) r.move(0, 0.34, 0).stand(HOLE, 0.36, 0.015, 0.36);
                r.pop();
            }
            // Wrapped the way you'd wrap a child.
            case "stone" -> r.push().move(0, 0.34, 0).turn(s.age * (s.flying ? 30 : 0)).round("stone", 0.62, 0.6, 0.82).box("white_wool", -0.36, -0.12, -0.36, 0.36, 0.08, 0.3).box("white_wool", -0.34, -0.33, -0.1, 0.34, 0.34, 0.1).push().lean(30).box("white_wool", -0.36, -0.08, -0.44, 0.36, 0.08, 0.44).pop().pop();
            case "mark" -> {
                double w = new double[] {0, 3, 5, 7, 9}[Mth.clamp(s.state, 0, 4)] / 2 * Math.min(1, 0.4 + s.since / 6);
                float beat = 0.6f + 0.25f * Mth.sin(s.age * 0.15f);
                int a = (int) (150 * beat);
                r.bright(true).tint(a << 24 | 0xE0E8F4);
                for (int k = 0; k < 24; k++) r.push().turn(k * 15).box("white_concrete", -w * 0.132, 0, w - 0.22, w * 0.132, 0.03, w).pop();
                r.tint(a / 3 << 24 | 0xC8D4E8);
                for (int k = 0; k < 4; k++) r.push().turn(k * 45).box("white_concrete", -w * 0.92, 0.005 * k, -w * 0.38, w * 0.92, 0.01 + 0.005 * k, w * 0.38).pop();
                r.plain();
            }
            case "hand" -> {
                float down = s.state == 0 ? Mth.clamp((s.age - 16) / 8, 0, 1) : 1;
                r.push().move(0, 9 * (1 - down), 0);
                if (s.state == 0) r.tint(0xFFFFFFFF);
                // On its edge, from wrist to fingertip.
                r.box(SKIN, -0.65, 0, -4.6, 0.65, 2, 1.2).box(FOLD, -0.72, 0, -5.4, 0.72, 2.3, -4);
                for (int k = 0; k < 4; k++) r.box(k % 2 == 0 ? FOLD : SKIN, -0.5, k * 0.52, 1.1, 0.5, k * 0.52 + 0.46, 4.4 - Math.abs(k - 1.6) * 0.5);
                r.push().move(0.4, 2, -1.4).nod(-24).box(FOLD, -0.35, 0, 0, 0.35, 0.6, 2.4).pop().pop();
            }
            case "masonry" -> r.push().turn(s.age * 9).nod(s.age * 7).round("darktorch:abyss/nightstone_bricks", 2.6, 2.2, 2.8).move(1, 0.8, 0.6).round("darktorch:abyss/lead_sheet", 1.6, 1.4, 1.4).pop();
            default -> {}
        }
    }
}
