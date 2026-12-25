package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.FilerAnimations;
import darktorch.client.FilerModel;
import darktorch.client.MoltenCalfAnimations;
import darktorch.client.MoltenCalfModel;
import darktorch.client.ShelverAnimations;
import darktorch.client.ShelverModel;
import darktorch.fight.FightMobs;
import darktorch.fight.MoltenCalf;
import darktorch.fight.MoltenCalf.Act;
import java.util.function.Function;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Molten Calf, lit where it's lit and dull where it isn't, with its dancers and what they carry, and the mill it's ground in. */
final class CalfBody {
    private CalfBody() {}

    private static final String[] LEGS = {"fore_left", "fore_right", "hind_left", "hind_right"}, OF_BODY = {"sprue", "vent", "belly", "tail"};

    private static boolean lit(FightState s, int part) {
        return ((int) s.more[0] & 1 << part) != 0;
    }

    static final Played.Look<MoltenCalf> LOOK = new Played.Look<MoltenCalf>("hod/molten_calf", MoltenCalfModel::createBodyLayer).sized(1, 2.2)
            .stands(MoltenCalfAnimations.IDLE, MoltenCalfAnimations.MOVE, 1).dies(MoltenCalfAnimations.DEATH, 20).dull()
            .on(Act.STAMPS, MoltenCalfAnimations.STAMP, MoltenCalf.STAMP, 1.2).on(Act.DRUMS, MoltenCalfAnimations.DRUM, MoltenCalf.DRUM, 2.08)
            .on(Act.TOSSES, MoltenCalfAnimations.TOSS, MoltenCalf.TOSS, 1.14).on(Act.CATCHES, MoltenCalfAnimations.CATCH, MoltenCalf.CATCH, 0.9, MoltenCalf.FLING, 1.32)
            .on(Act.GLOWS, MoltenCalfAnimations.GLOW, MoltenCalf.GLOW, 1.5, MoltenCalf.GLOW_ENDS, 4).on(Act.SPITS, MoltenCalfAnimations.SPIT, 18, 0.98, 30, 1.58, 42, 2.18)
            .on(Act.BELLOWS, MoltenCalfAnimations.BELLOW, MoltenCalf.BELLOW, 2)
            .on(Act.MELTS, MoltenCalfAnimations.SOFTEN, 1, 4.9, 40, 0.3, 44, 0, 100, 0).on(Act.SOFT, MoltenCalfAnimations.SOFTEN).on(Act.POURS, MoltenCalfAnimations.SOFTEN, 1, 4.9, 7, 0, 60, 0)
            .on(Act.READIES, MoltenCalfAnimations.STAMP, MoltenCalf.READY, 0.3).on(Act.RUNS, MoltenCalfAnimations.RUN).on(Act.TOPPLES, MoltenCalfAnimations.TOPPLE)
            .on(Act.STILL, MoltenCalfAnimations.MOVE, 1, 0.55, 100000, 0.55).on(Act.GROUND, MoltenCalfAnimations.MOVE, 1, 0.55, 100000, 0.55)
            .tint(s -> s.is(Act.SOFT) || s.is(Act.MELTS) || s.is(Act.POURS) ? -1 : 0xFF8E8676).reads((e, s) -> {
                s.more[0] = (e.lit(0) ? 1 : 0) | (e.lit(1) ? 2 : 0) | (e.lit(2) ? 4 : 0);
                s.more[1] = e.swollen();
                s.more[2] = e.ground();
                // By then there's nothing of it but dust.
                s.isInvisible = e.deathTime > 0;
            }).shape((p, s) -> {
                grown(p, s);
                float flat = s.dying >= 0 ? 1 : s.more[2];
                // Each time a stone goes over it there's less of it.
                float high = flat < 0.46f ? 1 : flat < 0.55f ? Mth.lerp((flat - 0.46f) / 0.09f, 1, 0.42f) : flat < 0.93f ? 0.42f : Mth.lerp((flat - 0.93f) / 0.07f, 0.42f, 0.06f);
                if (high >= 1 || s.dying >= 0) return;
                ModelPart body = p.apply("body");
                body.y = 24 - (24 - body.y) * high;
                body.yScale *= high;
                body.xScale *= 1.4f - 0.4f * high;
                body.zScale *= 1.4f - 0.4f * high;
            }).over(0xFFFFF4D8, (p, s) -> {
                boolean legs = lit(s, 0), head = lit(s, 1), body = lit(s, 2), soft = s.is(Act.SOFT) || s.is(Act.MELTS) || s.is(Act.POURS);
                p.apply("body").skipDraw = !body && !soft;
                p.apply("neck").visible = head || soft;
                for (String l : LEGS) p.apply(l).visible = legs || soft;
                for (String b : OF_BODY) p.apply(b).visible = body || soft;
                p.apply("melt").visible = soft;
            });

