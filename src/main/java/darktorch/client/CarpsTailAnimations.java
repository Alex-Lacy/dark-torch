package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class CarpsTailAnimations {
    private CarpsTailAnimations() {}

    private static Keyframe bend(float time, float angle) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(angle, 0, 0),
            AnimationChannel.Interpolations.CATMULLROM);
    }

    private static AnimationChannel wave(float period, float a, float b, float c, float d) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            bend(0, a), bend(period * 0.25F, b), bend(period * 0.5F, c),
            bend(period * 0.75F, d), bend(period, a));
    }

    private static Keyframe spread(float time, float width) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(width, 1, 1),
            AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition HANG = AnimationDefinition.Builder.withLength(4).looping()
        .addAnimation("hips", wave(4, 0, 5, 0, -5))
        .addAnimation("tail1", wave(4, -4, 8, 10, -2))
        .addAnimation("tail2", wave(4, -7, 1, 15, 7))
        .addAnimation("tail3", wave(4, -3, -12, 7, 16))
        .addAnimation("fluke", wave(4, 15, -15, -19, 11))
        .addAnimation("fluke", new AnimationChannel(AnimationChannel.Targets.SCALE,
            spread(0, 1), spread(1, 0.84F), spread(2, 1), spread(3, 0.9F), spread(4, 1)))
        .build();

    public static final AnimationDefinition SWIM = AnimationDefinition.Builder.withLength(1).looping()
        .addAnimation("hips", wave(1, 0, 7, 0, -7))
        .addAnimation("tail1", wave(1, -8, 8, 8, -8))
        .addAnimation("tail2", wave(1, -15, 0, 15, 0))
        .addAnimation("tail3", wave(1, -14, -14, 14, 14))
        .addAnimation("fluke", wave(1, 0, -25, 0, 25))
        .build();

    // A slow lift followed by a short slap and a smaller rebound at the tips.
    private static AnimationChannel slap(float rest, float lift, float peak, float hit, float bounce) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            bend(0, rest), bend(0.25F, lift), bend(0.45F, peak), bend(0.6F, hit),
            bend(0.68F, bounce), bend(0.8F, rest));
    }

    public static final AnimationDefinition FLOP = AnimationDefinition.Builder.withLength(0.8F).looping()
        .addAnimation("hips", slap(-88, -95, -93, -88, -89))
        .addAnimation("dorsal", slap(-61, -58, -54, -64, -62))
        .addAnimation("tail1", slap(-2, -12, -5, -2, -2))
        .addAnimation("tail2", slap(0, -8, -16, 1, -3))
        .addAnimation("tail3", slap(0, 10, -21, 2, -6))
        .addAnimation("fluke", slap(0, 19, -7, 3, -14))
        .build();
}
