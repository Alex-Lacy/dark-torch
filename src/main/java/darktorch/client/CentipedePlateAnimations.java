package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class CentipedePlateAnimations {
    private CentipedePlateAnimations() {}

    public static final AnimationDefinition RUN = AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 11F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, -11F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -21F, -3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, -14F, -22F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 0F, -30F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 14F, -17F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 21F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 0F, 19F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 21F, 3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 14F, 22F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 0F, 30F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, -14F, 17F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -21F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, -11F, -1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 0F, -1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 11F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 21F, 3F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.1F, KeyframeAnimations.degreeVec(0F, 0F, -13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.2F, KeyframeAnimations.degreeVec(0F, 0F, -19F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.3F, KeyframeAnimations.degreeVec(0F, 0F, -9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, -1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.degreeVec(0F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thorax", new AnimationChannel(AnimationChannel.Targets.POSITION,
                new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.1F, KeyframeAnimations.posVec(0F, 0.25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.2F, KeyframeAnimations.posVec(0F, 0.45F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.3F, KeyframeAnimations.posVec(0F, 0.2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.posVec(0F, 0.25F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.posVec(0F, 0.45F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.7F, KeyframeAnimations.posVec(0F, 0.2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.8F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(4.4F).looping()
            .addAnimation("shield", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(2F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.8F, KeyframeAnimations.degreeVec(4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(-1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thorax", new AnimationChannel(AnimationChannel.Targets.POSITION,
                new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.posVec(0F, 0.55F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.8F, KeyframeAnimations.posVec(0F, 1.1F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.posVec(0F, 0.2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.4F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, 0F, 4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, 0F, -4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, -1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.8F, KeyframeAnimations.degreeVec(0F, 0F, 4F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition RAKE = AnimationDefinition.Builder.withLength(2F)
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.degreeVec(0F, -9F, 7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.54F, KeyframeAnimations.degreeVec(0F, 14F, -73F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.92F, KeyframeAnimations.degreeVec(0F, 19F, -76F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.34F, KeyframeAnimations.degreeVec(0F, 26F, -72F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.52F, KeyframeAnimations.degreeVec(0F, 10F, 9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.65F, KeyframeAnimations.degreeVec(0F, -18F, 29F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.degreeVec(0F, 0F, 11F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.54F, KeyframeAnimations.degreeVec(0F, 0F, -39F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.92F, KeyframeAnimations.degreeVec(0F, 0F, -34F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.34F, KeyframeAnimations.degreeVec(0F, 0F, -44F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.52F, KeyframeAnimations.degreeVec(0F, 0F, 28F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.65F, KeyframeAnimations.degreeVec(0F, 0F, 42F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.degreeVec(0F, 9F, -7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.54F, KeyframeAnimations.degreeVec(0F, -14F, 73F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.92F, KeyframeAnimations.degreeVec(0F, -19F, 76F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.34F, KeyframeAnimations.degreeVec(0F, -26F, 72F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.52F, KeyframeAnimations.degreeVec(0F, -10F, -9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.65F, KeyframeAnimations.degreeVec(0F, 18F, -29F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.degreeVec(0F, 0F, -11F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.54F, KeyframeAnimations.degreeVec(0F, 0F, 39F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.92F, KeyframeAnimations.degreeVec(0F, 0F, 34F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.34F, KeyframeAnimations.degreeVec(0F, 0F, 44F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.52F, KeyframeAnimations.degreeVec(0F, 0F, -28F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.65F, KeyframeAnimations.degreeVec(0F, 0F, -42F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shield", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.degreeVec(-4F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.54F, KeyframeAnimations.degreeVec(8F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.92F, KeyframeAnimations.degreeVec(6F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.34F, KeyframeAnimations.degreeVec(9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.52F, KeyframeAnimations.degreeVec(-7F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.65F, KeyframeAnimations.degreeVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.posVec(1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.54F, KeyframeAnimations.posVec(9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.92F, KeyframeAnimations.posVec(10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.34F, KeyframeAnimations.posVec(9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.52F, KeyframeAnimations.posVec(3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.65F, KeyframeAnimations.posVec(1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.POSITION,
                new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.18F, KeyframeAnimations.posVec(-1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.54F, KeyframeAnimations.posVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.92F, KeyframeAnimations.posVec(-10F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.34F, KeyframeAnimations.posVec(-9F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.52F, KeyframeAnimations.posVec(-3F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.65F, KeyframeAnimations.posVec(-1F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition CUT = AnimationDefinition.Builder.withLength(0.6F)
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.07F, KeyframeAnimations.degreeVec(0F, 12F, -26F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.21F, KeyframeAnimations.degreeVec(0F, -20F, 13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, -31F, 44F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, -25F, 35F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.07F, KeyframeAnimations.degreeVec(0F, 0F, -9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.21F, KeyframeAnimations.degreeVec(0F, 0F, 58F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 85F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 0F, 82F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.07F, KeyframeAnimations.degreeVec(0F, -12F, 26F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.21F, KeyframeAnimations.degreeVec(0F, 20F, -13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 31F, -44F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 25F, -35F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.07F, KeyframeAnimations.degreeVec(0F, 0F, 9F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.21F, KeyframeAnimations.degreeVec(0F, 0F, -58F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, -85F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 0F, -82F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thorax", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.07F, KeyframeAnimations.degreeVec(0F, 0F, 7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.21F, KeyframeAnimations.degreeVec(0F, 0F, -5F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.4F, KeyframeAnimations.degreeVec(0F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.6F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition SLACK = AnimationDefinition.Builder.withLength(2.2F).looping()
            .addAnimation("thorax", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 52F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 0F, 61F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 55F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.55F, KeyframeAnimations.degreeVec(0F, 0F, 46F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.2F, KeyframeAnimations.degreeVec(0F, 0F, 52F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thorax", new AnimationChannel(AnimationChannel.Targets.POSITION,
                new Keyframe(0F, KeyframeAnimations.posVec(0F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.posVec(0F, -6F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.posVec(0F, -5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.55F, KeyframeAnimations.posVec(0F, -3F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.2F, KeyframeAnimations.posVec(0F, -4F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(6F, 0F, 7F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(-7F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(-12F, 0F, -8F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.55F, KeyframeAnimations.degreeVec(3F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.2F, KeyframeAnimations.degreeVec(6F, 0F, 7F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, -24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 0F, -13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, -20F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.55F, KeyframeAnimations.degreeVec(0F, 0F, -32F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.2F, KeyframeAnimations.degreeVec(0F, 0F, -24F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(6F, 0F, -97F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(-7F, 0F, -106F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(-12F, 0F, -112F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.55F, KeyframeAnimations.degreeVec(3F, 0F, -103F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.2F, KeyframeAnimations.degreeVec(6F, 0F, -97F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.48F, KeyframeAnimations.degreeVec(0F, 0F, 13F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1F, KeyframeAnimations.degreeVec(0F, 0F, 20F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.55F, KeyframeAnimations.degreeVec(0F, 0F, 32F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.2F, KeyframeAnimations.degreeVec(0F, 0F, 24F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition DROP = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.19F, KeyframeAnimations.degreeVec(0F, 6F, -15F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.46F, KeyframeAnimations.degreeVec(0F, -9F, 24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, -18F, 59F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.2F, KeyframeAnimations.degreeVec(0F, -14F, 52F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("left_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.19F, KeyframeAnimations.degreeVec(0F, 0F, 18F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.46F, KeyframeAnimations.degreeVec(0F, 0F, -24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, -39F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.2F, KeyframeAnimations.degreeVec(0F, 0F, -32F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.19F, KeyframeAnimations.degreeVec(0F, -6F, 15F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.46F, KeyframeAnimations.degreeVec(0F, 9F, -24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 18F, -59F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.2F, KeyframeAnimations.degreeVec(0F, 14F, -52F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("right_knee", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.19F, KeyframeAnimations.degreeVec(0F, 0F, -18F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.46F, KeyframeAnimations.degreeVec(0F, 0F, 24F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, 39F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.2F, KeyframeAnimations.degreeVec(0F, 0F, 32F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("thorax", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.19F, KeyframeAnimations.degreeVec(0F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.46F, KeyframeAnimations.degreeVec(0F, 0F, -6F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.86F, KeyframeAnimations.degreeVec(0F, 0F, 2F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.2F, KeyframeAnimations.degreeVec(0F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();
}
