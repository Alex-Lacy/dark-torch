package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.StoneDaughterAnimations;
import darktorch.client.StoneDaughterModel;
import darktorch.client.StoneSonAnimations;
import darktorch.client.StoneSonModel;
import java.util.List;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Weeping Mother's children, each caught at what it was doing. */
final class Statues {
    private static final ModelLayerLocation SON = new ModelLayerLocation(DarkTorchMod.id("stone_son"), "main"), DAUGHTER = new ModelLayerLocation(DarkTorchMod.id("stone_daughter"), "main");
    private static final AnimationDefinition[] SONS = {StoneSonAnimations.RUN, StoneSonAnimations.SHIELD, StoneSonAnimations.CALL, StoneSonAnimations.FALLEN};
    private static final AnimationDefinition[] DAUGHTERS = {StoneDaughterAnimations.RUN, StoneDaughterAnimations.CALL, StoneDaughterAnimations.SHIELD, StoneDaughterAnimations.FALLEN};

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SON, StoneSonModel::createBodyLayer);
        event.registerLayerDefinition(DAUGHTER, StoneDaughterModel::createBodyLayer);
    }

    private static final class Child extends EntityModel<FightRenderers.PropState> {
        private final KeyframeAnimation[] stands;
        private final KeyframeAnimation carried;
        private final List<ModelPart> struck;

        Child(ModelPart root, AnimationDefinition[] stands, AnimationDefinition carried) {
            super(root);
            this.stands = java.util.Arrays.stream(stands).map(a -> a.bake(root)).toArray(KeyframeAnimation[]::new);
            this.carried = carried.bake(root);
            var parts = root.createPartLookup();
            struck = List.of(parts.apply("cracks"), parts.apply("cracks_head"), parts.apply("shaft"));
        }

        @Override
        public void setupAnim(FightRenderers.PropState s) {
            super.setupAnim(s);
            ((s.state & 32) != 0 ? carried : stands[(s.state & 15) % stands.length]).apply(0, 1);
            // An arrow in it, and what that did. Every pose hides them by making them too small to see.
            if ((s.state & 16) != 0) for (ModelPart p : struck) p.xScale = p.yScale = p.zScale = 1;
        }
    }

    private final Child son, daughter;

    Statues(EntityRendererProvider.Context context) {
        son = new Child(context.bakeLayer(SON), SONS, StoneSonAnimations.CARRIED);
        daughter = new Child(context.bakeLayer(DAUGHTER), DAUGHTERS, StoneDaughterAnimations.CARRIED);
    }

    private static final Identifier SONS_SKIN = DarkTorchMod.id("textures/entity/binah/stone_son.png"), DAUGHTERS_SKIN = DarkTorchMod.id("textures/entity/binah/stone_daughter.png");

    /** Whether this was one of them. The youngest is hers too, and smaller. */
    boolean draws(FightRenderers.PropState s, PoseStack pose, SubmitNodeCollector collector) {
        if (!s.kind.equals("child")) return false;
        int k = s.state & 15;
        Child of = k < 7 ? son : daughter;
        float size = k == 13 ? 0.7f : 1;
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
        pose.scale(-size, -size, size);
        pose.translate(0, -1.501f, 0);
        // One mended with gold is a little warmer for it.
        collector.submitModel(of, s, pose, of.renderType(k < 7 ? SONS_SKIN : DAUGHTERS_SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, (s.state & 64) != 0 ? 0xFFF0DCB0 : -1, null, s.outlineColor);
        pose.popPose();
        // The gold it was mended with is still blocks.
        if ((s.state & 64) != 0) {
            Rig r = new Rig();
            r.turn(-s.yaw);
            Bowl.mended(r);
            r.submit(pose, collector, s.lightCoords, false);
        }
        return true;
    }
}
