package darktorch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.client.abyss.AbyssSky;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

/**
 * A Lift Ophan from far off. The dark over Chokmah takes everything past sixty blocks or so but the stars, and whoever is falling at the wheel has to see it turn long
 * before that, so its light is drawn again the way a star's is: the rim, bright at one end and running out behind it, the arms and the eye. It comes in as the
 * wheel itself goes into the dark.
 */
public final class LiftOphanLight {
    /** Nearer than this only the wheel shows, and from the second on the light is whole. */
    private static final float NEAR = 25, FAR = 60;
    /** How many turns it makes in a second at rest, as the model's IDLE does. */
    private static final float TURN = 1 / 8f;
    private static final float RIM = 62 / 16f;

    private LiftOphanLight() {}

    /** How far round it is, in degrees, for {@link #submit}, while only IDLE is moving it. */
    public static float idle(float ageInTicks) {
        return ageInTicks / 20 * TURN * 360 % 360;
    }

    /**
     * To be called from its renderer with the pose where the mob stands. x, y and z are the state's own; turn is how far round the wheel is, in degrees.
     */
    public static void submit(PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, double x, double y, double z, float bodyRot, float turn) {
        double d = Math.sqrt(camera.pos.distanceToSqr(x, y + 0.75, z));
        float k = Mth.clamp((float) (d - NEAR) / (FAR - NEAR), 0, 1);
        if (k <= 0) return;
        pose.pushPose();
        // Just clear of the wheel, on the side it's seen from, or its own rim would hide it.
        pose.translate(0, camera.pos.y > y ? 1.2 : 0.4, 0);
        // As the model is turned, so that the light lies on it.
        pose.rotateDegrees(Axis.YP, -bodyRot - turn);
        // Never thinner than a pixel or two.
        float wide = (float) Math.max(0.1, d * 0.0026);
        collector.submitCustomGeometry(pose, AbyssSky.GLOW, (p, out) -> {
            for (int i = 0; i < 48; i++) {
                double a = Math.TAU * i / 48, b = a + Math.TAU / 48;
                float much = 1 - i / 48f;
                float strong = k * (0.05f + 0.95f * much * much);
                // Broken into beads toward its dim end, as the light in the rim is.
                if (much < 0.62f && i % 2 == 1) strong *= 0.3f;
                bar(p, out, Math.sin(a) * RIM, Math.cos(a) * RIM, Math.sin(b) * RIM, Math.cos(b) * RIM, wide * (0.6f + 0.7f * much), strong);
                // And a softer light round its bright end.
                if (much > 0.5f) bar(p, out, Math.sin(a) * RIM, Math.cos(a) * RIM, Math.sin(b) * RIM, Math.cos(b) * RIM, wide * 3.2f * much, strong * 0.16f);
                // The flames, which leave the rim and fall behind.
                if (i % 4 == 0 && i < 36) {
                    double c = a + 0.34, r = RIM + 0.85 * much + 0.25;
                    bar(p, out, Math.sin(a) * (RIM + 0.2), Math.cos(a) * (RIM + 0.2), Math.sin(c) * r, Math.cos(c) * r, wide * 0.7f, strong * 0.6f);
                }
            }
            for (int i = 0; i < 3; i++) {
                double a = Math.TAU * i / 3 - Math.toRadians(15);
                double ex = Math.sin(a + 0.33) * 1.9, ez = Math.cos(a + 0.33) * 1.9;
                bar(p, out, Math.sin(a) * RIM, Math.cos(a) * RIM, ex, ez, wide * 0.6f, 0.4f * k);
                bar(p, out, ex, ez, Math.sin(a) * 0.7, Math.cos(a) * 0.7, wide * 0.6f, 0.4f * k);
            }
            for (int i = 0; i < 8; i++) {
                double a = Math.TAU * i / 8, b = a + Math.TAU / 8;
                quad(p, out, 0, 0, Math.sin(a) * 0.62, Math.cos(a) * 0.62, Math.sin((a + b) / 2) * 0.62, Math.cos((a + b) / 2) * 0.62, Math.sin(b) * 0.62, Math.cos(b) * 0.62, 150, 196, 240, 0.75f * k);
            }
        });
        pose.popPose();
    }

    /** A line of light lying flat. */
    private static void bar(PoseStack.Pose pose, VertexConsumer out, double x0, double z0, double x1, double z1, float wide, float strong) {
        double dx = x1 - x0, dz = z1 - z0, l = Math.sqrt(dx * dx + dz * dz), nx = -dz / l * wide, nz = dx / l * wide;
        quad(pose, out, x0 - nx, z0 - nz, x1 - nx, z1 - nz, x1 + nx, z1 + nz, x0 + nx, z0 + nz, 226, 236, 250, strong);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, double x0, double z0, double x1, double z1, double x2, double z2, double x3, double z3, int r, int g, int b, float a) {
        AbyssSky.vertex(pose, out, x0, 0, z0, r, g, b, a);
        AbyssSky.vertex(pose, out, x1, 0, z1, r, g, b, a);
        AbyssSky.vertex(pose, out, x2, 0, z2, r, g, b, a);
        AbyssSky.vertex(pose, out, x3, 0, z3, r, g, b, a);
    }
}
