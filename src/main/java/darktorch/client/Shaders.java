package darktorch.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import darktorch.DarkTorchMod;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

/** Draws the mod's glowing shapes so that they look the same with and without an Iris shader pack. */
public final class Shaders {
    private Shaders() {}

    public static final Identifier WHITE = DarkTorchMod.id("textures/entity/abaddon/white.png");

    /** Iris's "is a pack in use" check, or null without Iris (the mod doesn't compile against it). */
    private static final MethodHandle PACK_IN_USE = find();

    private static MethodHandle find() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Object iris = lookup.findStatic(api, "getInstance", MethodType.methodType(api)).invoke();
            return lookup.findVirtual(api, "isShaderPackInUse", MethodType.methodType(boolean.class)).bindTo(iris);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Whether a shader pack is on. Safe from any thread. */
    public static boolean on() {
        if (PACK_IN_USE == null) return false;
        try {
            return (boolean) PACK_IN_USE.invokeExact();
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Submits shapes made of light: coloured, see-through quads with only a position and a colour, in both windings.
     * Packs replace lightning's colour with their own storm's, so with one on these are drawn as glowing eyes are,
     * which keeps it. Eyes don't write depth, so they go after the water and glass that would paint over them.
     */
    public static void light(OrderedSubmitNodeCollector collector, PoseStack pose, SubmitNodeCollector.CustomGeometryRenderer shapes) {
        if (!on()) {
            collector.submitCustomGeometry(pose, RenderTypes.lightning(), shapes);
            return;
        }
        SubmitNodeCollector.CustomGeometryRenderer eyes = (p, vc) -> shapes.render(p, new EyeVertices(vc));
        OrderedSubmitNodeCollector target = collector instanceof SubmitNodeCollector all ? all.order(0) : collector;
        if (target instanceof SubmitNodeCollection nodes) {
            nodes.afterTerrain.submit(new CustomFeatureRenderer.Submit(pose.last().copy(), RenderTypes.eyes(WHITE), eyes));
        } else {
            collector.submitCustomGeometry(pose, RenderTypes.eyes(WHITE), eyes);
        }
    }

    /**
     * Submits a textured, full-bright shape that hides what is behind it. The glowing type alone writes no depth: its
     * own far side, and water or glass behind it, show through, and packs add its light up to white. So a solid copy
     * goes down first, and without a pack the glow goes over that, keeping it bright whatever the light.
     *
     * @param fade its opacity: below 1 (fading away in death) it is drawn see-through instead
     */
    static void solid(SubmitNodeCollector collector, PoseStack pose, Identifier texture, float fade, SubmitNodeCollector.CustomGeometryRenderer shape) {
        if (fade < 1f) {
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(texture), shape);
            return;
        }
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(texture), shape);
        if (on()) return;
        // A hair larger, or the two would be in the same place and fight over every pixel.
        pose.pushPose();
        pose.scale(1.004f, 1.004f, 1.004f);
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(texture), shape);
        pose.popPose();
    }

    /**
     * Starts a pipeline of the mod's own for plain coloured, full-bright quads. Iris skips a pipeline it doesn't know, so
     * hand the finished one to {@link #glowing}. It is given a plain white texture to read, which the packs' glowing
     * program needs and Minecraft's own ignores; end each vertex with {@link #finish}.
     */
    public static RenderPipeline.Builder plain(String name) {
        return RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET).withLocation(DarkTorchMod.id("pipeline/" + name))
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0).withVertexBinding(0, DefaultVertexFormat.ENTITY).withCull(false);
    }

    /** The render type for a pipeline from {@link #plain}. */
    public static RenderType type(String name, RenderPipeline pipeline) {
        return RenderType.create(name, RenderSetup.builder(pipeline).withTexture("Sampler0", WHITE).createRenderSetup());
    }

    /** Has packs draw these pipelines as they draw glowing eyes: unlit, in their own colours. Call it once for each. */
    public static void glowing(RenderPipeline... pipelines) {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi"), program = Class.forName("net.irisshaders.iris.api.v0.IrisProgram");
            Object iris = api.getMethod("getInstance").invoke(null), eyes = program.getField("EMISSIVE_ENTITIES").get(null);
            var assign = api.getMethod("assignPipeline", RenderPipeline.class, program);
            for (RenderPipeline p : pipelines) assign.invoke(iris, p, eyes);
        } catch (ClassNotFoundException e) {
            // No Iris, no packs.
        } catch (ReflectiveOperationException | LinkageError e) {
            DarkTorchMod.LOGGER.warn("Some of Dark Torch's glows won't show under shader packs", e);
        }
    }

    /** Fills in what a vertex needs besides its place and colour, for {@link #plain} pipelines. */
    public static void finish(VertexConsumer out) {
        out.setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0);
    }

    /** Fills in the rest of an eye vertex (plain white texture, full light) once its colour is set. */
    private record EyeVertices(VertexConsumer out) implements VertexConsumer {
        private EyeVertices finish() {
            Shaders.finish(out);
            return this;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            out.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            out.setColor(r, g, b, a);
            return finish();
        }

        @Override
        public VertexConsumer setColor(int argb) {
            out.setColor(argb);
            return finish();
        }

        @Override public VertexConsumer setUv(float u, float v) { return this; }
        @Override public VertexConsumer setUv1(int u, int v) { return this; }
        @Override public VertexConsumer setUv2(int u, int v) { return this; }
        @Override public VertexConsumer setUv3(float u, float v) { return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { return this; }
        @Override public VertexConsumer setLineWidth(float width) { return this; }
    }
}
