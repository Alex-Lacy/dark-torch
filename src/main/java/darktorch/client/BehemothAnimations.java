package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class BehemothAnimations {
    private BehemothAnimations() {}

    private static Keyframe turn(float time, float pitch, float yaw, float roll) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(pitch, yaw, roll), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe shift(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe plant(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    public static final AnimationDefinition GRAZE = AnimationDefinition.Builder.withLength(10F).looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(1.67F, 1F, 2F, -1F),
                    shift(3.33F, 2F, 0F, 1F),
                    shift(5F, 0F, -1F, 2F),
                    shift(6.67F, -2F, 2F, 0F),
                    shift(8.33F, -1F, 1F, -1F),
                    shift(10F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(2F, 1.7F, 1F, -1F),
                    turn(4F, 2F, 0F, -2F),
                    turn(6F, -2F, -2F, 1F),
                    turn(8F, -1F, -1F, 1F),
                    turn(10F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 4F, 5F, -2F),
                    turn(2.6F, 8F, 9F, -6F),
                    turn(3.1F, 7F, 10F, -5F),
                    turn(3.65F, -7F, 4F, 4F),
                    turn(4.4F, -14F, -2F, 3F),
                    turn(5.7F, -9F, -8F, 1F),
                    turn(7.2F, 1F, -12F, 5F),
                    turn(8.2F, 6F, -9F, 4F),
                    turn(9F, -2F, -4F, 0F),
                    turn(10F, 0F, 0F, 0F)))
            .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 3F, 0F, 0F),
                    turn(2F, 10F, 0F, 0F),
                    turn(2.7F, 9F, 0F, 0F),
                    turn(3F, 0F, 0F, 0F),
                    turn(4F, 2F, 0F, 0F),
                    turn(4.6F, 9F, 2F, 0F),
                    turn(5F, 0F, 0F, 0F),
                    turn(5.55F, 7F, -2F, 0F),
                    turn(6F, 0F, 0F, 0F),
                    turn(6.7F, 6F, 1F, 0F),
                    turn(7F, 0F, 0F, 0F),
                    turn(7.9F, 8F, 0F, 0F),
                    turn(8.4F, 0F, 0F, 0F),
                    turn(9.5F, 4F, 0F, 0F),
                    turn(10F, 0F, 0F, 0F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(2.5F, 3F, 13F, 0F),
                    turn(5F, 0F, 0F, 0F),
                    turn(7.5F, -4F, -13F, 0F),
                    turn(10F, 0F, 0F, 0F)))
            .addAnimation("bough", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(2.5F, -3F, -4F, 0F),
                    turn(5F, 1F, 13F, 0F),
                    turn(7.5F, 4F, 4F, 0F),
                    turn(10F, 0F, 0F, 0F)))
            .addAnimation("tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.67F, -6F, -13F, 0F),
                    turn(3.33F, 4F, 3F, 0F),
                    turn(5F, 9F, 13F, 0F),
                    turn(6.67F, -4F, 4F, 0F),
                    turn(8.33F, 6F, -13F, 0F),
                    turn(10F, 0F, 0F, 0F)))
            .build();

    // Each sole travels 88 units in 2.2 seconds of stance. Hind feet lead by one second.

    public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(4F).looping()
            .addAnimation("left_hind_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, -38F),
                    plant(0.2F, 0F, 0F, -30F),
                    plant(1F, 0F, 0F, 2F),
                    plant(2F, 0F, 0F, 42F),
                    plant(2.2F, 0F, 0F, 50F),
                    shift(2.45F, 2F, 7F, 53F),
                    shift(3F, 6F, 18F, 15F),
                    shift(3.55F, 3F, 13F, -28F),
                    shift(3.85F, 0F, 5F, -40F),
                    shift(4F, 0F, 0F, -38F)))
            .addAnimation("left_hind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -39.16F, 0F, 0F),
                    turn(0.2F, -32.04F, 0F, 0F),
                    turn(1F, -3.56F, 0F, 0F),
                    turn(2F, 32.04F, 0F, 0F),
                    turn(2.2F, 39.16F, 0F, 0F),
                    turn(2.45F, 41.83F, 0F, -1.2F),
                    turn(3F, 8.01F, 0F, -3.6F),
                    turn(3.55F, -30.26F, 0F, -1.8F),
                    turn(3.85F, -40.94F, 0F, 0F),
                    turn(4F, -39.16F, 0F, 0F)))
            .addAnimation("left_hind", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, -3.32F, -3.24F),
                    shift(0.2F, 0F, -2.2F, -1.56F),
                    shift(1F, 0F, 1.72F, 5.16F),
                    shift(2F, 0F, -3.88F, 13.56F),
                    shift(2.2F, 0F, -5F, 15.24F),
                    shift(2.45F, 0.8F, -2.48F, 15.87F),
                    shift(3F, 2.4F, 7.46F, 7.89F),
                    shift(3.55F, 1.2F, 3.54F, -1.14F),
                    shift(3.85F, 0F, -1.5F, -3.66F),
                    shift(4F, 0F, -3.32F, -3.24F)))
            .addAnimation("left_fore_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 6F, 18F, 9F),
                    shift(0.55F, 3F, 13F, -34F),
                    shift(0.85F, 0F, 5F, -46F),
                    shift(1F, 0F, 0F, -44F),
                    plant(1.2F, 0F, 0F, -36F),
                    plant(2F, 0F, 0F, -4F),
                    plant(3F, 0F, 0F, 36F),
                    plant(3.2F, 0F, 0F, 44F),
                    shift(3.45F, 2F, 7F, 47F),
                    shift(4F, 6F, 18F, 9F)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 8.01F, 0F, -3.6F),
                    turn(0.55F, -30.26F, 0F, -1.8F),
                    turn(0.85F, -40.94F, 0F, 0F),
                    turn(1F, -39.16F, 0F, 0F),
                    turn(1.2F, -32.04F, 0F, 0F),
                    turn(2F, -3.56F, 0F, 0F),
                    turn(3F, 32.04F, 0F, 0F),
                    turn(3.2F, 39.16F, 0F, 0F),
                    turn(3.45F, 41.83F, 0F, -1.2F),
                    turn(4F, 8.01F, 0F, -3.6F)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 2.4F, 8.3F, 1.89F),
                    shift(0.55F, 1.2F, 2.7F, -7.14F),
                    shift(0.85F, 0F, -2.34F, -9.66F),
                    shift(1F, 0F, -4.16F, -9.24F),
                    shift(1.2F, 0F, -3.04F, -7.56F),
                    shift(2F, 0F, 1.44F, -0.84F),
                    shift(3F, 0F, -3.04F, 7.56F),
                    shift(3.2F, 0F, -4.16F, 9.24F),
                    shift(3.45F, 0.8F, -1.64F, 9.87F),
                    shift(4F, 2.4F, 8.3F, 1.89F)))
            .addAnimation("right_hind_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    plant(0F, 0F, 0F, 42F),
                    plant(0.2F, 0F, 0F, 50F),
                    shift(0.45F, -2F, 7F, 53F),
                    shift(1F, -6F, 18F, 15F),
                    shift(1.55F, -3F, 13F, -28F),
                    shift(1.85F, 0F, 5F, -40F),
                    shift(2F, 0F, 0F, -38F),
                    plant(2.2F, 0F, 0F, -30F),
                    plant(3F, 0F, 0F, 2F),
                    plant(4F, 0F, 0F, 42F)))
            .addAnimation("right_hind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 32.04F, 0F, 0F),
                    turn(0.2F, 39.16F, 0F, 0F),
                    turn(0.45F, 41.83F, 0F, 1.2F),
                    turn(1F, 8.01F, 0F, 3.6F),
                    turn(1.55F, -30.26F, 0F, 1.8F),
                    turn(1.85F, -40.94F, 0F, 0F),
                    turn(2F, -39.16F, 0F, 0F),
                    turn(2.2F, -32.04F, 0F, 0F),
                    turn(3F, -3.56F, 0F, 0F),
                    turn(4F, 32.04F, 0F, 0F)))
            .addAnimation("right_hind", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, -3.88F, 13.56F),
                    shift(0.2F, 0F, -5F, 15.24F),
                    shift(0.45F, -0.8F, -2.48F, 15.87F),
                    shift(1F, -2.4F, 7.46F, 7.89F),
                    shift(1.55F, -1.2F, 3.54F, -1.14F),
                    shift(1.85F, 0F, -1.5F, -3.66F),
                    shift(2F, 0F, -3.32F, -3.24F),
                    shift(2.2F, 0F, -2.2F, -1.56F),
                    shift(3F, 0F, 1.72F, 5.16F),
                    shift(4F, 0F, -3.88F, 13.56F)))
            .addAnimation("right_fore_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    plant(0F, 0F, 0F, -4F),
                    plant(1F, 0F, 0F, 36F),
                    plant(1.2F, 0F, 0F, 44F),
                    shift(1.45F, -2F, 7F, 47F),
                    shift(2F, -6F, 18F, 9F),
                    shift(2.55F, -3F, 13F, -34F),
                    shift(2.85F, 0F, 5F, -46F),
                    shift(3F, 0F, 0F, -44F),
                    plant(3.2F, 0F, 0F, -36F),
                    plant(4F, 0F, 0F, -4F)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -3.56F, 0F, 0F),
                    turn(1F, 32.04F, 0F, 0F),
                    turn(1.2F, 39.16F, 0F, 0F),
                    turn(1.45F, 41.83F, 0F, 1.2F),
                    turn(2F, 8.01F, 0F, 3.6F),
                    turn(2.55F, -30.26F, 0F, 1.8F),
                    turn(2.85F, -40.94F, 0F, 0F),
                    turn(3F, -39.16F, 0F, 0F),
                    turn(3.2F, -32.04F, 0F, 0F),
                    turn(4F, -3.56F, 0F, 0F)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 1.44F, -0.84F),
                    shift(1F, 0F, -3.04F, 7.56F),
                    shift(1.2F, 0F, -4.16F, 9.24F),
                    shift(1.45F, -0.8F, -1.64F, 9.87F),
                    shift(2F, -2.4F, 8.3F, 1.89F),
                    shift(2.55F, -1.2F, 2.7F, -7.14F),
                    shift(2.85F, 0F, -2.34F, -9.66F),
                    shift(3F, 0F, -4.16F, -9.24F),
                    shift(3.2F, 0F, -3.04F, -7.56F),
                    shift(4F, 0F, 1.44F, -0.84F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.5F, 2F, -2F, 0F),
                    shift(1F, 4F, 1F, 0F),
                    shift(1.5F, 3F, -2F, 0F),
                    shift(2F, 0F, 0F, 0F),
                    shift(2.5F, -2F, -2F, 0F),
                    shift(3F, -4F, 1F, 0F),
                    shift(3.5F, -3F, -2F, 0F),
                    shift(4F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.5F, -1F, 2F, 1F),
                    turn(1F, 1F, 3F, 2F),
                    turn(1.5F, 0F, 2F, 1F),
                    turn(2F, 0F, 0F, 0F),
                    turn(2.5F, -1F, -2F, -1F),
                    turn(3F, 1F, -3F, -2F),
                    turn(3.5F, 0F, -2F, -1F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -21F, 0F, 0F),
                    turn(0.5F, -18F, -3F, 0F),
                    turn(1F, -19F, -5F, 0F),
                    turn(1.5F, -23F, -2F, 0F),
                    turn(2F, -21F, 0F, 0F),
                    turn(2.5F, -18F, 3F, 0F),
                    turn(3F, -19F, 5F, 0F),
                    turn(3.5F, -23F, 2F, 0F),
                    turn(4F, -21F, 0F, 0F)))
            .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 1F, 0F, 0F),
                    turn(1F, 4F, 0F, 0F),
                    turn(2F, 2F, 0F, 0F),
                    turn(3F, 5F, 0F, 0F),
                    turn(4F, 1F, 0F, 0F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, 3F, 9F, 0F),
                    turn(2F, 0F, 0F, 0F),
                    turn(3F, -4F, -9F, 0F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("bough", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1F, -3F, -4F, 0F),
                    turn(2F, 1F, 9F, 0F),
                    turn(3F, 4F, 4F, 0F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.67F, -6F, -9F, 0F),
                    turn(1.33F, 4F, 3F, 0F),
                    turn(2F, 9F, 9F, 0F),
                    turn(2.67F, -4F, 4F, 0F),
                    turn(3.33F, 6F, -9F, 0F),
                    turn(4F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition LIE = AnimationDefinition.Builder.withLength(12F).looping()
            .addAnimation("left_hind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 73F, 23F, 0F),
                    turn(6F, 72F, 23F, 0F),
                    turn(12F, 73F, 23F, 0F)))
            .addAnimation("left_hind", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 4F, -53F, 0F)))
            .addAnimation("left_hind_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 24F, 0F, 41F)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -73F, -23F, 0F),
                    turn(6F, -72F, -23F, 0F),
                    turn(12F, -73F, -23F, 0F)))
            .addAnimation("left_fore", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 4F, -53F, 0F)))
            .addAnimation("left_fore_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 24F, 0F, -41F)))
            .addAnimation("right_hind", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 73F, -23F, 0F),
                    turn(6F, 72F, -23F, 0F),
                    turn(12F, 73F, -23F, 0F)))
            .addAnimation("right_hind", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, -4F, -53F, 0F)))
            .addAnimation("right_hind_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, -24F, 0F, 41F)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -73F, 23F, 0F),
                    turn(6F, -72F, 23F, 0F),
                    turn(12F, -73F, 23F, 0F)))
            .addAnimation("right_fore", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, -4F, -53F, 0F)))
            .addAnimation("right_fore_foot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, -24F, 0F, -41F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, -57F, 0F),
                    shift(2F, 0F, -55F, 0F),
                    shift(4F, 0F, -57F, 0F),
                    shift(6F, 0F, -56F, 0F),
                    shift(8F, 0F, -54F, 0F),
                    shift(10F, 0F, -56F, 0F),
                    shift(12F, 0F, -57F, 0F)))
            .addAnimation("throat", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 8F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 12F, -3F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -25F, 5F, 0F),
                    turn(2F, -28F, 6F, 0F),
                    turn(4F, -25F, 5F, 0F),
                    turn(6F, -26F, 3F, 0F),
                    turn(8F, -30F, 1F, 0F),
                    turn(10F, -26F, 4F, 0F),
                    turn(12F, -25F, 5F, 0F)))
            .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(3F, 2F, 0F, 0F),
                    turn(6F, 0F, 0F, 0F),
                    turn(9F, 1F, 0F, 0F),
                    turn(12F, 0F, 0F, 0F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 25F, 6F, 0F),
                    turn(3F, 27F, 10F, 0F),
                    turn(6F, 25F, 7F, 0F),
                    turn(9F, 26F, 3F, 0F),
                    turn(12F, 25F, 6F, 0F)))
            .addAnimation("bough", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 3F, 4F, 0F),
                    turn(3F, 1F, 7F, 0F),
                    turn(6F, 4F, 9F, 0F),
                    turn(9F, 2F, 2F, 0F),
                    turn(12F, 3F, 4F, 0F)))
            .addAnimation("tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, -4F, 2F, 0F),
                    turn(3F, -6F, 7F, 0F),
                    turn(6F, -3F, 0F, 0F),
                    turn(9F, -7F, -5F, 0F),
                    turn(12F, -4F, 2F, 0F)))
            .build();

    public static final AnimationDefinition SHAKE = AnimationDefinition.Builder.withLength(4F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.85F, 2F, -4F, -4F),
                    turn(1.25F, -1F, 4F, 5F),
                    turn(1.7F, 1F, -4F, -5F),
                    turn(2.1F, -1F, 3F, 4F),
                    turn(2.55F, 1F, -2F, -3F),
                    turn(3.1F, -1F, 1F, 2F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(0.9F, -3F, -4F, 0F),
                    shift(1.3F, 4F, 2F, 0F),
                    shift(1.75F, -4F, 0F, 0F),
                    shift(2.2F, 3F, 1F, 0F),
                    shift(2.6F, -2F, -1F, 0F),
                    shift(3.2F, 1F, 1F, 0F),
                    shift(4F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.75F, -9F, -9F, -6F),
                    turn(1F, -16F, -14F, -12F),
                    turn(1.36F, -14F, 18F, 16F),
                    turn(1.78F, -16F, -19F, -17F),
                    turn(2.19F, -13F, 15F, 13F),
                    turn(2.58F, -10F, -10F, -9F),
                    turn(3F, -5F, 6F, 4F),
                    turn(3.52F, 2F, -2F, 0F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.5F, 1F, 0F, 0F),
                    turn(1F, 2F, 0F, 0F),
                    turn(1.5F, 8F, 0F, 0F),
                    turn(2F, 3F, 0F, 0F),
                    turn(2.5F, 6F, 0F, 0F),
                    turn(3F, 2F, 0F, 0F),
                    turn(3.5F, 3F, 0F, 0F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.5F, 2F, 4F, 0F),
                    turn(1F, 6F, 10F, 0F),
                    turn(1.5F, 1F, -9F, 0F),
                    turn(2F, 9F, 12F, 0F),
                    turn(2.5F, 3F, -11F, 0F),
                    turn(3F, 7F, 8F, 0F),
                    turn(3.5F, -2F, -4F, 0F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("bough", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.5F, 1F, 0F, 0F),
                    turn(1F, 4F, 6F, 0F),
                    turn(1.5F, -5F, 14F, 0F),
                    turn(2F, 2F, -13F, 0F),
                    turn(2.5F, -4F, 15F, 0F),
                    turn(3F, 1F, -11F, 0F),
                    turn(3.5F, 3F, 7F, 0F),
                    turn(4F, 0F, 0F, 0F)))
            .addAnimation("tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.5F, -1F, 0F, 0F),
                    turn(1F, -6F, -4F, 0F),
                    turn(1.5F, 5F, 10F, 0F),
                    turn(2F, 12F, 17F, 0F),
                    turn(2.5F, -6F, -16F, 0F),
                    turn(3F, 9F, 13F, 0F),
                    turn(3.5F, -5F, -8F, 0F),
                    turn(4F, 0F, 0F, 0F)))
            .build();

    public static final AnimationDefinition ROAR = AnimationDefinition.Builder.withLength(5F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(1.2F, 3F, -2F, -1F),
                    turn(1.65F, -6F, 2F, 2F),
                    turn(2.2F, -5F, 3F, 1F),
                    turn(3F, -4F, 2F, 0F),
                    turn(4F, 1F, -1F, 0F),
                    turn(5F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    shift(0F, 0F, 0F, 0F),
                    shift(1.2F, 0F, -4F, -3F),
                    shift(1.75F, 0F, 5F, 4F),
                    shift(2.6F, 1F, 3F, 3F),
                    shift(3.7F, 0F, -1F, 1F),
                    shift(4.45F, 0F, 1F, 0F),
                    shift(5F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.8F, 4F, 4F, -2F),
                    turn(1.22F, 6F, 7F, -4F),
                    turn(1.7F, -55F, 9F, 5F),
                    turn(2.05F, -51F, 8F, 3F),
                    turn(2.4F, -54F, 6F, 2F),
                    turn(3F, -46F, 2F, -2F),
                    turn(3.55F, -30F, -4F, -3F),
                    turn(4.5F, 2F, -2F, 0F),
                    turn(5F, 0F, 0F, 0F)))
            .addAnimation("jaw", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.9F, 2F, 0F, 0F),
                    turn(1.28F, 0F, 0F, 0F),
                    turn(1.68F, 36F, 0F, 0F),
                    turn(2F, 31F, 0F, 0F),
                    turn(2.35F, 38F, 0F, 0F),
                    turn(2.8F, 32F, 0F, 0F),
                    turn(3.3F, 24F, 0F, 0F),
                    turn(3.8F, 2F, 0F, 0F),
                    turn(4.35F, 5F, 0F, 0F),
                    turn(5F, 0F, 0F, 0F)))
            .addAnimation("tail", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.83F, -3F, -6F, 0F),
                    turn(1.67F, 4F, -9F, 0F),
                    turn(2.5F, 16F, 4F, 0F),
                    turn(3.33F, 12F, 9F, 0F),
                    turn(4.17F, 6F, 4F, 0F),
                    turn(5F, 0F, 0F, 0F)))
            .addAnimation("bough", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.83F, 1F, 3F, 0F),
                    turn(1.67F, 4F, -7F, 0F),
                    turn(2.5F, -6F, -10F, 0F),
                    turn(3.33F, 3F, 6F, 0F),
                    turn(4.17F, 4F, 9F, 0F),
                    turn(5F, 0F, 0F, 0F)))
            .addAnimation("tip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    turn(0F, 0F, 0F, 0F),
                    turn(0.83F, -2F, 4F, 0F),
                    turn(1.67F, 6F, 0F, 0F),
                    turn(2.5F, -9F, -9F, 0F),
                    turn(3.33F, 5F, -4F, 0F),
                    turn(4.17F, 9F, 6F, 0F),
                    turn(5F, 0F, 0F, 0F)))
            .build();
}
