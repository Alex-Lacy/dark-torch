package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.VictorGeneralAnimations;
import darktorch.client.VictorGeneralModel;
import darktorch.fight.FightMobs;
import darktorch.fight.General;
import darktorch.fight.General.Act;
import darktorch.fight.General.Manner;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** The Victor's General, in however much of his armour he still has, and the pieces of it hung up with what beat him marked on them. */
final class GeneralBody {
    private GeneralBody() {}

    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/netzach/general.png");
    private static final float SIZE = 1.38f;

    static final Played.Look<General> LOOK = new Played.Look<General>("netzach/general", VictorGeneralModel::createBodyLayer).sized(SIZE, 0.7)
            .stands(VictorGeneralAnimations.IDLE, VictorGeneralAnimations.MOVE, 0.8)
            .on(Act.SALUTES, VictorGeneralAnimations.SALUTE).on(Act.CUTS, VictorGeneralAnimations.CUT, General.CUT, 0.88).on(Act.CUTS_BACK, VictorGeneralAnimations.CUT_BACK, General.BACK, 0.78)
            .on(Act.THRUSTS, VictorGeneralAnimations.THRUST, 5, 0.5, General.AIMS, 0.9, General.THRUST, 1.3).on(Act.THROWS, VictorGeneralAnimations.THROW, General.THROW, 1.36)
            .on(Act.LEAPS, VictorGeneralAnimations.THRUST, 8, 0.5, General.LEAP - 4, 1.1, General.LEAP, 1.34).on(Act.FALLS, VictorGeneralAnimations.FALL).on(Act.RISES, VictorGeneralAnimations.RISE, General.RISE, 2.8)
            .on(Act.BARE, VictorGeneralAnimations.DEATH).on(Act.BURNS, VictorGeneralAnimations.DEATH, 1, 2.2)
            .tint(s -> {
                // What's left of him goes black.
                int shade = s.is(Act.BURNS) ? 255 - (int) (190 * s.t(0, 46)) : 255;
                return 0xFF000000 | shade << 16 | shade << 8 | shade;
            })
            .shape((p, s) -> {
                p.apply("shield").visible = s.form < 1;
                p.apply("helm").visible = s.form < 2;
                p.apply("cuirass").visible = p.apply("pauldron_left").visible = p.apply("pauldron_right").visible = s.form < 3;
                p.apply("greaves_left").visible = p.apply("greaves_right").visible = s.form < 4;
                p.apply("javelin").visible = s.is(Act.THROWS) && s.age < General.THROW;
                p.apply("sword").visible = !s.is(Act.THROWS);
            });

    /** What he hung up, and what's being thrown. */
    static final class Pieces {
        private final ModelPart shield, helm, cuirass, left, right, javelin;

        Pieces(EntityRendererProvider.Context context) {
            var p = context.bakeLayer(LOOK.layer).createPartLookup();
            shield = p.apply("shield");
            helm = p.apply("helm");
            cuirass = p.apply("cuirass");
            left = p.apply("greaves_left");
            right = p.apply("greaves_right");
            javelin = p.apply("javelin");
        }

