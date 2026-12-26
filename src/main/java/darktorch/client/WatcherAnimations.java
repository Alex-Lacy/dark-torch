package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class WatcherAnimations {
    private WatcherAnimations() {}

    private static AnimationChannel turn(float x, float y, float z) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR),
                new Keyframe(1F, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.LINEAR));
    }

    private static AnimationChannel shift(float x, float y, float z) {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
                new Keyframe(0F, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR),
                new Keyframe(1F, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR));
    }

    private static AnimationChannel size(float x, float y, float z) {
        return new AnimationChannel(AnimationChannel.Targets.SCALE,
                new Keyframe(0F, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR),
                new Keyframe(1F, KeyframeAnimations.scaleVec(x, y, z), AnimationChannel.Interpolations.LINEAR));
    }

    public static final AnimationDefinition STAND = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("gap0", size(0F, 0F, 0F))
            .addAnimation("gap1", size(0F, 0F, 0F))
            .addAnimation("head", turn(4F, -5F, 3F))
            .addAnimation("left_arm", turn(5F, 0F, -2F))
            .addAnimation("left_elbow", turn(-11F, 0F, 2F))
            .addAnimation("left_hand", turn(-2F, 0F, 0F))
            .addAnimation("right_arm", turn(7F, 0F, 3F))
            .addAnimation("right_elbow", turn(-10F, 0F, -3F))
            .addAnimation("right_hand", turn(6F, 0F, 0F))
            .build();

    public static final AnimationDefinition STEP_LEFT = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("gap0", size(0F, 0F, 0F))
            .addAnimation("gap1", size(0F, 0F, 0F))
            .addAnimation("body", shift(0F, -2.4F, 0F))
            .addAnimation("body", turn(12F, 0F, 0F))
            .addAnimation("head", turn(-11F, 12F, -6F))
            .addAnimation("left_leg", shift(0F, -2.4F, 0F))
            .addAnimation("left_leg", turn(-31F, 0F, -3F))
            .addAnimation("left_knee", turn(17F, 0F, 0F))
            .addAnimation("left_foot", turn(6F, 0F, 3F))
            .addAnimation("left_arm", turn(18F, 0F, -6F))
            .addAnimation("left_elbow", turn(-24F, 0F, 6F))
            .addAnimation("left_hand", turn(-18F, 0F, 0F))
            .addAnimation("right_leg", shift(0F, -2.4F, 0F))
            .addAnimation("right_leg", turn(16F, 0F, 2F))
            .addAnimation("right_knee", turn(27F, 0F, 0F))
            .addAnimation("right_foot", turn(-21F, 0F, -2F))
            .addAnimation("right_arm", turn(-26F, 0F, 5F))
            .addAnimation("right_elbow", turn(-24F, 0F, -5F))
            .addAnimation("right_hand", turn(21F, 0F, 0F))
            .build();

    public static final AnimationDefinition STEP_RIGHT = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("gap0", size(0F, 0F, 0F))
            .addAnimation("gap1", size(0F, 0F, 0F))
            .addAnimation("body", shift(0F, -1.2F, 0F))
            .addAnimation("body", turn(20F, 0F, 0F))
            .addAnimation("head", turn(-25F, -16F, 9F))
            .addAnimation("left_leg", shift(0F, -1.2F, 0F))
            .addAnimation("left_leg", turn(1F, 0F, -3F))
            .addAnimation("left_knee", turn(45F, 0F, 0F))
            .addAnimation("left_foot", turn(-7F, 0F, 3F))
            .addAnimation("left_arm", turn(-49F, 0F, -9F))
            .addAnimation("left_elbow", turn(-24F, 0F, 9F))
            .addAnimation("left_hand", turn(8F, 0F, 0F))
            .addAnimation("right_leg", shift(0F, -1.2F, 0F))
            .addAnimation("right_leg", turn(-22F, 0F, 1F))
            .addAnimation("right_knee", turn(17F, 0F, 0F))
            .addAnimation("right_foot", turn(5F, 0F, -1F))
            .addAnimation("right_arm", turn(21F, 0F, 4F))
            .addAnimation("right_elbow", turn(-22F, 0F, -4F))
            .addAnimation("right_hand", turn(-16F, 0F, 0F))
            .build();

    public static final AnimationDefinition CRAWL = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("gap0", size(0F, 0F, 0F))
            .addAnimation("gap1", size(0F, 0F, 0F))
            .addAnimation("body", shift(0F, -18F, 6F))
            .addAnimation("body", turn(72F, 0F, 0F))
            .addAnimation("head", turn(-58F, 9F, -9F))
            .addAnimation("ring", turn(45F, 0F, 0F))
            .addAnimation("left_leg", shift(0F, -18F, 6F))
            .addAnimation("left_leg", turn(-68F, 0F, -18F))
            .addAnimation("left_knee", turn(145F, 0F, 0F))
            .addAnimation("left_foot", turn(-51F, 0F, 18F))
            .addAnimation("left_arm", turn(-187F, 0F, 30F))
            .addAnimation("left_elbow", turn(99F, 0F, -30F))
            .addAnimation("left_hand", turn(-38F, 0F, 0F))
            .addAnimation("right_leg", shift(0F, -18F, 6F))
            .addAnimation("right_leg", turn(-50F, 0F, 14F))
            .addAnimation("right_knee", turn(142F, 0F, 0F))
            .addAnimation("right_foot", turn(-73F, 0F, -14F))
            .addAnimation("right_arm", turn(-179F, 0F, -34F))
            .addAnimation("right_elbow", turn(125F, 0F, 34F))
            .addAnimation("right_hand", turn(-76F, 0F, 0F))
            .build();

    public static final AnimationDefinition REACH = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("gap0", size(0F, 0F, 0F))
            .addAnimation("gap1", size(0F, 0F, 0F))
            .addAnimation("body", shift(0F, -24F, 0F))
            .addAnimation("body", turn(94F, 0F, 0F))
            .addAnimation("head", turn(-37F, -6F, 5F))
            .addAnimation("ring", turn(28F, 0F, 0F))
            .addAnimation("left_leg", shift(0F, -24F, 0F))
            .addAnimation("left_leg", turn(-78F, 0F, -19F))
            .addAnimation("left_knee", turn(173F, 0F, 0F))
            .addAnimation("left_foot", turn(-65F, 0F, 19F))
            .addAnimation("left_arm", turn(-178F, 0F, 13F))
            .addAnimation("left_elbow", turn(1F, 0F, -13F))
            .addAnimation("left_hand", turn(-7F, 0F, 0F))
            .addAnimation("right_leg", shift(0F, -24F, 0F))
            .addAnimation("right_leg", turn(75F, 0F, 11F))
            .addAnimation("right_knee", turn(11F, 0F, 0F))
            .addAnimation("right_foot", turn(78F, 0F, -11F))
            .addAnimation("right_arm", turn(-180F, 0F, -16F))
            .addAnimation("right_elbow", turn(5F, 0F, 16F))
            .addAnimation("right_hand", turn(-9F, 0F, 0F))
            .build();

    public static final AnimationDefinition SIT = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("gap0", size(0F, 0F, 0F))
            .addAnimation("gap1", size(0F, 0F, 0F))
            .addAnimation("body", shift(0F, -12F, 3F))
            .addAnimation("head", turn(13F, 0F, -6F))
            .addAnimation("trail", turn(158F, 0F, 0F))
            .addAnimation("left_leg", shift(0F, -12F, 3F))
            .addAnimation("left_leg", turn(-82F, 0F, 0F))
            .addAnimation("left_knee", turn(82F, 0F, 0F))
            .addAnimation("left_arm", shift(0.1F, 0F, -1F))
            .addAnimation("left_arm", turn(-12F, 0F, -16F))
            .addAnimation("left_elbow", turn(3F, 0F, 16F))
            .addAnimation("left_hand", turn(-81F, 0F, 0F))
            .addAnimation("right_leg", shift(0F, -12F, 3F))
            .addAnimation("right_leg", turn(-82F, 0F, 0F))
            .addAnimation("right_knee", turn(82F, 0F, 0F))
            .addAnimation("right_arm", shift(-0.1F, 0F, -1F))
            .addAnimation("right_arm", turn(-8F, 0F, 17F))
            .addAnimation("right_elbow", turn(-9F, 0F, -17F))
            .addAnimation("right_hand", turn(-73F, 0F, 0F))
            .build();

    public static final AnimationDefinition FALL = AnimationDefinition.Builder.withLength(1F).looping()
            .addAnimation("gap0", size(0F, 0F, 0F))
            .addAnimation("gap1", size(0F, 0F, 0F))
            .addAnimation("body", shift(0F, -26F, 4F))
            .addAnimation("body", turn(63F, 0F, 0F))
            .addAnimation("head", turn(59F, 17F, -16F))
            .addAnimation("ring", turn(-24F, 0F, 0F))
            .addAnimation("left_leg", shift(0F, -26F, 4F))
            .addAnimation("left_leg", turn(-104F, 0F, -36F))
            .addAnimation("left_knee", turn(172F, 0F, 0F))
            .addAnimation("left_foot", turn(-62F, 0F, 36F))
            .addAnimation("left_arm", turn(-5F, 0F, -23F))
            .addAnimation("left_elbow", turn(-143F, 0F, 23F))
            .addAnimation("left_hand", turn(-5F, 0F, 0F))
            .addAnimation("right_leg", shift(0F, -26F, 4F))
            .addAnimation("right_leg", turn(-97F, 0F, 24F))
            .addAnimation("right_knee", turn(171F, 0F, 0F))
            .addAnimation("right_foot", turn(-71F, 0F, -24F))
            .addAnimation("right_arm", turn(-117F, 0F, -20F))
            .addAnimation("right_elbow", turn(-37F, 0F, 20F))
            .addAnimation("right_hand", turn(1F, 0F, 0F))
            .build();

}