    /** The part that has had all the gold is half as big again. */
    private static void grown(Function<String, ModelPart> p, FightState s) {
        int most = (int) s.more[1];
        if (most < 0) return;
        String[] of = most == MoltenCalf.LEGS ? LEGS : new String[] {most == MoltenCalf.HEAD ? "neck" : "belly"};
        for (String n : of) {
            ModelPart m = p.apply(n);
            m.xScale *= 1.4f;
            m.zScale *= 1.4f;
            if (most != MoltenCalf.LEGS) m.yScale *= 1.4f;
        }
    }

    // ---- The dancers ----

    static final class Dancers {
        private static final ModelLayerLocation SMALL = new ModelLayerLocation(DarkTorchMod.id("fight/calf_filer"), "main"), BIG = new ModelLayerLocation(DarkTorchMod.id("fight/calf_bearer"), "main");
        private static final Identifier SMALL_SKIN = DarkTorchMod.id("textures/entity/hod/filer.png"), BIG_SKIN = DarkTorchMod.id("textures/entity/hod/shelver.png");

        private static int mood(FightRenderers.PropState s) {
            return s.state & 3;
        }

        private static int set(FightRenderers.PropState s) {
            return s.state >> 2 & 3;
        }

        /** How far off the floor a step takes it, and how far it leans: each set has a step of its own. */
        private static float hops(FightRenderers.PropState s) {
            float t = s.age * ((s.state & 32) != 0 ? 2 : 1) * Mth.TWO_PI / 24;
            return switch (set(s)) {
                case MoltenCalf.LEGS -> Math.max(0, Mth.sin(t * 2)) * 0.22f;
                case MoltenCalf.HEAD -> Math.abs(Mth.sin(t)) * 0.12f;
                default -> (Mth.sin(t) + 1) * 0.09f;
            };
        }

        private static float leans(FightRenderers.PropState s) {
            float t = s.age * ((s.state & 32) != 0 ? 2 : 1) * Mth.TWO_PI / 24;
            return switch (set(s)) {
                case MoltenCalf.LEGS -> 0;
                case MoltenCalf.HEAD -> Mth.sin(t) * 16;
                default -> Mth.sin(t * 0.5f) * 7;
            };
        }

        private static final class Small extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation idle, run, sits;
            private final Function<String, ModelPart> parts;

            Small(ModelPart root) {
                super(root);
                idle = FilerAnimations.IDLE.bake(root);
                run = FilerAnimations.RUN.bake(root);
                sits = FilerAnimations.SLEEP.bake(root);
                parts = root.createPartLookup();
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                long now = (long) (s.age * 50);
                switch (mood(s)) {
                    case MoltenCalf.SITS -> sits.apply(now % 5000, 1);
                    case MoltenCalf.LEAVES -> run.apply(now % 400, 1);
                    case MoltenCalf.LIES -> idle.apply(0, 1);
                    default -> {
                        run.apply(now / 2 % 400, 0.55f);
                        // Hand in hand, one before it and one behind.
                        parts.apply("arm_left").xRot = -1.45f;
                        parts.apply("arm_right").xRot = 1.35f;
                    }
                }
            }
        }

