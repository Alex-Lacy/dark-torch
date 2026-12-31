package darktorch.garden.dim.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.Shaders;
import darktorch.garden.dim.Dim;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** A Dim: a dim body that is never black, bright eyes, and a belly and tuft in the colour it last ate. */
final class DimRenderer extends EntityRenderer<Dim, DimRenderer.State> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("garden_dim_dim"), "main");
    private static final Identifier SKIN = skin("skin"), EYES = skin("eyes"), GLOW = skin("glow");
    /** The body is lit at least this much, or it is a hole in the dark. */
    private static final int LEAST = 7;
    /** Width and height for each shape. */
    private static final float[][] SHAPES = {{1, 1}, {0.72f, 1.2f}, {1.15f, 0.7f}};
    /** The halo's reach, how far behind the middle it hangs, and its slices. */
    private static final float HALO = 0.6f, BEHIND = 0.44f;
    private static final int SLICES = 24;
    private final DimModel model;

    static final class State extends EntityRenderState {
        int belly, shape;
        float yaw, side, up, squash;
    }

    DimRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new DimModel(context.bakeLayer(LAYER));
    }

    private static Identifier skin(String name) {
        return DarkTorchMod.id("textures/entity/garden/dim/" + name + ".png");
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(Dim e, float partial) {
        return super.getBoundingBoxForCulling(e, partial).inflate(1.5);
    }

    @Override
    public void extractRenderState(Dim e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.belly = e.belly();
        s.shape = e.stage() < 0 ? 1 : e.stage() > 0 ? 0 : 2;
        s.yaw = e.getYRot(partial);
        s.lightCoords = LightCoordsUtil.pack(Math.max(LEAST, LightCoordsUtil.block(s.lightCoords)), LightCoordsUtil.sky(s.lightCoords));
        s.squash = Mth.sin(s.ageInTicks * 0.16f + e.getId() * 1.7f) * 0.045f;
        s.side = s.up = 0;
        if (false) {
            // Three seconds: over, a rest, back, a rest.
            float t = s.ageInTicks % 60, one = Mth.clamp((t - 10) / 9, 0, 1), two = Mth.clamp((t - 40) / 9, 0, 1), air = two > 0 ? two : one;
            s.side = one - two;
            s.up = Mth.sin(air * Mth.PI) * 0.16f;
            s.squash += Mth.sin(air * Mth.PI) * 0.12f;
            float land = two > 0 ? t - 49 : t - 19;
            if (land > 0 && land < 6) s.squash -= Mth.sin(land / 6 * Mth.PI) * 0.18f;
        }
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        float wide = SHAPES[s.shape][0] * (1 - s.squash), high = SHAPES[s.shape][1] * (1 + s.squash);
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
        pose.translate(s.side, s.up, 0);
        halo(s, pose, collector);
        pose.scale(-0.5f * wide, -0.5f * high, 0.5f * Math.min(1, wide));
        int bright = LightCoordsUtil.pack(15, 15);
        collector.submitModel(model, s, pose, RenderTypes.entityCutout(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
        collector.order(1).submitModel(model, s, pose, RenderTypes.eyes(GLOW), bright, OverlayTexture.NO_OVERLAY, 0xFF000000 | s.belly, null, 0);
        collector.order(2).submitModel(model, s, pose, RenderTypes.eyes(EYES), bright, OverlayTexture.NO_OVERLAY, -1, null, 0);
        pose.popPose();
        super.submit(s, pose, collector, camera);
    }

    /** The belly's light on the wall behind: a disc of added light, fading to nothing at its rim in two steps. */
    private static void halo(State s, PoseStack pose, SubmitNodeCollector collector) {
        int r = s.belly >> 16 & 255, g = s.belly >> 8 & 255, b = s.belly & 255;
        Shaders.light(collector, pose, (p, vc) -> {
            float[] at = {0, HALO * 0.5f, HALO};
            int[] much = {150, 62, 0};
            for (int i = 0; i < SLICES; i++) {
                float a = i * Mth.TWO_PI / SLICES, c = (i + 1) * Mth.TWO_PI / SLICES;
                for (int k = 0; k < 2; k++) {
                    vc.addVertex(p, Mth.cos(a) * at[k], 0.4f + Mth.sin(a) * at[k], BEHIND).setColor(r, g, b, much[k]);
                    vc.addVertex(p, Mth.cos(c) * at[k], 0.4f + Mth.sin(c) * at[k], BEHIND).setColor(r, g, b, much[k]);
                    vc.addVertex(p, Mth.cos(c) * at[k + 1], 0.4f + Mth.sin(c) * at[k + 1], BEHIND).setColor(r, g, b, much[k + 1]);
                    vc.addVertex(p, Mth.cos(a) * at[k + 1], 0.4f + Mth.sin(a) * at[k + 1], BEHIND).setColor(r, g, b, much[k + 1]);
                }
            }
        });
    }
}
