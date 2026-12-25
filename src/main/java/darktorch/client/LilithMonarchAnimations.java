package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class LilithMonarchAnimations {
    private static Keyframe turn(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe move(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe size(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition PERCH = AnimationDefinition.Builder.withLength(7.6F).looping()
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 4F, -6F, 3F),
                    turn(1.42F, 0F, -52F, -4F),
                    turn(2.5F, -4F, -66F, -9F),
                    turn(3.2F, 3F, -60F, 1F),
                    turn(3.65F, 7F, -12F, 9F),
                    turn(4.24F, 2F, 4F, 2F),
                    turn(4.64F, -5F, 58F, -6F),
                    turn(5.8F, 6F, 73F, 4F),
                    turn(6.36F, 4F, 69F, 7F),
                    turn(7F, 1F, 7F, -3F),
                    turn(7.6F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition FLY = AnimationDefinition.Builder.withLength(3F).looping()
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, 18F, -12F),
                    turn(0.66F, -12F, 31F, -51F),
                    turn(1.12F, -16F, 39F, -57F),
                    turn(1.62F, 12F, 41F, -5F),
                    turn(2F, 20F, 35F, 26F),
                    turn(2.43F, 13F, 21F, 17F),
                    turn(3F, 4F, 18F, -12F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -6F, -37F),
                    turn(0.66F, 0F, -5F, -33F),
                    turn(1.12F, 0F, 5F, -58F),
                    turn(1.62F, 0F, 11F, -80F),
                    turn(2F, 0F, 6F, -46F),
                    turn(2.43F, 0F, -9F, -24F),
                    turn(3F, 0F, -6F, -37F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, -18F, 12F),
                    turn(0.66F, -12F, -31F, 51F),
                    turn(1.12F, -16F, -39F, 57F),
                    turn(1.62F, 12F, -41F, 5F),
                    turn(2F, 20F, -35F, -26F),
                    turn(2.43F, 13F, -21F, -17F),
                    turn(3F, 4F, -18F, 12F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 6F, 37F),
                    turn(0.66F, 0F, 5F, 33F),
                    turn(1.12F, 0F, -5F, 58F),
                    turn(1.62F, 0F, -11F, 80F),
                    turn(2F, 0F, -6F, 46F),
                    turn(2.43F, 0F, 9F, 24F),
                    turn(3F, 0F, 6F, 37F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.85F, 0F, -12F, 3F),
                    move(1.42F, 0F, -9F, 1F),
                    move(2.19F, 0F, 11F, -5F),
                    move(3F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 19F, 0F, 0F),
                    turn(1F, 12F, 0F, 1F),
                    turn(2F, 25F, 0F, -1F),
                    turn(3F, 19F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -12F, 0F, 0F),
                    turn(1F, -4F, 6F, -2F),
                    turn(2F, -20F, 1F, 3F),
                    turn(3F, -12F, 0F, 0F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 14F, 0F, 0F),
                    turn(2F, -19F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 12F, 0F, -6F),
                    turn(1F, 23F, 0F, -10F),
                    turn(2F, 3F, 0F, -4F),
                    turn(3F, 12F, 0F, -6F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 12F, 0F, 6F),
                    turn(1F, 23F, 0F, 10F),
                    turn(2F, 3F, 0F, 4F),
                    turn(3F, 12F, 0F, 6F)))
            .build();

    // Match FLY at both ends. The game supplies forward travel. Talons strike at 1.2 s.
    public static final AnimationDefinition STOOP = AnimationDefinition.Builder.withLength(2.6F)
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, 18F, -12F),
                    turn(0.6F, 12F, -23F, 11F),
                    turn(0.96F, 4F, -31F, 19F),
                    turn(1.2F, -19F, 20F, -43F),
                    turn(1.53F, -8F, 39F, -32F),
                    turn(2F, 17F, 34F, 18F),
                    turn(2.6F, 4F, 18F, -12F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -6F, -37F),
                    turn(0.6F, 0F, -15F, -15F),
                    turn(0.96F, 0F, -11F, -21F),
                    turn(1.2F, 0F, 4F, -47F),
                    turn(1.53F, 0F, 12F, -63F),
                    turn(2F, 0F, 0F, -38F),
                    turn(2.6F, 0F, -6F, -37F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, -18F, 12F),
                    turn(0.6F, 12F, 23F, -11F),
                    turn(0.96F, 4F, 31F, -19F),
                    turn(1.2F, -19F, -20F, 43F),
                    turn(1.53F, -8F, -39F, 32F),
                    turn(2F, 17F, -34F, -18F),
                    turn(2.6F, 4F, -18F, 12F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 6F, 37F),
                    turn(0.6F, 0F, 15F, 15F),
                    turn(0.96F, 0F, 11F, 21F),
                    turn(1.2F, 0F, -4F, 47F),
                    turn(1.53F, 0F, -12F, 63F),
                    turn(2F, 0F, 0F, 38F),
                    turn(2.6F, 0F, 6F, 37F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.63F, 0F, 18F, 4F),
                    move(0.97F, 0F, 10F, 0F),
                    move(1.2F, 0F, -22F, -8F),
                    move(1.39F, 0F, -25F, -6F),
                    move(2F, 0F, 6F, 3F),
                    move(2.6F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 19F, 0F, 0F),
                    turn(0.7F, 38F, 0F, -5F),
                    turn(0.95F, 26F, 0F, 0F),
                    turn(1.2F, -18F, 0F, 0F),
                    turn(1.48F, -10F, 0F, 3F),
                    turn(2F, 12F, 0F, 0F),
                    turn(2.6F, 19F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -12F, 0F, 0F),
                    turn(0.7F, -24F, 0F, 6F),
                    turn(1F, 0F, 0F, 0F),
                    turn(1.2F, 27F, 0F, 0F),
                    turn(1.55F, 18F, -9F, 0F),
                    turn(2.6F, -12F, 0F, 0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 12F, 0F, -6F),
                    turn(0.68F, 21F, 0F, -9F),
                    turn(0.97F, -39F, 0F, -18F),
                    turn(1.19F, -60F, 0F, -12F),
                    turn(1.45F, -42F, 0F, -15F),
                    turn(2F, 5F, 0F, -6F),
                    turn(2.6F, 12F, 0F, -6F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.86F, 13F, 0F, 0F),
                    turn(1.14F, 38F, 0F, 0F),
                    turn(1.33F, 16F, 0F, 0F),
                    turn(1.8F, -10F, 0F, 0F),
                    turn(2.6F, 0F, 0F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 12F, 0F, 6F),
                    turn(0.68F, 21F, 0F, 9F),
                    turn(0.97F, -39F, 0F, 18F),
                    turn(1.19F, -60F, 0F, 12F),
                    turn(1.45F, -42F, 0F, 15F),
                    turn(2F, 5F, 0F, 6F),
                    turn(2.6F, 12F, 0F, 6F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.86F, 13F, 0F, 0F),
                    turn(1.14F, 38F, 0F, 0F),
                    turn(1.33F, 16F, 0F, 0F),
                    turn(1.8F, -10F, 0F, 0F),
                    turn(2.6F, 0F, 0F, 0F)))
            .build();

    // Counterrotate the hips to hold the perch through the downstroke at 1.31 s.
    public static final AnimationDefinition WINGS = AnimationDefinition.Builder.withLength(2.8F)
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.38F, 7F, -6F, 9F),
                    turn(0.9F, -10F, 18F, -49F),
                    turn(1.12F, -22F, 31F, -66F),
                    turn(1.31F, 21F, 62F, 16F),
                    turn(1.55F, 28F, 47F, 26F),
                    turn(2.14F, 0F, 25F, -14F),
                    turn(2.8F, 0F, 0F, 0F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.38F, 0F, 4F, 1F),
                    turn(0.9F, 0F, -14F, -32F),
                    turn(1.12F, 0F, -7F, -60F),
                    turn(1.31F, 0F, 16F, -69F),
                    turn(1.55F, 0F, 10F, -36F),
                    turn(2.14F, 0F, 3F, -27F),
                    turn(2.8F, 0F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.38F, 7F, 6F, -9F),
                    turn(0.9F, -10F, -18F, 49F),
                    turn(1.12F, -22F, -31F, 66F),
                    turn(1.31F, 21F, -62F, -16F),
                    turn(1.55F, 28F, -47F, -26F),
                    turn(2.14F, 0F, -25F, 14F),
                    turn(2.8F, 0F, 0F, 0F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.38F, 0F, -4F, -1F),
                    turn(0.9F, 0F, 14F, 32F),
                    turn(1.12F, 0F, 7F, 60F),
                    turn(1.31F, 0F, -16F, 69F),
                    turn(1.55F, 0F, -10F, 36F),
                    turn(2.14F, 0F, -3F, 27F),
                    turn(2.8F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0.0F, -0.0F),
                    move(0.48F, 0F, -0.071F, -1.359F),
                    move(1.1F, 0F, -0.284F, 2.703F),
                    move(1.34F, 0F, -0.443F, -3.365F),
                    move(1.68F, 0F, -0.239F, -2.481F),
                    move(2.3F, 0F, -0.018F, 0.68F),
                    move(2.8F, 0F, 0.0F, -0.0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.48F, -6F, 0F, 0F),
                    turn(1.1F, 12F, 0F, 0F),
                    turn(1.34F, -15F, 0F, 0F),
                    turn(1.68F, -11F, 0F, 0F),
                    turn(2.3F, 3F, 0F, 0F),
                    turn(2.8F, 0F, 0F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.48F, -6F, 0F, 0F),
                    turn(1.1F, 12F, 0F, 0F),
                    turn(1.34F, -15F, 0F, 0F),
                    turn(1.68F, -11F, 0F, 0F),
                    turn(2.3F, 3F, 0F, 0F),
                    turn(2.8F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.48F, 6F, 0F, 0F),
                    turn(1.1F, -12F, 0F, 0F),
                    turn(1.34F, 15F, 0F, 0F),
                    turn(1.68F, 11F, 0F, 0F),
                    turn(2.3F, -3F, 0F, 0F),
                    turn(2.8F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.81F, 8F, 7F, 3F),
                    turn(1.14F, 18F, 0F, 0F),
                    turn(1.37F, -10F, 0F, 0F),
                    turn(2F, 3F, -8F, -4F),
                    turn(2.8F, 0F, 0F, 0F)))
            .build();

    // Fold the wrists inward and bring the gem outside the feathers at 1.6 s.
    public static final AnimationDefinition MANTLE = AnimationDefinition.Builder.withLength(3.8F)
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.62F, -7F, 27F, -37F),
                    turn(1.11F, 0F, 58F, -23F),
                    turn(1.58F, 0F, 102F, 0F),
                    turn(2.12F, 0F, 104F, 1F),
                    turn(2.53F, 0F, 87F, -6F),
                    turn(3F, 12F, 31F, 4F),
                    turn(3.8F, 0F, 0F, 0F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.62F, 0F, -3F, -28F),
                    turn(1.11F, 0F, 9F, -55F),
                    turn(1.58F, 0F, 41F, -55F),
                    turn(2.12F, 0F, 40F, -54F),
                    turn(2.53F, 0F, 37F, -51F),
                    turn(3F, 0F, 7F, -44F),
                    turn(3.8F, 0F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.62F, -7F, -27F, 37F),
                    turn(1.11F, 0F, -58F, 23F),
                    turn(1.58F, 0F, -102F, 0F),
                    turn(2.12F, 0F, -104F, -1F),
                    turn(2.53F, 0F, -87F, 6F),
                    turn(3F, 12F, -31F, -4F),
                    turn(3.8F, 0F, 0F, 0F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.62F, 0F, 3F, 28F),
                    turn(1.11F, 0F, -9F, 55F),
                    turn(1.58F, 0F, -41F, 55F),
                    turn(2.12F, 0F, -40F, 54F),
                    turn(2.53F, 0F, -37F, 51F),
                    turn(3F, 0F, -7F, 44F),
                    turn(3.8F, 0F, 0F, 0F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(1F, 1F, 1.25F, 1F),
                    size(1.6F, 1F, 2.1F, 1F),
                    size(2.1F, 1F, 2.22F, 1F),
                    size(3F, 1F, 1F, 1F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(1F, 1F, 1.25F, 1F),
                    size(1.6F, 1F, 2.1F, 1F),
                    size(2.1F, 1F, 2.22F, 1F),
                    size(3F, 1F, 1F, 1F)))
            .addAnimation("mask", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("diadem", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("breast", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.23F, 1F, 1F, 1F),
                    size(1.58F, 0.001F, 0.001F, 0.001F),
                    size(2.16F, 0.001F, 0.001F, 0.001F),
                    size(2.62F, 1F, 1F, 1F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.85F, 0F, 7F, -4F),
                    move(1.65F, 0F, -12F, -2F),
                    move(2.13F, 0F, -15F, -2F),
                    move(2.84F, 0F, 4F, -6F),
                    move(3.8F, 0F, 0F, 0F)))
            .addAnimation("gem", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(1.1F, 0F, 0F, 0F),
                    move(1.6F, 0F, 0F, -82F),
                    move(2.14F, 0F, 3F, -86F),
                    move(2.75F, 0F, 0F, 0F),
                    move(3.8F, 0F, 0F, 0F)))
            .build();

    // Reach forward before rolling the crown beneath the face.
    public static final AnimationDefinition STARE = AnimationDefinition.Builder.withLength(3.6F)
            .addAnimation("neck", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(0F, 1F, 1F, 1F),
                    size(0.5F, 1F, 1F, 1F),
                    size(1.3F, 1F, 1F, 2.05F),
                    size(2.15F, 1F, 1F, 2.24F),
                    size(2.74F, 1F, 1F, 1.92F),
                    size(3.6F, 1F, 1F, 1F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0.0F, -0.0F),
                    move(0.54F, 0F, -0.071F, 1.359F),
                    move(1.36F, 0F, -1.033F, -5.08F),
                    move(2.3F, 0F, -1.218F, -5.494F),
                    move(3.1F, 0F, -0.032F, -0.907F),
                    move(3.6F, 0F, 0.0F, -0.0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 6F, 0F, 0F),
                    turn(1.36F, -23F, 0F, 0F),
                    turn(2.3F, -25F, 0F, 0F),
                    turn(3.1F, -4F, 0F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, 6F, 0F, 0F),
                    turn(1.36F, -23F, 0F, 0F),
                    turn(2.3F, -25F, 0F, 0F),
                    turn(3.1F, -4F, 0F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.54F, -6F, 0F, 0F),
                    turn(1.36F, 23F, 0F, 0F),
                    turn(2.3F, 25F, 0F, 0F),
                    turn(3.1F, 4F, 0F, 0F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.5F, 0F, 5F, 0F),
                    move(1.3F, 0F, -9F, -41F),
                    move(2.15F, 0F, -13F, -47F),
                    move(2.74F, 0F, -7F, -34F),
                    move(3.6F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.6F, 12F, 7F, -14F),
                    turn(1.24F, -16F, 4F, 21F),
                    turn(1.87F, 12F, 0F, 174F),
                    turn(2.19F, 14F, -4F, 189F),
                    turn(2.54F, 11F, 3F, 178F),
                    turn(3.13F, -4F, 0F, 347F),
                    turn(3.6F, 0F, 0F, 360F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 5F, 10F, -8F),
                    turn(1.86F, 11F, -10F, -24F),
                    turn(2.55F, 8F, -14F, -17F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 0F, 0F, -17F),
                    turn(1.86F, 0F, -14F, -26F),
                    turn(2.55F, 0F, -8F, -22F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 5F, -10F, 8F),
                    turn(1.86F, 11F, 10F, 24F),
                    turn(2.55F, 8F, 14F, 17F),
                    turn(3.6F, 0F, 0F, 0F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 0F, 0F, 17F),
                    turn(1.86F, 0F, 14F, 26F),
                    turn(2.55F, 0F, 8F, 22F),
                    turn(3.6F, 0F, 0F, 0F)))
            .build();

    // Release the primaries in sequence, then let the crown fall on its own.
    public static final AnimationDefinition DEATH = AnimationDefinition.Builder.withLength(6.8F)
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.78F, 7F, 4F, 9F),
                    turn(1.68F, -13F, 30F, -52F),
                    turn(2.46F, 0F, 36F, -30F),
                    turn(3.7F, 13F, 24F, -5F),
                    turn(5F, 0F, 27F, 8F)))
            .addAnimation("left_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.78F, 0F, -5F, 0F),
                    turn(1.68F, 0F, 6F, -39F),
                    turn(2.46F, 0F, 8F, -65F),
                    turn(3.7F, 0F, -2F, -49F),
                    turn(5F, 0F, 0F, -46F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.78F, 7F, -4F, -9F),
                    turn(1.68F, -13F, -30F, 52F),
                    turn(2.46F, 0F, -36F, 30F),
                    turn(3.7F, 13F, -24F, 5F),
                    turn(5F, 0F, -27F, -8F)))
            .addAnimation("right_wrist", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.78F, 0F, 5F, 0F),
                    turn(1.68F, 0F, -6F, 39F),
                    turn(2.46F, 0F, -8F, 65F),
                    turn(3.7F, 0F, 2F, 49F),
                    turn(5F, 0F, 0F, 46F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.74F, 20F, 10F, -13F),
                    turn(1.62F, -22F, -6F, 9F),
                    turn(2.55F, 6F, 0F, 0F),
                    turn(3.5F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(0F, 0F, 0F, 0F),
                    move(0.75F, 0F, 2F, 0F),
                    move(2F, 0F, 22F, 0F),
                    move(3.6F, 0F, 31F, 0F),
                    move(5F, 0F, 18F, 0F)))
            .addAnimation("left_hip", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.68F, 1F, 1F, 1F),
                    size(2.88F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_hip", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(1.98F, 1F, 1F, 1F),
                    size(3.21F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("train", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.28F, 1F, 1F, 1F),
                    size(3.54F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("breast", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.58F, 1F, 1F, 1F),
                    size(3.87F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("mask", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.88F, 1F, 1F, 1F),
                    size(4.2F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.1F, 1F, 1F, 1F),
                    size(3.48F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_fan", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.57F, 1F, 1F, 1F),
                    size(3.8F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill0", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.84F, 0F, 0F, 0F),
                    move(2.61F, 28F, 38F, 44F),
                    move(3.99F, 72F, -93F, 92F)))
            .addAnimation("left_quill0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(1.84F, 0F, 0F, 0F),
                    turn(2.84F, 43F, 26F, 40F),
                    turn(3.99F, 190F, 93F, 138F)))
            .addAnimation("left_quill0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.84F, 1F, 1F, 1F),
                    size(3.99F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.0F, 0F, 0F, 0F),
                    move(2.77F, 32F, 31F, -44F),
                    move(4.15F, 61F, -93F, -92F)))
            .addAnimation("left_quill1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.0F, 0F, 0F, 0F),
                    turn(3.0F, 43F, 26F, 46F),
                    turn(4.15F, 190F, 93F, 159F)))
            .addAnimation("left_quill1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.0F, 1F, 1F, 1F),
                    size(4.15F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.16F, 0F, 0F, 0F),
                    move(2.93F, 36F, 24F, 44F),
                    move(4.31F, 50F, -93F, 92F)))
            .addAnimation("left_quill2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.16F, 0F, 0F, 0F),
                    turn(3.16F, 43F, 26F, 52F),
                    turn(4.31F, 190F, 93F, 180F)))
            .addAnimation("left_quill2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.16F, 1F, 1F, 1F),
                    size(4.31F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.32F, 0F, 0F, 0F),
                    move(3.09F, 40F, 17F, -44F),
                    move(4.47F, 39F, -93F, -92F)))
            .addAnimation("left_quill3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.32F, 0F, 0F, 0F),
                    turn(3.32F, 43F, 26F, 58F),
                    turn(4.47F, 190F, 93F, 201F)))
            .addAnimation("left_quill3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.32F, 1F, 1F, 1F),
                    size(4.47F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill4", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.48F, 0F, 0F, 0F),
                    move(3.25F, 44F, 10F, 44F),
                    move(4.63F, 28F, -93F, 92F)))
            .addAnimation("left_quill4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.48F, 0F, 0F, 0F),
                    turn(3.48F, 43F, 26F, 64F),
                    turn(4.63F, 190F, 93F, 222F)))
            .addAnimation("left_quill4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.48F, 1F, 1F, 1F),
                    size(4.63F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill5", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.64F, 0F, 0F, 0F),
                    move(3.41F, 48F, 3F, -44F),
                    move(4.79F, 17F, -93F, -92F)))
            .addAnimation("left_quill5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.64F, 0F, 0F, 0F),
                    turn(3.64F, 43F, 26F, 70F),
                    turn(4.79F, 190F, 93F, 243F)))
            .addAnimation("left_quill5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.64F, 1F, 1F, 1F),
                    size(4.79F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill6", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.8F, 0F, 0F, 0F),
                    move(3.57F, 52F, -4F, 44F),
                    move(4.95F, 6F, -93F, 92F)))
            .addAnimation("left_quill6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.8F, 0F, 0F, 0F),
                    turn(3.8F, 43F, 26F, 76F),
                    turn(4.95F, 190F, 93F, 264F)))
            .addAnimation("left_quill6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.8F, 1F, 1F, 1F),
                    size(4.95F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("left_quill7", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.96F, 0F, 0F, 0F),
                    move(3.73F, 56F, -11F, -44F),
                    move(5.11F, -5F, -93F, -92F)))
            .addAnimation("left_quill7", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.96F, 0F, 0F, 0F),
                    turn(3.96F, 43F, 26F, 82F),
                    turn(5.11F, 190F, 93F, 285F)))
            .addAnimation("left_quill7", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.96F, 1F, 1F, 1F),
                    size(5.11F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.1F, 1F, 1F, 1F),
                    size(3.48F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_fan", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.57F, 1F, 1F, 1F),
                    size(3.8F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill0", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.66F, 0F, 0F, 0F),
                    move(2.43F, -28F, 38F, 44F),
                    move(3.81F, -72F, -93F, 92F)))
            .addAnimation("right_quill0", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(1.66F, 0F, 0F, 0F),
                    turn(2.66F, 43F, -26F, -40F),
                    turn(3.81F, 190F, -93F, -138F)))
            .addAnimation("right_quill0", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.66F, 1F, 1F, 1F),
                    size(3.81F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill1", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.82F, 0F, 0F, 0F),
                    move(2.59F, -32F, 31F, -44F),
                    move(3.97F, -61F, -93F, -92F)))
            .addAnimation("right_quill1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(1.82F, 0F, 0F, 0F),
                    turn(2.82F, 43F, -26F, -46F),
                    turn(3.97F, 190F, -93F, -159F)))
            .addAnimation("right_quill1", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.82F, 1F, 1F, 1F),
                    size(3.97F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill2", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(1.98F, 0F, 0F, 0F),
                    move(2.75F, -36F, 24F, 44F),
                    move(4.13F, -50F, -93F, 92F)))
            .addAnimation("right_quill2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(1.98F, 0F, 0F, 0F),
                    turn(2.98F, 43F, -26F, -52F),
                    turn(4.13F, 190F, -93F, -180F)))
            .addAnimation("right_quill2", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(2.98F, 1F, 1F, 1F),
                    size(4.13F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill3", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.14F, 0F, 0F, 0F),
                    move(2.91F, -40F, 17F, -44F),
                    move(4.29F, -39F, -93F, -92F)))
            .addAnimation("right_quill3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.14F, 0F, 0F, 0F),
                    turn(3.14F, 43F, -26F, -58F),
                    turn(4.29F, 190F, -93F, -201F)))
            .addAnimation("right_quill3", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.14F, 1F, 1F, 1F),
                    size(4.29F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill4", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.3F, 0F, 0F, 0F),
                    move(3.07F, -44F, 10F, 44F),
                    move(4.45F, -28F, -93F, 92F)))
            .addAnimation("right_quill4", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.3F, 0F, 0F, 0F),
                    turn(3.3F, 43F, -26F, -64F),
                    turn(4.45F, 190F, -93F, -222F)))
            .addAnimation("right_quill4", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.3F, 1F, 1F, 1F),
                    size(4.45F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill5", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.46F, 0F, 0F, 0F),
                    move(3.23F, -48F, 3F, -44F),
                    move(4.61F, -17F, -93F, -92F)))
            .addAnimation("right_quill5", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.46F, 0F, 0F, 0F),
                    turn(3.46F, 43F, -26F, -70F),
                    turn(4.61F, 190F, -93F, -243F)))
            .addAnimation("right_quill5", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.46F, 1F, 1F, 1F),
                    size(4.61F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill6", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.62F, 0F, 0F, 0F),
                    move(3.39F, -52F, -4F, 44F),
                    move(4.77F, -6F, -93F, 92F)))
            .addAnimation("right_quill6", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.62F, 0F, 0F, 0F),
                    turn(3.62F, 43F, -26F, -76F),
                    turn(4.77F, 190F, -93F, -264F)))
            .addAnimation("right_quill6", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.62F, 1F, 1F, 1F),
                    size(4.77F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("right_quill7", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2.78F, 0F, 0F, 0F),
                    move(3.55F, -56F, -11F, -44F),
                    move(4.93F, 5F, -93F, -92F)))
            .addAnimation("right_quill7", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2.78F, 0F, 0F, 0F),
                    turn(3.78F, 43F, -26F, -82F),
                    turn(4.93F, 190F, -93F, -285F)))
            .addAnimation("right_quill7", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(3.78F, 1F, 1F, 1F),
                    size(4.93F, 0.001F, 0.001F, 0.001F)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    move(2F, 0F, 0F, 0F),
                    move(3.9F, 0F, 12F, 0F),
                    move(5.1F, 0F, 8F, -4F),
                    move(5.65F, 0F, 13F, -6F),
                    move(6.31F, 0F, -144F, -10F),
                    move(6.46F, 0F, -174F, -11F),
                    move(6.8F, 0F, -175F, -12F)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(2F, 0F, 0F, 0F),
                    turn(4F, 0F, 73F, 4F),
                    turn(5.58F, 0F, 155F, -5F),
                    turn(6.48F, 0F, 206F, 2F),
                    turn(6.8F, 0F, 211F, 0F)))
            .addAnimation("crown", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    size(6.48F, 1F, 1F, 1F),
                    size(6.8F, 0.001F, 0.001F, 0.001F)))
            .build();
}
