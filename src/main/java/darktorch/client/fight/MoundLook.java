package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.abyss.CoveredBlock;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/** Things under a cloth ({@link CoveredBlock}): the same mound that the Coverer hides beneath, lying still. */
public final class MoundLook implements BlockEntityRenderer<CoveredBlock.Under, MoundLook.State> {
    public static final class State extends BlockEntityRenderState {
        boolean black;
        final FightRenderers.PropState mound = new FightRenderers.PropState();
    }

    private final CovererBody.Mounds.Mound model;

    public MoundLook(BlockEntityRendererProvider.Context context) {
        model = new CovererBody.Mounds.Mound(context.entityModelSet().bakeLayer(CovererBody.LOOK.layer));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CoveredBlock.Under it, State state, float partial, net.minecraft.world.phys.Vec3 camera, net.minecraft.client.renderer.feature.ModelFeatureRenderer.@org.jspecify.annotations.Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(it, state, partial, camera, breaking);
        state.black = it.getBlockState().getValue(CoveredBlock.CLOTH) == CoveredBlock.Cloth.BLACK;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        // The Pall has a model of its own.
        if (!state.black) return;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        // The size of a chest or a headstone, and not of whoever hides under the Coverer's.
        pose.scale(0.62f, 0.78f, 0.62f);
        // No two lie quite the same way.
        long turn = net.minecraft.util.Mth.getSeed(state.blockPos) >>> 16 & 3;
        CovererBody.mound(model, state.mound, pose, collector, 90 * turn, 1, 0, state.lightCoords);
        pose.popPose();
    }
}
