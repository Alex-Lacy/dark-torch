package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.ArgusAnimations;
import darktorch.client.ArgusModel;
import darktorch.client.GreatBeetleAnimations;
import darktorch.fight.Argus;
import darktorch.fight.Argus.Act;
import darktorch.fight.Argus.Side;
import darktorch.fight.FightMobs;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Argus, with as many of his eyes open as are, and his herd. */
final class ArgusBody {
    private ArgusBody() {}

    /** Where the eyes of each side of him are, in the order they shut: his hands go first, and his face last. */
    private static final String[][] EYES = new String[5][];

    static {
        EYES[Side.BACK.ordinal()] = new String[] {"eyes_back", "eyes_back_chest", "eyes_back_neck", "eyes_back_arm_left", "eyes_back_arm_right", "eyes_back_fore_left", "eyes_back_fore_right"};
        EYES[Side.FRONT.ordinal()] = new String[] {"eyes_front", "eyes_front_chest", "eyes_front_neck", "eyes_front_arm_left", "eyes_front_arm_right", "eyes_front_fore_left", "eyes_front_fore_right"};
        EYES[Side.LEFT.ordinal()] = new String[] {"eyes_left", "eyes_left_chest", "eyes_left_arm_left", "eyes_left_neck", "eyes_left_fore_left"};
        EYES[Side.RIGHT.ordinal()] = new String[] {"eyes_right", "eyes_right_chest", "eyes_right_arm_right", "eyes_right_neck", "eyes_right_fore_right"};
        EYES[Side.CROWN.ordinal()] = new String[] {"eyes_crown", "eyes_crown_arm_left", "eyes_crown_arm_right"};
    }

    static final Played.Look<Argus> LOOK = new Played.Look<Argus>("binah/argus", ArgusModel::createBodyLayer).sized(1.05, 1.3)
            .stands(ArgusAnimations.IDLE, ArgusAnimations.MOVE, 1).strides(2.4).hips("body", "chest")
            .on(Act.CROOKS, s -> s.more[5] == Side.BACK.ordinal(), ArgusAnimations.CROOK_BACK, Argus.CROOK, 1.22).on(Act.CROOKS, s -> s.more[5] == Side.FRONT.ordinal(), ArgusAnimations.CROOK, Argus.CROOK, 1.22).on(Act.CROOKS, ArgusAnimations.CROOK_SIDE, Argus.CROOK, 1.08)
            .on(Act.LEANS, ArgusAnimations.CROOK, 1, 1.34, 24, 1.6).on(Act.REGARDS, ArgusAnimations.REGARD, 12, 0.9, 24, 1.5, Argus.REGARD, 2.1).on(Act.DRIVES, s -> s.last == null || s.age < Argus.DRIVE + Argus.FOLLOWS, ArgusAnimations.DRIVE, 10, 0.62, Argus.DRIVE, 1.2)
            .on(Act.HUSHES, ArgusAnimations.SILENCE).on(Act.CLAPS, ArgusAnimations.DRIVE, Argus.CLAP - 8, 0.8, Argus.CLAP, 1.2).on(Act.NODS, s -> s.age < 28, ArgusAnimations.NOD).on(Act.NODS, ArgusAnimations.SLEEP)
            .on(Act.SLEEPS, ArgusAnimations.SLEEP).on(Act.ENDS, ArgusAnimations.DEATH, 24, 0.6, 60, 1.5, Argus.END - 30, 3)
            .reads((e, s) -> {
                for (Side side : Side.values()) s.more[side.ordinal()] = e.open(side);
                s.more[5] = e.aimed().ordinal();
            })
            .shape((p, s) -> {
                for (int k = 0; k < 5; k++) {
                    String[] all = EYES[k];
                    // A side that's gone blind has none left open at all.
                    int left = Mth.ceil((s.more[k] - Argus.BLIND) / (Argus.EYES - Argus.BLIND) * all.length);
                    for (int n = 0; n < all.length; n++) p.apply(all[n]).visible = n < left;
                }
            });

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "ball" -> r.move(0, 0.75, 0).nod(s.state == 1 ? s.age * 34 : s.flying ? -s.age * 9 : 0).round("darktorch:abyss/star_dust", 1.06, 1.06, 1.06).turn(45).round("darktorch:abyss/starry_sagestone", 1, 1, 1).nod(45).round("darktorch:abyss/star_dust", 1.02, 1.02, 1.02);
            case "stare" -> {
                if (s.tied != null) eye(r.turn(s.yaw).move(s.tied.x, s.tied.y + 1.2, s.tied.z).turn(s.age * 3), s.age);
            }
            default -> {}
        }
    }

    /** One of his, somewhere else. */
    private static void eye(Rig r, float age) {
        float lid = (age % 60) < 4 ? 0.2f : 1;
        r.size(1, lid, 1).round("bone_block_side", 0.34, 0.24, 0.3).bright(true);
        for (int k = 0; k < 2; k++) r.push().turn(180 * k).box("gold_block", -0.08, -0.08, 0.14, 0.08, 0.08, 0.17).box("black_concrete", -0.03, -0.07, 0.16, 0.03, 0.07, 0.185).pop();
        r.plain();
    }

    /** One of the herd: the Great Beetle's kind, at the size they mostly come in. */
    static final class Herd {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/chokmah/great_beetle.png");

        private static final class One extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation idle, runs;

            One(ModelPart root) {
                super(root);
                idle = GreatBeetleAnimations.IDLE.bake(root);
                runs = GreatBeetleAnimations.MOVE.bake(root);
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                boolean busy = s.flying || s.kind.equals("cling");
                (busy ? runs : idle).apply((long) ((s.age + s.yaw) / 20 % (busy ? GreatBeetleAnimations.MOVE : GreatBeetleAnimations.IDLE).lengthInSeconds() * 1000), 1);
            }
        }

        private final One one;

        Herd(EntityRendererProvider.Context context) {
            one = new One(context.bakeLayer(BeetleBody.LOOK.layer));
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.ARGUS.get()) return false;
            boolean stands = s.kind.equals("beetle"), clings = s.kind.equals("cling");
            if (!stands && !clings && !s.kind.equals("leaps")) return false;
            float size = stands ? 0.62f : 0.4f;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            if (clings) {
                // Head up, holding on.
                pose.translate(0, 0.1, 0.55);
                pose.rotate(Axis.XP.rotationDegrees(80));
            }
            pose.scale(-size, -size, size);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(one, s, pose, one.renderType(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            if (stands && s.state == 1) {
                Rig r = new Rig();
                eye(r.turn(-s.yaw).move(0, 1.05, 0.1).nod(-90), s.age);
                r.submit(pose, collector, s.lightCoords, false);
            }
            return true;
        }
    }
}
