package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class SunMaskAnimations {
    private SunMaskAnimations() {}

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(7F).looping()
            .addAnimation("flower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(2F, -5F, 4F, 2F),
                    rotate(5F, 2F, -4F, -3F),
                    rotate(7F, 0F, 0F, 0F)))
            .addAnimation("east", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(4F, 0F, 0F, -12F),
                    rotate(7F, 0F, 0F, 0F)))
            .addAnimation("west", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(2F, 0F, 0F, 12F),
                    rotate(7F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition TURN_TO = AnimationDefinition.Builder.withLength(2.5F)
            .addAnimation("flower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.5F, -4F, 5F, -4F),
                    rotate(1.62F, 13F, -51F, 8F),
                    rotate(2.14F, 25F, -58F, -2F),
                    rotate(2.5F, 22F, -56F, 0F)))
            .addAnimation("stalk", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.8F, 0F, 0F, 4F),
                    rotate(1.8F, -4F, 0F, -3F),
                    rotate(2.5F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition OPEN = AnimationDefinition.Builder.withLength(1F)
            .addAnimation("flower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 22F, -56F, 0F)))
            .addAnimation("dawn", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 1F, 1F),
                    resize(0.28F, 1F, 1F, 1F),
                    resize(0.63F, 1F, 0.15F, 1F),
                    resize(1F, 1F, 0.035F, 1F)))
            .addAnimation("dusk", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 1F, 1F),
                    resize(0.34F, 1F, 1F, 1F),
                    resize(0.69F, 1F, 0.15F, 1F),
                    resize(1F, 1F, 0.035F, 1F)))
            .build();

    public static final AnimationDefinition BEAT = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("flower", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 22F, -56F, 0F)))
            .addAnimation("dawn", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.035F, 1F)))
            .addAnimation("dusk", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.035F, 1F)))
            .addAnimation("stalk", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 1F, 1F),
                    resize(0.12F, 1.115F, 1.065F, 1.115F),
                    resize(0.26F, 1.0138F, 1.0078F, 1.0138F),
                    resize(0.4F, 1.0736F, 1.0416F, 1.0736F),
                    resize(0.65F, 0.9862F, 0.9922F, 0.9862F),
                    resize(1F, 1F, 1F, 1F)))
            .addAnimation("east", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.12F, 0F, 0F, 12F),
                    rotate(0.26F, 0F, 0F, 1.44F),
                    rotate(0.4F, 0F, 0F, 7.68F),
                    rotate(0.65F, 0F, 0F, -1.44F),
                    rotate(1F, 0F, 0F, 0F)))
            .addAnimation("west", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.12F, 0F, 0F, -12F),
                    rotate(0.26F, 0F, 0F, -1.44F),
                    rotate(0.4F, 0F, 0F, -7.68F),
                    rotate(0.65F, 0F, 0F, 1.44F),
                    rotate(1F, 0F, 0F, 0F)))
            .build();

    private static Keyframe resize(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe rotate(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }
}
