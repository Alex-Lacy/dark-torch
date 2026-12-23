package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class FerrymanAnimations {
    private FerrymanAnimations() {}

    private static Keyframe turn(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe shift(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition WAIT = AnimationDefinition.Builder.withLength(6F).looping()
        .addAnimation("ferry", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.5F, 0.25F, 0F, 0.45F),
            turn(3F, 0F, 0F, 0F),
            turn(4.5F, -0.25F, 0F, -0.45F),
            turn(6F, 0F, 0F, 0F)))
        .addAnimation("ferry", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 0F, 0F, 0F),
            shift(1.5F, 0F, 0.24F, 0F),
            shift(3F, 0F, 0F, 0F),
            shift(4.5F, 0F, -0.24F, 0F),
            shift(6F, 0F, 0F, 0F)))
        .addAnimation("lantern", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.5F, 3F, 0F, -5F),
            turn(3F, 0F, 0F, 0F),
            turn(4.5F, -3F, 0F, 5F),
            turn(6F, 0F, 0F, 0F)))
        .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.5F, -2F, 1F, -2F),
            turn(3F, -1F, 0F, -1F),
            turn(4.5F, 1F, -1F, 1F),
            turn(6F, 0F, 0F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.5F, 2F, -3F, 1F),
            turn(3F, 0F, -4F, 0F),
            turn(4.5F, -2F, 1F, -2F),
            turn(6F, 0F, 0F, 0F)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.5F, 0F, -2F, 2F),
            turn(3F, 0F, 0F, 1F),
            turn(4.5F, 0F, 1F, -1F),
            turn(6F, 0F, 0F, 0F)))
        .addAnimation("pole", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(1.5F, 2F, 0F, 0F),
            turn(3F, 1F, 0F, 0F),
            turn(4.5F, -1F, 0F, 0F),
            turn(6F, 0F, 0F, 0F)))
        .build();

    public static final AnimationDefinition TAKE_FARE = AnimationDefinition.Builder.withLength(3.6F)
        .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.5F, -2F, -8F, 2F),
            turn(1.1F, -8F, -21F, 6F),
            turn(1.75F, -9F, -22F, 7F),
            turn(2.2F, -8F, -22F, 6F),
            turn(2.45F, -7F, -20F, 5F),
            turn(2.95F, -2F, -9F, 1F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.5F, -9F, 14F, 0F),
            turn(1.1F, -10F, 20F, -4F),
            turn(1.75F, -7F, 21F, -5F),
            turn(2.2F, -5F, 22F, -4F),
            turn(2.45F, -9F, 24F, -2F),
            turn(2.95F, -10F, 13F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.5F, -9F, 0F, 0F),
            turn(1.1F, -39F, 0F, 0F),
            turn(1.75F, -41F, 0F, 0F),
            turn(2.2F, -40F, 0F, 0F),
            turn(2.45F, -38F, 0F, 0F),
            turn(2.95F, -12F, 0F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.5F, -22F, 0F, 0F),
            turn(1.1F, -9F, 0F, 0F),
            turn(1.75F, -8F, 0F, 0F),
            turn(2.2F, -10F, 0F, 0F),
            turn(2.45F, -15F, 0F, 0F),
            turn(2.95F, -44F, 0F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.5F, -16F, 0F, 0F),
            turn(1.1F, 1F, 0F, 0F),
            turn(1.75F, 2F, 0F, 0F),
            turn(2.2F, 1F, 0F, 0F),
            turn(2.45F, -4F, 0F, 0F),
            turn(2.95F, -15F, 0F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("fingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.5F, 21F, 0F, 0F),
            turn(1.1F, 56F, 0F, 0F),
            turn(1.75F, 57F, 0F, 0F),
            turn(2.2F, 52F, 0F, 0F),
            turn(2.45F, -43F, 0F, 0F),
            turn(2.95F, -49F, 0F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("tips", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.5F, 16F, 0F, 0F),
            turn(1.1F, 40F, 0F, 0F),
            turn(1.75F, 40F, 0F, 0F),
            turn(2.2F, 36F, 0F, 0F),
            turn(2.45F, -42F, 0F, 0F),
            turn(2.95F, -46F, 0F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.5F, 0F, 7F, 0F),
            turn(1.1F, 0F, 19F, -4F),
            turn(1.75F, 0F, 20F, -5F),
            turn(2.2F, 0F, 20F, -4F),
            turn(2.45F, 0F, 18F, -3F),
            turn(2.95F, 0F, 8F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .addAnimation("pole", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.5F, 2F, 0F, 0F),
            turn(1.1F, 8F, 0F, 0F),
            turn(1.75F, 9F, 0F, 0F),
            turn(2.2F, 8F, 0F, 0F),
            turn(2.45F, 7F, 0F, 0F),
            turn(2.95F, 2F, 0F, 0F),
            turn(3.6F, 0F, 0F, 0F)))
        .build();

    public static final AnimationDefinition CAST_OFF = AnimationDefinition.Builder.withLength(2.8F)
        .addAnimation("staff", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 0F, 0F, 0F),
            shift(0.55F, 0F, 0F, 0F),
            shift(1.05F, 0F, 0F, 0F),
            shift(1.68F, 0F, 0F, 0F),
            shift(2.12F, 0F, 12F, 0F),
            shift(2.8F, 0F, 0F, 0F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 0F, -6F, 0F),
            turn(1.05F, 0F, -15F, 0F),
            turn(1.68F, 0F, 37F, 0F),
            turn(2.12F, 0F, 27F, 0F),
            turn(2.8F, 0F, -12F, 0F)))
        .addAnimation("ferry", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 0F, 0F, 0F),
            turn(1.05F, 0F, 0F, 1F),
            turn(1.68F, -0.6F, 0F, 2F),
            turn(2.12F, 0.2F, 0F, -1F),
            turn(2.8F, 0.4F, 0F, 1F)))
        .addAnimation("lantern", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 1F, 0F, 0F),
            turn(1.05F, 3F, 0F, -3F),
            turn(1.68F, -6F, 0F, -6F),
            turn(2.12F, 5F, 0F, 6F),
            turn(2.8F, -3F, 0F, -4F)))
        .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 2F, 13F, -1F),
            turn(1.05F, -5F, 14F, -4F),
            turn(1.68F, -13F, -16F, -7F),
            turn(2.12F, -4F, -11F, -2F),
            turn(2.8F, -7F, 9F, -5F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 7F, 36F, 0F),
            turn(1.05F, 4F, 29F, 2F),
            turn(1.68F, -3F, 14F, 4F),
            turn(2.12F, 5F, 0F, 1F),
            turn(2.8F, 5F, -6F, 4F)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 0F, -7F, 3F),
            turn(1.05F, 0F, 1F, 1F),
            turn(1.68F, 0F, -21F, -4F),
            turn(2.12F, 0F, -16F, -8F),
            turn(2.8F, 0F, 3F, 1F)))
        .addAnimation("pole", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, -6F, 0F, 0F),
            turn(1.05F, -10F, 0F, 0F),
            turn(1.68F, 35F, 0F, 0F),
            turn(2.12F, 25F, 0F, 0F),
            turn(2.8F, -14F, 0F, 2F)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 4F, 0F, 0F),
            turn(1.05F, 14F, 0F, 0F),
            turn(1.68F, -21F, 0F, 0F),
            turn(2.12F, -13F, 0F, 0F),
            turn(2.8F, 16F, 0F, 0F)))
        .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, -8F, 0F, 0F),
            turn(1.05F, -15F, 0F, 0F),
            turn(1.68F, -6F, 0F, 0F),
            turn(2.12F, -4F, 0F, 0F),
            turn(2.8F, -12F, 0F, 0F)))
        .build();

    public static final AnimationDefinition ROW = AnimationDefinition.Builder.withLength(3.6F).looping()
        .addAnimation("staff", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 0F, 0F, 0F),
            shift(0.38F, 0F, 0F, 0F),
            shift(0.94F, 0F, 0F, 0F),
            shift(1.44F, 0F, 0F, 0F),
            shift(1.95F, 0F, 7F, 0F),
            shift(2.52F, 0F, 14F, 0F),
            shift(3.22F, 0F, 12F, 0F),
            shift(3.6F, 0F, 0F, 0F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, -12F, 0F),
            turn(0.38F, 0F, -7F, 0F),
            turn(0.94F, 0F, 19F, 0F),
            turn(1.44F, 0F, 46F, 0F),
            turn(1.95F, 0F, 45F, 0F),
            turn(2.52F, 0F, 28F, 0F),
            turn(3.22F, 0F, 0F, 0F),
            turn(3.6F, 0F, -12F, 0F)))
        .addAnimation("ferry", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0.4F, 0F, 1F),
            turn(0.38F, 0F, 0F, 1.5F),
            turn(0.94F, -0.45F, 0F, 2F),
            turn(1.44F, -0.3F, 0F, 1F),
            turn(1.95F, 0F, 0F, -0.7F),
            turn(2.52F, 0.2F, 0F, -1F),
            turn(3.22F, 0.4F, 0F, 0F),
            turn(3.6F, 0.4F, 0F, 1F)))
        .addAnimation("lantern", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -3F, 0F, -4F),
            turn(0.38F, 1F, 0F, -6F),
            turn(0.94F, 5F, 0F, -4F),
            turn(1.44F, 3F, 0F, 1F),
            turn(1.95F, -1F, 0F, 5F),
            turn(2.52F, -4F, 0F, 6F),
            turn(3.22F, -5F, 0F, 1F),
            turn(3.6F, -3F, 0F, -4F)))
        .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -7F, 9F, -5F),
            turn(0.38F, -10F, 5F, -7F),
            turn(0.94F, -14F, -9F, -8F),
            turn(1.44F, -10F, -22F, -5F),
            turn(1.95F, -3F, -19F, -2F),
            turn(2.52F, 3F, -9F, 1F),
            turn(3.22F, 1F, 4F, -1F),
            turn(3.6F, -7F, 9F, -5F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 5F, -6F, 4F),
            turn(0.38F, 6F, -3F, 5F),
            turn(0.94F, 9F, 6F, 6F),
            turn(1.44F, 6F, 16F, 3F),
            turn(1.95F, 1F, 16F, 2F),
            turn(2.52F, -4F, 9F, 1F),
            turn(3.22F, -2F, -3F, 1F),
            turn(3.6F, 5F, -6F, 4F)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 3F, 1F),
            turn(0.38F, 0F, 2F, 3F),
            turn(0.94F, 0F, -10F, 5F),
            turn(1.44F, 0F, -24F, 0F),
            turn(1.95F, 0F, -26F, -7F),
            turn(2.52F, 0F, -19F, -16F),
            turn(3.22F, 0F, -4F, -12F),
            turn(3.6F, 0F, 3F, 1F)))
        .addAnimation("pole", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -14F, 0F, 2F),
            turn(0.38F, -2F, 0F, 0F),
            turn(0.94F, 23F, 0F, 0F),
            turn(1.44F, 36F, 0F, 0F),
            turn(1.95F, 31F, 0F, 0F),
            turn(2.52F, 10F, 0F, -3F),
            turn(3.22F, -24F, 0F, 1F),
            turn(3.6F, -14F, 0F, 2F)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 16F, 0F, 0F),
            turn(0.38F, 18F, 0F, 0F),
            turn(0.94F, -2F, 0F, 0F),
            turn(1.44F, -24F, 0F, 0F),
            turn(1.95F, -19F, 0F, 0F),
            turn(2.52F, -8F, 0F, 0F),
            turn(3.22F, 8F, 0F, 0F),
            turn(3.6F, 16F, 0F, 0F)))
        .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -12F, 0F, 0F),
            turn(0.38F, -15F, 0F, 0F),
            turn(0.94F, -11F, 0F, 0F),
            turn(1.44F, -4F, 0F, 0F),
            turn(1.95F, -6F, 0F, 0F),
            turn(2.52F, -9F, 0F, 0F),
            turn(3.22F, -12F, 0F, 0F),
            turn(3.6F, -12F, 0F, 0F)))
        .build();
}
