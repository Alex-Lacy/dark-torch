package darktorch.client.fight;

import darktorch.fight.ChainedDragon;
import darktorch.fight.ChainedDragon.Act;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The Chained Dragon, put together out of blocks until he has a body of his own: black on red, waist-deep, and chains wherever there's room for one. */
final class DragonBody {
    private DragonBody() {}

    private static final String BLACK = "polished_blackstone", DARK = "blackstone", BRICK = "polished_blackstone_bricks", CRACKED = "cracked_polished_blackstone_bricks", FIRE = "magma", IRON = "netherite_block", BONE = "bone_block_side", GOLD = "gilded_blackstone";

    static void read(ChainedDragon e, FightState s) {
        s.more[0] = e.arm(1) ? 1 : 0;
        s.more[1] = e.arm(-1) ? 1 : 0;
        s.more[2] = Mth.lerp(0.3f, s.more[2], e.swell());
        s.lightCoords = lit(s.lightCoords, s.more[2] > 0.5f ? 15 : 13);
    }

    /** He stands in a lake of fire, and it's on him whichever way he turns: there'd be nothing to read him by without it. */
    static int lit(int light, int least) {
        return LightCoordsUtil.pack(Math.max(least, LightCoordsUtil.block(light)), LightCoordsUtil.sky(light));
    }

    /** A length of something from one place to another. */
    private static void limb(Rig r, Vec3 from, Vec3 to, String of, double w, double h) {
        Vec3 d = to.subtract(from);
        double far = d.length();
        r.push().move(from.x, from.y, from.z).turn((float) Math.toDegrees(Math.atan2(d.x, d.z))).nod((float) -Math.toDegrees(Math.asin(Mth.clamp(d.y / Math.max(0.01, far), -1, 1))));
        r.reach(of, w, h, far).pop();
    }

    private static void chain(Rig r, Vec3 from, Vec3 to, double sag, double thick, String of) {
        double far = from.distanceTo(to);
        int links = Mth.clamp((int) (far / (thick * 3.2)), 2, 60);
        Vec3 was = from;
        for (int k = 1; k <= links; k++) {
            double t = k / (double) links;
            Vec3 at = from.lerp(to, t).subtract(0, sag * 4 * t * (1 - t), 0), d = at.subtract(was);
            r.push().move(was.x, was.y, was.z).turn((float) Math.toDegrees(Math.atan2(d.x, d.z))).nod((float) -Math.toDegrees(Math.asin(Mth.clamp(d.y / Math.max(0.01, d.length()), -1, 1)))).lean(k % 2 * 90);
            double l = d.length() * 1.15, w = thick, h = thick * 0.34;
            r.box(of, -w, -h / 2, 0, -w + h, h / 2, l).box(of, w - h, -h / 2, 0, w, h / 2, l).box(of, -w, -h / 2, 0, w, h / 2, h).box(of, -w, -h / 2, l - h, w, h / 2, l).pop();
            was = at;
        }
    }

    // ---- The king ----

    static void draw(Rig r, FightState s) {
        if (s.is(Act.UNDER)) return;
        r.tint(0xFFFFC8B0);
        float up = s.is(Act.RISES) ? s.t(20, 90) : 1, t = s.ageInTicks;
        boolean lies = s.is(Act.HELD);
        r.push().move(0, -22 * (1 - up), 0);
        r.push();
        if (lies) r.move(0, -1, 2).nod(46 * s.t(0, 6));
        else if (s.is(Act.FISTS) || s.is(Act.RAKES)) r.nod(14 + 10 * s.t(ChainedDragon.FIST - 6, ChainedDragon.FIST, ChainedDragon.FIST + 20, ChainedDragon.FIST + 50));
        else if (s.is(Act.HEAVES)) r.nod(8 * s.t(0, 30, ChainedDragon.HEAVE - 10, ChainedDragon.HEAVE));
        else r.lean(Mth.sin(t * 0.04f) * 1.5f);
        torso(r, t);
        head(r, s, t);
        arms(r, s);
        r.pop().pop();
        if (s.more[2] > 0.05f) pitch(r, s.more[2], t);
    }

