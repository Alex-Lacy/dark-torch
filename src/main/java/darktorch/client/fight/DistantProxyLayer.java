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
 * What the Lesser Proxy of the Distant One does to the light around it: rays that stand out from it on every side while it shines, and a ring of
 * what it's drawing in. While it's laden the light has gone in, so the rays are out and the ring is close and quick. {@code more[0]} is how far
 * it has come out; {@code more[1]} how hard it pulls, and the harder, the closer, faster and brighter the ring; {@code more[2]} how laden it is;
 * and {@code more[3]} how far it has cracked. All of them go from 0 to 1.
 */
final class DistantProxyLayer extends RenderLayer<FightState, Played.Body> {
    private static final int ROUND = 48, RAYS = 26;
    /** Where the ring's bands begin and end, as shares of its width, and how bright each edge is. */
    private static final float[] BANDS = {0, 0.12f, 0.45f, 1}, BRIGHT = {0.15f, 1, 0.45f, 0};
    /** Three places in a round where more of it has gathered. */
    private static final float[] CLUMPS = {0, 2.3f, 4.1f};

    /** How many skins there are after the first, each with more seams in it. */
    private static final int STAGES = 4;

    /** Which skin it has now, under textures/entity. */
    static String skin(FightState s) {
        int stage = Mth.clamp(Mth.floor(s.more[3] * STAGES + 0.01f), 0, STAGES);
        return "chokmah/distant_proxy" + (s.more[2] > 0.5f ? "_dull" : "") + (stage == 0 ? "" : "_" + stage);
    }

    DistantProxyLayer(RenderLayerParent<FightState, Played.Body> of) {
        super(of);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, FightState s, float yRot, float xRot) {
        float out = s.more[0] * (s.dying < 0 ? 1 : 1 - s.dying), pull = Mth.clamp(s.more[1], 0, 1), laden = Mth.clamp(s.more[2], 0, 1);
        if (s.isInvisible || out <= 0.01f) return;
        float t = s.ageInTicks;
        pose.pushPose();
        // Its middle, a little under its ribs.
        pose.translate(0, 0.45f, 0);
        Quaternionf tilt = new Quaternionf().rotateY(t * 0.011f).rotateZ(0.32f + 0.05f * Mth.sin(t * 0.05f));
        Shaders.light(collector, pose, (p, vc) -> {
            float close = Math.max(pull, laden);
            ring(p, vc, tilt, Mth.lerp(close, 1.25f, 0.72f), Mth.lerp(close, 0.55f, 1.5f) * out, t * Mth.lerp(close, 0.09f, 0.3f), out * Mth.lerp(laden, Math.max(0.6f, pull), 0.4f));
            for (int k = 0; k < RAYS && laden < 1; k++) ray(p, vc, k, t, out * (1 - laden) * (1 + 2.5f * s.more[4]));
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

    /** One of the rays, thin where it leaves the body, wider further out and gone at its end. Each keeps its own time. */
    private static void ray(PoseStack.Pose at, VertexConsumer vc, int k, float t, float much) {
        // Evenly spread over a ball, with the whole of it slowly turning.
        float up = 1 - (2 * k + 1f) / RAYS, round = k * 2.39996f + t * 0.006f, flat = Mth.sqrt(1 - up * up), beat = 0.5f + 0.5f * Mth.sin(t * 0.045f * (1 + k % 5 * 0.21f) + k * 1.7f);
        Vector3f way = new Vector3f(Mth.cos(round) * flat, up * 1.25f, Mth.sin(round) * flat), side = way.cross(new Vector3f(0.3f, 1, 0.2f), new Vector3f()).normalize();
        float far = (1.3f + 1.1f * beat) * much, wide = 0.05f + 0.09f * beat;
        int in = rgb(1, much * (0.16f + 0.2f * beat)), end = rgb(0.4f, 0);
        for (int turn = 0; turn < 2; turn++) {
            Vector3f w = turn == 0 ? side : way.cross(side, new Vector3f()).normalize();
            quad(at, vc, STILL, ends(way, w, 0.3f, 0.02f), in, ends(way, w, 0.3f, -0.02f), in, ends(way, w, far, -wide), end, ends(way, w, far, wide), end);
        }
    }

    private static final Quaternionf STILL = new Quaternionf();

    private static Vector3f ends(Vector3f way, Vector3f side, float far, float wide) {
        return new Vector3f(way).mul(far).add(side.x * wide, side.y * wide, side.z * wide);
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
