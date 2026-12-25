package darktorch.client.fight;

import darktorch.client.SwallowerAnimations;
import darktorch.client.SwallowerModel;
import darktorch.fight.Swallower;
import darktorch.fight.Swallower.Act;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The Swallower: how far each of his movements fits what he does, and how full he is of them. And what stands about in his tower. */
final class SwallowerBody {
    private SwallowerBody() {}

    private static final String HIDE = "darktorch:fight/lead_hide", SKIN = "darktorch:abyss/lead_sheet", DARK = "deepslate_tiles", FOLD = "polished_deepslate", GUM = "mud", TOOTH = "bone_block_side", CLOTH = "darktorch:abyss/grave_cloth", BEARD = "light_gray_wool", HOLE = "black_concrete", BRONZE = "weathered_copper", EYE = "ochre_froglight_side";

    /** How far in front of him his mouth lands if he only leans. */
    private static final float REACH = 10.8f;

    static final Played.Look<Swallower> LOOK = new Played.Look<Swallower>("binah/swallower", SwallowerModel::createBodyLayer).sized(3, 4)
            .stands(SwallowerAnimations.SITS, SwallowerAnimations.SITS, 0).later(SwallowerAnimations.STOOPS, SwallowerAnimations.STOOPS)
            .on(Act.SLEEPS, SwallowerAnimations.SLEEPS).on(Act.WAKES, SwallowerAnimations.WAKES, Swallower.WAKE, 3.4)
            .on(Act.HANDS, SwallowerAnimations.HAND_SIT, Swallower.HAND, 1.2).laterOn(Act.HANDS, SwallowerAnimations.HAND_STOOP, Swallower.HAND, 1.2)
            .on(Act.DEVOURS, SwallowerAnimations.DEVOUR_SIT, Swallower.DEVOUR, 2).laterOn(Act.DEVOURS, SwallowerAnimations.DEVOUR_STOOP, Swallower.DEVOUR, 2)
            // His knuckle may stop a hand short of the bell, and stay there.
            .on(Act.HEAVES, s -> s.form == 0 && s.more[1] > 0, SwallowerAnimations.HEAVE_SIT, 35, 1.7, 76, 3.8, 80, 4).on(Act.HEAVES, s -> s.more[1] > 0, SwallowerAnimations.HEAVE_STOOP, 35, 1.7, 76, 3.8, 80, 4)
            .on(Act.HEAVES, s -> s.form == 0, SwallowerAnimations.HEAVE_SIT, 35, 1.7, 36, 3.8, Swallower.HEAVE, 4).on(Act.HEAVES, SwallowerAnimations.HEAVE_STOOP, 35, 1.7, 36, 3.8, Swallower.HEAVE, 4)
            .on(Act.GAGS, SwallowerAnimations.GAGS, Swallower.GAG, 5).on(Act.COUNTS, SwallowerAnimations.COUNTS, Swallower.COUNT, 5).on(Act.STANDS, SwallowerAnimations.GETS_UP, Swallower.STAND, 5)
            .on(Act.TURNS, SwallowerAnimations.TURNS, Swallower.TURN, 2).on(Act.SQUATS, SwallowerAnimations.DROPS, Swallower.SQUAT, 1.5).on(Act.INHALES, SwallowerAnimations.INHALE, Swallower.INHALE, 1.5)
            .on(Act.DOUBLES, SwallowerAnimations.DOUBLES, Swallower.DOUBLE, 2).on(Act.DRAUGHT, s -> s.age < 80, SwallowerAnimations.ENDS).on(Act.DRAUGHT, SwallowerAnimations.OPEN)
            .on(Act.GIVES, SwallowerAnimations.GIVES, Swallower.GIVE, 13).reads(SwallowerBody::read).shape((p, s) -> {
                ModelPart body = p.apply("body"), belly = p.apply("belly");
                ModelPart[] all = {body, p.apply("left_hip"), p.apply("right_hip")};
                belly.xScale *= 1 + 0.05f * s.more[0];
                belly.yScale *= 1 + 0.02f * s.more[0];
                belly.zScale *= 1 + 0.07f * s.more[0];
                // Somebody's in there.
                p.apply("hands").visible = s.more[0] > 0;
                if (s.is(Act.DEVOURS)) {
                    // His mouth goes where it was going to.
                    float there = s.t(Swallower.DEVOUR - 12, Swallower.DEVOUR) * (1 - s.t(Swallower.DEVOUR + 10, Swallower.DEVOUR + 24)), far = Mth.sqrt(s.more[2] * s.more[2] + s.more[3] * s.more[3]);
                    float round = (float) -Math.atan2(s.more[3], s.more[2]) * there, along = (far - REACH) * 16 / 3 * there;
                    body.yRot += round;
                    for (ModelPart part : all) {
                        part.z -= along * Mth.cos(round);
                        part.x -= along * Mth.sin(round);
                    }
                }
                if (s.is(Act.GIVES)) {
                    float small = 1 - 0.8f * s.t(30, 200);
                    for (ModelPart part : all) {
                        part.xScale = part.yScale = part.zScale = small;
                        part.x *= small;
                        part.y = 24 - (24 - part.y) * small;
                        part.z *= small;
                    }
                }
            });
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
                // Until it's down it's on the end of his arm.
                if (s.state == 0) return;
                // On its edge, from wrist to fingertip.
                r.box(HIDE, -0.65, 0, -4.6, 0.65, 2, 1.2).box(BRONZE, -0.76, -0.02, -5.2, 0.76, 2.24, -4.3);
                for (int k = 0; k < 4; k++) {
                    double end = 4.4 - Math.abs(k - 1.6) * 0.5, y = k * 0.52;
                    r.box(HIDE, -0.5, y, 1.1, 0.5, y + 0.5, 2.8).box(HIDE, -0.45, y + 0.03, 2.8, 0.45, y + 0.47, end).box("bone_block_side", -0.36, y + 0.12, end - 0.5, -0.47, y + 0.38, end + 0.06);
                }
                r.push().move(0.4, 1.9, -1.4).nod(-24).box(HIDE, -0.35, 0, 0, 0.35, 0.6, 2.4).pop();
            }
            case "masonry" -> r.push().turn(s.age * 9).nod(s.age * 7).round("darktorch:abyss/nightstone_bricks", 2.6, 2.2, 2.8).move(1, 0.8, 0.6).round("darktorch:abyss/lead_sheet", 1.6, 1.4, 1.4).pop();
            default -> {}
        }
    }
}
