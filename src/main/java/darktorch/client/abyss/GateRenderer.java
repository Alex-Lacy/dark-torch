package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import darktorch.DarkTorchMod;
import darktorch.abyss.GateBlock;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/** The opening in a gate: a hole with Keter's lights hanging in it at many depths, so that it reads as a very long way down. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GateRenderer implements BlockEntityRenderer<GateBlock.Opening, BlockEntityRenderState> {
    private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.END_PORTAL_SNIPPET).withLocation(DarkTorchMod.id("pipeline/abyss_gate"))
            .withFragmentShader(DarkTorchMod.id("core/abyss_gate")).build();
    // The shader draws its own lights; the two textures are only there because the shared layout asks for them.
    private static final RenderType GATE = RenderType.create("darktorch_abyss_gate", RenderSetup.builder(PIPELINE)
            .withTexture("Sampler0", AbstractEndPortalRenderer.END_SKY_LOCATION).withTexture("Sampler1", AbstractEndPortalRenderer.END_PORTAL_LOCATION).createRenderSetup());
    /** How high the opening lies in its block: a little below the top of the ring. */
    private static final float HEIGHT = 0.7f;

    @SubscribeEvent
    public static void pipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(PIPELINE);
    }

    @Override
    public BlockEntityRenderState createRenderState() {
        return new BlockEntityRenderState();
    }

    @Override
    public void submit(BlockEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        collector.submitCustomGeometry(pose, GATE, (p, v) -> {
            v.addVertex(p, 0, HEIGHT, 0);
            v.addVertex(p, 0, HEIGHT, 1);
            v.addVertex(p, 1, HEIGHT, 1);
            v.addVertex(p, 1, HEIGHT, 0);
        });
    }
}