        private static final class Big extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation idle, stride;
            private final Function<String, ModelPart> parts;

            Big(ModelPart root) {
                super(root);
                idle = ShelverAnimations.IDLE.bake(root);
                stride = ShelverAnimations.STRIDE.bake(root);
                parts = root.createPartLookup();
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                long now = (long) (s.age * 50);
                if (mood(s) == MoltenCalf.DANCES || mood(s) == MoltenCalf.LEAVES) stride.apply(now % 1600, 0.8f);
                else idle.apply(now % 3600, 1);
                // The gold's in front of the word on its brow, and there's none to be read in here.
                parts.apply("word").visible = parts.apply("letter").visible = false;
                if (mood(s) != MoltenCalf.DANCES) return;
                // Both arms up, round the pole.
                parts.apply("arm_left").xRot = parts.apply("arm_right").xRot = -2.5f;
                parts.apply("arm_left").zRot = -0.5f;
                parts.apply("arm_right").zRot = 0.5f;
            }
        }

        private final Small small;
        private final Big big;

        Dancers(EntityRendererProvider.Context context) {
            small = new Small(context.bakeLayer(SMALL));
            big = new Big(context.bakeLayer(BIG));
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.MOLTEN_CALF.get()) return false;
            boolean bears = s.kind.equals("bearer");
            if (!bears && !s.kind.equals("filer")) return false;
            int mood = mood(s);
            pose.pushPose();
            if (mood == MoltenCalf.DANCES) pose.translate(0, hops(s), 0);
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            if (mood == MoltenCalf.DANCES) pose.rotate(Axis.ZP.rotationDegrees(leans(s)));
            if (mood == MoltenCalf.LIES) {
                // On its face.
                float t = Math.min(1, s.since / 10);
                pose.rotate(Axis.XP.rotationDegrees(-86 * t * t));
                pose.translate(0, 0, -0.18 * t);
            } else if (bears && mood == MoltenCalf.SITS) {
                pose.rotate(Axis.XP.rotationDegrees(-24 * Math.min(1, s.since / 8)));
                pose.translate(0, -0.7 * Math.min(1, s.since / 8), 0);
            }
            pose.pushPose();
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.501f, 0);
            if (bears) collector.submitModel(big, s, pose, big.renderType(BIG_SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            else collector.submitModel(small, s, pose, small.renderType(SMALL_SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            if (bears && (s.state & 16) == 0) {
                Rig r = new Rig();
                r.move(0, mood == MoltenCalf.DANCES ? 1.2 : 0.7, mood == MoltenCalf.DANCES ? -0.75 : -0.9);
                if (mood == MoltenCalf.SITS) r.lean(18);
                standard(r, set(s));
                r.submit(pose, collector, 0xF000F0, false);
            }
            pose.popPose();
            return true;
        }
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(Dancers.SMALL, FilerModel::createBodyLayer);
        event.registerLayerDefinition(Dancers.BIG, ShelverModel::createBodyLayer);
    }

    /** A pole with a hoof, a horn or a flame on it, all of gold. */
    private static void standard(Rig r, int which) {
        r.stand("gold_block", 0.13, 3.1, 0.13).move(0, 3.1, 0);
        switch (which) {
            case MoltenCalf.LEGS -> {
                r.stand("gold_block", 0.34, 0.5, 0.34);
                for (int k = -1; k <= 1; k += 2) r.push().move(k * 0.24, 0.42, 0).lean(k * 8).stand("gold_block", 0.4, 0.7, 0.62).pop();
            }
            case MoltenCalf.HEAD -> {
                r.stand("gold_block", 0.5, 0.3, 0.4);
                for (int k = -1; k <= 1; k += 2) {
                    r.push().move(k * 0.24, 0.15, 0).lean(k * 62).stand("gold_block", 0.28, 0.6, 0.28).move(0, 0.55, 0).lean(k * -52).stand("gold_block", 0.22, 0.55, 0.22).move(0, 0.5, 0).lean(k * -22).stand("gold_block", 0.13, 0.4, 0.13).pop();
                }
            }
            default -> {
                r.bright(true).stand("gold_block", 0.42, 0.22, 0.42);
                for (int k = 0; k < 4; k++) r.push().turn(90 * k + 45).move(0, 0.2, 0.16).nod(-14).stand("shroomlight", 0.26, 0.55, 0.12).move(0, 0.5, 0).nod(28).stand("shroomlight", 0.16, 0.42, 0.1).pop();
                r.push().move(0, 0.2, 0).stand("shroomlight", 0.22, 0.95, 0.22).pop();
                r.plain();
            }
        }
    }

    // ---- The rest of it ----

    /** A millstone on its edge, its axle along z. */
    private static void stone(Rig r) {
        for (int k = 0; k < 8; k++) r.push().lean(22.5f * k).round("smooth_basalt", 0.68, 3.3, 1.05).pop();
        r.round("gold_block", 0.5, 0.5, 1.2);
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "mill" -> {
                float t = Math.min(1, s.since / 16), down = s.state == 1 ? t * t : 0;
                double y = Mth.lerp(down, 6.7, 1.65);
                if (s.boss == null || s.boss.horizontalDistance() > 5) r.stand("stripped_dark_oak_log", 0.5, 7.4, 0.5);
                r.move(0, y, 0);
                r.box("stripped_dark_oak_log", -0.24, -0.24, -9, 0.24, 0.24, MoltenCalf.BEAM + 0.7).round("iron_block", 1, 0.7, 1);
                for (int k = -1; k <= 1; k += 2) {
                    r.push().move(0, 0, k * MoltenCalf.TRACK);
                    // They roll as they go round.
                    if (s.state == 1) r.lean(-s.yaw * (float) (MoltenCalf.TRACK / 1.65) * k);
                    stone(r);
                    r.pop();
                }
            }
            case "chock" -> {
                r.push().move(0, 0, 0).nod(-20).stand("dark_oak_planks", 0.9, 1.1, 0.5).pop();
                r.push().move(0, 0.9, 0).stand("iron_chain", 0.4, 5.6, 0.4).pop();
            }
            case "handle" -> r.stand("gold_block", 0.3, 1.9, 0.3);
            case "dish" -> {
                r.stand("gold_block", 0.5, 0.35, 0.5).move(0, 0.35, 0);
                r.stand("gold_block", 1.3, 0.12, 1.3);
                for (int k = 0; k < 4; k++) r.push().turn(90 * k).move(0, 0.12, 0.62).stand("gold_block", 1.3, 0.16, 0.1).pop();
                if (s.state < 2) r.bright(true).move(0, 0.12, 0).stand(s.state == 1 ? "shroomlight" : "raw_gold_block", 1.1, 0.08, 1.1).plain();
            }
            case "standard" -> {
                r.move(0, 0.2, 0);
                if (s.flying) r.nod(90);
                else r.nod(-78);
                r.move(0, -1.6, 0);
                standard(r, MoltenCalf.HEAD);
            }
            case "stone" -> r.move(0, 0.8, 0).turn(s.age * 7).nod(s.age * 5).round("deepslate_tiles", 1.5, 1.4, 1.5).turn(45).round("deepslate_bricks", 1.2, 1.7, 1.2);
            case "glob" -> {
                r.bright(true);
                if (s.state == 0) r.move(0, 0.3, 0).turn(s.age * 20).round("shroomlight", 0.8, 0.8, 0.8).turn(45).round("gold_block", 0.7, 0.95, 0.7);
                else for (int k = 0; k < 6; k++) r.push().turn(60 * k).move(0, 0.02 + k * 0.004, 0.75).stand(k % 2 == 0 ? "gold_block" : "shroomlight", 1.35, 0.05, 1.5).pop();
                r.plain();
            }
            default -> {}
        }
    }
}
