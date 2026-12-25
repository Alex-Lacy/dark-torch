package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class SeleniteAnimations {
    private static Keyframe turn(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe shift(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition EMERGE = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, -26F, 0F),
                    shift(0.48F, 0F, -7F, 0F),
                    shift(0.86F, 0F, 17.7F, 0F),
                    shift(1.1F, 0F, 18F, 0F),
                    shift(1.55F, 0F, -0.35F, 0F),
                    shift(1.8F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.48F, 8F, 0F, 0F),
                    turn(0.86F, -14F, 0F, 0F),
                    turn(1.1F, 6F, 8F, 0F),
                    turn(1.55F, 3F, -3F, 0F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("rightForeArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, -119F),
                    turn(0.92F, 0F, 0F, -119F),
                    turn(1.28F, 0F, 0F, -32F),
                    turn(1.53F, 0F, 0F, 4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("rightForeBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 99F),
                    turn(0.92F, 0F, 0F, 99F),
                    turn(1.28F, 0F, 0F, 54F),
                    turn(1.53F, 0F, 0F, -6F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("rightMidArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, -119F),
                    turn(0.945F, 0F, 0F, -119F),
                    turn(1.305F, 0F, 0F, -32F),
                    turn(1.53F, 0F, 0F, 4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("rightMidBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 99F),
                    turn(0.945F, 0F, 0F, 99F),
                    turn(1.305F, 0F, 0F, 54F),
                    turn(1.53F, 0F, 0F, -6F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("rightHindArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, -119F),
                    turn(0.97F, 0F, 0F, -119F),
                    turn(1.33F, 0F, 0F, -32F),
                    turn(1.53F, 0F, 0F, 4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("rightHindBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 99F),
                    turn(0.97F, 0F, 0F, 99F),
                    turn(1.33F, 0F, 0F, 54F),
                    turn(1.53F, 0F, 0F, -6F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("leftForeArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 119F),
                    turn(0.92F, 0F, 0F, 119F),
                    turn(1.28F, 0F, 0F, 32F),
                    turn(1.53F, 0F, 0F, -4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("leftForeBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, -99F),
                    turn(0.92F, 0F, 0F, -99F),
                    turn(1.28F, 0F, 0F, -54F),
                    turn(1.53F, 0F, 0F, 6F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("leftMidArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 119F),
                    turn(0.945F, 0F, 0F, 119F),
                    turn(1.305F, 0F, 0F, 32F),
                    turn(1.53F, 0F, 0F, -4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("leftMidBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, -99F),
                    turn(0.945F, 0F, 0F, -99F),
                    turn(1.305F, 0F, 0F, -54F),
                    turn(1.53F, 0F, 0F, 6F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("leftHindArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 119F),
                    turn(0.97F, 0F, 0F, 119F),
                    turn(1.33F, 0F, 0F, 32F),
                    turn(1.53F, 0F, 0F, -4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("leftHindBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, -99F),
                    turn(0.97F, 0F, 0F, -99F),
                    turn(1.33F, 0F, 0F, -54F),
                    turn(1.53F, 0F, 0F, 6F),
                    turn(1.8F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(4F).looping()
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.65F, -6F, 5F, 4F),
                    turn(1.2F, -9F, 20F, 12F),
                    turn(1.6F, -7F, 21F, 9F),
                    turn(2.45F, 4F, -14F, -7F),
                    turn(3F, 3F, -12F, -4F),
                    turn(3.6F, -2F, 2F, 1F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(1.25F, 0F, 1F, 0F),
                    shift(2.7F, 0F, -0.55F, 0F),
                    shift(4F, 0F, 0F, 0F)))
            .addAnimation("rightRim", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 0F, 0F, -8F),
                    turn(1.4F, 0F, 0F, -28F),
                    turn(2.8F, 0F, 0F, -4F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("rightPalp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.4F, 0F, 0F, 16F),
                    turn(1.9F, 0F, 0F, -7F),
                    turn(3.2F, 0F, 0F, 9F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("leftRim", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 0F, 0F, 8F),
                    turn(1.4F, 0F, 0F, 28F),
                    turn(2.8F, 0F, 0F, 4F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("leftPalp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.4F, 0F, 0F, -16F),
                    turn(1.9F, 0F, 0F, 7F),
                    turn(3.2F, 0F, 0F, -9F),
                    turn(4F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition MOVE = AnimationDefinition.Builder.withLength(0.5F).looping()
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, 0F, -4F),
                    turn(0.125F, -3F, 4F, 0F),
                    turn(0.25F, 4F, 0F, 4F),
                    turn(0.375F, -3F, -4F, 0F),
                    turn(0.5F, 4F, 0F, -4F)))
            .addAnimation("rightFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 25F, 0F),
                    turn(0.0625F, 0F, 17.6777F, 0F),
                    turn(0.125F, 0F, 0F, 0F),
                    turn(0.1875F, 0F, -17.6777F, 0F),
                    turn(0.25F, 0F, -25F, 0F),
                    turn(0.3125F, 0F, -17.6777F, 0F),
                    turn(0.375F, 0F, 0F, 0F),
                    turn(0.4375F, 0F, 17.6777F, 0F),
                    turn(0.5F, 0F, 25F, 0F)))
            .addAnimation("rightForeArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.0625F, 0F, 0F, 0F),
                    turn(0.125F, 0F, 0F, 0F),
                    turn(0.1875F, 0F, 0F, 0F),
                    turn(0.25F, 0F, 0F, 0F),
                    turn(0.3125F, 0F, 0F, 13.435F),
                    turn(0.375F, 0F, 0F, 19F),
                    turn(0.4375F, 0F, 0F, 13.435F),
                    turn(0.5F, 0F, 0F, 0F)))
            .addAnimation("rightMid", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -21F, 0F),
                    turn(0.0625F, 0F, -14.8492F, 0F),
                    turn(0.125F, 0F, 0F, 0F),
                    turn(0.1875F, 0F, 14.8492F, 0F),
                    turn(0.25F, 0F, 21F, 0F),
                    turn(0.3125F, 0F, 14.8492F, 0F),
                    turn(0.375F, 0F, 0F, 0F),
                    turn(0.4375F, 0F, -14.8492F, 0F),
                    turn(0.5F, 0F, -21F, 0F)))
            .addAnimation("rightMidArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.0625F, 0F, 0F, 13.435F),
                    turn(0.125F, 0F, 0F, 19F),
                    turn(0.1875F, 0F, 0F, 13.435F),
                    turn(0.25F, 0F, 0F, 0F),
                    turn(0.3125F, 0F, 0F, 0F),
                    turn(0.375F, 0F, 0F, 0F),
                    turn(0.4375F, 0F, 0F, 0F),
                    turn(0.5F, 0F, 0F, 0F)))
            .addAnimation("rightHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 25F, 0F),
                    turn(0.0625F, 0F, 17.6777F, 0F),
                    turn(0.125F, 0F, 0F, 0F),
                    turn(0.1875F, 0F, -17.6777F, 0F),
                    turn(0.25F, 0F, -25F, 0F),
                    turn(0.3125F, 0F, -17.6777F, 0F),
                    turn(0.375F, 0F, 0F, 0F),
                    turn(0.4375F, 0F, 17.6777F, 0F),
                    turn(0.5F, 0F, 25F, 0F)))
            .addAnimation("rightHindArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.0625F, 0F, 0F, 0F),
                    turn(0.125F, 0F, 0F, 0F),
                    turn(0.1875F, 0F, 0F, 0F),
                    turn(0.25F, 0F, 0F, 0F),
                    turn(0.3125F, 0F, 0F, 13.435F),
                    turn(0.375F, 0F, 0F, 19F),
                    turn(0.4375F, 0F, 0F, 13.435F),
                    turn(0.5F, 0F, 0F, 0F)))
            .addAnimation("leftFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 25F, 0F),
                    turn(0.0625F, 0F, 17.6777F, 0F),
                    turn(0.125F, 0F, 0F, 0F),
                    turn(0.1875F, 0F, -17.6777F, 0F),
                    turn(0.25F, 0F, -25F, 0F),
                    turn(0.3125F, 0F, -17.6777F, 0F),
                    turn(0.375F, 0F, 0F, 0F),
                    turn(0.4375F, 0F, 17.6777F, 0F),
                    turn(0.5F, 0F, 25F, 0F)))
            .addAnimation("leftForeArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.0625F, 0F, 0F, -13.435F),
                    turn(0.125F, 0F, 0F, -19F),
                    turn(0.1875F, 0F, 0F, -13.435F),
                    turn(0.25F, 0F, 0F, 0F),
                    turn(0.3125F, 0F, 0F, 0F),
                    turn(0.375F, 0F, 0F, 0F),
                    turn(0.4375F, 0F, 0F, 0F),
                    turn(0.5F, 0F, 0F, 0F)))
            .addAnimation("leftMid", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -21F, 0F),
                    turn(0.0625F, 0F, -14.8492F, 0F),
                    turn(0.125F, 0F, 0F, 0F),
                    turn(0.1875F, 0F, 14.8492F, 0F),
                    turn(0.25F, 0F, 21F, 0F),
                    turn(0.3125F, 0F, 14.8492F, 0F),
                    turn(0.375F, 0F, 0F, 0F),
                    turn(0.4375F, 0F, -14.8492F, 0F),
                    turn(0.5F, 0F, -21F, 0F)))
            .addAnimation("leftMidArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.0625F, 0F, 0F, 0F),
                    turn(0.125F, 0F, 0F, 0F),
                    turn(0.1875F, 0F, 0F, 0F),
                    turn(0.25F, 0F, 0F, 0F),
                    turn(0.3125F, 0F, 0F, -13.435F),
                    turn(0.375F, 0F, 0F, -19F),
                    turn(0.4375F, 0F, 0F, -13.435F),
                    turn(0.5F, 0F, 0F, 0F)))
            .addAnimation("leftHind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 25F, 0F),
                    turn(0.0625F, 0F, 17.6777F, 0F),
                    turn(0.125F, 0F, 0F, 0F),
                    turn(0.1875F, 0F, -17.6777F, 0F),
                    turn(0.25F, 0F, -25F, 0F),
                    turn(0.3125F, 0F, -17.6777F, 0F),
                    turn(0.375F, 0F, 0F, 0F),
                    turn(0.4375F, 0F, 17.6777F, 0F),
                    turn(0.5F, 0F, 25F, 0F)))
            .addAnimation("leftHindArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.0625F, 0F, 0F, -13.435F),
                    turn(0.125F, 0F, 0F, -19F),
                    turn(0.1875F, 0F, 0F, -13.435F),
                    turn(0.25F, 0F, 0F, 0F),
                    turn(0.3125F, 0F, 0F, 0F),
                    turn(0.375F, 0F, 0F, 0F),
                    turn(0.4375F, 0F, 0F, 0F),
                    turn(0.5F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition STRIKE = AnimationDefinition.Builder.withLength(1F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.14F, 0F, 1F, 1F),
                    shift(0.24F, 0F, 1.4F, 3F),
                    shift(0.36F, 0F, -0.4F, 0F),
                    shift(0.45F, 0F, -0.2F, 0F),
                    shift(0.68F, 0F, 0.5F, 0F),
                    shift(1F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, -24F, 0F, 7F),
                    turn(0.24F, -28F, 0F, 10F),
                    turn(0.36F, 19F, 0F, -3F),
                    turn(0.45F, 11F, 0F, -4F),
                    turn(0.68F, -5F, 0F, 1F),
                    turn(1F, 0F, 0F, 0F)))
            .addAnimation("rightFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, 0F, 24F, 0F),
                    turn(0.24F, 0F, 28F, 0F),
                    turn(0.36F, 0F, -34F, 0F),
                    turn(0.45F, 0F, -31F, 0F),
                    turn(0.68F, 0F, -5F, 0F),
                    turn(1F, 0F, 0F, 0F)))
            .addAnimation("rightForeArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, 0F, 0F, 17F),
                    turn(0.24F, 0F, 0F, 21F),
                    turn(0.36F, 0F, 0F, -12F),
                    turn(0.45F, 0F, 0F, -9F),
                    turn(0.68F, 0F, 0F, -2F),
                    turn(1F, 0F, 0F, 0F)))
            .addAnimation("rightForeBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, 0F, 0F, 42F),
                    turn(0.24F, 0F, 0F, 49F),
                    turn(0.36F, 0F, 0F, 34F),
                    turn(0.45F, 0F, 0F, 31F),
                    turn(0.68F, 0F, 0F, 26F),
                    turn(1F, 0F, 0F, 0F)))
            .addAnimation("rightRim", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, 0F, 0F, -44F),
                    turn(0.24F, 0F, 0F, -54F),
                    turn(0.36F, 0F, 0F, -12F),
                    turn(0.45F, 0F, 0F, -5F),
                    turn(0.68F, 0F, 0F, -19F),
                    turn(1F, 0F, 0F, 0F)))
            .addAnimation("leftFore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, 0F, -24F, 0F),
                    turn(0.24F, 0F, -28F, 0F),
                    turn(0.36F, 0F, 34F, 0F),
                    turn(0.45F, 0F, 31F, 0F),
                    turn(0.68F, 0F, 5F, 0F),
                    turn(1F, 0F, 0F, 0F)))
            .addAnimation("leftForeArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, 0F, 0F, -17F),
                    turn(0.24F, 0F, 0F, -21F),
                    turn(0.36F, 0F, 0F, 12F),
                    turn(0.45F, 0F, 0F, 9F),
                    turn(0.68F, 0F, 0F, 2F),
                    turn(1F, 0F, 0F, 0F)))
            .addAnimation("leftForeBlade", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, 0F, 0F, -42F),
                    turn(0.24F, 0F, 0F, -49F),
                    turn(0.36F, 0F, 0F, -34F),
                    turn(0.45F, 0F, 0F, -31F),
                    turn(0.68F, 0F, 0F, -26F),
                    turn(1F, 0F, 0F, 0F)))
            .addAnimation("leftRim", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.14F, 0F, 0F, 44F),
                    turn(0.24F, 0F, 0F, 54F),
                    turn(0.36F, 0F, 0F, 12F),
                    turn(0.45F, 0F, 0F, 5F),
                    turn(0.68F, 0F, 0F, 19F),
                    turn(1F, 0F, 0F, 0F)))
            .build();
}
