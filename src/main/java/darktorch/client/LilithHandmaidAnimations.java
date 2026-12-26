package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class LilithHandmaidAnimations {
    private LilithHandmaidAnimations() {}

    private static Keyframe turn(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe shift(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition SIT = AnimationDefinition.Builder.withLength(6.8F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(2.0F, -2.0F, 1.0F, 0.0F),
                    turn(4.0F, 0.0F, 0.0F, 0.6F),
                    turn(5.7F, -1.0F, 0.0F, 0.0F),
                    turn(6.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(1.8F, 2.0F, -4.0F, -2.0F),
                    turn(3.5F, 6.0F, -6.0F, -1.0F),
                    turn(5.6F, 2.0F, 2.0F, 1.0F),
                    turn(6.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(2.0F, 4.0F, 0.0F, 0.0F),
                    turn(4.6F, 22.0F, 0.0F, 0.0F),
                    turn(5.1F, 7.0F, 0.0F, 0.0F),
                    turn(6.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(1.86F, -1.7F, 0.6F, 1.0F),
                    turn(3.56F, -5.1F, 0.9F, 0.5F),
                    turn(5.66F, -1.7F, -0.3F, -0.5F),
                    turn(6.8F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(1.94F, -0.7F, 0.8F, 1.0F),
                    turn(3.64F, -2.1F, 1.2F, 0.5F),
                    turn(5.74F, -0.7F, -0.4F, -0.5F),
                    turn(6.8F, -0.0F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition SNUFF = AnimationDefinition.Builder.withLength(1.85F)
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.318F, 7.0F, -12.0F, 4.0F),
                    turn(0.53F, 1.0F, -9.0F, 1.0F),
                    turn(0.85F, 4.0F, -5.0F, 0.0F),
                    turn(1.17F, 8.0F, -3.0F, -2.0F),
                    turn(1.85F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.53F, -4.0F, 5.0F, -3.0F),
                    turn(0.85F, 6.0F, 9.0F, 2.0F),
                    turn(1.2F, 3.0F, 6.0F, 2.0F),
                    turn(1.85F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.2279F, -17.0F, -7.0F, -15.0F),
                    turn(0.53F, -44.0F, -4.0F, -10.0F),
                    turn(0.72F, -53.0F, 1.0F, -6.0F),
                    turn(0.85F, -85.0F, 4.0F, 4.0F),
                    turn(1.07F, -81.0F, 3.0F, 2.0F),
                    turn(1.42F, -48.0F, -6.0F, -6.0F),
                    turn(1.85F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.2279F, -9.0F, -18.0F, 0.0F),
                    turn(0.53F, -2.0F, -19.0F, -7.0F),
                    turn(0.72F, 12.0F, -17.0F, -5.0F),
                    turn(0.85F, 70.0F, -22.0F, 0.0F),
                    turn(1.07F, 64.0F, -23.0F, 0.0F),
                    turn(1.42F, 12.0F, -11.0F, 0.0F),
                    turn(1.85F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.2279F, -13.0F, 0.0F, 0.0F),
                    turn(0.53F, -36.0F, 0.0F, -15.0F),
                    turn(0.72F, -26.0F, 0.0F, -10.0F),
                    turn(0.85F, -4.0F, 0.0F, 0.0F),
                    turn(1.07F, 12.0F, 0.0F, 3.0F),
                    turn(1.42F, 29.0F, 0.0F, 0.0F),
                    turn(1.85F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.2915F, 26.0F, 0.0F, 0.0F),
                    turn(0.53F, -19.0F, 0.0F, 0.0F),
                    turn(0.85F, -17.0F, 0.0F, 0.0F),
                    turn(1.21F, 5.0F, 0.0F, 0.0F),
                    turn(1.85F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftFingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.53F, 51.0F, 0.0F, 0.0F),
                    turn(0.85F, 73.0F, 0.0F, 0.0F),
                    turn(1.26F, 40.0F, 0.0F, 0.0F),
                    turn(1.85F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.378F, -5.95F, 1.8F, -2.0F),
                    turn(0.59F, -0.85F, 1.35F, -0.5F),
                    turn(0.91F, -3.4F, 0.75F, -0.0F),
                    turn(1.23F, -6.8F, 0.45F, 1.0F),
                    turn(1.85F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.458F, -2.45F, 2.4F, -2.0F),
                    turn(0.67F, -0.35F, 1.8F, -0.5F),
                    turn(0.99F, -1.4F, 1.0F, -0.0F),
                    turn(1.31F, -2.8F, 0.6F, 1.0F),
                    turn(1.85F, -0.0F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition POINT = AnimationDefinition.Builder.withLength(3.0F)
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.78F, 7.0F, -12.0F, 4.0F),
                    turn(1.3F, 1.0F, -9.0F, 1.0F),
                    turn(1.96F, 4.0F, -5.0F, 0.0F),
                    turn(2.28F, 8.0F, -3.0F, -2.0F),
                    turn(3.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(1.3F, -4.0F, 5.0F, -3.0F),
                    turn(1.96F, 6.0F, 9.0F, 2.0F),
                    turn(2.31F, 3.0F, 6.0F, 2.0F),
                    turn(3.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.5F, -22.0F, -4.0F, -10.0F),
                    turn(1.1F, -74.0F, 2.0F, 0.0F),
                    turn(1.3F, -80.0F, 3.0F, 2.0F),
                    turn(1.6F, -82.0F, 2.0F, 2.0F),
                    turn(1.82F, -72.0F, 0.0F, -2.0F),
                    turn(1.96F, -89.0F, 4.0F, 4.0F),
                    turn(2.18F, -85.0F, 3.0F, 2.0F),
                    turn(2.53F, -48.0F, -6.0F, -6.0F),
                    turn(3.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.5F, 8.0F, -12.0F, 0.0F),
                    turn(1.1F, 58.0F, -22.0F, 0.0F),
                    turn(1.3F, 66.0F, -23.0F, 0.0F),
                    turn(1.6F, 67.0F, -23.0F, 0.0F),
                    turn(1.82F, 46.0F, -21.0F, 0.0F),
                    turn(1.96F, 75.0F, -24.0F, 0.0F),
                    turn(2.18F, 66.0F, -23.0F, 0.0F),
                    turn(2.53F, 12.0F, -11.0F, 0.0F),
                    turn(3.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.5F, -10.0F, 0.0F, 0.0F),
                    turn(1.3F, 2.0F, 0.0F, 0.0F),
                    turn(1.6F, 4.0F, 0.0F, 0.0F),
                    turn(1.82F, -14.0F, 0.0F, 0.0F),
                    turn(1.96F, 5.0F, 0.0F, 0.0F),
                    turn(2.2F, 14.0F, 0.0F, 3.0F),
                    turn(2.53F, 26.0F, 0.0F, 0.0F),
                    turn(3.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.715F, 26.0F, 0.0F, 0.0F),
                    turn(1.3F, -19.0F, 0.0F, 0.0F),
                    turn(1.96F, -17.0F, 0.0F, 0.0F),
                    turn(2.32F, 5.0F, 0.0F, 0.0F),
                    turn(3.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftFingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(1.3F, 51.0F, 0.0F, 0.0F),
                    turn(1.96F, 73.0F, 0.0F, 0.0F),
                    turn(2.37F, 40.0F, 0.0F, 0.0F),
                    turn(3.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.84F, -5.95F, 1.8F, -2.0F),
                    turn(1.36F, -0.85F, 1.35F, -0.5F),
                    turn(2.02F, -3.4F, 0.75F, -0.0F),
                    turn(2.34F, -6.8F, 0.45F, 1.0F),
                    turn(3.0F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.92F, -2.45F, 2.4F, -2.0F),
                    turn(1.44F, -0.35F, 1.8F, -0.5F),
                    turn(2.1F, -1.4F, 1.0F, -0.0F),
                    turn(2.42F, -2.8F, 0.6F, 1.0F),
                    turn(3.0F, -0.0F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition BECKON = AnimationDefinition.Builder.withLength(2.05F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.5F, 4.0F, 0.0F, 0.0F),
                    turn(1.22F, -5.0F, -3.0F, 1.0F),
                    turn(1.68F, -2.0F, 1.0F, 0.0F),
                    turn(2.05F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.65F, 6.0F, 8.0F, 3.0F),
                    turn(1.16F, -5.0F, -2.0F, 1.0F),
                    turn(1.6F, 2.0F, -5.0F, -2.0F),
                    turn(2.05F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.34F, -20.0F, 6.0F, 14.0F),
                    turn(0.77F, -55.0F, 4.0F, 5.0F),
                    turn(1.0F, -43.0F, 3.0F, 7.0F),
                    turn(1.32F, -31.0F, 0.0F, 11.0F),
                    turn(1.67F, -20.0F, 0.0F, 8.0F),
                    turn(2.05F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.34F, 5.0F, 12.0F, 0.0F),
                    turn(0.77F, 23.0F, 18.0F, 0.0F),
                    turn(1.0F, 7.0F, 12.0F, 0.0F),
                    turn(1.32F, -5.0F, 15.0F, 0.0F),
                    turn(1.67F, 1.0F, 10.0F, 0.0F),
                    turn(2.05F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.34F, 10.0F, 0.0F, -35.0F),
                    turn(0.77F, 18.0F, 0.0F, -165.0F),
                    turn(1.0F, -17.0F, 0.0F, -178.0F),
                    turn(1.32F, -21.0F, 0.0F, -146.0F),
                    turn(1.67F, 6.0F, 0.0F, -50.0F),
                    turn(2.05F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.75F, -17.0F, 0.0F, 0.0F),
                    turn(0.88F, -10.0F, 0.0F, 0.0F),
                    turn(1.0F, 79.0F, 0.0F, 0.0F),
                    turn(1.24F, 65.0F, 0.0F, 0.0F),
                    turn(1.58F, 12.0F, 0.0F, 0.0F),
                    turn(2.05F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightFingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.75F, -17.0F, 0.0F, 0.0F),
                    turn(0.935F, -10.0F, 0.0F, 0.0F),
                    turn(1.055F, 79.0F, 0.0F, 0.0F),
                    turn(1.24F, 65.0F, 0.0F, 0.0F),
                    turn(1.58F, 12.0F, 0.0F, 0.0F),
                    turn(2.05F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.71F, -5.1F, -1.2F, -1.5F),
                    turn(1.22F, 4.25F, 0.3F, -0.5F),
                    turn(1.66F, -1.7F, 0.75F, 1.0F),
                    turn(2.05F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.79F, -2.1F, -1.6F, -1.5F),
                    turn(1.3F, 1.75F, 0.4F, -0.5F),
                    turn(1.74F, -0.7F, 1.0F, 1.0F),
                    turn(2.05F, -0.0F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition BECKON_BOTH = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.5F, 4.0F, 0.0F, 0.0F),
                    turn(1.22F, -5.0F, -3.0F, 1.0F),
                    turn(1.68F, -2.0F, 1.0F, 0.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.65F, 6.0F, 8.0F, 3.0F),
                    turn(1.16F, -5.0F, -2.0F, 1.0F),
                    turn(1.6F, 2.0F, -5.0F, -2.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.59F, -20.0F, -6.0F, -14.0F),
                    turn(1.02F, -55.0F, -4.0F, -5.0F),
                    turn(1.25F, -43.0F, -3.0F, -7.0F),
                    turn(1.57F, -31.0F, 0.0F, -11.0F),
                    turn(1.92F, -20.0F, 0.0F, -8.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.59F, 5.0F, -12.0F, 0.0F),
                    turn(1.02F, 23.0F, -18.0F, 0.0F),
                    turn(1.25F, 7.0F, -12.0F, 0.0F),
                    turn(1.57F, -5.0F, -15.0F, 0.0F),
                    turn(1.92F, 1.0F, -10.0F, 0.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.59F, 10.0F, 0.0F, 35.0F),
                    turn(1.02F, 18.0F, 0.0F, 165.0F),
                    turn(1.25F, -17.0F, 0.0F, 178.0F),
                    turn(1.57F, -21.0F, 0.0F, 146.0F),
                    turn(1.92F, 6.0F, 0.0F, 50.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(1.0F, -17.0F, 0.0F, 0.0F),
                    turn(1.13F, -10.0F, 0.0F, 0.0F),
                    turn(1.25F, 79.0F, 0.0F, 0.0F),
                    turn(1.49F, 65.0F, 0.0F, 0.0F),
                    turn(1.83F, 12.0F, 0.0F, 0.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftFingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(1.0F, -17.0F, 0.0F, 0.0F),
                    turn(1.185F, -10.0F, 0.0F, 0.0F),
                    turn(1.305F, 79.0F, 0.0F, 0.0F),
                    turn(1.49F, 65.0F, 0.0F, 0.0F),
                    turn(1.83F, 12.0F, 0.0F, 0.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.39F, -20.0F, 6.0F, 14.0F),
                    turn(0.82F, -55.0F, 4.0F, 5.0F),
                    turn(1.05F, -43.0F, 3.0F, 7.0F),
                    turn(1.37F, -31.0F, 0.0F, 11.0F),
                    turn(1.72F, -20.0F, 0.0F, 8.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.39F, 5.0F, 12.0F, 0.0F),
                    turn(0.82F, 23.0F, 18.0F, 0.0F),
                    turn(1.05F, 7.0F, 12.0F, 0.0F),
                    turn(1.37F, -5.0F, 15.0F, 0.0F),
                    turn(1.72F, 1.0F, 10.0F, 0.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.39F, 10.0F, 0.0F, -35.0F),
                    turn(0.82F, 18.0F, 0.0F, -165.0F),
                    turn(1.05F, -17.0F, 0.0F, -178.0F),
                    turn(1.37F, -21.0F, 0.0F, -146.0F),
                    turn(1.72F, 6.0F, 0.0F, -50.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.8F, -17.0F, 0.0F, 0.0F),
                    turn(0.93F, -10.0F, 0.0F, 0.0F),
                    turn(1.05F, 79.0F, 0.0F, 0.0F),
                    turn(1.29F, 65.0F, 0.0F, 0.0F),
                    turn(1.63F, 12.0F, 0.0F, 0.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightFingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.8F, -17.0F, 0.0F, 0.0F),
                    turn(0.985F, -10.0F, 0.0F, 0.0F),
                    turn(1.105F, 79.0F, 0.0F, 0.0F),
                    turn(1.29F, 65.0F, 0.0F, 0.0F),
                    turn(1.63F, 12.0F, 0.0F, 0.0F),
                    turn(2.4F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.71F, -5.1F, -1.2F, -1.5F),
                    turn(1.22F, 4.25F, 0.3F, -0.5F),
                    turn(1.66F, -1.7F, 0.75F, 1.0F),
                    turn(2.4F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.79F, -2.1F, -1.6F, -1.5F),
                    turn(1.3F, 1.75F, 0.4F, -0.5F),
                    turn(1.74F, -0.7F, 1.0F, 1.0F),
                    turn(2.4F, -0.0F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition DISMISS = AnimationDefinition.Builder.withLength(1.7F)
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.52F, 3.0F, 18.0F, -3.0F),
                    turn(0.84F, -4.0F, -21.0F, 4.0F),
                    turn(1.18F, 0.0F, -13.0F, 1.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.57F, -2.0F, 7.0F, -1.0F),
                    turn(0.85F, 1.0F, -9.0F, 1.0F),
                    turn(1.1F, 0.0F, -3.0F, 0.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.32F, -24.0F, 0.0F, -4.0F),
                    turn(0.62F, -53.0F, 24.0F, 3.0F),
                    turn(0.8F, -69.0F, -25.0F, -5.0F),
                    turn(0.93F, -55.0F, -43.0F, -12.0F),
                    turn(1.26F, -27.0F, -16.0F, -11.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.32F, -6.0F, 3.0F, 0.0F),
                    turn(0.62F, 17.0F, 12.0F, 0.0F),
                    turn(0.8F, 44.0F, -41.0F, 0.0F),
                    turn(0.93F, 41.0F, -47.0F, 0.0F),
                    turn(1.26F, 9.0F, -21.0F, 0.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.32F, 6.0F, 0.0F, 30.0F),
                    turn(0.62F, 7.0F, 9.0F, 65.0F),
                    turn(0.8F, 5.0F, -15.0F, 81.0F),
                    turn(0.93F, 14.0F, -20.0F, 86.0F),
                    turn(1.26F, 18.0F, -4.0F, 31.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftFingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.57F, 14.0F, 0.0F, 0.0F),
                    turn(0.8F, -33.0F, 0.0F, 0.0F),
                    turn(1.08F, -19.0F, 0.0F, 0.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.58F, -2.55F, -2.7F, 1.5F),
                    turn(0.9F, 3.4F, 3.15F, -2.0F),
                    turn(1.24F, -0.0F, 1.95F, -0.5F),
                    turn(1.7F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.66F, -1.05F, -3.6F, 1.5F),
                    turn(0.98F, 1.4F, 4.2F, -2.0F),
                    turn(1.32F, -0.0F, 2.6F, -0.5F),
                    turn(1.7F, -0.0F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition DISMISS_AWAY = AnimationDefinition.Builder.withLength(1.7F)
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.55F, 0.0F, -7.0F, 1.0F),
                    turn(0.8F, 1.0F, 9.0F, -1.0F),
                    turn(1.12F, 0.0F, 6.0F, 0.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.57F, -2.0F, 7.0F, -1.0F),
                    turn(0.85F, 1.0F, -9.0F, 1.0F),
                    turn(1.1F, 0.0F, -3.0F, 0.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.32F, -24.0F, 0.0F, -4.0F),
                    turn(0.62F, -53.0F, 24.0F, 3.0F),
                    turn(0.8F, -69.0F, -25.0F, -5.0F),
                    turn(0.93F, -55.0F, -43.0F, -12.0F),
                    turn(1.26F, -27.0F, -16.0F, -11.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.32F, -6.0F, 3.0F, 0.0F),
                    turn(0.62F, 17.0F, 12.0F, 0.0F),
                    turn(0.8F, 44.0F, -41.0F, 0.0F),
                    turn(0.93F, 41.0F, -47.0F, 0.0F),
                    turn(1.26F, 9.0F, -21.0F, 0.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.32F, 6.0F, 0.0F, 30.0F),
                    turn(0.62F, 7.0F, 9.0F, 65.0F),
                    turn(0.8F, 5.0F, -15.0F, 81.0F),
                    turn(0.93F, 14.0F, -20.0F, 86.0F),
                    turn(1.26F, 18.0F, -4.0F, 31.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftFingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.57F, 14.0F, 0.0F, 0.0F),
                    turn(0.8F, -33.0F, 0.0F, 0.0F),
                    turn(1.08F, -19.0F, 0.0F, 0.0F),
                    turn(1.7F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.61F, -0.0F, 1.05F, -0.5F),
                    turn(0.86F, -0.85F, -1.35F, 0.5F),
                    turn(1.18F, -0.0F, -0.9F, -0.0F),
                    turn(1.7F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.69F, -0.0F, 1.4F, -0.5F),
                    turn(0.94F, -0.35F, -1.8F, 0.5F),
                    turn(1.26F, -0.0F, -1.2F, -0.0F),
                    turn(1.7F, -0.0F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition DISMISS_LAP = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.57F, -2.0F, 3.0F, -1.0F),
                    turn(0.85F, 1.0F, -4.0F, 1.0F),
                    turn(1.1F, 0.0F, -3.0F, 0.0F),
                    turn(1.5F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.6F, -9.0F, 0.0F, 2.0F),
                    turn(0.8F, -6.0F, 0.0F, 1.0F),
                    turn(0.94F, -3.0F, 0.0F, 0.0F),
                    turn(1.5F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.6F, -5.0F, 11.0F, 0.0F),
                    turn(0.8F, -1.0F, -14.0F, 0.0F),
                    turn(0.94F, 0.0F, -19.0F, 0.0F),
                    turn(1.5F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.6F, -8.0F, 6.0F, 42.0F),
                    turn(0.8F, 3.0F, -18.0F, 78.0F),
                    turn(0.94F, 9.0F, -26.0F, 63.0F),
                    turn(1.5F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftFingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.57F, 14.0F, 0.0F, 0.0F),
                    turn(0.8F, -33.0F, 0.0F, 0.0F),
                    turn(1.08F, -19.0F, 0.0F, 0.0F),
                    turn(1.5F, 0.0F, 0.0F, 0.0F)))
            .build();

    // Brace the right hand on the knee and close the left fingers at 0.7 s.
    public static final AnimationDefinition PINCH = AnimationDefinition.Builder.withLength(1.3F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.24F, 11.0F, -4.0F, -3.0F),
                    turn(0.57F, 45.0F, -8.0F, 6.0F),
                    turn(0.7F, 51.0F, -6.0F, 6.0F),
                    turn(0.82F, 54.0F, -6.0F, 10.0F),
                    turn(1.1F, 17.0F, -2.0F, 2.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.22F, 18.0F, -13.0F, 5.0F),
                    turn(0.66F, -12.0F, -10.0F, 0.0F),
                    turn(0.94F, -4.0F, -5.0F, 0.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.28F, -36.0F, -8.0F, -9.0F),
                    turn(0.58F, -75.0F, 0.0F, -5.0F),
                    turn(0.7F, -76.0F, 0.0F, 2.0F),
                    turn(0.88F, -70.0F, 0.0F, -4.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.28F, 19.0F, -21.0F, 0.0F),
                    turn(0.58F, 62.0F, -23.0F, 0.0F),
                    turn(0.7F, 72.0F, -24.0F, 0.0F),
                    turn(0.88F, 43.0F, -20.0F, 0.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.28F, 8.0F, 0.0F, 0.0F),
                    turn(0.58F, 9.0F, 0.0F, 0.0F),
                    turn(0.7F, 10.0F, 0.0F, 0.0F),
                    turn(0.88F, -3.0F, 0.0F, 0.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.24F, -1.4F, 4.2F, 8.7F),
                    turn(0.57F, 28.3F, 5.3F, 14.7F),
                    turn(0.7F, 29.4F, 2.7F, 14.7F),
                    turn(0.82F, 32.9F, 2.4F, 15.5F),
                    turn(1.1F, 0.1F, 4.5F, 8.6F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.24F, -26.5F, 0.6F, -2.2F),
                    turn(0.57F, -61.3F, -13.1F, -21.1F),
                    turn(0.7F, -66.1F, -19.1F, -21.8F),
                    turn(0.82F, -65.7F, -19.9F, -23.8F),
                    turn(1.1F, -30.0F, 0.3F, -5.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.24F, 7.8F, -1.1F, 5.5F),
                    turn(0.57F, -3.5F, 2.5F, 0.1F),
                    turn(0.7F, -3.3F, 2.0F, -1.4F),
                    turn(0.82F, -7.2F, 2.6F, -6.2F),
                    turn(1.1F, 5.0F, 0.3F, 5.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftThumb", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.59F, 22.0F, 0.0F, 5.0F),
                    turn(0.7F, -17.0F, 0.0F, -32.0F),
                    turn(0.81F, -15.0F, 0.0F, -34.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.58F, -31.0F, 0.0F, 0.0F),
                    turn(0.7F, 36.0F, 0.0F, 3.0F),
                    turn(0.81F, 31.0F, 0.0F, 3.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftIndex", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1.0F, 1.0F, 1.0F),
                    size(0.57F, 1.0F, 1.0F, 1.0F),
                    size(0.7F, 1.0F, 0.59F, 1.0F),
                    size(0.81F, 1.0F, 0.61F, 1.0F),
                    size(1.3F, 1.0F, 1.0F, 1.0F)))
            .addAnimation("leftFingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.5F, 46.0F, 0.0F, 0.0F),
                    turn(0.81F, 68.0F, 0.0F, 0.0F),
                    turn(1.3F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.28F, -15.3F, 1.95F, -2.5F),
                    turn(0.72F, 10.2F, 1.5F, -0.0F),
                    turn(1.0F, 3.4F, 0.75F, -0.0F),
                    turn(1.3F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.36F, -6.3F, 2.6F, -2.5F),
                    turn(0.8F, 4.2F, 2.0F, -0.0F),
                    turn(1.08F, 1.4F, 1.0F, -0.0F),
                    turn(1.3F, -0.0F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition CROWN = AnimationDefinition.Builder.withLength(2.0F)
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.492F, 6.0F, 0.0F, 9.0F),
                    turn(0.82F, 5.0F, 0.0F, 10.0F),
                    turn(1.07F, -2.0F, 0.0F, -7.0F),
                    turn(1.3F, 0.0F, 0.0F, -3.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0.0F, 0.0F, 0.0F, 0.0F),
                    shift(0.82F, -0.0F, -0.45F, -0.3F),
                    shift(1.04F, 0.0F, 0.72F, 0.0F),
                    shift(1.27F, 0.0F, 0.1F, 0.0F),
                    shift(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.574F, 6.0F, 0.0F, 3.0F),
                    turn(0.91F, 12.0F, 2.0F, -3.0F),
                    turn(1.18F, 1.0F, -3.0F, -1.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.5576F, 3.0F, 0.0F, 1.0F),
                    turn(0.9F, 5.0F, 3.0F, -3.0F),
                    turn(1.23F, 3.0F, -2.0F, 1.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.3936F, -42.0F, -6.0F, -14.0F),
                    turn(0.82F, -31.2F, 6.9F, -1.9F),
                    turn(1.05F, -71.6F, -4.2F, -1.1F),
                    turn(1.25F, -62.6F, -2.5F, -0.5F),
                    turn(1.61F, -34.0F, -5.0F, -15.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.3936F, -21.0F, -19.0F, 0.0F),
                    turn(0.82F, -64.5F, -20.5F, 4.0F),
                    turn(1.05F, -42.7F, -28.0F, 7.6F),
                    turn(1.25F, -53.3F, -26.6F, 7.2F),
                    turn(1.61F, -23.0F, -17.0F, 0.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.3936F, -11.0F, 0.0F, 0.0F),
                    turn(0.82F, -5.7F, -4.7F, -6.2F),
                    turn(1.05F, 0.6F, -3.1F, 3.3F),
                    turn(1.25F, 0.2F, -2.7F, 2.1F),
                    turn(1.61F, 13.0F, 0.0F, 0.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.82F, -19.0F, 0.0F, 0.0F),
                    turn(1.17F, -13.0F, 0.0F, 0.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.3936F, -42.0F, 6.0F, 14.0F),
                    turn(0.82F, -59.2F, 8.6F, 1.1F),
                    turn(1.05F, -62.6F, -0.1F, 0.2F),
                    turn(1.25F, -62.9F, 1.0F, 0.9F),
                    turn(1.61F, -34.0F, 5.0F, 15.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.3936F, -21.0F, 19.0F, 0.0F),
                    turn(0.82F, -49.8F, 28.1F, -8.3F),
                    turn(1.05F, -47.0F, 27.2F, -8.4F),
                    turn(1.25F, -48.1F, 26.7F, -8.5F),
                    turn(1.61F, -23.0F, 17.0F, 0.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.3936F, -11.0F, 0.0F, 0.0F),
                    turn(0.82F, 1.6F, 2.5F, -8.0F),
                    turn(1.05F, -2.5F, 4.0F, -0.8F),
                    turn(1.25F, -2.9F, 4.0F, -2.6F),
                    turn(1.61F, 13.0F, 0.0F, 0.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.82F, -19.0F, 0.0F, 0.0F),
                    turn(1.17F, -13.0F, 0.0F, 0.0F),
                    turn(2.0F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.634F, -5.1F, -0.0F, -1.5F),
                    turn(0.97F, -10.2F, -0.3F, 1.5F),
                    turn(1.24F, -0.85F, 0.45F, 0.5F),
                    turn(2.0F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.714F, -2.1F, -0.0F, -1.5F),
                    turn(1.05F, -4.2F, -0.4F, 1.5F),
                    turn(1.32F, -0.35F, 0.6F, 0.5F),
                    turn(2.0F, -0.0F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition HURT = AnimationDefinition.Builder.withLength(1.12F)
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.162F, 6.0F, 0.0F, 9.0F),
                    turn(0.27F, 5.0F, 0.0F, 10.0F),
                    turn(0.52F, -2.0F, 0.0F, -7.0F),
                    turn(0.75F, 0.0F, 0.0F, -3.0F),
                    turn(1.12F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0.0F, 0.0F, 0.0F, 0.0F),
                    shift(0.27F, -0.0F, -0.45F, -0.3F),
                    shift(0.49F, 0.0F, 0.72F, 0.0F),
                    shift(0.72F, 0.0F, 0.1F, 0.0F),
                    shift(1.12F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.189F, 6.0F, 0.0F, 3.0F),
                    turn(0.36F, 12.0F, 2.0F, -3.0F),
                    turn(0.63F, 1.0F, -3.0F, -1.0F),
                    turn(1.12F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.1836F, 3.0F, 0.0F, 1.0F),
                    turn(0.35F, -10.0F, 3.0F, -3.0F),
                    turn(0.68F, 3.0F, -2.0F, 1.0F),
                    turn(1.12F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.1296F, -42.0F, -6.0F, -14.0F),
                    turn(0.27F, -31.2F, 6.9F, -1.9F),
                    turn(0.5F, -71.6F, -4.2F, -1.1F),
                    turn(0.7F, -62.6F, -2.5F, -0.5F),
                    turn(0.9F, -34.0F, -5.0F, -15.0F),
                    turn(1.12F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.1296F, -21.0F, -19.0F, 0.0F),
                    turn(0.27F, -64.5F, -20.5F, 4.0F),
                    turn(0.5F, -42.7F, -28.0F, 7.6F),
                    turn(0.7F, -53.3F, -26.6F, 7.2F),
                    turn(0.9F, -23.0F, -17.0F, 0.0F),
                    turn(1.12F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.1296F, -11.0F, 0.0F, 0.0F),
                    turn(0.27F, -5.7F, -4.7F, -6.2F),
                    turn(0.5F, 0.6F, -3.1F, 3.3F),
                    turn(0.7F, 0.2F, -2.7F, 2.1F),
                    turn(0.9F, 13.0F, 0.0F, 0.0F),
                    turn(1.12F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.27F, -19.0F, 0.0F, 0.0F),
                    turn(0.62F, -13.0F, 0.0F, 0.0F),
                    turn(1.12F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.249F, -5.1F, -0.0F, -1.5F),
                    turn(0.42F, -10.2F, -0.3F, 1.5F),
                    turn(0.69F, -0.85F, 0.45F, 0.5F),
                    turn(1.12F, -0.0F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.329F, -2.1F, -0.0F, -1.5F),
                    turn(0.5F, -4.2F, -0.4F, 1.5F),
                    turn(0.77F, -0.35F, 0.6F, 0.5F),
                    turn(1.12F, -0.0F, -0.0F, -0.0F)))
            .build();

    // Move the hips over the knees while the skirt hem stays planted.
    public static final AnimationDefinition RISE = AnimationDefinition.Builder.withLength(4.2F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.65F, 5.0F, 0.0F, -2.0F),
                    turn(1.45F, 27.0F, 2.0F, -1.0F),
                    turn(2.0F, 21.0F, 0.0F, 2.0F),
                    turn(3.22F, -6.0F, 0.0F, 0.0F),
                    turn(4.2F, -2.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.61F, 13.0F, -5.0F, 0.0F),
                    turn(1.57F, -9.0F, 0.0F, 4.0F),
                    turn(2.5F, -13.0F, 0.0F, 0.0F),
                    turn(3.52F, 8.0F, 0.0F, -2.0F),
                    turn(4.2F, 5.0F, 0.0F, 0.0F)))
            .addAnimation("seat", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0.0F, 0.0F, 0.0F, 0.0F),
                    shift(0.75F, 0.0F, 0.0F, -0.42F),
                    shift(1.58F, 0.0F, 0.5F, -3.0F),
                    shift(2.57F, 0.0F, 3.55F, -6.0F),
                    shift(3.32F, 0.0F, 4.0F, -6.2F),
                    shift(4.2F, 0.0F, 4.0F, -6.2F)))
            .addAnimation("lap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1.0F, 1.0F, 1.0F),
                    size(0.75F, 1.0F, 1.0F, 0.97F),
                    size(1.58F, 1.0F, 1.0F, 0.77F),
                    size(2.57F, 1.0F, 1.0F, 0.53F),
                    size(3.32F, 1.0F, 1.0F, 0.51F),
                    size(4.2F, 1.0F, 1.0F, 0.51F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0.0F, 0.0F, 0.0F, 0.0F),
                    shift(0.75F, 0.0F, 0.0F, 0.42F),
                    shift(1.58F, 0.0F, 0.0F, 3.0F),
                    shift(2.57F, 0.0F, 0.0F, 6.0F),
                    shift(3.32F, 0.0F, 0.0F, 6.2F),
                    shift(4.2F, 0.0F, 0.0F, 6.2F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1.0F, 1.0F, 1.0F),
                    size(0.75F, 1.0F, 1.0F, 1.0F),
                    size(1.58F, 1.0F, 1.0556F, 1.0F),
                    size(2.57F, 1.0F, 1.3944F, 1.0F),
                    size(3.32F, 1.0F, 1.4444F, 1.0F),
                    size(4.2F, 1.0F, 1.4444F, 1.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.74F, -6.0F, -5.0F, -9.0F),
                    turn(1.55F, -22.0F, -4.0F, -14.0F),
                    turn(2.42F, -6.0F, -7.0F, -20.0F),
                    turn(3.3F, 9.0F, 0.4F, -5.4F),
                    turn(4.2F, 9.0F, 0.0F, -3.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.74F, 11.0F, -14.0F, 0.0F),
                    turn(1.55F, 35.0F, -23.0F, 0.0F),
                    turn(2.42F, 55.0F, -23.0F, 0.0F),
                    turn(3.3F, 34.0F, 13.0F, 0.0F),
                    turn(4.2F, 12.0F, 33.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.74F, 6.0F, 0.0F, 0.0F),
                    turn(1.55F, 19.0F, 0.0F, 0.0F),
                    turn(2.42F, 4.0F, 0.0F, 0.0F),
                    turn(3.3F, -6.0F, 0.0F, 0.0F),
                    turn(4.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.74F, -6.0F, 5.0F, 9.0F),
                    turn(1.55F, -22.0F, 4.0F, 14.0F),
                    turn(2.42F, -6.0F, 7.0F, 20.0F),
                    turn(3.3F, 9.0F, -0.4F, 5.4F),
                    turn(4.2F, 9.0F, 0.0F, 3.0F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.74F, 11.0F, 14.0F, 0.0F),
                    turn(1.55F, 35.0F, 23.0F, 0.0F),
                    turn(2.42F, 55.0F, 23.0F, 0.0F),
                    turn(3.3F, 37.0F, -11.8F, 0.0F),
                    turn(4.2F, 17.0F, -31.0F, 0.0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.74F, 6.0F, 0.0F, 0.0F),
                    turn(1.55F, 19.0F, 0.0F, 0.0F),
                    turn(2.42F, 4.0F, 0.0F, 0.0F),
                    turn(3.3F, -6.0F, 0.0F, 0.0F),
                    turn(4.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.67F, -11.05F, 0.75F, -0.0F),
                    turn(1.63F, 7.65F, -0.0F, -2.0F),
                    turn(2.56F, 11.05F, -0.0F, -0.0F),
                    turn(3.58F, -6.8F, -0.0F, 1.0F),
                    turn(4.2F, -4.25F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -0.0F, -0.0F, -0.0F),
                    turn(0.75F, -4.55F, 1.0F, -0.0F),
                    turn(1.71F, 3.15F, -0.0F, -2.0F),
                    turn(2.64F, 4.55F, -0.0F, -0.0F),
                    turn(3.66F, -2.8F, -0.0F, 1.0F),
                    turn(4.2F, -1.75F, -0.0F, -0.0F)))
            .build();

    public static final AnimationDefinition STAND = AnimationDefinition.Builder.withLength(5.2F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -2.0F, 0.0F, 0.0F),
                    turn(1.9F, -4.0F, -1.0F, 0.5F),
                    turn(3.65F, -1.0F, 1.0F, 0.0F),
                    turn(5.2F, -2.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 5.0F, 0.0F, 0.0F),
                    turn(1.5F, 2.0F, 6.0F, -2.0F),
                    turn(3.4F, 7.0F, -3.0F, 1.0F),
                    turn(5.2F, 5.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 9.0F, 0.0F, -3.0F),
                    turn(2.4F, 7.8F, 0.0F, -4.8F),
                    turn(4.0F, 10.2F, 0.0F, -2.4F),
                    turn(5.2F, 9.0F, 0.0F, -3.0F)))
            .addAnimation("leftIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(1.5F, 22.0F, 0.0F, 0.0F),
                    turn(4.0F, 6.0F, 0.0F, 0.0F),
                    turn(5.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 9.0F, 0.0F, 3.0F),
                    turn(1.6F, 7.8F, 0.0F, 4.8F),
                    turn(4.0F, 10.2F, 0.0F, 2.4F),
                    turn(5.2F, 9.0F, 0.0F, 3.0F)))
            .addAnimation("rightIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(2.5F, 22.0F, 0.0F, 0.0F),
                    turn(4.0F, 6.0F, 0.0F, 0.0F),
                    turn(5.2F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("seat", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0.0F, 0.0F, 4.0F, -6.2F),
                    shift(5.2F, 0.0F, 4.0F, -6.2F)))
            .addAnimation("lap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1.0F, 1.0F, 0.51F),
                    size(5.2F, 1.0F, 1.0F, 0.51F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0.0F, 0.0F, 0.0F, 6.2F),
                    shift(5.2F, 0.0F, 0.0F, 6.2F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1.0F, 1.4444F, 1.0F),
                    size(5.2F, 1.0F, 1.4444F, 1.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 12.0F, 33.0F, 0.0F),
                    turn(5.2F, 12.0F, 33.0F, 0.0F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 17.0F, -31.0F, 0.0F),
                    turn(5.2F, 17.0F, -31.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -4.25F, -0.0F, -0.0F),
                    turn(1.56F, -1.7F, -0.9F, 1.0F),
                    turn(3.46F, -5.95F, 0.45F, -0.5F),
                    turn(5.2F, -4.25F, -0.0F, -0.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -1.75F, -0.0F, -0.0F),
                    turn(1.64F, -0.7F, -1.2F, 1.0F),
                    turn(3.54F, -2.45F, 0.6F, -0.5F),
                    turn(5.2F, -1.75F, -0.0F, -0.0F)))
            .build();

    // Hand off to the next form with the veil gone. STAND is the pose before the change.
    public static final AnimationDefinition UNVEIL = AnimationDefinition.Builder.withLength(3.8F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, -2.0F, 0.0F, 0.0F),
                    turn(0.85F, 6.0F, 0.0F, 0.0F),
                    turn(1.83F, -6.0F, 0.0F, 0.0F),
                    turn(2.6F, -4.0F, 2.0F, 1.0F),
                    turn(3.34F, 0.0F, 0.0F, 0.0F),
                    turn(3.8F, -2.0F, 0.0F, 0.0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 5.0F, 0.0F, 0.0F),
                    turn(0.76F, 11.0F, 0.0F, 1.0F),
                    turn(1.85F, -9.0F, 0.0F, 0.0F),
                    turn(2.56F, -3.0F, 0.0F, -2.0F),
                    turn(3.25F, 6.0F, 0.0F, 0.0F),
                    turn(3.8F, 5.0F, 0.0F, 0.0F)))
            .addAnimation("leftArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 9.0F, 0.0F, -3.0F),
                    turn(0.5F, -29.0F, 0.0F, -12.0F),
                    turn(0.97F, -12.9F, 0.4F, -7.6F),
                    turn(1.37F, -46.0F, -5.3F, -0.9F),
                    turn(1.77F, -81.8F, -5.3F, 4.5F),
                    turn(2.19F, -81.8F, 1.1F, 5.7F),
                    turn(2.64F, -64.0F, -8.0F, -18.0F),
                    turn(3.25F, -8.0F, 0.0F, -13.0F),
                    turn(3.8F, 9.0F, 0.0F, -3.0F)))
            .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 12.0F, 33.0F, 0.0F),
                    turn(0.5F, 6.0F, -16.0F, 0.0F),
                    turn(0.97F, -55.2F, -0.7F, 8.3F),
                    turn(1.37F, -23.3F, -9.4F, 7.8F),
                    turn(1.77F, 7.9F, -14.4F, 3.7F),
                    turn(2.19F, 35.8F, -10.1F, -4.7F),
                    turn(2.64F, 27.0F, -22.0F, 0.0F),
                    turn(3.25F, 54.0F, -20.0F, 0.0F),
                    turn(3.8F, 12.0F, 33.0F, 0.0F)))
            .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.5F, 0.0F, 0.0F, 0.0F),
                    turn(0.97F, -16.0F, -3.9F, 2.9F),
                    turn(1.37F, -28.6F, -4.6F, 14.5F),
                    turn(1.77F, -27.9F, -3.4F, 24.3F),
                    turn(2.19F, -16.8F, -7.8F, 19.4F),
                    turn(2.64F, 21.0F, 0.0F, 0.0F),
                    turn(3.25F, 8.0F, 0.0F, 0.0F),
                    turn(3.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("leftIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.97F, -11.0F, 0.0F, 0.0F),
                    turn(1.92F, -9.0F, 0.0F, 0.0F),
                    turn(2.27F, -16.0F, 0.0F, 0.0F),
                    turn(3.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightArm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 9.0F, 0.0F, 3.0F),
                    turn(0.5F, -29.0F, 0.0F, 12.0F),
                    turn(0.97F, -14.5F, 0.3F, 7.5F),
                    turn(1.37F, -46.0F, 5.3F, 0.9F),
                    turn(1.77F, -81.8F, 5.3F, -4.5F),
                    turn(2.19F, -81.8F, -1.2F, -5.6F),
                    turn(2.64F, -64.0F, 8.0F, 18.0F),
                    turn(3.25F, -8.0F, 0.0F, 13.0F),
                    turn(3.8F, 9.0F, 0.0F, 3.0F)))
            .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 17.0F, -31.0F, 0.0F),
                    turn(0.5F, 6.0F, 16.0F, 0.0F),
                    turn(0.97F, -55.5F, 1.0F, -8.0F),
                    turn(1.37F, -23.3F, 9.4F, -7.8F),
                    turn(1.77F, 7.9F, 14.4F, -3.7F),
                    turn(2.19F, 35.7F, 10.3F, 4.9F),
                    turn(2.64F, 27.0F, 22.0F, 0.0F),
                    turn(3.25F, 54.0F, 20.0F, 0.0F),
                    turn(3.8F, 17.0F, -31.0F, 0.0F)))
            .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.5F, 0.0F, 0.0F, 0.0F),
                    turn(0.97F, -14.6F, 3.4F, -3.3F),
                    turn(1.37F, -28.6F, 4.6F, -14.5F),
                    turn(1.77F, -27.9F, 3.4F, -24.3F),
                    turn(2.19F, -16.8F, 7.8F, -19.5F),
                    turn(2.64F, 21.0F, 0.0F, 0.0F),
                    turn(3.25F, 8.0F, 0.0F, 0.0F),
                    turn(3.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("rightIndex", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.97F, -11.0F, 0.0F, 0.0F),
                    turn(1.92F, -9.0F, 0.0F, 0.0F),
                    turn(2.27F, -16.0F, 0.0F, 0.0F),
                    turn(3.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.9F, -3.0F, 0.0F, 0.0F),
                    turn(1.77F, -71.0F, 0.0F, 0.0F),
                    turn(2.19F, -63.0F, 0.0F, 3.0F),
                    turn(2.63F, -12.0F, 0.0F, 13.0F),
                    turn(2.94F, 7.0F, 0.0F, 23.0F),
                    turn(3.14F, 7.0F, 0.0F, 23.0F),
                    turn(3.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0.0F, 0.0F, 0.0F, 0.0F),
                    shift(0.9F, 0.0F, 0.0F, 0.0F),
                    shift(1.77F, 0.0F, 0.0F, -1.0F),
                    shift(2.19F, 0.0F, -1.0F, -5.0F),
                    shift(2.63F, 1.0F, -16.0F, -9.0F),
                    shift(2.94F, 2.0F, -26.0F, -8.0F),
                    shift(3.14F, 2.0F, -26.0F, -8.0F),
                    shift(3.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("veil", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1.0F, 1.0F, 1.0F),
                    size(2.19F, 1.0F, 1.0F, 1.0F),
                    size(2.53F, 0.93F, 0.9F, 0.85F),
                    size(2.94F, 0.0F, 0.0F, 0.0F),
                    size(2.941F, 0.0F, 0.0F, 0.0F),
                    size(3.8F, 0.0F, 0.0F, 0.0F)))
            .addAnimation("seat", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0.0F, 0.0F, 4.0F, -6.2F),
                    shift(3.8F, 0.0F, 4.0F, -6.2F)))
            .addAnimation("lap", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1.0F, 1.0F, 0.51F),
                    size(3.8F, 1.0F, 1.0F, 0.51F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0.0F, 0.0F, 0.0F, 6.2F),
                    shift(3.8F, 0.0F, 0.0F, 6.2F)))
            .addAnimation("skirt", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0.0F, 1.0F, 1.4444F, 1.0F),
                    size(3.8F, 1.0F, 1.4444F, 1.0F)))
            .addAnimation("veilFall", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0.0F, 0.0F, 0.0F, 0.0F),
                    turn(0.9F, -4.0F, 0.0F, 0.0F),
                    turn(1.4F, 20.0F, 0.0F, 0.0F),
                    turn(1.77F, 34.0F, 0.0F, 0.0F),
                    turn(2.19F, 48.0F, 0.0F, -4.0F),
                    turn(2.5F, -20.0F, 0.0F, 0.0F),
                    turn(2.94F, -50.0F, 0.0F, 10.0F),
                    turn(3.8F, 0.0F, 0.0F, 0.0F)))
            .build();
}
