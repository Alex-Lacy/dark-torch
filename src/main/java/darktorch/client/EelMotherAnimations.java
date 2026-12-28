package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class EelMotherAnimations {
    private static Keyframe angle(float t, float pitch) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(pitch, 0, 0), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe shift(float t, float up, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(0, up, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static AnimationChannel empty() {
        return new AnimationChannel(AnimationChannel.Targets.SCALE,
            new Keyframe(0, KeyframeAnimations.scaleVec(0.01F, 0.01F, 0.01F), AnimationChannel.Interpolations.LINEAR));
    }

    private static Keyframe bend(float duration, float phase, float amplitude, int step) {
        float yaw = amplitude * (float) Math.sin(step * 0.78539816F - phase);
        return new Keyframe(duration * step / 8.0F, KeyframeAnimations.degreeVec(0, yaw, 0),
            AnimationChannel.Interpolations.CATMULLROM);
    }

    private static AnimationChannel wave(float d, float p, float a) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            bend(d, p, a, 0), bend(d, p, a, 1), bend(d, p, a, 2),
            bend(d, p, a, 3), bend(d, p, a, 4), bend(d, p, a, 5),
            bend(d, p, a, 6), bend(d, p, a, 7), bend(d, p, a, 8));
    }

    private static AnimationDefinition.Builder swim(AnimationDefinition.Builder b, float d) {
        // The two chains run in opposite directions from the centre.
        for (int i = 1; i <= 3; i++) {
            b.addAnimation("front_" + i, wave(d, (0.5F - i) * 0.55F, -8));
        }
        for (int i = 1; i <= 8; i++) {
            b.addAnimation("back_" + i, wave(d, (i - 0.5F) * 0.55F, 8 + i));
        }
        return b.addAnimation("tip", wave(d, 4.675F, 19));
    }

    public static final AnimationDefinition IDLE = swim(AnimationDefinition.Builder.withLength(5).looping(), 5)
        .addAnimation("egg", empty())
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            angle(0, -4), angle(1.25F, -8), angle(2.5F, -4), angle(3.75F, -6), angle(5, -4)))
        .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            angle(0, 5), angle(1.2F, 16), angle(2.6F, 4), angle(3.9F, 12), angle(5, 5)))
        .build();

    public static final AnimationDefinition HOLDS = swim(AnimationDefinition.Builder.withLength(5).looping(), 5)
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            angle(0, -18), angle(1.25F, -20), angle(2.5F, -18), angle(3.75F, -17), angle(5, -18)))
        .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION, angle(0, 35)))
        .build();

    public static final AnimationDefinition LUNGE = swim(AnimationDefinition.Builder.withLength(3.4F), 3.4F)
        .addAnimation("egg", empty())
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0, 0, 0), shift(0.65F, 4, 15), shift(0.95F, 10, 10), shift(1.7F, 12, 5),
            shift(2, 15, -29), shift(2.25F, 12, -32), shift(2.8F, 6, -10), shift(3.4F, 0, 0)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            angle(0, -4), angle(0.45F, -1), angle(0.95F, -43), angle(1.65F, -40),
            angle(2, -28), angle(2.3F, -32), angle(2.85F, -12), angle(3.4F, -4)))
        .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            angle(0, 5), angle(0.4F, 1), angle(0.95F, 80), angle(1.5F, 74), angle(2, 79),
            angle(2.32F, 69), angle(2.65F, 9), angle(3, 14), angle(3.4F, 5)))
        .addAnimation("inner", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0, 0, 0), shift(1.8F, 0, 0), shift(1.9F, 0, -3), shift(2, 0, -24),
            shift(2.16F, 0, -24), shift(2.4F, 0, -3), shift(2.51F, 0, 0), shift(3.4F, 0, 0)))
        .addAnimation("inner_jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            angle(0, 0), angle(1.78F, 0), angle(1.99F, 35), angle(2.06F, 34),
            angle(2.15F, 0), angle(2.32F, 3), angle(2.5F, 0), angle(3.4F, 0)))
        .build();
}
