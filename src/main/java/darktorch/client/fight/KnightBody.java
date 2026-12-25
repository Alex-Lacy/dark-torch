package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.NagAnimations;
import darktorch.client.NagModel;
import darktorch.client.WhiteKnightAnimations;
import darktorch.client.WhiteKnightModel;
import darktorch.fight.FightMobs;
import darktorch.fight.Nag;
import darktorch.fight.WhiteKnight;
import darktorch.fight.WhiteKnight.Act;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Knight of the White Moon on his horse, and the nag his challenger is given. */
final class KnightBody {
    private KnightBody() {}

    static final Played.Look<WhiteKnight> LOOK = new Played.Look<WhiteKnight>("yesod/white_knight", WhiteKnightModel::createBodyLayer).sized(1, 1.2)
            .stands(WhiteKnightAnimations.IDLE, WhiteKnightAnimations.WALK, 1).dies(WhiteKnightAnimations.FALL, 60)
            .on(Act.SITS, WhiteKnightAnimations.IDLE).on(Act.WAITS, WhiteKnightAnimations.IDLE).on(Act.FOUL, WhiteKnightAnimations.IDLE)
            .on(Act.SALUTES, WhiteKnightAnimations.SALUTE).on(Act.GOES, WhiteKnightAnimations.WALK)
            .on(Act.RUNS, WhiteKnightAnimations.RIDE_RAISED).on(Act.RAISED, WhiteKnightAnimations.RIDE_RAISED).on(Act.LEFT, WhiteKnightAnimations.RIDE_LEFT).on(Act.ACROSS, WhiteKnightAnimations.RIDE_ACROSS)
            .on(Act.STRUCK, WhiteKnightAnimations.STRUCK).on(Act.FALLS, WhiteKnightAnimations.FALL).on(Act.BOWS, WhiteKnightAnimations.BOW)
            .on(Act.LEAVES, s -> s.age < 40, WhiteKnightAnimations.SALUTE).on(Act.LEAVES, WhiteKnightAnimations.WALK);

    /** The spare lance, stood up beside the nag. */
    static void prop(Rig r, FightRenderers.PropState s) {
        if (!s.kind.equals("lance")) return;
        r.push().lean(7);
        r.tint(0xFFE6E2D8).stand("stripped_pale_oak_log", 0.12, 2.6, 0.12);
        r.push().move(0, 2.6, 0).tint(0xFFB9BEC8).stand("iron_block", 0.09, 0.34, 0.09).pop();
        r.push().move(0, 0.6, 0).tint(0xFF9AA0AC).stand("iron_block", 0.34, 0.1, 0.34).pop();
        r.pop();
    }

    private static final ModelLayerLocation NAG = new ModelLayerLocation(DarkTorchMod.id("knight_nag"), "main");

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(NAG, NagModel::createBodyLayer);
    }

    static final class Mount {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/yesod/nag.png");

        private static final class Body extends EntityModel<FightRenderers.PropState> {
            private final KeyframeAnimation idle, walk, run;

            Body(ModelPart root) {
                super(root);
                idle = NagAnimations.IDLE.bake(root);
                walk = NagAnimations.WALK.bake(root);
                run = NagAnimations.RUN.bake(root);
            }

            @Override
            public void setupAnim(FightRenderers.PropState s) {
                super.setupAnim(s);
                float in = Math.min(1, s.since / 4);
                var what = s.state == Nag.RUNS ? NagAnimations.RUN : s.state == Nag.WALKS ? NagAnimations.WALK : NagAnimations.IDLE;
                (s.state == Nag.RUNS ? run : s.state == Nag.WALKS ? walk : idle).apply((long) (s.age / 20 % what.lengthInSeconds() * 1000), in);
            }
        }

        private final Body body;

        Mount(EntityRendererProvider.Context context) {
            body = new Body(context.bakeLayer(NAG));
        }

        boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
            if (s.owner != FightMobs.WHITE_KNIGHT.get() || !s.kind.equals("nag")) return false;
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            pose.scale(-0.92f, -0.92f, 0.92f);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(body, s, pose, body.renderType(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.popPose();
            return true;
        }
    }
}
