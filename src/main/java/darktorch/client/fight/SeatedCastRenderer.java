package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.fight.SeatedCast;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

/** Whoever it is as they'd sit, in ash, with what they looked like just showing through it. */
final class SeatedCastRenderer extends EntityRenderer<SeatedCast, SeatedCastRenderer.State> {
    private static final Identifier ASH = DarkTorchMod.id("textures/entity/keter/seated_cast.png");
    private final HumanoidModel<State> wide, slim;
    private final EntityRendererProvider.Context context;

    /** Not a player's own render state, which the game would draw as a player. */
    static final class State extends HumanoidRenderState {
        PlayerSkin skin = DefaultPlayerSkin.getDefaultSkin();
    }

    SeatedCastRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
        wide = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER));
        slim = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SeatedCast e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.skin = context.getPlayerSkinRenderCache().getOrDefault(e.profile()).playerSkin();
        s.bodyRot = e.getYRot(partial);
        s.isPassenger = true;
        // Its head has sunk a little.
        s.xRot = 14;
        // Still, and not breathing.
        s.ageInTicks = 0;
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        HumanoidModel<State> model = s.skin.model() == PlayerModelType.SLIM ? slim : wide;
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(180 - s.bodyRot));
        pose.scale(-0.9375f, -0.9375f, 0.9375f);
        // Down so that what it sits on is under it, and not its feet.
        pose.translate(0, -1.501f + 0.62f, 0);
        collector.submitModel(model, s, pose, RenderTypes.entityCutout(ASH), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
        collector.order(1).submitModel(model, s, pose, RenderTypes.entityTranslucent(s.skin.body().texturePath()), s.lightCoords, OverlayTexture.NO_OVERLAY, 0x38B8B0A6, null, s.outlineColor);
        pose.popPose();
        super.submit(s, pose, collector, camera);
    }
}
