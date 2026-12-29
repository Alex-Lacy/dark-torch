package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class SamaelAnimations {
    private SamaelAnimations() {}

    private static Keyframe turn(float time, float pitch, float yaw, float roll) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(pitch, yaw, roll),
            AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe lift(float time, float height) {
        return new Keyframe(time, KeyframeAnimations.posVec(0, height, 0),
            AnimationChannel.Interpolations.CATMULLROM);
    }

    // Each tier follows the shoulder with a slightly longer delay.
    private static AnimationChannel breathe(float length, float delay, float roll) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0, 0, 0, 0),
            turn(length * 0.24F + delay, 0, 0, roll),
            turn(length * 0.68F + delay, 0, 0, -roll * 0.45F),
            turn(length, 0, 0, 0));
    }

    private static AnimationChannel fan(float delay, float sweep) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0, 0, 0, 0),
            turn(0.65F + delay, 0, 0, -sweep * 0.05F),
            turn(1.13F + delay, 0, 0, sweep * 1.04F),
            turn(1.54F + delay, 0, 0, sweep * 0.97F),
            turn(2.46F + delay, 0, 0, sweep),
            turn(3.75F + delay, 0, 0, -sweep * 0.015F),
            turn(4.4F, 0, 0, 0));
    }

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(6F).looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            lift(0F, 0F), lift(1.7F, 0.34F), lift(3F, 0.1F), lift(4.6F, 0.45F), lift(6F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.4F, 6F, 9F, -4F),
            turn(2.7F, 8F, 4F, -3F),
            turn(3.4F, 3F, -5F, 2F),
            turn(5F, -3F, -8F, 4F),
            turn(6F, 0F, 0F, 0F)))
        .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1F, 0F, -12F, 0F),
            turn(1.3F, -5F, -11F, 3F),
            turn(1.65F, 0F, 2F, 0F),
            turn(2.8F, 0F, -14F, 0F),
            turn(3.4F, -8F, 1F, 2F),
            turn(4F, 0F, 3F, 0F),
            turn(5.4F, 0F, -12F, 0F),
            turn(6F, 0F, 0F, 0F)))
        .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(2F, -2F, 3F, 0F),
            turn(3.4F, -10F, 8F, -8F),
            turn(4.5F, 0F, 4F, 0F),
            turn(6F, 0F, 0F, 0F)))
        .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.92F, 0F, 0F, 8F),
            turn(4.38F, 0F, 0F, -5F),
            turn(6F, 0F, 0F, 0F)))
        .addAnimation("rightWing0", breathe(6F, 0.0F, 2.0F))
        .addAnimation("rightWing1", breathe(6F, 0.035F, 2.38F))
        .addAnimation("rightWing2", breathe(6F, 0.07F, 2.76F))
        .addAnimation("rightWing3", breathe(6F, 0.105F, 3.14F))
        .addAnimation("rightWing4", breathe(6F, 0.14F, 3.52F))
        .addAnimation("rightWing5", breathe(6F, 0.175F, 3.9F))
        .addAnimation("leftWing0", breathe(6F, 0.0F, -2.0F))
        .addAnimation("leftWing1", breathe(6F, 0.035F, -2.38F))
        .addAnimation("leftWing2", breathe(6F, 0.07F, -2.76F))
        .addAnimation("leftWing3", breathe(6F, 0.105F, -3.14F))
        .addAnimation("leftWing4", breathe(6F, 0.14F, -3.52F))
        .addAnimation("leftWing5", breathe(6F, 0.175F, -3.9F))
        .build();

    public static final AnimationDefinition GREET = AnimationDefinition.Builder.withLength(2.8F)
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            lift(0F, 0F), lift(0.44F, 0.85F), lift(1.28F, 0.05F), lift(1.95F, 0.55F), lift(2.8F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.32F, -9F, 23F, 7F),
            turn(0.75F, -6F, 10F, 9F),
            turn(1.26F, 16F, -3F, 0F),
            turn(1.95F, -6F, -7F, -6F),
            turn(2.8F, 0F, 0F, 0F)))
        .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.4F, -4F, 0F, 0F),
            turn(0.98F, -46F, -8F, 10F),
            turn(1.45F, -38F, -4F, 4F),
            turn(2.25F, -6F, 3F, 0F),
            turn(2.8F, 0F, 0F, 0F)))
        .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.85F, -14F, 0F, 38F),
            turn(1.3F, -6F, -9F, 58F),
            turn(2F, 4F, 0F, 10F),
            turn(2.8F, 0F, 0F, 0F)))
        .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.896F, 0F, 0F, 8F),
            turn(2.044F, 0F, 0F, -5F),
            turn(2.8F, 0F, 0F, 0F)))
        .addAnimation("rightWing0", breathe(2.8F, 0.0F, 2.0F))
        .addAnimation("rightWing1", breathe(2.8F, 0.035F, 2.38F))
        .addAnimation("rightWing2", breathe(2.8F, 0.07F, 2.76F))
        .addAnimation("rightWing3", breathe(2.8F, 0.105F, 3.14F))
        .addAnimation("rightWing4", breathe(2.8F, 0.14F, 3.52F))
        .addAnimation("rightWing5", breathe(2.8F, 0.175F, 3.9F))
        .addAnimation("leftWing0", breathe(2.8F, 0.0F, -2.0F))
        .addAnimation("leftWing1", breathe(2.8F, 0.035F, -2.38F))
        .addAnimation("leftWing2", breathe(2.8F, 0.07F, -2.76F))
        .addAnimation("leftWing3", breathe(2.8F, 0.105F, -3.14F))
        .addAnimation("leftWing4", breathe(2.8F, 0.14F, -3.52F))
        .addAnimation("leftWing5", breathe(2.8F, 0.175F, -3.9F))
        .build();

    public static final AnimationDefinition SPEAK = AnimationDefinition.Builder.withLength(4F).looping()
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            lift(0F, 0F), lift(0.7F, 0.58F), lift(1.37F, 0.1F), lift(2.1F, 0.6F), lift(3.1F, 0.14F), lift(4F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.45F, 7F, -9F, -4F),
            turn(0.82F, -5F, -10F, -7F),
            turn(1.3F, 4F, -4F, -4F),
            turn(1.9F, -8F, 8F, 6F),
            turn(2.6F, 5F, 13F, 8F),
            turn(3F, -3F, 9F, 4F),
            turn(3.4F, 6F, 3F, 2F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.52F, -27F, -5F, -6F),
            turn(1F, -19F, -9F, -2F),
            turn(1.55F, -34F, -2F, -5F),
            turn(2.4F, -4F, 0F, 0F),
            turn(3.4F, -2F, -6F, 0F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.65F, 8F, 0F, -60F),
            turn(1.6F, -9F, 0F, -93F),
            turn(2.5F, 0F, 0F, -5F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.6F, -3F, 2F, 0F),
            turn(2.4F, -30F, 1F, 6F),
            turn(2.92F, -18F, 5F, 2F),
            turn(3.4F, -25F, 4F, 0F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.28F, 0F, 0F, 8F),
            turn(2.92F, 0F, 0F, -5F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("rightWing0", breathe(4F, 0.0F, 2.0F))
        .addAnimation("rightWing1", breathe(4F, 0.035F, 2.38F))
        .addAnimation("rightWing2", breathe(4F, 0.07F, 2.76F))
        .addAnimation("rightWing3", breathe(4F, 0.105F, 3.14F))
        .addAnimation("rightWing4", breathe(4F, 0.14F, 3.52F))
        .addAnimation("rightWing5", breathe(4F, 0.175F, 3.9F))
        .addAnimation("leftWing0", breathe(4F, 0.0F, -2.0F))
        .addAnimation("leftWing1", breathe(4F, 0.035F, -2.38F))
        .addAnimation("leftWing2", breathe(4F, 0.07F, -2.76F))
        .addAnimation("leftWing3", breathe(4F, 0.105F, -3.14F))
        .addAnimation("leftWing4", breathe(4F, 0.14F, -3.52F))
        .addAnimation("leftWing5", breathe(4F, 0.175F, -3.9F))
        .build();

    public static final AnimationDefinition OFFER = AnimationDefinition.Builder.withLength(3.6F)
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            lift(0F, 0F), lift(0.45F, 0.12F), lift(1.1F, 1F), lift(1.9F, 0.65F), lift(2.52F, 0.9F), lift(3.6F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.45F, 8F, 0F, 0F),
            turn(1.13F, -10F, 0F, -4F),
            turn(1.85F, -4F, 14F, -8F),
            turn(2.55F, -6F, -15F, 6F),
            turn(3.12F, 5F, -4F, 2F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.152F, 0F, 0F, 8F),
            turn(2.628F, 0F, 0F, -5F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.34F, -6F, -3F, 0F),
            turn(0.83F, -39F, 9F, 0F),
            turn(1.4F, -33F, 8F, 0F),
            turn(2F, -33F, 7F, 0F),
            turn(2.56F, -42F, 9F, 0F),
            turn(3.18F, -9F, 0F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.33F, -5F, 0F, -8F),
            turn(0.85F, -40F, 0F, -9F),
            turn(1.48F, -32F, 0F, -14F),
            turn(2.61F, -37F, 0F, -12F),
            turn(3.22F, 0F, 0F, -10F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("rightWing0", breathe(3.6F, 0.0F, 2.0F))
        .addAnimation("rightWing1", breathe(3.6F, 0.035F, 2.38F))
        .addAnimation("rightWing2", breathe(3.6F, 0.07F, 2.76F))
        .addAnimation("rightWing3", breathe(3.6F, 0.105F, 3.14F))
        .addAnimation("rightWing4", breathe(3.6F, 0.14F, 3.52F))
        .addAnimation("rightWing5", breathe(3.6F, 0.175F, 3.9F))
        .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.34F, -6F, 3F, 0F),
            turn(1.01F, -39F, -9F, 0F),
            turn(1.4F, -33F, -8F, 0F),
            turn(2F, -43F, -7F, 0F),
            turn(2.56F, -30F, -9F, 0F),
            turn(3.18F, -9F, 0F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("leftHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.33F, -5F, 0F, 8F),
            turn(1.03F, -40F, 0F, 9F),
            turn(1.48F, -32F, 0F, 14F),
            turn(2.61F, -37F, 0F, 12F),
            turn(3.22F, 0F, 0F, 10F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("leftWing0", breathe(3.6F, 0.0F, -2.0F))
        .addAnimation("leftWing1", breathe(3.6F, 0.035F, -2.38F))
        .addAnimation("leftWing2", breathe(3.6F, 0.07F, -2.76F))
        .addAnimation("leftWing3", breathe(3.6F, 0.105F, -3.14F))
        .addAnimation("leftWing4", breathe(3.6F, 0.14F, -3.52F))
        .addAnimation("leftWing5", breathe(3.6F, 0.175F, -3.9F))
        .build();

    public static final AnimationDefinition AMUSED = AnimationDefinition.Builder.withLength(2.4F)
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            lift(0F, 0F), lift(0.35F, 0.1F), lift(0.68F, 1.4F), lift(0.92F, 0.5F), lift(1.15F, 1.1F), lift(1.7F, 0.15F), lift(2.4F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.35F, 9F, 7F, 7F),
            turn(0.64F, -21F, 12F, 12F),
            turn(0.93F, -6F, 9F, 8F),
            turn(1.16F, -15F, 6F, 9F),
            turn(1.65F, 6F, -6F, -5F),
            turn(2F, -3F, -4F, -3F),
            turn(2.4F, 0F, 0F, 0F)))
        .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.4F, -12F, -4F, 0F),
            turn(0.84F, -55F, -8F, -4F),
            turn(1.18F, -47F, -9F, 0F),
            turn(1.48F, -51F, -7F, 0F),
            turn(2F, -9F, 0F, 0F),
            turn(2.4F, 0F, 0F, 0F)))
        .addAnimation("rightHand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.68F, -12F, -4F, -45F),
            turn(1.44F, -7F, -3F, -56F),
            turn(2F, 0F, 0F, -9F),
            turn(2.4F, 0F, 0F, 0F)))
        .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.768F, 0F, 0F, 8F),
            turn(1.752F, 0F, 0F, -5F),
            turn(2.4F, 0F, 0F, 0F)))
        .addAnimation("rightWing0", breathe(2.4F, 0.0F, 2.0F))
        .addAnimation("rightWing1", breathe(2.4F, 0.035F, 2.38F))
        .addAnimation("rightWing2", breathe(2.4F, 0.07F, 2.76F))
        .addAnimation("rightWing3", breathe(2.4F, 0.105F, 3.14F))
        .addAnimation("rightWing4", breathe(2.4F, 0.14F, 3.52F))
        .addAnimation("rightWing5", breathe(2.4F, 0.175F, 3.9F))
        .addAnimation("leftWing0", breathe(2.4F, 0.0F, -2.0F))
        .addAnimation("leftWing1", breathe(2.4F, 0.035F, -2.38F))
        .addAnimation("leftWing2", breathe(2.4F, 0.07F, -2.76F))
        .addAnimation("leftWing3", breathe(2.4F, 0.105F, -3.14F))
        .addAnimation("leftWing4", breathe(2.4F, 0.14F, -3.52F))
        .addAnimation("leftWing5", breathe(2.4F, 0.175F, -3.9F))
        .build();

    public static final AnimationDefinition UNFOLD = AnimationDefinition.Builder.withLength(4.4F)
        .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
            lift(0F, 0F), lift(0.67F, 0.08F), lift(1.18F, 1.65F), lift(1.72F, 1F), lift(2.46F, 1.38F), lift(3.7F, 0.15F), lift(4.4F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.72F, 17F, 0F, 0F),
            turn(1.16F, -18F, 0F, 0F),
            turn(1.8F, -7F, 0F, 0F),
            turn(2.58F, -4F, 10F, 9F),
            turn(3.65F, 8F, 2F, 1F),
            turn(4.4F, 0F, 0F, 0F)))
        .addAnimation("halo", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.408F, 0F, 0F, 8F),
            turn(3.212F, 0F, 0F, -5F),
            turn(4.4F, 0F, 0F, 0F)))
        .addAnimation("rightSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.72F, -4F, -5F, 0F),
            turn(1.3F, -31F, 11F, 0F),
            turn(2.45F, -22F, 7F, 0F),
            turn(3.78F, -3F, 0F, 0F),
            turn(4.4F, 0F, 0F, 0F)))
        .addAnimation("rightWing0", fan(0.0F, 99F))
        .addAnimation("rightWing1", fan(0.055F, 84F))
        .addAnimation("rightWing2", fan(0.11F, 70F))
        .addAnimation("rightWing3", fan(0.165F, 56F))
        .addAnimation("rightWing4", fan(0.22F, 42F))
        .addAnimation("rightWing5", fan(0.275F, 26F))
        .addAnimation("leftSleeve", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.72F, -4F, 5F, 0F),
            turn(1.3F, -31F, -11F, 0F),
            turn(2.45F, -22F, -7F, 0F),
            turn(3.78F, -3F, 0F, 0F),
            turn(4.4F, 0F, 0F, 0F)))
        .addAnimation("leftWing0", fan(0.0F, -99F))
        .addAnimation("leftWing1", fan(0.055F, -84F))
        .addAnimation("leftWing2", fan(0.11F, -70F))
        .addAnimation("leftWing3", fan(0.165F, -56F))
        .addAnimation("leftWing4", fan(0.22F, -42F))
        .addAnimation("leftWing5", fan(0.275F, -26F))
        .build();
}
