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

    public static final AnimationDefinition TAKE_FARE = AnimationDefinition.Builder.withLength(4F)
        .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 5F, -20F, 8F),
            turn(1F, 15F, -26F, 12F),
            turn(1.55F, 16F, -27F, 14F),
            turn(1.86F, 11F, -25F, 10F),
            turn(2.3F, 3F, -13F, 4F),
            turn(2.78F, 0F, -10F, 3F),
            turn(3.26F, 7F, -7F, 2F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 1F, 18F, -3F),
            turn(1F, 5F, 23F, -6F),
            turn(1.55F, 4F, 24F, -7F),
            turn(1.86F, -5F, 23F, -4F),
            turn(2.3F, 5F, 15F, -4F),
            turn(2.78F, 5F, 14F, -3F),
            turn(3.26F, -13F, 9F, 1F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, -36F, 0F, 0F),
            turn(1F, -61F, 0F, 0F),
            turn(1.55F, -60F, 0F, 0F),
            turn(1.86F, -54F, 0F, 0F),
            turn(2.3F, -48F, -30F, -8F),
            turn(2.78F, -48F, -29F, -8F),
            turn(3.26F, -8F, -12F, 0F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, -12F, 0F, 0F),
            turn(1F, -7F, 0F, 0F),
            turn(1.55F, -6F, 0F, 0F),
            turn(1.86F, -19F, 0F, 0F),
            turn(2.3F, -59F, 0F, 0F),
            turn(2.78F, -60F, 0F, 0F),
            turn(3.26F, -60F, 0F, 0F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, -8F, 0F, 0F),
            turn(1F, 0F, 0F, 0F),
            turn(1.55F, 0F, 0F, 0F),
            turn(1.86F, -10F, 0F, 0F),
            turn(2.3F, -11F, 0F, 0F),
            turn(2.78F, -10F, 0F, 0F),
            turn(3.26F, -6F, 0F, 0F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("fingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 39F, 0F, 0F),
            turn(1F, 55F, 0F, 0F),
            turn(1.55F, 55F, 0F, 0F),
            turn(1.86F, -39F, 0F, 0F),
            turn(2.3F, -42F, 0F, 0F),
            turn(2.78F, -42F, 0F, 0F),
            turn(3.26F, -34F, 0F, 0F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("tips", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 35F, 0F, 0F),
            turn(1F, 43F, 0F, 0F),
            turn(1.55F, 43F, 0F, 0F),
            turn(1.86F, -40F, 0F, 0F),
            turn(2.3F, -43F, 0F, 0F),
            turn(2.78F, -43F, 0F, 0F),
            turn(3.26F, -39F, 0F, 0F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("obols", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 0F, 0F, 0F),
            shift(0.55F, 0F, 0F, 0F),
            shift(1F, 0F, 0F, 0F),
            shift(1.55F, 0F, 0F, -1.5F),
            shift(1.86F, 0F, 0F, -1.5F),
            shift(2.3F, 0F, 0F, -1.5F),
            shift(2.78F, 0F, 0F, -1.5F),
            shift(3.26F, 0F, 0F, 0F),
            shift(4F, 0F, 0F, 0F)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, 0F, 10F, -4F),
            turn(1F, 0F, 18F, -9F),
            turn(1.55F, 0F, 19F, -10F),
            turn(1.86F, 0F, 17F, -7F),
            turn(2.3F, 0F, 8F, -4F),
            turn(2.78F, 0F, 7F, -3F),
            turn(3.26F, 0F, 5F, -1F),
            turn(4F, 0F, 0F, 0F)))
        .addAnimation("pole", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.55F, -4F, 0F, 0F),
            turn(1F, -13F, 0F, 0F),
            turn(1.55F, -15F, 0F, 0F),
            turn(1.86F, -10F, 0F, 0F),
            turn(2.3F, -3F, 0F, 0F),
            turn(2.78F, 0F, 0F, 0F),
            turn(3.26F, 9F, 0F, 0F),
            turn(4F, 0F, 0F, 0F)))
        .build();

    public static final AnimationDefinition CAST_OFF = AnimationDefinition.Builder.withLength(3F)
        .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, -4F, -31F, 4F),
            turn(0.95F, 15F, -76F, 4F),
            turn(1.32F, 15F, -90F, 4F),
            turn(1.95F, 15F, -111F, 5F),
            turn(2.42F, 15F, -94F, 4F),
            turn(3F, 15F, -67F, 4F)))
        .addAnimation("drive", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, -4F, 0F, 0F),
            turn(0.95F, -31F, 0F, 0F),
            turn(1.32F, -6F, 0F, 0F),
            turn(1.95F, 37F, 0F, 0F),
            turn(2.42F, 16F, 0F, 0F),
            turn(3F, -34F, 0F, 0F)))
        .addAnimation("drive", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 0F, 0F, 0F),
            shift(0.43F, 0F, 0F, 0F),
            shift(0.95F, 4F, 0F, -1F),
            shift(1.32F, 4F, -2F, 0F),
            shift(1.95F, 4F, -6F, 1F),
            shift(2.42F, 4F, -3F, 1F),
            shift(3F, 4F, 0F, -1F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, 5F, -37F, 0F),
            turn(0.95F, -9F, -12F, 14F),
            turn(1.32F, -6F, 18F, 6F),
            turn(1.95F, 9F, 34F, -16F),
            turn(2.42F, 4F, 41F, -10F),
            turn(3F, -6F, 30F, 14F)))
        .addAnimation("staff", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 0F, 0F, 0F),
            shift(0.43F, 0F, 0F, 0F),
            shift(0.95F, 0F, 0F, 0F),
            shift(1.32F, 0F, 0F, 0F),
            shift(1.95F, 0F, 4F, 0F),
            shift(2.42F, 0F, 16F, 0F),
            shift(3F, 0F, 0F, 0F)))
        .addAnimation("ferry", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, 0F, 0F, 0F),
            turn(0.95F, 0F, 0F, 1F),
            turn(1.32F, 0F, 0F, 2F),
            turn(1.95F, -2F, 0F, 4F),
            turn(2.42F, 1F, 0F, -1F),
            turn(3F, 0F, 0F, 1F)))
        .addAnimation("lantern", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, 0F, 0F, -3F),
            turn(0.95F, 0F, 0F, 4F),
            turn(1.32F, 3F, 0F, -7F),
            turn(1.95F, 12F, 0F, -13F),
            turn(2.42F, -9F, 0F, 9F),
            turn(3F, -4F, 0F, -4F)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 0F, 0F, 0F),
            shift(0.43F, 0F, 0F, -1F),
            shift(0.95F, 0F, 0F, -2F)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, 0F, 44F, 18F),
            turn(0.95F, 0F, 93F, 43F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, 0F, -37F, 0F),
            turn(0.95F, 0F, -83F, 0F)))
        .addAnimation("pole", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, -6F, 0F, -14F),
            turn(0.95F, -24F, 0F, -31F)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, -31F, -11F, -6F),
            turn(0.95F, -63F, -29F, -9F)))
        .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, -3F, 0F, 0F),
            turn(0.95F, 26F, 0F, 0F)))
        .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, -5F, 0F, 0F),
            turn(0.95F, -5F, 0F, 0F)))
        .addAnimation("fingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, -24F, 0F, 0F),
            turn(0.95F, -42F, 0F, 0F)))
        .addAnimation("tips", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 0F),
            turn(0.43F, -24F, 0F, 0F),
            turn(0.95F, -44F, 0F, 0F)))
        .build();

    // Both fists stay fixed relative to the shaft. Drive from the hips, then lift the shaft through the hands.
    public static final AnimationDefinition ROW = AnimationDefinition.Builder.withLength(4.5F).looping()
        .addAnimation("spine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 15F, -67F, 4F),
            turn(0.42F, 15F, -73F, 4F),
            turn(0.88F, 15F, -86F, 4F),
            turn(1.4F, 15F, -99F, 4F),
            turn(1.95F, 15F, -112F, 4F),
            turn(2.48F, 15F, -117F, 4F),
            turn(2.96F, 15F, -111F, 4F),
            turn(3.49F, 15F, -93F, 4F),
            turn(4.04F, 15F, -73F, 4F),
            turn(4.5F, 15F, -67F, 4F)))
        .addAnimation("drive", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -34F, 0F, 0F),
            turn(0.42F, -26F, 0F, 0F),
            turn(0.88F, -12F, 0F, 0F),
            turn(1.4F, 4F, 0F, 0F),
            turn(1.95F, 22F, 0F, 0F),
            turn(2.48F, 36F, 0F, 0F),
            turn(2.96F, 32F, 0F, 0F),
            turn(3.49F, 8F, 0F, 0F),
            turn(4.04F, -26F, 0F, 0F),
            turn(4.5F, -34F, 0F, 0F)))
        .addAnimation("drive", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 4F, 0F, -1F),
            shift(0.42F, 4F, -1F, -1F),
            shift(0.88F, 4F, -2F, 0F),
            shift(1.4F, 4F, -4F, 0F),
            shift(1.95F, 4F, -5F, 1F),
            shift(2.48F, 4F, -6F, 1F),
            shift(2.96F, 4F, -5F, 1F),
            shift(3.49F, 4F, -1F, 0F),
            shift(4.04F, 4F, 0F, -1F),
            shift(4.5F, 4F, 0F, -1F)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -6F, 30F, 14F),
            turn(0.42F, -7F, 32F, 11F),
            turn(0.88F, -3F, 34F, 7F),
            turn(1.4F, 2F, 39F, -2F),
            turn(1.95F, 6F, 44F, -12F),
            turn(2.48F, 12F, 44F, -20F),
            turn(2.96F, 9F, 39F, -18F),
            turn(3.49F, 1F, 34F, -4F),
            turn(4.04F, -4F, 30F, 10F),
            turn(4.5F, -6F, 30F, 14F)))
        .addAnimation("staff", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 0F, 0F, 0F),
            shift(0.42F, 0F, 0F, 0F),
            shift(0.88F, 0F, 0F, 0F),
            shift(1.4F, 0F, 0F, 0F),
            shift(1.95F, 0F, 0F, 0F),
            shift(2.48F, 0F, 4F, 0F),
            shift(2.96F, 0F, 14F, 0F),
            shift(3.49F, 0F, 17F, 0F),
            shift(4.04F, 0F, 13F, 0F),
            shift(4.5F, 0F, 0F, 0F)))
        .addAnimation("ferry", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 0F, 1F),
            turn(0.42F, 0F, 0F, 2F),
            turn(0.88F, -0.3F, 0F, 3F),
            turn(1.4F, -0.7F, 0F, 3F),
            turn(1.95F, -1F, 0F, 3F),
            turn(2.48F, -0.5F, 0F, 2F),
            turn(2.96F, 0.5F, 0F, 1F),
            turn(3.49F, 0.7F, 0F, -1F),
            turn(4.04F, 0.2F, 0F, 0F),
            turn(4.5F, 0F, 0F, 1F)))
        .addAnimation("lantern", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -4F, 0F, -4F),
            turn(0.42F, 0F, 0F, -7F),
            turn(0.88F, 3F, 0F, -5F),
            turn(1.4F, 6F, 0F, 0F),
            turn(1.95F, 4F, 0F, 5F),
            turn(2.48F, 0F, 0F, 7F),
            turn(2.96F, -5F, 0F, 3F),
            turn(3.49F, -6F, 0F, -1F),
            turn(4.04F, -5F, 0F, -3F),
            turn(4.5F, -4F, 0F, -4F)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
            shift(0F, 0F, 0F, -2F)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, 93F, 43F)))
        .addAnimation("grip", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 0F, -83F, 0F)))
        .addAnimation("pole", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -24F, 0F, -31F)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -63F, -29F, -9F)))
        .addAnimation("elbow", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, 26F, 0F, 0F)))
        .addAnimation("palm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -5F, 0F, 0F)))
        .addAnimation("fingers", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -42F, 0F, 0F)))
        .addAnimation("tips", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            turn(0F, -44F, 0F, 0F)))
        .build();

}
