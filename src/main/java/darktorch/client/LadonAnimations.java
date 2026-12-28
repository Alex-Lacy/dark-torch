package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class LadonAnimations {
    public static final AnimationDefinition IDLE = motion(6, false, false);
    public static final AnimationDefinition WATCH = motion(9, true, false);
    public static final AnimationDefinition ALL_AWAKE = motion(3, false, true);

    private static AnimationDefinition motion(float duration, boolean watch, boolean alarm) {
        AnimationDefinition.Builder clip = AnimationDefinition.Builder.withLength(duration);
        if (!alarm) clip.looping();
        for (int i = 0; i < 36; i++) {
            Keyframe[] wave = new Keyframe[9];
            for (int j = 0; j <= 8; j++) {
                float t = duration * j / 8F;
                float phase = i < 16 ? i / 16F : (i < 28 ? (i - 16) / 12F + 0.46F : (i - 28) / 8F);
                float h = 1.016F + 0.016F * pulse(phase, t, alarm ? 6 : duration);
                wave[j] = new Keyframe(t, KeyframeAnimations.scaleVec(1, h, 1), AnimationChannel.Interpolations.CATMULLROM);
            }
            clip.addAnimation("coil_" + i, new AnimationChannel(AnimationChannel.Targets.SCALE, wave));
        }

        // Local head angles sighted on (0, 0, -10) after the two neck turns.
        float[] pitch = new float[] {93, 71, 88, 73, 101, 81, 107, 78};
        float[] yaw = new float[] {-8, 4, 10, 15, 26, 14, 3, 0};
        float[] roll = new float[] {-35, -26, -20, -17, -7, -18, -27, -28};
        for (int k = 0; k < 8; k++) {
            boolean sentry = watch && k == 0;
            float turn = k == 7 ? 106 : (k % 3 == 0 ? -100 : -154);
            float bend = k == 7 ? -66 : 38;
            if (sentry) {
                turn = 125;
                clip.addAnimation("neck_0", new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, -34, turn, 0), rot(4, -36, turn, 0), rot(9, -34, turn, 0)));
                clip.addAnimation("neck_b_0", new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, -14, 0, 0), rot(2, -18, -22, 0), rot(4.4F, -15, 0, 0),
                    rot(7, -13, 24, 0), rot(9, -14, 0, 0)));
                clip.addAnimation("head_0", new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, 40, 0, 11), rot(1.5F, 47, -26, -6), rot(2.7F, 42, -17, -7),
                    rot(4, 40, 0, 10), rot(5, 50, 3, 12), rot(6.6F, 38, 27, 29), rot(8, 45, 19, 20), rot(9, 40, 0, 11)));
                clip.addAnimation("jaw_0", new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, 2, 0, 0), rot(4, 0, 0, 0), rot(9, 2, 0, 0)));
            } else {
                float phase = k * 0.137F;
                float droop = k % 2 == 0 ? 3 : 0;
                float tilt = k == 7 ? -18 : 15 + k % 4 * 2;
                float curl = k == 7 ? 12 : -10 - droop * 6 + k % 3 * 3;
                float slack = 1 + k % 3;
                float restPitch = k == 2 ? 10 : (k % 2 == 0 ? 2 : -3);
                float breath = pulse(phase, 0, 6);
                if (alarm) {
                    float focus = k == 7 ? 181 : turn - 25;
                    clip.addAnimation("neck_" + k, new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, breath, turn, 0), rot(0.18F, -24, focus, 0),
                        rot(0.4F, -34, focus, 0), rot(1.2F, -33, focus, 0), rot(3, -34, focus, 0)));
                    clip.addAnimation("neck_b_" + k, new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, restPitch - breath, bend, 0), rot(0.2F, -16, bend / 2, 0),
                        rot(0.4F, -12, -42, 0), rot(1.2F, -13, -42, 0), rot(3, -12, -42, 0)));
                    float x = pitch[k] - 8;
                    float y = yaw[k];
                    clip.addAnimation("head_" + k, new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, -11 + droop, curl, tilt), rot(0.21F, 21, curl, 4),
                        rot(0.4F, x, y, roll[k]), rot(0.72F, x + 2, y, roll[k] - 1), rot(1.6F, x - 1, y, roll[k]), rot(3, x, y, roll[k])));
                    clip.addAnimation("jaw_" + k, new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, slack, 0, 0), rot(0.21F, 50, 0, 0),
                        rot(0.4F, 3, 0, 0), rot(0.55F, 2, 0, 0), rot(1, 1, 0, 0), rot(3, 2, 0, 0)));
                } else {
                    Keyframe[] lower = new Keyframe[9];
                    Keyframe[] upper = new Keyframe[9];
                    for (int j = 0; j <= 8; j++) {
                        float t = duration * j / 8F;
                        float lift = pulse(phase, t, duration);
                        lower[j] = rot(t, lift, turn, 0);
                        upper[j] = rot(t, restPitch - lift, bend, 0);
                    }
                    clip.addAnimation("neck_" + k, new AnimationChannel(AnimationChannel.Targets.ROTATION, lower));
                    clip.addAnimation("neck_b_" + k, new AnimationChannel(AnimationChannel.Targets.ROTATION, upper));
                    clip.addAnimation("head_" + k, new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, -11 + droop, curl, tilt)));
                    clip.addAnimation("jaw_" + k, new AnimationChannel(AnimationChannel.Targets.ROTATION, rot(0, slack, 0, 0)));
                }
            }
            eyes(clip, k + "_left", sentry, alarm);
            eyes(clip, k + "_right", sentry, alarm);
        }
        return clip.build();
    }

    private static float pulse(float phase, float t, float period) {
        return (float) Math.sin(2 * Math.PI * (phase - t / period));
    }

    private static Keyframe rot(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float t, float s) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(s, s, s), AnimationChannel.Interpolations.LINEAR);
    }

    private static void eyes(AnimationDefinition.Builder clip, String suffix, boolean sentry, boolean alarm) {
        float eye = sentry ? 1 : 0.01F;
        float lid = sentry ? 0.01F : 1;
        clip.addAnimation("eye_" + suffix, new AnimationChannel(AnimationChannel.Targets.SCALE,
            size(0, eye), size(0.24F, eye), size(0.39F, alarm ? 1 : eye)));
        clip.addAnimation("lid_" + suffix, new AnimationChannel(AnimationChannel.Targets.SCALE,
            size(0, lid), size(0.24F, lid), size(0.39F, alarm ? 0.01F : lid)));
    }
}