        /** Whether that was all of it. */
        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.GENERAL.get()) return false;
            if (s.kind.equals("javelin")) {
                pose.pushPose();
                pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
                pose.scale(-SIZE, -SIZE, SIZE);
                put(javelin, 0, 0, 0, 0, s, pose, collector);
                pose.popPose();
                return true;
            }
            if (!s.kind.equals("trophy")) return true;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw + (s.flying ? s.age * 31 : 0)));
            pose.scale(-SIZE, -SIZE, SIZE);
            switch (s.state & 15) {
                case 0 -> put(shield, 0, -7, 1, 90, s, pose, collector);
                case 1 -> put(helm, 0, -8, 0, 0, s, pose, collector);
                case 2 -> put(cuirass, 0, -9, 1, 0, s, pose, collector);
                default -> {
                    put(left, 3, -10, 0, 0, s, pose, collector);
                    put(right, -3, -10, 0, 0, s, pose, collector);
                }
            }
            pose.popPose();
            if (s.flying) return true;
            Rig r = new Rig();
            r.turn(-s.yaw);
            r.box("iron_block", -0.03, 1.12, -0.6, 0.03, 1.18, 0.05);
            marks(r.move(0, 0.62, (s.state & 15) == 1 ? 0.42 : (s.state & 15) == 0 ? 0.12 : 0.36), Manner.values()[s.state >> 4], s.age);
            r.submit(pose, collector, s.lightCoords, false);
            return true;
        }

        private static void put(ModelPart part, float x, float y, float z, float turn, FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            int light = s.lightCoords;
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(SKIN), (p, out) -> {
                PoseStack own = new PoseStack();
                own.last().set(p);
                part.setPos(x, y, z);
                part.setRotation(0, turn * Mth.DEG_TO_RAD, 0);
                part.render(own, out, light, OverlayTexture.NO_OVERLAY);
            });
        }
    }

    /** What it was that beat him, plain enough to read from the road. */
    private static void marks(Rig r, Manner by, float age) {
        switch (by) {
            case BLADE -> r.push().lean(38).box("black_concrete", -0.05, -0.55, -0.02, 0.05, 0.55, 0.06).box("iron_block", 0.05, -0.5, -0.02, 0.08, 0.5, 0.07).pop();
            case ARROW -> {
                for (int k = 0; k < 3; k++) r.push().move(0.22 * (k - 1), 0.2 * (k % 2) - 0.1, 0).turn(16 * (k - 1)).nod(-10).box("stripped_oak_log", -0.03, -0.03, -0.1, 0.03, 0.03, 0.62).box("white_wool", -0.09, -0.012, 0.44, 0.09, 0.012, 0.64).box("white_wool", -0.012, -0.09, 0.44, 0.012, 0.09, 0.64).pop();
            }
            case FALL -> r.box("black_concrete", -0.3, -0.42, 0, 0.26, -0.2, 0.05).push().lean(20).box("black_concrete", -0.3, -0.24, 0, -0.24, 0.34, 0.05).pop().push().lean(-26).box("black_concrete", 0.1, -0.24, 0, 0.15, 0.3, 0.05).pop();
            case FIRE -> r.box("coal_block", -0.32, -0.45, 0, 0.32, 0.05, 0.05).box("coal_block", -0.2, 0.05, 0, 0.1, 0.35, 0.05).bright(true).box("magma", -0.12, -0.36, 0.03, 0.1, -0.22, 0.07).bright(false);
            case WATER -> {
                for (int k = 0; k < 4; k++) r.push().move(0.17 * k - 0.26, 0.35 - 0.1 * (k % 2), 0.03).nod(Mth.sin(age * 0.05f + k) * 3).hang("dried_kelp_side", 0.09, 0.75 + 0.15 * (k % 3), 0.04).pop();
            }
            case BEAST -> {
                for (int k = 0; k < 3; k++) r.push().move(0.17 * (k - 1), 0, 0).lean(20).box("red_nether_bricks", -0.035, -0.45 + 0.08 * k, 0, 0.035, 0.42, 0.05).pop();
            }
            case BURST -> {
                for (int k = 0; k < 4; k++) r.push().lean(45 * k).box("black_concrete", -0.05, -0.42 + 0.08 * (k % 2), 0, 0.05, 0.42 - 0.08 * (k % 2), 0.05).pop();
                r.box("coal_block", -0.16, -0.16, 0.01, 0.16, 0.16, 0.07);
            }
            case WEIGHT -> r.box("anvil", -0.34, 0.2, -0.2, 0.34, 0.42, 0.22).box("anvil", -0.18, 0.06, -0.12, 0.18, 0.2, 0.16);
            case THORN -> {
                for (int k = 0; k < 6; k++) r.push().move(0.13 * (k % 3) - 0.13, 0.24 * (k / 3) - 0.2, 0).turn(30 * (k % 3 - 1)).nod(k * 13 % 40 - 20).box("cactus_side", -0.025, -0.025, 0, 0.025, 0.025, 0.24).pop();
            }
            case DRAUGHT -> {
                for (int k = 0; k < 4; k++) r.push().move(0.15 * k - 0.22, 0.3, 0.02).hang("purple_concrete", 0.12, 0.3 + 0.17 * (k * 3 % 4), 0.04).pop();
                r.box("purple_concrete", -0.3, 0.25, 0, 0.3, 0.4, 0.05);
            }
        }
    }
}