    private static void torso(Rig r, float t) {
        float breath = 1 + 0.015f * Mth.sin(t * 0.07f);
        // Hips under the fire, ribs with the fire showing between them, and a chest like a gate.
        r.stand(DARK, 6.5, 5, 5);
        r.push().size(breath, 1, breath);
        r.push().move(0, 4, 0.1).stand(FIRE, 5, 7, 3.6).pop();
        for (int k = 0; k < 4; k++) {
            double w = 6 + k * 0.7, y = 4.4 + k * 1.7;
            r.push().move(0, y, 0).box(k % 2 == 0 ? BLACK : BRICK, -w / 2, 0, -2.4, -0.45, 1.15, 2.5).box(k % 2 == 0 ? BRICK : BLACK, 0.45, 0, -2.4, w / 2, 1.15, 2.5).box(DARK, -0.6, -0.2, -2.9, 0.6, 1.5, -1.9).pop();
        }
        r.push().move(0, 11, 0).box(BLACK, -5, 0, -2.6, -0.2, 3.6, 2.9).box(BLACK, 0.2, 0, -2.6, 5, 3.6, 2.9).box(FIRE, -0.25, 0.2, -2, 0.25, 3.2, 2.6).pop();
        r.push().move(0, 14.2, -0.4).stand(CRACKED, 11.5, 1.8, 4.4).pop();
        // Great nails through his shoulders, and what holds him to them.
        for (int k = -1; k < 2; k += 2) r.push().move(5.2 * k, 14.6, 0).nod(-12).lean(-14 * k).stand(IRON, 0.8, 4, 0.8).move(0, 4, 0).stand(IRON, 1.7, 0.5, 1.7).pop();
        r.pop();
        chain(r, new Vec3(-5, 13.4, 2.9), new Vec3(5, 9, 2.9), 1.4, 0.55, IRON);
        chain(r, new Vec3(5, 13.4, 2.8), new Vec3(-5, 8.4, 2.8), 1.4, 0.55, IRON);
        r.push().move(0, 7.6, 0).box(IRON, -4.3, 0, -2.7, 4.3, 0.9, 2.8).pop();
    }

    private static void head(Rig r, FightState s, float t) {
        r.push().move(0, 15.6, 0.6);
        if (s.is(Act.HAULS)) r.nod(16);
        else if (s.is(Act.BOUND)) r.nod(-34 * s.t(10, 40));
        r.stand(DARK, 1.9, 1.4, 1.9);
        r.move(0, 1, 0.3).nod(6);
        r.box(BLACK, -1.5, 0.9, -1.6, 1.5, 3.7, 1.5);
        // A brow, a jaw with a beard cut square, and nothing where his mouth would be heard.
        r.box(DARK, -1.65, 2.5, 1.2, 1.65, 3, 1.9).box(CRACKED, -1.3, -0.6, -0.4, 1.3, 1, 1.75);
        for (int k = 0; k < 5; k++) r.box(DARK, -1.25 + k * 0.52, -2 - (k == 2 ? 0.7 : k % 2 * 0.3), 1.1, -0.83 + k * 0.52, 0.2, 1.7);
        r.bright(true).box(FIRE, -1.05, 1.95, 1.5, -0.35, 2.35, 1.62).box(FIRE, 0.35, 1.95, 1.5, 1.05, 2.35, 1.62);
        r.bright(false);
        // The band a crown used to sit on, worn nearly through.
        r.box(GOLD, -1.6, 3.3, -1.7, 1.6, 3.7, 1.6);
        r.pop();
    }

