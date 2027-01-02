package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public final class WreathWatcherAnimations {
    private WreathWatcherAnimations() {}

    public static final AnimationDefinition IDLE = AnimationDefinition.Builder.withLength(6.0F).looping()
            .addAnimation("vine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.5F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 6.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3.0F, KeyframeAnimations.degreeVec(1.0F, 0.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.5F, KeyframeAnimations.degreeVec(-3.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.0F, 6.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3.0F, KeyframeAnimations.degreeVec(3.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.5F, KeyframeAnimations.degreeVec(0.0F, -5.0F, 4.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wreath", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.5F, KeyframeAnimations.degreeVec(3.0F, 9.0F, 2.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(3.0F, KeyframeAnimations.degreeVec(-3.0F, -2.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.5F, KeyframeAnimations.degreeVec(2.0F, -7.0F, 2.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("leftFrond", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 13.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("rightFrond", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 6.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition TURN_TO = AnimationDefinition.Builder.withLength(2.0F)
            .addAnimation("vine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.666667F, KeyframeAnimations.degreeVec(-3.0F, 0.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.333333F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 4.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.0F, KeyframeAnimations.degreeVec(8.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.666667F, KeyframeAnimations.degreeVec(3.0F, 9.0F, 4.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.333333F, KeyframeAnimations.degreeVec(4.0F, -18.0F, 5.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.0F, KeyframeAnimations.degreeVec(3.0F, -16.0F, 4.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wreath", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.45F, KeyframeAnimations.degreeVec(-6.0F, 7.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.35F, KeyframeAnimations.degreeVec(-16.0F, -12.0F, 22.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.85F, KeyframeAnimations.degreeVec(-12.0F, -9.0F, 17.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.0F, KeyframeAnimations.degreeVec(-12.0F, -9.0F, 17.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();

    public static final AnimationDefinition CROWN = AnimationDefinition.Builder.withLength(2.5F)
            .addAnimation("vine", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.degreeVec(-8.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.35F, KeyframeAnimations.degreeVec(29.0F, 0.0F, 9.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.15F, KeyframeAnimations.degreeVec(21.0F, 0.0F, 9.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.5F, KeyframeAnimations.degreeVec(21.0F, 0.0F, 9.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoot", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.degreeVec(4.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.35F, KeyframeAnimations.degreeVec(17.0F, 0.0F, -18.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.15F, KeyframeAnimations.degreeVec(8.0F, 0.0F, -18.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.5F, KeyframeAnimations.degreeVec(8.0F, 0.0F, -18.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wreath", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.degreeVec(-9.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.35F, KeyframeAnimations.degreeVec(23.0F, 0.0F, 9.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.15F, KeyframeAnimations.degreeVec(61.0F, 0.0F, 9.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.5F, KeyframeAnimations.degreeVec(61.0F, 0.0F, 9.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("stock", new AnimationChannel(AnimationChannel.Targets.SCALE,
                new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0F, 0.94F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.35F, KeyframeAnimations.scaleVec(1.0F, 1.34F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.15F, KeyframeAnimations.scaleVec(1.0F, 2.08F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0F, 2.08F, 1.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("shoot", new AnimationChannel(AnimationChannel.Targets.POSITION,
                new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -0.396F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.35F, KeyframeAnimations.posVec(0.0F, 2.244F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.15F, KeyframeAnimations.posVec(0.0F, 7.128F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 7.128F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("stalk", new AnimationChannel(AnimationChannel.Targets.SCALE,
                new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0F, 0.94F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.35F, KeyframeAnimations.scaleVec(1.0F, 1.34F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.15F, KeyframeAnimations.scaleVec(1.0F, 2.08F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0F, 2.08F, 1.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .addAnimation("wreath", new AnimationChannel(AnimationChannel.Targets.POSITION,
                new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -0.42F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(1.35F, KeyframeAnimations.posVec(0.0F, 2.38F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.15F, KeyframeAnimations.posVec(0.0F, 7.56F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 7.56F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
            .build();
}
