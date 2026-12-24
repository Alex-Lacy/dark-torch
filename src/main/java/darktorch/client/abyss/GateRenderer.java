package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.abyss.GateBlock;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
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
    // Packs can't run that shader and would leave the gate out, so for them the lights are shapes: see lights().
    private static final RenderPipeline LIGHTS_PIPELINE = Shaders.plain("abyss_gate_lights").build();
    private static final RenderType LIGHTS = Shaders.type("darktorch_abyss_gate_lights", LIGHTS_PIPELINE);
    private static final int LAYERS = 8;
    /** How high the opening lies in its block: a little below the top of the ring. */
    private static final float HEIGHT = 0.7f;

    @SubscribeEvent
    public static void pipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(PIPELINE);
        event.registerPipeline(LIGHTS_PIPELINE);
        Shaders.glowing(LIGHTS_PIPELINE);
    }

    @Override
    public BlockEntityRenderState createRenderState() {
        return new BlockEntityRenderState();
    }

    @Override
    public void submit(BlockEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (Shaders.on()) {
            collector.submitCustomGeometry(pose, RenderTypes.entityCutout(Shaders.WHITE), (p, v) -> square(p, v, 0, 0, 1, 1, HEIGHT, 0xFF030305));
            Vec3 eye = camera.pos;
            int x = state.blockPos.getX(), z = state.blockPos.getZ();
            double above = eye.y - state.blockPos.getY() - HEIGHT;
            if (above > 0) collector.submitCustomGeometry(pose, LIGHTS, (p, v) -> lights(p, v, x, z, eye.x, eye.z, Math.max(above, 0.5)));
            return;
        }
        collector.submitCustomGeometry(pose, GATE, (p, v) -> {
            v.addVertex(p, 0, HEIGHT, 0);
            v.addVertex(p, 0, HEIGHT, 1);
            v.addVertex(p, 1, HEIGHT, 1);
            v.addVertex(p, 1, HEIGHT, 0);
        });
    }

    /**
     * Square motes on sheets at many depths below the opening, each drawn where the eye's line to it crosses the opening,
     * so that they slide past one another as real depth would. A mote is cut at the block's edge; the next block draws the rest.
     */
    private static void lights(PoseStack.Pose p, VertexConsumer v, int x, int z, double eyeX, double eyeZ, double above) {
        double seconds = Util.getMillis() / 1000.0;
        for (int layer = LAYERS - 1; layer >= 0; layer--) {
            double depth = 0.6 * Math.pow(1.5, layer), cell = 0.5 + 0.35 * depth, spread = (above + depth) / above;
            double drift = seconds * 0.35 / (3 + layer) * cell;
            int fromX = Mth.floor((eyeX + (x - eyeX) * spread) / cell), toX = Mth.floor((eyeX + (x + 1 - eyeX) * spread) / cell);
            int fromZ = Mth.floor((eyeZ + (z - eyeZ) * spread + drift) / cell), toZ = Mth.floor((eyeZ + (z + 1 - eyeZ) * spread + drift) / cell);
            for (int i = fromX; i <= toX; i++) for (int j = fromZ; j <= toZ; j++) {
                float pick = hash(i, j, layer);
                if (pick > 0.34f) continue;
                double half = (0.05 + 0.09 * hash(i, j, layer + 37)) * cell;
                double midX = (i + 0.25 + 0.5 * hash(i, j, layer + 11)) * cell, midZ = (j + 0.25 + 0.5 * hash(i, j, layer + 23)) * cell - drift;
                float x0 = onto(midX - half, eyeX, spread, x), x1 = onto(midX + half, eyeX, spread, x);
                float z0 = onto(midZ - half, eyeZ, spread, z), z1 = onto(midZ + half, eyeZ, spread, z);
                if (x0 >= x1 || z0 >= z1) continue;
                float bright = (0.7f + 0.3f * (float) Math.sin(seconds * 7.5 * (0.4 + pick) + pick * 90)) / (1 + layer * 0.22f);
                int colour = pick < 0.05f ? ARGB.colorFromFloat(1, bright, 0.78f * bright, 0.38f * bright) : ARGB.colorFromFloat(1, 0.92f * bright, 0.93f * bright, bright);
                square(p, v, x0, z0, x1, z1, HEIGHT + 0.004f * (LAYERS - layer), colour);
            }
        }
    }

    /** Where a line from the eye to a place on a sheet crosses the opening, within this block. */
    private static float onto(double at, double eye, double spread, int block) {
        return (float) Mth.clamp(eye + (at - eye) / spread - block, 0, 1);
    }

    private static float hash(int i, int j, int salt) {
        return (Mth.murmurHash3Mixer(i * 73856093 ^ j * 19349663 ^ salt * 83492791) >>> 8) / (float) (1 << 24);
    }

    private static void square(PoseStack.Pose p, VertexConsumer v, float x0, float z0, float x1, float z1, float y, int colour) {
        Shaders.finish(v.addVertex(p, x0, y, z0).setColor(colour));
        Shaders.finish(v.addVertex(p, x0, y, z1).setColor(colour));
        Shaders.finish(v.addVertex(p, x1, y, z1).setColor(colour));
        Shaders.finish(v.addVertex(p, x1, y, z0).setColor(colour));
    }
}
