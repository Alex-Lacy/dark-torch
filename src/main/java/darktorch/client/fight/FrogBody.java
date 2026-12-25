package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.DewFrogAnimations;
import darktorch.client.DewFrogModel;
import darktorch.client.FrogKingAnimations;
import darktorch.client.FrogKingModel;
import darktorch.fight.FightMobs;
import darktorch.fight.FrogKing;
import darktorch.fight.FrogKing.Act;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Frog King, made at half his size, and every other frog there. */
final class FrogBody {
    private FrogBody() {}

    static final Played.Look<FrogKing> LOOK = new Played.Look<FrogKing>("chesed/frog_king", FrogKingModel::createBodyLayer).sized(2, 3)
            .stands(FrogKingAnimations.IDLE, FrogKingAnimations.IDLE, 1)
            .on(Act.TONGUE, FrogKingAnimations.TONGUE, FrogKing.LICK, 0.95).on(Act.STUCK, FrogKingAnimations.STUCK).on(Act.FLYCATCH, FrogKingAnimations.FLYCATCH, FrogKing.LICK, 0.96).on(Act.CROAK, FrogKingAnimations.CROAK)
            .on(Act.PLUNGE, FrogKingAnimations.PLUNGE).on(Act.SULKS, FrogKingAnimations.SULK).on(Act.BURSTS, FrogKingAnimations.LEAP, FrogKing.COMES, 0.8, FrogKing.BURST, 1.5, FrogKing.BURST + 3, 1.62)
            .on(Act.TAKES, FrogKingAnimations.GULP, 6, 0.9, 34, 1, 37, 1.12).on(Act.HOME, FrogKingAnimations.LEAP, FrogKing.OFF, 0.72, FrogKing.LEAP, 1.6).on(Act.LEAPS, FrogKingAnimations.LEAP, FrogKing.OFF, 0.72, FrogKing.LEAP, 1.6)
            .on(Act.HOPS, FrogKingAnimations.MOVE, 1, 0.3, FrogKing.HOP, 1.08, FrogKing.HOP + 1, 0.3, FrogKing.HOP * 2, 1.08, FrogKing.HOP * 2 + 1, 0.3, FrogKing.HOP * 3, 1.08, FrogKing.HOP * 3 + 6, 1.39, 1000, 1.399)
            .on(Act.GULPS, FrogKingAnimations.GULP, FrogKing.GULP, 1.1).on(Act.CHANGES, FrogKingAnimations.CHANGE, 26, 1.3).on(Act.ENDS, FrogKingAnimations.DEATH)
            .reads((e, s) -> s.isInvisible |= s.is(Act.BURSTS) && s.age < FrogKing.COMES + 2)
            .shape((p, s) -> {
                // It lifts him as far as the fight does already, and the fight says where he is.
                if (s.is(Act.LEAPS) || s.is(Act.HOME) || s.is(Act.HOPS)) p.apply("body").y = 24;
            });

    /** The rest of them. */
    static final class Small {
        private static final ModelLayerLocation FROG = new ModelLayerLocation(DarkTorchMod.id("fight/pool_frog"), "main");
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/chesed/dew_frog.png");

        private static final class Frog extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation idle, hop;

            Frog(ModelPart root) {
                super(root);
                idle = DewFrogAnimations.IDLE.bake(root);
                hop = DewFrogAnimations.HOP.bake(root);
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                if (s.flying) hop.apply((long) (s.age * 60) % 700, 1);
                else idle.apply((long) (s.age * 50) % 5000, 1);
            }
        }

        private final Frog frog;

        Small(EntityRendererProvider.Context context) {
            frog = new Frog(context.bakeLayer(FROG));
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.FROG_KING.get() || !s.kind.equals("frog")) return false;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-1.2f, -1.2f, 1.2f);
            pose.translate(0, -1.501f, 0);
            // The ones after you are darker, and wet from him.
            collector.submitModel(frog, s, pose, frog.renderType(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, s.state == 1 ? 0xFFA8B890 : -1, null, s.outlineColor);
            pose.popPose();
            return true;
        }
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(Small.FROG, DewFrogModel::createBodyLayer);
    }
}
