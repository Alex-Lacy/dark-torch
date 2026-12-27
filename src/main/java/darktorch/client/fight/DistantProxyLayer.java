package darktorch.client.fight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.client.Shaders;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * What the Lesser Proxy of the Distant One does to the light around it: a ring of what it's drawing in, which shows more the more of its crust
 * has gone, and, while it's laden, two beams that sweep round from its middle as a neutron star's do. {@code more[0]} is how far it has come
 * out; {@code more[1]} how hard it pulls, and the harder, the closer, faster and brighter the ring; {@code more[2]} how laden it is; and
 * {@code more[3]} how much of its crust has gone. All of them go from 0 to 1.
 */
final class DistantProxyLayer extends RenderLayer<FightState, Played.Body> {
    private static final int ROUND = 48, SIDES = 6;
    /** Where the ring's bands begin and end, as shares of its width, and how bright each edge is. */
    private static final float[] BANDS = {0, 0.12f, 0.45f, 1}, BRIGHT = {0.15f, 1, 0.45f, 0};
    /** Three places in a round where more of it has gathered. */
    private static final float[] CLUMPS = {0, 2.3f, 4.1f};

    /** How many skins there are with less crust than the whole one. */
    private static final int STAGES = 4;

    /** Which skin it has now, under textures/entity. While it's laden it's cracked a little further than it will stay. */
    static String skin(FightState s) {
        int stage = Mth.clamp(Mth.floor(s.more[3] * STAGES + 0.01f) + (s.more[2] > 0.5f ? 1 : 0), 0, STAGES);
        return "chokmah/distant_proxy" + (stage == 0 ? "" : "_" + stage);
    }

    DistantProxyLayer(RenderLayerParent<FightState, Played.Body> of) {
        super(of);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, FightState s, float yRot, float xRot) {
        float out = s.more[0] * (s.dying < 0 ? 1 : 1 - s.dying), pull = Mth.clamp(s.more[1], 0, 1), laden = Mth.clamp(s.more[2], 0, 1), gone = Math.max(Mth.clamp(s.more[3], 0, 1), laden * 0.5f);
        if (s.isInvisible || out <= 0.01f) return;
        float t = s.ageInTicks;
        pose.pushPose();
        // Its middle, a little under its ribs.
        pose.translate(0, 0.45f, 0);
        Quaternionf tilt = new Quaternionf().rotateY(t * 0.011f).rotateZ(0.32f + 0.05f * Mth.sin(t * 0.05f)), axis = new Quaternionf().rotateY(-t * 0.13f).rotateZ(0.42f);
        Shaders.light(collector, pose, (p, vc) -> {
            ring(p, vc, tilt, Mth.lerp(pull, 1.25f, 0.72f), Mth.lerp(pull, 0.55f, 1.5f) * out, t * Mth.lerp(pull, 0.09f, 0.3f), out * Math.max(0.45f + 0.4f * gone, pull));
            if (laden <= 0) return;
            for (int end = -1; end <= 1; end += 2) {
                beam(p, vc, axis, end, 1, 3.8f * out * laden, 0.6f * out * laden);
                // A thin bright one inside the wide one.
                beam(p, vc, axis, end, 0.35f, 4.6f * out * laden, out * laden);
            }
        });
        pose.popPose();
    }

    private static void ring(PoseStack.Pose at, VertexConsumer vc, Quaternionf tilt, float inner, float wide, float turned, float much) {
        for (int k = 0; k < ROUND; k++) {
            float a = k * Mth.TWO_PI / ROUND, b = (k + 1) * Mth.TWO_PI / ROUND;
            for (int j = 0; j < 3; j++) {
                float near = inner + wide * BANDS[j], far = inner + wide * BANDS[j + 1];
                // Hot and white on the inside, blue further out.
                quad(at, vc, tilt, on(a, near), colour(j, a, turned, much), on(b, near), colour(j, b, turned, much), on(b, far), colour(j + 1, b, turned, much), on(a, far), colour(j + 1, a, turned, much));
            }
        }
    }

    private static Vector3f on(float angle, float far) {
        return new Vector3f(Mth.cos(angle) * far, 0, Mth.sin(angle) * far);
    }

    private static int colour(int edge, float angle, float turned, float much) {
        // The further out, the further it lags, so what has gathered is drawn out into arms.
        float lag = angle - turned + BANDS[edge] * 2.4f, gathered = 0.35f;
        for (float c : CLUMPS) {
            float behind = Mth.positiveModulo(c - lag, Mth.TWO_PI) / Mth.TWO_PI;
            gathered = Math.max(gathered, (1 - behind * 2.6f) * Math.min(1, behind * 14));
        }
        return rgb(1 - BANDS[edge], much * BRIGHT[edge] * gathered);
    }

    private static int rgb(float hot, float alpha) {
        return (int) (255 * Mth.clamp(alpha, 0, 1)) << 24 | (int) Mth.lerp(hot, 70, 236) << 16 | (int) Mth.lerp(hot, 130, 246) << 8 | 255;
    }

    /** From the body outward, widening as it goes and gone at its end. */
    private static void beam(PoseStack.Pose at, VertexConsumer vc, Quaternionf axis, int end, float size, float length, float much) {
        float[] far = {0.35f, 0.7f, 1.4f, Math.max(1.5f, length)}, wide = {0.05f * size, 0.075f * size, 0.12f * size, 0.24f * size}, bright = {0, 1, 0.55f, 0};
        for (int k = 0; k < SIDES; k++) {
            float a = k * Mth.TWO_PI / SIDES, b = (k + 1) * Mth.TWO_PI / SIDES;
            for (int j = 0; j < 3; j++) {
                int c = rgb(1 - j * 0.3f, much * bright[j]), d = rgb(0.7f - j * 0.3f, much * bright[j + 1]);
                quad(at, vc, axis, along(a, wide[j], end * far[j]), c, along(b, wide[j], end * far[j]), c, along(b, wide[j + 1], end * far[j + 1]), d, along(a, wide[j + 1], end * far[j + 1]), d);
            }
        }
    }

    private static Vector3f along(float angle, float wide, float up) {
        return new Vector3f(Mth.cos(angle) * wide, up, Mth.sin(angle) * wide);
    }

    /** Seen from both sides. */
    private static void quad(PoseStack.Pose at, VertexConsumer vc, Quaternionf turn, Vector3f a, int ca, Vector3f b, int cb, Vector3f c, int cc, Vector3f d, int cd) {
        for (Vector3f v : new Vector3f[] {a, b, c, d}) turn.transform(v);
        vc.addVertex(at, a).setColor(ca);
        vc.addVertex(at, b).setColor(cb);
        vc.addVertex(at, c).setColor(cc);
        vc.addVertex(at, d).setColor(cd);
        vc.addVertex(at, d).setColor(cd);
        vc.addVertex(at, c).setColor(cc);
        vc.addVertex(at, b).setColor(cb);
        vc.addVertex(at, a).setColor(ca);
    }
}
