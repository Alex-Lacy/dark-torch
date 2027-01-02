package darktorch.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

public class RoofBoatAnimations {
    public static final AnimationDefinition AGROUND = AnimationDefinition.Builder.withLength(5F).looping()
        .addAnimation("hull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 46F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 46.4F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, 45.8F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(5F, KeyframeAnimations.degreeVec(0F, 0F, 46F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("line", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F, KeyframeAnimations.degreeVec(5F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F, KeyframeAnimations.degreeVec(-4F, 0F, -2F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(5F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition LIFTS = AnimationDefinition.Builder.withLength(2F)
        .addAnimation("hull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 46F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(-2F, 0F, 47F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F, KeyframeAnimations.degreeVec(3F, 2F, 21F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(1F, 1F, -7F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("hull", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.posVec(0F, 3F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.posVec(0F, 5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F, KeyframeAnimations.posVec(0F, 3F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("line", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(8F, 0F, 3F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.degreeVec(-7F, 0F, 38F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F, KeyframeAnimations.degreeVec(0F, 0F, 30F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();

    public static final AnimationDefinition AFLOAT = AnimationDefinition.Builder.withLength(4F).looping()
        .addAnimation("hull", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F, KeyframeAnimations.degreeVec(-3F, 2F, 4F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2F, KeyframeAnimations.degreeVec(1F, 0F, 1F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3F, KeyframeAnimations.degreeVec(2F, -1F, -4F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("hull", new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0F, KeyframeAnimations.posVec(0F, 3F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.posVec(0F, 4F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.3F, KeyframeAnimations.posVec(0F, 2F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(3.4F, KeyframeAnimations.posVec(0F, 2.5F, 0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4F, KeyframeAnimations.posVec(0F, 3F, 0F), AnimationChannel.Interpolations.CATMULLROM)))
        .addAnimation("line", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0F, KeyframeAnimations.degreeVec(0F, 0F, 30F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1F, KeyframeAnimations.degreeVec(6F, 0F, 23F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(2.5F, KeyframeAnimations.degreeVec(-5F, 0F, 34F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(4F, KeyframeAnimations.degreeVec(0F, 0F, 30F), AnimationChannel.Interpolations.CATMULLROM)))
        .build();
}
