package darktorch.client.fight;

import darktorch.client.ChainedKingAnimations;
import darktorch.client.ChainedKingModel;
import darktorch.fight.ChainedDragon;
import darktorch.fight.ChainedDragon.Act;
import net.minecraft.util.LightCoordsUtil;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The Chained Dragon: a king waist-deep in fire, and his two serpents, whose necks are drawn from wherever their heads are back to him. */
final class DragonBody {
    private DragonBody() {}

    private static final String SCALE = "darktorch:fight/serpent_scale", BACK = "darktorch:fight/serpent_back", BELLY = "darktorch:fight/serpent_belly", HEAD = "darktorch:fight/serpent_head", GUM = "darktorch:fight/serpent_gum";
    private static final String FIRE = "magma", IRON = "netherite_block", BONE = "bone_block_side", GOLD = "gilded_blackstone";

    /** Each arm as it is when that side's serpent is loosed (tools/creatures/chained_king.py, LOOSE_LEFT and LOOSE_RIGHT). */
    private static final float[][] LOOSED = {{-84, -99.5f, -104.5f, 29}, {-84, 99.5f, -104.5f, -29}};

    static final Played.Look<ChainedDragon> LOOK = new Played.Look<ChainedDragon>("malkuth/chained_king", ChainedKingModel::createBodyLayer).sized(3, 0)
            .stands(ChainedKingAnimations.IDLE, ChainedKingAnimations.IDLE, 1).on(Act.RISES, ChainedKingAnimations.RISE).on(Act.HEAVES, ChainedKingAnimations.HEAVE, ChainedDragon.HEAVE, 3.5)
            .on(Act.TAILS, ChainedKingAnimations.TAIL, ChainedDragon.TAIL, 2.5).on(Act.WADES, ChainedKingAnimations.WADE).on(Act.RETURNS, ChainedKingAnimations.WADE)
            .on(Act.FISTS, ChainedKingAnimations.FISTS, ChainedDragon.FIST, 2).on(Act.RAKES, ChainedKingAnimations.RAKE, ChainedDragon.RAKE, 2.5).on(Act.HAULS, ChainedKingAnimations.HAUL)
            .on(Act.HELD, ChainedKingAnimations.HELD).on(Act.BOUND, ChainedKingAnimations.BOUND).reads(DragonBody::read).held((r, s) -> {
                // Back out of his own size, to the pitch he stands in.
                r.size(1 / 3f, 1 / 3f, 1 / 3f).move(0, -1.501 * 3, 0);
                if (s.more[2] > 0.05f) pitch(r, s.more[2], s.ageInTicks);
            }).shape((p, s) -> {
                for (int k = 0; k < 2; k++) {
                    float up = s.more[k];
                    if (up < 0.01f) continue;
                    var arm = p.apply(k == 0 ? "arm_left" : "arm_right");
                    var fore = p.apply(k == 0 ? "fore_left" : "fore_right");
                    arm.xRot = Mth.lerp(up, arm.xRot, LOOSED[k][0] * Mth.DEG_TO_RAD);
                    arm.yRot = Mth.lerp(up, arm.yRot, LOOSED[k][1] * Mth.DEG_TO_RAD);
                    fore.xRot = Mth.lerp(up, fore.xRot, LOOSED[k][2] * Mth.DEG_TO_RAD);
                    fore.yRot = Mth.lerp(up, fore.yRot, LOOSED[k][3] * Mth.DEG_TO_RAD);
                    p.apply("head").yRot += (k == 0 ? 0.3f : -0.3f) * up;
                }
            });

    private static final Map<ChainedDragon, float[]> EASED = new WeakHashMap<>();

