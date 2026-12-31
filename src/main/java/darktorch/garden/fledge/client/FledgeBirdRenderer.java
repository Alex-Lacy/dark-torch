package darktorch.garden.fledge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.garden.fledge.Act;
import darktorch.garden.fledge.FledgeBird;
import net.minecraft.client.model.animal.parrot.ParrotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.parrot.Parrot;

/** Draws a {@link FledgeBird}, tipped the way it flies. */
// stand-in renderer for the first-hour test; real model replaces it
final class FledgeBirdRenderer extends MobRenderer<FledgeBird, FledgeBirdRenderer.State, ParrotModel> {
    /** Wingbeats: how fast (radians a tick), and how wide (radians). */
    private static final float BEAT = 1.1f, SPREAD = 0.9f;
    /** The height it tips about (blocks). */
    private static final float MIDDLE = 0.3f;

    static final class State extends ParrotRenderState {
        float tip;
    }

    FledgeBirdRenderer(EntityRendererProvider.Context context) {
        super(context, new ParrotModel(context.bakeLayer(ModelLayers.PARROT)), 0.3f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return ParrotRenderer.getVariantTexture(Parrot.Variant.GRAY);
    }

    @Override
    public void extractRenderState(FledgeBird bird, State state, float partial) {
        super.extractRenderState(bird, state, partial);
        boolean flies = bird.act() == Act.FLY_IN || bird.act() == Act.CLIMB;
        state.pose = flies ? ParrotModel.Pose.FLYING : ParrotModel.Pose.STANDING;
        state.flapAngle = flies ? (Mth.sin(state.ageInTicks * BEAT) + 1) * SPREAD : 0;
        // All of it tips, not its head alone.
        state.tip = state.xRot;
        state.xRot = 0;
        state.walkAnimationSpeed = 0;
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float bodyRot, float scale) {
        super.setupRotations(state, pose, bodyRot, scale);
        pose.translate(0, MIDDLE, 0);
        pose.rotateDegrees(Axis.XP, -state.tip);
        pose.translate(0, -MIDDLE, 0);
    }
}