    private static void arms(Rig r, FightState s) {
        for (int k = -1; k < 2; k += 2) {
            Vec3 from = new Vec3(5.4 * k, 13.6, 0), elbow, fist;
            boolean leans = s.is(Act.FISTS) || s.is(Act.RAKES) || s.is(Act.WADES);
            if (s.is(Act.FISTS)) {
                float up = s.t(0, 20) * (1 - s.t(ChainedDragon.FIST - 5, ChainedDragon.FIST));
                elbow = new Vec3(6.4 * k, 11 + 9 * up, 5);
                fist = new Vec3(1.6 * k + 3 * k * (1 - up), 5.5 + 19 * up, 10 - 4 * up);
            } else if (s.is(Act.RAKES)) {
                float go = s.t(ChainedDragon.RAKE - 6, ChainedDragon.RAKE + 4);
                elbow = new Vec3(5 * k, 10, 6);
                fist = k > 0 ? new Vec3(11 - 22 * go, 4.2, 9) : new Vec3(-6, 5, 7);
            } else if (s.is(Act.HEAVES)) {
                float down = s.t(0, 30, ChainedDragon.HEAVE - 8, ChainedDragon.HEAVE);
                elbow = new Vec3(8 * k, 8 - 3 * down, 2);
                fist = new Vec3(8.5 * k, 4 - 7 * down + 9 * s.t(ChainedDragon.HEAVE - 8, ChainedDragon.HEAVE, ChainedDragon.HEAVE + 8, ChainedDragon.HEAVE + 24), 5);
            } else if (s.is(Act.HELD)) {
                elbow = new Vec3(8 * k, 13, 5);
                fist = new Vec3(9 * k, 13, 10);
            } else if (s.is(Act.HAULS)) {
                elbow = new Vec3(6.5 * k, 9, 5);
                fist = new Vec3(1.2 * k, 9 + Mth.sin(s.age * 0.5f) * 0.4, 8 - 2.5 * s.t(0, 80));
            } else if (s.more[k > 0 ? 0 : 1] > 0) {
                // It goes up before that side's serpent strikes.
                elbow = new Vec3(9 * k, 17, 1.5);
                fist = new Vec3(9.5 * k, 23, 4);
            } else if (leans) {
                elbow = new Vec3(7 * k, 9, 5);
                fist = new Vec3(5 * k, 5, 9);
            } else {
                float w = Mth.sin(s.ageInTicks * 0.05f + k) * 0.5f;
                elbow = new Vec3(8.4 * k, 8.5 + w, 0.5);
                fist = new Vec3(8 * k, 3 + w, 4);
            }
            limb(r, from, elbow, BLACK, 2.6, 2.6);
            limb(r, elbow, fist, BRICK, 2.2, 2.2);
            r.push().move(fist.x, fist.y, fist.z).round(DARK, 2.9, 2.6, 2.9).pop();
            r.push().move(elbow.x, elbow.y, elbow.z).round(CRACKED, 2.9, 2.9, 2.9).pop();
            // Fetters.
            Vec3 at = elbow.lerp(fist, 0.68);
            limb(r, at, elbow.lerp(fist, 0.86), IRON, 2.7, 2.7);
        }
    }

