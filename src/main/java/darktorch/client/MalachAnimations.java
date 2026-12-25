package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class MalachAnimations {
    // The right elbow starts bent 90 degrees. The sword shares the wrist's rotation.
    private MalachAnimations() {}

    private static Keyframe turn(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe shift(float t, float x, float y, float z) {
        return new Keyframe(t, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition POSE_1 = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 12F, -6F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -12F, -39F, 0F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 12F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -18F, 39F, 0F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -95F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 38F, 0F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -38F, 0F)))
            .addAnimation("left_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 23F, 0F, 0F)))
            .build();

    public static final AnimationDefinition POSE_2 = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 3F, 34F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -6F, 16F, 4F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 6F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -15F, 48F, 0F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -124F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 24F, 8F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -24F, -8F)))
            .build();

    public static final AnimationDefinition POSE_3 = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 10F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -12F, -31F, 6F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -32F, 22F, 12F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -28F, 0F, 0F)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -54F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -56F, -24F, -30F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -49F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 9F, 24F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -9F, -24F)))
            .build();

    public static final AnimationDefinition POSE_4 = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 5F, -6F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 22F, 16F, -6F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -12F, -28F, 0F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -2F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -3F, -12F, -38F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -34F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 50F, -4F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -50F, 4F)))
            .build();

    public static final AnimationDefinition WAKE = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 0F, 0F, 0F),
                    turn(1.83F, 0F, 0F, 0F),
                    turn(2.1F, 0F, 0F, 0F),
                    turn(2.48F, -3F, -3F, 0F),
                    turn(2.8F, 5F, -11F, 0F),
                    turn(3F, 4F, -9F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 12F, -6F, 0F),
                    turn(1F, 11F, -6F, 0F),
                    turn(1.83F, 9F, -2F, 0F),
                    turn(2.1F, 4F, 6F, -3F),
                    turn(2.48F, 8F, 6F, -4F),
                    turn(2.8F, 9F, 11F, -3F),
                    turn(3F, 10F, 9F, -3F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -12F, -39F, 0F),
                    turn(1F, -12F, -39F, 0F),
                    turn(1.83F, -12F, -39F, 0F),
                    turn(2.1F, -13F, -38F, 0F),
                    turn(2.48F, -17F, -18F, 4F),
                    turn(2.8F, -12F, 14F, 9F),
                    turn(3F, -9F, 16F, 8F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 12F, 0F, 0F),
                    turn(1F, 12F, 0F, 0F),
                    turn(1.83F, 12F, 0F, 0F),
                    turn(2.1F, 11F, 0F, 0F),
                    turn(2.48F, -14F, 0F, 0F),
                    turn(2.8F, -9F, 0F, 0F),
                    turn(3F, -6F, 0F, 0F)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 0F, 0F, 0F),
                    turn(1.83F, 0F, 0F, 0F),
                    turn(2.1F, 0F, 0F, 0F),
                    turn(2.48F, -4F, 0F, 0F),
                    turn(2.8F, -11F, 0F, 0F),
                    turn(3F, -9F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -18F, 39F, 0F),
                    turn(1F, -18F, 39F, 0F),
                    turn(1.83F, -18F, 39F, 0F),
                    turn(2.1F, -18F, 39F, 0F),
                    turn(2.48F, -10F, 18F, -14F),
                    turn(2.8F, 5F, -8F, -15F),
                    turn(3F, 8F, -8F, -12F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -95F, 0F, 0F),
                    turn(1F, -95F, 0F, 0F),
                    turn(1.83F, -95F, 0F, 0F),
                    turn(2.1F, -95F, 0F, 0F),
                    turn(2.48F, -121F, 0F, 0F),
                    turn(2.8F, -38F, 0F, 0F),
                    turn(3F, -29F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 38F, 0F),
                    turn(1F, 0F, 38F, 0F),
                    turn(1.83F, 0F, 38F, 0F),
                    turn(2.1F, 0F, 37F, 1F),
                    turn(2.48F, 0F, 16F, 17F),
                    turn(2.8F, 0F, 21F, 15F),
                    turn(3F, 0F, 24F, 12F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -38F, 0F),
                    turn(1F, 0F, -38F, 0F),
                    turn(1.83F, 0F, -38F, 0F),
                    turn(2.1F, 0F, -37F, -1F),
                    turn(2.48F, 0F, -16F, -17F),
                    turn(2.8F, 0F, -21F, -15F),
                    turn(3F, 0F, -24F, -12F)))
            .addAnimation("left_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 23F, 0F, 0F),
                    turn(1.83F, 23F, 0F, 0F),
                    turn(2.1F, 23F, 0F, 0F),
                    turn(2.48F, 10F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(4.8F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, -9F, 0F),
                    turn(1.4F, 3F, -8F, 0F),
                    turn(2.2F, 3F, -8F, 0F),
                    turn(3.6F, 4F, -10F, 0F),
                    turn(4.8F, 4F, -9F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 10F, 9F, -3F),
                    turn(1.4F, 9F, 8F, -3F),
                    turn(2.2F, 7F, -6F, 2F),
                    turn(3.6F, 11F, -4F, 1F),
                    turn(4.8F, 10F, 9F, -3F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -9F, 16F, 8F),
                    turn(1.4F, -10F, 16F, 8F),
                    turn(2.2F, -10F, 16F, 8F),
                    turn(3.6F, -8F, 17F, 8F),
                    turn(4.8F, -9F, 16F, 8F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -6F, 0F, 0F),
                    turn(1.4F, -8F, 0F, 0F),
                    turn(2.2F, -8F, 0F, 0F),
                    turn(3.6F, -6F, 0F, 0F),
                    turn(4.8F, -6F, 0F, 0F)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -9F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 8F, -8F, -12F),
                    turn(1.4F, 7F, -8F, -12F),
                    turn(2.2F, 7F, -8F, -12F),
                    turn(3.6F, 9F, -8F, -12F),
                    turn(4.8F, 8F, -8F, -12F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -29F, 0F, 0F),
                    turn(1.4F, -31F, 0F, 0F),
                    turn(2.2F, -31F, 0F, 0F),
                    turn(3.6F, -28F, 0F, 0F),
                    turn(4.8F, -29F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 24F, 12F),
                    turn(1.4F, 0F, 22F, 14F),
                    turn(2.2F, 0F, 22F, 14F),
                    turn(3.6F, 0F, 25F, 11F),
                    turn(4.8F, 0F, 24F, 12F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -24F, -12F),
                    turn(1.4F, 0F, -22F, -14F),
                    turn(2.2F, 0F, -22F, -14F),
                    turn(3.6F, 0F, -25F, -11F),
                    turn(4.8F, 0F, -24F, -12F)))
            .build();

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.2F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 5F, 7F, 2F),
                    turn(0.15F, 5F, 7F, 2F),
                    turn(0.3F, 5F, 0F, 0F),
                    turn(0.45F, 5F, -7F, -2F),
                    turn(0.6F, 5F, -7F, -2F),
                    turn(0.75F, 5F, -7F, -2F),
                    turn(0.9F, 5F, 0F, 0F),
                    turn(1.05F, 5F, 7F, 2F),
                    turn(1.2F, 5F, 7F, 2F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 9F, -7F, 0F),
                    turn(0.15F, 9F, -7F, 0F),
                    turn(0.3F, 9F, 0F, 0F),
                    turn(0.45F, 9F, 7F, 0F),
                    turn(0.6F, 9F, 7F, 0F),
                    turn(0.75F, 9F, 7F, 0F),
                    turn(0.9F, 9F, 0F, 0F),
                    turn(1.05F, 9F, -7F, 0F),
                    turn(1.2F, 9F, -7F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 16F, 19F, 9F),
                    turn(0.15F, 16F, 19F, 9F),
                    turn(0.3F, 3F, 19F, 9F),
                    turn(0.45F, -10F, 19F, 9F),
                    turn(0.6F, -10F, 19F, 9F),
                    turn(0.75F, -10F, 19F, 9F),
                    turn(0.9F, 3F, 19F, 9F),
                    turn(1.05F, 16F, 19F, 9F),
                    turn(1.2F, 16F, 19F, 9F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -20F, 0F, 0F)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -15F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -30F, -6F, -13F),
                    turn(0.15F, -30F, -6F, -13F),
                    turn(0.3F, -9F, -6F, -13F),
                    turn(0.45F, 12F, -6F, -13F),
                    turn(0.6F, 12F, -6F, -13F),
                    turn(0.75F, 12F, -6F, -13F),
                    turn(0.9F, -9F, -6F, -13F),
                    turn(1.05F, -30F, -6F, -13F),
                    turn(1.2F, -30F, -6F, -13F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -30F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 25F, 14F),
                    turn(0.15F, 0F, 25F, 14F),
                    turn(0.3F, 0F, 25F, 12F),
                    turn(0.45F, 0F, 25F, 10F),
                    turn(0.6F, 0F, 25F, 10F),
                    turn(0.75F, 0F, 25F, 10F),
                    turn(0.9F, 0F, 25F, 12F),
                    turn(1.05F, 0F, 25F, 14F),
                    turn(1.2F, 0F, 25F, 14F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -25F, -14F),
                    turn(0.15F, 0F, -25F, -14F),
                    turn(0.3F, 0F, -25F, -12F),
                    turn(0.45F, 0F, -25F, -10F),
                    turn(0.6F, 0F, -25F, -10F),
                    turn(0.75F, 0F, -25F, -10F),
                    turn(0.9F, 0F, -25F, -12F),
                    turn(1.05F, 0F, -25F, -14F),
                    turn(1.2F, 0F, -25F, -14F)))
            .addAnimation("malach", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 2F, 1.8F, 0F),
                    shift(0.15F, 2F, -0.5F, 0F),
                    shift(0.3F, 0F, 0F, 0F),
                    shift(0.45F, -2F, 0.6F, 0F),
                    shift(0.6F, -2F, 1.8F, 0F),
                    shift(0.75F, -2F, -0.5F, 0F),
                    shift(0.9F, 0F, 0F, 0F),
                    shift(1.05F, 2F, 0.6F, 0F),
                    shift(1.2F, 2F, 1.8F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -30F, 0F, 0F),
                    turn(0.15F, -16F, 0F, 0F),
                    turn(0.3F, 0F, 0F, 0F),
                    turn(0.45F, 16F, 0F, 0F),
                    turn(0.6F, 27F, 0F, 0F),
                    turn(0.75F, 18F, 0F, 0F),
                    turn(0.9F, -11F, 0F, 0F),
                    turn(1.05F, -31F, 0F, 0F),
                    turn(1.2F, -30F, 0F, 0F)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, 0F, 0F),
                    turn(0.15F, 11F, 0F, 0F),
                    turn(0.3F, 1F, 0F, 0F),
                    turn(0.45F, 2F, 0F, 0F),
                    turn(0.6F, 6F, 0F, 0F),
                    turn(0.75F, 30F, 0F, 0F),
                    turn(0.9F, 48F, 0F, 0F),
                    turn(1.05F, 25F, 0F, 0F),
                    turn(1.2F, 4F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 27F, 0F, 0F),
                    turn(0.15F, 18F, 0F, 0F),
                    turn(0.3F, -11F, 0F, 0F),
                    turn(0.45F, -31F, 0F, 0F),
                    turn(0.6F, -30F, 0F, 0F),
                    turn(0.75F, -16F, 0F, 0F),
                    turn(0.9F, 0F, 0F, 0F),
                    turn(1.05F, 16F, 0F, 0F),
                    turn(1.2F, 27F, 0F, 0F)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 6F, 0F, 0F),
                    turn(0.15F, 30F, 0F, 0F),
                    turn(0.3F, 48F, 0F, 0F),
                    turn(0.45F, 25F, 0F, 0F),
                    turn(0.6F, 4F, 0F, 0F),
                    turn(0.75F, 11F, 0F, 0F),
                    turn(0.9F, 1F, 0F, 0F),
                    turn(1.05F, 2F, 0F, 0F),
                    turn(1.2F, 6F, 0F, 0F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.15F, 0F, 0F, 0F),
                    turn(0.3F, -0.74F, 0F, 0F),
                    turn(0.45F, -13.32F, 0F, 0F),
                    turn(0.6F, -24.42F, 0F, 0F),
                    turn(0.75F, -35.52F, 0F, 0F),
                    turn(0.9F, -27.38F, 0F, 0F),
                    turn(1.05F, 0F, 0F, 0F),
                    turn(1.2F, 0F, 0F, 0F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -24.42F, 0F, 0F),
                    turn(0.15F, -35.52F, 0F, 0F),
                    turn(0.3F, -27.38F, 0F, 0F),
                    turn(0.45F, 0F, 0F, 0F),
                    turn(0.6F, 0F, 0F, 0F),
                    turn(0.75F, 0F, 0F, 0F),
                    turn(0.9F, -0.74F, 0F, 0F),
                    turn(1.05F, -13.32F, 0F, 0F),
                    turn(1.2F, -24.42F, 0F, 0F)))
            .build();

    public static final AnimationDefinition GLIDE = AnimationDefinition.Builder.withLength(1.6F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 36F, -9F, 0F),
                    turn(0.45F, 39F, -8F, 0F),
                    turn(0.88F, 34F, -10F, 0F),
                    turn(1.6F, 36F, -9F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -24F, 0F, 0F),
                    turn(0.45F, -26F, 0F, 0F),
                    turn(0.88F, -23F, 0F, 0F),
                    turn(1.6F, -24F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -45F, 14F, 9F),
                    turn(0.45F, -47F, 15F, 9F),
                    turn(0.88F, -43F, 14F, 10F),
                    turn(1.6F, -45F, 14F, 9F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -1F, 0F, 0F),
                    turn(0.45F, -3F, 0F, 0F),
                    turn(0.88F, 1F, 0F, 0F),
                    turn(1.6F, -1F, 0F, 0F)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -16F, 0F, 0F),
                    turn(0.45F, -17F, 0F, 0F),
                    turn(0.88F, -14F, 0F, 0F),
                    turn(1.6F, -16F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 25F, -8F, -22F),
                    turn(0.45F, 23F, -9F, -24F),
                    turn(0.88F, 29F, -8F, -24F),
                    turn(1.6F, 25F, -8F, -22F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -21F, 0F, 0F),
                    turn(0.45F, -22F, 0F, 0F),
                    turn(0.88F, -20F, 0F, 0F),
                    turn(1.6F, -21F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -5F, 62F),
                    turn(0.45F, 0F, 3F, 75F),
                    turn(0.88F, 0F, 16F, 39F),
                    turn(1.6F, 0F, -5F, 62F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 5F, -62F),
                    turn(0.45F, 0F, -3F, -75F),
                    turn(0.88F, 0F, -16F, -39F),
                    turn(1.6F, 0F, 5F, -62F)))
            .addAnimation("malach", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 3F, 0F),
                    shift(0.45F, 0F, 1F, 0F),
                    shift(0.88F, 0F, 6F, 0F),
                    shift(1.6F, 0F, 3F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 24F, 0F, 0F),
                    turn(0.45F, 21F, 0F, 0F),
                    turn(0.88F, 32F, 0F, 0F),
                    turn(1.6F, 24F, 0F, 0F)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 21F, 0F, 0F),
                    turn(0.45F, 18F, 0F, 0F),
                    turn(0.88F, 27F, 0F, 0F),
                    turn(1.6F, 21F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 6F, 0F, 0F),
                    turn(0.45F, 4F, 0F, 0F),
                    turn(0.88F, 11F, 0F, 0F),
                    turn(1.6F, 6F, 0F, 0F)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 29F, 0F, 0F),
                    turn(0.45F, 22F, 0F, 0F),
                    turn(0.88F, 35F, 0F, 0F),
                    turn(1.6F, 29F, 0F, 0F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -33.3F, 0F, 0F),
                    turn(0.45F, -28.86F, 0F, 0F),
                    turn(0.88F, -43.66F, 0F, 0F),
                    turn(1.6F, -33.3F, 0F, 0F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -25.9F, 0F, 0F),
                    turn(0.45F, -19.24F, 0F, 0F),
                    turn(0.88F, -34.04F, 0F, 0F),
                    turn(1.6F, -25.9F, 0F, 0F)))
            .build();

    // Contact at 0.68 s.
    public static final AnimationDefinition STRIKE = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, -9F, 0F),
                    turn(0.23F, -5F, -18F, 1F),
                    turn(0.46F, -12F, -29F, 3F),
                    turn(0.55F, -9F, -23F, 3F),
                    turn(0.68F, 29F, 18F, -5F),
                    turn(0.76F, 32F, 22F, -6F),
                    turn(1.02F, 26F, 17F, -4F),
                    turn(1.43F, 9F, -3F, 0F),
                    turn(1.8F, 4F, -9F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 10F, 9F, -3F),
                    turn(0.23F, 15F, 18F, 0F),
                    turn(0.46F, 23F, 28F, 0F),
                    turn(0.55F, 20F, 22F, 0F),
                    turn(0.68F, -18F, -18F, 0F),
                    turn(0.76F, -21F, -21F, 0F),
                    turn(1.02F, -14F, -17F, 0F),
                    turn(1.43F, 3F, 3F, 0F),
                    turn(1.8F, 10F, 9F, -3F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -9F, 16F, 8F),
                    turn(0.23F, -54F, 31F, 14F),
                    turn(0.46F, -119F, 35F, 6F),
                    turn(0.55F, -131F, 20F, 4F),
                    turn(0.68F, -88F, -24F, 0F),
                    turn(0.76F, -87F, -25F, 0F),
                    turn(1.02F, -90F, -24F, 2F),
                    turn(1.43F, -39F, 5F, 10F),
                    turn(1.8F, -9F, 16F, 8F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -6F, 0F, 0F),
                    turn(0.23F, -15F, 0F, 0F),
                    turn(0.46F, 7F, 0F, 0F),
                    turn(0.55F, 17F, 0F, 0F),
                    turn(0.68F, 54F, 0F, 0F),
                    turn(0.76F, 57F, 0F, 0F),
                    turn(1.02F, 53F, 0F, 0F),
                    turn(1.43F, 13F, 0F, 0F),
                    turn(1.8F, -6F, 0F, 0F)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -9F, 0F, 0F),
                    turn(0.23F, -30F, 0F, 0F),
                    turn(0.46F, -41F, 0F, 0F),
                    turn(0.55F, -47F, 0F, 0F),
                    turn(0.68F, -29F, 0F, 0F),
                    turn(0.76F, -29F, 0F, 0F),
                    turn(1.02F, -31F, 0F, 0F),
                    turn(1.43F, -22F, 0F, 0F),
                    turn(1.8F, -9F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 8F, -8F, -12F),
                    turn(0.23F, -42F, 9F, -10F),
                    turn(0.46F, -75F, 16F, -6F),
                    turn(0.55F, -68F, 13F, -8F),
                    turn(0.68F, 19F, -16F, -23F),
                    turn(0.76F, 29F, -18F, -25F),
                    turn(1.02F, 21F, -18F, -21F),
                    turn(1.43F, 3F, -10F, -13F),
                    turn(1.8F, 8F, -8F, -12F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -29F, 0F, 0F),
                    turn(0.23F, -43F, 0F, 0F),
                    turn(0.46F, -28F, 0F, 0F),
                    turn(0.55F, -29F, 0F, 0F),
                    turn(0.68F, -21F, 0F, 0F),
                    turn(0.76F, -20F, 0F, 0F),
                    turn(1.02F, -20F, 0F, 0F),
                    turn(1.43F, -35F, 0F, 0F),
                    turn(1.8F, -29F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 24F, 12F),
                    turn(0.23F, 0F, 19F, 20F),
                    turn(0.46F, 0F, 13F, 31F),
                    turn(0.55F, 0F, 10F, 33F),
                    turn(0.68F, 0F, 34F, 11F),
                    turn(0.76F, 0F, 39F, 7F),
                    turn(1.02F, 0F, 33F, 10F),
                    turn(1.43F, 0F, 21F, 17F),
                    turn(1.8F, 0F, 24F, 12F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -24F, -12F),
                    turn(0.23F, 0F, -19F, -20F),
                    turn(0.46F, 0F, -13F, -31F),
                    turn(0.55F, 0F, -10F, -33F),
                    turn(0.68F, 0F, -34F, -11F),
                    turn(0.76F, 0F, -39F, -7F),
                    turn(1.02F, 0F, -33F, -10F),
                    turn(1.43F, 0F, -21F, -17F),
                    turn(1.8F, 0F, -24F, -12F)))
            .addAnimation("malach", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.23F, 1F, 0F, 0F),
                    shift(0.46F, 2F, 0F, 1F),
                    shift(0.55F, 2F, 0F, 1F),
                    shift(0.68F, -1F, -1F, -0.5F),
                    shift(0.76F, -1F, -1.2F, -0.5F),
                    shift(1.02F, -1F, -1F, -0.5F),
                    shift(1.43F, 0F, 0F, 0F),
                    shift(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.23F, 0F, 0F, 0F),
                    shift(0.46F, -1.5F, 0F, 0F),
                    shift(0.55F, -1.5F, 0F, 0F),
                    shift(0.68F, 0F, 0F, 0F),
                    shift(0.76F, 0F, 0F, 0F),
                    shift(1.02F, 0F, 0F, 0F),
                    shift(1.43F, 0F, 0F, 0F),
                    shift(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.23F, -10F, 0F, 3F),
                    turn(0.46F, -26F, 0F, 6F),
                    turn(0.55F, -32F, 0F, 6F),
                    turn(0.68F, -30F, 0F, 5F),
                    turn(0.76F, -33F, 0F, 5F),
                    turn(1.02F, -28F, 0F, 5F),
                    turn(1.43F, -12F, 0F, 3F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.23F, 20F, 0F, 0F),
                    turn(0.46F, 49F, 0F, 0F),
                    turn(0.55F, 50F, 0F, 0F),
                    turn(0.68F, 36F, 0F, 0F),
                    turn(0.76F, 42F, 0F, 0F),
                    turn(1.02F, 34F, 0F, 0F),
                    turn(1.43F, 21F, 0F, 0F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.23F, -10F, 5F, -3F),
                    turn(0.46F, -23F, 9F, -6F),
                    turn(0.55F, -18F, 8F, -6F),
                    turn(0.68F, -6F, 2F, -5F),
                    turn(0.76F, -9F, 0F, -5F),
                    turn(1.02F, -6F, 0F, -5F),
                    turn(1.43F, -9F, 0F, -3F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.23F, -6F, 0F, -2F),
                    turn(0.46F, -9F, 0F, -3F),
                    turn(0.55F, -8F, 0F, -3F),
                    turn(0.68F, 8F, 0F, -6F),
                    turn(0.76F, 9F, 0F, -6F),
                    turn(1.02F, 7F, 0F, -6F),
                    turn(1.43F, -4F, 0F, -3F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.23F, 12F, 0F, 0F),
                    turn(0.46F, 15F, 0F, 0F),
                    turn(0.55F, 17F, 0F, 0F),
                    turn(0.68F, 6F, 0F, 0F),
                    turn(0.76F, 6F, 0F, 0F),
                    turn(1.02F, 6F, 0F, 0F),
                    turn(1.43F, 7F, 0F, 0F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.23F, -6F, -4F, 2F),
                    turn(0.46F, -6F, -6F, 3F),
                    turn(0.55F, -9F, -5F, 3F),
                    turn(0.68F, -14F, -11F, 6F),
                    turn(0.76F, -15F, -12F, 6F),
                    turn(1.02F, -13F, -10F, 6F),
                    turn(1.43F, -3F, -6F, 3F),
                    turn(1.8F, 0F, 0F, 0F)))
            // Turned in his hand, so that the edge comes down first and not the flat.
            .addAnimation("sword", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.4F, 0F, 0F, 90F),
                    turn(1.1F, 0F, 0F, 90F),
                    turn(1.8F, 0F, 0F, 0F)))
            .build();

    // Contact at 0.68 s.
    public static final AnimationDefinition SWEEP = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, -9F, 0F),
                    turn(0.24F, 8F, 19F, -6F),
                    turn(0.47F, 12F, 36F, -9F),
                    turn(0.55F, 14F, 39F, -10F),
                    turn(0.68F, 14F, 1F, 0F),
                    turn(0.84F, 10F, -78F, 8F),
                    turn(1.05F, 8F, -82F, 7F),
                    turn(1.4F, 5F, -21F, 3F),
                    turn(1.8F, 4F, -9F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 10F, 9F, -3F),
                    turn(0.24F, 6F, -19F, 3F),
                    turn(0.47F, 2F, -34F, 4F),
                    turn(0.55F, 1F, -39F, 6F),
                    turn(0.68F, -2F, -7F, 0F),
                    turn(0.84F, 3F, 54F, -4F),
                    turn(1.05F, 5F, 55F, -5F),
                    turn(1.4F, 9F, 21F, -3F),
                    turn(1.8F, 10F, 9F, -3F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -9F, 16F, 8F),
                    turn(0.24F, 8F, 43F, 18F),
                    turn(0.47F, 1F, 57F, 14F),
                    turn(0.55F, -8F, 51F, 10F),
                    turn(0.68F, -22F, -16F, 0F),
                    turn(0.84F, -34F, -11F, 0F),
                    turn(1.05F, -36F, -12F, 0F),
                    turn(1.4F, -23F, -5F, 5F),
                    turn(1.8F, -9F, 16F, 8F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -6F, 0F, 0F),
                    turn(0.24F, -22F, 0F, 0F),
                    turn(0.47F, -26F, 0F, 0F),
                    turn(0.55F, -24F, 0F, 0F),
                    turn(0.68F, -21F, 0F, 0F),
                    turn(0.84F, -13F, 0F, 0F),
                    turn(1.05F, -9F, 0F, 0F),
                    turn(1.4F, -6F, 0F, 0F),
                    turn(1.8F, -6F, 0F, 0F)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -9F, 0F, 0F),
                    turn(0.24F, -32F, 0F, 0F),
                    turn(0.47F, -36F, 0F, 0F),
                    turn(0.55F, -38F, 0F, 0F),
                    turn(0.68F, -18F, 0F, 0F),
                    turn(0.84F, -23F, 0F, 0F),
                    turn(1.05F, -25F, 0F, 0F),
                    turn(1.4F, -27F, 0F, 0F),
                    turn(1.8F, -9F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 8F, -8F, -12F),
                    turn(0.24F, -22F, 29F, -4F),
                    turn(0.47F, -21F, 36F, -6F),
                    turn(0.55F, -18F, 32F, -7F),
                    turn(0.68F, 12F, -8F, -23F),
                    turn(0.84F, -5F, -15F, -33F),
                    turn(1.05F, 2F, -14F, -33F),
                    turn(1.4F, 9F, -10F, -18F),
                    turn(1.8F, 8F, -8F, -12F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -29F, 0F, 0F),
                    turn(0.24F, -99F, 0F, 0F),
                    turn(0.47F, -114F, 0F, 0F),
                    turn(0.55F, -104F, 0F, 0F),
                    turn(0.68F, -45F, 0F, 0F),
                    turn(0.84F, -45F, 0F, 0F),
                    turn(1.05F, -37F, 0F, 0F),
                    turn(1.4F, -29F, 0F, 0F),
                    turn(1.8F, -29F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 24F, 12F),
                    turn(0.24F, 0F, 32F, 8F),
                    turn(0.47F, 0F, 37F, 6F),
                    turn(0.55F, 0F, 38F, 7F),
                    turn(0.68F, 0F, 21F, 16F),
                    turn(0.84F, 0F, 12F, 25F),
                    turn(1.05F, 0F, 14F, 24F),
                    turn(1.4F, 0F, 26F, 13F),
                    turn(1.8F, 0F, 24F, 12F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -24F, -12F),
                    turn(0.24F, 0F, -32F, -8F),
                    turn(0.47F, 0F, -37F, -6F),
                    turn(0.55F, 0F, -38F, -7F),
                    turn(0.68F, 0F, -21F, -16F),
                    turn(0.84F, 0F, -12F, -25F),
                    turn(1.05F, 0F, -14F, -24F),
                    turn(1.4F, 0F, -26F, -13F),
                    turn(1.8F, 0F, -24F, -12F)))
            .addAnimation("malach", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.24F, -1F, 0F, 0F),
                    shift(0.47F, -2F, -0.5F, 0F),
                    shift(0.55F, -2F, -0.7F, 0F),
                    shift(0.68F, 0F, -1F, 0F),
                    shift(0.84F, 2F, -0.9F, 0F),
                    shift(1.05F, 2F, -0.7F, 0F),
                    shift(1.4F, 1F, 0F, 0F),
                    shift(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.24F, 0F, 0F, 0F),
                    shift(0.47F, 0F, 0F, 0F),
                    shift(0.55F, 0F, 0F, -0.3F),
                    shift(0.68F, 0F, 0F, -1.2F),
                    shift(0.84F, 0F, 0F, 0F),
                    shift(1.05F, 0F, 0F, 0F),
                    shift(1.4F, 0F, 0F, 0F),
                    shift(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.24F, -12F, 0F, 3F),
                    turn(0.47F, -21F, 0F, 5F),
                    turn(0.55F, -23F, 0F, 5F),
                    turn(0.68F, -13F, 0F, 8F),
                    turn(0.84F, 6F, 0F, 9F),
                    turn(1.05F, 9F, 0F, 8F),
                    turn(1.4F, -3F, 0F, 4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.24F, 18F, 0F, 0F),
                    turn(0.47F, 28F, 0F, 0F),
                    turn(0.55F, 31F, 0F, 0F),
                    turn(0.68F, 27F, 0F, 0F),
                    turn(0.84F, 15F, 0F, 0F),
                    turn(1.05F, 11F, 0F, 0F),
                    turn(1.4F, 9F, 0F, 0F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.24F, -6F, 12F, -3F),
                    turn(0.47F, -7F, 19F, -5F),
                    turn(0.55F, -8F, 20F, -5F),
                    turn(0.68F, -14F, 2F, -8F),
                    turn(0.84F, -21F, -17F, -9F),
                    turn(1.05F, -20F, -22F, -8F),
                    turn(1.4F, -6F, -8F, -4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.24F, 4F, 0F, -4F),
                    turn(0.47F, 8F, 0F, -6F),
                    turn(0.55F, 8F, 0F, -6F),
                    turn(0.68F, -18F, 0F, -7F),
                    turn(0.84F, -25F, 0F, -5F),
                    turn(1.05F, -24F, 0F, -5F),
                    turn(1.4F, -11F, 0F, -4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.24F, 5F, 0F, 0F),
                    turn(0.47F, 7F, 0F, 0F),
                    turn(0.55F, 7F, 0F, 0F),
                    turn(0.68F, 26F, 0F, 0F),
                    turn(0.84F, 34F, 0F, 0F),
                    turn(1.05F, 32F, 0F, 0F),
                    turn(1.4F, 15F, 0F, 0F),
                    turn(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.24F, -9F, -6F, 4F),
                    turn(0.47F, -15F, -9F, 6F),
                    turn(0.55F, -15F, -9F, 6F),
                    turn(0.68F, -8F, -14F, 7F),
                    turn(0.84F, -9F, -19F, 5F),
                    turn(1.05F, -8F, -19F, 5F),
                    turn(1.4F, -4F, -10F, 4F),
                    turn(1.8F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition KNEEL = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 4F, -9F, 0F),
                    turn(0.28F, 8F, -7F, 2F),
                    turn(0.7F, 14F, -4F, 3F),
                    turn(1.02F, 21F, -2F, 4F),
                    turn(1.19F, 27F, 0F, 4F),
                    turn(1.66F, 20F, 0F, 2F),
                    turn(2.3F, 24F, 0F, 2F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 10F, 9F, -3F),
                    turn(0.28F, 18F, 7F, 4F),
                    turn(0.7F, 21F, 5F, 3F),
                    turn(1.02F, 25F, 3F, 2F),
                    turn(1.19F, 25F, 0F, 0F),
                    turn(1.66F, 21F, 0F, 0F),
                    turn(2.3F, 26F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -9F, 16F, 8F),
                    turn(0.28F, -16F, 18F, 10F),
                    turn(0.7F, -25F, 23F, 12F),
                    turn(1.02F, -34F, 26F, 11F),
                    turn(1.19F, -45F, 26F, 10F),
                    turn(1.66F, -42F, 25F, 10F),
                    turn(2.3F, -44F, 25F, 10F)))
            .addAnimation("right_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -6F, 0F, 0F),
                    turn(0.28F, -10F, 0F, 0F),
                    turn(0.7F, -11F, 0F, 0F),
                    turn(1.02F, -9F, 0F, 0F),
                    turn(1.19F, -8F, 0F, 0F),
                    turn(1.66F, -9F, 0F, 0F),
                    turn(2.3F, -9F, 0F, 0F)))
            .addAnimation("right_hand", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -9F, 0F, 0F),
                    turn(0.28F, -15F, 0F, 0F),
                    turn(0.7F, -18F, 0F, 0F),
                    turn(1.02F, -24F, 0F, 0F),
                    turn(1.19F, -25F, 0F, 0F),
                    turn(1.66F, -25F, 0F, 0F),
                    turn(2.3F, -25F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 8F, -8F, -12F),
                    turn(0.28F, -8F, 1F, -12F),
                    turn(0.7F, -31F, 2F, -10F),
                    turn(1.02F, -49F, 3F, -9F),
                    turn(1.19F, -52F, 4F, -8F),
                    turn(1.66F, -54F, 4F, -8F),
                    turn(2.3F, -54F, 4F, -8F)))
            .addAnimation("left_elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -29F, 0F, 0F),
                    turn(0.28F, -52F, 0F, 0F),
                    turn(0.7F, -37F, 0F, 0F),
                    turn(1.02F, -31F, 0F, 0F),
                    turn(1.19F, -31F, 0F, 0F),
                    turn(1.66F, -32F, 0F, 0F),
                    turn(2.3F, -32F, 0F, 0F)))
            .addAnimation("right_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 24F, 12F),
                    turn(0.28F, 0F, 32F, 6F),
                    turn(0.7F, 0F, 42F, 2F),
                    turn(1.02F, 0F, 55F, -3F),
                    turn(1.19F, 0F, 57F, -4F),
                    turn(1.66F, 0F, 54F, -4F),
                    turn(2.3F, 0F, 55F, -4F)))
            .addAnimation("left_wing", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, -24F, -12F),
                    turn(0.28F, 0F, -32F, -6F),
                    turn(0.7F, 0F, -42F, -2F),
                    turn(1.02F, 0F, -55F, 3F),
                    turn(1.19F, 0F, -57F, 4F),
                    turn(1.66F, 0F, -54F, 4F),
                    turn(2.3F, 0F, -55F, 4F)))
            .addAnimation("malach", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.28F, 0F, 0F, 0F),
                    shift(0.7F, 0F, -4F, 0F),
                    shift(1.02F, 0F, -11F, 0F),
                    shift(1.19F, 0F, -11F, 0F),
                    shift(1.66F, 0F, -11F, 0F),
                    shift(2.3F, 0F, -11F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.28F, 1F, 0F, 0F),
                    turn(0.7F, 6F, 0F, 0F),
                    turn(1.02F, 2F, 0F, 0F),
                    turn(1.19F, 0F, 0F, 0F),
                    turn(1.66F, 0F, 0F, 0F),
                    turn(2.3F, 0F, 0F, 0F)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.28F, 9F, 0F, 0F),
                    turn(0.7F, 56F, 0F, 0F),
                    turn(1.02F, 85F, 0F, 0F),
                    turn(1.19F, 91F, 0F, 0F),
                    turn(1.66F, 91F, 0F, 0F),
                    turn(2.3F, 91F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.28F, -9F, 0F, 0F),
                    turn(0.7F, -43F, 0F, 0F),
                    turn(1.02F, -72F, 0F, 0F),
                    turn(1.19F, -75F, 0F, 0F),
                    turn(1.66F, -75F, 0F, 0F),
                    turn(2.3F, -75F, 0F, 0F)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.28F, 10F, 0F, 0F),
                    turn(0.7F, 41F, 0F, 0F),
                    turn(1.02F, 70F, 0F, 0F),
                    turn(1.19F, 75F, 0F, 0F),
                    turn(1.66F, 75F, 0F, 0F),
                    turn(2.3F, 75F, 0F, 0F)))
            .addAnimation("right_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.28F, -7.4F, 0F, 0F),
                    turn(0.7F, -45.88F, 0F, 0F),
                    turn(1.02F, -64.38F, 0F, 0F),
                    turn(1.19F, -67.34F, 0F, 0F),
                    turn(1.66F, -67.34F, 0F, 0F),
                    turn(2.3F, -67.34F, 0F, 0F)))
            .addAnimation("left_foot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.28F, -0.74F, 0F, 0F),
                    turn(0.7F, 0F, 0F, 0F),
                    turn(1.02F, 0F, 0F, 0F),
                    turn(1.19F, 0F, 0F, 0F),
                    turn(1.66F, 0F, 0F, 0F),
                    turn(2.3F, 0F, 0F, 0F)))
            .build();
}
