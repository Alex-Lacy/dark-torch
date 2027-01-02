package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class StargazersGlassAnimations {
    private StargazersGlassAnimations() {}

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(12F).looping()
            .addAnimation("upperLid", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.12F, 1F)))
            .addAnimation("upperLid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, -0.79F)))
            .addAnimation("lowerLid", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.12F, 1F)))
            .addAnimation("lowerLid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, -0.79F)))
            .addAnimation("yoke", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(3F, 0F, 8F, 0F),
                    rotate(7F, 0F, 2F, 0F),
                    rotate(10F, 0F, -5F, 0F),
                    rotate(12F, 0F, 0F, 0F)))
            .addAnimation("barrel", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(4F, -5F, 0F, 0F),
                    rotate(9F, 3F, 0F, 0F),
                    rotate(12F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition TURN_TO = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("yoke", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.36F, 0F, 3F, 0F),
                    rotate(1.17F, 0F, -69F, 0F),
                    rotate(1.56F, 0F, -63F, 0F),
                    rotate(2F, 0F, -64F, 0F)))
            .addAnimation("barrel", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.48F, -4F, 0F, 0F),
                    rotate(1.32F, 21F, 0F, 0F),
                    rotate(1.73F, 16F, 0F, 0F),
                    rotate(2F, 17F, 0F, 0F)))
            .addAnimation("upperLid", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.12F, 1F),
                    resize(1.12F, 1F, 0.12F, 1F),
                    resize(1.28F, 1F, 1F, 1F),
                    resize(1.38F, 1F, 1F, 1F),
                    resize(1.64F, 1F, 0.12F, 1F),
                    resize(2F, 1F, 0.12F, 1F)))
            .addAnimation("upperLid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, -0.79F)))
            .addAnimation("lowerLid", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.12F, 1F),
                    resize(1.12F, 1F, 0.12F, 1F),
                    resize(1.28F, 1F, 1F, 1F),
                    resize(1.38F, 1F, 1F, 1F),
                    resize(1.64F, 1F, 0.12F, 1F),
                    resize(2F, 1F, 0.12F, 1F)))
            .addAnimation("lowerLid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, -0.79F)))
            .addAnimation("glass", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(1.26F, 0F, 0F, 0F),
                    shift(1.39F, 0F, 0F, 0.6F),
                    shift(2F, 0F, 0F, 0.6F)))
            .build();

    public static final AnimationDefinition FOCUS = AnimationDefinition.Builder.withLength(1.5F).looping()
            .addAnimation("upperLid", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.12F, 1F),
                    resize(0.93F, 1F, 0.12F, 1F),
                    resize(1.1F, 1F, 1F, 1F),
                    resize(1.29F, 1F, 0.12F, 1F),
                    resize(1.5F, 1F, 0.12F, 1F)))
            .addAnimation("upperLid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, -0.79F)))
            .addAnimation("lowerLid", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.12F, 1F),
                    resize(0.93F, 1F, 0.12F, 1F),
                    resize(1.1F, 1F, 1F, 1F),
                    resize(1.29F, 1F, 0.12F, 1F),
                    resize(1.5F, 1F, 0.12F, 1F)))
            .addAnimation("lowerLid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, -0.79F)))
            .addAnimation("yoke", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, -64F, 0F)))
            .addAnimation("barrel", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 17F, 0F, 0F),
                    rotate(0.64F, 14F, 0F, 0F),
                    rotate(1.5F, 17F, 0F, 0F)))
            .addAnimation("glass", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0.6F)))
            .addAnimation("drawtube", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.44F, 0F, 0F, -2.8F),
                    shift(0.75F, 0F, 0F, -2.5F),
                    shift(1F, 0F, 0F, -2.7F),
                    shift(1.5F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.8F).looping()
            .addAnimation("upperLid", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.12F, 1F)))
            .addAnimation("upperLid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, -0.79F)))
            .addAnimation("lowerLid", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    resize(0F, 1F, 0.12F, 1F)))
            .addAnimation("lowerLid", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, -0.79F)))
            .addAnimation("barrel", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.6F, 4F, 0F, 0F),
                    rotate(1.2F, -3F, 0F, 0F),
                    rotate(1.8F, 0F, 0F, 0F)))
            .addAnimation("stand", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.3F, 0.216506F, 0.1F, 0F),
                    shift(0.6F, 0.216506F, 0F, 0F),
                    shift(0.9F, 0F, 0.1F, 0F),
                    shift(1.2F, -0.216506F, 0F, 0F),
                    shift(1.5F, -0.216506F, 0.1F, 0F),
                    shift(1.8F, -0F, 0F, 0F)))
            .addAnimation("thigh0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, -10F, 0F),
                    rotate(0.3F, 19F, 0F, 0F),
                    rotate(0.6F, 0F, 10F, 0F),
                    rotate(0.9F, 0F, 6F, 0F),
                    rotate(1.2F, 0F, 0F, 0F),
                    rotate(1.5F, 0F, -6F, 0F),
                    rotate(1.8F, 0F, -10F, 0F)))
            .addAnimation("shin0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.3F, -46F, 0F, 0F),
                    rotate(0.6F, 0F, 0F, 0F),
                    rotate(0.9F, 0F, 0F, 0F),
                    rotate(1.2F, 0F, 0F, 0F),
                    rotate(1.5F, 0F, 0F, 0F),
                    rotate(1.8F, 0F, 0F, 0F)))
            .addAnimation("thigh1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.3F, 0F, 6F, 0F),
                    rotate(0.6F, 0F, 10F, 0F),
                    rotate(0.9F, 19F, 0F, 0F),
                    rotate(1.2F, 0F, -10F, 0F),
                    rotate(1.5F, 0F, -6F, 0F),
                    rotate(1.8F, 0F, 0F, 0F)))
            .addAnimation("shin1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.3F, 0F, 0F, 0F),
                    rotate(0.6F, 0F, 0F, 0F),
                    rotate(0.9F, -46F, 0F, 0F),
                    rotate(1.2F, 0F, 0F, 0F),
                    rotate(1.5F, 0F, 0F, 0F),
                    rotate(1.8F, 0F, 0F, 0F)))
            .addAnimation("thigh2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 10F, 0F),
                    rotate(0.3F, 0F, 6F, 0F),
                    rotate(0.6F, 0F, 0F, 0F),
                    rotate(0.9F, 0F, -6F, 0F),
                    rotate(1.2F, 0F, -10F, 0F),
                    rotate(1.5F, 19F, 0F, 0F),
                    rotate(1.8F, 0F, 10F, 0F)))
            .addAnimation("shin2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    rotate(0F, 0F, 0F, 0F),
                    rotate(0.3F, 0F, 0F, 0F),
                    rotate(0.6F, 0F, 0F, 0F),
                    rotate(0.9F, 0F, 0F, 0F),
                    rotate(1.2F, 0F, 0F, 0F),
                    rotate(1.5F, -46F, 0F, 0F),
                    rotate(1.8F, 0F, 0F, 0F)))
            .build();

    private static Keyframe resize(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe rotate(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe shift(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }
}
