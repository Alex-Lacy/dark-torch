package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class LeviathanAnimations {
    public static final AnimationDefinition SWIM = motion(8F, false, false);
    public static final AnimationDefinition BREACH = motion(8F, true, false);
    public static final AnimationDefinition TAKE = motion(3.2F, false, true);

    private static Keyframe turn(float t, float pitch, float yaw, float roll) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(pitch, yaw, roll),
                AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe lift(float t, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(0, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static float sin(float angle) {
        return (float) Math.sin(angle);
    }

    // Height of the passing arch at a joint. Leave the skull low in the mist.
    private static float arch(float t, int joint) {
        float phase = t * .7853982F - joint * .26F;
        float envelope = sin(t * .3926991F);
        return 65 * envelope * envelope * sin(phase);
    }

    private static AnimationDefinition motion(float duration, boolean breach, boolean take) {
        AnimationDefinition.Builder builder = AnimationDefinition.Builder.withLength(duration);
        if (!take && !breach) builder.looping();
        int steps = take ? 32 : 40;
        Keyframe[] travel = new Keyframe[steps + 1];
        Keyframe[] skull = new Keyframe[steps + 1];
        Keyframe[] mouth = new Keyframe[steps + 1];
        Keyframe[][] spine = new Keyframe[16][steps + 1];
        for (int k = 0; k <= steps; k++) {
            float t = duration * k / steps;
            float phase = t * .7853982F;
            float y = 4 * sin(phase);
            float z = 0;
            float pitch = 4 * sin(phase + .6F);
            float gape = 2 + 2 * sin(phase);
            if (breach) {
                y += arch(t, 0);
                z = 27 * sin(phase);
                pitch += 15 * sin(phase * .5F);
            }
            if (take) {
                float coil = pulse(t, .55F, .55F);
                float rush = pulse(t, 1.16F, .53F);
                float fall = pulse(t, 1.6F, 1.6F);
                y += -51 * coil + 63 * rush + 29 * fall;
                z = 31 * coil - 41 * rush - 17 * fall;
                pitch += 9 * coil - 42 * rush - 14 * fall;
                gape *= 1 - pulse(t, 1.2F, .5F);
                gape += 57 * pulse(t, .91F, t < .91F ? .88F : .29F);
            }
            travel[k] = lift(t, y, z);
            skull[k] = turn(t, pitch, -8 * sin(phase), 3 * sin(phase));
            mouth[k] = turn(t, gape, 0, 0);
            float lastPitch = 0;
            float lastYaw = 0;
            for (int i = 0; i < 16; i++) {
                // Convert the desired tangent to a rotation relative to the previous ring.
                float yaw = (13 + i * 1.25F) * sin(phase - i * .47F);
                float slope = 5 * sin(phase - i * .46F);
                if (breach) slope += (arch(t, i + 1) - arch(t, i)) * 2.49F;
                if (take) {
                    slope += (19 * pulse(t, .55F, .55F) - 34 * pulse(t, 1.16F, .53F)
                            - 11 * pulse(t, 1.6F, 1.6F)) * pulse(i, 0, 8);
                    yaw += 18 * pulse(t, .64F + i * .11F, .62F);
                }
                spine[i][k] = turn(t, slope - lastPitch, yaw - lastYaw, 0);
                lastPitch = slope;
                lastYaw = yaw;
            }
        }
        builder.addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.POSITION, travel));
        builder.addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION, skull));
        builder.addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION, mouth));
        for (int i = 0; i < 16; i++) {
            builder.addAnimation("ring" + i, new AnimationChannel(AnimationChannel.Targets.ROTATION, spine[i]));
        }
        return builder.build();
    }

    private static float pulse(float t, float peak, float radius) {
        float x = (t - peak) / radius;
        if (x <= -1 || x >= 1) return 0;
        return .5F + .5F * (float) Math.cos(x * Math.PI);
    }
}
