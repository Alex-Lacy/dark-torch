package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class EyeBelowAnimations {
    private EyeBelowAnimations() {}

    private static Keyframe move(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe turn(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition SHUT = AnimationDefinition.Builder.withLength(6F).looping()
            .addAnimation("ball", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(1F, -3F, 0.35F, -1F),
                    move(1.28F, -4F, 0.45F, 0F),
                    move(2F, -2F, 0.2F, 1F),
                    move(3.4F, 3F, 0.4F, 0F),
                    move(3.7F, 4F, 0.5F, -1F),
                    move(5F, 1F, 0F, 0F),
                    move(6F, 0F, 0F, 0F)))
            .addAnimation("outerWest", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(1F, 0.666667F, 1F, 1F),
                    size(1.28F, 0.555556F, 1F, 1F),
                    size(2F, 0.777778F, 1F, 1F),
                    size(3.4F, 1.33333F, 1F, 1F),
                    size(3.7F, 1.44444F, 1F, 1F),
                    size(5F, 1.11111F, 1F, 1F),
                    size(6F, 1F, 1F, 1F)))
            .addAnimation("outerEast", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(1F, 1.33333F, 1F, 1F),
                    size(1.28F, 1.44444F, 1F, 1F),
                    size(2F, 1.22222F, 1F, 1F),
                    size(3.4F, 0.666667F, 1F, 1F),
                    size(3.7F, 0.555556F, 1F, 1F),
                    size(5F, 0.888889F, 1F, 1F),
                    size(6F, 1F, 1F, 1F)))
            .addAnimation("snag_upper1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.68F, 0F, 0F, 0F),
                    turn(1.12F, 0F, 0F, 13F),
                    turn(1.49F, 0F, 0F, -3F),
                    turn(1.97F, 0F, 0F, 0F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("snag_upper2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.81F, 0F, 0F, 0F),
                    turn(1.25F, 0F, 0F, 13F),
                    turn(1.62F, 0F, 0F, -3F),
                    turn(2.1F, 0F, 0F, 0F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("snag_upper3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.94F, 0F, 0F, 0F),
                    turn(1.38F, 0F, 0F, 13F),
                    turn(1.75F, 0F, 0F, -3F),
                    turn(2.23F, 0F, 0F, 0F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("lid_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.9F, 0F, 0.15F, 0F),
                    move(1.25F, 0F, 0.65F, 0F),
                    move(1.7F, 0F, 0.08F, 0F),
                    move(6F, 0F, 0F, 0F)))
            .addAnimation("snag_lower1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(3.13F, 0F, 0F, 0F),
                    turn(3.57F, 0F, 0F, -13F),
                    turn(3.94F, 0F, 0F, -3F),
                    turn(4.42F, 0F, 0F, 0F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("snag_lower2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(3.26F, 0F, 0F, 0F),
                    turn(3.7F, 0F, 0F, -13F),
                    turn(4.07F, 0F, 0F, -3F),
                    turn(4.55F, 0F, 0F, 0F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("snag_lower3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(3.39F, 0F, 0F, 0F),
                    turn(3.83F, 0F, 0F, -13F),
                    turn(4.2F, 0F, 0F, -3F),
                    turn(4.68F, 0F, 0F, 0F),
                    turn(6F, 0F, 0F, 0F)))
            .addAnimation("lid_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(3.35F, 0F, 0.15F, 0F),
                    move(3.7F, 0F, 0.65F, 0F),
                    move(4.15F, 0F, 0.08F, 0F),
                    move(6F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition OPEN = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("ball", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.8F, -1F, 0.3F, 0F),
                    move(1.48F, -2F, 0F, 1F),
                    move(1.83F, -4F, 0.2F, 0F),
                    move(3F, -3F, 0F, 0F)))
            .addAnimation("outerWest", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.8F, 0.888889F, 1F, 1F),
                    size(1.48F, 0.777778F, 1F, 1F),
                    size(1.83F, 0.555556F, 1F, 1F),
                    size(3F, 0.666667F, 1F, 1F)))
            .addAnimation("outerEast", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.8F, 1.11111F, 1F, 1F),
                    size(1.48F, 1.22222F, 1F, 1F),
                    size(1.83F, 1.44444F, 1F, 1F),
                    size(3F, 1.33333F, 1F, 1F)))
            .addAnimation("lid_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0.24F, -0.18F),
                    move(0.52F, 0F, 0.46F, -1.275F),
                    move(0.95F, 0F, 0.15F, -1.83F),
                    move(1.25F, 0F, 0.3F, -2.325F),
                    move(1.43F, 0F, 0.52F, -4.2F),
                    move(1.78F, 0F, 0.12F, -15.375F),
                    move(2.08F, 0F, 0F, -14.4F),
                    move(2.55F, 0F, 0.08F, -15F),
                    move(3F, 0F, 0F, -15F)))
            .addAnimation("shelf_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.048F),
                    move(0.52F, 0F, 0F, 0.34F),
                    move(0.95F, 0F, 0F, 0.488F),
                    move(1.25F, 0F, 0F, 0.62F),
                    move(1.43F, 0F, 0F, 1.12F),
                    move(1.78F, 0F, 0F, 4.1F),
                    move(2.08F, 0F, 0F, 3.84F),
                    move(2.55F, 0F, 0F, 4F),
                    move(3F, 0F, 0F, 4F)))
            .addAnimation("bank_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.06F),
                    move(0.52F, 0F, 0F, 0.425F),
                    move(0.95F, 0F, 0F, 0.61F),
                    move(1.25F, 0F, 0F, 0.775F),
                    move(1.43F, 0F, 0F, 1.4F),
                    move(1.78F, 0F, 0F, 5.125F),
                    move(2.08F, 0F, 0F, 4.8F),
                    move(2.55F, 0F, 0F, 5F),
                    move(3F, 0F, 0F, 5F)))
            .addAnimation("corner_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.048F),
                    move(0.52F, 0F, 0F, 0.34F),
                    move(0.95F, 0F, 0F, 0.488F),
                    move(1.25F, 0F, 0F, 0.62F),
                    move(1.43F, 0F, 0F, 1.12F),
                    move(1.78F, 0F, 0F, 4.1F),
                    move(2.08F, 0F, 0F, 3.84F),
                    move(2.55F, 0F, 0F, 4F),
                    move(3F, 0F, 0F, 4F)))
            .addAnimation("lid_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0.24F, 0.18F),
                    move(0.52F, 0F, 0.46F, 1.275F),
                    move(0.95F, 0F, 0.15F, 1.83F),
                    move(1.25F, 0F, 0.3F, 2.325F),
                    move(1.43F, 0F, 0.52F, 4.2F),
                    move(1.78F, 0F, 0.12F, 15.375F),
                    move(2.08F, 0F, 0F, 14.4F),
                    move(2.55F, 0F, 0.08F, 15F),
                    move(3F, 0F, 0F, 15F)))
            .addAnimation("shelf_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, -0.048F),
                    move(0.52F, 0F, 0F, -0.34F),
                    move(0.95F, 0F, 0F, -0.488F),
                    move(1.25F, 0F, 0F, -0.62F),
                    move(1.43F, 0F, 0F, -1.12F),
                    move(1.78F, 0F, 0F, -4.1F),
                    move(2.08F, 0F, 0F, -3.84F),
                    move(2.55F, 0F, 0F, -4F),
                    move(3F, 0F, 0F, -4F)))
            .addAnimation("bank_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, -0.06F),
                    move(0.52F, 0F, 0F, -0.425F),
                    move(0.95F, 0F, 0F, -0.61F),
                    move(1.25F, 0F, 0F, -0.775F),
                    move(1.43F, 0F, 0F, -1.4F),
                    move(1.78F, 0F, 0F, -5.125F),
                    move(2.08F, 0F, 0F, -4.8F),
                    move(2.55F, 0F, 0F, -5F),
                    move(3F, 0F, 0F, -5F)))
            .addAnimation("corner_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, -0.048F),
                    move(0.52F, 0F, 0F, -0.34F),
                    move(0.95F, 0F, 0F, -0.488F),
                    move(1.25F, 0F, 0F, -0.62F),
                    move(1.43F, 0F, 0F, -1.12F),
                    move(1.78F, 0F, 0F, -4.1F),
                    move(2.08F, 0F, 0F, -3.84F),
                    move(2.55F, 0F, 0F, -4F),
                    move(3F, 0F, 0F, -4F)))
            .addAnimation("snag_upper0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.55F, 6.3F, 0F, 0F),
                    turn(1.32F, 0F, 0F, 0F),
                    turn(1.67F, -14F, 0F, 0F),
                    turn(2.04F, 9.8F, 0F, 0F),
                    turn(2.37F, -3.36F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("snag_upper1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.55F, 7.2F, 0F, 0F),
                    turn(1.32F, 0F, 0F, 0F),
                    turn(1.7F, -16F, 0F, 0F),
                    turn(2.04F, 11.2F, 0F, 0F),
                    turn(2.37F, -3.84F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("snag_upper2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.55F, 8.1F, 0F, 0F),
                    turn(1.32F, 0F, 0F, 0F),
                    turn(1.73F, -18F, 0F, 0F),
                    turn(2.04F, 12.6F, 0F, 0F),
                    turn(2.37F, -4.32F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("snag_upper3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.62F, 6F, 0F, 0F),
                    turn(1.22F, -12F, 0F, 0F),
                    turn(1.62F, -32F, 0F, 0F),
                    turn(2.03F, 67F, 0F, -7F),
                    turn(2.21F, 51F, 0F, -6F),
                    turn(2.48F, 65F, 0F, -7F),
                    turn(3F, 64F, 0F, -7F)))
            .addAnimation("snag_upper4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.55F, 9.9F, 0F, 0F),
                    turn(1.32F, 0F, 0F, 0F),
                    turn(1.79F, -22F, 0F, 0F),
                    turn(2.04F, 15.4F, 0F, 0F),
                    turn(2.37F, -5.28F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("snag_lower0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.55F, -6.3F, 0F, 0F),
                    turn(1.32F, 0F, 0F, 0F),
                    turn(1.67F, 14F, 0F, 0F),
                    turn(2.04F, -9.8F, 0F, 0F),
                    turn(2.37F, 3.36F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("snag_lower1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.55F, -7.2F, 0F, 0F),
                    turn(1.32F, 0F, 0F, 0F),
                    turn(1.7F, 16F, 0F, 0F),
                    turn(2.04F, -11.2F, 0F, 0F),
                    turn(2.37F, 3.84F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("snag_lower2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.55F, -8.1F, 0F, 0F),
                    turn(1.32F, 0F, 0F, 0F),
                    turn(1.73F, 18F, 0F, 0F),
                    turn(2.04F, -12.6F, 0F, 0F),
                    turn(2.37F, 4.32F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("snag_lower3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.55F, -9F, 0F, 0F),
                    turn(1.32F, 0F, 0F, 0F),
                    turn(1.76F, 20F, 0F, 0F),
                    turn(2.04F, -14F, 0F, 0F),
                    turn(2.37F, 4.8F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("snag_lower4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.55F, -9.9F, 0F, 0F),
                    turn(1.32F, 0F, 0F, 0F),
                    turn(1.79F, 22F, 0F, 0F),
                    turn(2.04F, -15.4F, 0F, 0F),
                    turn(2.37F, 5.28F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("grit0", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.48F, 0F, 0F, 0F),
                    move(0.71F, 1F, 3F, 1F),
                    move(0.96F, 1.6F, 1F, 1F),
                    move(1.03F, 1.65F, 0F, 1F),
                    move(1.26F, 0F, 0F, 0F),
                    move(3F, 0F, 0F, 0F)))
            .addAnimation("grit1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(1.31F, 0F, 0F, 0F),
                    move(1.54F, 1F, 4F, 1F),
                    move(1.79F, 1.6F, 1F, 1F),
                    move(1.86F, 1.65F, 0F, 1F),
                    move(2.09F, 0F, 0F, 0F),
                    move(3F, 0F, 0F, 0F)))
            .addAnimation("grit2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.55F, 0F, 0F, 0F),
                    move(0.78F, 1F, 5F, 1F),
                    move(1.03F, 1.6F, 1F, 1F),
                    move(1.1F, 1.65F, 0F, 1F),
                    move(1.33F, 0F, 0F, 0F),
                    move(3F, 0F, 0F, 0F)))
            .addAnimation("grit3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(1.41F, 0F, 0F, 0F),
                    move(1.64F, 1F, 3F, 1F),
                    move(1.89F, 1.6F, 1F, 1F),
                    move(1.96F, 1.65F, 0F, 1F),
                    move(2.19F, 0F, 0F, 0F),
                    move(3F, 0F, 0F, 0F)))
            .addAnimation("grit4", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(1.29F, 0F, 0F, 0F),
                    move(1.52F, 1F, 4F, 1F),
                    move(1.77F, 1.6F, 1F, 1F),
                    move(1.84F, 1.65F, 0F, 1F),
                    move(2.07F, 0F, 0F, 0F),
                    move(3F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition FIND = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("ball", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, -3F, 0F, 0F),
                    move(0.28F, -4.6F, 0F, 1F),
                    move(0.65F, -4.3F, 0.25F, 0.65F),
                    move(0.94F, 3.8F, 0F, -1F),
                    move(1.29F, 4.35F, 0F, -0.7F),
                    move(1.49F, -0.5F, 0.32F, 0F),
                    move(1.7F, 0.1F, 0.13F, 0F),
                    move(2F, 0F, 0F, 0F)))
            .addAnimation("outerWest", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.666667F, 1F, 1F),
                    size(0.28F, 0.488889F, 1F, 1F),
                    size(0.65F, 0.522222F, 1F, 1F),
                    size(0.94F, 1.42222F, 1F, 1F),
                    size(1.29F, 1.48333F, 1F, 1F),
                    size(1.49F, 0.944444F, 1F, 1F),
                    size(1.7F, 1.01111F, 1F, 1F),
                    size(2F, 1F, 1F, 1F)))
            .addAnimation("outerEast", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1.33333F, 1F, 1F),
                    size(0.28F, 1.51111F, 1F, 1F),
                    size(0.65F, 1.47778F, 1F, 1F),
                    size(0.94F, 0.577778F, 1F, 1F),
                    size(1.29F, 0.516667F, 1F, 1F),
                    size(1.49F, 1.05556F, 1F, 1F),
                    size(1.7F, 0.988889F, 1F, 1F),
                    size(2F, 1F, 1F, 1F)))
            .addAnimation("lid_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -15F)))
            .addAnimation("shelf_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 4F)))
            .addAnimation("bank_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 5F)))
            .addAnimation("corner_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 4F)))
            .addAnimation("lid_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 15F)))
            .addAnimation("shelf_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -4F)))
            .addAnimation("bank_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -5F)))
            .addAnimation("corner_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -4F)))
            .addAnimation("snag_upper3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 64F, 0F, -7F)))
            .build();

    public static final AnimationDefinition WIDEN = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("lid_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -15F)))
            .addAnimation("shelf_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 4F)))
            .addAnimation("bank_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 5F)))
            .addAnimation("corner_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 4F)))
            .addAnimation("lid_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 15F)))
            .addAnimation("shelf_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -4F)))
            .addAnimation("bank_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -5F)))
            .addAnimation("corner_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -4F)))
            .addAnimation("snag_upper3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 64F, 0F, -7F)))
            .addAnimation("pupil", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.21F, 0.92F, 1F, 0.92F),
                    size(0.46F, 1.11F, 1F, 1.11F),
                    size(0.84F, 2.08F, 1F, 2.08F),
                    size(1.12F, 2.32F, 1F, 2.32F),
                    size(1.5F, 2.6F, 1F, 2.6F)))
            .addAnimation("north", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.21F, 1F, 1F, 1.04444F),
                    size(0.46F, 1F, 1F, 0.938889F),
                    size(0.84F, 1F, 1F, 0.4F),
                    size(1.12F, 1F, 1F, 0.266667F),
                    size(1.5F, 1F, 1F, 0.111111F)))
            .addAnimation("south", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.21F, 1F, 1F, 1.04444F),
                    size(0.46F, 1F, 1F, 0.938889F),
                    size(0.84F, 1F, 1F, 0.4F),
                    size(1.12F, 1F, 1F, 0.266667F),
                    size(1.5F, 1F, 1F, 0.111111F)))
            .addAnimation("east", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.21F, 1.04444F, 1F, 0.92F),
                    size(0.46F, 0.938889F, 1F, 1.11F),
                    size(0.84F, 0.4F, 1F, 2.08F),
                    size(1.12F, 0.266667F, 1F, 2.32F),
                    size(1.5F, 0.111111F, 1F, 2.6F)))
            .addAnimation("west", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.21F, 1.04444F, 1F, 0.92F),
                    size(0.46F, 0.938889F, 1F, 1.11F),
                    size(0.84F, 0.4F, 1F, 2.08F),
                    size(1.12F, 0.266667F, 1F, 2.32F),
                    size(1.5F, 0.111111F, 1F, 2.6F)))
            .build();

    public static final AnimationDefinition BLINK = AnimationDefinition.Builder.withLength(0.8F)
            .addAnimation("lid_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -15F),
                    move(0.09F, 0F, 0.3F, -15.525F),
                    move(0.245F, 0F, 0.05F, -0.375F),
                    move(0.29F, 0F, 0F, 0F),
                    move(0.34F, 0F, 0.18F, -0.27F),
                    move(0.53F, 0F, 0.45F, -13.05F),
                    move(0.64F, 0F, 0.12F, -15.6F),
                    move(0.8F, 0F, 0F, -15F)))
            .addAnimation("shelf_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 4F),
                    move(0.09F, 0F, 0F, 4.14F),
                    move(0.245F, 0F, 0F, 0.1F),
                    move(0.29F, 0F, 0F, 0F),
                    move(0.34F, 0F, 0F, 0.072F),
                    move(0.53F, 0F, 0F, 3.48F),
                    move(0.64F, 0F, 0F, 4.16F),
                    move(0.8F, 0F, 0F, 4F)))
            .addAnimation("bank_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 5F),
                    move(0.09F, 0F, 0F, 5.175F),
                    move(0.245F, 0F, 0F, 0.125F),
                    move(0.29F, 0F, 0F, 0F),
                    move(0.34F, 0F, 0F, 0.09F),
                    move(0.53F, 0F, 0F, 4.35F),
                    move(0.64F, 0F, 0F, 5.2F),
                    move(0.8F, 0F, 0F, 5F)))
            .addAnimation("corner_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 4F),
                    move(0.09F, 0F, 0F, 4.14F),
                    move(0.245F, 0F, 0F, 0.1F),
                    move(0.29F, 0F, 0F, 0F),
                    move(0.34F, 0F, 0F, 0.072F),
                    move(0.53F, 0F, 0F, 3.48F),
                    move(0.64F, 0F, 0F, 4.16F),
                    move(0.8F, 0F, 0F, 4F)))
            .addAnimation("lid_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 15F),
                    move(0.09F, 0F, 0.3F, 15.525F),
                    move(0.245F, 0F, 0.05F, 0.375F),
                    move(0.29F, 0F, 0F, 0F),
                    move(0.34F, 0F, 0.18F, 0.27F),
                    move(0.53F, 0F, 0.45F, 13.05F),
                    move(0.64F, 0F, 0.12F, 15.6F),
                    move(0.8F, 0F, 0F, 15F)))
            .addAnimation("shelf_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -4F),
                    move(0.09F, 0F, 0F, -4.14F),
                    move(0.245F, 0F, 0F, -0.1F),
                    move(0.29F, 0F, 0F, 0F),
                    move(0.34F, 0F, 0F, -0.072F),
                    move(0.53F, 0F, 0F, -3.48F),
                    move(0.64F, 0F, 0F, -4.16F),
                    move(0.8F, 0F, 0F, -4F)))
            .addAnimation("bank_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -5F),
                    move(0.09F, 0F, 0F, -5.175F),
                    move(0.245F, 0F, 0F, -0.125F),
                    move(0.29F, 0F, 0F, 0F),
                    move(0.34F, 0F, 0F, -0.09F),
                    move(0.53F, 0F, 0F, -4.35F),
                    move(0.64F, 0F, 0F, -5.2F),
                    move(0.8F, 0F, 0F, -5F)))
            .addAnimation("corner_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -4F),
                    move(0.09F, 0F, 0F, -4.14F),
                    move(0.245F, 0F, 0F, -0.1F),
                    move(0.29F, 0F, 0F, 0F),
                    move(0.34F, 0F, 0F, -0.072F),
                    move(0.53F, 0F, 0F, -3.48F),
                    move(0.64F, 0F, 0F, -4.16F),
                    move(0.8F, 0F, 0F, -4F)))
            .addAnimation("snag_upper0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.21F, 14F, 0F, 0F),
                    turn(0.36F, -6.16F, 0F, 0F),
                    turn(0.51F, -14F, 0F, 0F),
                    turn(0.67F, 7.7F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 0F)))
            .addAnimation("snag_upper1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.21F, 16F, 0F, 0F),
                    turn(0.36F, -7.04F, 0F, 0F),
                    turn(0.51F, -16F, 0F, 0F),
                    turn(0.67F, 8.8F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 0F)))
            .addAnimation("snag_upper2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.21F, 18F, 0F, 0F),
                    turn(0.36F, -7.92F, 0F, 0F),
                    turn(0.51F, -18F, 0F, 0F),
                    turn(0.67F, 9.9F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 0F)))
            .addAnimation("snag_upper3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 64F, 0F, -7F)))
            .addAnimation("snag_upper4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.21F, 22F, 0F, 0F),
                    turn(0.36F, -9.68F, 0F, 0F),
                    turn(0.51F, -22F, 0F, 0F),
                    turn(0.67F, 12.1F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 0F)))
            .addAnimation("snag_lower0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.21F, -14F, 0F, 0F),
                    turn(0.36F, 6.16F, 0F, 0F),
                    turn(0.51F, 14F, 0F, 0F),
                    turn(0.67F, -7.7F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 0F)))
            .addAnimation("snag_lower1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.21F, -16F, 0F, 0F),
                    turn(0.36F, 7.04F, 0F, 0F),
                    turn(0.51F, 16F, 0F, 0F),
                    turn(0.67F, -8.8F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 0F)))
            .addAnimation("snag_lower2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.21F, -18F, 0F, 0F),
                    turn(0.36F, 7.92F, 0F, 0F),
                    turn(0.51F, 18F, 0F, 0F),
                    turn(0.67F, -9.9F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 0F)))
            .addAnimation("snag_lower3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.21F, -20F, 0F, 0F),
                    turn(0.36F, 8.8F, 0F, 0F),
                    turn(0.51F, 20F, 0F, 0F),
                    turn(0.67F, -11F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 0F)))
            .addAnimation("snag_lower4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.21F, -22F, 0F, 0F),
                    turn(0.36F, 9.68F, 0F, 0F),
                    turn(0.51F, 22F, 0F, 0F),
                    turn(0.67F, -12.1F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 0F)))
            .addAnimation("pupil", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 2.6F, 1F, 2.6F)))
            .addAnimation("north", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 0.111111F)))
            .addAnimation("south", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 0.111111F)))
            .addAnimation("east", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.111111F, 1F, 2.6F)))
            .addAnimation("west", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 0.111111F, 1F, 2.6F)))
            .build();
}
