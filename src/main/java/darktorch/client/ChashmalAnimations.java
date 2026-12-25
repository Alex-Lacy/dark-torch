package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class ChashmalAnimations {
    private ChashmalAnimations() {}

    // Seconds, half-span, half-gape, charge, discharge pattern, lift, bank, yaw, depth, bolt.
    // Negative bolt values gather the forks toward the target before release.
    // Each pattern fixes the joints of all four arcs for one instant.
    private static final float[] EMBER = {0, 7, 8, 0.12F, 0, 0, -16, 14, 0, 0};
    private static final float[] VOICE = {0, 14, 10, 1, 4, 1, 5, -6, 0, 0};

    private static float[] end(float time, float[] pose) {
        return new float[]{time, pose[1], pose[2], pose[3], pose[4], pose[5], pose[6], pose[7], pose[8], pose[9]};
    }

    public static final AnimationDefinition SILENT = make(true, false, new float[][]{
        EMBER,
        {0.55F, 6, 9, 0.06F, 1, 1, -9, 24, 0.4F, 0},
        {0.65F, 7, 8, 0.21F, 2, 1.2F, -7, 26, 0.5F, 0},
        {1.4F, 8, 7, 0.08F, 3, 1.8F, 8, 12, 1, 0},
        {2.1F, 7, 8, 0.04F, 5, 0.2F, 13, -10, 0, 0},
        {2.25F, 6, 9, 0.18F, 6, -0.1F, 12, -14, -0.3F, 0},
        {2.9F, 7, 8, 0.09F, 7, -1.4F, 2, -22, -1, 0},
        {3.6F, 6, 8, 0.05F, 8, -0.8F, -13, 0, -0.6F, 0},
        end(4.2F, EMBER)
    });

    public static final AnimationDefinition WAKE = make(false, false, new float[][]{
        EMBER,
        {0.22F, 6, 6, 0.02F, 1, -2, -28, 22, 1, 0},
        {0.32F, 7, 11, 0.6F, 6, -1, -18, 15, 0, 0},
        {0.48F, 16, 2, 0.85F, 3, 0, -3, 0, -1, 0},
        {0.57F, 17, 3, 1, 7, 1, 2, -2, -2, 0},
        {0.69F, 13, 13, 1.2F, 9, 2, 9, -9, -1, 0},
        end(0.85F, VOICE)
    });

    public static final AnimationDefinition SPEAK = make(true, false, new float[][]{
        VOICE,
        {0.13F, 15, 8, 0.85F, 1, 0, 2, -4, -1, 0},
        {0.21F, 16, 1, 0.7F, 3, -1, -3, 0, 0, 0},
        {0.31F, 12, 12, 1.2F, 7, 0, -8, 3, -2, 0},
        {0.46F, 11, 10, 1, 5, 1, -11, 8, -1, 0},
        {0.55F, 14, 3, 0.8F, 8, 0, -7, 9, 0, 0},
        {0.65F, 16, 7, 1, 2, -1, -5, 12, -1, 0},
        {0.8F, 15, 1, 0.6F, 6, -2, 0, 8, 1, 0},
        {0.96F, 13, 2, 0.7F, 9, -1, 6, 3, 2, 0},
        {1.08F, 12, 13, 1.2F, 4, 1, 10, 0, -2, 0},
        {1.2F, 14, 11, 1, 0, 1.5F, 13, -4, -1, 0},
        {1.35F, 15, 9, 0.9F, 3, 2, 10, -8, 0, 0},
        {1.43F, 16, 2, 0.7F, 5, 1, 6, -11, 1, 0},
        {1.55F, 13, 6, 1, 8, 0, 3, -12, -1, 0},
        {1.7F, 15, 3, 0.8F, 2, 0.5F, 1, -10, 1, 0},
        end(1.85F, VOICE)
    });

    public static final AnimationDefinition BOLT = make(false, false, new float[][]{
        VOICE,
        {0.18F, 16, 5, 1, 3, 2, 14, -16, 1, 0},
        {0.34F, 12, 12, 1.1F, 1, 3, 22, -10, 2, 0},
        {0.5F, 10, 11, 1, 6, 2, 10, -4, 3, 0},
        {0.65F, 9, 9, 1.1F, 9, 1, 3, 0, 4, -0.7F},
        {0.8F, 8, 8, 1.2F, 2, 0, -2, 0, 5, -1},
        {0.9F, 7, 7, 1.3F, 5, -0.3F, 0, 0, 5.5F, -1},
        {0.95F, 6, 6, 1.4F, 1, 0, 1, 0, 6, -1},
        {1, 17, 3, 1.6F, 8, 0, 0, 0, -4, 1},
        {1.05F, 16, 7, 1.3F, 3, 0, 0, 0, -3, 0.9F},
        {1.13F, 11, 13, 1, 6, 2, -9, 0, 3, 0},
        {1.28F, 10, 9, 0.6F, 1, 3, -17, 12, 4, 0},
        {1.46F, 15, 3, 0.8F, 7, 0, -7, 4, 1, 0},
        end(1.65F, VOICE)
    });

    public static final AnimationDefinition HUSH = make(false, false, new float[][]{
        VOICE,
        {0.12F, 17, 1, 1, 1, 0, -2, 0, -1, 0},
        {0.25F, 13, 3, 0.7F, 7, -1, -11, 9, 0, 0},
        {0.38F, 9, 6, 0.5F, 3, -2, -26, 18, 1, 0},
        {0.52F, 6, 9, 0.2F, 5, -1, -32, 25, 1, 0},
        end(0.8F, EMBER)
    });

    public static final AnimationDefinition FALLEN = make(true, true, new float[][]{
        {0, 9, 1, 0.1F, 0, -11.5F, 0, 6, 0, 0},
        {0.5F, 7, 1, 0.03F, 1, -11.5F, 0, 5, 0, 0},
        {0.6F, 11, 2, 0.4F, 4, -11.3F, 2, 9, -0.2F, 0},
        {0.72F, 9, 1, 0.15F, 5, -11.5F, -1, 7, 0, 0},
        {1.3F, 7, 1, 0.05F, 2, -11.5F, 0, 5, 0, 0},
        {1.9F, 8, 1, 0.03F, 7, -11.5F, 0, 4, 0, 0},
        {2, 10, 2, 0.25F, 3, -11.4F, -2, 8, 0.2F, 0},
        {2.6F, 9, 1, 0.1F, 0, -11.5F, 0, 6, 0, 0}
    });

    public static final AnimationDefinition DEATH = make(false, false, new float[][]{
        VOICE,
        {0.15F, 10, 5, 0.6F, 3, -2, -12, 8, 1, 0},
        {0.32F, 6, 6, 1, 6, 0, -28, 16, 2, 0},
        {0.4F, 15, 14, 1.6F, 8, 3, -5, 0, -2, 0},
        {0.52F, 19, 10, 0.8F, 4, 2, 12, -10, 0, 0},
        {0.7F, 20, 7, 0.3F, 1, 0, 23, -15, 1, 0},
        {0.92F, 21, 5, 0.1F, 7, -4, 16, -20, 2, 0},
        {1.15F, 22, 3, 0, 5, -10, 6, -24, 3, 0}
    });

    private static AnimationDefinition make(boolean loop, boolean down, float[][] beats) {
        int count = beats.length;
        AnimationDefinition.Builder builder = AnimationDefinition.Builder.withLength(beats[count - 1][0]);
        if (loop) builder.looping();
        for (int part = -2; part <= 20; part++) {
            Keyframe[] positions = new Keyframe[count];
            Keyframe[] rotations = new Keyframe[count];
            Keyframe[] scales = new Keyframe[count];
            for (int k = 0; k < count; k++) {
                float[] b = beats[k];
                float t = b[0];
                float[] p = pose(part, b, down);
                positions[k] = new Keyframe(t, KeyframeAnimations.posVec(p[0], -p[1], p[2]), AnimationChannel.Interpolations.LINEAR);
                rotations[k] = new Keyframe(t, KeyframeAnimations.degreeVec(p[3], p[4], p[5]), AnimationChannel.Interpolations.LINEAR);
                scales[k] = new Keyframe(t, KeyframeAnimations.scaleVec(p[6], p[7], p[8]), AnimationChannel.Interpolations.LINEAR);
            }
            String name = part == -2 ? "knot" : part == -1 ? "core" : part < 16 ? "arc" + part
                    : part < 20 ? "fork" + (part - 16) : "flash";
            if (part != -1) builder.addAnimation(name, new AnimationChannel(AnimationChannel.Targets.POSITION, positions));
            builder.addAnimation(name, new AnimationChannel(AnimationChannel.Targets.ROTATION, rotations));
            if (part != -2) builder.addAnimation(name, new AnimationChannel(AnimationChannel.Targets.SCALE, scales));
        }
        return builder.build();
    }

    // Return offsets in model space, additive Euler angles in degrees and absolute scales.
    private static float[] pose(int part, float[] b, boolean down) {
        float power = b[3];
        int seed = (int)b[4];
        if (part == -2) return new float[]{0, -b[5], b[8], 0, b[7], b[6], 1, 1, 1};
        // Only the dying knot disperses beyond the widest spoken syllable.
        boolean dispersing = b[1] >= 19;
        if (part == -1) {
            float size = down ? 1 : dispersing ? power : 0.84F + power * 0.19F;
            return new float[]{0, 0, 0, down ? 0 : b[6] * 0.6F, down ? -35 : -2 * b[7],
                    down ? 90 : -b[6] * 1.6F, size, size, size};
        }
        if (part == 20) {
            float shot = b[9] > 0 ? b[9] : 0;
            return new float[]{3, 4, -9, seed * 35, 90, 12, 2.8F * shot, 2 * shot, 2 * shot};
        }

        int row = part < 16 ? part / 4 : part - 16;
        int side = row % 2 == 0 ? -1 : 1;
        int depth = row < 2 ? -1 : 1;
        int noise = (seed * 7 + part * 5 + seed * part) % 13;
        float roll = (noise - 6) * 21;
        if (part >= 16) {
            float[] joint = point(row, depth < 0 ? 1 : 3, b, down);
            float focus = b[9] < 0 ? -b[9] : 0;
            float reach = down ? 0 : power * (0.35F + noise * 0.09F) * (1 - focus) + 1.8F * focus;
            float turn = (26 - noise * 5) * (1 - focus) + 99 * focus;
            return new float[]{joint[0] - depth * 4.5F, joint[1] - side * 5, joint[2] - depth * 4,
                    roll, turn, side * depth * (noise * 6 - 48), reach, reach, reach};
        }

        int i = part % 4;
        float[] a = point(row, i, b, down);
        float[] c = point(row, i + 1, b, down);
        float dx = c[0] - a[0], dy = c[1] - a[1], dz = c[2] - a[2];
        float planar = (float)Math.sqrt(dx * dx + dy * dy);
        float length = (float)Math.sqrt(planar * planar + dz * dz);
        float yaw = (float)Math.atan2(-dz, planar) * 57.29578F;
        float bank = (float)Math.atan2(dy, dx) * 57.29578F;
        float[] rise = {0, 5, 8, 5};
        float[] tilt = {48, 34, -34, -48};
        float width = (0.25F + power * 0.96F) * (depth < 0 ? 1 : 0.72F);
        float grow = power < 0.5F && noise < 5 ? noise * 0.16F : 1;
        if (dispersing) grow = power;
        return new float[]{a[0] + 9 - i * 4.5F, a[1] - side * rise[i], a[2] - depth * 4,
                roll, yaw, bank - side * tilt[i], length * grow / 6, width * grow, width * grow};
    }

    // The lips meet at the corners. Keep the centre in front of or behind the gem
    // even on closed syllables. The back pair trails the front in a narrower arch.
    private static float[] point(int row, int i, float[] b, boolean down) {
        int side = row % 2 == 0 ? -1 : 1;
        int depth = row < 2 ? -1 : 1;
        float span = b[1] * (depth < 0 ? 1 : 0.88F);
        int seed = (int)b[4];
        int jitter = (seed * (i + 3) + row * 5 + i * 7) % 9 - 4;
        if (i == 0 || i == 4) {
            return new float[]{(i - 2) * span / 2, (seed % 3 - 1) * (i - 2) * 0.5F, depth * 1.5F};
        }
        float h = b[2] * (i == 2 ? 1 : 0.67F);
        if (depth > 0) h = h * 0.8F;
        float x = (i - 2) * span * 0.55F + jitter * 0.18F;
        float y = side * h + jitter * (down ? 0.1F : 0.36F);
        float z = depth * ((i == 2 ? 6.5F : 5) + jitter * 0.32F);
        return new float[]{x, y, z};
    }
}
