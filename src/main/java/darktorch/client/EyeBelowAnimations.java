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

    private static Keyframe contact(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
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
            .addAnimation("arc1_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.0174F),
                    move(0.52F, 0F, 0F, 0.12325F),
                    move(0.95F, 0F, 0F, 0.1769F),
                    move(1.25F, 0F, 0F, 0.22475F),
                    move(1.43F, 0F, 0F, 0.406F),
                    move(1.78F, 0F, 0F, 1.48625F),
                    move(2.08F, 0F, 0F, 1.392F),
                    move(2.55F, 0F, 0F, 1.45F),
                    move(3F, 0F, 0F, 1.45F)))
            .addAnimation("arc2_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.0006F),
                    move(0.52F, 0F, 0F, 0.00425F),
                    move(0.95F, 0F, 0F, 0.0061F),
                    move(1.25F, 0F, 0F, 0.00775F),
                    move(1.43F, 0F, 0F, 0.014F),
                    move(1.78F, 0F, 0F, 0.05125F),
                    move(2.08F, 0F, 0F, 0.048F),
                    move(2.55F, 0F, 0F, 0.05F),
                    move(3F, 0F, 0F, 0.05F)))
            .addAnimation("arc3_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.006F),
                    move(0.52F, 0F, 0F, 0.0425F),
                    move(0.95F, 0F, 0F, 0.061F),
                    move(1.25F, 0F, 0F, 0.0775F),
                    move(1.43F, 0F, 0F, 0.14F),
                    move(1.78F, 0F, 0F, 0.5125F),
                    move(2.08F, 0F, 0F, 0.48F),
                    move(2.55F, 0F, 0F, 0.5F),
                    move(3F, 0F, 0F, 0.5F)))
            .addAnimation("arc4_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.036F),
                    move(0.52F, 0F, 0F, 0.255F),
                    move(0.95F, 0F, 0F, 0.366F),
                    move(1.25F, 0F, 0F, 0.465F),
                    move(1.43F, 0F, 0F, 0.84F),
                    move(1.78F, 0F, 0F, 3.075F),
                    move(2.08F, 0F, 0F, 2.88F),
                    move(2.55F, 0F, 0F, 3F),
                    move(3F, 0F, 0F, 3F)))
            .addAnimation("arc5_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.0384F),
                    move(0.52F, 0F, 0F, 0.272F),
                    move(0.95F, 0F, 0F, 0.3904F),
                    move(1.25F, 0F, 0F, 0.496F),
                    move(1.43F, 0F, 0F, 0.896F),
                    move(1.78F, 0F, 0F, 3.28F),
                    move(2.08F, 0F, 0F, 3.072F),
                    move(2.55F, 0F, 0F, 3.2F),
                    move(3F, 0F, 0F, 3.2F)))
            .addAnimation("arc6_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.012F),
                    move(0.52F, 0F, 0F, 0.085F),
                    move(0.95F, 0F, 0F, 0.122F),
                    move(1.25F, 0F, 0F, 0.155F),
                    move(1.43F, 0F, 0F, 0.28F),
                    move(1.78F, 0F, 0F, 1.025F),
                    move(2.08F, 0F, 0F, 0.96F),
                    move(2.55F, 0F, 0F, 1F),
                    move(3F, 0F, 0F, 1F)))
            .addAnimation("arc7_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.0282F),
                    move(0.52F, 0F, 0F, 0.19975F),
                    move(0.95F, 0F, 0F, 0.2867F),
                    move(1.25F, 0F, 0F, 0.36425F),
                    move(1.43F, 0F, 0F, 0.658F),
                    move(1.78F, 0F, 0F, 2.40875F),
                    move(2.08F, 0F, 0F, 2.256F),
                    move(2.55F, 0F, 0F, 2.35F),
                    move(3F, 0F, 0F, 2.35F)))
            .addAnimation("arc8_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.0402F),
                    move(0.52F, 0F, 0F, 0.28475F),
                    move(0.95F, 0F, 0F, 0.4087F),
                    move(1.25F, 0F, 0F, 0.51925F),
                    move(1.43F, 0F, 0F, 0.938F),
                    move(1.78F, 0F, 0F, 3.43375F),
                    move(2.08F, 0F, 0F, 3.216F),
                    move(2.55F, 0F, 0F, 3.35F),
                    move(3F, 0F, 0F, 3.35F)))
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
            .addAnimation("arc1_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, 0.0066F),
                    move(0.52F, 0F, 0F, 0.04675F),
                    move(0.95F, 0F, 0F, 0.0671F),
                    move(1.25F, 0F, 0F, 0.08525F),
                    move(1.43F, 0F, 0F, 0.154F),
                    move(1.78F, 0F, 0F, 0.56375F),
                    move(2.08F, 0F, 0F, 0.528F),
                    move(2.55F, 0F, 0F, 0.55F),
                    move(3F, 0F, 0F, 0.55F)))
            .addAnimation("arc2_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -0F),
                    move(0.32F, 0F, 0F, -0.0246F),
                    move(0.52F, 0F, 0F, -0.17425F),
                    move(0.95F, 0F, 0F, -0.2501F),
                    move(1.25F, 0F, 0F, -0.31775F),
                    move(1.43F, 0F, 0F, -0.574F),
                    move(1.78F, 0F, 0F, -2.10125F),
                    move(2.08F, 0F, 0F, -1.968F),
                    move(2.55F, 0F, 0F, -2.05F),
                    move(3F, 0F, 0F, -2.05F)))
            .addAnimation("arc3_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -0F),
                    move(0.32F, 0F, 0F, -0.03F),
                    move(0.52F, 0F, 0F, -0.2125F),
                    move(0.95F, 0F, 0F, -0.305F),
                    move(1.25F, 0F, 0F, -0.3875F),
                    move(1.43F, 0F, 0F, -0.7F),
                    move(1.78F, 0F, 0F, -2.5625F),
                    move(2.08F, 0F, 0F, -2.4F),
                    move(2.55F, 0F, 0F, -2.5F),
                    move(3F, 0F, 0F, -2.5F)))
            .addAnimation("arc4_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.32F, 0F, 0F, -0.012F),
                    move(0.52F, 0F, 0F, -0.085F),
                    move(0.95F, 0F, 0F, -0.122F),
                    move(1.25F, 0F, 0F, -0.155F),
                    move(1.43F, 0F, 0F, -0.28F),
                    move(1.78F, 0F, 0F, -1.025F),
                    move(2.08F, 0F, 0F, -0.96F),
                    move(2.55F, 0F, 0F, -1F),
                    move(3F, 0F, 0F, -1F)))
            .addAnimation("arc5_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -0F),
                    move(0.32F, 0F, 0F, -0.0144F),
                    move(0.52F, 0F, 0F, -0.102F),
                    move(0.95F, 0F, 0F, -0.1464F),
                    move(1.25F, 0F, 0F, -0.186F),
                    move(1.43F, 0F, 0F, -0.336F),
                    move(1.78F, 0F, 0F, -1.23F),
                    move(2.08F, 0F, 0F, -1.152F),
                    move(2.55F, 0F, 0F, -1.2F),
                    move(3F, 0F, 0F, -1.2F)))
            .addAnimation("arc6_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -0F),
                    move(0.32F, 0F, 0F, -0.036F),
                    move(0.52F, 0F, 0F, -0.255F),
                    move(0.95F, 0F, 0F, -0.366F),
                    move(1.25F, 0F, 0F, -0.465F),
                    move(1.43F, 0F, 0F, -0.84F),
                    move(1.78F, 0F, 0F, -3.075F),
                    move(2.08F, 0F, 0F, -2.88F),
                    move(2.55F, 0F, 0F, -3F),
                    move(3F, 0F, 0F, -3F)))
            .addAnimation("arc7_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -0F),
                    move(0.32F, 0F, 0F, -0.0282F),
                    move(0.52F, 0F, 0F, -0.19975F),
                    move(0.95F, 0F, 0F, -0.2867F),
                    move(1.25F, 0F, 0F, -0.36425F),
                    move(1.43F, 0F, 0F, -0.658F),
                    move(1.78F, 0F, 0F, -2.40875F),
                    move(2.08F, 0F, 0F, -2.256F),
                    move(2.55F, 0F, 0F, -2.35F),
                    move(3F, 0F, 0F, -2.35F)))
            .addAnimation("arc8_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -0F),
                    move(0.32F, 0F, 0F, -0.0162F),
                    move(0.52F, 0F, 0F, -0.11475F),
                    move(0.95F, 0F, 0F, -0.1647F),
                    move(1.25F, 0F, 0F, -0.20925F),
                    move(1.43F, 0F, 0F, -0.378F),
                    move(1.78F, 0F, 0F, -1.38375F),
                    move(2.08F, 0F, 0F, -1.296F),
                    move(2.55F, 0F, 0F, -1.35F),
                    move(3F, 0F, 0F, -1.35F)))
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
            .addAnimation("arc1_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 1.45F)))
            .addAnimation("arc2_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0.05F)))
            .addAnimation("arc3_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0.5F)))
            .addAnimation("arc4_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 3F)))
            .addAnimation("arc5_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 3.2F)))
            .addAnimation("arc6_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 1F)))
            .addAnimation("arc7_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 2.35F)))
            .addAnimation("arc8_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 3.35F)))
            .addAnimation("lid_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 15F)))
            .addAnimation("arc1_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0.55F)))
            .addAnimation("arc2_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -2.05F)))
            .addAnimation("arc3_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -2.5F)))
            .addAnimation("arc4_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -1F)))
            .addAnimation("arc5_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -1.2F)))
            .addAnimation("arc6_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -3F)))
            .addAnimation("arc7_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -2.35F)))
            .addAnimation("arc8_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -1.35F)))
            .addAnimation("snag_upper3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 64F, 0F, -7F)))
            .build();

    public static final AnimationDefinition WIDEN = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("lid_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -15F)))
            .addAnimation("arc1_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 1.45F)))
            .addAnimation("arc2_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0.05F)))
            .addAnimation("arc3_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0.5F)))
            .addAnimation("arc4_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 3F)))
            .addAnimation("arc5_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 3.2F)))
            .addAnimation("arc6_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 1F)))
            .addAnimation("arc7_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 2.35F)))
            .addAnimation("arc8_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 3.35F)))
            .addAnimation("lid_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 15F)))
            .addAnimation("arc1_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0.55F)))
            .addAnimation("arc2_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -2.05F)))
            .addAnimation("arc3_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -2.5F)))
            .addAnimation("arc4_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -1F)))
            .addAnimation("arc5_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -1.2F)))
            .addAnimation("arc6_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -3F)))
            .addAnimation("arc7_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -2.35F)))
            .addAnimation("arc8_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -1.35F)))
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
                    contact(0.29F, 0F, 0F, -0.0075F),
                    contact(0.34F, 0F, 0.18F, -0.27F),
                    move(0.53F, 0F, 0.45F, -13.05F),
                    move(0.64F, 0F, 0.12F, -15.6F),
                    move(0.8F, 0F, 0F, -15F)))
            .addAnimation("arc1_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 1.45F),
                    move(0.09F, 0F, 0F, 1.50075F),
                    move(0.245F, 0F, 0F, 0.03625F),
                    contact(0.29F, 0F, 0F, 0.000725F),
                    contact(0.34F, 0F, 0F, 0.0261F),
                    move(0.53F, 0F, 0F, 1.2615F),
                    move(0.64F, 0F, 0F, 1.508F),
                    move(0.8F, 0F, 0F, 1.45F)))
            .addAnimation("arc2_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0.05F),
                    move(0.09F, 0F, 0F, 0.05175F),
                    move(0.245F, 0F, 0F, 0.00125F),
                    contact(0.29F, 0F, 0F, 2.5e-05F),
                    contact(0.34F, 0F, 0F, 0.0009F),
                    move(0.53F, 0F, 0F, 0.0435F),
                    move(0.64F, 0F, 0F, 0.052F),
                    move(0.8F, 0F, 0F, 0.05F)))
            .addAnimation("arc3_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0.5F),
                    move(0.09F, 0F, 0F, 0.5175F),
                    move(0.245F, 0F, 0F, 0.0125F),
                    contact(0.29F, 0F, 0F, 0.00025F),
                    contact(0.34F, 0F, 0F, 0.009F),
                    move(0.53F, 0F, 0F, 0.435F),
                    move(0.64F, 0F, 0F, 0.52F),
                    move(0.8F, 0F, 0F, 0.5F)))
            .addAnimation("arc4_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 3F),
                    move(0.09F, 0F, 0F, 3.105F),
                    move(0.245F, 0F, 0F, 0.075F),
                    contact(0.29F, 0F, 0F, 0.0015F),
                    contact(0.34F, 0F, 0F, 0.054F),
                    move(0.53F, 0F, 0F, 2.61F),
                    move(0.64F, 0F, 0F, 3.12F),
                    move(0.8F, 0F, 0F, 3F)))
            .addAnimation("arc5_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 3.2F),
                    move(0.09F, 0F, 0F, 3.312F),
                    move(0.245F, 0F, 0F, 0.08F),
                    contact(0.29F, 0F, 0F, 0.0016F),
                    contact(0.34F, 0F, 0F, 0.0576F),
                    move(0.53F, 0F, 0F, 2.784F),
                    move(0.64F, 0F, 0F, 3.328F),
                    move(0.8F, 0F, 0F, 3.2F)))
            .addAnimation("arc6_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 1F),
                    move(0.09F, 0F, 0F, 1.035F),
                    move(0.245F, 0F, 0F, 0.025F),
                    contact(0.29F, 0F, 0F, 0.0005F),
                    contact(0.34F, 0F, 0F, 0.018F),
                    move(0.53F, 0F, 0F, 0.87F),
                    move(0.64F, 0F, 0F, 1.04F),
                    move(0.8F, 0F, 0F, 1F)))
            .addAnimation("arc7_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 2.35F),
                    move(0.09F, 0F, 0F, 2.43225F),
                    move(0.245F, 0F, 0F, 0.05875F),
                    contact(0.29F, 0F, 0F, 0.001175F),
                    contact(0.34F, 0F, 0F, 0.0423F),
                    move(0.53F, 0F, 0F, 2.0445F),
                    move(0.64F, 0F, 0F, 2.444F),
                    move(0.8F, 0F, 0F, 2.35F)))
            .addAnimation("arc8_upper", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 3.35F),
                    move(0.09F, 0F, 0F, 3.46725F),
                    move(0.245F, 0F, 0F, 0.08375F),
                    contact(0.29F, 0F, 0F, 0.001675F),
                    contact(0.34F, 0F, 0F, 0.0603F),
                    move(0.53F, 0F, 0F, 2.9145F),
                    move(0.64F, 0F, 0F, 3.484F),
                    move(0.8F, 0F, 0F, 3.35F)))
            .addAnimation("lid_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 15F),
                    move(0.09F, 0F, 0.3F, 15.525F),
                    move(0.245F, 0F, 0.05F, 0.375F),
                    contact(0.29F, 0F, 0F, 0.0075F),
                    contact(0.34F, 0F, 0.18F, 0.27F),
                    move(0.53F, 0F, 0.45F, 13.05F),
                    move(0.64F, 0F, 0.12F, 15.6F),
                    move(0.8F, 0F, 0F, 15F)))
            .addAnimation("arc1_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0.55F),
                    move(0.09F, 0F, 0F, 0.56925F),
                    move(0.245F, 0F, 0F, 0.01375F),
                    contact(0.29F, 0F, 0F, 0.000275F),
                    contact(0.34F, 0F, 0F, 0.0099F),
                    move(0.53F, 0F, 0F, 0.4785F),
                    move(0.64F, 0F, 0F, 0.572F),
                    move(0.8F, 0F, 0F, 0.55F)))
            .addAnimation("arc2_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -2.05F),
                    move(0.09F, 0F, 0F, -2.12175F),
                    move(0.245F, 0F, 0F, -0.05125F),
                    contact(0.29F, 0F, 0F, -0.001025F),
                    contact(0.34F, 0F, 0F, -0.0369F),
                    move(0.53F, 0F, 0F, -1.7835F),
                    move(0.64F, 0F, 0F, -2.132F),
                    move(0.8F, 0F, 0F, -2.05F)))
            .addAnimation("arc3_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -2.5F),
                    move(0.09F, 0F, 0F, -2.5875F),
                    move(0.245F, 0F, 0F, -0.0625F),
                    contact(0.29F, 0F, 0F, -0.00125F),
                    contact(0.34F, 0F, 0F, -0.045F),
                    move(0.53F, 0F, 0F, -2.175F),
                    move(0.64F, 0F, 0F, -2.6F),
                    move(0.8F, 0F, 0F, -2.5F)))
            .addAnimation("arc4_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -1F),
                    move(0.09F, 0F, 0F, -1.035F),
                    move(0.245F, 0F, 0F, -0.025F),
                    contact(0.29F, 0F, 0F, -0.0005F),
                    contact(0.34F, 0F, 0F, -0.018F),
                    move(0.53F, 0F, 0F, -0.87F),
                    move(0.64F, 0F, 0F, -1.04F),
                    move(0.8F, 0F, 0F, -1F)))
            .addAnimation("arc5_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -1.2F),
                    move(0.09F, 0F, 0F, -1.242F),
                    move(0.245F, 0F, 0F, -0.03F),
                    contact(0.29F, 0F, 0F, -0.0006F),
                    contact(0.34F, 0F, 0F, -0.0216F),
                    move(0.53F, 0F, 0F, -1.044F),
                    move(0.64F, 0F, 0F, -1.248F),
                    move(0.8F, 0F, 0F, -1.2F)))
            .addAnimation("arc6_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -3F),
                    move(0.09F, 0F, 0F, -3.105F),
                    move(0.245F, 0F, 0F, -0.075F),
                    contact(0.29F, 0F, 0F, -0.0015F),
                    contact(0.34F, 0F, 0F, -0.054F),
                    move(0.53F, 0F, 0F, -2.61F),
                    move(0.64F, 0F, 0F, -3.12F),
                    move(0.8F, 0F, 0F, -3F)))
            .addAnimation("arc7_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -2.35F),
                    move(0.09F, 0F, 0F, -2.43225F),
                    move(0.245F, 0F, 0F, -0.05875F),
                    contact(0.29F, 0F, 0F, -0.001175F),
                    contact(0.34F, 0F, 0F, -0.0423F),
                    move(0.53F, 0F, 0F, -2.0445F),
                    move(0.64F, 0F, 0F, -2.444F),
                    move(0.8F, 0F, 0F, -2.35F)))
            .addAnimation("arc8_lower", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, -1.35F),
                    move(0.09F, 0F, 0F, -1.39725F),
                    move(0.245F, 0F, 0F, -0.03375F),
                    contact(0.29F, 0F, 0F, -0.000675F),
                    contact(0.34F, 0F, 0F, -0.0243F),
                    move(0.53F, 0F, 0F, -1.1745F),
                    move(0.64F, 0F, 0F, -1.404F),
                    move(0.8F, 0F, 0F, -1.35F)))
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