    /** What he has pushed up out of the lake. */
    private static void pitch(Rig r, float high, float t) {
        r.bright(true);
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            double y = high + 0.3 * Math.sin(t * 0.3 + x * 1.7 + z * 2.3) - 0.2;
            r.box("darktorch:abyss/burning_pitch", x * 4.6 - 2.3, -0.4, z * 4.6 - 2.3, x * 4.6 + 2.3, y, z * 4.6 + 2.3);
        }
        r.bright(false);
    }

    // ---- What belongs to the fight ----

    static void prop(Rig r, FightRenderers.PropState s) {
        r.tint(0xFFFFFFFF);
        s.lightCoords = lit(s.lightCoords, s.kind.equals("worm") ? 13 : 8);
        switch (s.kind) {
            case "worm" -> worm(r, s);
            case "ring" -> {
                r.push().move(0, 0.45, 0.05).box(IRON, -0.55, -0.55, -0.12, 0.55, -0.35, 0.12).box(IRON, -0.55, 0.35, -0.12, 0.55, 0.55, 0.12).box(IRON, -0.55, -0.35, -0.12, -0.35, 0.35, 0.12).box(IRON, 0.35, -0.35, -0.12, 0.55, 0.35, 0.12);
                r.box(GOLD, -0.3, 0.5, -0.05, 0.3, 0.9, 0.35).pop();
            }
            case "end" -> {
                if (s.tied == null) r.round(IRON, 0.5, 0.3, 0.7);
            }
            case "links" -> {
                for (int k = 0; k < 3; k++) r.push().move((k - 1) * 0.75, 0.25, 0).turn(90).lean(k % 2 * 90).box(IRON, -0.4, -0.12, -0.55, -0.16, 0.12, 0.55).box(IRON, 0.16, -0.12, -0.55, 0.4, 0.12, 0.55).box(IRON, -0.4, -0.12, -0.55, 0.4, 0.12, -0.3).box(IRON, -0.4, -0.12, 0.3, 0.4, 0.12, 0.55).pop();
                stake(r, 1.5 - s.state * 0.45, 0);
            }
            case "stake" -> stake(r, 0.2 + s.state * 0.5, s.state * 7);
            case "seal" -> stake(r, 0.3, 0);
            case "collar" -> r.move(0, 0.4, 0).round(GOLD, 1.6, 0.8, 1.6).round(IRON, 1, 1.4, 1);
            case "gold" -> {
                if (s.tied != null) chain(r, Vec3.ZERO, s.tied, 0.6, 0.22, "gold_block");
            }
            default -> {}
        }
    }

    private static void stake(Rig r, double out, float leans) {
        r.push().move(0, out - 1.2, 0).lean(leans).stand(IRON, 0.36, 2.2, 0.36).move(0, 2.2, 0).stand(GOLD, 0.8, 0.3, 0.8).pop();
    }

    /** A serpent's head, its neck back to his shoulder, and the chain on its collar. Everything here is from the head, which is turned the way it looks. */
    private static void worm(Rig r, FightRenderers.PropState s) {
        if (s.boss == null) return;
        r.tint(0xFFFFC8B0);
        // Out of the head's own turn, so that the neck can be drawn in the world's.
        r.turn(s.yaw);
        Vec3 face = Vec3.directionFromRotation(s.pitch, s.yaw), head = new Vec3(0, 1, 0);
        int side = s.count;
        boolean down = s.held;
        Vec3 shoulder = s.boss.add(ChainedDragon.shoulder(s.bossYaw, side, down));
        int n = 22;
        Vec3 was = shoulder, collar = null, back = null;
        for (int k = 1; k <= n; k++) {
            double t = k / (double) n;
            Vec3 at = ChainedDragon.neck(shoulder, head, face, t);
            double w = 2.5 - 1.1 * t + 0.08 * Math.sin(k * 1.9);
            limb(r, was, at.add(at.subtract(was).scale(0.12)), k % 3 == 0 ? DARK : BLACK, w, w * 0.9);
            Vec3 d = at.subtract(was);
            // Spines down its back, and fire down its belly.
            if (k % 2 == 0) r.push().move(at.x, at.y, at.z).turn((float) Math.toDegrees(Math.atan2(d.x, d.z))).nod((float) -Math.toDegrees(Math.asin(Mth.clamp(d.y / Math.max(0.01, d.length()), -1, 1)))).box(BONE, -0.12, w * 0.4, -0.5, 0.12, w * 0.4 + 0.7, 0.3).bright(true).box(FIRE, -w * 0.22, -w * 0.5, -0.9, w * 0.22, -w * 0.42, 0.6).bright(false).pop();
            if (k == n - 3) {
                collar = at;
                back = d;
            }
            was = at;
        }
        if (collar != null) {
            limb(r, collar.subtract(back.scale(0.35)), collar.add(back.scale(0.35)), IRON, 2.1, 2.1);
            if (s.tied != null) chain(r, collar.add(0, -1, 0), s.tied, s.tied.y < -4 ? 0.2 : Math.min(2.5, collar.distanceTo(s.tied) * 0.08), 0.32, IRON);
        }
        // The head: long, flat, and all jaw.
        float gape = switch (s.state) {
            case 1 -> 22;
            case 2 -> 44 * (1 - Math.min(1, s.since / 8));
            case 5 -> 12;
            case 9 -> 6;
            case 10 -> 10 + 8 * Mth.sin(s.since * 0.2f);
            default -> 5 + 3 * Mth.sin(s.since * 0.1f);
        };
        r.push().move(0, 1, 0).turn(-s.yaw).nod(s.pitch);
        r.push().nod(-gape * 0.45f).box(BLACK, -1.15, -0.1, -1.2, 1.15, 1.2, 1.2).box(DARK, -0.85, 0, 1.2, 0.85, 0.75, 3.1).box(BLACK, -1.3, 0.9, -0.6, -0.4, 1.45, 1.3).box(BLACK, 0.4, 0.9, -0.6, 1.3, 1.45, 1.3);
        r.bright(true).box(FIRE, -1.2, 0.55, 0.55, -1.12, 0.9, 1.1).box(FIRE, 1.12, 0.55, 0.55, 1.2, 0.9, 1.1).bright(false);
        for (int k = 0; k < 4; k++) for (int q = -1; q < 2; q += 2) r.box(BONE, 0.62 * q - 0.09, -0.45 - (k == 3 ? 0.35 : 0), 1.3 + k * 0.52, 0.62 * q + 0.09, 0.05, 1.5 + k * 0.52);
        for (int q = -1; q < 2; q += 2) r.push().move(0.8 * q, 1.2, -0.8).nod(-140).lean(-16 * q).stand(BONE, 0.3, 1.9, 0.3).pop();
        r.pop();
        r.push().nod(gape * 0.55f).box(DARK, -0.95, -0.75, -0.9, 0.95, -0.1, 1).box(DARK, -0.7, -0.65, 1, 0.7, -0.15, 2.8);
        for (int k = 0; k < 3; k++) for (int q = -1; q < 2; q += 2) r.box(BONE, 0.5 * q - 0.08, -0.2, 1.3 + k * 0.52, 0.5 * q + 0.08, 0.25, 1.46 + k * 0.52);
        r.pop().pop();
    }
}
