package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.RavenRuffModel;
import darktorch.client.UnkindRavenAnimations;
import darktorch.client.UnkindRavenModel;
import darktorch.fight.FightMobs;
import darktorch.fight.Unkindness;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Unkindness: its birds, and the black feathers at the neck of whatever it's wearing. */
final class FlockBody {
    private FlockBody() {}

    private static final ModelLayerLocation BIRD = new ModelLayerLocation(DarkTorchMod.id("fight/unkind_raven"), "main"), RUFF = new ModelLayerLocation(DarkTorchMod.id("fight/raven_ruff"), "main");

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BIRD, UnkindRavenModel::createBodyLayer);
        event.registerLayerDefinition(RUFF, RavenRuffModel::createBodyLayer);
    }

    private static Identifier skin(String of) {
        return DarkTorchMod.id("textures/entity/netzach/" + of + ".png");
    }

    private static final class State extends LivingEntityRenderState {
        int does;
        float since;
        boolean tall;
    }

    private static final class Bird extends UnkindRavenModel {
        private final KeyframeAnimation move, stoop, carry, cling, death;

        Bird(ModelPart root) {
            super(root);
            move = UnkindRavenAnimations.MOVE.bake(root);
            stoop = UnkindRavenAnimations.STOOP.bake(root);
            carry = UnkindRavenAnimations.CARRY.bake(root);
            cling = UnkindRavenAnimations.CLING.bake(root);
            death = UnkindRavenAnimations.DEATH.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof State s)) return;
            long now = (long) (s.ageInTicks * 50), since = (long) (s.since * 50);
            switch (s.does) {
                case Unkindness.DIVES -> stoop.apply(since, 1);
                case Unkindness.HOLDS -> carry.apply(now, 1);
                case Unkindness.CLINGS -> cling.apply(now, 1);
                case Unkindness.DIES -> death.apply(since, 1);
                default -> move.apply(now, 1);
            }
        }
    }

    private static final class Ruff extends RavenRuffModel {
        private final ModelPart collar;

        Ruff(ModelPart root) {
            super(root);
            collar = root.getChild("body").getChild("collar");
            // Whose arms these would be on, and where they're held, is anybody's guess.
            root.getChild("body").getChild("cuff_left").visible = false;
            root.getChild("body").getChild("cuff_right").visible = false;
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            collar.xScale = collar.zScale = state instanceof State s && s.tall ? 0.8f : 1;
        }
    }

    static final class Birds {
        private final Bird bird;
        private final Ruff ruff;

        Birds(EntityRendererProvider.Context context) {
            bird = new Bird(context.bakeLayer(BIRD));
            ruff = new Ruff(context.bakeLayer(RUFF));
        }

        boolean draws(FightRenderers.PropState p, PoseStack pose, SubmitNodeCollector collector) {
            if (p.owner != FightMobs.UNKINDNESS.get()) return false;
            State s = new State();
            // No two of them beat together.
            s.ageInTicks = p.age + p.seed % 20;
            s.since = p.since;
            s.does = p.state;
            s.lightCoords = p.lightCoords;
            pose.pushPose();
            if (p.kind.equals("bird")) {
                pose.rotate(Axis.YP.rotationDegrees(180 - p.yaw));
                pose.scale(-1, -1, 1);
                pose.translate(0, -1.5f, 0);
                model(bird, s, pose, collector, p, "unkind_raven");
            } else {
                float high = (p.state & 127) / 16f, wide = (p.state >> 7 & 63) / 16f;
                s.tall = (p.state >> 13 & 1) != 0;
                if (p.tied != null) pose.translate(p.tied.x, p.tied.y - 0.2, p.tied.z);
                pose.rotate(Axis.YP.rotationDegrees(180 - p.yaw));
                // It was made for something as tall as a person, with its collar a block and a half up.
                float size = s.tall ? high / 1.95f : wide / 1.1f, neck = s.tall ? 0 : high * 0.72f - 1.5f * size;
                pose.translate(0, neck, 0);
                pose.scale(-size, -size, size);
                pose.translate(0, -1.5f, 0);
                model(ruff, s, pose, collector, p, "raven_ruff");
            }
            pose.popPose();
            return true;
        }

        private static void model(EntityModel<LivingEntityRenderState> of, State s, PoseStack pose, SubmitNodeCollector collector, FightRenderers.PropState p, String skin) {
            collector.submitModel(of, s, pose, of.renderType(skin(skin)), p.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, p.outlineColor);
            if (s.does != Unkindness.DIES) collector.order(1).submitModel(of, s, pose, RenderTypes.eyes(skin(skin + "_glow")), p.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, p.outlineColor);
        }
    }
}
