package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/** How the King of the Wood stands and moves, on the six parts every player has. Lengths and blows are WoodKing's. */
public final class KingOfTheWoodAnimations {
    private KingOfTheWoodAnimations() {}

    private static Keyframe r(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe p(float time, float x, float y, float z) {
        return new Keyframe(time, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    public static final AnimationDefinition GUARD = AnimationDefinition.Builder.withLength(2F).looping()
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -62F, -34F, 6F), r(1F, -66F, -36F, 7F), r(2F, -62F, -34F, 6F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -38F, 30F, -4F), r(1F, -42F, 32F, -4F), r(2F, -38F, 30F, -4F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4F, -10F, 0F), r(1F, 5F, -10F, 0F), r(2F, 4F, -10F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, -0.6F, 0F), p(1F, 0F, -0.9F, 0F), p(2F, 0F, -0.6F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, -0.6F, 0F), p(1F, 0F, -0.9F, 0F), p(2F, 0F, -0.6F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, -0.6F, 0F), p(1F, 0F, -0.9F, 0F), p(2F, 0F, -0.6F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, -0.6F, 0F), p(1F, 0F, -0.9F, 0F), p(2F, 0F, -0.6F, 0F))).build();

    public static final AnimationDefinition CIRCLE = AnimationDefinition.Builder.withLength(1.2F).looping()
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -18F, 0F, 14F), r(0.6F, -24F, 2F, 16F), r(1.2F, -18F, 0F, 14F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -10F, 0F, -12F), r(0.6F, -4F, 0F, -14F), r(1.2F, -10F, 0F, -12F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 5F, 0F, 0F), r(0.6F, 7F, 0F, 0F), r(1.2F, 5F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, -0.3F, 0F), p(0.3F, 0F, 0.2F, 0F), p(0.6F, 0F, -0.3F, 0F), p(0.9F, 0F, 0.2F, 0F),
                    p(1.2F, 0F, -0.3F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, -0.3F, 0F), p(0.3F, 0F, 0.2F, 0F), p(0.6F, 0F, -0.3F, 0F), p(0.9F, 0F, 0.2F, 0F),
                    p(1.2F, 0F, -0.3F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, -0.3F, 0F), p(0.3F, 0F, 0.2F, 0F), p(0.6F, 0F, -0.3F, 0F), p(0.9F, 0F, 0.2F, 0F),
                    p(1.2F, 0F, -0.3F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, -0.3F, 0F), p(0.3F, 0F, 0.2F, 0F), p(0.6F, 0F, -0.3F, 0F), p(0.9F, 0F, 0.2F, 0F),
                    p(1.2F, 0F, -0.3F, 0F))).build();

    public static final AnimationDefinition LUNGE = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -40F, -20F, 0F), r(0.35F, 48F, -10F, 34F), r(0.72F, 56F, -8F, 38F), r(0.8F, -88F, -6F, 0F),
                    r(1F, -86F, -10F, 4F), r(1.5F, -62F, -12F, 14F), r(2.1F, -40F, -10F, 10F), r(2.4F, -40F, -20F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -30F, 20F, 0F), r(0.35F, -74F, 24F, 0F), r(0.72F, -80F, 26F, 0F), r(0.8F, 44F, 0F, -30F),
                    r(1.1F, 38F, 0F, -36F), r(2F, 16F, 0F, -20F), r(2.4F, -30F, 20F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.35F, 10F, 46F, 0F), r(0.72F, 12F, 52F, 0F), r(0.8F, 26F, -30F, 0F),
                    r(1.1F, 34F, -26F, 0F), r(1.8F, 28F, -10F, 0F), r(2.4F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.35F, -2F, 0F, 0F), r(0.8F, -6F, 0F, 0F), r(1.2F, 22F, 0F, 0F),
                    r(1.9F, 16F, 0F, 0F), r(2.4F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.35F, 40F, 14F, 0F), r(0.72F, 44F, 14F, 0F), r(0.8F, 52F, 0F, 0F),
                    r(1.2F, 46F, 0F, 0F), r(2F, 34F, 0F, 0F), r(2.4F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.35F, -36F, 0F, 0F), r(0.72F, -32F, 0F, 0F), r(0.8F, -58F, 0F, 0F),
                    r(1.2F, -50F, 0F, 0F), r(2F, -34F, 0F, 0F), r(2.4F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.35F, 0F, -2.6F, 0F), p(0.72F, 0F, -3F, 0F), p(0.86F, 0F, -2.2F, 0F),
                    p(1.2F, 0F, -3.2F, 0F), p(2F, 0F, -3F, 0F), p(2.3F, 0F, -1F, 0F), p(2.4F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.35F, 0F, -2.6F, 0F), p(0.72F, 0F, -3F, 0F), p(0.86F, 0F, -2.2F, 0F),
                    p(1.2F, 0F, -3.2F, 0F), p(2F, 0F, -3F, 0F), p(2.3F, 0F, -1F, 0F), p(2.4F, 0F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.35F, 0F, -2.6F, 0F), p(0.72F, 0F, -3F, 0F), p(0.86F, 0F, -2.2F, 0F),
                    p(1.2F, 0F, -3.2F, 0F), p(2F, 0F, -3F, 0F), p(2.3F, 0F, -1F, 0F), p(2.4F, 0F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.35F, 0F, -2.6F, 0F), p(0.72F, 0F, -3F, 0F), p(0.86F, 0F, -2.2F, 0F),
                    p(1.2F, 0F, -3.2F, 0F), p(2F, 0F, -3F, 0F), p(2.3F, 0F, -1F, 0F), p(2.4F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.35F, 0F, -2.6F, 0F), p(0.72F, 0F, -3F, 0F), p(0.86F, 0F, -2.2F, 0F),
                    p(1.2F, 0F, -3.2F, 0F), p(2F, 0F, -3F, 0F), p(2.3F, 0F, -1F, 0F), p(2.4F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.35F, 0F, -2.6F, 0F), p(0.72F, 0F, -3F, 0F), p(0.86F, 0F, -2.2F, 0F),
                    p(1.2F, 0F, -3.2F, 0F), p(2F, 0F, -3F, 0F), p(2.3F, 0F, -1F, 0F), p(2.4F, 0F, 0F, 0F))).build();

    public static final AnimationDefinition CUT = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -50F, -20F, 0F), r(0.3F, -168F, -16F, 0F), r(0.58F, -184F, -14F, 0F), r(0.7F, -34F, -20F, 0F),
                    r(0.85F, -16F, -22F, 0F), r(1.4F, -22F, -16F, 0F), r(1.8F, -50F, -20F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -30F, 20F, 0F), r(0.3F, -164F, 18F, 0F), r(0.58F, -180F, 16F, 0F), r(0.7F, -38F, 30F, 0F),
                    r(0.85F, -20F, 32F, 0F), r(1.4F, -14F, 16F, 0F), r(1.8F, -30F, 20F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.3F, -10F, 0F, 0F), r(0.58F, -14F, 0F, 0F), r(0.7F, 24F, 0F, 0F),
                    r(0.9F, 32F, 0F, 0F), r(1.4F, 24F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.4F, -10F, 0F, 0F), r(0.7F, 14F, 0F, 0F), r(1F, 24F, 0F, 0F),
                    r(1.5F, 14F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.3F, 18F, 0F, 0F), r(0.5F, -26F, 0F, 0F), r(0.7F, -34F, 0F, 0F),
                    r(1.4F, -24F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.3F, -10F, 0F, 0F), r(0.6F, 24F, 0F, 0F), r(0.8F, 34F, 0F, 0F),
                    r(1.4F, 24F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, 0.3F, 0F), p(0.7F, 0F, -1.6F, 0F), p(0.95F, 0F, -2.2F, 0F),
                    p(1.4F, 0F, -1.5F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, 0.3F, 0F), p(0.7F, 0F, -1.6F, 0F), p(0.95F, 0F, -2.2F, 0F),
                    p(1.4F, 0F, -1.5F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, 0.3F, 0F), p(0.7F, 0F, -1.6F, 0F), p(0.95F, 0F, -2.2F, 0F),
                    p(1.4F, 0F, -1.5F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, 0.3F, 0F), p(0.7F, 0F, -1.6F, 0F), p(0.95F, 0F, -2.2F, 0F),
                    p(1.4F, 0F, -1.5F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, 0.3F, 0F), p(0.7F, 0F, -1.6F, 0F), p(0.95F, 0F, -2.2F, 0F),
                    p(1.4F, 0F, -1.5F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, 0.3F, 0F), p(0.7F, 0F, -1.6F, 0F), p(0.95F, 0F, -2.2F, 0F),
                    p(1.4F, 0F, -1.5F, 0F), p(1.8F, 0F, 0F, 0F))).build();

    public static final AnimationDefinition PUNISH = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -62F, -34F, 0F), r(0.14F, -50F, -70F, 0F), r(0.3F, -78F, 36F, 0F), r(0.45F, -60F, 48F, 0F),
                    r(0.7F, -62F, -34F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -38F, 30F, 0F), r(0.3F, 10F, 0F, -24F), r(0.7F, -38F, 30F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 4F, -10F, 0F), r(0.14F, 4F, -26F, 0F), r(0.3F, 8F, 26F, 0F), r(0.45F, 8F, 28F, 0F),
                    r(0.7F, 4F, -10F, 0F))).build();

    public static final AnimationDefinition STAGGER = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -62F, -34F, 0F), r(0.12F, -120F, 10F, 60F), r(0.4F, -30F, 0F, 64F), r(1.3F, -10F, 0F, 44F),
                    r(2F, -62F, -34F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -38F, 30F, 0F), r(0.12F, -90F, 0F, -62F), r(0.4F, -20F, 0F, -66F), r(1.3F, 0F, 0F, -40F),
                    r(2F, -38F, 30F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.12F, -22F, 10F, 0F), r(0.5F, -14F, 6F, 0F), r(1F, 18F, 0F, 0F),
                    r(1.5F, 14F, 0F, 0F), r(2F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.12F, -30F, 0F, 0F), r(0.5F, -16F, 14F, 0F), r(1F, 26F, -8F, 0F),
                    r(1.6F, 14F, 0F, 0F), r(2F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.2F, 36F, 0F, 0F), r(0.6F, 24F, 0F, 0F), r(1.4F, 16F, 0F, 0F),
                    r(2F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.2F, -22F, 0F, 0F), r(0.6F, -20F, 0F, 0F), r(1.4F, -18F, 0F, 0F),
                    r(2F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.3F, 0F, -0.8F, 0F), p(1F, 0F, -2F, 0F), p(1.6F, 0F, -1.6F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.3F, 0F, -0.8F, 0F), p(1F, 0F, -2F, 0F), p(1.6F, 0F, -1.6F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.3F, 0F, -0.8F, 0F), p(1F, 0F, -2F, 0F), p(1.6F, 0F, -1.6F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.3F, 0F, -0.8F, 0F), p(1F, 0F, -2F, 0F), p(1.6F, 0F, -1.6F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.3F, 0F, -0.8F, 0F), p(1F, 0F, -2F, 0F), p(1.6F, 0F, -1.6F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.3F, 0F, -0.8F, 0F), p(1F, 0F, -2F, 0F), p(1.6F, 0F, -1.6F, 0F),
                    p(2F, 0F, 0F, 0F))).build();

    public static final AnimationDefinition WIDE = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -30F, 0F, 10F), r(0.45F, -22F, 0F, 96F), r(1.05F, -34F, 0F, 112F), r(1.2F, -60F, 0F, 78F),
                    r(1.45F, -30F, 0F, 50F), r(1.8F, -30F, 0F, 10F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -20F, 0F, -10F), r(0.45F, -22F, 0F, -96F), r(1.05F, -34F, 0F, -112F), r(1.2F, -60F, 0F, -78F),
                    r(1.45F, -30F, 0F, -50F), r(1.8F, -20F, 0F, -10F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.45F, -10F, 0F, 0F), r(1.05F, -16F, 0F, 0F), r(1.2F, 12F, 0F, 0F),
                    r(1.8F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.5F, -24F, 0F, 0F), r(1.05F, -36F, 0F, 0F), r(1.2F, 10F, 0F, 0F),
                    r(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.45F, 6F, 0F, 10F), r(1.3F, 6F, 0F, 10F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.45F, -6F, 0F, -10F), r(1.3F, -6F, 0F, -10F), r(1.8F, 0F, 0F, 0F))).build();

    public static final AnimationDefinition POINTS = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -40F, -20F, 0F), r(0.4F, 20F, 0F, 26F), r(1.1F, 26F, 0F, 30F), r(1.8F, -40F, -20F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -30F, 20F, 0F), r(0.35F, -96F, -4F, 0F), r(1.05F, -92F, -2F, 0F), r(1.2F, -106F, -2F, 0F),
                    r(1.4F, -88F, 0F, 0F), r(1.8F, -30F, 20F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.4F, 0F, 28F, 0F), r(1.1F, 2F, 30F, 0F), r(1.3F, 4F, 24F, 0F),
                    r(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.4F, 20F, 0F, 0F), r(1.3F, 20F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.4F, -16F, 0F, 0F), r(1.3F, -16F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, -0.8F, 0F), p(1.3F, 0F, -0.8F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, -0.8F, 0F), p(1.3F, 0F, -0.8F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, -0.8F, 0F), p(1.3F, 0F, -0.8F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, -0.8F, 0F), p(1.3F, 0F, -0.8F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, -0.8F, 0F), p(1.3F, 0F, -0.8F, 0F), p(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.4F, 0F, -0.8F, 0F), p(1.3F, 0F, -0.8F, 0F), p(1.8F, 0F, 0F, 0F))).build();

    public static final AnimationDefinition GROUND = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -40F, -20F, 0F), r(0.45F, 14F, 0F, 36F), r(1.3F, 14F, 0F, 36F), r(1.8F, -40F, -20F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -30F, 20F, 0F), r(0.45F, -46F, 8F, 0F), r(1.15F, -42F, 8F, 0F), r(1.3F, -60F, 8F, 0F),
                    r(1.8F, -30F, 20F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.45F, 42F, 0F, 0F), r(1.2F, 46F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.45F, 10F, 0F, 0F), r(1.1F, -14F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.45F, 62F, 0F, 0F), r(1.3F, 62F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.45F, -72F, 0F, 0F), r(1.3F, -72F, 0F, 0F), r(1.8F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.45F, 0F, -6.2F, 0F), p(1.15F, 0F, -6.8F, 0F), p(1.3F, 0F, -6.2F, 0F),
                    p(1.8F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.45F, 0F, -6.2F, 0F), p(1.15F, 0F, -6.8F, 0F), p(1.3F, 0F, -6.2F, 0F),
                    p(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.45F, 0F, -6.2F, 0F), p(1.15F, 0F, -6.8F, 0F), p(1.3F, 0F, -6.2F, 0F),
                    p(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.45F, 0F, -6.2F, 0F), p(1.15F, 0F, -6.8F, 0F), p(1.3F, 0F, -6.2F, 0F),
                    p(1.8F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.45F, 0F, -6.2F, 0F), p(1.15F, 0F, -6.8F, 0F), p(1.3F, 0F, -6.2F, 0F),
                    p(1.8F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.45F, 0F, -6.2F, 0F), p(1.15F, 0F, -6.8F, 0F), p(1.3F, 0F, -6.2F, 0F),
                    p(1.8F, 0F, 0F, 0F))).build();

    public static final AnimationDefinition THROW = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -30F, 0F, 0F), r(0.35F, -6F, 0F, 24F), r(0.7F, -120F, 0F, 40F), r(1.25F, -150F, 0F, 52F),
                    r(1.4F, -78F, -10F, 0F), r(1.6F, -20F, -24F, 0F), r(2F, -30F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -20F, 0F, 0F), r(0.6F, -80F, 0F, 0F), r(1.25F, -112F, 4F, 0F), r(1.4F, 20F, 0F, -30F),
                    r(1.7F, 10F, 0F, -20F), r(2F, -20F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.6F, -6F, 30F, 0F), r(1.25F, -18F, 42F, 0F), r(1.4F, 22F, -24F, 0F),
                    r(1.7F, 16F, -14F, 0F), r(2F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(1.2F, -14F, 0F, 0F), r(1.45F, 8F, 0F, 0F), r(2F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.7F, 30F, 0F, 0F), r(1.25F, 34F, 0F, 0F), r(1.42F, -18F, 0F, 0F),
                    r(2F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.7F, -22F, 0F, 0F), r(1.25F, -26F, 0F, 0F), r(1.42F, 22F, 0F, 0F),
                    r(2F, 0F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.7F, 0F, -1F, 0F), p(1.25F, 0F, -1.4F, 0F), p(1.45F, 0F, -1F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.7F, 0F, -1F, 0F), p(1.25F, 0F, -1.4F, 0F), p(1.45F, 0F, -1F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.7F, 0F, -1F, 0F), p(1.25F, 0F, -1.4F, 0F), p(1.45F, 0F, -1F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.7F, 0F, -1F, 0F), p(1.25F, 0F, -1.4F, 0F), p(1.45F, 0F, -1F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.7F, 0F, -1F, 0F), p(1.25F, 0F, -1.4F, 0F), p(1.45F, 0F, -1F, 0F),
                    p(2F, 0F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.7F, 0F, -1F, 0F), p(1.25F, 0F, -1.4F, 0F), p(1.45F, 0F, -1F, 0F),
                    p(2F, 0F, 0F, 0F))).build();

    public static final AnimationDefinition ENTER = AnimationDefinition.Builder.withLength(3F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 4F), r(0.4F, -52F, 0F, 10F), r(0.7F, -46F, 0F, 8F), r(0.8F, -84F, -8F, 6F),
                    r(1.1F, -72F, -30F, 0F), r(1.55F, -70F, -34F, 0F), r(1.8F, -96F, 0F, 6F), r(1.9F, -44F, 0F, 8F),
                    r(2.1F, -20F, 0F, 6F), r(2.35F, -26F, 48F, 0F), r(2.6F, -96F, -10F, 16F), r(2.8F, -68F, -30F, 6F),
                    r(3F, -62F, -34F, 6F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, -4F), r(0.8F, -8F, 0F, -10F), r(1.1F, -40F, 26F, 0F), r(1.6F, -40F, 26F, 0F),
                    r(1.9F, 0F, 0F, -8F), r(2.6F, 4F, 0F, -24F), r(3F, -38F, 30F, -4F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.4F, 12F, -14F, 0F), r(0.75F, 16F, -14F, 0F), r(0.9F, -4F, 0F, 0F),
                    r(1.6F, 0F, 0F, 0F), r(1.9F, 16F, -10F, 0F), r(2.2F, 2F, 0F, 0F), r(3F, 4F, -10F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.4F, 20F, -24F, 0F), r(0.8F, 6F, -10F, 0F), r(1.1F, 20F, -22F, 0F),
                    r(1.6F, 18F, -20F, 0F), r(1.95F, 20F, -14F, 0F), r(2.3F, 0F, 0F, 0F), r(3F, 0F, 0F, 0F))).build();

    public static final AnimationDefinition YIELD = AnimationDefinition.Builder.withLength(6F)
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -60F, -30F, 0F), r(0.5F, -10F, 0F, 14F), r(1.2F, -4F, 0F, 8F), r(2F, -150F, -24F, 0F),
                    r(2.4F, -156F, -26F, 0F), r(3F, -74F, -14F, 0F), r(3.5F, -66F, -14F, 0F), r(6F, -62F, -14F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, -30F, 20F, 0F), r(0.6F, 0F, 0F, -12F), r(1.2F, -20F, 10F, 0F), r(2F, -150F, 24F, 0F),
                    r(2.4F, -156F, 26F, 0F), r(3F, -74F, 14F, 0F), r(3.5F, -66F, 14F, 0F), r(6F, -62F, 14F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(1.2F, 12F, 0F, 0F), r(2.2F, 2F, 0F, 0F), r(3.2F, 16F, 0F, 0F),
                    r(6F, 20F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(1.2F, 24F, 0F, 0F), r(2.2F, 8F, 0F, 0F), r(3.2F, 26F, 0F, 0F),
                    r(6F, 38F, 0F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.5F, 20F, 0F, 0F), r(1.2F, 74F, 0F, 0F), r(6F, 74F, 0F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    r(0F, 0F, 0F, 0F), r(0.5F, -24F, 0F, 0F), r(1.2F, -74F, 0F, 0F), r(6F, -74F, 0F, 0F)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.5F, 0F, -3F, 0F), p(1.2F, 0F, -6.4F, 0F), p(6F, 0F, -6.4F, 0F)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.5F, 0F, -3F, 0F), p(1.2F, 0F, -6.4F, 0F), p(6F, 0F, -6.4F, 0F)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.5F, 0F, -3F, 0F), p(1.2F, 0F, -6.4F, 0F), p(6F, 0F, -6.4F, 0F)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.5F, 0F, -3F, 0F), p(1.2F, 0F, -6.4F, 0F), p(6F, 0F, -6.4F, 0F)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.5F, 0F, -3F, 0F), p(1.2F, 0F, -6.4F, 0F), p(6F, 0F, -6.4F, 0F)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    p(0F, 0F, 0F, 0F), p(0.5F, 0F, -3F, 0F), p(1.2F, 0F, -6.4F, 0F), p(6F, 0F, -6.4F, 0F))).build();
}
