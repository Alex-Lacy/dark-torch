package darktorch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.endgame.Endgame;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The halos and the Divine Wings, drawn as light rather than as armor. A halo is a ring of fire floating
 * a hand's width over the head, like Abaddon's own; the wings are two fans of glowing feathers hanging
 * in the air behind the shoulders, breathing slowly, swept out flat while gliding. The items name
 * equipment assets that don't exist: vanilla only passes a worn item on to be drawn if it names one, and draws
 * nothing itself for a missing one (no helmet "crown", no elytra "cape").
 */
public final class AngelGearLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    AngelGearLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S s, float yRot, float xRot) {
        boolean flame = s.headEquipment.is(Endgame.HALO_OF_FLAME.get()), abyssal = s.headEquipment.is(Endgame.ABYSSAL_HALO.get());
        if (flame || abyssal) halo(pose, collector, getParentModel(), s, abyssal);
        if (s.chestEquipment.is(Endgame.DIVINE_WINGS.get())) wings(pose, collector, getParentModel(), s);
    }

    // ---- the halo ----

    static void halo(PoseStack pose, SubmitNodeCollector collector, HumanoidModel<?> model, HumanoidRenderState s, boolean abyssal) {
        pose.pushPose();
        model.head.translateAndRotate(pose);
        // Model space: y points down, so the crown of the head is at -0.5. The halo floats above and behind it.
        float bob = 0.03f * Mth.sin(s.ageInTicks * 0.08f);
        pose.translate(0f, -0.74f + bob, 0.07f);
        Quaternionf tilt = new Quaternionf().rotateX(-0.32f);
        float flicker = 0.85f + 0.15f * Mth.sin(s.ageInTicks * 0.31f);
        // Core and glow colours, as Abaddon's halo: gold fire, or the Eclipse's violet.
        float[] c = abyssal ? new float[] {0.66f, 0.34f, 1.0f, 0.30f, 0.04f, 0.55f} : new float[] {1.0f, 0.80f, 0.32f, 1.0f, 0.42f, 0.06f};
        Shaders.light(collector, pose, (p, vc) -> {
            AbaddonRenderer.band(p, vc, tilt, new Vector3f(), 0.29f, 0.028f, true, c[0], c[1], c[2], 0.95f * flicker);
            AbaddonRenderer.band(p, vc, tilt, new Vector3f(), 0.29f, 0.085f, true, c[3], c[4], c[5], 0.40f * flicker);
            AbaddonRenderer.band(p, vc, tilt, new Vector3f(), 0.29f, 0.035f, false, c[3], c[4], c[5], 0.35f * flicker);
        });
        pose.popPose();
    }

    // ---- the wings ----

    private static final int FEATHERS = 11;

    /** What's left of the wearer's flight gauge (WingGauge), set by WornRelics: the wings dim as it empties. */
    public static final net.minecraft.util.context.ContextKey<Float> GAUGE = new net.minecraft.util.context.ContextKey<>(darktorch.DarkTorchMod.id("wing_gauge"));

    static void wings(PoseStack pose, SubmitNodeCollector collector, HumanoidModel<?> model, HumanoidRenderState s) {
        pose.pushPose();
        model.body.translateAndRotate(pose);
        float t = s.ageInTicks;
        float glide = s.isFallFlying ? 1f : 0f;
        // Folded back and breathing at rest; swept out flat to the sides while gliding.
        float sweep = Mth.lerp(glide, 0.55f + 0.10f * Mth.sin(t * 0.09f), 0.12f);
        float lift = Mth.lerp(glide, 0.04f * Mth.sin(t * 0.09f + 0.6f), 0f);
        float hang = Mth.lerp(glide, 1f, 0.35f);
        float dim = 0.35f + 0.65f * s.getRenderDataOrDefault(GAUGE, 1f);
        Shaders.light(collector, pose, (p, vc) -> {
            for (int side = -1; side <= 1; side += 2) wing(p, vc, side, sweep, lift, hang, t, 0f, dim);
        });
        pose.popPose();
    }

    /** One wing: a curved bone from the shoulder blade out and up, with feathers hanging from it. */
    static void wing(PoseStack.Pose p, VertexConsumer vc, int side, float sweep, float lift, float hang, float t) {
        wing(p, vc, side, sweep, lift, hang, t, 0f);
    }

    /**
     * {@code under} above 0 draws the wing's dark underlay instead of its light (Abaddon by day): the same feathers
     * in a dull bronze at that share of their opacity, for a textured render type on a plain white texture.
     */
    static void wing(PoseStack.Pose p, VertexConsumer vc, int side, float sweep, float lift, float hang, float t, float under) {
        wing(p, vc, side, sweep, lift, hang, t, under, 1f);
    }

    /** {@code dim} scales the light's opacity: the Divine Wings fade as their flight gauge empties. */
    static void wing(PoseStack.Pose p, VertexConsumer vc, int side, float sweep, float lift, float hang, float t, float under, float dim) {
        // Wing-plane coordinates: u outward from the spine, v upward. The plane floats a little off the back.
        for (int layer = 0; layer < 2; layer++) {
            boolean covert = layer == 1;
            for (int k = 0; k < FEATHERS; k++) {
                float f = k / (float) (FEATHERS - 1);
                float bu = 0.08f + 0.78f * f, bv = 0.08f + 0.55f * f - 0.32f * f * f + lift * f;
                // From nearly straight down at the shoulder to down-and-out at the tip.
                float angle = Mth.lerp(f, -1.62f, -0.55f) * hang + (1 - hang) * Mth.lerp(f, -0.35f, 0.05f);
                float length = (covert ? 0.42f : 1f) * (0.42f + 0.72f * f) * (1f + 0.03f * Mth.sin(t * 0.13f + k));
                float du = Mth.cos(angle), dv = Mth.sin(angle);
                float half = covert ? 0.075f : 0.06f;
                float[] base0 = {bu - dv * half, bv + du * half}, base1 = {bu + dv * half, bv - du * half};
                float[] tip = {bu + du * length, bv + dv * length};
                float[] tipSide = {tip[0] - dv * half * 0.3f, tip[1] + du * half * 0.3f};
                float depth = covert ? -0.015f : 0f;
                Vector3f a = place(base0, side, sweep, depth), b = place(base1, side, sweep, depth);
                Vector3f c = place(tip, side, sweep, depth), d = place(tipSide, side, sweep, depth);
                int ar = 255, ag = covert ? 248 : 236, ab = covert ? 220 : 180, aa = covert ? 150 : 120;
                int tr = 255, tg = covert ? 210 : 170, tb = covert ? 140 : 70, ta = covert ? 50 : 18;
                if (under > 0f) {
                    int base = ((int) (aa * under) << 24) | 0x967846, tipC = ((int) (ta * under) << 24) | 0x967846;
                    for (int w = 0; w < 2; w++) {
                        Vector3f[] q = w == 0 ? new Vector3f[] {a, b, c, d} : new Vector3f[] {d, c, b, a};
                        for (Vector3f v : q) AbaddonRenderer.vertex(p, vc, v, 0.5f, 0.5f, v == a || v == b ? base : tipC);
                    }
                } else {
                    feather(p, vc, a, b, c, d, ar, ag, ab, (int) (aa * dim), tr, tg, tb, (int) (ta * dim));
                }
            }
        }
    }

    /** Wing-plane (u, v) to model space for one side: swept back about the vertical, y pointing down. */
    private static Vector3f place(float[] uv, int side, float sweep, float depth) {
        float u = uv[0], v = uv[1];
        float x = side * (0.06f + u * Mth.cos(sweep));
        float z = 0.24f + u * Mth.sin(sweep) + depth;
        return new Vector3f(x, 0.12f - v, z);
    }

    private static void feather(PoseStack.Pose p, VertexConsumer vc, Vector3f a, Vector3f b, Vector3f c, Vector3f d,
                                int r0, int g0, int b0, int a0, int r1, int g1, int b1, int a1) {
        // Both windings, so it shows from in front and behind.
        vc.addVertex(p, a.x, a.y, a.z).setColor(r0, g0, b0, a0);
        vc.addVertex(p, b.x, b.y, b.z).setColor(r0, g0, b0, a0);
        vc.addVertex(p, c.x, c.y, c.z).setColor(r1, g1, b1, a1);
        vc.addVertex(p, d.x, d.y, d.z).setColor(r1, g1, b1, a1);
        vc.addVertex(p, d.x, d.y, d.z).setColor(r1, g1, b1, a1);
        vc.addVertex(p, c.x, c.y, c.z).setColor(r1, g1, b1, a1);
        vc.addVertex(p, b.x, b.y, b.z).setColor(r0, g0, b0, a0);
        vc.addVertex(p, a.x, a.y, a.z).setColor(r0, g0, b0, a0);
    }
}