    static void read(ChainedDragon e, FightState s) {
        s.isInvisible = e.act() == Act.UNDER;
        // Its picture is made new every frame, so how far his arms have come is kept here.
        float[] was = EASED.computeIfAbsent(e, k -> new float[4]);
        float now = s.ageInTicks, much = 1 - (float) Math.pow(0.7, Math.clamp(now - was[3], 0, 20));
        was[0] = Mth.lerp(much, was[0], e.arm(1) ? 1 : 0);
        was[1] = Mth.lerp(much, was[1], e.arm(-1) ? 1 : 0);
        was[2] = Mth.lerp(much, was[2], e.swell());
        was[3] = now;
        System.arraycopy(was, 0, s.more, 0, 3);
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
            case "seal" -> stake(r, 0.3 + s.state * 0.4, s.state * 7);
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
        r.tint(0xFFFFE8DC);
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
            Vec3 d = at.subtract(was);
            double l = d.length() * 1.14;
            r.push().move(was.x, was.y, was.z).turn((float) Math.toDegrees(Math.atan2(d.x, d.z))).nod((float) -Math.toDegrees(Math.asin(Mth.clamp(d.y / Math.max(0.01, d.length()), -1, 1))));
            // Deep in the middle and narrow above and below, so that it's round; a crest along its back; and fire down its belly.
            r.box(SCALE, -w * 0.5, -w * 0.3, 0, w * 0.5, w * 0.26, l).box(BACK, -w * 0.33, w * 0.2, 0, w * 0.33, w * 0.45, l);
            r.bright(true).box(BELLY, -w * 0.34, -w * 0.47, 0, w * 0.34, -w * 0.25, l).bright(false);
            double c = 0.35 + 0.35 * Math.sin(Math.PI * t) + (k % 2) * 0.16;
            r.move(0, w * 0.4, l * 0.55).nod(-34).box(k % 2 == 0 ? BONE : BACK, -0.09, 0, -0.3, 0.09, c, 0.3).pop();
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
        // The upper jaw: a skull that's all brow, a long muzzle, and what it bites with.
        r.push().nod(-gape * 0.45f).box(HEAD, -1.15, 0.05, -1.3, 1.15, 1.05, 0.9).box(HEAD, -0.95, 0, 0.9, 0.95, 0.85, 2).box(HEAD, -0.75, 0, 2, 0.75, 0.62, 3.2).box(BACK, -0.5, 1, -1.5, 0.5, 1.35, 1).box(BACK, -0.35, 0.8, 1, 0.35, 1, 2.4);
        r.box(GUM, -0.7, -0.06, -0.8, 0.7, 0.02, 3);
        for (int q = -1; q < 2; q += 2) {
            r.push().move(0.85 * q, 0.95, 0.5).lean(-14 * q).nod(10).box(BACK, -0.4, 0, -0.8, 0.4, 0.38, 0.75).pop();
            r.bright(true).box(FIRE, q * 1.17 - 0.05, 0.6, 0.3, q * 1.17 + 0.05, 0.92, 0.85).box(FIRE, q * 0.5 - 0.09, 0.4, 3.18, q * 0.5 + 0.09, 0.52, 3.24).bright(false);
            // Two long ones in front, and the rest shorter as they go back.
            for (int k = 0; k < 6; k++) r.box(BONE, 0.66 * q - 0.08, k == 0 ? -0.95 : -0.42 + k * 0.05, 2.9 - k * 0.42, 0.66 * q + 0.08, 0.04, 3.08 - k * 0.42);
            // Horns, swept back in two lengths.
            r.push().move(0.8 * q, 1.05, -0.9).nod(-62).lean(-18 * q).stand(BONE, 0.42, 1.2, 0.42).move(0, 1.15, 0).nod(-26).stand(BONE, 0.26, 1.2, 0.26).pop();
            r.push().move(1.05 * q, 0.5, -1).turn(28 * q).box(BACK, -0.1, -0.35, -1.1, 0.1, 0.45, 0.2).pop();
        }
        r.pop();
        r.push().nod(gape * 0.55f).box(HEAD, -1, -0.65, -1, 1, -0.06, 0.9).box(HEAD, -0.8, -0.55, 0.9, 0.8, -0.06, 2.9).bright(true).box(BELLY, -0.6, -0.72, -1, 0.6, -0.5, 2.2).bright(false).box(GUM, -0.65, -0.08, -0.6, 0.65, 0.02, 2.7);
        for (int k = 0; k < 5; k++) for (int q = -1; q < 2; q += 2) r.box(BONE, 0.62 * q - 0.07, -0.1, 2.6 - k * 0.42, 0.62 * q + 0.07, k == 0 ? 0.5 : 0.28, 2.76 - k * 0.42);
        // Its tongue, flicking.
        float lick = Math.max(0, Mth.sin(s.since * 0.35f)) * (0.4f + gape / 40);
        if (lick > 0.05f) for (int q = -1; q < 2; q += 2) r.box(GUM, -0.1, 0.02, 1, 0.1, 0.1, 2.6 + lick).push().move(0.05 * q, 0.06, 2.6 + lick).turn(22 * q).box(GUM, -0.05, -0.04, 0, 0.05, 0.04, 0.7).pop();
        r.pop().pop();
    }
}
